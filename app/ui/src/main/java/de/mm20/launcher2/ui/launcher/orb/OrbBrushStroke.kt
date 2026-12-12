package de.mm20.launcher2.ui.launcher.orb

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.DrawScope
import de.mm20.launcher2.orb.OrbFill
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Reusable scratch buffers for drawing an organic, uneven-thickness paintbrush stroke and
 * morphing contours between closed paths without per-frame allocations.
 */
internal class BrushStrokeBuffers(val sampleCount: Int = DefaultBrushSamples) {
    val measure = PathMeasure()
    val strokePath = Path()
    val fillPath = Path()
    val startX = FloatArray(sampleCount)
    val startY = FloatArray(sampleCount)
    val endX = FloatArray(sampleCount)
    val endY = FloatArray(sampleCount)
    val workX = FloatArray(sampleCount)
    val workY = FloatArray(sampleCount)
    val outerX = FloatArray(sampleCount)
    val outerY = FloatArray(sampleCount)
    val innerX = FloatArray(sampleCount)
    val innerY = FloatArray(sampleCount)
}

/**
 * Organic pressure multiplier along a closed loop parameter [u] in [0, 1).
 *
 * Combines low- and mid-frequency periodic harmonics with staggered phases so the stroke swells
 * and tapers like a real bristle paintbrush without any seam where u wraps from 1 back to 0.
 */
internal fun brushThicknessMultiplier(u: Float): Float {
    val theta = u * TwoPi
    val raw = 1.0f +
        0.34f * sin(theta + 0.55f) +
        0.21f * sin(2f * theta - 1.25f) +
        0.12f * sin(3f * theta + 2.15f) +
        0.06f * sin(5f * theta - 0.6f)
    return raw.coerceIn(0.46f, 1.54f)
}

/**
 * Subtle hand-drawn centerline sway as a fraction of the base stroke width, giving the stroke
 * slight organic asymmetry between its outer and inner edges.
 */
internal fun brushCenterDrift(u: Float): Float {
    val theta = u * TwoPi
    return 0.11f * sin(2f * theta + 0.85f) + 0.06f * sin(4f * theta - 1.4f)
}

/**
 * Returns the base paintbrush stroke width (in px) for the orb at the given [radius], [fill],
 * and sleep state.
 */
internal fun orbBrushStrokeWidth(radius: Float, fill: OrbFill, isSleep: Boolean): Float = when {
    isSleep -> maxOf(radius * 0.034f, 1.8f)
    fill == OrbFill.Outline -> maxOf(radius * 0.078f, 3.0f)
    else -> maxOf(radius * 0.048f, 2.0f)
}

/**
 * Samples a closed [path] into [outX]/[outY] with canonical clockwise winding (in Android's +Y
 * down coordinate space) and index 0 aligned to the top-center (12 o'clock) point.
 */
internal fun sampleClosedPathCanonical(
    path: Path,
    measure: PathMeasure,
    outX: FloatArray,
    outY: FloatArray,
): Boolean {
    val n = outX.size
    measure.setPath(path, true)
    val len = measure.length
    if (len <= 0f || n < 3) return false

    var sumX = 0f
    var sumY = 0f
    for (i in 0 until n) {
        val pos = measure.getPosition(len * i / n)
        outX[i] = pos.x
        outY[i] = pos.y
        sumX += pos.x
        sumY += pos.y
    }
    val cx = sumX / n
    val cy = sumY / n

    // Ensure clockwise winding (positive signed area in screen coordinates where +Y points down).
    var signedArea2 = 0f
    for (i in 0 until n) {
        val next = (i + 1) % n
        signedArea2 += outX[i] * outY[next] - outX[next] * outY[i]
    }
    if (signedArea2 < 0f) {
        var lo = 0
        var hi = n - 1
        while (lo < hi) {
            val tx = outX[lo]
            outX[lo] = outX[hi]
            outX[hi] = tx
            val ty = outY[lo]
            outY[lo] = outY[hi]
            outY[hi] = ty
            lo++
            hi--
        }
    }

    // Rotate samples so index 0 sits at top-center (above center, closest to cx).
    var topIdx = 0
    var bestScore = Float.MAX_VALUE
    for (i in 0 until n) {
        if (outY[i] <= cy) {
            val score = abs(outX[i] - cx) + (outY[i] - cy) * 0.001f
            if (score < bestScore) {
                bestScore = score
                topIdx = i
            }
        }
    }
    if (topIdx != 0) {
        rotateLeft(outX, topIdx)
        rotateLeft(outY, topIdx)
    }
    return true
}

/**
 * Builds a closed, smooth paintbrush stroke [Path] (using [PathFillType.EvenOdd]) from canonical
 * clockwise contour points ([xs], [ys]) with average thickness [baseWidth].
 */
internal fun buildBrushStrokePath(
    xs: FloatArray,
    ys: FloatArray,
    baseWidth: Float,
    buffers: BrushStrokeBuffers,
    outPath: Path = buffers.strokePath,
): Path {
    val n = xs.size
    val outerX = buffers.outerX
    val outerY = buffers.outerY
    val innerX = buffers.innerX
    val innerY = buffers.innerY

    for (i in 0 until n) {
        val prev = (i - 1 + n) % n
        val next = (i + 1) % n
        val tx = xs[next] - xs[prev]
        val ty = ys[next] - ys[prev]
        val tLen = hypot(tx, ty).coerceAtLeast(1e-4f)
        // Outward unit normal for a clockwise contour in +Y-down screen coordinates.
        val nx = ty / tLen
        val ny = -tx / tLen

        val u = i.toFloat() / n
        val halfW = baseWidth * 0.5f * brushThicknessMultiplier(u)
        val drift = baseWidth * brushCenterDrift(u)
        val outOff = (halfW + drift).coerceAtLeast(baseWidth * 0.14f)
        val inOff = (halfW - drift).coerceAtLeast(baseWidth * 0.14f)

        outerX[i] = xs[i] + nx * outOff
        outerY[i] = ys[i] + ny * outOff
        innerX[i] = xs[i] - nx * inOff
        innerY[i] = ys[i] - ny * inOff
    }

    outPath.rewind()
    outPath.fillType = PathFillType.EvenOdd
    addSmoothClosedLoop(outPath, outerX, outerY, n)
    addSmoothClosedLoop(outPath, innerX, innerY, n)
    return outPath
}

/**
 * Builds a smooth closed filled [Path] from contour points ([xs], [ys]).
 */
internal fun buildSmoothContourPath(
    xs: FloatArray,
    ys: FloatArray,
    outPath: Path,
): Path {
    outPath.rewind()
    outPath.fillType = PathFillType.NonZero
    addSmoothClosedLoop(outPath, xs, ys, xs.size)
    return outPath
}

/**
 * Draws an organic, uneven-thickness paintbrush stroke along the closed [path].
 */
internal fun DrawScope.drawBrushStroke(
    path: Path,
    color: Color,
    baseWidth: Float,
    buffers: BrushStrokeBuffers,
    alpha: Float = 1f,
) {
    if (baseWidth <= 0f || alpha <= 0.001f) return
    if (!sampleClosedPathCanonical(path, buffers.measure, buffers.workX, buffers.workY)) return
    val strokePath = buildBrushStrokePath(buffers.workX, buffers.workY, baseWidth, buffers)
    drawPath(
        path = strokePath,
        color = color,
        alpha = alpha,
    )
}

/**
 * Draws a rounded-rectangle perimeter with the same uneven-thickness paintbrush aesthetic.
 */
internal fun DrawScope.drawBrushRoundRect(
    rect: Rect,
    cornerRadius: Float,
    color: Color,
    baseWidth: Float,
    buffers: BrushStrokeBuffers,
    alpha: Float = 1f,
) {
    if (rect.width <= 0f || rect.height <= 0f || baseWidth <= 0f || alpha <= 0.001f) return
    buffers.fillPath.rewind()
    buffers.fillPath.addRoundRect(
        RoundRect(rect, CornerRadius(cornerRadius, cornerRadius))
    )
    drawBrushStroke(
        path = buffers.fillPath,
        color = color,
        baseWidth = baseWidth,
        buffers = buffers,
        alpha = alpha,
    )
}

/**
 * Interpolates each canonical sample from ([startX], [startY]) to ([endX], [endY]) using
 * independent horizontal/vertical progress ([tx], [ty]) so the orb stretches out elastically
 * as it morphs into the search bar.
 */
internal fun interpolateMorphContour(
    startX: FloatArray,
    startY: FloatArray,
    endX: FloatArray,
    endY: FloatArray,
    tx: Float,
    ty: Float,
    outX: FloatArray,
    outY: FloatArray,
) {
    for (i in outX.indices) {
        outX[i] = startX[i] + (endX[i] - startX[i]) * tx
        outY[i] = startY[i] + (endY[i] - startY[i]) * ty
    }
}

/** Ease-out cubic: quick initial stretch that settles smoothly. */
internal fun easeOutCubic(t: Float): Float {
    val inv = 1f - t.coerceIn(0f, 1f)
    return 1f - inv * inv * inv
}

/** Ease-in-out cubic: smooth vertical glide into the search bar slot. */
internal fun easeInOutCubic(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    return if (c < 0.5f) {
        4f * c * c * c
    } else {
        val inv = -2f * c + 2f
        1f - inv * inv * inv / 2f
    }
}

private fun addSmoothClosedLoop(path: Path, xs: FloatArray, ys: FloatArray, n: Int) {
    val startMidX = (xs[n - 1] + xs[0]) * 0.5f
    val startMidY = (ys[n - 1] + ys[0]) * 0.5f
    path.moveTo(startMidX, startMidY)
    for (i in 0 until n) {
        val next = (i + 1) % n
        val midX = (xs[i] + xs[next]) * 0.5f
        val midY = (ys[i] + ys[next]) * 0.5f
        path.quadraticTo(xs[i], ys[i], midX, midY)
    }
    path.close()
}

private fun rotateLeft(arr: FloatArray, shift: Int) {
    val n = arr.size
    val k = ((shift % n) + n) % n
    if (k == 0) return
    reverse(arr, 0, k - 1)
    reverse(arr, k, n - 1)
    reverse(arr, 0, n - 1)
}

private fun reverse(arr: FloatArray, from: Int, to: Int) {
    var lo = from
    var hi = to
    while (lo < hi) {
        val tmp = arr[lo]
        arr[lo] = arr[hi]
        arr[hi] = tmp
        lo++
        hi--
    }
}

internal const val DefaultBrushSamples = 120
private const val TwoPi = (2.0 * PI).toFloat()
