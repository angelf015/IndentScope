package com.access

import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.ex.EditorEx

class ScopeAnalysisCacheTest : IndentScopePlatformTestBase() {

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
}
