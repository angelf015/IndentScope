package com.access

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.ActionUiKind
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.openapi.editor.ex.EditorEx
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue

class SemanticScopeNavigationTest : IndentScopePlatformTestBase() {

    private val javaText = """
        public class Example {
            public void first() {
                if (one) {
                    work();
                }
                if (two) {
                    other();
                }
            }

            public void second() {
                work();
            }

            public static class Nested {
                public void nested() {
                    work();
                }
            }
        }

        class Helper {
            void helper() {}
        }
    """.trimIndent() + "\n"

    fun testJavaProviderExposesSemanticChildrenAndSiblings() {
        val editor = configureJavaEditor()
        val provider = provider(editor)
        val classScope = requireNotNull(provider.scopeAt(javaText.indexOf("public class") + 2))
        val firstMethod = requireNotNull(provider.scopeAt(javaText.indexOf("public void first") + 2))
        val secondMethod = requireNotNull(provider.scopeAt(javaText.indexOf("public void second") + 2))
        val firstIf = requireNotNull(provider.scopeAt(javaText.indexOf("if (one)") + 2))
        val secondIf = requireNotNull(provider.scopeAt(javaText.indexOf("if (two)") + 2))

        val classChildren = provider.children(classScope)
        assertTrue("The class must expose its methods", classChildren.any { it.label == "first" })
        assertTrue("The class must expose its methods", classChildren.any { it.label == "second" })
        assertTrue("The class must expose nested classes", classChildren.any { it.label == "Nested" })
        assertTrue("The class must report sibling capability", provider.capabilities.siblings)

        val methodChildren = provider.children(firstMethod)
        assertEquals("The method must expose both direct if scopes", listOf(ScopeKind.IF, ScopeKind.IF), methodChildren.map { it.kind })
        assertEquals(firstIf.fullRange, methodChildren[0].fullRange)
        assertEquals(secondIf.fullRange, methodChildren[1].fullRange)

        assertEquals(secondIf.fullRange, provider.nextSibling(firstIf)?.fullRange)
        assertEquals(firstIf.fullRange, provider.previousSibling(secondIf)?.fullRange)
        assertEquals(secondMethod.fullRange, provider.nextSibling(firstMethod)?.fullRange)
        assertEquals(firstMethod.fullRange, provider.previousSibling(secondMethod)?.fullRange)

        val helper = requireNotNull(provider.scopeAt(javaText.indexOf("class Helper") + 2))
        assertEquals(ScopeKind.CLASS, helper.kind)
        assertEquals(helper.fullRange, provider.nextSibling(classScope)?.fullRange)
        assertEquals(classScope.fullRange, provider.previousSibling(helper)?.fullRange)
    }

    fun testResolvesEnclosingMethodAndClass() {
        val editor = configureJavaEditor()
        val provider = provider(editor)
        val insideFirstIf = javaText.indexOf("work();") + 2
        val insideNestedMethod = javaText.indexOf("work();", javaText.indexOf("public void nested")) + 2

        assertEquals(
            javaText.indexOf("public void first"),
            resolveSemanticNavigationTarget(provider, insideFirstIf, SemanticNavigationTarget.ENCLOSING_METHOD),
        )
        assertEquals(
            javaText.indexOf("public class"),
            resolveSemanticNavigationTarget(provider, insideFirstIf, SemanticNavigationTarget.ENCLOSING_CLASS),
        )
        assertEquals(
            javaText.indexOf("public void nested"),
            resolveSemanticNavigationTarget(provider, insideNestedMethod, SemanticNavigationTarget.ENCLOSING_METHOD),
        )
        assertEquals(
            javaText.indexOf("public static class Nested"),
            resolveSemanticNavigationTarget(provider, insideNestedMethod, SemanticNavigationTarget.ENCLOSING_CLASS),
        )
    }

    fun testResolvesPreviousAndNextMethod() {
        val editor = configureJavaEditor()
        val provider = provider(editor)
        val firstMethod = javaText.indexOf("public void first") + 2
        val secondMethod = javaText.indexOf("public void second") + 2

        assertEquals(
            javaText.indexOf("public void second"),
            resolveSemanticNavigationTarget(provider, firstMethod, SemanticNavigationTarget.NEXT_METHOD),
        )
        assertEquals(
            javaText.indexOf("public void first"),
            resolveSemanticNavigationTarget(provider, secondMethod, SemanticNavigationTarget.PREVIOUS_METHOD),
        )
        assertNull(
            "The last method has no next method",
            resolveSemanticNavigationTarget(provider, secondMethod, SemanticNavigationTarget.NEXT_METHOD),
        )
    }

    fun testResolvesSemanticSiblingScopes() {
        val editor = configureJavaEditor()
        val provider = provider(editor)
        val firstIf = javaText.indexOf("if (one)") + 2
        val secondIf = javaText.indexOf("if (two)") + 2

        assertEquals(
            javaText.indexOf("if (two)"),
            resolveSemanticNavigationTarget(provider, firstIf, SemanticNavigationTarget.NEXT_SIBLING),
        )
        assertEquals(
            javaText.indexOf("if (one)"),
            resolveSemanticNavigationTarget(provider, secondIf, SemanticNavigationTarget.PREVIOUS_SIBLING),
        )
        assertNull(
            "The first if has no previous semantic sibling",
            resolveSemanticNavigationTarget(provider, firstIf, SemanticNavigationTarget.PREVIOUS_SIBLING),
        )
    }

    fun testSemanticActionsMoveThePrimaryCaret() {
        val editor = configureJavaEditor()

        moveCaret(editor, javaText.indexOf("work();") + 2)
        perform(editor, "ZenCode.MoveToEnclosingMethod")
        assertEquals(javaText.indexOf("public void first"), editor.caretModel.primaryCaret.offset)

        moveCaret(editor, javaText.indexOf("public void first") + 2)
        perform(editor, "ZenCode.MoveToNextMethod")
        assertEquals(javaText.indexOf("public void second"), editor.caretModel.primaryCaret.offset)

        moveCaret(editor, javaText.indexOf("public void second") + 2)
        perform(editor, "ZenCode.MoveToEnclosingClass")
        assertEquals(javaText.indexOf("public class"), editor.caretModel.primaryCaret.offset)

        moveCaret(editor, javaText.indexOf("if (one)") + 2)
        perform(editor, "ZenCode.MoveToNextSemanticSibling")
        assertEquals(javaText.indexOf("if (two)"), editor.caretModel.primaryCaret.offset)

        moveCaret(editor, javaText.indexOf("if (two)") + 2)
        perform(editor, "ZenCode.MoveToPreviousSemanticSibling")
        assertEquals(javaText.indexOf("if (one)"), editor.caretModel.primaryCaret.offset)
    }

    fun testSemanticActionsAreEnabledWithPsi() {
        val editor = configureJavaEditor()
        val action = ActionManager.getInstance().getAction("ZenCode.MoveToEnclosingMethod")
        assertNotNull(action)
        val event = event(action!!, editor)

        action.update(event)

        assertTrue("Java files must enable the semantic actions", event.presentation.isEnabled)
    }

    fun testSemanticActionsAreDisabledWithoutPsi() {
        myFixture.configureByText("Example.txt", "fun main() {\n    work()\n}\n")
        val editor = myFixture.editor as EditorEx
        val action = ActionManager.getInstance().getAction("ZenCode.MoveToEnclosingMethod")
        assertNotNull(action)
        val event = event(action!!, editor)

        action.update(event)

        assertFalse("Textual files must keep the semantic actions disabled", event.presentation.isEnabled)
    }

    private fun configureJavaEditor(): EditorEx {
        myFixture.configureByText("Example.java", javaText)
        return myFixture.editor as EditorEx
    }

    private fun provider(editor: EditorEx): ScopeProvider {
        val analysis = ScopeAnalysis.create(editor, tabSize = 4, allowedOpeners = setOf('{', '(', '['))
        assertEquals(ScopeSource.PSI, analysis.provider.source)
        return analysis.provider
    }

    private fun moveCaret(editor: EditorEx, offset: Int) {
        editor.caretModel.moveToOffset(offset)
    }

    private fun perform(editor: EditorEx, actionId: String) {
        val action = ActionManager.getInstance().getAction(actionId)
        assertNotNull("Missing action $actionId", action)
        action!!.actionPerformed(event(action, editor))
    }

    private fun event(action: AnAction, editor: EditorEx): AnActionEvent {
        val context = SimpleDataContext.getSimpleContext(CommonDataKeys.EDITOR, editor)
        return AnActionEvent.createEvent(
            action,
            context,
            null,
            "ZenCodeTest",
            ActionUiKind.NONE,
            null,
        )
    }
}
