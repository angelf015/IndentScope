package com.access

import com.intellij.openapi.options.ConfigurationException
import com.intellij.openapi.options.SearchableConfigurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.ColorPanel
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.dsl.builder.Cell
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.dsl.builder.selected
import com.intellij.ui.layout.not
import java.awt.Color
import javax.swing.JComponent

/**
 * Settings → Editor → IndentScope (Project). By default the project inherits the
 * global values. Unchecking the inheritance checkbox turns this panel into a full
 * project-level override, and the controls stay disabled while the project inherits.
 */
class IndentScopeProjectConfigurable(
    private val project: Project,
) : SearchableConfigurable {

    private var panel: DialogPanel? = null
    private var colorPanel: ColorPanel? = null
    private val draft = IndentScopeProjectSettings.State()
    private var baselineCustomColorRgb = draft.overrides.customColorRgb
    private var forceModified = false
    private var updatingDraft = false
    private val projectSettings: IndentScopeProjectSettings
        get() = IndentScopeProjectSettings.getInstance(project)

    override fun getId(): String = "com.access.IndentScope.projectSettings"

    override fun getDisplayName(): String = IndentScopeBundle.message("settings.projectDisplayName")

    override fun createComponent(): JComponent {
        copyIntoDraft(projectSettings.stateForEditing())

        val colorChooser = ColorPanel().apply {
            selectedColor = Color(draft.overrides.customColorRgb)
            addActionListener {
                selectedColor?.let { draft.overrides.customColorRgb = it.rgb }
            }
        }
        colorPanel = colorChooser

        val created = panel {
            lateinit var useGlobal: Cell<JBCheckBox>
            group(IndentScopeBundle.message("settings.group.project")) {
                row {
                    useGlobal = checkBox(IndentScopeBundle.message("settings.useGlobalSettings"))
                        .bindSelected(draft::useGlobalSettings)
                        .onChanged { checkbox ->
                            // Turning inheritance off must start from the values the
                            // user is currently seeing, never from a hidden override
                            // left over from an earlier session.
                            if (!checkbox.isSelected) seedOverrideFromGlobal()
                        }
                }
                row {
                    button(IndentScopeBundle.message("settings.copyGlobalSettings")) {
                        copyGlobalSettings()
                    }
                }
                row {
                    button(IndentScopeBundle.message("settings.resetToGlobal")) {
                        resetToGlobal()
                    }
                }
                row {
                    comment(IndentScopeBundle.message("settings.projectHint"))
                }
                row {
                    comment(IndentScopeBundle.message("settings.projectInheritedHint"))
                        .visibleIf(useGlobal.selected)
                }
            }
            panel {
                indentScopeSettingsGroups(draft.overrides, colorChooser) {
                    // Reset refreshes the bound controls from the draft, but it also
                    // clears DialogPanel's modified baseline and can fire onChanged.
                    // Keep Apply enabled and prevent an inheritance seed from
                    // overwriting the preset values.
                    forceModified = true
                    updatingDraft = true
                    try {
                        panel?.reset()
                    } finally {
                        updatingDraft = false
                    }
                }
            }.enabledIf(!useGlobal.selected)
        }

        panel = created
        return created
    }

    override fun isModified(): Boolean {
        val current = panel ?: return false
        if (forceModified || current.isModified()) return true
        return draft.overrides.customColorRgb != baselineCustomColorRgb
    }

    override fun apply() {
        val current = panel ?: return
        current.apply()
        colorPanel?.selectedColor?.let { draft.overrides.customColorRgb = it.rgb }
        forceModified = false

        if (!draft.useGlobalSettings &&
            !draft.overrides.showBraceScopes &&
            !draft.overrides.showParenScopes &&
            !draft.overrides.showBracketScopes
        ) {
            throw ConfigurationException(IndentScopeBundle.message("settings.error.noScopeTypes"))
        }

        // An inherited project must never keep a hidden stale override: store the
        // global snapshot that the controls were showing instead.
        val overrides = if (draft.useGlobalSettings) {
            IndentScopeSettings.getInstance().getState().copy()
        } else {
            draft.overrides.copy()
        }
        projectSettings.apply(
            IndentScopeProjectSettings.State(
                useGlobalSettings = draft.useGlobalSettings,
                overrides = overrides,
            ),
        )
    }

    override fun reset() {
        copyIntoDraft(projectSettings.stateForEditing())
        colorPanel?.selectedColor = Color(draft.overrides.customColorRgb)
        forceModified = false
        panel?.reset()
    }

    override fun disposeUIResources() {
        panel = null
        colorPanel = null
    }

    /**
     * Switching from inheritance to override copies the current global values into
     * the draft. The controls already show those values while inherited, so the user
     * sees exactly what will be stored as the project's starting point.
     */
    private fun seedOverrideFromGlobal() {
        if (updatingDraft) return
        updatingDraft = true
        try {
            // The checkbox binding is applied on Apply/reset, so keep the model in
            // sync here; otherwise panel.reset() would re-check the checkbox.
            draft.useGlobalSettings = false
            draft.overrides.copyFrom(IndentScopeSettings.getInstance().getState())
            colorPanel?.selectedColor = Color(draft.overrides.customColorRgb)
            panel?.reset()
            forceModified = true
        } finally {
            updatingDraft = false
        }
    }

    private fun copyGlobalSettings() {
        seedOverrideFromGlobal()
    }

    /**
     * Returns to inheritance and clears any visible project-specific values. The
     * hidden override is replaced by the current global snapshot so a later switch
     * back to override starts from the values shown while inheriting.
     */
    private fun resetToGlobal() {
        if (updatingDraft) return
        updatingDraft = true
        try {
            draft.useGlobalSettings = true
            draft.overrides.copyFrom(IndentScopeSettings.getInstance().getState())
            colorPanel?.selectedColor = Color(draft.overrides.customColorRgb)
            panel?.reset()
            forceModified = true
        } finally {
            updatingDraft = false
        }
    }

    private fun copyIntoDraft(source: IndentScopeProjectSettings.State) {
        draft.useGlobalSettings = source.useGlobalSettings
        draft.overrides.copyFrom(source.overrides)
        baselineCustomColorRgb = draft.overrides.customColorRgb
    }
}
