package com.access

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.project.DumbAware

/**
 * Shared implementation of the semantic navigation actions. They are enabled only
 * when the active provider is PSI-backed and supports classification/ancestors;
 * without PSI the textual actions remain available.
 */
abstract class SemanticScopeNavigationAction internal constructor(
    private val target: SemanticNavigationTarget,
) : AnAction(), DumbAware {

    override fun actionPerformed(event: AnActionEvent) {
        val editor = event.getData(CommonDataKeys.EDITOR) as? EditorEx ?: return
        val provider = semanticProvider(editor) ?: return
        val offset = resolveSemanticNavigationTarget(
            provider = provider,
            offset = editor.caretModel.primaryCaret.offset,
            target = target,
        ) ?: return

        editor.caretModel.primaryCaret.moveToOffset(offset)
    }

    override fun update(event: AnActionEvent) {
        val editor = event.getData(CommonDataKeys.EDITOR) as? EditorEx
        event.presentation.isEnabled = editor != null && !editor.isDisposed && semanticProvider(editor) != null
    }
}

class MoveToEnclosingMethodAction :
    SemanticScopeNavigationAction(SemanticNavigationTarget.ENCLOSING_METHOD)

class MoveToPreviousMethodAction :
    SemanticScopeNavigationAction(SemanticNavigationTarget.PREVIOUS_METHOD)

class MoveToNextMethodAction :
    SemanticScopeNavigationAction(SemanticNavigationTarget.NEXT_METHOD)

class MoveToEnclosingClassAction :
    SemanticScopeNavigationAction(SemanticNavigationTarget.ENCLOSING_CLASS)

class MoveToPreviousSemanticSiblingAction :
    SemanticScopeNavigationAction(SemanticNavigationTarget.PREVIOUS_SIBLING)

class MoveToNextSemanticSiblingAction :
    SemanticScopeNavigationAction(SemanticNavigationTarget.NEXT_SIBLING)

private fun semanticProvider(editor: EditorEx): ScopeProvider? {
    if (editor.isDisposed) return null
    val project = editor.project ?: return null
    val settings = IndentScopeSettings.getInstance()
    val tabSize = editor.settings.getTabSize(project).coerceAtLeast(1)
    val cache = IndentScopeService.getInstance().analysisCacheFor(editor) ?: ScopeAnalysisCache(editor)
    val provider = cache.get(tabSize, settings.allowedOpeners(project)).provider
    return provider.takeIf {
        it.source == ScopeSource.PSI && it.capabilities.classification && it.capabilities.ancestors
    }
}
