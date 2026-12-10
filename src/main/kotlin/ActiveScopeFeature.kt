package com.access

/**
 * First editor feature: the current-scope indent guide. It wraps the existing
 * controller without changing its behavior, so the feature registry can be added
 * before any new visual feature.
 */
internal class ActiveScopeFeature(
    context: EditorFeatureContext,
) : EditorFeature {
    override val id: String = ID
    override val isEnabledByDefault: Boolean = true

    private val controller = CurrentScopeIndentGuideController(context.editor, context.analysis)

    override fun onEditorCreated(context: EditorFeatureContext) {
        controller.onSettingsChanged()
    }

    override fun onSettingsChanged(context: EditorFeatureContext) {
        controller.onSettingsChanged()
    }

    override fun onExternalIndentGuidesChanged() {
        controller.onExternalIndentGuidesChanged()
    }

    override fun dispose() {
        controller.dispose()
    }

    companion object {
        const val ID = "active-scope"
    }
}

internal object ActiveScopeFeatureFactory : EditorFeatureFactory {
    override fun create(context: EditorFeatureContext): EditorFeature = ActiveScopeFeature(context)
}
