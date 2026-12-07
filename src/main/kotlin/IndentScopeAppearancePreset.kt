package com.access

/**
 * Named combinations of the numeric appearance options. Presets only change the
 * stroke, the corner radius and the opacity, so switching between them never
 * surprises a user who picked a custom color. The default preset also restores the
 * theme color, which makes it the "reset appearance" action of the panel.
 */
internal enum class IndentScopeAppearancePreset(
    private val strokeWidth: Double,
    private val cornerRadius: Int,
    private val opacityPercent: Int,
) {
    DEFAULT(
        IndentScopeSettings.DEFAULT_STROKE_WIDTH,
        IndentScopeSettings.DEFAULT_CORNER_RADIUS,
        IndentScopeSettings.DEFAULT_OPACITY_PERCENT,
    ),
    COMPACT(1.0, 2, 90),
    HIGH_CONTRAST(2.5, 6, 100),
    ;

    fun applyTo(state: IndentScopeSettings.State) {
        state.strokeWidth = strokeWidth
        state.cornerRadius = cornerRadius
        state.opacityPercent = opacityPercent
        if (this == DEFAULT) {
            state.customColorEnabled = false
            state.customColorRgb = IndentScopeSettings.DEFAULT_CUSTOM_COLOR_RGB
        }
    }
}
