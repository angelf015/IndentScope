package com.access

import com.intellij.ide.plugins.PluginManagerCore
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.progress.ProcessCanceledException

/**
 * Input for optional provider factories. The core passes only editor state and
 * the textual fallback, never a PSI element.
 */
internal class ScopeProviderContext(
    val editor: EditorEx,
    val document: Document,
    val textualProvider: ScopeProvider,
)

/**
 * Factory contract for optional language providers. The Java factory lives in
 * the main artifact but is only referenced when the Java plugin is loaded; the
 * optional descriptor keeps the dependency soft.
 */
internal interface ScopeProviderFactory {
    fun create(context: ScopeProviderContext): ScopeProvider?
}

/**
 * Selects the provider for the current document. Java PSI is used only when the
 * Java plugin is loaded and the document resolves to a `PsiJavaFile`; every
 * failure keeps the textual provider. No custom extension point is required, so
 * the selection also works in the platform test harness.
 */
internal object ScopeProviderRegistry {
    private val LOG = Logger.getInstance(ScopeProviderRegistry::class.java)

    fun create(context: ScopeProviderContext): ScopeProvider =
        create(context) { javaPluginAvailable() }

    internal fun create(context: ScopeProviderContext, javaAvailable: () -> Boolean): ScopeProvider {
        if (javaAvailable()) {
            try {
                JavaScopeProviderFactory().create(context)?.let { return it }
            } catch (e: ProcessCanceledException) {
                throw e
            } catch (e: Exception) {
                LOG.warn("ZenCode: optional Java scope provider failed; using textual fallback", e)
            } catch (e: LinkageError) {
                LOG.warn("ZenCode: Java PSI classes are unavailable; using textual fallback", e)
            }
        }

        return context.textualProvider
    }

    private fun javaPluginAvailable(): Boolean =
        PluginManagerCore.isLoaded(PluginManagerCore.JAVA_PLUGIN_ID) &&
            !PluginManagerCore.isDisabled(PluginManagerCore.JAVA_PLUGIN_ID)
}
