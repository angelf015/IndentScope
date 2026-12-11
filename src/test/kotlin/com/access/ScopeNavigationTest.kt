package com.access

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.ActionUiKind
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.openapi.editor.LogicalPosition
import com.intellij.openapi.editor.ex.EditorEx

class ScopeNavigationTest : IndentScopePlatformTestBase() {

    fun testMovesToScopeStartAndEnd() {
        val editor = configureBlockEditor()
        val detector = detector(editor)
        val document = editor.document

        assertEquals(
            "The start of the innermost scope is the first character of its opener line",
            firstNonWhitespaceOffset(document, 1),
            resolve(editor, detector, 2, ScopeNavigationTarget.START),
        )
        assertEquals(
            "The end of a braced scope is the end of its closing line",
            document.getLineEndOffset(3),
            resolve(editor, detector, 2, ScopeNavigationTarget.END),
        )
    }

    fun testMovesToParentScope() {
        val editor = configureBlockEditor()
        val detector = detector(editor)
        val document = editor.document

        assertEquals(
            "The parent of the if block is the enclosing function",
            firstNonWhitespaceOffset(document, 0),
            resolve(editor, detector, 2, ScopeNavigationTarget.PARENT),
        )
        assertNull(
            "The top-level scope has no parent",
            resolve(editor, detector, 0, ScopeNavigationTarget.PARENT),
        )
    }

    fun testNavigatesBetweenSiblingScopesAndSkipsStatements() {
        myFixture.configureByText(
            "Example.kt",
            """
            fun main() {
                if (first) {
                    work()
                }
                val middle = listOf(1)
                if (second) {
                    other()
                }
            }
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        val detector = detector(editor)
        val document = editor.document

        assertEquals(
            "The next sibling is the following block at the same indentation",
            firstNonWhitespaceOffset(document, 5),
            resolve(editor, detector, 2, ScopeNavigationTarget.NEXT_SIBLING),
        )
        assertEquals(
            "A plain statement between the blocks is not a sibling scope",
            firstNonWhitespaceOffset(document, 1),
            resolve(editor, detector, 5, ScopeNavigationTarget.PREVIOUS_SIBLING),
        )
    }

    fun testNoSiblingReturnsNull() {
        val editor = configureBlockEditor()
        val detector = detector(editor)

        assertNull(
            "There is no previous sibling inside a single if block",
            resolve(editor, detector, 2, ScopeNavigationTarget.PREVIOUS_SIBLING),
        )
        assertNull(
            "There is no next sibling inside a single if block",
            resolve(editor, detector, 2, ScopeNavigationTarget.NEXT_SIBLING),
        )
    }

    fun testNavigatesMultilineParentheses() {
        myFixture.configureByText(
            "Example.kt",
            """
            val result = someFunction(
                firstArgument,
                secondArgument,
            )
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        val detector = detector(editor)
        val document = editor.document

        assertEquals(
            "The parenthesis scope starts at the declaration line",
            firstNonWhitespaceOffset(document, 0),
            resolve(editor, detector, 2, ScopeNavigationTarget.START),
        )
        assertEquals(
            "The parenthesis scope ends after its closing bracket",
            document.getLineEndOffset(3),
            resolve(editor, detector, 2, ScopeNavigationTarget.END),
        )
    }

    fun testNavigatesMultilineBrackets() {
        myFixture.configureByText(
            "Example.kt",
            """
            val values = listOf(
                first,
                second,
            )
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        val detector = detector(editor)
        val document = editor.document

        assertEquals(
            "The bracket scope starts at the declaration line",
            firstNonWhitespaceOffset(document, 0),
            resolve(editor, detector, 2, ScopeNavigationTarget.START),
        )
        assertEquals(
            "The bracket scope ends after its closing bracket",
            document.getLineEndOffset(3),
            resolve(editor, detector, 2, ScopeNavigationTarget.END),
        )
    }

    fun testNavigatesIndentationOnlyScopes() {
        myFixture.configureByText(
            "Example.py",
            """
            def greet():
                if ready:
                    work()
                return
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        val detector = detector(editor)
        val document = editor.document

        assertEquals(
            "The indentation scope starts at its first body line",
            firstNonWhitespaceOffset(document, 1),
            resolve(editor, detector, 2, ScopeNavigationTarget.START),
        )
        assertEquals(
            "An unbraced scope ends at the end of its last body line",
            document.getLineEndOffset(2),
            resolve(editor, detector, 2, ScopeNavigationTarget.END),
        )
        assertEquals(
            "The parent of the if scope is the function",
            firstNonWhitespaceOffset(document, 0),
            resolve(editor, detector, 2, ScopeNavigationTarget.PARENT),
        )
    }

    fun testBlankCaretLineStillResolvesTheScope() {
        myFixture.configureByText(
            "Example.kt",
            """
            fun main() {
                if (true) {

                    work()
                }
            }
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        val detector = detector(editor)
        val document = editor.document

        assertEquals(
            "A caret on a blank line inside a block still navigates to its opener",
            firstNonWhitespaceOffset(document, 1),
            resolve(editor, detector, 2, ScopeNavigationTarget.START),
        )
    }

    fun testSingleLineScopeHasNoNavigationTarget() {
        myFixture.configureByText(
            "Example.kt",
            "fun main() { if (ready) work() }\n",
        )
        val editor = myFixture.editor as EditorEx
        val detector = detector(editor)

        assertNull(
            "A scope that opens and closes on the same line has no guide and no target",
            resolve(editor, detector, 0, ScopeNavigationTarget.START),
        )
    }

    fun testCollapsedFoldDoesNotBreakNavigation() {
        val editor = configureBlockEditor()
        val document = editor.document
        foldLines(editor, 2, 3)
        val detector = detector(editor)

        assertEquals(
            "The logical scope end is still resolved when the closing line is folded",
            document.getLineEndOffset(3),
            resolve(editor, detector, 1, ScopeNavigationTarget.END),
        )
    }

    fun testNavigationReusesTheFeatureAnalysisCache() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            val cache = service.analysisCacheFor(editor)
            assertNotNull("The tracked editor must expose its analysis cache", cache)
            val buildsBefore = cache!!.analysisBuilds

            val action = ActionManager.getInstance().getAction("ZenCode.MoveToScopeStart")
            assertNotNull(action)
            perform(action!!, editor)

            assertEquals(
                "Navigation must reuse the analysis built by the editor features",
                buildsBefore,
                cache.analysisBuilds,
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testActionsMoveOnlyThePrimaryCaret() {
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
        val secondary = editor.caretModel.addCaret(LogicalPosition(5, 8), false)
        assertNotNull("The fixture should support multiple carets", secondary)
        val secondaryOffset = secondary!!.offset

        val action = ActionManager.getInstance().getAction("ZenCode.MoveToNextSiblingScope")
        assertNotNull("The next-sibling action must be registered", action)
        perform(action!!, editor)

        assertEquals(
            "The primary caret moves to the next sibling",
            editor.document.getLineStartOffset(4) + 4,
            editor.caretModel.primaryCaret.offset,
        )
        assertEquals(
            "Secondary carets stay where they were",
            secondaryOffset,
            secondary.offset,
        )
    }

    fun testMoveToChildScopeActionMovesToFirstChild() {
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
        editor.caretModel.moveToLogicalPosition(LogicalPosition(0, 0))
        activate(editor)
        try {
            val action = ActionManager.getInstance().getAction("ZenCode.MoveToChildScope")
            assertNotNull("The child-scope action must be registered", action)
            perform(action!!, editor)

            assertEquals(
                "The primary caret moves to the first direct child",
                editor.document.getLineStartOffset(1) + 4,
                editor.caretModel.primaryCaret.offset,
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testMoveToChildScopeActionIsANoOpWithoutChildren() {
        myFixture.configureByText(
            "Example.kt",
            """
            fun main() {
                work()
            }
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(0, 0))
        val before = editor.caretModel.primaryCaret.offset
        activate(editor)
        try {
            val action = ActionManager.getInstance().getAction("ZenCode.MoveToChildScope")
            assertNotNull("The child-scope action must be registered", action)
            perform(action!!, editor)

            assertEquals(
                "Without a child scope the caret must not move",
                before,
                editor.caretModel.primaryCaret.offset,
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testAllNavigationActionsAreRegistered() {
        listOf(
            "ZenCode.MoveToScopeStart" to MoveToScopeStartAction::class.java,
            "ZenCode.MoveToScopeEnd" to MoveToScopeEndAction::class.java,
            "ZenCode.MoveToParentScope" to MoveToParentScopeAction::class.java,
            "ZenCode.MoveToPreviousSiblingScope" to MoveToPreviousSiblingScopeAction::class.java,
            "ZenCode.MoveToNextSiblingScope" to MoveToNextSiblingScopeAction::class.java,
            "ZenCode.MoveToChildScope" to MoveToChildScopeAction::class.java,
            "ZenCode.MoveToEnclosingMethod" to MoveToEnclosingMethodAction::class.java,
            "ZenCode.MoveToPreviousMethod" to MoveToPreviousMethodAction::class.java,
            "ZenCode.MoveToNextMethod" to MoveToNextMethodAction::class.java,
            "ZenCode.MoveToEnclosingClass" to MoveToEnclosingClassAction::class.java,
            "ZenCode.MoveToPreviousSemanticSibling" to MoveToPreviousSemanticSiblingAction::class.java,
            "ZenCode.MoveToNextSemanticSibling" to MoveToNextSemanticSiblingAction::class.java,
        ).forEach { (id, type) ->
            val action = ActionManager.getInstance().getAction(id)
            assertNotNull("Missing action $id", action)
            assertEquals("Unexpected class for $id", type, action!!.javaClass)
        }
    }

    private fun perform(action: AnAction, editor: EditorEx) {
        val context = SimpleDataContext.getSimpleContext(CommonDataKeys.EDITOR, editor)
        val event = AnActionEvent.createEvent(
            action,
            context,
            null,
            "ZenCodeTest",
            ActionUiKind.NONE,
            null,
        )
        action.actionPerformed(event)
    }

    private fun detector(editor: EditorEx): ScopeDetector {
        val tabSize = editor.settings.getTabSize(project).coerceAtLeast(1)
        val openers = IndentScopeSettings.getInstance().allowedOpeners(project)
        return ScopeAnalysis.create(editor, tabSize, openers).detector
    }

    private fun resolve(
        editor: EditorEx,
        detector: ScopeDetector,
        caretLine: Int,
        target: ScopeNavigationTarget,
    ): Int? = resolveScopeNavigationTarget(
        document = editor.document,
        detector = detector,
        caretLine = caretLine,
        target = target,
        tabSize = editor.settings.getTabSize(project).coerceAtLeast(1),
    )
}
