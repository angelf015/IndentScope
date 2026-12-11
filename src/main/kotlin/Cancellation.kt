package com.access

/**
 * Cancellation hook for the pure detector and the lexical index. The platform
 * wrappers pass `ProgressManager::checkCanceled`; pure tests and benchmarks keep
 * the no-op default.
 */
internal fun interface CancellationChecker {
    fun checkCanceled()
}

internal object NoCancellation : CancellationChecker {
    override fun checkCanceled() = Unit
}
