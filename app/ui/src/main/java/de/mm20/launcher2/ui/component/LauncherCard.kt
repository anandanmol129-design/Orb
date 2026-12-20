package de.mm20.launcher2.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.mm20.launcher2.ui.launcher.orb.BrushStrokeBuffers
import de.mm20.launcher2.ui.launcher.orb.drawThemedRoundRectOutline
import de.mm20.launcher2.ui.theme.LocalOrbTheme
import de.mm20.launcher2.ui.theme.transparency.transparency

@Composable
fun LauncherCard(
    modifier: Modifier = Modifier,
    elevation: Dp = 2.dp,
    backgroundOpacity: Float = MaterialTheme.transparency.surface,
    shape: Shape = MaterialTheme.shapes.medium,
    color: Color = MaterialTheme.colorScheme.surface.copy(
        alpha = backgroundOpacity.coerceIn(
            0f,
            1f
        )
    ),
    drawThemeOutline: Boolean = true,
    content: @Composable () -> Unit = {}
) {
    val orbTheme = LocalOrbTheme.current
    val useThemeOutline = drawThemeOutline &&
        orbTheme.syncEnabled &&
        orbTheme.widgetStrokeWidthDp > 0f &&
        backgroundOpacity > 0.01f
    val brushBuffers = if (useThemeOutline) remember { BrushStrokeBuffers(sampleCount = 80) } else null

    val effectiveAlpha = if (orbTheme.syncEnabled && orbTheme.widgetSurfaceAlpha != null && backgroundOpacity > 0.01f) {
        orbTheme.widgetSurfaceAlpha.coerceIn(0f, 1f)
    } else {
        backgroundOpacity.coerceIn(0f, 1f)
    }
    val effectiveColor = if (orbTheme.syncEnabled && orbTheme.widgetSurfaceColor != null && backgroundOpacity > 0.01f) {
        orbTheme.widgetSurfaceColor.copy(alpha = effectiveAlpha)
    } else if (orbTheme.syncEnabled && orbTheme.widgetSurfaceAlpha != null && backgroundOpacity > 0.01f) {
        color.copy(alpha = effectiveAlpha)
    } else {
        color
    }
    val effectiveShape = if (orbTheme.syncEnabled && orbTheme.cardCornerRadiusDp != null && drawThemeOutline) {
        RoundedCornerShape(orbTheme.cardCornerRadiusDp.dp)
    } else {
        shape
    }
    val outlinedModifier = if (useThemeOutline && brushBuffers != null) {
        modifier.drawWithContent {
            drawContent()
            val cornerPx = (orbTheme.cardCornerRadiusDp ?: 12f).dp.toPx()
                .coerceAtMost(size.minDimension * 0.5f)
            drawThemedRoundRectOutline(
                rect = Rect(0f, 0f, size.width, size.height),
                cornerRadius = cornerPx,
                style = orbTheme.outlineStyle,
                color = orbTheme.outlineColor,
                baseWidth = orbTheme.widgetStrokeWidthDp.dp.toPx(),
                buffers = brushBuffers,
                shadowColor = orbTheme.outlineShadowColor,
            )
        }
    } else {
        modifier
    }

    Surface(
        modifier = outlinedModifier,
        shape = effectiveShape,
        content = content,
        contentColor = MaterialTheme.colorScheme.onSurface,
        color = effectiveColor,
        shadowElevation = if (effectiveAlpha == 1f) elevation else 0.dp,
        tonalElevation = elevation,
    )
}