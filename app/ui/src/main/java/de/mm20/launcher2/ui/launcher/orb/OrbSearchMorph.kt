package de.mm20.launcher2.ui.launcher.orb

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import de.mm20.launcher2.orb.OrbFill
import de.mm20.launcher2.orb.OrbShape
import de.mm20.launcher2.ui.theme.LocalOrbTheme
import de.mm20.launcher2.ui.theme.OrbOutlineStyle

/**
 * Snapshot of the orb's home-screen geometry and appearance, used to seamlessly stretch and morph
 * the orb into the search bar whenever search is launched.
 */
internal data class OrbMorphAnchor(
    val center: Offset,
    val radius: Float,
    val shape: OrbShape,
    val fill: OrbFill,
    val rimColor: Color,
    val isSleeping: Boolean,
    val outlineStyle: OrbOutlineStyle = OrbOutlineStyle.Brush,
    val outlineShadowColor: Color = Color.Black,
    val bodyColor: Color? = null,
    val inkColor: Color? = null,
)

/**
 * Average paintbrush stroke width for the search bar so it carries the same thicker, uneven
 * paintbrush aesthetic as the normal orb while remaining balanced at the bar's 48 dp height.
 */
internal val SearchBarBrushWidth = 5.5.dp
internal val SearchBarCornerRadius = 24.dp

/** Stroke color shared by the morphing orb and the settled search bar outline. */
internal fun orbSearchBarStrokeColor(anchor: OrbMorphAnchor): Color = when {
    anchor.isSleeping -> anchor.rimColor.copy(alpha = 0.7f)
    anchor.fill == OrbFill.Outline -> anchor.rimColor
    anchor.outlineStyle != OrbOutlineStyle.Brush || anchor.bodyColor != null -> anchor.rimColor
    else -> Color.White
}

/**
 * Miniature Orb picture used as the search bar's leading icon, matching the user's current
 * [OrbShape] and [OrbFill] with the Orb's paintbrush outline and face.
 */
@Composable
internal fun OrbSearchIcon(
    anchor: OrbMorphAnchor,
    modifier: Modifier = Modifier,
) {
    val contentColor = LocalContentColor.current
    val brushBuffers = remember { BrushStrokeBuffers(sampleCount = 64) }
    val smilePath = remember { Path() }

    Canvas(modifier = modifier.size(24.dp)) {
        val r = size.minDimension * 0.43f
        val bodyPath = orbBodyPath(anchor.shape, center, r)
        val outlineColor = orbSearchBarStrokeColor(anchor)
        val faceInk: Color
        if (anchor.fill == OrbFill.Outline || anchor.isSleeping) {
            drawThemedOutline(
                path = bodyPath,
                style = anchor.outlineStyle,
                color = outlineColor,
                baseWidth = maxOf(r * 0.22f, 2f),
                buffers = brushBuffers,
                shadowColor = anchor.outlineShadowColor,
            )
            faceInk = anchor.inkColor ?: contentColor
        } else {
            drawPath(path = bodyPath, color = anchor.bodyColor ?: Color.White)
            drawThemedOutline(
                path = bodyPath,
                style = anchor.outlineStyle,
                color = outlineColor,
                baseWidth = maxOf(r * 0.14f, 1.5f),
                buffers = brushBuffers,
                shadowColor = anchor.outlineShadowColor,
            )
            faceInk = anchor.inkColor ?: Color(0xFF17181C)
        }

        val eyeDx = r * if (anchor.shape == OrbShape.Triangle) 0.28f else 0.36f
        val eyeY = center.y + r * if (anchor.shape == OrbShape.Triangle) 0.18f else -0.06f
        val er = r * 0.13f

        if (anchor.isSleeping) {
            for (s in MorphEyeSigns) {
                val ex = center.x + s * eyeDx
                drawLine(
                    color = faceInk,
                    start = Offset(ex - er, eyeY),
                    end = Offset(ex + er, eyeY),
                    strokeWidth = maxOf(r * 0.11f, 1.2f),
                    cap = StrokeCap.Round,
                )
            }
        } else {
            for (s in MorphEyeSigns) {
                drawCircle(
                    color = faceInk,
                    radius = er,
                    center = Offset(center.x + s * eyeDx, eyeY),
                )
            }
            val mouthY = eyeY + r * if (anchor.shape == OrbShape.Triangle) 0.28f else 0.34f
            val mouthHalf = r * 0.2f
            val mouthSag = r * 0.14f
            smilePath.rewind()
            smilePath.moveTo(center.x - mouthHalf, mouthY - mouthSag * 0.3f)
            smilePath.quadraticTo(center.x, mouthY + mouthSag, center.x + mouthHalf, mouthY - mouthSag * 0.3f)
            drawPath(
                path = smilePath,
                color = faceInk,
                style = Stroke(width = maxOf(r * 0.1f, 1.2f), cap = StrokeCap.Round),
            )
        }
    }
}

/**
 * Draws the orb stretching out and morphing into the search bar capsule (and back again on close),
 * preserving the orb's uneven paintbrush outline aesthetic across the entire transition.
 */
@Composable
internal fun OrbSearchMorphOverlay(
    anchor: OrbMorphAnchor,
    targetRect: Rect,
    progress: Float,
    surfaceColor: Color,
    modifier: Modifier = Modifier,
) {
    val orbTheme = LocalOrbTheme.current
    val buffers = remember { BrushStrokeBuffers() }
    val targetPath = remember { Path() }

    Canvas(modifier = modifier) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0.001f || p >= 0.999f) return@Canvas
        if (anchor.radius <= 0f || targetRect.width <= 0f || targetRect.height <= 0f) return@Canvas

        val startPath = orbBodyPath(anchor.shape, anchor.center, anchor.radius)
        if (!sampleClosedPathCanonical(startPath, buffers.measure, buffers.startX, buffers.startY)) {
            return@Canvas
        }

        val targetCornerDp = if (orbTheme.syncEnabled && orbTheme.cardCornerRadiusDp != null) {
            orbTheme.cardCornerRadiusDp.dp
        } else {
            SearchBarCornerRadius
        }
        val cornerR = minOf(targetRect.height * 0.5f, targetCornerDp.toPx())
        targetPath.rewind()
        targetPath.addRoundRect(
            RoundRect(targetRect, CornerRadius(cornerR, cornerR))
        )
        if (!sampleClosedPathCanonical(targetPath, buffers.measure, buffers.endX, buffers.endY)) {
            return@Canvas
        }

        // Horizontal stretch leads so the orb visibly stretches outward before gliding into place.
        val tx = easeOutCubic(p)
        val ty = easeInOutCubic(p)
        interpolateMorphContour(
            startX = buffers.startX,
            startY = buffers.startY,
            endX = buffers.endX,
            endY = buffers.endY,
            tx = tx,
            ty = ty,
            outX = buffers.workX,
            outY = buffers.workY,
        )

        val fillPath = buildSmoothContourPath(buffers.workX, buffers.workY, buffers.fillPath)
        if (anchor.fill == OrbFill.Filled && !anchor.isSleeping) {
            val startFill = anchor.bodyColor ?: Color(0xFFF5F5F8)
            val bodyFill = lerp(startFill, surfaceColor, easeInOutCubic(p))
            drawPath(path = fillPath, color = bodyFill)
        } else {
            val bgAlpha = ((p - 0.3f) / 0.7f).coerceIn(0f, 1f)
            if (bgAlpha > 0.001f) {
                drawPath(
                    path = fillPath,
                    color = surfaceColor.copy(alpha = surfaceColor.alpha * bgAlpha),
                )
            }
        }

        val startWidth = orbBrushStrokeWidth(anchor.radius, anchor.fill, anchor.isSleeping)
        val endWidth = if (orbTheme.syncEnabled) {
            orbTheme.searchBarStrokeWidthDp.dp.toPx()
        } else {
            SearchBarBrushWidth.toPx()
        }
        val strokeWidth = startWidth + (endWidth - startWidth) * ty
        val strokeColor = orbSearchBarStrokeColor(anchor)
        drawThemedOutline(
            path = fillPath,
            style = anchor.outlineStyle,
            color = strokeColor,
            baseWidth = strokeWidth,
            buffers = buffers,
            shadowColor = anchor.outlineShadowColor,
        )

        // Gently dissolve the orb's eyes as it begins stretching out.
        val faceAlpha = (1f - p * 4.5f).coerceIn(0f, 1f)
        if (!anchor.isSleeping && faceAlpha > 0.01f) {
            val r = anchor.radius
            val eyeDx = r * if (anchor.shape == OrbShape.Triangle) 0.3f else 0.42f
            val eyeYOffset = r * if (anchor.shape == OrbShape.Triangle) 0.22f else -0.05f
            val cx = anchor.center.x + (targetRect.center.x - anchor.center.x) * tx
            val cy = anchor.center.y + (targetRect.center.y - anchor.center.y) * ty
            val ink = anchor.inkColor ?: if (anchor.fill == OrbFill.Outline) Color.White else Color(0xFF17181C)
            val er = r * 0.11f * (0.6f + 0.4f * faceAlpha)
            for (s in MorphEyeSigns) {
                drawOval(
                    color = ink,
                    topLeft = Offset(cx + s * eyeDx * (1f + tx * 0.25f) - er, cy + eyeYOffset - er),
                    size = Size(er * 2f, er * 2f),
                    alpha = faceAlpha,
                )
            }
        }
    }
}

private val MorphEyeSigns = floatArrayOf(-1f, 1f)
