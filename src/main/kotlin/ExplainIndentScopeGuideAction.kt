package com.access

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.progress.ProcessCanceledException
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.DialogWrapper.DialogWrapperAction
import com.intellij.openapi.ui.Messages
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import com.intellij.util.ui.JBUI
import java.awt.Dimension
import java.awt.datatransfer.StringSelection
import java.awt.event.ActionEvent
import javax.swing.Action
import javax.swing.JComponent

/**
 * Opens a visible checklist that explains why the current-scope guide is or is not
 * painted in the active editor. The report is plain text so the user can copy it
 * into an issue without losing the check list or the environment details.
 */
class ExplainIndentScopeGuideAction : AnAction(), DumbAware {

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val editor = event.getData(CommonDataKeys.EDITOR) as? EditorEx ?: return
        show(project, editor)
    }

    override fun update(event: AnActionEvent) {
        event.presentation.isEnabled = event.getData(CommonDataKeys.EDITOR) is EditorEx
    }

    companion object {
        fun show(project: Project, editor: EditorEx) {
            if (project.isDisposed) return
            val title = IndentScopeBundle.message("diagnostics.dialog.title")
            val diagnosis = try {
                GuideDiagnostics.diagnose(editor)
            } catch (e: ProcessCanceledException) {
                throw e
            } catch (e: Exception) {
                val detail = e.message ?: e.javaClass.simpleName
                Messages.showErrorDialog(
                    project,
                    IndentScopeBundle.message("diagnostics.error", detail),
                    title,
                )
                return
            }
            DiagnosticsDialog(project, format(diagnosis)).show()
        }

        internal fun format(diagnosis: GuideDiagnosis): String {
            val unknown = IndentScopeBundle.message("diagnostics.environment.unknown")
            val title = IndentScopeBundle.message(
                if (diagnosis.visible) "diagnostics.title.visible" else "diagnostics.title.hidden",
            )
            val settings = IndentScopeBundle.message(
                when (diagnosis.settingsSource) {
                    GuideSettingsSource.GLOBAL -> "diagnostics.settings.global"
                    GuideSettingsSource.PROJECT_INHERITED -> "diagnostics.settings.inherited"
                    GuideSettingsSource.PROJECT_OVERRIDE -> "diagnostics.settings.override"
                },
            )
            val native = IndentScopeBundle.message(
                if (diagnosis.nativeGuidesHidden) "diagnostics.native.hidden" else "diagnostics.native.visible",
            )
            val highlight = when (diagnosis.highlightState) {
                ScopeHighlightState.DISABLED -> IndentScopeBundle.message("diagnostics.highlight.disabled")
                ScopeHighlightState.HIDDEN -> IndentScopeBundle.message("diagnostics.highlight.hidden")
                ScopeHighlightState.VISIBLE -> IndentScopeBundle.message(
                    "diagnostics.highlight.visible",
                    diagnosis.highlightOpacityPercent,
                )
            }

            return buildList {
                add(title)
                diagnosis.lines.forEach { line ->
                    val icon = if (line.passed) "✓" else "✗"
                    add("$icon ${IndentScopeBundle.message(line.messageKey, *line.params.toTypedArray())}")
                }
                add("")
                add(IndentScopeBundle.message("diagnostics.caretLine", diagnosis.caretLine + 1))
                add(settings)
                add(native)
                add(highlight)
                diagnosis.provider?.let { provider ->
                    val quality = provider.quality?.let {
                        IndentScopeBundle.message("diagnostics.provider.quality.${it.name.lowercase()}")
                    } ?: IndentScopeBundle.message("diagnostics.provider.quality.unknown")
                    add(
                        IndentScopeBundle.message(
                            if (provider.source == ScopeSource.PSI) {
                                "diagnostics.provider.psi"
                            } else {
                                "diagnostics.provider.textual"
                            },
                            quality,
                        ),
                    )
                    add(
                        IndentScopeBundle.message(
                            "diagnostics.provider.capabilities",
                            yesNo(provider.capabilities.ancestors),
                            yesNo(provider.capabilities.children),
                            yesNo(provider.capabilities.classification),
                            yesNo(provider.capabilities.siblings),
                            yesNo(provider.capabilities.editableRanges),
                        ),
                    )
                    if (provider.source == ScopeSource.TEXTUAL) {
                        add(IndentScopeBundle.message("diagnostics.provider.fallback"))
                    }
                } ?: add(IndentScopeBundle.message("diagnostics.provider.unavailable"))
                diagnosis.environment?.let { environment ->
                    add(
                        IndentScopeBundle.message(
                            "diagnostics.environment.ide",
                            environment.ideName.ifBlank { unknown },
                            environment.ideBuild.ifBlank { unknown },
                        ),
                    )
                    add(
                        IndentScopeBundle.message(
                            "diagnostics.environment.plugin",
                            environment.pluginVersion.ifBlank { unknown },
                        ),
                    )
                    add(
                        IndentScopeBundle.message(
                            "diagnostics.environment.file",
                            environment.fileName.ifBlank { unknown },
                            environment.language.ifBlank { unknown },
                        ),
                    )
                    add(
                        IndentScopeBundle.message(
                            "diagnostics.environment.editor",
                            environment.editorKind.ifBlank { unknown },
                            IndentScopeBundle.message(
                                if (environment.softWrap) {
                                    "diagnostics.environment.yes"
                                } else {
                                    "diagnostics.environment.no"
                                },
                            ),
                            if (environment.tabSize > 0) environment.tabSize else unknown,
                        ),
                    )
                }
            }.joinToString("\n")
        }

        private fun yesNo(value: Boolean): String =
            IndentScopeBundle.message(if (value) "diagnostics.provider.yes" else "diagnostics.provider.no")
    }
}

/**
 * Read-only report with a Copy action. The dialog owns no state from the editor, so
 * the report stays valid even if the user opens it while the caret is moving.
 */
private class DiagnosticsDialog(
    project: Project,
    private val report: String,
) : DialogWrapper(project) {

    init {
        title = IndentScopeBundle.message("diagnostics.dialog.title")
        init()
        setOKButtonText(IndentScopeBundle.message("diagnostics.close"))
    }

    override fun createCenterPanel(): JComponent {
        val reportArea = JBTextArea(report).apply {
            isEditable = false
            lineWrap = true
            wrapStyleWord = true
            font = JBUI.Fonts.label()
            border = JBUI.Borders.empty(8)
        }
        return JBScrollPane(reportArea).apply {
            preferredSize = Dimension(680, 440)
        }
    }

    override fun createActions(): Array<Action> = arrayOf(
        object : DialogWrapperAction(IndentScopeBundle.message("diagnostics.copy")) {
            override fun doAction(e: ActionEvent?) {
                CopyPasteManager.getInstance().setContents(StringSelection(report))
            }
        },
        getOKAction(),
    )
}
