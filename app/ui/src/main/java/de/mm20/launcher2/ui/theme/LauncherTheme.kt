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
import androidx.compose.ui.unit.dp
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
    val colorScheme = if (orbTheme.syncEnabled && orbTheme.primaryColorOverride != null) {
        val primary = orbTheme.primaryColorOverride
        val onPrimary = if (primary.luminance() > 0.5f) Color(0xFF121212) else Color.White
        baseColorScheme.copy(
            primary = primary,
            onPrimary = onPrimary,
            outline = orbTheme.outlineColor,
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
        applyOrbFont(baseTypography, orbTheme.fontFamily, orbTheme.boldDisplayFont)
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
): Typography {
    fun displayWeight(existing: FontWeight?): FontWeight? =
        if (boldDisplay) FontWeight.ExtraBold else existing

    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.displayLarge.fontWeight)),
        displayLargeEmphasized = base.displayLargeEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.displayLargeEmphasized.fontWeight)),
        displayMedium = base.displayMedium.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.displayMedium.fontWeight)),
        displayMediumEmphasized = base.displayMediumEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.displayMediumEmphasized.fontWeight)),
        displaySmall = base.displaySmall.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.displaySmall.fontWeight)),
        displaySmallEmphasized = base.displaySmallEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.displaySmallEmphasized.fontWeight)),
        headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.headlineLarge.fontWeight)),
        headlineLargeEmphasized = base.headlineLargeEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.headlineLargeEmphasized.fontWeight)),
        headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.headlineMedium.fontWeight)),
        headlineMediumEmphasized = base.headlineMediumEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.headlineMediumEmphasized.fontWeight)),
        headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.headlineSmall.fontWeight)),
        headlineSmallEmphasized = base.headlineSmallEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.headlineSmallEmphasized.fontWeight)),
        titleLarge = base.titleLarge.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.titleLarge.fontWeight)),
        titleLargeEmphasized = base.titleLargeEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.titleLargeEmphasized.fontWeight)),
        titleMedium = base.titleMedium.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.titleMedium.fontWeight)),
        titleMediumEmphasized = base.titleMediumEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.titleMediumEmphasized.fontWeight)),
        titleSmall = base.titleSmall.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.titleSmall.fontWeight)),
        titleSmallEmphasized = base.titleSmallEmphasized.copy(fontFamily = fontFamily, fontWeight = displayWeight(base.titleSmallEmphasized.fontWeight)),
        bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
        bodyLargeEmphasized = base.bodyLargeEmphasized.copy(fontFamily = fontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
        bodyMediumEmphasized = base.bodyMediumEmphasized.copy(fontFamily = fontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
        bodySmallEmphasized = base.bodySmallEmphasized.copy(fontFamily = fontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
        labelLargeEmphasized = base.labelLargeEmphasized.copy(fontFamily = fontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
        labelMediumEmphasized = base.labelMediumEmphasized.copy(fontFamily = fontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = fontFamily),
        labelSmallEmphasized = base.labelSmallEmphasized.copy(fontFamily = fontFamily),
    )
}

