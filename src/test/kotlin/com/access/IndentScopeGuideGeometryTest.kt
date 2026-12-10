package com.access

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.awt.geom.Path2D
import java.awt.geom.PathIterator
import java.awt.geom.Point2D

class IndentScopeGuideGeometryTest {

    /**
     * Flattens [path] and returns the points that sit on the vertical guide column.
     * Curves are flattened into short line segments, so only the exact tangent
     * points should fall on the column.
     */
    private fun pointsOnGuideColumn(path: Path2D.Float, guideX: Int): List<Point2D.Double> {
        val points = mutableListOf<Point2D.Double>()
        val iterator = path.getPathIterator(null, 0.01)
        val coords = DoubleArray(6)
        while (!iterator.isDone) {
            when (iterator.currentSegment(coords)) {
                PathIterator.SEG_MOVETO, PathIterator.SEG_LINETO ->
                    if (kotlin.math.abs(coords[0] - guideX) < 0.01) {
                        points += Point2D.Double(coords[0], coords[1])
                    }
            }
            iterator.next()
        }
        return points
    }

    @Test
    fun testVerticalStrokeStopsBeforeTheBottomCurve() {
        val guideX = 20
        val radius = 4f
        val bottom = 50
        val path = createScopePath(
            guideX = guideX,
            firstTextX = 24,
            firstY = 10,
            lastTextX = 24,
            lastY = bottom,
            drawArms = true,
            cornerRadius = radius,
        )

        val onGuide = pointsOnGuideColumn(path, guideX)

        assertEquals(
            "The vertical stroke must stop where the bottom curve starts, not overshoot past the arm",
            (bottom - radius).toDouble(),
            onGuide.maxOf { it.y },
            0.01,
        )
        assertEquals(
            "The vertical stroke must start where the top curve ends",
            (10 + radius).toDouble(),
            onGuide.minOf { it.y },
            0.01,
        )
    }

    @Test
    fun testBottomCurveKeepsTheArmAtTheClosingLineCenter() {
        val path = createScopePath(
            guideX = 20,
            firstTextX = 24,
            firstY = 10,
            lastTextX = 30,
            lastY = 50,
            drawArms = true,
            cornerRadius = 4f,
        )

        assertEquals(
            "The bottom arm must stay on the closing line center",
            50.0,
            path.bounds2D.maxY,
            0.01,
        )
        assertEquals(
            "The guide must still reach the closing text",
            30.0,
            path.bounds2D.maxX,
            0.01,
        )
    }

    @Test
    fun testSoftWrapSegmentsDoNotReintroduceTheBottomOvershoot() {
        val guideX = 20
        val bottom = 50
        val path = createScopePath(
            guideX = guideX,
            firstTextX = 24,
            firstY = 10,
            lastTextX = 24,
            lastY = bottom,
            drawArms = true,
            cornerRadius = 4f,
            hiddenYRanges = listOf(20..30),
        )

        val onGuide = pointsOnGuideColumn(path, guideX)

        assertEquals(
            "A split vertical stroke must still stop at the bottom curve",
            (bottom - 4f).toDouble(),
            onGuide.maxOf { it.y },
            0.01,
        )
    }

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
