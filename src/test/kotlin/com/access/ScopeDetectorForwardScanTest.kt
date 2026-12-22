package com.access

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScopeDetectorForwardScanTest {

    @Test
    fun caretsInsideOneIndentationBlockReuseTheForwardWalk() {
        val text = buildString {
            append("def main():\n")
            repeat(5_000) { append("    work()\n") }
        }
        val plainLines = TextLineMap(text)
        val countingLines = CountingLineMap(plainLines)
        val detector = ScopeDetector(
            text,
            countingLines,
            TextBracketScanner(plainLines, text, TextSyntax.forFileName("Example.py")),
            tabSize = 4,
        )

        val first = detector.findGuide(caretLine = 1)
        val firstWalk = countingLines.lineStartCalls
        countingLines.lineStartCalls = 0
        val second = detector.findGuide(caretLine = 2)

        assertNotNull("The block must resolve to a guide", first)
        assertEquals(5_000, first!!.endLine)
        assertEquals("Carets in the same block must agree on the guide", first, second)
        assertTrue(
            "The second caret must not walk the block again (first walk: $firstWalk lines)",
            countingLines.lineStartCalls < firstWalk / 10,
        )
    }

    @Test
    fun memoizedWalksMatchAFreshDetectorForEveryCaret() {
        val pythonLines = listOf(
            "class Repository:",
            "    def load(self):",
            "        if ready:",
            "            read()",
            "        write()",
            "",
            "    def save(self):",
            "        # keep",
            "        store()",
            "",
            "value = 1",
            "",
        )
        val unclosedKotlinLines = listOf(
            "fun first() {",
            "    if (ready) {",
            "        read()",
            "    write()",
            "fun second() {",
            "    store()",
            "",
        )

        assertSameGuidesAsFreshDetectors(pythonLines.joinToString("\n"), "Example.py")
        assertSameGuidesAsFreshDetectors(unclosedKotlinLines.joinToString("\n"), "Example.kt")
    }

    private fun assertSameGuidesAsFreshDetectors(text: String, fileName: String) {
        val syntax = TextSyntax.forFileName(fileName)
        val lines = TextLineMap(text)
        fun freshDetector() = ScopeDetector(text, lines, TextBracketScanner(lines, text, syntax), tabSize = 4)

        val shared = freshDetector()
        val carets = 0 until lines.lineCount
        val ascending = carets.map { shared.findGuides(it, limit = 5) }
        val descending = carets.reversed().map { shared.findGuides(it, limit = 5) }.reversed()

        for (caret in carets) {
            val expected = freshDetector().findGuides(caret, limit = 5)
            assertEquals("$fileName caret $caret, ascending walk", expected, ascending[caret])
            assertEquals("$fileName caret $caret, descending walk", expected, descending[caret])
        }
    }

    /** Counts the detector's own line lookups, which is where a block walk shows up. */
    private class CountingLineMap(private val delegate: LineMap) : LineMap by delegate {
        var lineStartCalls = 0

        override fun lineStartOffset(line: Int): Int {
            lineStartCalls++
            return delegate.lineStartOffset(line)
        }
    }
}
