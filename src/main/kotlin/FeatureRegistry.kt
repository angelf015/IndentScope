package com.access

import com.intellij.openapi.Disposable
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.progress.ProcessCanceledException

/**
 * Creates the feature set for one editor and isolates feature failures. A broken
 * feature must never prevent the active-scope guide from working.
 */
internal class FeatureRegistry(
    private val factories: List<EditorFeatureFactory> = DEFAULT_FACTORIES,
) {
    fun create(context: EditorFeatureContext): EditorFeatureSet {
        val features = factories.mapNotNull { factory ->
            try {
                val feature = factory.create(context)
                if (feature.isAvailable(context)) {
                    feature
                } else {
                    feature.dispose()
                    null
                }
            } catch (e: ProcessCanceledException) {
                throw e
            } catch (e: Exception) {
                LOG.warn("ZenCode: failed to create an editor feature", e)
                null
            }
        }
        return EditorFeatureSet(context, features)
    }

    companion object {
        private val LOG = Logger.getInstance(FeatureRegistry::class.java)
        private val DEFAULT_FACTORIES: List<EditorFeatureFactory> = listOf(
            ActiveScopeFeatureFactory,
            ScopeHighlightFeatureFactory,
        )
    }
}

/**
 * Features attached to one editor. The set owns their lifecycle and turns a failure
 * in one feature into a logged warning instead of an exception that reaches the
 * editor event loop.
 */
internal class EditorFeatureSet(
    val context: EditorFeatureContext,
    val features: List<EditorFeature>,
) : Disposable {
    private var disposed = false

    fun onEditorCreated() = forEachFeature { it.onEditorCreated(context) }

    fun onSettingsChanged() = forEachFeature { it.onSettingsChanged(context) }

    fun onCaretChanged() = forEachFeature { it.onCaretChanged(context) }

    fun onDocumentChanged() = forEachFeature { it.onDocumentChanged(context) }

    fun onExternalIndentGuidesChanged() = forEachFeature { it.onExternalIndentGuidesChanged() }

    fun hasFeature(id: String): Boolean = features.any { it.id == id }

    inline fun <reified T : EditorFeature> findFeature(): T? = features.filterIsInstance<T>().firstOrNull()

    override fun dispose() {
        if (disposed) return
        disposed = true
        features.forEach { feature ->
            try {
                feature.dispose()
            } catch (e: ProcessCanceledException) {
                throw e
            } catch (e: Exception) {
                LOG.warn("ZenCode: failed to dispose feature ${feature.id}", e)
            }
        }
    }

    private inline fun forEachFeature(action: (EditorFeature) -> Unit) {
        if (disposed) return
        features.forEach { feature ->
            try {
                action(feature)
            } catch (e: ProcessCanceledException) {
                throw e
            } catch (e: Exception) {
                LOG.warn("ZenCode: feature ${feature.id} failed", e)
            }
        }
    }

    private companion object {
        private val LOG = Logger.getInstance(EditorFeatureSet::class.java)
    }
}
