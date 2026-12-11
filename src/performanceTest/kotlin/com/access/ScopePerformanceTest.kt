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
 * the assertion meaningless.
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

    private companion object {
        private const val MAX_LARGE_FILE_MS = 3_000L
    }
}
