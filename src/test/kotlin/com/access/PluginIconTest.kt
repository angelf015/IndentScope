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
            assertTrue("$path must contain the Z glyph", svg.contains("M15.5 13H24.5L15.5 27H24.5"))
            assertTrue("$path must contain the scope braces", svg.contains("M14.5 9C12.2 9"))
            assertTrue("$path must not rely on text elements", !svg.contains("<text"))
        }
    }
}
