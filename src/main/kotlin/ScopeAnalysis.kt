package com.access

import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.progress.ProgressManager

/**
 * Everything needed to resolve a guide for one document snapshot.
 *
 * The controller keeps one analysis while the document stamp, tab size, allowed
 * scope types and file identity stay unchanged. Reusing it preserves the
 * [TextBracketIndex] built by [BracketScanner], so caret movements and repeated
 * updates no longer rescan the document from offset 0.
 */
internal class ScopeAnalysis(
    val detector: ScopeDetector,
    val textualProvider: ScopeProvider,
    val provider: ScopeProvider,
) {
    companion object {
        fun create(
            editor: EditorEx,
            tabSize: Int,
            allowedOpeners: Set<Char>,
        ): ScopeAnalysis {
            ProgressManager.checkCanceled()
            val document = editor.document
            val chars = document.charsSequence
            val lines = DocumentLineMap(document)
            val brackets = BracketScanner(editor, chars, lines)
            val cancellation = CancellationChecker { ProgressManager.checkCanceled() }
            val detector = ScopeDetector(
                chars,
                lines,
                brackets,
                tabSize,
                allowedOpeners,
                cancellation,
            )
            val textualProvider = TextualScopeProvider(detector, chars, lines, tabSize, cancellation)
            val provider = ScopeProviderRegistry.create(
                ScopeProviderContext(
                    editor = editor,
                    document = document,
                    textualProvider = textualProvider,
                ),
            )
            ProgressManager.checkCanceled()
            return ScopeAnalysis(
                detector = detector,
                textualProvider = textualProvider,
                provider = provider,
            )
        }
    }
}
