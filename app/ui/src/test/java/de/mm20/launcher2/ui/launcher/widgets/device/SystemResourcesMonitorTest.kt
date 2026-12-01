package de.mm20.launcher2.ui.launcher.widgets.device

import de.mm20.launcher2.ui.launcher.widgets.clock.shouldPlaceStatsBesideDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SystemResourcesMonitorTest {

    @Test
    fun normalizeCurrentMaHandlesMicroAmpsAndMilliAmps() {
        assertNull(normalizeCurrentMa(0))
        assertNull(normalizeCurrentMa(Int.MIN_VALUE))
        assertEquals(2500, normalizeCurrentMa(2_500_000))
        assertEquals(-450, normalizeCurrentMa(-450_000))
        assertEquals(1800, normalizeCurrentMa(1800))
    }

    @Test
    fun calculatePowerWattsComputesMagnitudeInWatts() {
        assertNull(calculatePowerWatts(null, 4200))
        assertNull(calculatePowerWatts(1000, null))
        assertNull(calculatePowerWatts(1000, 0))
        assertNull(calculatePowerWatts(5, 3800)) // 0.019 W < 0.05 W threshold

        val watts = calculatePowerWatts(-2000, 4200)!!
        assertEquals(8.4f, watts, 0.01f)
    }

    @Test
    fun formatTemperatureValueSupportsMetricAndImperial() {
        assertEquals("34°C", formatTemperatureValue(34.2f, imperial = false))
        assertEquals("94°F", formatTemperatureValue(34.2f, imperial = true))
    }

    @Test
    fun formatSpeedFormatsBytesKilobytesAndMegabytes() {
        assertEquals("0 B/s", formatSpeed(0L))
        assertEquals("512 B/s", formatSpeed(512L))
        assertEquals("512B/s", formatSpeed(512L, compact = true))
        assertEquals("1.5 KB/s", formatSpeed(1536L))
        assertEquals("2K/s", formatSpeed(1536L, compact = true))
        assertEquals("250 KB/s", formatSpeed(250L * 1024L))
        assertEquals("2.5 MB/s", formatSpeed((2.5 * 1024 * 1024).toLong()))
        assertEquals("2.5M/s", formatSpeed((2.5 * 1024 * 1024).toLong(), compact = true))
    }

    @Test
    fun formatDurationShortFormatsMinutesHoursAndDays() {
        assertEquals("<1m", formatDurationShort(30_000L))
        assertEquals("45m", formatDurationShort(45L * 60_000L))
        assertEquals("2h", formatDurationShort(120L * 60_000L))
        assertEquals("14h 22m", formatDurationShort((14L * 60L + 22L) * 60_000L))
        assertEquals("3d 4h", formatDurationShort(((3L * 24L + 4L) * 60L + 15L) * 60_000L))
    }

    @Test
    fun usageInfoComputesFractionFreeAndPercent() {
        val usage = UsageInfo(used = 600L, total = 1000L)
        assertEquals(0.6f, usage.fraction, 0.001f)
        assertEquals(400L, usage.free)
        assertEquals(60, usage.usedPercent)

        val empty = UsageInfo(used = 0L, total = 0L)
        assertEquals(0f, empty.fraction, 0.001f)
        assertEquals(0L, empty.free)
    }

    @Test
    fun statsPlacementPlacesSingleStatBesideDateOnlyWhenWeatherHiddenInVerticalMode() {
        assertTrue(
            shouldPlaceStatsBesideDate(
                compact = false,
                showWeather = false,
                enabledStatCount = 1,
                isDatePart = true,
            )
        )
        assertFalse(
            shouldPlaceStatsBesideDate(
                compact = false,
                showWeather = true,
                enabledStatCount = 1,
                isDatePart = true,
            )
        )
        assertFalse(
            shouldPlaceStatsBesideDate(
                compact = false,
                showWeather = false,
                enabledStatCount = 2,
                isDatePart = true,
            )
        )
        assertFalse(
            shouldPlaceStatsBesideDate(
                compact = true,
                showWeather = false,
                enabledStatCount = 1,
                isDatePart = true,
            )
        )
        assertFalse(
            shouldPlaceStatsBesideDate(
                compact = false,
                showWeather = false,
                enabledStatCount = 1,
                isDatePart = false,
            )
        )
    }
}
