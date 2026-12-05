package com.access

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.PropertyResourceBundle

class IndentScopeBundleTest {

    @Test
    fun englishBundleContainsSettingsStrings() {
        val bundle = load("messages/IndentScopeBundle.properties")

        assertEquals("IndentScope Guide", bundle.getString("action.toggle.text"))
        assertEquals("Enable IndentScope guide", bundle.getString("settings.enabled"))
    }

    @Test
    fun spanishBundleContainsTranslations() {
        val bundle = load("messages/IndentScopeBundle_es.properties")

        assertEquals("Guía de IndentScope", bundle.getString("action.toggle.text"))
        assertEquals("Activar la guía de IndentScope", bundle.getString("settings.enabled"))
        assertEquals("IndentScope (desactivada)", bundle.getString("statusBar.disabled"))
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
