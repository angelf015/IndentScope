package com.access

import com.intellij.openapi.application.ApplicationInfo
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.progress.ProcessCanceledException
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDocumentManager
import java.awt.KeyboardFocusManager
import javax.swing.SwingUtilities

/**
 * Why the custom guide is or is not visible in one editor. The checks mirror the
 * controller and are kept pure so the diagnostic can be tested without opening a
 * dialog or depending on the platform message bundle.
 */
internal enum class GuideDiagnosticCheck {
    PLUGIN_ENABLED,
    EDITOR_OPEN,
    EDITOR_MODE,
    EDITOR_TYPE,
    CONTROLLER_REGISTERED,
    ACTIVE_EDITOR,
    SCOPE_TYPES,
    SCOPE_FOUND,
    COLUMN_ZERO,
    FOLD_VISIBLE,
}

internal enum class GuideSettingsSource {
    GLOBAL,
    PROJECT_INHERITED,
    PROJECT_OVERRIDE,
}

internal enum class ScopeHighlightState {
    DISABLED,
    HIDDEN,
    VISIBLE,
}

/** Provider information included in the copied diagnostic report. */
internal data class ScopeProviderDiagnosis(
    val source: ScopeSource,
    val quality: ScopeQuality?,
    val capabilities: ScopeCapabilities,
)

/**
 * Stable environment fields that make a copied diagnostic report actionable without
 * exposing the file path or its contents. The values are filled only by
 * [GuideDiagnostics.diagnose], so the pure [GuideDiagnostics.analyze] tests stay
 * independent from the platform.
 */
internal data class GuideEnvironment(
    val ideName: String = "",
    val ideBuild: String = "",
    val pluginVersion: String = "",
    val fileName: String = "",
    val language: String = "",
    val editorKind: String = "",
    val softWrap: Boolean = false,
    val tabSize: Int = 0,
)

internal data class GuideDiagnosticContext(
    val caretLine: Int,
    val enabled: Boolean,
    val disposed: Boolean,
    val oneLineMode: Boolean,
    val editorKindEnabled: Boolean,
    val controllerRegistered: Boolean,
    val onlyActiveEditor: Boolean,
    val activeEditor: Boolean,
    val allowedOpeners: Set<Char>,
    val showColumnZeroGuide: Boolean,
    val guides: List<ScopeGuide>,
    val folds: List<FoldedLineRange>,
    val settingsSource: GuideSettingsSource,
    val nativeGuidesVisible: Boolean,
    val scopeHighlightEnabled: Boolean = false,
    val scopeHighlightOpacityPercent: Int = 0,
)

internal data class GuideDiagnosticLine(
    val check: GuideDiagnosticCheck,
    val passed: Boolean,
    val messageKey: String,
    val params: List<Any> = emptyList(),
)

internal data class GuideDiagnosis(
    val visible: Boolean,
    val caretLine: Int,
    val guide: ScopeGuide?,
    val settingsSource: GuideSettingsSource,
    val nativeGuidesHidden: Boolean,
    val lines: List<GuideDiagnosticLine>,
    val environment: GuideEnvironment? = null,
    val highlightState: ScopeHighlightState = ScopeHighlightState.DISABLED,
    val highlightOpacityPercent: Int = 0,
    val provider: ScopeProviderDiagnosis? = null,
)

internal object GuideDiagnostics {

    fun analyze(context: GuideDiagnosticContext): GuideDiagnosis {
        val guides = context.guides
        val foldVisibleGuides = guides.filter { it.visibleWithFolds(context.folds) != null }
        val visibleGuide = foldVisibleGuides.firstOrNull { context.showColumnZeroGuide || !it.columnZero }

        val activeEditorOk = !context.onlyActiveEditor || context.activeEditor
        val scopeTypesOk = context.allowedOpeners.isNotEmpty()
        val scopeFound = guides.isNotEmpty()
        val columnZeroOk = context.showColumnZeroGuide ||
            guides.isEmpty() ||
            foldVisibleGuides.any { !it.columnZero }
        val foldOk = guides.isEmpty() || foldVisibleGuides.isNotEmpty()

        val highlightVisible = context.scopeHighlightEnabled &&
            !context.disposed &&
            !context.oneLineMode &&
            context.editorKindEnabled &&
            context.controllerRegistered &&
            activeEditorOk &&
            scopeTypesOk &&
            foldVisibleGuides.isNotEmpty()
        val highlightState = when {
            !context.scopeHighlightEnabled -> ScopeHighlightState.DISABLED
            highlightVisible -> ScopeHighlightState.VISIBLE
            else -> ScopeHighlightState.HIDDEN
        }

        val visible = context.enabled &&
            !context.disposed &&
            !context.oneLineMode &&
            context.editorKindEnabled &&
            context.controllerRegistered &&
            activeEditorOk &&
            scopeTypesOk &&
            visibleGuide != null

        val lines = buildList {
            add(
                line(
                    GuideDiagnosticCheck.PLUGIN_ENABLED,
                    context.enabled,
                    "diagnostics.check.plugin",
                ),
            )
            add(
                line(
                    GuideDiagnosticCheck.EDITOR_OPEN,
                    !context.disposed,
                    "diagnostics.check.editorOpen",
                ),
            )
            add(
                line(
                    GuideDiagnosticCheck.EDITOR_MODE,
                    !context.oneLineMode,
                    "diagnostics.check.editorMode",
                ),
            )
            add(
                line(
                    GuideDiagnosticCheck.EDITOR_TYPE,
                    context.editorKindEnabled,
                    "diagnostics.check.editorType",
                ),
            )
            add(
                line(
                    GuideDiagnosticCheck.CONTROLLER_REGISTERED,
                    context.controllerRegistered,
                    "diagnostics.check.controller",
                ),
            )
            add(
                line(
                    GuideDiagnosticCheck.ACTIVE_EDITOR,
                    activeEditorOk,
                    "diagnostics.check.activeEditor",
                ),
            )
            add(
                line(
                    GuideDiagnosticCheck.SCOPE_TYPES,
                    scopeTypesOk,
                    "diagnostics.check.scopeTypes",
                ),
            )
            add(
                line(
                    GuideDiagnosticCheck.SCOPE_FOUND,
                    scopeFound,
                    "diagnostics.check.scope",
                    if (scopeFound) {
                        val guide = visibleGuide ?: guides.first()
                        listOf(guide.anchorLine + 1, guide.endLine + 1)
                    } else {
                        emptyList()
                    },
                ),
            )
            add(
                line(
                    GuideDiagnosticCheck.COLUMN_ZERO,
                    columnZeroOk,
                    "diagnostics.check.columnZero",
                ),
            )
            add(
                line(
                    GuideDiagnosticCheck.FOLD_VISIBLE,
                    foldOk,
                    "diagnostics.check.fold",
                ),
            )
        }

        return GuideDiagnosis(
            visible = visible,
            caretLine = context.caretLine,
            guide = visibleGuide,
            settingsSource = context.settingsSource,
            nativeGuidesHidden = !context.nativeGuidesVisible,
            lines = lines,
            highlightState = highlightState,
            highlightOpacityPercent = context.scopeHighlightOpacityPercent,
        )
    }

    /**
     * Collects the same inputs that [CurrentScopeIndentGuideController] uses to
     * decide whether to paint a guide in [editor].
     */
    fun diagnose(editor: EditorEx): GuideDiagnosis {
        val settings = IndentScopeSettings.getInstance()
        val project = editor.project
        val state = settings.stateFor(project)
        val openers = settings.allowedOpeners(project)
        val disposed = editor.isDisposed
        val caretLine = if (disposed) 0 else editor.caretModel.primaryCaret.logicalPosition.line
        val analysis = if (disposed) {
            null
        } else {
            val tabSize = editor.settings.getTabSize(project).coerceAtLeast(1)
            val cache = try {
                IndentScopeService.getInstance().analysisCacheFor(editor)
            } catch (e: ProcessCanceledException) {
                throw e
            } catch (e: Exception) {
                null
            }
            (cache ?: ScopeAnalysisCache(editor)).get(tabSize, openers)
        }
        val guides = if (analysis == null) {
            emptyList()
        } else {
            val limit = if (state.showEnclosingScopes) state.maxEnclosingScopes else 1
            analysis.detector.findGuides(caretLine, limit)
        }
        val provider = analysis?.let { current ->
            val scope = if (disposed) null else current.provider.scopeAt(editor.caretModel.primaryCaret.offset)
            ScopeProviderDiagnosis(
                source = current.provider.source,
                quality = scope?.quality,
                capabilities = current.provider.capabilities,
            )
        }
        val folds = if (disposed) emptyList() else collapsedFoldRanges(editor)
        val controllerRegistered = try {
            IndentScopeService.getInstance().hasController(editor)
        } catch (e: ProcessCanceledException) {
            throw e
        } catch (e: Exception) {
            false
        }

        return analyze(
            GuideDiagnosticContext(
                caretLine = caretLine,
                enabled = state.enabled,
                disposed = disposed,
                oneLineMode = !disposed && editor.isOneLineMode,
                editorKindEnabled = !disposed && settings.shouldShowInEditor(editor.editorKind, project),
                controllerRegistered = controllerRegistered,
                onlyActiveEditor = state.showOnlyInActiveEditor,
                activeEditor = isActiveEditor(editor),
                allowedOpeners = openers,
                showColumnZeroGuide = state.showColumnZeroGuide,
                guides = guides,
                folds = folds,
                settingsSource = settingsSource(project),
                nativeGuidesVisible = !disposed && editor.settings.isIndentGuidesShown,
                scopeHighlightEnabled = state.showScopeHighlight,
                scopeHighlightOpacityPercent = state.scopeHighlightOpacityPercent,
            ),
        ).copy(
            environment = environmentFor(editor),
            provider = provider,
        )
    }

    private fun environmentFor(editor: EditorEx): GuideEnvironment = try {
        val project = editor.project
        val virtualFile = editor.virtualFile
        val language = if (project != null && !project.isDisposed) {
            PsiDocumentManager.getInstance(project).getPsiFile(editor.document)?.language?.displayName
        } else {
            null
        }
        GuideEnvironment(
            ideName = ApplicationInfo.getInstance().fullApplicationName,
            ideBuild = ApplicationInfo.getInstance().build.asString(),
            pluginVersion = INDENTSCOPE_VERSION,
            fileName = virtualFile?.name ?: "",
            language = language ?: virtualFile?.fileType?.displayName ?: "",
            editorKind = if (editor.isDisposed) "" else editor.editorKind.name,
            softWrap = !editor.isDisposed && editor.softWrapModel.isSoftWrappingEnabled,
            tabSize = if (editor.isDisposed) 0 else editor.settings.getTabSize(project),
        )
    } catch (e: ProcessCanceledException) {
        throw e
    } catch (e: Exception) {
        // Diagnostics must never fail because an optional environment field is
        // unavailable (for example while the project is closing).
        GuideEnvironment()
    }

    private fun line(
        check: GuideDiagnosticCheck,
        passed: Boolean,
        keyPrefix: String,
        params: List<Any> = emptyList(),
    ): GuideDiagnosticLine = GuideDiagnosticLine(
        check = check,
        passed = passed,
        messageKey = if (passed) "$keyPrefix.pass" else "$keyPrefix.fail",
        params = params,
    )

    private fun settingsSource(project: Project?): GuideSettingsSource {
        if (project == null || project.isDisposed) return GuideSettingsSource.GLOBAL
        return try {
            if (IndentScopeProjectSettings.getInstance(project).getState().useGlobalSettings) {
                GuideSettingsSource.PROJECT_INHERITED
            } else {
                GuideSettingsSource.PROJECT_OVERRIDE
            }
        } catch (e: ProcessCanceledException) {
            throw e
        } catch (e: Exception) {
            GuideSettingsSource.GLOBAL
        }
    }

    /**
     * The action is opened from a menu, so the keyboard focus can already be outside
     * the editor. Fall back to the selected text editor when the focus owner is not
     * a descendant of the editor component.
     */
    private fun isActiveEditor(editor: EditorEx): Boolean {
        if (editor.isDisposed) return false
        val focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner
        if (focusOwner != null && SwingUtilities.isDescendingFrom(focusOwner, editor.contentComponent)) {
            return true
        }
        val project = editor.project ?: return false
        return FileEditorManager.getInstance(project).selectedTextEditor === editor
    }
}
