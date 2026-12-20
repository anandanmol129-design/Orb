package de.mm20.launcher2.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.mm20.launcher2.ui.launcher.orb.BrushStrokeBuffers
import de.mm20.launcher2.ui.launcher.orb.drawThemedRoundRectOutline
import de.mm20.launcher2.ui.launcher.orb.drawThemedSurfaceOverlay
import de.mm20.launcher2.ui.theme.LocalOrbTheme
import de.mm20.launcher2.ui.theme.OrbOutlineStyle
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
    val isBrutalist = useThemeOutline && orbTheme.outlineStyle == OrbOutlineStyle.Brutalist
    val brushBuffers = if (useThemeOutline) remember { BrushStrokeBuffers(sampleCount = 80) } else null
    val clipPathBuffer = if (useThemeOutline) remember { Path() } else null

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

    if (isBrutalist && brushBuffers != null) {
        val shadowOffset = 3.dp
        Box(modifier = modifier) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(start = shadowOffset, top = shadowOffset)
                    .background(orbTheme.outlineShadowColor, effectiveShape)
            )
            Surface(
                modifier = Modifier
                    .padding(end = shadowOffset, bottom = shadowOffset)
                    .drawWithContent {
                        drawContent()
                        val cornerPx = (orbTheme.cardCornerRadiusDp ?: 4f).dp.toPx()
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
                    },
                shape = effectiveShape,
                content = content,
                contentColor = MaterialTheme.colorScheme.onSurface,
                color = effectiveColor,
                shadowElevation = 0.dp,
                tonalElevation = 0.dp,
            )
        }
        return
    }

    val outlinedModifier = if (useThemeOutline && brushBuffers != null) {
        modifier.drawWithContent {
            val cornerPx = (orbTheme.cardCornerRadiusDp ?: 12f).dp.toPx()
                .coerceAtMost(size.minDimension * 0.5f)
            val rect = Rect(0f, 0f, size.width, size.height)
            drawContent()
            drawThemedRoundRectOutline(
                rect = rect,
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
        content = {
            if (useThemeOutline && clipPathBuffer != null) {
                Box(
                    modifier = Modifier.drawBehind {
                        val cornerPx = (orbTheme.cardCornerRadiusDp ?: 12f).dp.toPx()
                            .coerceAtMost(size.minDimension * 0.5f)
                        drawThemedSurfaceOverlay(
                            rect = Rect(0f, 0f, size.width, size.height),
                            cornerRadius = cornerPx,
                            surfaceStyle = orbTheme.surfaceStyle,
                            outlineColor = orbTheme.outlineColor,
                            accentColor = orbTheme.accentColor,
                            clipPathBuffer = clipPathBuffer,
                        )
                    }
                ) {
                    content()
                }
            } else {
                content()
            }
        },
        contentColor = MaterialTheme.colorScheme.onSurface,
        color = effectiveColor,
        shadowElevation = if (effectiveAlpha == 1f && !useThemeOutline) elevation else 0.dp,
        tonalElevation = if (useThemeOutline) 0.dp else elevation,
    )
}