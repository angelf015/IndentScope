package com.access

import com.intellij.openapi.Disposable
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.project.Project

/**
 * Shared state for every editor feature attached to one editor. The context keeps
 * the editor, the effective settings and the cached scope analysis in one place so
 * new features can reuse the same document scan instead of creating their own.
 */
internal class EditorFeatureContext(
    val editor: EditorEx,
    val project: Project? = editor.project,
    val settings: IndentScopeSettings = IndentScopeSettings.getInstance(),
) {
    val analysis: ScopeAnalysisCache = ScopeAnalysisCache(editor)

    fun state(): IndentScopeSettings.State = settings.stateFor(project)

    fun isEnabled(): Boolean = state().enabled
}

/**
 * Minimal contract for a feature that lives alongside one editor. Features are
 * created by [FeatureRegistry], receive settings and lifecycle notifications, and
 * must release their listeners and highlighters in [dispose].
 *
 * New features are disabled by default. A feature that cannot work in the current
 * editor or language must report it from [isAvailable] instead of throwing.
 */
internal interface EditorFeature : Disposable {
    val id: String

    val isEnabledByDefault: Boolean
        get() = false

    fun isAvailable(context: EditorFeatureContext): Boolean = true

    fun onEditorCreated(context: EditorFeatureContext) {}

    fun onSettingsChanged(context: EditorFeatureContext) {}

    fun onCaretChanged(context: EditorFeatureContext) {}

    fun onDocumentChanged(context: EditorFeatureContext) {}

    /**
     * Called when the IDE's own "Show indent guides" option changes. Most features
     * ignore it; the active-scope guide uses it to keep its native-guide policy in
     * sync.
     */
    fun onExternalIndentGuidesChanged() {}
}

internal fun interface EditorFeatureFactory {
    fun create(context: EditorFeatureContext): EditorFeature
}
