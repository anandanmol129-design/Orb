package de.mm20.launcher2.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import de.mm20.launcher2.orb.OrbFill
import de.mm20.launcher2.preferences.ClockWidgetStyle
import de.mm20.launcher2.preferences.OrbThemePreset
import de.mm20.launcher2.ui.theme.typography.fontfamily.GoogleSansFlex

/**
 * Outline rendering style shared across the orb, search bar (including morph animation),
 * widget cards, and app icons when a synced theme is active.
 */
enum class OrbOutlineStyle {
    Brush,
    Technical,
    NeonGlow,
    Chalk,
    Brutalist,
    SpecularGlass,
}

/**
 * Visual specification for a synced Orb theme preset.
 */
data class OrbThemeSpec(
    val preset: OrbThemePreset,
    val displayName: String,
    val tagline: String,
    val syncEnabled: Boolean,
    val outlineStyle: OrbOutlineStyle,
    val outlineColor: Color,
    val outlineShadowColor: Color = Color.Black,
    val accentColor: Color,
    val widgetSurfaceColor: Color? = null,
    val widgetSurfaceAlpha: Float? = null,
    val cardCornerRadiusDp: Float? = null,
    val searchBarStrokeWidthDp: Float = 5.5f,
    val widgetStrokeWidthDp: Float = 0f,
    val iconStrokeWidthDp: Float = 0f,
    val orbBodyColor: Color? = null,
    val orbInkColor: Color? = null,
    val orbFillOverride: OrbFill? = null,
    val fontFamily: FontFamily? = null,
    val boldDisplayFont: Boolean = false,
    val clockStyleOverride: ClockWidgetStyle? = null,
    val clockColorOverride: Color? = null,
    val primaryColorOverride: Color? = null,
)

private val googleSansFlexFamily: FontFamily by lazy { GoogleSansFlex(emptyMap()) }

fun orbThemeSpecFor(preset: OrbThemePreset, darkTheme: Boolean): OrbThemeSpec = when (preset) {
    OrbThemePreset.Default -> OrbThemeSpec(
        preset = OrbThemePreset.Default,
        displayName = "Default",
        tagline = "Independent launcher settings",
        syncEnabled = false,
        outlineStyle = OrbOutlineStyle.Brush,
        outlineColor = Color.White,
        accentColor = Color.White,
        searchBarStrokeWidthDp = 5.5f,
        widgetStrokeWidthDp = 0f,
        iconStrokeWidthDp = 0f,
    )

    OrbThemePreset.SumiInk -> OrbThemeSpec(
        preset = OrbThemePreset.SumiInk,
        displayName = "Sumi Ink",
        tagline = "Calligraphy brush & serif",
        syncEnabled = true,
        outlineStyle = OrbOutlineStyle.Brush,
        outlineColor = if (darkTheme) Color(0xFFF4EFE6) else Color(0xFF1A1817),
        accentColor = Color(0xFFD94436),
        widgetSurfaceColor = if (darkTheme) Color(0xFF171514) else Color(0xFFF6F1E7),
        cardCornerRadiusDp = 16f,
        searchBarStrokeWidthDp = 5.2f,
        widgetStrokeWidthDp = 3.2f,
        iconStrokeWidthDp = 2.4f,
        orbBodyColor = Color(0xFFF6F1E7),
        orbInkColor = Color(0xFF1A1817),
        fontFamily = FontFamily.Serif,
        clockStyleOverride = ClockWidgetStyle.Analog(),
        clockColorOverride = if (darkTheme) Color(0xFFF4EFE6) else Color(0xFF1A1817),
        primaryColorOverride = Color(0xFFD94436),
    )

    OrbThemePreset.Blueprint -> OrbThemeSpec(
        preset = OrbThemePreset.Blueprint,
        displayName = "Blueprint",
        tagline = "Technical draft & monospace",
        syncEnabled = true,
        outlineStyle = OrbOutlineStyle.Technical,
        outlineColor = Color(0xFF8BE4FF),
        accentColor = Color(0xFF4FC3F7),
        widgetSurfaceColor = Color(0xFF0C223A),
        widgetSurfaceAlpha = 0.86f,
        cardCornerRadiusDp = 4f,
        searchBarStrokeWidthDp = 2.0f,
        widgetStrokeWidthDp = 1.8f,
        iconStrokeWidthDp = 1.6f,
        orbFillOverride = OrbFill.Outline,
        orbInkColor = Color(0xFFD8F5FF),
        fontFamily = FontFamily.Monospace,
        clockStyleOverride = ClockWidgetStyle.Orbit,
        clockColorOverride = Color(0xFFD8F5FF),
        primaryColorOverride = Color(0xFF56CCF2),
    )

    OrbThemePreset.PhosphorCrt -> OrbThemeSpec(
        preset = OrbThemePreset.PhosphorCrt,
        displayName = "Phosphor CRT",
        tagline = "Retro neon glow & segment",
        syncEnabled = true,
        outlineStyle = OrbOutlineStyle.NeonGlow,
        outlineColor = Color(0xFF4AF626),
        accentColor = Color(0xFF4AF626),
        widgetSurfaceColor = Color(0xFF060E07),
        widgetSurfaceAlpha = 0.90f,
        cardCornerRadiusDp = 8f,
        searchBarStrokeWidthDp = 2.2f,
        widgetStrokeWidthDp = 2.0f,
        iconStrokeWidthDp = 1.8f,
        orbFillOverride = OrbFill.Outline,
        orbInkColor = Color(0xFF7DFF63),
        fontFamily = FontFamily.Monospace,
        clockStyleOverride = ClockWidgetStyle.Segment,
        clockColorOverride = Color(0xFF66FF4D),
        primaryColorOverride = Color(0xFF4AF626),
    )

    OrbThemePreset.ChalkSlate -> OrbThemeSpec(
        preset = OrbThemePreset.ChalkSlate,
        displayName = "Chalk & Slate",
        tagline = "Hand-sketched chalk & particles",
        syncEnabled = true,
        outlineStyle = OrbOutlineStyle.Chalk,
        outlineColor = Color(0xFFF0ECE1),
        accentColor = Color(0xFFF4C178),
        widgetSurfaceColor = Color(0xFF1F242B),
        widgetSurfaceAlpha = 0.88f,
        cardCornerRadiusDp = 18f,
        searchBarStrokeWidthDp = 3.0f,
        widgetStrokeWidthDp = 2.4f,
        iconStrokeWidthDp = 2.0f,
        orbFillOverride = OrbFill.Outline,
        orbInkColor = Color(0xFFF0ECE1),
        fontFamily = FontFamily.SansSerif,
        clockStyleOverride = ClockWidgetStyle.Particles,
        clockColorOverride = Color(0xFFF4EFE4),
        primaryColorOverride = Color(0xFFF4C178),
    )

    OrbThemePreset.NeoBrutalist -> OrbThemeSpec(
        preset = OrbThemePreset.NeoBrutalist,
        displayName = "Neo-Brutalist",
        tagline = "Bold border, hard shadow & flip",
        syncEnabled = true,
        outlineStyle = OrbOutlineStyle.Brutalist,
        outlineColor = if (darkTheme) Color(0xFFFFE500) else Color(0xFF121212),
        outlineShadowColor = if (darkTheme) Color(0xFF000000) else Color(0xFF121212),
        accentColor = Color(0xFFFFE500),
        widgetSurfaceColor = if (darkTheme) Color(0xFF1A1A1E) else Color(0xFFF7F3E3),
        widgetSurfaceAlpha = 0.98f,
        cardCornerRadiusDp = 6f,
        searchBarStrokeWidthDp = 3.0f,
        widgetStrokeWidthDp = 2.8f,
        iconStrokeWidthDp = 2.4f,
        orbBodyColor = Color(0xFFFFE500),
        orbInkColor = Color(0xFF121212),
        fontFamily = FontFamily.SansSerif,
        boldDisplayFont = true,
        clockStyleOverride = ClockWidgetStyle.Flip,
        clockColorOverride = if (darkTheme) Color(0xFFFFE500) else Color(0xFF121212),
        primaryColorOverride = Color(0xFFFFE500),
    )

    OrbThemePreset.LiquidGlass -> OrbThemeSpec(
        preset = OrbThemePreset.LiquidGlass,
        displayName = "Liquid Glass",
        tagline = "Specular frosted rim & sun arc",
        syncEnabled = true,
        outlineStyle = OrbOutlineStyle.SpecularGlass,
        outlineColor = Color.White,
        accentColor = Color(0xFFB3E5FC),
        widgetSurfaceColor = if (darkTheme) Color(0xFF182230) else Color(0xFFFFFFFF),
        widgetSurfaceAlpha = 0.28f,
        cardCornerRadiusDp = 24f,
        searchBarStrokeWidthDp = 2.0f,
        widgetStrokeWidthDp = 1.8f,
        iconStrokeWidthDp = 1.6f,
        orbFillOverride = OrbFill.Outline,
        orbInkColor = Color.White,
        fontFamily = googleSansFlexFamily,
        clockStyleOverride = ClockWidgetStyle.SunArc,
        clockColorOverride = Color.White,
        primaryColorOverride = Color(0xFF90CAF9),
    )
}

val LocalOrbTheme = compositionLocalOf {
    orbThemeSpecFor(OrbThemePreset.Default, darkTheme = true)
}
