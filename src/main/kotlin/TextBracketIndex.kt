package com.access

import java.util.BitSet

/**
 * Immutable lexical snapshot used by [TextBracketScanner].
 *
 * Scanning a fallback document from offset 0 on every query is expensive (the
 * previous implementation did it for every opener, closer and code-char lookup).
 * This index tokenizes the document once, records which characters are code and
 * pairs every opening/closing bracket, so later queries are O(line) or
 * O(log brackets) instead of O(document).
 *
 * Brackets live in primitive arrays rather than a boxed map: the build allocates no
 * object per bracket, which matters because the index is rebuilt after edits.
 *
 * The index is built lazily by [TextBracketScanner] and then reused for every
 * guide update on the same document snapshot.
 */
internal class TextBracketIndex(
    private val chars: CharSequence,
    private val syntax: TextSyntax,
    private val cancellation: CancellationChecker = NoCancellation,
) {
    /** Marks characters that are real code, excluding strings and comments. */
    private val code = BitSet(chars.length)

    /**
     * Marks characters outside comments, including strings. Scope detection uses it
     * to distinguish a comment-only line (neutral, like a blank line) from a line
     * whose indentation belongs to real code.
     */
    private val significant = BitSet(chars.length)

    /** Offsets of the code brackets in document order. [partners] is aligned with it. */
    private val bracketOffsets = IntList()

    /** Index into [bracketOffsets] of the partner of each bracket, or [NO_PARTNER]. */
    private val partners = IntList()

    /** Line comment tokens as an array, so the build loop does not allocate an iterator per character. */
    private val lineCommentTokens: Array<String> = syntax.lineComments.toTypedArray()

    /**
     * ASCII characters that can begin a comment, string or bracket. Other ASCII characters
     * are plain code and skip the token checks in the build loop.
     */
    private val tokenStarts = BooleanArray(ASCII_LIMIT).also { table ->
        for (ch in "()[]{}\"'/@`") table[ch.code] = true
        for (token in lineCommentTokens) {
            val first = token.firstOrNull()
            if (first != null && first.code < ASCII_LIMIT) table[first.code] = true
        }
    }

    init {
        build()
    }

    fun matchingCloser(openOffset: Int): Int? =
        partnerOffset(openOffset)?.takeIf { it > openOffset }

    fun matchingOpener(closeOffset: Int): Int? =
        partnerOffset(closeOffset)?.takeIf { it < closeOffset }

    /**
     * Last code opener on the line that has no closer on that same line.
     * Openers closed later still act as the line's scope opener, which is what
     * [ScopeDetector] needs, so only closers before [end] are discounted.
     */
    fun lastUnmatchedOpenerOnLine(start: Int, end: Int): BracketOpener? {
        var result: BracketOpener? = null
        var offset = code.nextSetBit(start)
        while (offset in start until end) {
            if ((offset and CANCEL_MASK) == 0) cancellation.checkCanceled()
            val ch = chars[offset]
            if (ch == '(' || ch == '[' || ch == '{') {
                val closeOffset = partnerOffset(offset)
                if (closeOffset == null || closeOffset >= end) {
                    result = BracketOpener(ch, offset)
                }
            }
            offset = code.nextSetBit(offset + 1)
        }
        return result
    }

    /** First non-whitespace code character in the range, if any. */
    fun firstCodeOffset(start: Int, end: Int): Int? {
        var offset = code.nextSetBit(start)
        while (offset in start until end) {
            if ((offset and CANCEL_MASK) == 0) cancellation.checkCanceled()
            if (!chars[offset].isWhitespace()) return offset
            offset = code.nextSetBit(offset + 1)
        }
        return null
    }

    fun findBraceOnLine(start: Int, end: Int): Int? {
        var offset = code.nextSetBit(start)
        while (offset in start until end) {
            if ((offset and CANCEL_MASK) == 0) cancellation.checkCanceled()
            if (chars[offset] == '{') return offset
            offset = code.nextSetBit(offset + 1)
        }
        return null
    }

    /**
     * Whether the range contains a non-whitespace character outside a comment.
     * Strings count as content: a line that only contains a string literal is a
     * real statement, while a line that only contains `// ...` or `/* ... */` is
     * neutral for scope detection.
     */
    fun hasCode(start: Int, end: Int): Boolean {
        var offset = significant.nextSetBit(start)
        while (offset in start until end) {
            if ((offset and CANCEL_MASK) == 0) cancellation.checkCanceled()
            if (!chars[offset].isWhitespace()) return true
            offset = significant.nextSetBit(offset + 1)
        }
        return false
    }

    private fun addBracket(offset: Int): Int {
        partners.add(NO_PARTNER)
        return bracketOffsets.add(offset)
    }

    /** Offset of the bracket paired with [offset], or null when it is unpaired or not a bracket. */
    private fun partnerOffset(offset: Int): Int? {
        val index = bracketOffsets.binarySearch(offset)
        if (index < 0) return null
        val partner = partners[index]
        return if (partner == NO_PARTNER) null else bracketOffsets[partner]
    }

    private fun build() {
        val openers = IntList()
        var i = 0
        var lineComment: String? = null
        var blockDepth = 0
        var string: StringState? = null
        val length = chars.length

        while (i < length) {
            if ((i and CANCEL_MASK) == 0) cancellation.checkCanceled()
            val ch = chars[i]

            if (lineComment != null) {
                if (ch == '\n') lineComment = null
                i++
                continue
            }

            if (blockDepth > 0) {
                if (syntax.nestedBlockComments && ch == '/' && i + 1 < length && chars[i + 1] == '*') {
                    blockDepth++
                    i += 2
                    continue
                }
                if (ch == '*' && i + 1 < length && chars[i + 1] == '/') {
                    blockDepth--
                    i += 2
                    continue
                }
                i++
                continue
            }

            val currentString = string
            if (currentString != null) {
                significant.set(i)
                if (currentString.escape && ch == '\\') {
                    significant.set(i + 1)
                    i += 2
                    continue
                }
                if (currentString.doubledDelimiter &&
                    ch == currentString.delimiter[0] &&
                    i + 1 < length &&
                    chars[i + 1] == currentString.delimiter[0]
                ) {
                    i += 2
                    continue
                }
                if (matchesAt(i, length, currentString.delimiter)) {
                    string = null
                    i += currentString.delimiter.length
                    continue
                }
                i++
                continue
            }

            if (ch.code < ASCII_LIMIT && !tokenStarts[ch.code]) {
                code.set(i)
                significant.set(i)
                i++
                continue
            }

            val lineToken = lineCommentTokens.firstOrNull { matchesAt(i, length, it) }
            if (lineToken != null) {
                lineComment = lineToken
                i += lineToken.length
                continue
            }
            if (syntax.blockComments && ch == '/' && i + 1 < length && chars[i + 1] == '*') {
                blockDepth = 1
                i += 2
                continue
            }
            if (syntax.verbatimStrings && ch == '@' && i + 1 < length && chars[i + 1] == '"') {
                significant.set(i)
                significant.set(i + 1)
                string = StringState("\"", escape = false, doubledDelimiter = true)
                i += 2
                continue
            }
            if (syntax.backtickStrings && ch == '`') {
                significant.set(i)
                string = StringState("`", escape = syntax.backtickEscapes, doubledDelimiter = false)
                i++
                continue
            }
            if (syntax.tripleQuotedStrings && ch == '"' && matchesAt(i, length, "\"\"\"")) {
                significant.set(i, i + 3)
                string = StringState("\"\"\"", escape = syntax.tripleQuoteEscapes, doubledDelimiter = false)
                i += 3
                continue
            }
            if (syntax.tripleQuotedStrings && ch == '\'' && matchesAt(i, length, "'''")) {
                significant.set(i, i + 3)
                string = StringState("'''", escape = syntax.tripleQuoteEscapes, doubledDelimiter = false)
                i += 3
                continue
            }
            if (ch == '"' || ch == '\'') {
                significant.set(i)
                string = StringState(ch.toString(), escape = true, doubledDelimiter = syntax.doubledQuoteEscapes)
                i++
                continue
            }

            code.set(i)
            significant.set(i)
            when (ch) {
                '(', '[', '{' -> openers.add(addBracket(i))
                ')', ']', '}' -> {
                    val index = addBracket(i)
                    if (openers.isNotEmpty() && chars[bracketOffsets[openers.last()]] == matchingOpener(ch)) {
                        val opener = openers.removeLast()
                        partners[opener] = index
                        partners[index] = opener
                    }
                }
            }
            i++
        }
    }

    private fun matchesAt(offset: Int, end: Int, token: String): Boolean {
        if (offset + token.length > end) return false
        for (index in token.indices) {
            if (chars[offset + index] != token[index]) return false
        }
        return true
    }

    private companion object {
        const val CANCEL_MASK = 0xFFF
        const val NO_PARTNER = -1
        const val ASCII_LIMIT = 128
    }

    private data class StringState(
        val delimiter: String,
        val escape: Boolean,
        val doubledDelimiter: Boolean,
    )

    /** Growable array of ints, so the bracket table holds no boxed offsets. */
    private class IntList {
        private var values = IntArray(INITIAL_CAPACITY)

        var size = 0
            private set

        operator fun get(index: Int): Int = values[index]

        operator fun set(index: Int, value: Int) {
            values[index] = value
        }

        /** Appends [value] and returns its index. */
        fun add(value: Int): Int {
            if (size == values.size) values = values.copyOf(values.size * 2)
            values[size] = value
            return size++
        }

        fun last(): Int = values[size - 1]

        fun removeLast(): Int = values[--size]

        fun isNotEmpty(): Boolean = size > 0

        /** Binary search; the offsets are added in document order, so they stay sorted. */
        fun binarySearch(value: Int): Int = java.util.Arrays.binarySearch(values, 0, size, value)

        private companion object {
            const val INITIAL_CAPACITY = 64
        }
    }
}
