package com.access

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.editor.ex.EditorSettingsExternalizable
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import java.beans.PropertyChangeListener
import java.util.concurrent.ConcurrentHashMap

/**
 * Application-level owner of the editor features. It keeps one feature set per
 * editor and coordinates the global toggle with the native indent-guide setting.
 *
 * The feature map is concurrent because editor lifecycle events can arrive from
 * different platform threads, but every operation that touches an editor (markup
 * model, settings) is confined to the EDT by the public methods below.
 */
@Service(Service.Level.APP)
class IndentScopeService : Disposable {

    private val featureSets = ConcurrentHashMap<EditorEx, EditorFeatureSet>()
    private val featureRegistry = FeatureRegistry()
    private val messageBusConnection = ApplicationManager.getApplication().messageBus.connect(this)
    private val listenerDisposable = Disposer.newDisposable("IndentScopeService")
    private val externalIndentGuidesListener = PropertyChangeListener { event ->
        if (event.propertyName ==
            EditorSettingsExternalizable.PropNames.PROP_IS_INDENT_GUIDES_SHOWN
        ) {
            onExternalIndentGuidesChanged()
        }
    }

    @Volatile
    private var disposed = false
    private val settings: IndentScopeSettings
        get() = IndentScopeSettings.getInstance()

    init {
        messageBusConnection.subscribe(
            IndentScopeSettingsListener.TOPIC,
            object : IndentScopeSettingsListener {
                override fun settingsChanged() {
                    onSettingsChanged()
                }
            },
        )

        // The IDE's "Show indent guides" option can change while the plugin is
        // active. React after the platform has refreshed every editor's local
        // setting, so the plugin's native-guide policy is never left in a stale state.
        EditorSettingsExternalizable.getInstance().addPropertyChangeListener(
            externalIndentGuidesListener,
            listenerDisposable,
        )
    }

    /**
     * Whether the current-scope guide replaces the native indent guides. The value is
     * persisted across IDE restarts and defaults to enabled.
     */
    var enabled: Boolean
        get() = settings.enabled
        set(value) {
            if (disposed || settings.enabled == value) return
            // The settings service publishes the change and this service refreshes
            // every open editor. Keeping this facade preserves the application API.
            settings.enabled = value
        }

    /** Effective state for [project], including its optional override. */
    fun isEnabled(project: Project?): Boolean = settings.isEnabled(project)

    /**
     * Toggles the effective state. Projects that inherit update the global setting;
     * projects with an override update only their own value.
     */
    fun setEnabled(project: Project?, value: Boolean) {
        if (disposed) return
        settings.setEnabled(project, value)
    }

    fun editorCreated(editor: EditorEx) {
        if (disposed) return
        if (!ApplicationManager.getApplication().isDispatchThread) {
            runOnEdt { editorCreated(editor) }
            return
        }
        if (editor.isDisposed || editor.isOneLineMode) return

        pruneDisposedFeatureSets()

        if (featureSets.containsKey(editor)) return
        if (!settings.shouldShowInEditor(editor.editorKind, editor.project)) return

        val context = EditorFeatureContext(editor)
        val featureSet = featureRegistry.create(context)
        featureSets[editor] = featureSet
        featureSet.onEditorCreated()
    }

    /**
     * Registers editors that already exist when the plugin is loaded dynamically
     * (for example, after installing it from disk while the IDE is running). Editor
     * factory listeners only receive editors created after registration, so without
     * this step the current editor would stay without a controller until it is closed
     * and reopened.
     */
    fun registerOpenEditors() {
        if (disposed) return
        val application = ApplicationManager.getApplication()
        if (application.isDispatchThread) {
            registerOpenEditorsNow()
        } else {
            runOnEdt { registerOpenEditorsNow() }
        }
    }

    private fun registerOpenEditorsNow() {
        if (disposed) return
        pruneDisposedFeatureSets()

        val before = featureSets.size
        EditorFactory.getInstance().allEditors.forEach { editor ->
            val editorEx = editor as? EditorEx ?: return@forEach
            if (editorEx.isDisposed || editorEx.isOneLineMode) return@forEach
            editorCreated(editorEx)
        }
        val added = featureSets.size - before
        if (added > 0) {
            LOG.info("IndentScope: registered $added open editor(s)")
        }
    }

    fun editorReleased(editor: EditorEx) {
        if (disposed) return
        if (!ApplicationManager.getApplication().isDispatchThread) {
            runOnEdt { editorReleased(editor) }
            return
        }

        featureSets.remove(editor)?.dispose()
    }

    private fun onSettingsChanged() {
        if (disposed) return
        if (!ApplicationManager.getApplication().isDispatchThread) {
            runOnEdt { onSettingsChanged() }
            return
        }

        pruneDisposedFeatureSets()

        // Editor-type filters can change while editors of that kind are already
        // open. Dispose the feature sets that are no longer wanted so they also
        // restore the native indent guides, then register the newly enabled ones.
        val disabled = featureSets.filterKeys { !settings.shouldShowInEditor(it.editorKind, it.project) }
        disabled.forEach { (editor, featureSet) ->
            featureSets.remove(editor, featureSet)
            featureSet.dispose()
        }

        registerOpenEditors()
        featureSets.values.toList().forEach { it.onSettingsChanged() }
    }

    private fun onExternalIndentGuidesChanged() {
        if (disposed) return
        runOnEdt {
            if (!disposed) {
                featureSets.values.toList().forEach { it.onExternalIndentGuidesChanged() }
            }
        }
    }

    private fun pruneDisposedFeatureSets() {
        featureSets.forEach { (editor, featureSet) ->
            if (editor.isDisposed && featureSets.remove(editor, featureSet)) {
                featureSet.dispose()
            }
        }
    }

    private fun runOnEdt(action: () -> Unit) {
        if (disposed) return
        ApplicationManager.getApplication().invokeLater(
            {
                if (!disposed) action()
            },
            ModalityState.nonModal(),
        )
    }

    /** Number of editors currently tracked. Used by diagnostics and lifecycle tests. */
    internal fun registeredControllerCount(): Int = featureSets.size

    /**
     * Analysis cache shared with the editor features. Navigation actions use it to
     * reuse the bracket index already built for the guide, and fall back to a
     * one-off cache for editors the plugin does not track.
     */
    internal fun analysisCacheFor(editor: EditorEx): ScopeAnalysisCache? =
        featureSets[editor]?.context?.analysis

    /** Whether the given editor currently has an active-scope feature. */
    internal fun hasController(editor: EditorEx): Boolean =
        featureSets[editor]?.hasFeature(ActiveScopeFeature.ID) == true

    override fun dispose() {
        if (disposed) return
        disposed = true

        val openFeatureSets = featureSets.values.toList()
        featureSets.clear()
        openFeatureSets.forEach { it.dispose() }

        // Release the listeners eagerly: tests create short-lived service instances,
        // and the platform-disposed service must not keep receiving events.
        messageBusConnection.disconnect()
        Disposer.dispose(listenerDisposable)
    }

    companion object {
        private val LOG = Logger.getInstance(IndentScopeService::class.java)

        fun getInstance(): IndentScopeService = ApplicationManager.getApplication().getService(IndentScopeService::class.java)
    }
}
