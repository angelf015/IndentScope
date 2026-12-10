package com.access

import com.intellij.openapi.editor.LogicalPosition
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.editor.markup.HighlighterTargetArea
import com.intellij.openapi.editor.markup.RangeHighlighter
import com.intellij.testFramework.PlatformTestUtil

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
            val openerStart = document.getLineStartOffset(1)
            val openerEnd = document.getLineEndOffset(1)
            val chars = document.charsSequence
            var firstLineText = openerStart
            while (firstLineText < openerEnd && (chars[firstLineText] == ' ' || chars[firstLineText] == '\t')) {
                firstLineText++
            }
            val closingLineEnd = document.getLineEndOffset(3)

            assertEquals(
                "The highlight must start at the first character of the opener line",
                firstLineText,
                highlighter.startOffset,
            )
            assertEquals(
                "The highlight must end at the last character of the closing line",
                closingLineEnd,
                highlighter.endOffset,
            )
            assertEquals(HighlighterTargetArea.EXACT_RANGE, highlighter.targetArea)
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
            assertEquals(1, scopeHighlighters(editor).size)

            updateSettings { showScopeHighlight = false }

            assertTrue(
                "Disabling the setting must remove the highlight from a live editor",
                scopeHighlighters(editor).isEmpty(),
            )

            updateSettings { showScopeHighlight = true }
            assertEquals(
                "Re-enabling must restore the highlight without recreating the feature set",
                1,
                scopeHighlighters(editor).size,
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
            val attributes = singleHighlight(editor).textAttributes
            val background = attributes?.backgroundColor
            assertNotNull("The highlight must carry a background color", background)
            assertEquals("RGB channels must follow the guide color", 0x123456, background!!.rgb and 0xFFFFFF)
            assertEquals(
                "20 % opacity must map to 51/255 alpha",
                51,
                background.alpha,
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
            assertEquals(1, scopeHighlighters(editor).size)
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
            it.layer == SCOPE_HIGHLIGHT_LAYER && it.targetArea == HighlighterTargetArea.EXACT_RANGE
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
