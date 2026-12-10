package com.access

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.project.DumbAware

/**
 * Shared implementation of the scope-navigation actions. Each action resolves the
 * target from the textual detector, moves only the primary caret and leaves any
 * secondary carets untouched.
 */
abstract class ScopeNavigationAction internal constructor(
    private val target: ScopeNavigationTarget,
) : AnAction(), DumbAware {

    override fun actionPerformed(event: AnActionEvent) {
        val editor = event.getData(CommonDataKeys.EDITOR) as? EditorEx ?: return
        if (editor.isDisposed) return

        val project = editor.project
        val settings = IndentScopeSettings.getInstance()
        val tabSize = editor.settings.getTabSize(project).coerceAtLeast(1)
        val openers = settings.allowedOpeners(project)
        val cache = IndentScopeService.getInstance().analysisCacheFor(editor) ?: ScopeAnalysisCache(editor)
        val analysis = cache.get(tabSize, openers)
        val caretLine = editor.caretModel.primaryCaret.logicalPosition.line
        val offset = resolveScopeNavigationTarget(
            document = editor.document,
            detector = analysis.detector,
            caretLine = caretLine,
            target = target,
            tabSize = tabSize,
        ) ?: return

        editor.caretModel.primaryCaret.moveToOffset(offset)
    }

    override fun update(event: AnActionEvent) {
        event.presentation.isEnabled = event.getData(CommonDataKeys.EDITOR) is EditorEx
    }
}

class MoveToScopeStartAction : ScopeNavigationAction(ScopeNavigationTarget.START)

class MoveToScopeEndAction : ScopeNavigationAction(ScopeNavigationTarget.END)

class MoveToParentScopeAction : ScopeNavigationAction(ScopeNavigationTarget.PARENT)

class MoveToPreviousSiblingScopeAction : ScopeNavigationAction(ScopeNavigationTarget.PREVIOUS_SIBLING)

class MoveToNextSiblingScopeAction : ScopeNavigationAction(ScopeNavigationTarget.NEXT_SIBLING)
