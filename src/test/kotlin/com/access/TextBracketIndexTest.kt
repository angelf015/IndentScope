package com.access

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TextBracketIndexTest {

    @Test
    fun pairsNestedBracketsInBothDirections() {
        val index = TextBracketIndex("f(a[b]{c})", TextSyntax())

        assertEquals(9, index.matchingCloser(1))
        assertEquals(5, index.matchingCloser(3))
        assertEquals(8, index.matchingCloser(6))
        assertEquals(1, index.matchingOpener(9))
        assertEquals(3, index.matchingOpener(5))
        assertEquals(6, index.matchingOpener(8))
    }

    @Test
    fun mismatchedCloserLeavesBothBracketsUnpaired() {
        val index = TextBracketIndex("([)]", TextSyntax())

        assertNull(index.matchingCloser(0))
        assertEquals(3, index.matchingCloser(1))
        assertNull(index.matchingOpener(2))
        assertEquals(1, index.matchingOpener(3))
    }

    @Test
    fun bracketsInsideStringsAndCommentsAreNotCode() {
        val text = "val s = \"(\" // )\n/* ] */ x(y)"
        val index = TextBracketIndex(text, TextSyntax.forFileName("Example.kt"))

        assertNull(index.matchingCloser(text.indexOf('(')))
        assertEquals(text.lastIndexOf(')'), index.matchingCloser(text.lastIndexOf('(')))
    }

    @Test
    fun lookupsOutsideBracketsReturnNull() {
        val index = TextBracketIndex("abc(d", TextSyntax())

        assertNull(index.matchingCloser(0))
        assertNull(index.matchingCloser(3))
        assertNull(index.matchingOpener(100))
    }

    @Test
    fun deepNestingKeepsEveryPairAcrossGrowth() {
        val depth = 1_000
        val index = TextBracketIndex("(".repeat(depth) + ")".repeat(depth), TextSyntax())

        assertEquals(2 * depth - 1, index.matchingCloser(0))
        assertEquals(depth, index.matchingCloser(depth - 1))
        assertEquals(0, index.matchingOpener(2 * depth - 1))
    }

    @Test
    fun lastUnmatchedOpenerIgnoresBracketsClosedOnTheSameLine() {
        val text = "foo(a) {\n  x\n}"
        val index = TextBracketIndex(text, TextSyntax.forFileName("Example.kt"))

        assertEquals(
            BracketOpener('{', text.indexOf('{')),
            index.lastUnmatchedOpenerOnLine(start = 0, end = text.indexOf('\n')),
        )
    }

    @Test
    fun slashAloneIsCodeWhileLineCommentsHideTheirContent() {
        val text = "a / b\n// ( \nc(d)"
        val index = TextBracketIndex(text, TextSyntax.forFileName("Example.kt"))

        assertTrue(index.hasCode(0, 5))
        assertFalse(index.hasCode(6, 11))
        assertNull(index.matchingCloser(text.indexOf('(')))
        assertEquals(text.lastIndexOf(')'), index.matchingCloser(text.lastIndexOf('(')))
    }

    @Test
    fun nonAsciiCodeAndPythonHashCommentsFollowTheSameRules() {
        val text = "\u00e9(\u00f1) # )\n(x)"
        val index = TextBracketIndex(text, TextSyntax.forFileName("Example.py"))

        assertEquals(text.indexOf(')'), index.matchingCloser(text.indexOf('(')))
        assertFalse(index.hasCode(5, 8))
        assertNull(index.matchingOpener(text.indexOf(')', startIndex = 4)))
        assertEquals(text.lastIndexOf(')'), index.matchingCloser(text.lastIndexOf('(')))
    }
}
