package com.access

import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.psi.PsiDocumentManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import kotlin.system.measureTimeMillis

class SemanticScopeStressTest : IndentScopePlatformTestBase() {

    fun testLargeJavaClassNavigationAndCacheStayBounded() {
        val methodCount = 300
        val text = buildString {
            append("public class Large {\n")
            repeat(methodCount) { index ->
                append("    public void method$index() {\n")
                append("        if (ready) {\n")
                append("            work();\n")
                append("        }\n")
                append("    }\n")
            }
            append("}\n")
        }
        myFixture.configureByText("Large.java", text)
        val editor = myFixture.editor as EditorEx
        val cache = ScopeAnalysisCache(editor)
        val openers = setOf('{', '(', '[')

        val first = cache.get(tabSize = 4, openers = openers)
        assertEquals(ScopeSource.PSI, first.provider.source)
        val classScope = requireNotNull(first.provider.scopeAt(text.indexOf("public class Large") + 2))
        val methods = first.provider.children(classScope).filter { it.kind == ScopeKind.METHOD }
        assertEquals("All methods must be visible", methodCount, methods.size)

        var current: SemanticScope? = methods.first()
        var visited = 1
        while (true) {
            val next = first.provider.nextSibling(current!!) ?: break
            if (next.kind != ScopeKind.METHOD) break
            visited++
            current = next
        }
        assertEquals("The sibling chain must reach every method", methodCount, visited)

        val elapsedMs = measureTimeMillis {
            var offset = methods.first().fullRange.start
            var moves = 0
            while (true) {
                val target = resolveSemanticNavigationTarget(
                    first.provider,
                    offset,
                    SemanticNavigationTarget.NEXT_METHOD,
                ) ?: break
                offset = target
                moves++
            }
            assertEquals("Every method must have a next target", methodCount - 1, moves)
        }
        assertTrue("Semantic navigation over $methodCount methods took ${elapsedMs}ms", elapsedMs < 5_000)

        assertSame("An unchanged document must reuse the stress analysis", first, cache.get(4, openers))
        assertEquals(1, cache.analysisBuilds)

        WriteCommandAction.runWriteCommandAction(project) {
            editor.document.insertString(0, "// stress\n")
        }
        PsiDocumentManager.getInstance(project).commitDocument(editor.document)
        val second = cache.get(tabSize = 4, openers = openers)
        assertNotSame("The edit must invalidate the analysis", first, second)
        assertEquals(2, cache.analysisBuilds)
        assertEquals(ScopeSource.PSI, second.provider.source)

        val edited = editor.document.text
        val editedClass = requireNotNull(second.provider.scopeAt(edited.indexOf("public class Large") + 2))
        val editedMethods = second.provider.children(editedClass).filter { it.kind == ScopeKind.METHOD }
        assertEquals("The rebuilt analysis must keep every method", methodCount, editedMethods.size)
    }
}
