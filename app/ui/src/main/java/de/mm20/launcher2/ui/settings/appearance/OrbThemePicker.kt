package de.mm20.launcher2.ui.settings.appearance

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.mm20.launcher2.orb.OrbFill
import de.mm20.launcher2.preferences.OrbThemePreset
import de.mm20.launcher2.ui.R
import de.mm20.launcher2.ui.launcher.orb.BrushStrokeBuffers
import de.mm20.launcher2.ui.launcher.orb.drawThemedOutline
import de.mm20.launcher2.ui.launcher.orb.drawThemedRoundRectOutline
import de.mm20.launcher2.ui.launcher.orb.drawThemedSurfaceOverlay
import de.mm20.launcher2.ui.locals.LocalDarkTheme
import de.mm20.launcher2.ui.theme.OrbOutlineStyle
import de.mm20.launcher2.ui.theme.OrbThemeSpec
import de.mm20.launcher2.ui.theme.orbThemeSpecFor

/**
 * Horizontal gallery of all synced Orb themes with live mini previews showing each theme's
 * palette, surface treatment, outline style, orb, search bar, font, and clock color.
 */
@Composable
fun OrbThemePickerRow(
    selected: OrbThemePreset,
    onSelect: (OrbThemePreset) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
) {
    val darkTheme = LocalDarkTheme.current
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(OrbThemePreset.entries, key = { it.name }) { preset ->
            val spec = remember(preset, darkTheme) { orbThemeSpecFor(preset, darkTheme) }
            OrbThemePreviewCard(
                spec = spec,
                selected = preset == selected,
                onClick = { onSelect(preset) },
            )
        }
    }
}

@Composable
private fun OrbThemePreviewCard(
    spec: OrbThemeSpec,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val cardBg = spec.widgetSurfaceColor ?: MaterialTheme.colorScheme.surfaceContainerHigh
    val cornerDp = (spec.cardCornerRadiusDp ?: 14f).dp.coerceAtMost(14.dp)
    val buffers = remember { BrushStrokeBuffers(sampleCount = 64) }
    val orbPath = remember { Path() }
    val surfaceClipPath = remember { Path() }
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    }
    val textColor = spec.clockColorOverride ?: if (cardBg == MaterialTheme.colorScheme.surfaceContainerHigh) {
        MaterialTheme.colorScheme.onSurface
    } else {
        Color.White
    }

    Column(
        modifier = Modifier
            .width(128.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .clip(RoundedCornerShape(cornerDp))
                .background(cardBg),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp),
            ) {
                val rect = Rect(0f, 0f, size.width, size.height)
                drawThemedSurfaceOverlay(
                    rect = rect,
                    cornerRadius = cornerDp.toPx(),
                    surfaceStyle = spec.surfaceStyle,
                    outlineColor = spec.outlineColor,
                    accentColor = spec.accentColor,
                    clipPathBuffer = surfaceClipPath,
                )

                val orbR = 13.dp.toPx()
                val orbCenter = Offset(size.width * 0.5f, size.height * 0.52f)
                orbPath.rewind()
                orbPath.addOval(
                    Rect(
                        orbCenter.x - orbR,
                        orbCenter.y - orbR,
                        orbCenter.x + orbR,
                        orbCenter.y + orbR,
                    )
                )
                if (spec.outlineStyle == OrbOutlineStyle.Brutalist) {
                    val off = 2.dp.toPx()
                    translate(left = off, top = off) {
                        drawPath(path = orbPath, color = spec.outlineShadowColor)
                    }
                }
                if (spec.orbFillOverride != OrbFill.Outline) {
                    drawPath(
                        path = orbPath,
                        color = spec.orbBodyColor ?: Color(0xFFF5F5F8),
                    )
                }
                drawThemedOutline(
                    path = orbPath,
                    style = spec.outlineStyle,
                    color = spec.outlineColor,
                    baseWidth = if (spec.outlineStyle == OrbOutlineStyle.Brush) 2.dp.toPx() else 1.4.dp.toPx(),
                    buffers = buffers,
                    shadowColor = spec.outlineShadowColor,
                )

                val barW = size.width * 0.78f
                val barH = 12.dp.toPx()
                val barLeft = (size.width - barW) * 0.5f
                val barTop = size.height - barH - 6.dp.toPx()
                val barCorner = minOf(barH * 0.5f, (spec.cardCornerRadiusDp ?: 12f).dp.toPx())
                if (spec.outlineStyle == OrbOutlineStyle.Brutalist) {
                    val off = 2.dp.toPx()
                    drawRoundRect(
                        color = spec.outlineShadowColor,
                        topLeft = Offset(barLeft + off, barTop + off),
                        size = androidx.compose.ui.geometry.Size(barW, barH),
                        cornerRadius = CornerRadius(barCorner, barCorner),
                    )
                }
                drawThemedRoundRectOutline(
                    rect = Rect(barLeft, barTop, barLeft + barW, barTop + barH),
                    cornerRadius = barCorner,
                    style = spec.outlineStyle,
                    color = spec.outlineColor,
                    baseWidth = 1.25.dp.toPx(),
                    buffers = buffers,
                    shadowColor = spec.outlineShadowColor,
                )
            }
            Text(
                text = "12:34",
                color = textColor,
                fontSize = 13.sp,
                fontWeight = if (spec.boldDisplayFont) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontFamily = spec.fontFamily,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp),
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.check_24px),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = spec.displayName,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = spec.fontFamily,
            fontWeight = if (spec.boldDisplayFont) FontWeight.ExtraBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = spec.tagline,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
