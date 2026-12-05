package com.access

import com.intellij.openapi.editor.LogicalPosition
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.testFramework.EditorTestUtil
import com.intellij.testFramework.PlatformTestUtil
import java.awt.image.BufferedImage

class IndentScopeRendererTest : IndentScopePlatformTestBase() {

    fun testColumnZeroGuideIsHiddenByDefault() {
        val editor = configureTopLevelDtoEditor()
        updateSettings { showColumnZeroGuide = false }
        activate(editor)
        try {
            assertFalse(
                "A scope starting at column 0 must not draw a guide by default",
                hasCustomGuide(editor),
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testColumnZeroGuideCanBeEnabled() {
        val editor = configureTopLevelDtoEditor()
        updateSettings { showColumnZeroGuide = true }
        activate(editor)
        try {
            assertGuideSpansLines(editor, startLine = 0, endLine = 3)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testColumnZeroGuideFollowsSettingChanges() {
        val editor = configureTopLevelDtoEditor()
        updateSettings { showColumnZeroGuide = false }
        activate(editor)
        try {
            assertFalse("The guide starts hidden", hasCustomGuide(editor))

            updateSettings { showColumnZeroGuide = true }
            assertGuideSpansLines(editor, startLine = 0, endLine = 3)

            updateSettings { showColumnZeroGuide = false }
            assertFalse(
                "Disabling the setting must remove the guide without recreating the editor",
                hasCustomGuide(editor),
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testColumnZeroCommentDoesNotAffectOptInVisibility() {
        myFixture.configureByText(
            "Example.kt",
            "fun main() {\n" +
                "// comment at column 0\n" +
                "    doWork()\n" +
                "}\n",
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(2, 6))
        updateSettings { showColumnZeroGuide = false }
        activate(editor)
        try {
            assertFalse(
                "The column-0 guide remains opt-in even with a leading comment",
                hasCustomGuide(editor),
            )

            updateSettings { showColumnZeroGuide = true }
            assertGuideSpansLines(editor, startLine = 0, endLine = 3)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testColumnZeroUnbracedGuideCoversLastBodyLine() {
        myFixture.configureByText(
            "Example.py",
            "def greet():\n    first()\n    second()\n",
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(2, 6))
        updateSettings {
            showColumnZeroGuide = true
            customColorEnabled = true
            customColorRgb = 0xFF0000
        }
        activate(editor)
        try {
            val highlighter = customGuide(editor)
            assertNotNull("The column-0 Python guide should be visible", highlighter)
            val image = paintGuide(editor, highlighter!!)

            val document = editor.document
            val guideX = editor.offsetToXY(document.getLineStartOffset(0)).x
            val lastLineTop = editor.visualLineToY(
                editor.offsetToVisualLine(document.getLineStartOffset(2), false),
            )
            assertTrue(
                "The guide should cover the last body line",
                hasPaintedPixel(image, guideX, lastLineTop + editor.lineHeight - 3),
            )
            assertFalse(
                "The guide must stop at the bottom of the last body line",
                hasPaintedPixel(image, guideX, lastLineTop + editor.lineHeight + 3),
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testColumnZeroGuidePaintAvoidsFirstAndLastLines() {
        val editor = configureTopLevelDtoEditor()
        updateSettings {
            showColumnZeroGuide = true
            customColorEnabled = true
            customColorRgb = 0xFF0000
        }
        activate(editor)
        try {
            val highlighter = customGuide(editor)
            assertNotNull("The column-0 guide should be visible", highlighter)
            val image = paintGuide(editor, highlighter!!)

            val document = editor.document
            val guideX = editor.offsetToXY(document.getLineStartOffset(0)).x
            val firstLineBottom = editor.visualLineToY(
                editor.offsetToVisualLine(document.getLineEndOffset(0), true),
            ) + editor.lineHeight
            val lastLineTop = editor.visualLineToY(
                editor.offsetToVisualLine(document.getLineStartOffset(3), false),
            )
            assertTrue(
                "The guide should start below the declaration line",
                hasPaintedPixel(image, guideX, firstLineBottom + 3),
            )
            assertFalse(
                "The guide must not cross the declaration line",
                hasPaintedPixel(image, guideX, firstLineBottom - 3),
            )
            assertTrue(
                "The guide should reach the space above the closing line",
                hasPaintedPixel(image, guideX, lastLineTop - 3),
            )
            assertFalse(
                "The guide must not cross the closing line",
                hasPaintedPixel(image, guideX, lastLineTop + 3),
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testSoftWrappedScopeStillPaints() {
        myFixture.configureByText(
            "Example.txt",
            "class Example {\n" +
                "    fun main() {\n" +
                "        val text = \"a very long line that should wrap inside the test editor\"\n" +
                "        doWork()\n" +
                "    }\n" +
                "}\n",
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(3, 8))
        activate(editor)
        try {
            assertTrue(
                "The test editor should actually soft-wrap the long line",
                EditorTestUtil.configureSoftWraps(editor, 20),
            )
            assertFalse(
                "Line 2 should be split into several visual lines",
                editor.softWrapModel.getSoftWrapsForLine(2).isEmpty(),
            )
            PlatformTestUtil.waitForAlarm(30)
            assertGuideSpansLines(editor, startLine = 1, endLine = 4)

            val highlighter = customGuide(editor)
            assertNotNull(highlighter)
            val image = BufferedImage(180, 300, BufferedImage.TYPE_INT_ARGB)
            val graphics = image.createGraphics()
            try {
                highlighter!!.customRenderer?.paint(editor, highlighter, graphics)
            } finally {
                graphics.dispose()
            }
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testSoftWrapContinuationAtGuideColumnIsReserved() {
        myFixture.configureByText(
            "Example.txt",
            "    sum(\n" +
                "a very long argument line that should wrap inside the test editor without indentation\n" +
                "    )\n",
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(0, 4))
        activate(editor)
        try {
            assertTrue(
                "The test editor should actually soft-wrap the long line",
                EditorTestUtil.configureSoftWraps(editor, 20),
            )
            PlatformTestUtil.waitForAlarm(30)
            assertGuideSpansLines(editor, startLine = 0, endLine = 2)

            // The long argument starts at column 0, so its continuation is the
            // left-most row inside the scope. Use its real indent as the guide
            // boundary: equality must be reserved, because the 1.5 px stroke is
            // centered on the guide and would otherwise cover the first character.
            val crossovers = softWrapCrossovers(editor, anchorLine = 0, endLine = 2)
            assertFalse("The long line should produce continuation rows", crossovers.isEmpty())
            val atGuide = crossovers.minByOrNull { it.indentPixels }
            assertNotNull("The continuation row must have a measurable indent", atGuide)
            val ranges = softWrapBreakRanges(
                guideX = atGuide!!.indentPixels.toFloat(),
                wraps = crossovers,
            )
            assertTrue(
                "A continuation row starting exactly at guideX must be excluded from the stroke",
                ranges.any { atGuide.topY in it },
            )

            // Integration check: the renderer must actually leave that row blank.
            val highlighter = customGuide(editor)
            assertNotNull("The soft-wrapped scope must still have a guide", highlighter)
            val image = paintGuide(editor, highlighter!!)
            assertFalse(
                "The 1.5 px stroke must not cover text that starts at guideX",
                hasPaintedPixel(
                    image,
                    atGuide.indentPixels,
                    atGuide.topY + editor.lineHeight / 2,
                ),
            )
        } finally {
            service.editorReleased(editor)
        }
    }
}
