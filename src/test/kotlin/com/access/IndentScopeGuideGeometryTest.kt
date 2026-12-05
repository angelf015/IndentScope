package com.access

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class IndentScopeGuideGeometryTest {

    @Test
    fun testColumnZeroGuideHasNoArms() {
        val path = createScopePath(
            guideX = 20,
            firstTextX = 20,
            firstY = 10,
            lastTextX = 20,
            lastY = 50,
            drawArms = false,
        )
        assertEquals(
            "A guide at column 0 must be a plain vertical line without end hooks",
            0.0,
            path.bounds2D.width,
            0.0,
        )
    }

    @Test
    fun testIndentedGuideKeepsRoundedArms() {
        val path = createScopePath(
            guideX = 20,
            firstTextX = 24,
            firstY = 10,
            lastTextX = 24,
            lastY = 50,
            drawArms = true,
        )
        assertEquals(
            "An indented guide must still reach the opener and closing text",
            4.0,
            path.bounds2D.width,
            0.001,
        )
    }

    @Test
    fun testColumnZeroGuideRunsBelowFirstLineAndAboveLastLine() {
        val extent = guideVerticalExtent(
            firstLineTopY = 10,
            firstLineBottomY = 30,
            lastLineTopY = 50,
            lastLineBottomY = 70,
            joinLineCenters = false,
            endsAtClosingLine = true,
        )
        assertNotNull(extent)
        assertEquals(
            "A column-0 guide must start below the line that opens the scope",
            30,
            extent!!.first,
        )
        assertEquals(
            "A column-0 guide must end above the closing line",
            50,
            extent.last,
        )
    }

    @Test
    fun testColumnZeroGuideCoversUnbracedLastBodyLine() {
        val extent = guideVerticalExtent(
            firstLineTopY = 10,
            firstLineBottomY = 30,
            lastLineTopY = 50,
            lastLineBottomY = 70,
            joinLineCenters = false,
            endsAtClosingLine = false,
        )
        assertNotNull(extent)
        assertEquals(
            "An unbraced scope starts below its first line",
            30,
            extent!!.first,
        )
        assertEquals(
            "An unbraced scope must cover its last body line",
            70,
            extent.last,
        )
    }

    @Test
    fun testArmedGuideStillJoinsLineCenters() {
        val extent = guideVerticalExtent(
            firstLineTopY = 10,
            firstLineBottomY = 30,
            lastLineTopY = 50,
            lastLineBottomY = 70,
            joinLineCenters = true,
            endsAtClosingLine = true,
        )
        assertNotNull(extent)
        assertEquals("Armed guides keep the existing top position", 20, extent!!.first)
        assertEquals("Armed guides keep the existing bottom position", 60, extent.last)
    }

    @Test
    fun testAdjacentColumnZeroLinesHaveNoGuide() {
        assertNull(
            "There is no room between adjacent opener and closing lines",
            guideVerticalExtent(
                firstLineTopY = 10,
                firstLineBottomY = 30,
                lastLineTopY = 30,
                lastLineBottomY = 50,
                joinLineCenters = false,
                endsAtClosingLine = true,
            ),
        )
    }
}
