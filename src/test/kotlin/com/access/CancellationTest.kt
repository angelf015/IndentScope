package com.access

import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class CancellationTest {

    @Test
    fun textBracketIndexCancellationAbortsTheBuild() {
        val text = buildString {
            repeat(20_000) { append("fun main() { work() }\n") }
        }
        var checks = 0
        val cancellation = CancellationChecker {
            checks++
            if (checks >= 2) throw TestCancellation()
        }
        val scanner = TextBracketScanner(
            TextLineMap(text),
            text,
            TextSyntax.forFileName("Example.txt"),
            cancellation,
        )

        try {
            scanner.lastUnmatchedOpenerOnLine(0)
            fail("The lexical index must honor cancellation")
        } catch (_: TestCancellation) {
            assertTrue("The index must check cancellation periodically", checks >= 2)
        }
    }

    @Test
    fun detectorCancellationAbortsTheForwardScan() {
        val text = "def main():\n" + "    work()\n".repeat(50_000)
        val lines = TextLineMap(text)
        var checks = 0
        val cancellation = CancellationChecker {
            checks++
            if (checks >= 5) throw TestCancellation()
        }
        val detector = ScopeDetector(
            chars = text,
            lines = lines,
            brackets = NoBrackets,
            tabSize = 4,
            allowedOpeners = setOf('{'),
            cancellation = cancellation,
        )

        try {
            detector.findGuide(1)
            fail("The detector must honor cancellation during long scans")
        } catch (_: TestCancellation) {
            assertTrue("The detector must check cancellation periodically", checks >= 5)
        }
    }

    private class TestCancellation : RuntimeException()

    private object NoBrackets : BracketResolver {
        override fun lastUnmatchedOpenerOnLine(line: Int): BracketOpener? = null
        override fun matchingCloser(opener: BracketOpener): Int? = null
        override fun matchingOpener(closeOffset: Int): Int? = null
        override fun firstCodeChar(line: Int): Char? = null
        override fun hasCode(line: Int): Boolean = true
        override fun findBlockOpenerAfter(closeOffset: Int): Int? = null
    }
}
