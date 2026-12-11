package com.access

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.util.PsiModificationTracker
import com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtIfExpression
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue

/**
 * Runtime proof for the Kotlin PSI decision. It parses a Kotlin file with the
 * bundled Kotlin plugin and checks the syntax tree and its modification tracker.
 * It does not add a Kotlin provider to production.
 */
class KotlinPsiSpikeTest : IndentScopePlatformTestBase() {

    fun testKotlinPsiIsAvailableAtRuntime() {
        val text = """
            class Example {
                fun run() {
                    if (ready) {
                        work()
                    }
                }
            }
        """.trimIndent() + "\n"
        myFixture.configureByText("Example.kt", text)
        val editor = myFixture.editor as EditorEx
        val document = editor.document

        val file = ApplicationManager.getApplication().runReadAction<KtFile?, RuntimeException> {
            PsiDocumentManager.getInstance(project).getPsiFile(document) as? KtFile
        }
        assertNotNull("Kotlin PSI must resolve a .kt file", file)
        val ktFile = file!!

        val klass = ApplicationManager.getApplication().runReadAction<KtClass?, RuntimeException> {
            ktFile.declarations.filterIsInstance<KtClass>().firstOrNull()
        }
        val function = ApplicationManager.getApplication().runReadAction<KtNamedFunction?, RuntimeException> {
            PsiTreeUtil.findChildOfType(ktFile, KtNamedFunction::class.java)
        }
        val ifExpression = ApplicationManager.getApplication().runReadAction<KtIfExpression?, RuntimeException> {
            PsiTreeUtil.findChildOfType(ktFile, KtIfExpression::class.java)
        }

        assertNotNull("Kotlin PSI must expose classes", klass)
        assertNotNull("Kotlin PSI must expose named functions", function)
        assertNotNull("Kotlin PSI must expose control-flow expressions", ifExpression)
        assertEquals("Example", klass!!.name)
        assertEquals("run", function!!.name)
        assertTrue("The function must expose its body", function.bodyBlockExpression != null)
        assertTrue("The if expression must expose its condition", ifExpression!!.condition != null)

        val before = PsiModificationTracker.getInstance(project).modificationCount
        WriteCommandAction.runWriteCommandAction(project) {
            document.insertString(0, "// runtime spike\n")
        }
        PsiDocumentManager.getInstance(project).commitDocument(document)
        val after = PsiModificationTracker.getInstance(project).modificationCount

        assertTrue("Kotlin PSI must participate in PSI invalidation", after > before)
    }
}
