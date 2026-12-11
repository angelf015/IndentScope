package com.access

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.editor.Document
import com.intellij.openapi.progress.ProcessCanceledException
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiCatchSection
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiCodeBlock
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiExpressionList
import com.intellij.psi.PsiIfStatement
import com.intellij.psi.PsiJavaFile
import com.intellij.psi.PsiLambdaExpression
import com.intellij.psi.PsiLoopStatement
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiNameIdentifierOwner
import com.intellij.psi.PsiParameterList
import com.intellij.psi.PsiSwitchBlock
import com.intellij.psi.PsiSynchronizedStatement
import com.intellij.psi.PsiTryStatement

/**
 * Optional Java PSI provider. It classifies the nearest semantic element and
 * delegates children/sibling queries to the textual provider until the semantic
 * navigation work lands.
 *
 * The provider never retains a `PsiFile` or `PsiElement`: it resolves the current
 * file from the document on every query, always inside a read action. The class
 * is selected by [ScopeProviderRegistry] only when the Java plugin is loaded.
 */
internal class JavaScopeProvider(
    private val project: Project,
    private val document: Document,
    private val textualProvider: ScopeProvider,
) : ScopeProvider {

    override val source: ScopeSource = ScopeSource.PSI

    override val capabilities: ScopeCapabilities = ScopeCapabilities(
        classification = true,
        ancestors = true,
        children = true,
        siblings = true,
        editableRanges = false,
    )

    override fun scopeAt(offset: Int): SemanticScope? {
        val scope = readOrNull {
            val file = psiFile() ?: return@readOrNull null
            val element = file.findElementAt(offset.coerceIn(0, file.textLength))
                ?: return@readOrNull null
            findSemanticElement(element)?.toSemanticScope()
        }
        return scope ?: textualProvider.scopeAt(offset)
    }

    override fun ancestors(scope: SemanticScope): List<SemanticScope> {
        if (scope.source != ScopeSource.PSI) return textualProvider.ancestors(scope)

        val ancestors = readOrNull {
            val file = psiFile() ?: return@readOrNull emptyList()
            val element = findSemanticElementByRange(file, scope.fullRange)
                ?: return@readOrNull emptyList()
            val result = mutableListOf<SemanticScope>()
            var parent = element.parent
            while (parent != null) {
                val semantic = findSemanticElement(parent) ?: break
                result += semantic.toSemanticScope()
                parent = semantic.parent
            }
            result
        } ?: emptyList()
        return if (ancestors.isEmpty()) textualProvider.ancestors(scope) else ancestors
    }

    override fun children(scope: SemanticScope): List<SemanticScope> {
        if (scope.source != ScopeSource.PSI) return textualProvider.children(scope)
        return readOrNull {
            val file = psiFile() ?: return@readOrNull emptyList()
            val element = findSemanticElementByRange(file, scope.fullRange)
                ?: return@readOrNull emptyList()
            semanticChildren(element).map { it.toSemanticScope() }
        } ?: emptyList()
    }

    override fun firstChild(scope: SemanticScope): SemanticScope? = children(scope).firstOrNull()

    override fun previousSibling(scope: SemanticScope): SemanticScope? =
        sibling(scope, forward = false)

    override fun nextSibling(scope: SemanticScope): SemanticScope? =
        sibling(scope, forward = true)

    private fun sibling(scope: SemanticScope, forward: Boolean): SemanticScope? {
        if (scope.source != ScopeSource.PSI) {
            return if (forward) textualProvider.nextSibling(scope) else textualProvider.previousSibling(scope)
        }
        return readOrNull {
            val file = psiFile() ?: return@readOrNull null
            val element = findSemanticElementByRange(file, scope.fullRange)
                ?: return@readOrNull null
            val parentElement = element.parent
            val parent = findSemanticElement(parentElement)
            val siblings = when {
                parent != null -> semanticChildren(parent)
                parentElement is PsiJavaFile -> semanticChildren(parentElement)
                else -> return@readOrNull null
            }
            val index = siblings.indexOfFirst {
                it.textRange.startOffset == element.textRange.startOffset &&
                    it.textRange.endOffset == element.textRange.endOffset
            }
            if (index < 0) return@readOrNull null
            val target = if (forward) siblings.getOrNull(index + 1) else siblings.getOrNull(index - 1)
            target?.toSemanticScope()
        }
    }

    /**
     * Direct semantic descendants of [element], skipping non-semantic containers
     * such as method bodies, statements or field declarations. The traversal stops
     * at every semantic element so children are not mixed with deeper scopes.
     */
    private fun semanticChildren(element: PsiElement): List<PsiElement> {
        val roots = when (element) {
            is PsiMethod -> listOfNotNull(element.body)
            is PsiLambdaExpression -> listOfNotNull(element.body)
            is PsiIfStatement -> listOfNotNull(element.thenBranch, element.elseBranch)
            is PsiLoopStatement -> listOfNotNull(element.body)
            is PsiTryStatement -> buildList {
                element.tryBlock?.let(::add)
                addAll(element.catchSections)
                element.finallyBlock?.let(::add)
            }
            is PsiCatchSection -> listOfNotNull(element.catchBlock)
            is PsiSwitchBlock -> listOfNotNull(element.body)
            is PsiSynchronizedStatement -> listOfNotNull(element.body)
            is PsiCodeBlock -> element.children.toList()
            else -> element.children.toList()
        }
        val result = mutableListOf<PsiElement>()
        roots.forEach { root ->
            if (isStructuralSemanticElement(root)) {
                result += root
            } else {
                collectSemanticChildren(root, result)
            }
        }
        return result.distinctBy { it.textRange.startOffset to it.textRange.endOffset }
    }

    private fun collectSemanticChildren(element: PsiElement, result: MutableList<PsiElement>) {
        for (child in element.children) {
            if (isStructuralSemanticElement(child)) {
                result += child
            } else {
                collectSemanticChildren(child, result)
            }
        }
    }

    /**
     * Argument and parameter lists are semantic scopes for `scopeAt`, but they are
     * not structural children of a method or statement. They are traversed so a
     * lambda inside an argument list remains discoverable.
     */
    private fun isStructuralSemanticElement(element: PsiElement): Boolean =
        isSemanticElement(element) && element !is PsiExpressionList && element !is PsiParameterList

    private fun psiFile(): PsiJavaFile? {
        if (project.isDisposed) return null
        val manager = PsiDocumentManager.getInstance(project)
        // Uncommitted documents do not have up-to-date PSI; the textual provider
        // is the safe answer until the platform commits the document.
        if (manager.isUncommited(document)) return null
        return manager.getPsiFile(document) as? PsiJavaFile
    }

    private fun <T> readOrNull(block: () -> T): T? = try {
        ApplicationManager.getApplication().runReadAction<T, RuntimeException> { block() }
    } catch (e: ProcessCanceledException) {
        throw e
    } catch (e: RuntimeException) {
        LOG.debug("ZenCode: Java PSI query failed; using textual fallback", e)
        null
    }

    private fun findSemanticElementByRange(file: PsiJavaFile, range: OffsetRange): PsiElement? {
        val element = file.findElementAt(range.start) ?: return null
        var current: PsiElement? = element
        while (current != null) {
            if (isSemanticElement(current)) {
                val textRange = current.textRange
                if (textRange.startOffset == range.start && textRange.endOffset == range.endExclusive) {
                    return current
                }
            }
            current = current.parent
        }
        return null
    }

    private fun findSemanticElement(element: PsiElement?): PsiElement? {
        var current = element
        while (current != null) {
            if (isSemanticElement(current)) return current
            current = current.parent
        }
        return null
    }

    private fun isSemanticElement(element: PsiElement): Boolean = when (element) {
        is PsiClass,
        is PsiMethod,
        is PsiLambdaExpression,
        is PsiIfStatement,
        is PsiLoopStatement,
        is PsiTryStatement,
        is PsiCatchSection,
        is PsiSwitchBlock,
        is PsiSynchronizedStatement,
        is PsiExpressionList,
        is PsiParameterList,
        -> true

        is PsiCodeBlock -> isFinallyBlock(element) || !isControlBody(element)
        else -> false
    }

    private fun isFinallyBlock(block: PsiCodeBlock): Boolean =
        (block.parent as? PsiTryStatement)?.finallyBlock === block

    private fun isControlBody(block: PsiCodeBlock): Boolean = when (block.parent) {
        is PsiMethod,
        is PsiLambdaExpression,
        is PsiIfStatement,
        is PsiLoopStatement,
        is PsiTryStatement,
        is PsiCatchSection,
        is PsiSwitchBlock,
        is PsiSynchronizedStatement,
        -> true

        else -> false
    }

    private fun PsiElement.toSemanticScope(): SemanticScope {
        val range = textRange
        return SemanticScope(
            kind = kindOf(this),
            fullRange = OffsetRange(range.startOffset, range.endOffset),
            source = ScopeSource.PSI,
            quality = ScopeQuality.EXACT,
            bodyRange = bodyRangeOrNull(),
            label = (this as? PsiNameIdentifierOwner)?.name,
            editableBody = false,
        )
    }

    private fun PsiElement.bodyRangeOrNull(): OffsetRange? = when (this) {
        is PsiMethod -> body?.textRange?.let { OffsetRange(it.startOffset, it.endOffset) }
        is PsiLambdaExpression -> body?.textRange?.let { OffsetRange(it.startOffset, it.endOffset) }
        is PsiClass -> {
            val left = lBrace
            val right = rBrace
            if (left != null && right != null) {
                OffsetRange(left.textRange.startOffset, right.textRange.endOffset)
            } else {
                null
            }
        }
        else -> null
    }

    private fun kindOf(element: PsiElement): ScopeKind = when (element) {
        is PsiClass -> ScopeKind.CLASS
        is PsiMethod -> if (element.isConstructor) ScopeKind.CONSTRUCTOR else ScopeKind.METHOD
        is PsiLambdaExpression -> ScopeKind.LAMBDA
        is PsiIfStatement -> ScopeKind.IF
        is PsiLoopStatement -> ScopeKind.LOOP
        is PsiTryStatement -> ScopeKind.TRY
        is PsiCatchSection -> ScopeKind.CATCH
        is PsiSwitchBlock -> ScopeKind.SWITCH
        is PsiCodeBlock -> if (isFinallyBlock(element)) ScopeKind.FINALLY else ScopeKind.BLOCK
        is PsiExpressionList, is PsiParameterList -> ScopeKind.ARGUMENT_LIST
        else -> ScopeKind.UNKNOWN
    }

    private companion object {
        val LOG: Logger = Logger.getInstance(JavaScopeProvider::class.java)
    }
}

/**
 * Creates the Java provider only for documents that the Java plugin recognises
 * as `PsiJavaFile`. It runs when the optional dependency is loaded; the core
 * registry catches any failure and keeps the textual provider.
 */
internal class JavaScopeProviderFactory : ScopeProviderFactory {
    override fun create(context: ScopeProviderContext): ScopeProvider? {
        val project = context.editor.project ?: return null
        if (project.isDisposed) return null
        // Cheap prefilter: avoid asking for PSI (and parsing another language)
        // when the document is clearly not Java.
        val extension = context.editor.virtualFile?.extension ?: return null
        if (!extension.equals("java", ignoreCase = true)) return null
        val isJava = ApplicationManager.getApplication().runReadAction<Boolean, RuntimeException> {
            val manager = PsiDocumentManager.getInstance(project)
            !manager.isUncommited(context.document) && manager.getPsiFile(context.document) is PsiJavaFile
        }
        return if (isJava) {
            JavaScopeProvider(project, context.document, context.textualProvider)
        } else {
            null
        }
    }
}
