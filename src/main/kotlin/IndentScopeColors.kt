package com.access

import com.intellij.openapi.editor.colors.EditorColors
import com.intellij.openapi.editor.colors.EditorColorsScheme
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.ui.JBColor
import java.awt.Color

/**
 * Theme-aware guide color. The key is exposed in Settings → Editor → Color Scheme →
 * IndentScope and can be customized per color scheme. When IndentScope uses a custom
 * color in its own settings, that color takes precedence over the scheme.
 *
 * The key is created without default attributes because that overload is deprecated;
 * the plugin default is applied explicitly at the end of [guideColor] instead, so the
 * whole resolution chain is visible in one place.
 */
internal object IndentScopeColors {

    val GUIDE: TextAttributesKey = TextAttributesKey.createTextAttributesKey("INDENT_SCOPE_GUIDE")

    fun guideColor(scheme: EditorColorsScheme): Color? =
        scheme.getAttributes(GUIDE)?.foregroundColor
            ?: scheme.getColor(EditorColors.SELECTED_INDENT_GUIDE_COLOR)
            ?: scheme.getColor(EditorColors.INDENT_GUIDE_COLOR)
            ?: JBColor(DEFAULT_LIGHT, DEFAULT_DARK)

    private const val DEFAULT_LIGHT = 0x4A88C7
    private const val DEFAULT_DARK = 0x7A9CC6
}
