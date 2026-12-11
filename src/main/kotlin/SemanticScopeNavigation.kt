package com.access

/**
 * Semantic navigation targets that require a PSI provider. Textual navigation
 * keeps its existing [ScopeNavigationTarget] actions; these targets are disabled
 * when the active provider is textual.
 */
internal enum class SemanticNavigationTarget {
    ENCLOSING_METHOD,
    PREVIOUS_METHOD,
    NEXT_METHOD,
    ENCLOSING_CLASS,
    PREVIOUS_SIBLING,
    NEXT_SIBLING,
}

/**
 * Resolves a semantic navigation target from [offset]. The caller must pass a
 * provider that supports classification and ancestors; otherwise the result is
 * null and the action stays a no-op.
 */
internal fun resolveSemanticNavigationTarget(
    provider: ScopeProvider,
    offset: Int,
    target: SemanticNavigationTarget,
): Int? {
    val scope = provider.scopeAt(offset) ?: return null
    return when (target) {
        SemanticNavigationTarget.ENCLOSING_METHOD ->
            enclosing(provider, scope, METHOD_KINDS)?.fullRange?.start

        SemanticNavigationTarget.ENCLOSING_CLASS ->
            enclosing(provider, scope, CLASS_KINDS)?.fullRange?.start

        SemanticNavigationTarget.PREVIOUS_METHOD ->
            methodSibling(provider, scope, forward = false)?.fullRange?.start

        SemanticNavigationTarget.NEXT_METHOD ->
            methodSibling(provider, scope, forward = true)?.fullRange?.start

        SemanticNavigationTarget.PREVIOUS_SIBLING ->
            provider.previousSibling(scope)?.fullRange?.start

        SemanticNavigationTarget.NEXT_SIBLING ->
            provider.nextSibling(scope)?.fullRange?.start
    }
}

private fun enclosing(
    provider: ScopeProvider,
    scope: SemanticScope,
    kinds: Set<ScopeKind>,
): SemanticScope? {
    if (scope.kind in kinds) return scope
    return provider.ancestors(scope).firstOrNull { it.kind in kinds }
}

private fun methodSibling(
    provider: ScopeProvider,
    scope: SemanticScope,
    forward: Boolean,
): SemanticScope? {
    val method = enclosing(provider, scope, METHOD_KINDS) ?: return null
    val owner = enclosing(provider, method, CLASS_KINDS) ?: return null
    val methods = provider.children(owner)
        .filter { it.kind == ScopeKind.METHOD || it.kind == ScopeKind.CONSTRUCTOR }
        .sortedBy { it.fullRange.start }
    val index = methods.indexOfFirst { it.fullRange == method.fullRange }
    if (index < 0) return null
    return if (forward) methods.getOrNull(index + 1) else methods.getOrNull(index - 1)
}

private val METHOD_KINDS = setOf(ScopeKind.METHOD, ScopeKind.CONSTRUCTOR)
private val CLASS_KINDS = setOf(ScopeKind.CLASS)
