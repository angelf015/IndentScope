package com.access

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.LogicalPosition
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.editor.markup.RangeHighlighter
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.ui.components.JBCheckBox
import java.awt.image.BufferedImage
import javax.swing.JComponent

abstract class IndentScopePlatformTestBase : BasePlatformTestCase() {

    protected val service: IndentScopeService
        get() = ApplicationManager.getApplication().getService(IndentScopeService::class.java)

    private var originalSettings: IndentScopeSettings.State? = null

    private var originalProjectState: IndentScopeProjectSettings.State? = null

    override fun setUp() {
        super.setUp()
        originalSettings = IndentScopeSettings.getInstance().getState().copy()
        originalProjectState = IndentScopeProjectSettings.getInstance(project).getState().let {
            it.copy(overrides = it.overrides.copy())
        }
        // Most integration fixtures use top-level scopes at column 0. Keep the
        // historical visibility for those tests; the opt-in default and the new
        // vertical geometry have dedicated tests below.
        IndentScopeSettings.getInstance().apply(
            IndentScopeSettings.getInstance().getState().copy(showColumnZeroGuide = true),
        )
    }

    override fun tearDown() {
        try {
            originalSettings?.let { IndentScopeSettings.getInstance().apply(it) }
            originalProjectState?.let { IndentScopeProjectSettings.getInstance(project).loadState(it) }
        } finally {
            super.tearDown()
        }
    }

    protected fun findInheritanceCheckBox(component: JComponent): JBCheckBox {
        val text = IndentScopeBundle.message("settings.useGlobalSettings")
        val checkBox = findComponent(component) { it is JBCheckBox && it.text == text } as JBCheckBox?
        assertNotNull("The panel must expose the inheritance checkbox", checkBox)
        return checkBox!!
    }

    protected fun findComponent(component: JComponent, predicate: (JComponent) -> Boolean): JComponent? {
        if (predicate(component)) return component
        for (child in component.components) {
            if (child is JComponent) {
                findComponent(child, predicate)?.let { return it }
            }
        }
        return null
    }

    protected fun foldLines(editor: EditorEx, startLine: Int, endLine: Int): com.intellij.openapi.editor.FoldRegion {
        val document = editor.document
        var region: com.intellij.openapi.editor.FoldRegion? = null
        editor.foldingModel.runBatchFoldingOperation {
            region = editor.foldingModel.addFoldRegion(
                document.getLineStartOffset(startLine),
                document.getLineEndOffset(endLine),
                "...",
            )
            region?.isExpanded = false
        }
        assertNotNull("The editor should create the fold region", region)
        return region!!
    }

    protected fun configureBlockEditor(): EditorEx {
        myFixture.configureByText(
            "Example.txt",
            """
            fun main() {
                if (true) {
                    val x = 1
                }
            }
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(2, 8))
        return editor
    }

    protected fun configureDeepBlockEditor(): EditorEx {
        myFixture.configureByText(
            "Example.txt",
            """
            class Example {
                fun main() {
                    if (true) {
                        work()
                    }
                }
            }
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(3, 12))
        return editor
    }

    protected fun configureTopLevelDtoEditor(): EditorEx {
        myFixture.configureByText(
            "UserDto.java",
            """
            public class UserDto {
                private final String name;
                private final int age;
            }
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(1, 8))
        return editor
    }

    protected fun activate(editor: EditorEx) {
        IndentScopeSettings.getInstance().enabled = true
        // The fixture editor is registered by the plugin listener as soon as it is
        // created (with the caret on line 0), so recreate the controller once the
        // caret is inside the block to get a deterministic synchronous update.
        service.editorReleased(editor)
        service.editorCreated(editor)
    }

    protected fun updateSettings(block: IndentScopeSettings.State.() -> Unit) {
        val settings = IndentScopeSettings.getInstance()
        settings.apply(settings.getState().copy().apply(block))
    }

    protected fun customGuides(editor: EditorEx): List<RangeHighlighter> =
        editor.markupModel.allHighlighters.filter { it.customRenderer is ActiveIndentGuideRenderer }

    protected fun customGuide(editor: EditorEx): RangeHighlighter? = customGuides(editor).firstOrNull()

    protected fun assertGuideRanges(editor: EditorEx, expected: List<Pair<Int, Int>>) {
        val document = editor.document
        val actual = customGuides(editor)
            .sortedBy { it.startOffset }
            .map { highlighter ->
                document.getLineNumber(highlighter.startOffset) to document.getLineNumber(highlighter.endOffset)
            }

        assertEquals("Guide line ranges", expected, actual)
    }

    protected fun assertGuideSpansLines(editor: EditorEx, startLine: Int, endLine: Int) {
        val guide = customGuide(editor)
        assertNotNull("Custom guide should be visible", guide)
        val document = editor.document
        assertEquals(
            "Guide should start on line $startLine",
            document.getLineStartOffset(startLine),
            guide!!.startOffset,
        )
        assertEquals(
            "Guide should end on line $endLine",
            document.getLineEndOffset(endLine),
            guide.endOffset,
        )
    }

    protected fun hasCustomGuide(editor: EditorEx): Boolean = customGuide(editor) != null

    protected fun paintGuide(editor: EditorEx, highlighter: RangeHighlighter): BufferedImage {
        val image = BufferedImage(300, 400, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        try {
            highlighter.customRenderer!!.paint(editor, highlighter, graphics)
        } finally {
            graphics.dispose()
        }
        return image
    }

    protected fun hasPaintedPixel(image: BufferedImage, x: Int, y: Int): Boolean {
        for (dx in -2..2) {
            for (dy in -2..2) {
                val px = x + dx
                val py = y + dy
                if (px !in 0 until image.width || py !in 0 until image.height) continue
                if (image.getRGB(px, py) ushr 24 != 0) return true
            }
        }
        return false
    }
}
