package com.access

import com.intellij.openapi.editor.Document
import java.util.concurrent.ConcurrentHashMap

/**
 * Minimal line model shared by the editor-backed detector and the pure text
 * tests. All offsets refer to the same character sequence used by the detector.
 */
internal interface LineMap {
    val lineCount: Int

    fun lineStartOffset(line: Int): Int

    fun lineEndOffset(line: Int): Int

    fun lineNumber(offset: Int): Int
}

internal class DocumentLineMap(private val document: Document) : LineMap {
    override val lineCount: Int
        get() = document.lineCount

    override fun lineStartOffset(line: Int): Int = document.getLineStartOffset(line)

    override fun lineEndOffset(line: Int): Int = document.getLineEndOffset(line)

    override fun lineNumber(offset: Int): Int =
        document.getLineNumber(offset.coerceIn(0, document.textLength))
}

/**
 * Line map used by pure tests and by the text fallback. It is computed once and
 * keeps the detector independent from the IntelliJ editor API.
 */
internal class TextLineMap(private val text: CharSequence) : LineMap {
    private val starts: IntArray = buildList {
        add(0)
        text.forEachIndexed { index, ch ->
            if (ch == '\n') add(index + 1)
        }
    }.toIntArray()

    override val lineCount: Int
        get() = starts.size

    override fun lineStartOffset(line: Int): Int = starts[line]

    override fun lineEndOffset(line: Int): Int {
        val start = starts[line]
        if (line == starts.lastIndex) return text.length

        var end = starts[line + 1] - 1
        if (end > start && text[end - 1] == '\r') end--
        return end
    }

    override fun lineNumber(offset: Int): Int {
        val target = offset.coerceIn(0, text.length)
        var low = 0
        var high = starts.lastIndex
        while (low <= high) {
            val middle = (low + high) ushr 1
            if (starts[middle] <= target) {
                low = middle + 1
            } else {
                high = middle - 1
            }
        }
        return high.coerceAtLeast(0)
    }
}

internal data class ScopeGuide(
    val anchorLine: Int,
    val endLine: Int,
    val columnZero: Boolean = false,
    val endsAtClosingLine: Boolean = false,
)

/**
 * Resolves the current scope from indentation and bracket information. It has no
 * dependency on the editor or the platform, so the whole algorithm can be tested
 * with plain JUnit tests and a [TextLineMap].
 */
internal class ScopeDetector(
    private val chars: CharSequence,
    private val lines: LineMap,
    private val brackets: BracketResolver,
    tabSize: Int,
    private val allowedOpeners: Set<Char> = DEFAULT_ALLOWED_OPENERS,
    private val cancellation: CancellationChecker = NoCancellation,
) {
    private val tabSize = tabSize.coerceAtLeast(1)
    private val lineCount = lines.lineCount

    /**
     * Indentation walks already resolved for this document snapshot, keyed by the block
     * they start from. The analysis is shared by several features, so the map must
     * tolerate concurrent readers.
     */
    private val forwardScans = ConcurrentHashMap<ForwardScanKey, ForwardScan>()

    fun findGuide(caretLine: Int): ScopeGuide? = findGuides(caretLine, limit = 1).firstOrNull()

    /**
     * Returns the guide of the innermost enabled scope followed by its enclosing
     * scopes, up to [limit]. The first element is the same guide that [findGuide]
     * returns. Disabled scope types are skipped, so every returned guide belongs to
     * an enabled type.
     */
    fun findGuides(caretLine: Int, limit: Int): List<ScopeGuide> {
        if (lineCount == 0 || limit <= 0) return emptyList()

        val guides = mutableListOf<ScopeGuide>()
        var searchLine: Int? = caretLine.coerceIn(0, lineCount - 1)
        while (searchLine != null && guides.size < limit) {
            cancellation.checkCanceled()
            val guide = findSingleGuide(searchLine) ?: break
            // Walking above the anchor line must always find an outer scope. The
            // guard protects custom line maps from returning the same guide twice.
            if (guides.lastOrNull() == guide) break
            guides += guide
            searchLine = findPreviousNonBlankLine(guide.anchorLine)
        }
        return guides
    }

    private fun findSingleGuide(caretLine: Int): ScopeGuide? {
        var baseLine = findNearestNonBlankLine(caretLine) ?: return null

        while (true) {
            cancellation.checkCanceled()
            val baseIndent = leadingIndentOrBlank(baseLine)
            if (baseIndent < 0) return null

            // The guide belongs to the innermost block containing the caret. That block is
            // opened either by the base line itself (e.g. when the caret is on the `if`
            // line) or by the nearest non-blank line above it with a smaller indentation.
            // Anchoring the guide to that line is what IntelliJ does for regular indent
            // guides, instead of drawing it next to the block contents.
            val detectedOpenerLine = findScopeOpenerLine(baseLine, baseIndent) ?: return null
            val openerLine = adjustOpenerLine(detectedOpenerLine)
            val indentColumn = leadingIndentOrBlank(openerLine)
            if (indentColumn < 0) return null

            val scope = resolveScope(openerLine)
            if (isScopeTypeAllowed(scope)) {
                return buildGuide(openerLine, indentColumn, scope)
            }

            // The innermost scope has a type the user disabled (for example, a
            // multi-line call when parentheses are hidden). Continue with the nearest
            // enclosing candidate so the caret still gets the closest enabled guide.
            baseLine = findPreviousNonBlankLine(openerLine) ?: return null
        }
    }

    private fun isScopeTypeAllowed(scope: ScopeInfo?): Boolean =
        if (scope == null) {
            // An indentation-only scope (such as Python's `def`) belongs to the
            // "blocks" family because it has no bracket of its own.
            '{' in allowedOpeners
        } else {
            scope.opener in allowedOpeners
        }

    private fun buildGuide(openerLine: Int, indentColumn: Int, scope: ScopeInfo?): ScopeGuide? {
        val knownEndLine = scope?.endLine
        if (knownEndLine != null) {
            // Exact bracket matching knows the closing line even when the block has
            // an unusual indentation or a bracket-looking token inside a string.
            // A block that opens and closes on the same line has no vertical extent,
            // so it intentionally shows no guide.
            return if (knownEndLine > openerLine) {
                ScopeGuide(
                    anchorLine = scope.anchorLine,
                    endLine = knownEndLine,
                    columnZero = indentColumn == 0,
                    endsAtClosingLine = true,
                )
            } else {
                null
            }
        }

        val scan = forwardScan(scope?.bodyStartLine ?: openerLine, indentColumn, scope?.closer)
        if (scan.lastBodyLine < 0) return null

        val endLine = if (scan.closingLine >= 0) scan.closingLine else scan.lastBodyLine
        return ScopeGuide(
            anchorLine = scope?.anchorLine ?: openerLine,
            endLine = endLine,
            columnZero = indentColumn == 0,
            endsAtClosingLine = scan.closingLine >= 0,
        )
    }

    /**
     * Walks the indentation block that starts at [startLine] until a line at or below
     * [indentColumn] appears. Every caret inside the same block asks for the same walk,
     * so the answer is memoized for this snapshot; without it, each caret move in a long
     * Python-style body walks the body to its end again.
     */
    private fun forwardScan(startLine: Int, indentColumn: Int, closer: Char?): ForwardScan {
        val key = ForwardScanKey(startLine, indentColumn, closer)
        forwardScans[key]?.let { return it }

        var lastBodyLine = -1
        var closingLine = -1
        // Bracket-backed scopes end at an exact offset. Indentation-only scopes
        // (Python, for example) need a forward walk, so cap it to keep an unbalanced
        // block in a huge generated file from scanning to EOF on every update.
        val lastScannedLine = minOf(lineCount - 1, startLine + MAX_FORWARD_SCAN_LINES)
        for (line in startLine + 1..lastScannedLine) {
            if ((line and LINE_CANCEL_MASK) == 0) cancellation.checkCanceled()
            val indent = leadingIndentOrBlank(line)
            if (indent < 0) continue

            if (indent <= indentColumn) {
                // The block ends at its closing bracket, which is usually aligned
                // with the line that opens it. Include that line so the guide covers
                // the whole block instead of only the body. This is the fallback for
                // incomplete code, where the platform matcher cannot pair the brace.
                if (closer != null && brackets.firstCodeChar(line) == closer) {
                    closingLine = line
                }
                break
            }

            lastBodyLine = line
        }

        val scan = ForwardScan(lastBodyLine, closingLine)
        if (forwardScans.size >= MAX_CACHED_FORWARD_SCANS) forwardScans.clear()
        forwardScans[key] = scan
        return scan
    }

    /**
     * Indentation of [line] in visual columns, or -1 when the line is neutral. A line
     * is neutral when it is blank or contains only a comment: comments do not open,
     * continue or close an indentation scope, so they must be skipped exactly like
     * blank lines. Otherwise a column-0 comment would become the anchor of the next
     * indented body and the guide would start below the real opener.
     */
    private fun leadingIndentOrBlank(line: Int): Int {
        var offset = lines.lineStartOffset(line)
        val end = lines.lineEndOffset(line)

        var columns = 0
        while (offset < end) {
            if ((offset and CANCEL_MASK) == 0) cancellation.checkCanceled()
            when (chars[offset]) {
                ' ' -> columns += 1
                '\t' -> columns += tabSize - columns % tabSize
                else -> return if (brackets.hasCode(line)) columns else -1
            }
            offset++
        }
        return -1
    }

    /**
     * When the indentation scan selects the `) {` line of a declaration whose
     * parameters span several lines, walk back to the parenthesis that owns it so
     * the guide still starts on the `public`/`private` line.
     *
     * The closing parenthesis is not always the first token of that line: the last
     * parameter can share it (`TicketRepository ticketRepository) {`). In that case
     * the scan below anchors the guide on the continuation line itself, which paints
     * it over the parameter text, so the matching opener must be resolved from the
     * brace that closes the line instead.
     */
    private fun adjustOpenerLine(line: Int): Int {
        val firstOffset = firstSignificantOffset(line) ?: return line
        val first = chars[firstOffset]
        if (first != ')' && first != ']') {
            val brace = brackets.lastUnmatchedOpenerOnLine(line)
            if (brace?.char == '{') {
                braceContinuationOpenerLine(brace)?.let { return it }
            }
            return line
        }

        val openerOffset = brackets.matchingOpener(firstOffset) ?: return line
        return lines.lineNumber(openerOffset)
    }

    /**
     * Line of the parenthesis/bracket that a brace belongs to when that construct
     * started on an earlier line. The scan walks left from the brace over optional
     * declaration suffixes (`throws`, `->`, return types), so a multi-line signature
     * such as `TicketRepository ticketRepository) throws X {` anchors on the
     * declaration line instead of the continuation row. Member-access chains and
     * new statements stop the scan: their brace belongs to the current line.
     */
    private fun braceContinuationOpenerLine(brace: BracketOpener): Int? {
        val line = lines.lineNumber(brace.offset)
        val lineStart = lines.lineStartOffset(line)

        var offset = brace.offset - 1
        while (offset >= lineStart) {
            if ((offset and CANCEL_MASK) == 0) cancellation.checkCanceled()
            val ch = chars[offset]
            when {
                ch.isWhitespace() -> offset--
                ch == ')' || ch == ']' -> {
                    val opener = brackets.matchingOpener(offset)
                    if (opener != null) {
                        val openerLine = lines.lineNumber(opener)
                        if (openerLine < line) return openerLine
                    }
                    offset--
                }

                ch == '.' || ch == '{' || ch == '}' || ch == ';' || ch == '(' || ch == '[' -> return null
                else -> offset--
            }
        }
        return null
    }

    /**
     * Resolves what closes the scope opened on [openerLine]. A multi-line
     * declaration such as `public Foo(\n  args\n) {` opens both a parenthesis and a
     * brace; the brace is the real scope, so the guide must reach its `}` instead of
     * stopping at the signature's `)` or at the last body line.
     *
     * When the platform can pair the bracket, the exact closing line is returned.
     * Indentation is only used later as a fallback for incomplete code.
     */
    private fun resolveScope(openerLine: Int): ScopeInfo? {
        val opener = brackets.lastUnmatchedOpenerOnLine(openerLine) ?: return null

        if (opener.char == '{') {
            val closeOffset = brackets.matchingCloser(opener)
            return ScopeInfo(
                opener = '{',
                closer = '}',
                bodyStartLine = openerLine,
                endLine = closeOffset?.let { lines.lineNumber(it) },
                anchorLine = allmanAnchorLine(opener, openerLine),
            )
        }

        val closeOffset = brackets.matchingCloser(opener) ?: return ScopeInfo(
            opener = opener.char,
            closer = matchingCloser(opener.char),
            bodyStartLine = openerLine,
            anchorLine = openerLine,
        )

        val blockOpenOffset = brackets.findBlockOpenerAfter(closeOffset)
        if (blockOpenOffset != null) {
            val blockScope = BracketOpener('{', blockOpenOffset)
            val blockCloseOffset = brackets.matchingCloser(blockScope)
            return ScopeInfo(
                opener = '{',
                closer = '}',
                bodyStartLine = lines.lineNumber(blockOpenOffset),
                endLine = blockCloseOffset?.let { lines.lineNumber(it) },
                anchorLine = openerLine,
            )
        }

        return ScopeInfo(
            opener = opener.char,
            closer = matchingCloser(opener.char),
            bodyStartLine = openerLine,
            endLine = lines.lineNumber(closeOffset),
            anchorLine = openerLine,
        )
    }

    /**
     * Allman style puts the `{` on its own line. The platform matcher already knows
     * the declaration line for methods and control statements; for language
     * constructs where it returns the brace line (for example Java classes), walk
     * back to the previous non-blank line and reuse the same continuation logic as
     * multi-line signatures.
     */
    private fun allmanAnchorLine(opener: BracketOpener, openerLine: Int): Int {
        val firstOffset = firstSignificantOffset(openerLine) ?: return openerLine
        if (firstOffset != opener.offset) return openerLine

        val constructStart = brackets.codeConstructStart(opener.offset)
        if (constructStart != null) {
            val constructLine = lines.lineNumber(constructStart)
            if (constructLine < openerLine) {
                return adjustOpenerLine(constructLine)
            }
        }

        val previousLine = findPreviousNonBlankLine(openerLine) ?: return openerLine
        if (!isAllmanAnchorCandidate(previousLine)) return openerLine
        return adjustOpenerLine(previousLine)
    }

    /**
     * The previous line is a plausible declaration/header for an Allman brace when
     * it is not a comment, a statement terminator or another brace.
     */
    private fun isAllmanAnchorCandidate(line: Int): Boolean {
        val start = firstSignificantOffset(line) ?: return false
        val first = chars[start]
        if (first == '}' || first == '{' || first == ';' || first == '*' || first == '/') return false

        val end = lines.lineEndOffset(line)
        var last = end - 1
        while (last >= start && chars[last].isWhitespace()) last--
        if (last < start) return false

        return chars[last] != ';' && chars[last] != '{' && chars[last] != '}' && chars[last] != ','
    }

    private fun findPreviousNonBlankLine(line: Int): Int? {
        val firstLine = maxOf(0, line - MAX_LOOKBACK_LINES)
        for (previous in line - 1 downTo firstLine) {
            if ((previous and LINE_CANCEL_MASK) == 0) cancellation.checkCanceled()
            if (leadingIndentOrBlank(previous) >= 0) return previous
        }
        return null
    }

    private fun firstSignificantOffset(line: Int): Int? {
        val start = lines.lineStartOffset(line)
        val end = lines.lineEndOffset(line)

        for (offset in start until end) {
            if ((offset and CANCEL_MASK) == 0) cancellation.checkCanceled()
            if (!chars[offset].isWhitespace()) return offset
        }
        return null
    }

    private fun findScopeOpenerLine(baseLine: Int, baseIndent: Int): Int? {
        if (opensBlock(baseLine, baseIndent) || opensMultilineBracketScope(baseLine)) return baseLine

        val firstLine = maxOf(0, baseLine - MAX_LOOKBACK_LINES)
        for (line in baseLine - 1 downTo firstLine) {
            if ((line and LINE_CANCEL_MASK) == 0) cancellation.checkCanceled()
            val indent = leadingIndentOrBlank(line)
            if (indent >= 0 && indent < baseIndent) return line
        }
        return null
    }

    /**
     * An empty block has no indented body to detect, but its brackets still span
     * several lines. Treat that as a scope so the user sees the guide while the caret
     * is on the opener or on one of its blank body lines.
     */
    private fun opensMultilineBracketScope(line: Int): Boolean {
        val opener = brackets.lastUnmatchedOpenerOnLine(line) ?: return false
        val closeOffset = brackets.matchingCloser(opener) ?: return false
        return lines.lineNumber(closeOffset) > line
    }

    private fun opensBlock(line: Int, indent: Int): Boolean {
        val lastLine = minOf(lineCount - 1, line + MAX_BLANK_LINE_SEARCH)
        for (nextLine in line + 1..lastLine) {
            if ((nextLine and LINE_CANCEL_MASK) == 0) cancellation.checkCanceled()
            val nextIndent = leadingIndentOrBlank(nextLine)
            if (nextIndent < 0) continue
            return nextIndent > indent
        }
        return false
    }

    private fun findNearestNonBlankLine(caretLine: Int): Int? {
        if (leadingIndentOrBlank(caretLine) >= 0) return caretLine

        var above: Int? = null
        val firstLine = maxOf(0, caretLine - MAX_BLANK_LINE_SEARCH)
        for (line in caretLine - 1 downTo firstLine) {
            if ((line and LINE_CANCEL_MASK) == 0) cancellation.checkCanceled()
            if (leadingIndentOrBlank(line) >= 0) {
                above = line
                break
            }
        }
        var below: Int? = null
        val lastLine = minOf(lineCount - 1, caretLine + MAX_BLANK_LINE_SEARCH)
        for (line in caretLine + 1..lastLine) {
            if ((line and LINE_CANCEL_MASK) == 0) cancellation.checkCanceled()
            if (leadingIndentOrBlank(line) >= 0) {
                below = line
                break
            }
        }

        return when {
            above == null -> below
            below == null -> above
            // A blank line between an opener and its body belongs to the body, and so
            // does one between the body and the line that closes the block.
            leadingIndentOrBlank(below) > leadingIndentOrBlank(above) -> below
            else -> above
        }
    }

    private data class ScopeInfo(
        val opener: Char,
        val closer: Char?,
        val bodyStartLine: Int,
        val endLine: Int? = null,
        val anchorLine: Int,
    )

    private data class ForwardScanKey(
        val startLine: Int,
        val indentColumn: Int,
        val closer: Char?,
    )

    private data class ForwardScan(
        val lastBodyLine: Int,
        val closingLine: Int,
    )

    private companion object {
        const val CANCEL_MASK = 0xFFF
        const val LINE_CANCEL_MASK = 0x3FF

        val DEFAULT_ALLOWED_OPENERS = setOf('{', '(', '[')

        // Scopes are normally found within a few lines of the caret. These caps are
        // safety valves for generated files with pathological block sizes; they are
        // far above realistic source scopes, including very large modules.
        const val MAX_LOOKBACK_LINES = 200_000
        const val MAX_FORWARD_SCAN_LINES = 200_000
        const val MAX_BLANK_LINE_SEARCH = 5_000

        // Memoized walks live as long as the snapshot; the cap bounds memory when the
        // caret visits many blocks without any edit.
        const val MAX_CACHED_FORWARD_SCANS = 256
    }
}
