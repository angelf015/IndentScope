package com.access

import com.intellij.openapi.editor.colors.ColorKey
import com.intellij.openapi.editor.colors.EditorColors
import com.intellij.openapi.editor.colors.EditorColorsScheme
import com.intellij.openapi.editor.markup.TextAttributes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.awt.Color
import java.lang.reflect.Proxy

/**
 * Verifies the documented color chain without starting an editor:
 *
 * 1. the plugin's custom color (applied by the controller/renderer),
 * 2. the **IndentScope guide** color of the active scheme,
 * 3. the scheme's selected indent-guide color,
 * 4. the scheme's normal indent-guide color,
 * 5. the plugin's theme-aware default.
 */
class IndentScopeColorsTest {

    @Test
    fun schemeGuideColorWinsOverAllFallbacks() {
        val scheme = scheme(
            attributes = TextAttributes().apply { foregroundColor = Color.RED },
            selected = Color.GREEN,
            normal = Color.BLUE,
        )

        assertEquals(Color.RED, IndentScopeColors.guideColor(scheme))
    }

    @Test
    fun selectedIndentGuideColorIsUsedWhenTheSchemeGuideIsNotSet() {
        val scheme = scheme(selected = Color.GREEN, normal = Color.BLUE)

        assertEquals(Color.GREEN, IndentScopeColors.guideColor(scheme))
    }

    @Test
    fun normalIndentGuideColorIsTheLastSchemeFallback() {
        val scheme = scheme(normal = Color.BLUE)

        assertEquals(Color.BLUE, IndentScopeColors.guideColor(scheme))
    }

    @Test
    fun pluginDefaultIsReturnedWhenTheSchemeHasNoGuideColors() {
        val scheme = scheme()

        assertNotNull(
            "The guide must remain visible even with an empty color scheme",
            IndentScopeColors.guideColor(scheme),
        )
    }

    @Test
    fun guideKeyUsesTheStableExternalName() {
        assertEquals("INDENT_SCOPE_GUIDE", IndentScopeColors.GUIDE.externalName)
    }

    @Test
    fun scopeHighlightKeepsTheGuideRgbAndAppliesOnlyAlpha() {
        val color = scopeHighlightColor(Color(0x12, 0x34, 0x56), opacityPercent = 20)

        assertEquals(0x123456, color.rgb and 0xFFFFFF)
        assertEquals("20 % of 255", 51, color.alpha)
    }

    @Test
    fun scopeHighlightClampsTheOpacity() {
        assertEquals(0, scopeHighlightColor(Color.RED, opacityPercent = 0).alpha)
        assertEquals(255, scopeHighlightColor(Color.RED, opacityPercent = 100).alpha)
        assertEquals(255, scopeHighlightColor(Color.RED, opacityPercent = 250).alpha)
        assertEquals(0, scopeHighlightColor(Color.RED, opacityPercent = -10).alpha)
    }

    /**
     * Minimal scheme used by the pure tests. It only answers the two lookups that
     * [IndentScopeColors.guideColor] performs, avoiding the platform services that a
     * real [com.intellij.openapi.editor.colors.impl.DefaultColorsScheme] needs.
     */
    private fun scheme(
        attributes: TextAttributes? = null,
        selected: Color? = null,
        normal: Color? = null,
    ): EditorColorsScheme = Proxy.newProxyInstance(
        EditorColorsScheme::class.java.classLoader,
        arrayOf(EditorColorsScheme::class.java),
    ) { _, method, args ->
        when {
            method.name == "getAttributes" -> attributes
            method.name == "getColor" -> when (args?.firstOrNull() as? ColorKey) {
                EditorColors.SELECTED_INDENT_GUIDE_COLOR -> selected
                EditorColors.INDENT_GUIDE_COLOR -> normal
                else -> null
            }
            else -> null
        }
    } as EditorColorsScheme
}
