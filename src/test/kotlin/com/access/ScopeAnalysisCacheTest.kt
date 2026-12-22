package com.access

import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.psi.PsiElement
import org.junit.Assert.assertTrue
import org.junit.Assert.fail

class ScopeAnalysisCacheTest : IndentScopePlatformTestBase() {

    private class TestCancellation : RuntimeException()

    fun testRepeatedRequestsReuseOneAnalysis() {
        val editor = configureBlockEditor()
        val cache = ScopeAnalysisCache(editor)

        val first = cache.get(tabSize = 4, openers = setOf('{'))
        val second = cache.get(tabSize = 4, openers = setOf('{'))

        assertSame("The same snapshot must reuse the cached analysis", first, second)
        assertEquals("A single scan per snapshot", 1, cache.analysisBuilds)
    }

    fun testTabSizeChangeInvalidatesTheAnalysis() {
        val editor = configureBlockEditor()
        val cache = ScopeAnalysisCache(editor)

        cache.get(tabSize = 4, openers = setOf('{'))
        cache.get(tabSize = 8, openers = setOf('{'))

        assertEquals("A different tab size needs a new detector", 2, cache.analysisBuilds)
    }

    fun testDocumentChangeInvalidatesTheAnalysis() {
        val editor = configureBlockEditor()
        val cache = ScopeAnalysisCache(editor)

        cache.get(tabSize = 4, openers = setOf('{'))
        val document = editor.document
        WriteCommandAction.runWriteCommandAction(project) {
            document.insertString(document.getLineEndOffset(0), "\n// changed")
        }
        cache.get(tabSize = 4, openers = setOf('{'))

        assertEquals("A modified document needs a new analysis", 2, cache.analysisBuilds)
    }

    fun testAnalysisExposesTheTextualProvider() {
        val editor = configureBlockEditor()
        val analysis = ScopeAnalysis.create(editor, tabSize = 4, allowedOpeners = setOf('{'))
        val provider = analysis.textualProvider

        assertSame("The selected provider is the textual provider", analysis.textualProvider, analysis.provider)
        assertEquals(ScopeSource.TEXTUAL, provider.source)
        val scope = provider.scopeAt(editor.document.getLineStartOffset(2) + 8)
        assertNotNull("The provider must resolve the scope at the caret", scope)
        assertEquals(ScopeKind.UNKNOWN, scope!!.kind)
        assertEquals(ScopeQuality.HEURISTIC, scope.quality)
    }

    fun testCanceledAnalysisIsNotCached() {
        val editor = configureBlockEditor()
        var attempts = 0
        val cache = ScopeAnalysisCache(editor) { current, tabSize, openers ->
            attempts++
            if (attempts == 1) throw TestCancellation()
            ScopeAnalysis.create(current, tabSize, openers)
        }

        try {
            cache.get(tabSize = 4, openers = setOf('{'))
            fail("The first analysis must be canceled")
        } catch (_: TestCancellation) {
            assertEquals("A canceled analysis must not count as a build", 0, cache.analysisBuilds)
        }

        val analysis = cache.get(tabSize = 4, openers = setOf('{'))
        assertNotNull("The cache must recover after cancellation", analysis)
        assertEquals("Only the successful build is counted", 1, cache.analysisBuilds)
        assertEquals(2, attempts)
    }

    fun testGuideAndHighlightShareTheSameCacheKey() {
        val editor: EditorEx = configureBlockEditor()
        val cache = ScopeAnalysisCache(editor)
        val openers = setOf('{', '(', '[')

        val guideAnalysis = cache.get(tabSize = 4, openers = openers)
        val highlightAnalysis = cache.get(tabSize = 4, openers = openers)

        assertSame(
            "Both features must read the same analysis for the same snapshot and settings",
            guideAnalysis,
            highlightAnalysis,
        )
        assertEquals(1, cache.analysisBuilds)
    }

    fun testCachedAnalysisDoesNotRetainPsiElements() {
        listOf(BracketScanner::class.java, JavaScopeProvider::class.java).forEach { type ->
            val leaking = type.declaredFields.filter { PsiElement::class.java.isAssignableFrom(it.type) }
            assertTrue(
                "${type.simpleName} must not retain PSI fields: ${leaking.map { it.name }}",
                leaking.isEmpty(),
            )
        }
    }

    fun testUpdateDelayWaitsForPendingRebuildsOnLargeDocuments() {
        myFixture.configureByText("Example.txt", "line\n".repeat(20_000))
        val editor = myFixture.editor as EditorEx
        val document = editor.document
        val cache = ScopeAnalysisCache(editor)

        assertEquals("Without an analysis the next refresh rebuilds", 40, cache.updateDelayMs(document, baseDelayMs = 20))

        cache.get(tabSize = 4, openers = setOf('{'))
        assertEquals("A fresh analysis keeps the base delay", 20, cache.updateDelayMs(document, baseDelayMs = 20))

        WriteCommandAction.runWriteCommandAction(project) {
            document.insertString(0, "x")
        }
        assertEquals("An edit makes the next refresh rebuild", 40, cache.updateDelayMs(document, baseDelayMs = 20))
    }
}
