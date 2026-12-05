package com.access

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages

/**
 * Opens a visible checklist that explains why the current-scope guide is or is not
 * painted in the active editor. It is intentionally read-only: every failing check
 * points at the setting or editor state that must be changed.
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
            } catch (e: Exception) {
                val detail = e.message ?: e.javaClass.simpleName
                Messages.showErrorDialog(
                    project,
                    IndentScopeBundle.message("diagnostics.error", detail),
                    title,
                )
                return
            }
            Messages.showInfoMessage(project, format(diagnosis), title)
        }

        internal fun format(diagnosis: GuideDiagnosis): String {
            val title = IndentScopeBundle.message(
                if (diagnosis.visible) "diagnostics.title.visible" else "diagnostics.title.hidden",
            )
            val items = diagnosis.lines.joinToString(separator = "") { line ->
                val icon = if (line.passed) "✓" else "✗"
                val color = if (line.passed) "#2E7D32" else "#C62828"
                val message = IndentScopeBundle.message(line.messageKey, *line.params.toTypedArray())
                "<li><span style=\"color:$color\">$icon</span> ${escapeHtml(message)}</li>"
            }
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
            val caretLine = IndentScopeBundle.message("diagnostics.caretLine", diagnosis.caretLine + 1)

            return """
                <html><body>
                <b>${escapeHtml(title)}</b><br><br>
                <ul>$items</ul>
                <hr>
                <div>${escapeHtml(caretLine)}</div>
                <div>${escapeHtml(settings)}</div>
                <div>${escapeHtml(native)}</div>
                </body></html>
            """.trimIndent()
        }

        private fun escapeHtml(text: String): String = text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }
}
