package de.mm20.launcher2.ui.theme

import androidx.compose.ui.graphics.Color
import de.mm20.launcher2.preferences.OrbThemePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrbThemeTest {

    @Test
    fun defaultPreset_keepsSyncDisabled() {
        for (dark in listOf(true, false)) {
            val spec = orbThemeSpecFor(OrbThemePreset.Default, darkTheme = dark)
            assertFalse(spec.syncEnabled)
            assertNull(spec.palette)
            assertNull(spec.clockColorOverride)
            assertNull(spec.fontFamily)
            assertEquals(0f, spec.widgetStrokeWidthDp, 1e-4f)
            assertEquals(0f, spec.iconStrokeWidthDp, 1e-4f)
        }
    }

    @Test
    fun allSixSyncedThemes_haveDistinctStylesFullPalettesAndClockColorOnly() {
        val synced = OrbThemePreset.entries.filter { it != OrbThemePreset.Default }
        assertEquals(6, synced.size)

        val outlineStyles = mutableSetOf<OrbOutlineStyle>()
        val surfaceStyles = mutableSetOf<OrbSurfaceStyle>()
        for (preset in synced) {
            for (dark in listOf(true, false)) {
                val spec = orbThemeSpecFor(preset, darkTheme = dark)
                assertTrue("$preset should enable sync", spec.syncEnabled)
                assertNotNull("$preset should define a full palette", spec.palette)
                assertNotNull("$preset should define clockColorOverride", spec.clockColorOverride)
                assertNotNull("$preset should override font family", spec.fontFamily)
                assertTrue("$preset search bar stroke should be > 0", spec.searchBarStrokeWidthDp > 0f)
                assertTrue("$preset widget stroke should be > 0", spec.widgetStrokeWidthDp > 0f)
                assertTrue("$preset icon stroke should be > 0", spec.iconStrokeWidthDp > 0f)
                if (dark) {
                    outlineStyles.add(spec.outlineStyle)
                    surfaceStyles.add(spec.surfaceStyle)
                }
            }
        }
        assertEquals(6, outlineStyles.size)
        assertEquals(6, surfaceStyles.size)
    }

    @Test
    fun buildThemeIconColorMatrix_respectsStrengthAndMapsEndpoints() {
        val dark = Color(0.1f, 0.2f, 0.3f, 1f)
        val light = Color(0.8f, 0.9f, 0.7f, 1f)

        val identity = buildThemeIconColorMatrix(dark, light, 0f).values
        assertEquals(1f, identity[0], 1e-4f)
        assertEquals(1f, identity[6], 1e-4f)
        assertEquals(1f, identity[12], 1e-4f)
        assertEquals(1f, identity[18], 1e-4f)
        assertEquals(0f, identity[4], 1e-4f)
        assertEquals(0f, identity[9], 1e-4f)
        assertEquals(0f, identity[14], 1e-4f)

        val full = buildThemeIconColorMatrix(dark, light, 1f).values
        // Black (0, 0, 0) -> dark * 255
        assertEquals(dark.red * 255f, full[4], 1e-3f)
        assertEquals(dark.green * 255f, full[9], 1e-3f)
        assertEquals(dark.blue * 255f, full[14], 1e-3f)
        // White (255, 255, 255) -> light * 255
        val outR = (full[0] + full[1] + full[2]) * 255f + full[4]
        val outG = (full[5] + full[6] + full[7]) * 255f + full[9]
        val outB = (full[10] + full[11] + full[12]) * 255f + full[14]
        assertEquals(light.red * 255f, outR, 1e-2f)
        assertEquals(light.green * 255f, outG, 1e-2f)
        assertEquals(light.blue * 255f, outB, 1e-2f)
        // Alpha row unchanged
        assertEquals(0f, full[15], 1e-4f)
        assertEquals(0f, full[16], 1e-4f)
        assertEquals(0f, full[17], 1e-4f)
        assertEquals(1f, full[18], 1e-4f)
        assertEquals(0f, full[19], 1e-4f)
    }

    @Test
    fun themeIconColorFilter_nullForDefaultAndPresentForAllSyncedThemes() {
        assertNull(themeIconColorFilter(orbThemeSpecFor(OrbThemePreset.Default, darkTheme = true)))
        assertNull(themeIconColorFilter(orbThemeSpecFor(OrbThemePreset.Default, darkTheme = false)))

        for (preset in OrbThemePreset.entries.filter { it != OrbThemePreset.Default }) {
            assertNotNull(
                "$preset dark should provide an icon color filter",
                themeIconColorFilter(orbThemeSpecFor(preset, darkTheme = true)),
            )
            assertNotNull(
                "$preset light should provide an icon color filter",
                themeIconColorFilter(orbThemeSpecFor(preset, darkTheme = false)),
            )
        }
    }
}
