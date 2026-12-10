package com.access

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.editor.colors.EditorColorsListener
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.openapi.editor.event.CaretEvent
import com.intellij.openapi.editor.event.CaretListener
import com.intellij.openapi.editor.event.DocumentEvent
import com.intellij.openapi.editor.event.DocumentListener
import com.intellij.openapi.editor.ex.FoldingListener
import com.intellij.openapi.editor.markup.HighlighterLayer
import com.intellij.openapi.editor.markup.HighlighterTargetArea
import com.intellij.openapi.editor.markup.RangeHighlighter
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.openapi.util.Disposer
import com.intellij.util.Alarm
import java.awt.Color
import java.awt.KeyboardFocusManager
import java.awt.event.FocusAdapter
import java.awt.event.FocusEvent
import kotlin.math.roundToInt

/**
 * Second editor feature: a subtle background over the scope that contains the
 * primary caret. It is opt-in, uses the guide color at a configurable opacity and
 * shares [ScopeAnalysisCache] with the active-scope guide, so enabling both never
 * scans the document twice for the same snapshot.
 */
internal class ScopeHighlightFeature(
    private val context: EditorFeatureContext,
) : EditorFeature {
    override val id: String = ID

    private val editor = context.editor
    private val listenerDisposable = Disposer.newDisposable()
    private val updateAlarm = Alarm(Alarm.ThreadToUse.SWING_THREAD, listenerDisposable)
    private val updateRequest = Runnable { updateHighlight() }
    private val caretListener = object : CaretListener {
        override fun caretPositionChanged(event: CaretEvent) {
            // The highlight depends on the caret line; horizontal moves are free.
            if (event.caret != editor.caretModel.primaryCaret) return
            if (event.oldPosition.line == event.newPosition.line) return
            scheduleUpdate()
        }

        override fun caretAdded(event: CaretEvent) = scheduleUpdate()

        override fun caretRemoved(event: CaretEvent) = scheduleUpdate()
    }
    private val focusListener = object : FocusAdapter() {
        override fun focusGained(e: FocusEvent) = scheduleUpdate()

        override fun focusLost(e: FocusEvent) = scheduleUpdate()
    }

    private var highlighter: RangeHighlighter? = null
    private var highlightedStart = -1
    private var highlightedEnd = -1
    private var highlightedArgb = 0
    private var disposed = false

    init {
        editor.caretModel.addCaretListener(caretListener)
        editor.document.addDocumentListener(
            object : DocumentListener {
                override fun documentChanged(event: DocumentEvent) = scheduleUpdate()
            },
            listenerDisposable,
        )
        editor.contentComponent.addFocusListener(focusListener)
        editor.foldingModel.addListener(
            object : FoldingListener {
                override fun onFoldProcessingEnd() = scheduleUpdate()
            },
            listenerDisposable,
        )
        // The highlight stores a resolved background color, so a theme or color
        // scheme change must rebuild it instead of waiting for the next caret move.
        ApplicationManager.getApplication().messageBus.connect(listenerDisposable).subscribe(
            EditorColorsManager.TOPIC,
            EditorColorsListener { scheduleUpdate() },
        )
    }

    override fun onEditorCreated(context: EditorFeatureContext) = updateHighlight()

    override fun onSettingsChanged(context: EditorFeatureContext) = updateHighlight()

    override fun onCaretChanged(context: EditorFeatureContext) = scheduleUpdate()

    override fun onDocumentChanged(context: EditorFeatureContext) = scheduleUpdate()

    private fun scheduleUpdate() {
        if (disposed || editor.isDisposed) return
        // Disabled features must not wake the alarm on every caret or document event.
        if (!context.state().showScopeHighlight) return
        updateAlarm.cancelRequest(updateRequest)
        updateAlarm.addRequest(updateRequest, UPDATE_DELAY_MS)
    }

    private fun updateHighlight() {
        try {
            refreshHighlight()
        } catch (e: Exception) {
            LOG.warn("ZenCode: failed to update the scope highlight", e)
            clearHighlight()
        }
    }

    private fun refreshHighlight() {
        if (disposed || editor.isDisposed) return

        val state = context.state()
        if (!state.showScopeHighlight ||
            !context.settings.shouldShowInEditor(editor.editorKind, context.project) ||
            editor.isOneLineMode ||
            !shouldShowInFocus(state)
        ) {
            clearHighlight()
            return
        }

        val guide = resolveGuide() ?: run {
            clearHighlight()
            return
        }
        val range = visibleTextRange(guide) ?: run {
            clearHighlight()
            return
        }
        val baseColor = if (state.customColorEnabled) {
            Color(state.customColorRgb)
        } else {
            IndentScopeColors.guideColor(editor.colorsScheme)
        } ?: run {
            clearHighlight()
            return
        }
        val color = scopeHighlightColor(baseColor, state.scopeHighlightOpacityPercent)
        if (color.alpha == 0) {
            clearHighlight()
            return
        }

        if (highlighter?.isValid == true &&
            range.first == highlightedStart &&
            range.last + 1 == highlightedEnd &&
            color.rgb == highlightedArgb
        ) {
            return
        }

        clearHighlight()
        val attributes = TextAttributes().apply { backgroundColor = color }
        highlighter = editor.markupModel.addRangeHighlighter(
            range.first,
            range.last + 1,
            SCOPE_HIGHLIGHT_LAYER,
            attributes,
            HighlighterTargetArea.EXACT_RANGE,
        )
        highlightedStart = range.first
        highlightedEnd = range.last + 1
        highlightedArgb = color.rgb
    }

    private fun resolveGuide(): ScopeGuide? {
        val project = context.project
        val tabSize = editor.settings.getTabSize(project).coerceAtLeast(1)
        val openers = context.settings.allowedOpeners(project)
        val caretLine = editor.caretModel.primaryCaret.logicalPosition.line
        val analysis = context.analysis.get(tabSize, openers)
        val guide = analysis.detector.findGuide(caretLine) ?: return null
        return guide.visibleWithFolds(collapsedFoldRanges(editor))
    }

    /**
     * Exact text range of the scope: from the first non-whitespace character of the
     * opener line to the last non-whitespace character of the closing line. This
     * keeps the tint behind code only, never over the gutter, the guide arms or the
     * trailing whitespace of the closing line.
     */
    private fun visibleTextRange(guide: ScopeGuide): IntRange? {
        val document = editor.document
        val lineCount = document.lineCount
        if (guide.anchorLine !in 0 until lineCount || guide.endLine !in 0 until lineCount) return null

        val chars = document.charsSequence
        val start = firstNonWhitespaceOffset(document, chars, guide.anchorLine)
        val end = lastNonWhitespaceEndOffset(document, chars, guide.endLine)
        return if (end > start) start until end else null
    }

    private fun firstNonWhitespaceOffset(
        document: com.intellij.openapi.editor.Document,
        chars: CharSequence,
        line: Int,
    ): Int {
        val lineStart = document.getLineStartOffset(line)
        val lineEnd = document.getLineEndOffset(line)
        var offset = lineStart
        while (offset < lineEnd && (chars[offset] == ' ' || chars[offset] == '\t')) offset++
        return offset
    }

    private fun lastNonWhitespaceEndOffset(
        document: com.intellij.openapi.editor.Document,
        chars: CharSequence,
        line: Int,
    ): Int {
        val lineStart = document.getLineStartOffset(line)
        var offset = document.getLineEndOffset(line)
        while (offset > lineStart && (chars[offset - 1] == ' ' || chars[offset - 1] == '\t')) offset--
        return offset
    }

    private fun shouldShowInFocus(state: IndentScopeSettings.State): Boolean =
        shouldShowGuide(
            enabled = true,
            onlyActiveEditor = state.showOnlyInActiveEditor,
            focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner,
            editorComponent = editor.contentComponent,
        )

    private fun clearHighlight() {
        val current = highlighter ?: return
        highlighter = null
        highlightedStart = -1
        highlightedEnd = -1
        highlightedArgb = 0
        if (!editor.isDisposed) {
            editor.markupModel.removeHighlighter(current)
        }
    }

    override fun dispose() {
        if (disposed) return
        disposed = true

        updateAlarm.cancelAllRequests()
        if (!editor.isDisposed) {
            editor.caretModel.removeCaretListener(caretListener)
            editor.contentComponent.removeFocusListener(focusListener)
        }
        clearHighlight()
        Disposer.dispose(listenerDisposable)
    }

    companion object {
        const val ID = "scope-highlight"

        private const val UPDATE_DELAY_MS = 30

        private val LOG = Logger.getInstance(ScopeHighlightFeature::class.java)
    }
}

internal object ScopeHighlightFeatureFactory : EditorFeatureFactory {
    override fun create(context: EditorFeatureContext): EditorFeature = ScopeHighlightFeature(context)
}

/**
 * Background layer for the scope highlight. It sits above syntax colours and the
 * caret row but below warnings, errors and the selection, so diagnostics and the
 * user's selection always win the contrast.
 */
internal const val SCOPE_HIGHLIGHT_LAYER: Int = HighlighterLayer.ADDITIONAL_SYNTAX - 1

/**
 * Theme colour of the scope highlight at the configured opacity. The RGB channels
 * come from the scheme so every theme keeps its own hue; only the alpha changes.
 */
internal fun scopeHighlightColor(guideColor: Color, opacityPercent: Int): Color {
    val alpha = (guideColor.alpha * opacityPercent.coerceIn(0, 100) / 100f)
        .roundToInt()
        .coerceIn(0, 255)
    return Color(guideColor.red, guideColor.green, guideColor.blue, alpha)
}
