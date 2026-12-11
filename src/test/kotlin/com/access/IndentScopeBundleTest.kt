package com.access

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.PropertyResourceBundle

class IndentScopeBundleTest {

    @Test
    fun englishBundleContainsSettingsStrings() {
        val bundle = load("messages/IndentScopeBundle.properties")

        assertEquals("ZenCode Guide", bundle.getString("action.IndentScope.ToggleGuide.text"))
        assertEquals("Enable ZenCode guide", bundle.getString("settings.enabled"))
    }

    @Test
    fun spanishBundleContainsTranslations() {
        val bundle = load("messages/IndentScopeBundle_es.properties")

        assertEquals("Guía de ZenCode", bundle.getString("action.IndentScope.ToggleGuide.text"))
        assertEquals("Activar la guía de ZenCode", bundle.getString("settings.enabled"))
        assertEquals("ZenCode (desactivada)", bundle.getString("statusBar.disabled"))
    }

    @Test
    fun everyPluginActionHasLocalizedTextAndDescription() {
        val document = javaClass.classLoader.getResourceAsStream("META-INF/plugin.xml")
            ?.use { stream ->
                javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(stream)
            }
        requireNotNull(document) { "Missing META-INF/plugin.xml" }
        val english = load("messages/IndentScopeBundle.properties")
        val spanish = load("messages/IndentScopeBundle_es.properties")
        val actions = document.getElementsByTagName("action")

        for (index in 0 until actions.length) {
            val action = actions.item(index) as org.w3c.dom.Element
            val id = action.getAttribute("id")
            assert(id.isNotBlank()) { "Every action must declare an id" }
            listOf("text", "description").forEach { attribute ->
                val inline = action.getAttribute(attribute)
                assert(!inline.startsWith("%")) {
                    "Action $id must not use a %-key in $attribute; use action.<id>.<attribute> in the bundle"
                }
                val key = "action.$id.$attribute"
                assert(english.containsKey(key)) { "Missing English $key" }
                assert(spanish.containsKey(key)) { "Missing Spanish $key" }
            }
        }
    }

    @Test
    fun bothBundlesContainTheSameKeys() {
        val english = load("messages/IndentScopeBundle.properties")
        val spanish = load("messages/IndentScopeBundle_es.properties")

        assertEquals(
            "The Spanish bundle must translate every English key",
            english.keySet().sorted(),
            spanish.keySet().sorted(),
        )
    }

    @Test
    fun bothBundlesUseTheSamePlaceholders() {
        val english = load("messages/IndentScopeBundle.properties")
        val spanish = load("messages/IndentScopeBundle_es.properties")

        english.keySet().forEach { key ->
            assertEquals(
                "Placeholders must match for $key",
                placeholders(english.getString(key)),
                placeholders(spanish.getString(key)),
            )
        }
    }

    @Test
    fun noBundleValueIsBlank() {
        listOf(
            "messages/IndentScopeBundle.properties",
            "messages/IndentScopeBundle_es.properties",
        ).forEach { path ->
            val bundle = load(path)
            bundle.keySet().forEach { key ->
                val value = bundle.getString(key)
                assert(!value.isNullOrBlank()) { "$path has a blank value for $key" }
            }
        }
    }

    private fun placeholders(text: String): List<String> =
        PLACEHOLDER.findAll(text).map { it.value }.sorted().toList()

    private fun load(path: String): PropertyResourceBundle {
        val stream = javaClass.classLoader.getResourceAsStream(path)
        requireNotNull(stream) { "Missing bundle resource: $path" }
        return stream.bufferedReader(Charsets.UTF_8).use { PropertyResourceBundle(it) }
    }

    private companion object {
        private val PLACEHOLDER = Regex("""\{\d+}|%(\d+\$)?[sd]""")
    }
}
