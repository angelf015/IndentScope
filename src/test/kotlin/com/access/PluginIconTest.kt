package com.access

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.xml.parsers.DocumentBuilderFactory

class PluginIconTest {

    @Test
    fun lightAndDarkIconsAre40x40() {
        listOf("/META-INF/pluginIcon.svg", "/META-INF/pluginIcon_dark.svg").forEach { path ->
            val stream = javaClass.getResourceAsStream(path)
            assertNotNull("Missing icon resource: $path", stream)
            val document = stream!!.use {
                DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(it)
            }
            val root = document.documentElement
            assertEquals("Unexpected width for $path", "40", root.getAttribute("width"))
            assertEquals("Unexpected height for $path", "40", root.getAttribute("height"))
            assertEquals("Unexpected viewBox for $path", "0 0 40 40", root.getAttribute("viewBox"))
        }
    }

    @Test
    fun iconsUseTheZencodeGlyphWithoutTextElements() {
        listOf("/META-INF/pluginIcon.svg", "/META-INF/pluginIcon_dark.svg").forEach { path ->
            val svg = javaClass.getResourceAsStream(path)!!.use { it.readBytes().decodeToString() }
            assertTrue("$path must contain the Z glyph", svg.contains("M16.25 13H23.75L16.25 27H23.75"))
            assertTrue("$path must contain the left scope brace", svg.contains("M11 9C8.7 9"))
            assertTrue("$path must contain the right scope brace", svg.contains("M29 9C31.3 9"))
            assertTrue("$path must not rely on text elements", !svg.contains("<text"))
        }
    }
}
