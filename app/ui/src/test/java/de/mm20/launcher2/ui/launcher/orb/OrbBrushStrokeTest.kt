package de.mm20.launcher2.ui.launcher.orb

import de.mm20.launcher2.orb.OrbFill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrbBrushStrokeTest {

    @Test
    fun brushThicknessMultiplier_isSeamlessAndUneven() {
        val start = brushThicknessMultiplier(0f)
        val end = brushThicknessMultiplier(1f)
        assertEquals(start, end, 1e-4f)

        var minVal = Float.MAX_VALUE
        var maxVal = Float.MIN_VALUE
        val steps = 256
        for (i in 0 until steps) {
            val v = brushThicknessMultiplier(i.toFloat() / steps)
            assertTrue("multiplier $v should stay positive and readable", v >= 0.45f)
            assertTrue("multiplier $v should stay bounded", v <= 1.55f)
            if (v < minVal) minVal = v
            if (v > maxVal) maxVal = v
        }
        assertTrue(
            "paintbrush stroke should have visible uneven thickness (ratio=${maxVal / minVal})",
            maxVal / minVal >= 1.8f,
        )
    }

    @Test
    fun brushCenterDrift_isSeamlessAroundLoop() {
        assertEquals(brushCenterDrift(0f), brushCenterDrift(1f), 1e-4f)
    }

    @Test
    fun orbBrushStrokeWidth_outlineIsThickerThanFilledAndSleep() {
        val r = 200f
        val outline = orbBrushStrokeWidth(r, OrbFill.Outline, isSleep = false)
        val filled = orbBrushStrokeWidth(r, OrbFill.Filled, isSleep = false)
        val sleep = orbBrushStrokeWidth(r, OrbFill.Outline, isSleep = true)

        assertTrue("outline ($outline) should be thicker than filled ($filled)", outline > filled)
        assertTrue("filled ($filled) should be thicker than sleep ($sleep)", filled > sleep)
        assertTrue("outline should be noticeably thicker than legacy 0.055r", outline > r * 0.065f)
    }

    @Test
    fun interpolateMorphContour_stretchesHorizontallyAheadOfVerticalGlide() {
        val startX = floatArrayOf(0f, 10f, 0f, -10f)
        val startY = floatArrayOf(-10f, 0f, 10f, 0f)
        val endX = floatArrayOf(0f, 100f, 0f, -100f)
        val endY = floatArrayOf(-50f, -40f, -30f, -40f)
        val outX = FloatArray(4)
        val outY = FloatArray(4)

        val p = 0.25f
        val tx = easeOutCubic(p)
        val ty = easeInOutCubic(p)
        assertTrue("horizontal stretch ($tx) should lead vertical glide ($ty)", tx > ty)

        interpolateMorphContour(startX, startY, endX, endY, tx, ty, outX, outY)
        assertEquals(startX[1] + (endX[1] - startX[1]) * tx, outX[1], 1e-4f)
        assertEquals(startY[1] + (endY[1] - startY[1]) * ty, outY[1], 1e-4f)

        interpolateMorphContour(startX, startY, endX, endY, 1f, 1f, outX, outY)
        for (i in outX.indices) {
            assertEquals(endX[i], outX[i], 1e-4f)
            assertEquals(endY[i], outY[i], 1e-4f)
        }
    }
}
