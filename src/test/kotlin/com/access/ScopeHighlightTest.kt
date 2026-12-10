package com.access

import com.intellij.openapi.editor.LogicalPosition
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.editor.markup.HighlighterTargetArea
import com.intellij.openapi.editor.markup.RangeHighlighter
import com.intellij.testFramework.PlatformTestUtil
import java.awt.Color

class ScopeHighlightTest : IndentScopePlatformTestBase() {

    fun testScopeHighlightIsOffByDefault() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            assertTrue(
                "Scope Highlight must be opt-in",
                scopeHighlighters(editor).isEmpty(),
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testEnabledHighlightCoversTheInnermostScope() {
        updateSettings { showScopeHighlight = true }
        val editor = configureBlockEditor()
        activate(editor)
        try {
            val highlighter = singleHighlight(editor)
            val document = editor.document
            val openerLineStart = document.getLineStartOffset(1)
            val closingLineEnd = document.getLineEndOffset(3)

            assertEquals(
                "The highlight must start at the beginning of the opener line",
                openerLineStart,
                highlighter.startOffset,
            )
            assertEquals(
                "The highlight must end at the end of the closing line",
                closingLineEnd,
                highlighter.endOffset,
            )
            assertEquals(
                "Whole-line ranges avoid the per-word vertical edges of exact multi-line ranges",
                HighlighterTargetArea.LINES_IN_RANGE,
                highlighter.targetArea,
            )
            assertEquals(SCOPE_HIGHLIGHT_LAYER, highlighter.layer)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testDisablingHighlightRemovesItWithoutRecreatingTheEditor() {
        updateSettings { showScopeHighlight = true }
        val editor = configureBlockEditor()
        activate(editor)
        try {
            assertTrue(scopeHighlighters(editor).isNotEmpty())

            updateSettings { showScopeHighlight = false }

            assertTrue(
                "Disabling the setting must remove the highlight from a live editor",
                scopeHighlighters(editor).isEmpty(),
            )

            updateSettings { showScopeHighlight = true }
            assertTrue(
                "Re-enabling must restore the highlight without recreating the feature set",
                scopeHighlighters(editor).isNotEmpty(),
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testHighlightFollowsThePrimaryCaretScope() {
        updateSettings { showScopeHighlight = true }
        myFixture.configureByText(
            "Example.kt",
            """
            fun main() {
                if (first) {
                    work()
                }
                if (second) {
                    other()
                }
            }
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(2, 8))
        service.editorReleased(editor)
        service.editorCreated(editor)
        try {
            assertHighlightLines(editor, startLine = 1, endLine = 3)

            editor.caretModel.moveToLogicalPosition(LogicalPosition(5, 8))
            PlatformTestUtil.waitForAlarm(80)

            assertHighlightLines(editor, startLine = 4, endLine = 6)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testSecondaryCaretDoesNotMoveTheHighlight() {
        updateSettings { showScopeHighlight = true }
        myFixture.configureByText(
            "Example.kt",
            """
            fun main() {
                if (first) {
                    work()
                }
                if (second) {
                    other()
                }
            }
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(2, 8))
        service.editorReleased(editor)
        service.editorCreated(editor)
        try {
            assertHighlightLines(editor, startLine = 1, endLine = 3)

            editor.caretModel.addCaret(LogicalPosition(5, 8), false)
            PlatformTestUtil.waitForAlarm(80)

            assertHighlightLines(editor, startLine = 1, endLine = 3)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testHighlightUsesTheGuideColorAndConfiguredOpacity() {
        updateSettings {
            showScopeHighlight = true
            customColorEnabled = true
            customColorRgb = 0x123456
            scopeHighlightOpacityPercent = 20
        }
        val editor = configureBlockEditor()
        activate(editor)
        try {
            val background = singleHighlight(editor).textAttributes?.backgroundColor
            assertNotNull("The highlight must carry a background color", background)
            val expected = scopeHighlightColor(
                guideColor = Color(0x123456),
                opacityPercent = 20,
                backgroundColor = editor.colorsScheme.defaultBackground,
            )
            assertEquals(
                "The highlight must blend the guide color with the editor background",
                expected,
                background,
            )
            assertEquals(
                "The background must be opaque so text fragments leave no vertical seams",
                255,
                background!!.alpha,
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testProjectOverrideCanEnableTheHighlight() {
        IndentScopeProjectSettings.getInstance(project).apply(
            IndentScopeProjectSettings.State(
                useGlobalSettings = false,
                overrides = IndentScopeSettings.State(showScopeHighlight = true),
            ),
        )
        val editor = configureBlockEditor()
        activate(editor)
        try {
            assertNotNull(singleHighlight(editor))
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testHighlightLayerStaysBelowDiagnosticsAndSelection() {
        assertTrue(
            "The highlight must not paint over warnings or errors",
            SCOPE_HIGHLIGHT_LAYER < com.intellij.openapi.editor.markup.HighlighterLayer.WARNING,
        )
        assertTrue(
            "The highlight must not paint over the selection",
            SCOPE_HIGHLIGHT_LAYER < com.intellij.openapi.editor.markup.HighlighterLayer.SELECTION,
        )
        assertTrue(
            "The highlight must stay above the caret row so the scope remains visible",
            SCOPE_HIGHLIGHT_LAYER > com.intellij.openapi.editor.markup.HighlighterLayer.CARET_ROW,
        )
    }

    private fun scopeHighlighters(editor: EditorEx): List<RangeHighlighter> =
        editor.markupModel.allHighlighters.filter {
            it.layer == SCOPE_HIGHLIGHT_LAYER && it.targetArea == HighlighterTargetArea.LINES_IN_RANGE
        }

    private fun singleHighlight(editor: EditorEx): RangeHighlighter {
        val highlighters = scopeHighlighters(editor)
        assertEquals("Expected exactly one scope highlight", 1, highlighters.size)
        return highlighters.single()
    }

    private fun assertHighlightLines(editor: EditorEx, startLine: Int, endLine: Int) {
        val document = editor.document
        val highlighter = singleHighlight(editor)
        assertEquals(
            "Unexpected first highlighted line",
            startLine,
            document.getLineNumber(highlighter.startOffset),
        )
        assertEquals(
            "Unexpected last highlighted line",
            endLine,
            document.getLineNumber(highlighter.endOffset - 1),
        )
    }
}
