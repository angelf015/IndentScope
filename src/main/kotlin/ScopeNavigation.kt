package com.access

import com.intellij.openapi.editor.Document

/**
 * Where a scope-navigation action should move the caret. The targets are resolved
 * from the same textual detector that paints the guide, so navigation never depends
 * on language-specific PSI.
 */
internal enum class ScopeNavigationTarget {
    START,
    END,
    PARENT,
    PREVIOUS_SIBLING,
    NEXT_SIBLING,
}

/**
 * Resolves the target offset for [target] in [document]. Returns null when the
 * caret has no scope, when the requested scope does not exist, or when there is no
 * sibling in that direction. The detector is built once by the caller so a single
 * navigation action scans the document at most once.
 */
internal fun resolveScopeNavigationTarget(
    document: Document,
    detector: ScopeDetector,
    caretLine: Int,
    target: ScopeNavigationTarget,
    tabSize: Int,
): Int? {
    if (document.lineCount == 0) return null
    val line = caretLine.coerceIn(0, document.lineCount - 1)
    val guides = detector.findGuides(line, NAVIGATION_SCOPE_LIMIT)
    val guide = guides.firstOrNull() ?: return null

    return when (target) {
        ScopeNavigationTarget.START -> firstNonWhitespaceOffset(document, guide.anchorLine)
        ScopeNavigationTarget.END -> scopeEndOffset(document, guide)
        ScopeNavigationTarget.PARENT -> guides.getOrNull(1)?.let {
            firstNonWhitespaceOffset(document, it.anchorLine)
        }
        ScopeNavigationTarget.PREVIOUS_SIBLING -> siblingAnchorOffset(
            document = document,
            detector = detector,
            guide = guide,
            parent = guides.getOrNull(1),
            forward = false,
            tabSize = tabSize,
        )
        ScopeNavigationTarget.NEXT_SIBLING -> siblingAnchorOffset(
            document = document,
            detector = detector,
            guide = guide,
            parent = guides.getOrNull(1),
            forward = true,
            tabSize = tabSize,
        )
    }
}

/**
 * Finds the previous or next scope that starts at the same indentation level inside
 * the parent scope. Candidate lines are pre-filtered by indentation and by the
 * presence of a token that can open a scope; the detector then confirms that the
 * line really starts a scope instead of being a plain statement.
 */
private fun siblingAnchorOffset(
    document: Document,
    detector: ScopeDetector,
    guide: ScopeGuide,
    parent: ScopeGuide?,
    forward: Boolean,
    tabSize: Int,
): Int? {
    val chars = document.charsSequence
    val currentIndent = leadingIndentColumns(document, chars, guide.anchorLine, tabSize) ?: return null
    val firstLine = (parent?.anchorLine ?: -1) + 1
    val lastLine = (parent?.endLine ?: document.lineCount) - 1
    if (firstLine > lastLine) return null

    if (forward) {
        val start = maxOf(guide.endLine + 1, firstLine)
        if (start > lastLine) return null
        for (line in start..lastLine) {
            siblingAnchorAt(document, chars, detector, line, currentIndent, tabSize)?.let { return it }
        }
    } else {
        val start = minOf(guide.anchorLine - 1, lastLine)
        if (start < firstLine) return null
        for (line in start downTo firstLine) {
            siblingAnchorAt(document, chars, detector, line, currentIndent, tabSize)?.let { return it }
        }
    }
    return null
}

private fun siblingAnchorAt(
    document: Document,
    chars: CharSequence,
    detector: ScopeDetector,
    line: Int,
    expectedIndent: Int,
    tabSize: Int,
): Int? {
    if (leadingIndentColumns(document, chars, line, tabSize) != expectedIndent) return null
    if (!mayOpenScope(chars, document.getLineStartOffset(line), document.getLineEndOffset(line))) return null

    val candidate = detector.findGuides(line, 1).firstOrNull() ?: return null
    if (candidate.anchorLine != line || candidate.endLine <= line) return null
    return firstNonWhitespaceOffset(document, line)
}

/**
 * Cheap pre-filter for sibling candidates. Every bracket-backed scope needs an
 * opening bracket on its anchor line and indentation-only scopes need a colon;
 * discarding other lines avoids running the detector on every statement.
 */
private fun mayOpenScope(chars: CharSequence, start: Int, end: Int): Boolean {
    for (offset in start until end) {
        when (chars[offset]) {
            '{', '(', '[', ':' -> return true
        }
    }
    return false
}

internal fun firstNonWhitespaceOffset(document: Document, line: Int): Int {
    val chars = document.charsSequence
    val lineStart = document.getLineStartOffset(line)
    val lineEnd = document.getLineEndOffset(line)
    var offset = lineStart
    while (offset < lineEnd && (chars[offset] == ' ' || chars[offset] == '\t')) offset++
    return offset
}

private fun lastNonWhitespaceOffset(document: Document, line: Int): Int {
    val chars = document.charsSequence
    val lineStart = document.getLineStartOffset(line)
    var offset = document.getLineEndOffset(line)
    while (offset > lineStart && (chars[offset - 1] == ' ' || chars[offset - 1] == '\t')) offset--
    return offset
}

private fun scopeEndOffset(document: Document, guide: ScopeGuide): Int =
    if (guide.endsAtClosingLine) {
        lastNonWhitespaceOffset(document, guide.endLine)
            .coerceAtLeast(document.getLineStartOffset(guide.endLine))
    } else {
        // Indentation-only scopes have no closing bracket: the end of the scope is
        // the end of its last body line.
        document.getLineEndOffset(guide.endLine)
    }

private fun leadingIndentColumns(
    document: Document,
    chars: CharSequence,
    line: Int,
    tabSize: Int,
): Int? {
    val start = document.getLineStartOffset(line)
    val end = document.getLineEndOffset(line)
    var offset = start
    var columns = 0
    while (offset < end) {
        when (chars[offset]) {
            ' ' -> columns++
            '\t' -> columns += tabSize - columns % tabSize
            else -> return columns
        }
        offset++
    }
    return null
}

/** Enough scopes for the current guide and its immediate parent. */
private const val NAVIGATION_SCOPE_LIMIT = 2
