package com.access

/**
 * Semantic category of a scope. The textual provider cannot classify scopes
 * reliably, so it returns [UNKNOWN]; PSI providers fill the specific kind.
 */
internal enum class ScopeKind {
    FILE,
    CLASS,
    METHOD,
    CONSTRUCTOR,
    LAMBDA,
    IF,
    ELSE,
    LOOP,
    TRY,
    CATCH,
    FINALLY,
    SWITCH,
    BLOCK,
    ARGUMENT_LIST,
    INDEX_OR_ARRAY,
    UNKNOWN,
}

/**
 * Half-open document range. All offsets refer to the same document snapshot as
 * the analysis that produced the scope.
 */
internal data class OffsetRange(
    val start: Int,
    val endExclusive: Int,
) {
    init {
        require(start >= 0) { "start must be non-negative" }
        require(endExclusive >= start) { "endExclusive must be >= start" }
    }

    val length: Int
        get() = endExclusive - start

    fun contains(offset: Int): Boolean = offset in start until endExclusive

    fun isEmpty(): Boolean = endExclusive <= start
}

/** Where the scope information came from. */
internal enum class ScopeSource {
    TEXTUAL,
    PSI,
}

/**
 * How much the provider trusts the result. Textual scopes are useful for display
 * and navigation but are not precise enough for destructive edits.
 */
internal enum class ScopeQuality {
    EXACT,
    HEURISTIC,
}

/**
 * What a provider can answer. Consumers must check capabilities instead of
 * assuming that every provider supports every query.
 */
internal data class ScopeCapabilities(
    val classification: Boolean,
    val ancestors: Boolean,
    val children: Boolean,
    val siblings: Boolean,
    val editableRanges: Boolean,
)

/**
 * Semantic view of one scope. It is deliberately separate from [ScopeGuide]:
 * the guide describes line-based geometry for rendering, while this model
 * describes document ranges and hierarchy for navigation and future editing.
 */
internal data class SemanticScope(
    val kind: ScopeKind,
    val fullRange: OffsetRange,
    val source: ScopeSource,
    val quality: ScopeQuality = ScopeQuality.EXACT,
    val declarationRange: OffsetRange? = null,
    val bodyRange: OffsetRange? = null,
    val openingRange: OffsetRange? = null,
    val closingRange: OffsetRange? = null,
    val label: String? = null,
    val editableBody: Boolean = false,
)

/**
 * Common contract for scope resolution. The textual provider is the default;
 * optional PSI providers may add classification, children and editable ranges
 * without making language plugins mandatory.
 */
internal interface ScopeProvider {
    val source: ScopeSource

    val capabilities: ScopeCapabilities

    /** Scope that contains [offset], or null when the provider cannot resolve one. */
    fun scopeAt(offset: Int): SemanticScope?

    /** Enclosing scopes, from the immediate parent outwards. */
    fun ancestors(scope: SemanticScope): List<SemanticScope>

    fun parent(scope: SemanticScope): SemanticScope? = ancestors(scope).firstOrNull()

    fun children(scope: SemanticScope): List<SemanticScope> = emptyList()

    fun firstChild(scope: SemanticScope): SemanticScope? = children(scope).firstOrNull()

    fun previousSibling(scope: SemanticScope): SemanticScope? = null

    fun nextSibling(scope: SemanticScope): SemanticScope? = null
}
