package com.access

import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.progress.ProgressManager
import com.intellij.psi.util.PsiModificationTracker

/**
 * Per-editor cache for [ScopeAnalysis]. The analysis owns the bracket index, so
 * keeping one instance while the document snapshot, tab size, enabled scope types,
 * file identity and PSI modification count stay unchanged lets every feature share
 * the same scan.
 */
internal class ScopeAnalysisCache(
    private val editor: EditorEx,
    private val analysisFactory: (EditorEx, Int, Set<Char>) -> ScopeAnalysis =
        { current, tabSize, openers -> ScopeAnalysis.create(current, tabSize, openers) },
) {
    private var cached: ScopeAnalysis? = null
    private var cachedStamp = Long.MIN_VALUE
    private var cachedTabSize = -1
    private var cachedOpeners: Set<Char> = emptySet()
    private var cachedFileKey: String? = null
    private var cachedPsiStamp = -1L

    /** Number of analyses built. Tests use it to prove that features share one scan. */
    internal var analysisBuilds: Int = 0
        private set

    fun get(tabSize: Int, openers: Set<Char>): ScopeAnalysis {
        ProgressManager.checkCanceled()
        val document = editor.document
        val stamp = document.modificationStamp
        val fileKey = editor.virtualFile?.let { "${it.fileType.name}:${it.name}" }
        val current = cached
        // Only PSI-backed analyses depend on PSI invalidation. Textual editors
        // keep their cache across unrelated PSI changes in the project. The first
        // request has no provider yet, so it reads the stamp to seed the cache.
        val requiresPsiStamp = current == null || current.provider.source == ScopeSource.PSI
        val psiStamp = if (requiresPsiStamp) {
            editor.project
                ?.takeIf { !it.isDisposed }
                ?.let { PsiModificationTracker.getInstance(it).modificationCount }
                ?: 0L
        } else {
            0L
        }
        if (current != null &&
            stamp == cachedStamp &&
            tabSize == cachedTabSize &&
            openers == cachedOpeners &&
            fileKey == cachedFileKey &&
            (!requiresPsiStamp || psiStamp == cachedPsiStamp)
        ) {
            return current
        }

        val analysis = analysisFactory(editor, tabSize, openers)
        ProgressManager.checkCanceled()
        analysisBuilds++
        cached = analysis
        cachedStamp = stamp
        cachedTabSize = tabSize
        cachedOpeners = openers
        cachedFileKey = fileKey
        cachedPsiStamp = if (analysis.provider.source == ScopeSource.PSI) psiStamp else 0L
        return analysis
    }

    /**
     * Delay before the scopes are refreshed. When the next request has to rebuild the
     * analysis, the rebuild walks the whole document, so a large file waits for a
     * typing pause instead of rebuilding after every keystroke.
     */
    fun updateDelayMs(document: Document, baseDelayMs: Int): Int {
        val rebuildPending = cached == null || cachedStamp != document.modificationStamp
        return if (rebuildPending) rebuildDelayMs(document.lineCount, baseDelayMs) else baseDelayMs
    }
}

/**
 * Grows the wait with the document size: one millisecond per [LINES_PER_REBUILD_DELAY_MS]
 * lines, never shorter than [baseDelayMs] and never longer than [MAX_REBUILD_DELAY_MS].
 */
internal fun rebuildDelayMs(lineCount: Int, baseDelayMs: Int): Int =
    (lineCount / LINES_PER_REBUILD_DELAY_MS).coerceIn(baseDelayMs, MAX_REBUILD_DELAY_MS)

private const val LINES_PER_REBUILD_DELAY_MS = 500
private const val MAX_REBUILD_DELAY_MS = 200
