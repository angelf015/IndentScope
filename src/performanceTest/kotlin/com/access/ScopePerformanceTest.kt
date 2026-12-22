package com.access

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Large-file benchmarks and cache regression tests.
 *
 * These run in the dedicated `performanceTest` source set, not in `./gradlew test`.
 * The 3 s ceiling is intentionally generous: the baseline on a development Mac is
 * well below 1 s for 100 000 lines, and CI machines get extra margin without making
 * the assertion meaningless. Timing ceilings are not tightened: a regression that
 * repeats a walk for every caret still costs far less than 3 s on a development
 * machine, so repeated work is also checked by counting line lookups, which does not
 * depend on the clock.
 */
class ScopePerformanceTest {

    @Test
    fun textBracketIndexIsReusedForRepeatedQueries() {
        val text = buildString {
            append("fun main() {\n")
            repeat(2_000) { append("    doWork()\n") }
            append("}\n")
        }
        val lines = TextLineMap(text)
        val counting = CountingCharSequence(text)
        val scanner = TextBracketScanner(lines, counting, TextSyntax())

        val opener = scanner.lastUnmatchedOpenerOnLine(0)
        assertNotNull("The function brace should be found", opener)
        assertEquals('{', opener!!.char)

        val close = scanner.matchingCloser(opener)
        assertNotNull("The function brace should have a matching closer", close)
        val readsAfterBuild = counting.reads
        assertTrue(
            "The first query should build the document index",
            readsAfterBuild >= text.length / 2,
        )

        repeat(100) {
            assertEquals(close, scanner.matchingCloser(opener))
            assertEquals(opener.offset, scanner.matchingOpener(close!!))
        }

        assertEquals(
            "Repeated queries must not rescan the document from offset 0",
            readsAfterBuild,
            counting.reads,
        )
    }

    @Test(timeout = 20_000)
    fun largeTextFileGuideIsResolvedCorrectly() {
        val bodyLines = 100_000
        val text = buildString {
            append("fun main() {\n")
            repeat(bodyLines) { append("    work()\n") }
            append("}\n")
        }

        var guide: ScopeGuide? = null
        val elapsedMs = kotlin.system.measureTimeMillis {
            guide = detect(text, caretLine = bodyLines / 2)
        }

        assertNotNull("A very large block should still resolve its scope", guide)
        assertEquals(0, guide!!.anchorLine)
        assertEquals(bodyLines + 1, guide.endLine)
        assertTrue(
            "Resolving a 100 000-line block took ${elapsedMs}ms",
            elapsedMs < MAX_LARGE_FILE_MS,
        )
    }

    @Test(timeout = 20_000)
    fun largeNestedGuideChainIsResolved() {
        val depth = 5
        val bodyLines = 100_000
        val text = buildString {
            repeat(depth) { level ->
                append("    ".repeat(level)).append("if (level").append(level).append(") {\n")
            }
            repeat(bodyLines) {
                append("    ".repeat(depth)).append("work()\n")
            }
            for (level in depth - 1 downTo 0) {
                append("    ".repeat(level)).append("}\n")
            }
        }

        var guides: List<ScopeGuide> = emptyList()
        val elapsedMs = kotlin.system.measureTimeMillis {
            guides = detectGuides(text, caretLine = depth + bodyLines / 2, limit = depth)
        }

        assertEquals("Every enclosing scope must be returned", depth, guides.size)
        assertEquals("The outermost if must anchor the chain", 0, guides.last().anchorLine)
        assertTrue(
            "Resolving $depth enclosing guides took ${elapsedMs}ms",
            elapsedMs < MAX_LARGE_FILE_MS,
        )
    }

    @Test(timeout = 20_000)
    fun largeIndentationOnlyScopeIsBoundedAndCorrect() {
        val bodyLines = 100_000
        val text = buildString {
            append("def main():\n")
            repeat(bodyLines) { append("    work()\n") }
            append("\n")
        }

        var guide: ScopeGuide? = null
        val elapsedMs = kotlin.system.measureTimeMillis {
            guide = detect(
                text = text,
                caretLine = bodyLines / 2,
                fileName = "Example.py",
            )
        }

        assertNotNull("A large Python scope should still resolve its end", guide)
        assertEquals(0, guide!!.anchorLine)
        assertEquals(bodyLines, guide.endLine)
        assertTrue(
            "Resolving a 100 000-line indentation scope took ${elapsedMs}ms",
            elapsedMs < MAX_LARGE_FILE_MS,
        )
    }

    @Test
    fun caretMovesInsideOneIndentationBlockWalkItOnce() {
        val bodyLines = 100_000
        val text = indentationBlock(bodyLines)
        val plainLines = TextLineMap(text)
        val countingLines = CountingLineMap(plainLines)
        val detector = ScopeDetector(
            text,
            countingLines,
            TextBracketScanner(plainLines, text, TextSyntax.forFileName("Example.py")),
            tabSize = 4,
        )
        detector.findGuide(caretLine = 1)
        countingLines.lineStartCalls = 0

        for (caret in 2..51) {
            val guide = detector.findGuide(caret)
            assertNotNull("Caret $caret must keep the block guide", guide)
            assertEquals(0, guide!!.anchorLine)
        }

        assertTrue(
            "Fifty caret moves must not walk the body again (lookups: ${countingLines.lineStartCalls})",
            countingLines.lineStartCalls < bodyLines / 10,
        )
    }

    @Test(timeout = 20_000)
    fun caretSweepAcrossALargeIndentationBlockStaysBounded() {
        val text = indentationBlock(bodyLines = 100_000)
        val carets = (0 until 200).map { 1 + it * 500 }

        var anchors: List<Int?> = emptyList()
        val elapsedMs = kotlin.system.measureTimeMillis {
            val lines = TextLineMap(text)
            val detector = ScopeDetector(
                text,
                lines,
                TextBracketScanner(lines, text, TextSyntax.forFileName("Example.py")),
                tabSize = 4,
            )
            anchors = carets.map { detector.findGuide(it)?.anchorLine }
        }

        assertTrue("Every caret of the sweep must resolve the block", anchors.all { it == 0 })
        assertTrue(
            "A 200-caret sweep over a 100 000-line block took ${elapsedMs}ms",
            elapsedMs < MAX_LARGE_FILE_MS,
        )
    }

    @Test(timeout = 20_000)
    fun documentEditsRebuildTheAnalysisAndGuidesFollowTheText() {
        val edits = 4
        var elapsedMs = 0L
        for (edit in 0 until edits) {
            val bodyLines = 100_000 + edit
            val text = indentationBlock(bodyLines)
            elapsedMs += kotlin.system.measureTimeMillis {
                val lines = TextLineMap(text)
                val detector = ScopeDetector(
                    text,
                    lines,
                    TextBracketScanner(lines, text, TextSyntax.forFileName("Example.py")),
                    tabSize = 4,
                )
                for (caret in listOf(1, bodyLines / 2, bodyLines)) {
                    val guide = detector.findGuide(caret)
                    assertNotNull("Edit $edit must keep the block guide", guide)
                    assertEquals("Edit $edit must extend the guide to its last line", bodyLines, guide!!.endLine)
                }
            }
        }

        assertTrue(
            "$edits edits with analysis rebuilds took ${elapsedMs}ms",
            elapsedMs < MAX_LARGE_FILE_MS,
        )
    }

    private fun indentationBlock(bodyLines: Int): String = buildString {
        append("def main():\n")
        repeat(bodyLines) { append("    work()\n") }
        append("\n")
    }

    private fun detect(
        text: String,
        caretLine: Int,
        fileName: String = "Example.txt",
    ): ScopeGuide? = detectGuides(text, caretLine, limit = 1, fileName = fileName).firstOrNull()

    private fun detectGuides(
        text: String,
        caretLine: Int,
        limit: Int,
        fileName: String = "Example.txt",
    ): List<ScopeGuide> {
        val lines = TextLineMap(text)
        val brackets = TextBracketScanner(lines, text, TextSyntax.forFileName(fileName))
        return ScopeDetector(text, lines, brackets, tabSize = 4).findGuides(caretLine, limit)
    }

    /** Counts character accesses so a rescan cannot pass unnoticed. */
    private class CountingCharSequence(private val text: String) : CharSequence {
        var reads = 0
            private set

        override val length: Int
            get() = text.length

        override fun get(index: Int): Char {
            reads++
            return text[index]
        }

        override fun subSequence(startIndex: Int, endIndex: Int): CharSequence = text.subSequence(startIndex, endIndex)
    }

    /** Counts the detector's line lookups, so a walk that repeats for every caret shows up. */
    private class CountingLineMap(private val delegate: LineMap) : LineMap by delegate {
        var lineStartCalls = 0

        override fun lineStartOffset(line: Int): Int {
            lineStartCalls++
            return delegate.lineStartOffset(line)
        }
    }

    private companion object {
        private const val MAX_LARGE_FILE_MS = 3_000L
    }
}
