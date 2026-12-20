package de.mm20.launcher2.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import de.mm20.launcher2.preferences.OrbThemePreset
import de.mm20.launcher2.preferences.ui.UiSettings
import de.mm20.launcher2.themes.ThemeRepository
import de.mm20.launcher2.ui.locals.LocalDarkTheme
import de.mm20.launcher2.ui.theme.colorscheme.darkColorSchemeOf
import de.mm20.launcher2.ui.theme.colorscheme.lightColorSchemeOf
import de.mm20.launcher2.ui.theme.shapes.shapesOf
import de.mm20.launcher2.ui.theme.transparency.LocalTransparencyScheme
import de.mm20.launcher2.ui.theme.transparency.transparencySchemeOf
import de.mm20.launcher2.ui.theme.typography.typographyOf
import kotlinx.coroutines.flow.flatMapLatest
import org.koin.compose.koinInject
import de.mm20.launcher2.preferences.ColorScheme as ColorSchemePref


@Composable
fun LauncherTheme(
    content: @Composable () -> Unit
) {
    val uiSettings: UiSettings = koinInject()
    val themeRepository: ThemeRepository = koinInject()

    val themeColors by remember {
        uiSettings.colorsId.flatMapLatest {
            themeRepository.colors.getOrDefault(it)
        }
    }.collectAsState(null)

    val themeShapes by remember {
        uiSettings.shapesId.flatMapLatest {
            themeRepository.shapes.getOrDefault(it)
        }
    }.collectAsState(null)

    val themeTypography by remember {
        uiSettings.typographyId.flatMapLatest {
            themeRepository.typographies.getOrDefault(it)
        }
    }.collectAsState(null)

    val themeTransparencies by remember {
        uiSettings.transparenciesId.flatMapLatest {
            themeRepository.transparencies.getOrDefault(it)
        }
    }.collectAsState(null)

    val colorSchemePref by remember { uiSettings.colorScheme }.collectAsState(
        ColorSchemePref.System
    )
    val orbThemePreset by remember { uiSettings.orbThemePreset }.collectAsState(
        OrbThemePreset.Default
    )
    val darkTheme =
        colorSchemePref == ColorSchemePref.Dark || colorSchemePref == ColorSchemePref.System && isSystemInDarkTheme()

    if (themeColors == null || themeShapes == null || themeTransparencies == null || themeTypography == null) {
        return
    }

    val orbTheme = remember(orbThemePreset, darkTheme) {
        orbThemeSpecFor(orbThemePreset, darkTheme)
    }

    val baseColorScheme = if (darkTheme) {
        darkColorSchemeOf(themeColors!!)
    } else {
        lightColorSchemeOf(themeColors!!)
    }
    val colorScheme = if (orbTheme.syncEnabled && orbTheme.palette != null) {
        val p = orbTheme.palette
        baseColorScheme.copy(
            primary = p.primary,
            onPrimary = p.onPrimary,
            primaryContainer = p.primaryContainer,
            onPrimaryContainer = p.onPrimaryContainer,
            secondary = p.secondary,
            onSecondary = p.onSecondary,
            secondaryContainer = p.secondaryContainer,
            onSecondaryContainer = p.onSecondaryContainer,
            surface = p.surface,
            onSurface = p.onSurface,
            onSurfaceVariant = p.onSurfaceVariant,
            surfaceContainerLowest = p.surfaceContainerLowest,
            surfaceContainerLow = p.surfaceContainerLow,
            surfaceContainer = p.surfaceContainer,
            surfaceContainerHigh = p.surfaceContainerHigh,
            surfaceContainerHighest = p.surfaceContainerHighest,
            outline = p.outline,
            outlineVariant = p.outlineVariant,
        )
    } else {
        baseColorScheme
    }

    val baseShapes = shapesOf(themeShapes!!)
    val shapes = if (orbTheme.syncEnabled && orbTheme.cardCornerRadiusDp != null) {
        baseShapes.copy(medium = RoundedCornerShape(orbTheme.cardCornerRadiusDp.dp))
    } else {
        baseShapes
    }

    val baseTypography = typographyOf(themeTypography!!)
    val typography = if (orbTheme.syncEnabled && orbTheme.fontFamily != null) {
        applyOrbFont(baseTypography, orbTheme.fontFamily, orbTheme.boldDisplayFont, orbTheme.letterSpacingEm)
    } else {
        baseTypography
    }

    val transparencyScheme = transparencySchemeOf(themeTransparencies!!)


    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalTransparencyScheme provides transparencyScheme,
        LocalOrbTheme provides orbTheme,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}

private fun applyOrbFont(
    base: Typography,
    fontFamily: FontFamily,
    boldDisplay: Boolean,
    letterSpacingEm: Float?,
): Typography {
    fun displayWeight(existing: FontWeight?): FontWeight? =
        if (boldDisplay) FontWeight.ExtraBold else existing
    fun spacing(existing: TextUnit): TextUnit = letterSpacingEm?.em ?: existing

    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.displayLarge.fontWeight), letterSpacing = spacing(base.displayLarge.letterSpacing)),
        displayLargeEmphasized = base.displayLargeEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.displayLargeEmphasized.fontWeight), letterSpacing = spacing(base.displayLargeEmphasized.letterSpacing)),
        displayMedium = base.displayMedium.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.displayMedium.fontWeight), letterSpacing = spacing(base.displayMedium.letterSpacing)),
        displayMediumEmphasized = base.displayMediumEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.displayMediumEmphasized.fontWeight), letterSpacing = spacing(base.displayMediumEmphasized.letterSpacing)),
        displaySmall = base.displaySmall.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.displaySmall.fontWeight), letterSpacing = spacing(base.displaySmall.letterSpacing)),
        displaySmallEmphasized = base.displaySmallEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.displaySmallEmphasized.fontWeight), letterSpacing = spacing(base.displaySmallEmphasized.letterSpacing)),
        headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.headlineLarge.fontWeight), letterSpacing = spacing(base.headlineLarge.letterSpacing)),
        headlineLargeEmphasized = base.headlineLargeEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.headlineLargeEmphasized.fontWeight), letterSpacing = spacing(base.headlineLargeEmphasized.letterSpacing)),
        headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.headlineMedium.fontWeight), letterSpacing = spacing(base.headlineMedium.letterSpacing)),
        headlineMediumEmphasized = base.headlineMediumEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.headlineMediumEmphasized.fontWeight), letterSpacing = spacing(base.headlineMediumEmphasized.letterSpacing)),
        headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.headlineSmall.fontWeight), letterSpacing = spacing(base.headlineSmall.letterSpacing)),
        headlineSmallEmphasized = base.headlineSmallEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.headlineSmallEmphasized.fontWeight), letterSpacing = spacing(base.headlineSmallEmphasized.letterSpacing)),
        titleLarge = base.titleLarge.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.titleLarge.fontWeight), letterSpacing = spacing(base.titleLarge.letterSpacing)),
        titleLargeEmphasized = base.titleLargeEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.titleLargeEmphasized.fontWeight), letterSpacing = spacing(base.titleLargeEmphasized.letterSpacing)),
        titleMedium = base.titleMedium.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.titleMedium.fontWeight), letterSpacing = spacing(base.titleMedium.letterSpacing)),
        titleMediumEmphasized = base.titleMediumEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.titleMediumEmphasized.fontWeight), letterSpacing = spacing(base.titleMediumEmphasized.letterSpacing)),
        titleSmall = base.titleSmall.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.titleSmall.fontWeight), letterSpacing = spacing(base.titleSmall.letterSpacing)),
        titleSmallEmphasized = base.titleSmallEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.titleSmallEmphasized.fontWeight), letterSpacing = spacing(base.titleSmallEmphasized.letterSpacing)),
        bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily, letterSpacing = spacing(base.bodyLarge.letterSpacing)),
        bodyLargeEmphasized = base.bodyLargeEmphasized.copy(fontFamily = fontFamily, letterSpacing = spacing(base.bodyLargeEmphasized.letterSpacing)),
        bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily, letterSpacing = spacing(base.bodyMedium.letterSpacing)),
        bodyMediumEmphasized = base.bodyMediumEmphasized.copy(fontFamily = fontFamily, letterSpacing = spacing(base.bodyMediumEmphasized.letterSpacing)),
        bodySmall = base.bodySmall.copy(fontFamily = fontFamily, letterSpacing = spacing(base.bodySmall.letterSpacing)),
        bodySmallEmphasized = base.bodySmallEmphasized.copy(fontFamily = fontFamily, letterSpacing = spacing(base.bodySmallEmphasized.letterSpacing)),
        labelLarge = base.labelLarge.copy(fontFamily = fontFamily, letterSpacing = spacing(base.labelLarge.letterSpacing)),
        labelLargeEmphasized = base.labelLargeEmphasized.copy(fontFamily = fontFamily, letterSpacing = spacing(base.labelLargeEmphasized.letterSpacing)),
        labelMedium = base.labelMedium.copy(fontFamily = fontFamily, letterSpacing = spacing(base.labelMedium.letterSpacing)),
        labelMediumEmphasized = base.labelMediumEmphasized.copy(fontFamily = fontFamily, letterSpacing = spacing(base.labelMediumEmphasized.letterSpacing)),
        labelSmall = base.labelSmall.copy(fontFamily = fontFamily, letterSpacing = spacing(base.labelSmall.letterSpacing)),
        labelSmallEmphasized = base.labelSmallEmphasized.copy(fontFamily = fontFamily, letterSpacing = spacing(base.labelSmallEmphasized.letterSpacing)),
    )
}

