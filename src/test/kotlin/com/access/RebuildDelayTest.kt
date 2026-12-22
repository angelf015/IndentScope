package com.access

import org.junit.Assert.assertEquals
import org.junit.Test

class RebuildDelayTest {

    @Test
    fun smallDocumentsKeepTheBaseDelay() {
        assertEquals(20, rebuildDelayMs(lineCount = 0, baseDelayMs = 20))
        assertEquals(20, rebuildDelayMs(lineCount = 5_000, baseDelayMs = 20))
        assertEquals(30, rebuildDelayMs(lineCount = 5_000, baseDelayMs = 30))
    }

    @Test
    fun delayGrowsWithTheLineCount() {
        assertEquals(40, rebuildDelayMs(lineCount = 20_000, baseDelayMs = 20))
        assertEquals(100, rebuildDelayMs(lineCount = 50_000, baseDelayMs = 20))
        assertEquals(200, rebuildDelayMs(lineCount = 100_000, baseDelayMs = 20))
    }

    @Test
    fun delayIsBoundedForHugeDocuments() {
        assertEquals(200, rebuildDelayMs(lineCount = 5_000_000, baseDelayMs = 20))
    }
}
