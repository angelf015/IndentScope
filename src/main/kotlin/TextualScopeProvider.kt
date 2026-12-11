package com.access

/**
 * Textual implementation of [ScopeProvider]. It adapts the existing
 * [ScopeDetector] without changing the guide geometry or the detector behavior.
 *
 * The detector resolves a scope and its ancestors from a caret line. Direct
 * children are reconstructed from indentation and opener tokens; real siblings
 * and editable ranges remain unsupported.
 */
internal class TextualScopeProvider(
    private val detector: ScopeDetector,
    private val chars: CharSequence,
    private val lines: LineMap,
    private val tabSize: Int,
    private val cancellation: CancellationChecker = NoCancellation,
) : ScopeProvider {

    override val source: ScopeSource = ScopeSource.TEXTUAL

    override val capabilities: ScopeCapabilities = ScopeCapabilities(
        classification = false,
        ancestors = true,
        children = true,
        siblings = false,
        editableRanges = false,
    )

    override fun scopeAt(offset: Int): SemanticScope? {
        val line = lines.lineNumber(offset)
        return detector.findGuide(line)?.toSemanticScope()
    }

    override fun ancestors(scope: SemanticScope): List<SemanticScope> {
        val line = lines.lineNumber(scope.fullRange.start)
        val guides = detector.findGuides(line, MAX_ANCESTORS)
        val currentIndex = guides.indexOfFirst { it.sameRangeAs(scope) }
        val ancestors = if (currentIndex >= 0) guides.drop(currentIndex + 1) else guides
        return ancestors.mapNotNull { it.toSemanticScope() }
    }

    override fun children(scope: SemanticScope): List<SemanticScope> =
        findChildren(scope, stopAfterFirst = false)

    override fun firstChild(scope: SemanticScope): SemanticScope? =
        findChildren(scope, stopAfterFirst = true).firstOrNull()

    /**
     * Direct children are scopes whose opener line is inside [scope] and whose
     * immediate parent is [scope]. The indentation and opener-token filters keep
     * the scan cheap; the detector confirms the actual parent.
     */
    private fun findChildren(scope: SemanticScope, stopAfterFirst: Boolean): List<SemanticScope> {
        val startLine = lines.lineNumber(scope.fullRange.start)
        val lastOffset = (scope.fullRange.endExclusive - 1).coerceAtLeast(scope.fullRange.start)
        val endLine = lines.lineNumber(lastOffset)
        if (endLine <= startLine) return emptyList()

        val parentIndent = leadingIndentColumns(startLine) ?: return emptyList()
        val result = mutableListOf<SemanticScope>()
        for (line in startLine + 1 until endLine) {
            if ((line and LINE_CANCEL_MASK) == 0) cancellation.checkCanceled()
            val indent = leadingIndentColumns(line) ?: continue
            if (indent <= parentIndent) continue
            val lineStart = lines.lineStartOffset(line)
            val lineEnd = lines.lineEndOffset(line)
            if (!mayOpenScope(lineStart, lineEnd)) continue

            val guides = detector.findGuides(line, 2)
            val candidate = guides.firstOrNull() ?: continue
            if (candidate.anchorLine != line) continue
            val parent = guides.getOrNull(1) ?: continue
            if (!parent.sameRangeAs(scope)) continue

            val child = candidate.toSemanticScope() ?: continue
            if (result.none { it.fullRange == child.fullRange }) {
                result += child
                if (stopAfterFirst) return result
            }
        }
        return result
    }

    private fun leadingIndentColumns(line: Int): Int? {
        val start = lines.lineStartOffset(line)
        val end = lines.lineEndOffset(line)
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

    private fun mayOpenScope(start: Int, end: Int): Boolean {
        for (offset in start until end) {
            when (chars[offset]) {
                '{', '(', '[', ':' -> return true
            }
        }
        return false
    }

    private fun ScopeGuide.toSemanticScope(): SemanticScope? {
        val start = firstNonWhitespaceOffset(anchorLine)
        val end = lines.lineEndOffset(endLine)
        if (end <= start) return null

        return SemanticScope(
            kind = ScopeKind.UNKNOWN,
            fullRange = OffsetRange(start, end),
            source = ScopeSource.TEXTUAL,
            quality = ScopeQuality.HEURISTIC,
            editableBody = false,
        )
    }

    private fun ScopeGuide.sameRangeAs(scope: SemanticScope): Boolean {
        val start = firstNonWhitespaceOffset(anchorLine)
        val end = lines.lineEndOffset(endLine)
        return start == scope.fullRange.start && end == scope.fullRange.endExclusive
    }

    private fun firstNonWhitespaceOffset(line: Int): Int {
        val start = lines.lineStartOffset(line)
        val end = lines.lineEndOffset(line)
        var offset = start
        while (offset < end && chars[offset].isWhitespace()) offset++
        return offset
    }

    private companion object {
        const val MAX_ANCESTORS = 64
        const val LINE_CANCEL_MASK = 0x3FF
    }
}
