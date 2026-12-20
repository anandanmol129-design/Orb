package de.mm20.launcher2.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.text.font.FontFamily
import de.mm20.launcher2.orb.OrbFill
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
 * Surface treatment drawn inside themed widget cards, search bar, and orb body.
 */
enum class OrbSurfaceStyle {
    Standard,
    WashiInk,
    BlueprintGrid,
    CrtScanlines,
    ChalkBoard,
    BrutalistPaper,
    FrostedGlass,
}

/**
 * Complete Material 3 color palette tokens for a cohesive synced theme.
 */
data class OrbThemePalette(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val surface: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val outline: Color,
    val outlineVariant: Color,
)

/**
 * Visual specification for a synced Orb theme preset.
 *
 * Syncs color scheme, surface treatment, outline style, icon frame, font, and clock color
 * while always preserving the user's selected clock face from Clock settings.
 */
data class OrbThemeSpec(
    val preset: OrbThemePreset,
    val displayName: String,
    val tagline: String,
    val syncEnabled: Boolean,
    val outlineStyle: OrbOutlineStyle,
    val surfaceStyle: OrbSurfaceStyle = OrbSurfaceStyle.Standard,
    val palette: OrbThemePalette? = null,
    val outlineColor: Color,
    val outlineShadowColor: Color = Color.Black,
    val accentColor: Color,
    val widgetSurfaceColor: Color? = null,
    val widgetSurfaceAlpha: Float? = null,
    val cardCornerRadiusDp: Float? = null,
    val searchBarStrokeWidthDp: Float = 5.5f,
    val widgetStrokeWidthDp: Float = 0f,
    val iconStrokeWidthDp: Float = 0f,
    val iconPlateColor: Color? = null,
    val iconDarkColor: Color? = null,
    val iconLightColor: Color? = null,
    val iconTintStrength: Float = 0f,
    val orbBodyColor: Color? = null,
    val orbInkColor: Color? = null,
    val orbFillOverride: OrbFill? = null,
    val fontFamily: FontFamily? = null,
    val boldDisplayFont: Boolean = false,
    val letterSpacingEm: Float? = null,
    val clockColorOverride: Color? = null,
)

private val googleSansFlexFamily: FontFamily by lazy { GoogleSansFlex(emptyMap()) }

fun orbThemeSpecFor(preset: OrbThemePreset, darkTheme: Boolean): OrbThemeSpec = when (preset) {
    OrbThemePreset.Default -> OrbThemeSpec(
        preset = OrbThemePreset.Default,
        displayName = "Default",
        tagline = "Independent launcher settings",
        syncEnabled = false,
        outlineStyle = OrbOutlineStyle.Brush,
        surfaceStyle = OrbSurfaceStyle.Standard,
        outlineColor = Color.White,
        accentColor = Color.White,
        searchBarStrokeWidthDp = 5.5f,
        widgetStrokeWidthDp = 0f,
        iconStrokeWidthDp = 0f,
    )

    OrbThemePreset.SumiInk -> {
        val palette = if (darkTheme) {
            OrbThemePalette(
                primary = Color(0xFFD9483B),
                onPrimary = Color(0xFFFFF8F6),
                primaryContainer = Color(0xFF42221E),
                onPrimaryContainer = Color(0xFFFFDAD5),
                secondary = Color(0xFFCBBBA4),
                onSecondary = Color(0xFF282018),
                secondaryContainer = Color(0xFF332B24),
                onSecondaryContainer = Color(0xFFEDE4D5),
                surface = Color(0xFF171514),
                onSurface = Color(0xFFF3EDE2),
                onSurfaceVariant = Color(0xFFB8AFA2),
                surfaceContainerLowest = Color(0xFF110F0E),
                surfaceContainerLow = Color(0xFF1C1917),
                surfaceContainer = Color(0xFF221E1B),
                surfaceContainerHigh = Color(0xFF2A2521),
                surfaceContainerHighest = Color(0xFF342E29),
                outline = Color(0xFFE7DFD1),
                outlineVariant = Color(0xFF4A423A),
            )
        } else {
            OrbThemePalette(
                primary = Color(0xFFC6392A),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFF7D9D4),
                onPrimaryContainer = Color(0xFF410E0B),
                secondary = Color(0xFF5F5143),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFE6DCCB),
                onSecondaryContainer = Color(0xFF2B2219),
                surface = Color(0xFFF6F0E4),
                onSurface = Color(0xFF1B1816),
                onSurfaceVariant = Color(0xFF60574D),
                surfaceContainerLowest = Color(0xFFFCF8F0),
                surfaceContainerLow = Color(0xFFF1EADC),
                surfaceContainer = Color(0xFFEBE2D2),
                surfaceContainerHigh = Color(0xFFE3D9C7),
                surfaceContainerHighest = Color(0xFFDAD0BC),
                outline = Color(0xFF1E1B19),
                outlineVariant = Color(0xFFC8BCA8),
            )
        }
        OrbThemeSpec(
            preset = OrbThemePreset.SumiInk,
            displayName = "Sumi Ink",
            tagline = "Washi paper, ink & vermilion",
            syncEnabled = true,
            outlineStyle = OrbOutlineStyle.Brush,
            surfaceStyle = OrbSurfaceStyle.WashiInk,
            palette = palette,
            outlineColor = if (darkTheme) Color(0xFFF3EDE2) else Color(0xFF1E1B19),
            accentColor = Color(0xFFD9483B),
            widgetSurfaceColor = palette.surface,
            widgetSurfaceAlpha = 0.94f,
            cardCornerRadiusDp = 16f,
            searchBarStrokeWidthDp = 3.2f,
            widgetStrokeWidthDp = 2.0f,
            iconStrokeWidthDp = 1.35f,
            iconPlateColor = palette.surfaceContainerHigh,
            iconDarkColor = Color(0xFF1A1715),
            iconLightColor = Color(0xFFF3EDE2),
            iconTintStrength = 0.78f,
            orbBodyColor = if (darkTheme) Color(0xFFF3EDE2) else Color(0xFF1E1B19),
            orbInkColor = if (darkTheme) Color(0xFF191715) else Color(0xFFF3EDE2),
            fontFamily = FontFamily.Serif,
            clockColorOverride = if (darkTheme) Color(0xFFF3EDE2) else Color(0xFF1B1816),
        )
    }

    OrbThemePreset.Blueprint -> {
        val palette = OrbThemePalette(
            primary = Color(0xFF5CE1FF),
            onPrimary = Color(0xFF003547),
            primaryContainer = Color(0xFF0E4368),
            onPrimaryContainer = Color(0xFFC7F2FF),
            secondary = Color(0xFF8EC5E0),
            onSecondary = Color(0xFF06253A),
            secondaryContainer = Color(0xFF10314F),
            onSecondaryContainer = Color(0xFFD3EFFF),
            surface = Color(0xFF0B1F36),
            onSurface = Color(0xFFE6F7FF),
            onSurfaceVariant = Color(0xFF8EC5E0),
            surfaceContainerLowest = Color(0xFF071626),
            surfaceContainerLow = Color(0xFF0D243D),
            surfaceContainer = Color(0xFF102A47),
            surfaceContainerHigh = Color(0xFF133154),
            surfaceContainerHighest = Color(0xFF183B64),
            outline = Color(0xFF7BE0FF),
            outlineVariant = Color(0xFF28557E),
        )
        OrbThemeSpec(
            preset = OrbThemePreset.Blueprint,
            displayName = "Blueprint",
            tagline = "Drafting grid & crisp mono",
            syncEnabled = true,
            outlineStyle = OrbOutlineStyle.Technical,
            surfaceStyle = OrbSurfaceStyle.BlueprintGrid,
            palette = palette,
            outlineColor = Color(0xFF7BE0FF),
            accentColor = Color(0xFF5CE1FF),
            widgetSurfaceColor = palette.surface,
            widgetSurfaceAlpha = 0.90f,
            cardCornerRadiusDp = 4f,
            searchBarStrokeWidthDp = 1.5f,
            widgetStrokeWidthDp = 1.25f,
            iconStrokeWidthDp = 1.15f,
            iconPlateColor = Color(0xFF0C233D),
            iconDarkColor = Color(0xFF0A213A),
            iconLightColor = Color(0xFFCCF3FF),
            iconTintStrength = 0.95f,
            orbFillOverride = OrbFill.Outline,
            orbInkColor = Color(0xFFE6F7FF),
            fontFamily = FontFamily.Monospace,
            clockColorOverride = Color(0xFFE6F7FF),
        )
    }

    OrbThemePreset.PhosphorCrt -> {
        val palette = OrbThemePalette(
            primary = Color(0xFF4AF626),
            onPrimary = Color(0xFF032100),
            primaryContainer = Color(0xFF0F3512),
            onPrimaryContainer = Color(0xFFB6FFAB),
            secondary = Color(0xFF76D964),
            onSecondary = Color(0xFF072104),
            secondaryContainer = Color(0xFF0D260F),
            onSecondaryContainer = Color(0xFFB9F7AF),
            surface = Color(0xFF060E07),
            onSurface = Color(0xFF9EFF8F),
            onSurfaceVariant = Color(0xFF5DA856),
            surfaceContainerLowest = Color(0xFF030804),
            surfaceContainerLow = Color(0xFF08130A),
            surfaceContainer = Color(0xFF0A180D),
            surfaceContainerHigh = Color(0xFF0D1E10),
            surfaceContainerHighest = Color(0xFF122816),
            outline = Color(0xFF4AF626),
            outlineVariant = Color(0xFF1E521F),
        )
        OrbThemeSpec(
            preset = OrbThemePreset.PhosphorCrt,
            displayName = "Phosphor CRT",
            tagline = "Scanlines & phosphor glow",
            syncEnabled = true,
            outlineStyle = OrbOutlineStyle.NeonGlow,
            surfaceStyle = OrbSurfaceStyle.CrtScanlines,
            palette = palette,
            outlineColor = Color(0xFF4AF626),
            accentColor = Color(0xFF4AF626),
            widgetSurfaceColor = palette.surface,
            widgetSurfaceAlpha = 0.92f,
            cardCornerRadiusDp = 8f,
            searchBarStrokeWidthDp = 1.6f,
            widgetStrokeWidthDp = 1.35f,
            iconStrokeWidthDp = 1.25f,
            iconPlateColor = Color(0xFF08140A),
            iconDarkColor = Color(0xFF041005),
            iconLightColor = Color(0xFF72FF59),
            iconTintStrength = 0.96f,
            orbFillOverride = OrbFill.Outline,
            orbInkColor = Color(0xFF8CFF78),
            fontFamily = FontFamily.Monospace,
            clockColorOverride = Color(0xFF72FF59),
        )
    }

    OrbThemePreset.ChalkSlate -> {
        val palette = OrbThemePalette(
            primary = Color(0xFFF0BE74),
            onPrimary = Color(0xFF332100),
            primaryContainer = Color(0xFF3D3426),
            onPrimaryContainer = Color(0xFFFFE6BE),
            secondary = Color(0xFFD5CEC2),
            onSecondary = Color(0xFF282520),
            secondaryContainer = Color(0xFF2E343E),
            onSecondaryContainer = Color(0xFFEDE8DE),
            surface = Color(0xFF1E232A),
            onSurface = Color(0xFFF2EDE2),
            onSurfaceVariant = Color(0xFFB7B3AA),
            surfaceContainerLowest = Color(0xFF181C22),
            surfaceContainerLow = Color(0xFF21262E),
            surfaceContainer = Color(0xFF252B34),
            surfaceContainerHigh = Color(0xFF2B313B),
            surfaceContainerHighest = Color(0xFF323944),
            outline = Color(0xFFEAE4D7),
            outlineVariant = Color(0xFF48505C),
        )
        OrbThemeSpec(
            preset = OrbThemePreset.ChalkSlate,
            displayName = "Chalk & Slate",
            tagline = "Soft chalkboard & dusty ochre",
            syncEnabled = true,
            outlineStyle = OrbOutlineStyle.Chalk,
            surfaceStyle = OrbSurfaceStyle.ChalkBoard,
            palette = palette,
            outlineColor = Color(0xFFEAE4D7),
            accentColor = Color(0xFFF0BE74),
            widgetSurfaceColor = palette.surface,
            widgetSurfaceAlpha = 0.90f,
            cardCornerRadiusDp = 16f,
            searchBarStrokeWidthDp = 2.2f,
            widgetStrokeWidthDp = 1.6f,
            iconStrokeWidthDp = 1.35f,
            iconPlateColor = Color(0xFF232830),
            iconDarkColor = Color(0xFF20262E),
            iconLightColor = Color(0xFFF2ECE0),
            iconTintStrength = 0.82f,
            orbFillOverride = OrbFill.Outline,
            orbInkColor = Color(0xFFF2EDE2),
            fontFamily = FontFamily.SansSerif,
            letterSpacingEm = 0.02f,
            clockColorOverride = Color(0xFFF4EFE4),
        )
    }

    OrbThemePreset.NeoBrutalist -> {
        val palette = if (darkTheme) {
            OrbThemePalette(
                primary = Color(0xFFFFE500),
                onPrimary = Color(0xFF111111),
                primaryContainer = Color(0xFF3A3500),
                onPrimaryContainer = Color(0xFFFFF066),
                secondary = Color(0xFFFAF6EB),
                onSecondary = Color(0xFF111111),
                secondaryContainer = Color(0xFF2A2A33),
                onSecondaryContainer = Color(0xFFFAF6EB),
                surface = Color(0xFF18181D),
                onSurface = Color(0xFFFAF6EB),
                onSurfaceVariant = Color(0xFFC5C1B4),
                surfaceContainerLowest = Color(0xFF111115),
                surfaceContainerLow = Color(0xFF1B1B21),
                surfaceContainer = Color(0xFF1F1F26),
                surfaceContainerHigh = Color(0xFF24242C),
                surfaceContainerHighest = Color(0xFF2B2B35),
                outline = Color(0xFFFFE500),
                outlineVariant = Color(0xFF474752),
            )
        } else {
            OrbThemePalette(
                primary = Color(0xFFFFE500),
                onPrimary = Color(0xFF111111),
                primaryContainer = Color(0xFFFFF380),
                onPrimaryContainer = Color(0xFF111111),
                secondary = Color(0xFF111111),
                onSecondary = Color(0xFFF6F0DF),
                secondaryContainer = Color(0xFFE7DFC9),
                onSecondaryContainer = Color(0xFF111111),
                surface = Color(0xFFF6F0DF),
                onSurface = Color(0xFF111111),
                onSurfaceVariant = Color(0xFF47433B),
                surfaceContainerLowest = Color(0xFFFFFBF0),
                surfaceContainerLow = Color(0xFFF2EBD7),
                surfaceContainer = Color(0xFFEDE5CF),
                surfaceContainerHigh = Color(0xFFE6DEC7),
                surfaceContainerHighest = Color(0xFFDDD5BC),
                outline = Color(0xFF111111),
                outlineVariant = Color(0xFFB5AE9B),
            )
        }
        OrbThemeSpec(
            preset = OrbThemePreset.NeoBrutalist,
            displayName = "Neo-Brutalist",
            tagline = "Hard shadow, bold & yellow",
            syncEnabled = true,
            outlineStyle = OrbOutlineStyle.Brutalist,
            surfaceStyle = OrbSurfaceStyle.BrutalistPaper,
            palette = palette,
            outlineColor = if (darkTheme) Color(0xFFFFE500) else Color(0xFF111111),
            outlineShadowColor = if (darkTheme) Color(0xFF000000) else Color(0xFF111111),
            accentColor = Color(0xFFFFE500),
            widgetSurfaceColor = palette.surface,
            widgetSurfaceAlpha = 0.99f,
            cardCornerRadiusDp = 4f,
            searchBarStrokeWidthDp = 2.2f,
            widgetStrokeWidthDp = 2.0f,
            iconStrokeWidthDp = 1.6f,
            iconPlateColor = if (darkTheme) Color(0xFF1E1E24) else Color(0xFFF6F0DF),
            iconDarkColor = Color(0xFF121215),
            iconLightColor = if (darkTheme) Color(0xFFFFE500) else Color(0xFFFFF5D6),
            iconTintStrength = if (darkTheme) 0.86f else 0.80f,
            orbBodyColor = Color(0xFFFFE500),
            orbInkColor = Color(0xFF111111),
            fontFamily = FontFamily.SansSerif,
            boldDisplayFont = true,
            letterSpacingEm = -0.015f,
            clockColorOverride = if (darkTheme) Color(0xFFFFE500) else Color(0xFF111111),
        )
    }

    OrbThemePreset.LiquidGlass -> {
        val palette = if (darkTheme) {
            OrbThemePalette(
                primary = Color(0xFF90D5FF),
                onPrimary = Color(0xFF00344E),
                primaryContainer = Color(0xFF1D4159),
                onPrimaryContainer = Color(0xFFD6F0FF),
                secondary = Color(0xFFCFE6F7),
                onSecondary = Color(0xFF153042),
                secondaryContainer = Color(0xFF213140),
                onSecondaryContainer = Color(0xFFE6F4FF),
                surface = Color(0xFF141E2B),
                onSurface = Color(0xFFF4F9FF),
                onSurfaceVariant = Color(0xFFB7CADC),
                surfaceContainerLowest = Color(0xFF0E1621),
                surfaceContainerLow = Color(0xFF162130),
                surfaceContainer = Color(0xFF1B2738),
                surfaceContainerHigh = Color(0xFF223044),
                surfaceContainerHighest = Color(0xFF293A52),
                outline = Color(0xCCFFFFFF),
                outlineVariant = Color(0x44FFFFFF),
            )
        } else {
            OrbThemePalette(
                primary = Color(0xFF1976D2),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFD9EEFF),
                onPrimaryContainer = Color(0xFF082E54),
                secondary = Color(0xFF42627C),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFE6F1FA),
                onSecondaryContainer = Color(0xFF122C42),
                surface = Color(0xFFEEF5FC),
                onSurface = Color(0xFF0E1B29),
                onSurfaceVariant = Color(0xFF445A70),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF5F9FE),
                surfaceContainer = Color(0xFFECF3FA),
                surfaceContainerHigh = Color(0xFFE3ECF5),
                surfaceContainerHighest = Color(0xFFD8E4F0),
                outline = Color(0xFFFFFFFF),
                outlineVariant = Color(0x66FFFFFF),
            )
        }
        OrbThemeSpec(
            preset = OrbThemePreset.LiquidGlass,
            displayName = "Liquid Glass",
            tagline = "Frosted sheen & specular rim",
            syncEnabled = true,
            outlineStyle = OrbOutlineStyle.SpecularGlass,
            surfaceStyle = OrbSurfaceStyle.FrostedGlass,
            palette = palette,
            outlineColor = Color.White,
            accentColor = Color(0xFFB3E5FC),
            widgetSurfaceColor = if (darkTheme) Color(0xFF182434) else Color(0xFFFFFFFF),
            widgetSurfaceAlpha = 0.26f,
            cardCornerRadiusDp = 22f,
            searchBarStrokeWidthDp = 1.4f,
            widgetStrokeWidthDp = 1.2f,
            iconStrokeWidthDp = 1.15f,
            iconPlateColor = Color.White.copy(alpha = 0.14f),
            iconDarkColor = Color(0xFF2B3E52),
            iconLightColor = Color(0xFFF5FAFF),
            iconTintStrength = 0.45f,
            orbFillOverride = OrbFill.Outline,
            orbInkColor = Color.White,
            fontFamily = googleSansFlexFamily,
            clockColorOverride = Color.White,
        )
    }
}

val LocalOrbTheme = compositionLocalOf {
    orbThemeSpecFor(OrbThemePreset.Default, darkTheme = true)
}

internal fun buildThemeIconColorMatrix(
    dark: Color,
    light: Color,
    strength: Float,
): ColorMatrix {
    val s = strength.coerceIn(0f, 1f)
    val inv = 1f - s
    val lr = 0.2126f
    val lg = 0.7152f
    val lb = 0.0722f
    val dr = light.red - dark.red
    val dg = light.green - dark.green
    val db = light.blue - dark.blue
    return ColorMatrix(
        floatArrayOf(
            inv + s * lr * dr, s * lg * dr, s * lb * dr, 0f, s * dark.red * 255f,
            s * lr * dg, inv + s * lg * dg, s * lb * dg, 0f, s * dark.green * 255f,
            s * lr * db, s * lg * db, inv + s * lb * db, 0f, s * dark.blue * 255f,
            0f, 0f, 0f, 1f, 0f,
        )
    )
}

internal fun themeIconColorFilter(spec: OrbThemeSpec): ColorFilter? {
    if (!spec.syncEnabled || spec.iconTintStrength <= 0.001f) return null
    val dark = spec.iconDarkColor ?: return null
    val light = spec.iconLightColor ?: return null
    return ColorFilter.colorMatrix(buildThemeIconColorMatrix(dark, light, spec.iconTintStrength))
}
