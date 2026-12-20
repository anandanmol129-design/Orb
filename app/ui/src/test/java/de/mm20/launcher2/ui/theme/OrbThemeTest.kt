package de.mm20.launcher2.ui.theme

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
}
