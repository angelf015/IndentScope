package com.access

/**
 * Textual implementation of [ScopeProvider]. It adapts the existing
 * [ScopeDetector] without changing the guide geometry or the detector behavior.
 *
 * The detector resolves a scope and its ancestors from a caret line. It does not
 * expose children or real siblings, so those capabilities are reported as false
 * and the default empty results are used until a PSI provider is available.
 */
internal class TextualScopeProvider(
    private val detector: ScopeDetector,
    private val chars: CharSequence,
    private val lines: LineMap,
) : ScopeProvider {

    override val source: ScopeSource = ScopeSource.TEXTUAL

    override val capabilities: ScopeCapabilities = ScopeCapabilities(
        classification = false,
        ancestors = true,
        children = false,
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
    }
}
