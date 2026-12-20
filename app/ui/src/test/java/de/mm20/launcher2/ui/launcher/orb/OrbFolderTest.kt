package de.mm20.launcher2.ui.launcher.orb

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrbFolderTest {

    @Test
    fun orbFolderSlots_emptyAndInvalidReturnEmpty() {
        assertTrue(orbFolderSlots(0, Offset(200f, 200f), 100f, 28f, 56f).isEmpty())
        assertTrue(orbFolderSlots(-3, Offset(200f, 200f), 100f, 28f, 56f).isEmpty())
        assertTrue(orbFolderSlots(4, Offset(200f, 200f), 0f, 28f, 56f).isEmpty())
    }

    @Test
    fun orbFolderSlots_returnsExpectedCountAndStaysInsideOrbWithoutOverlap() {
        val center = Offset(300f, 400f)
        val orbRadius = 160f
        val minIcon = 28f
        val maxIcon = 56f
        val counts = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 16)

        for (count in counts) {
            val slots = orbFolderSlots(count, center, orbRadius, minIcon, maxIcon)
            assertEquals("count mismatch for $count", count, slots.size)

            if (count <= 12) {
                for (slot in slots) {
                    val dist = (slot.center - center).getDistance()
                    assertTrue(
                        "slot outside orb for count=$count: dist=$dist, d=${slot.diameterPx}, r=$orbRadius",
                        dist + slot.diameterPx / 2f <= orbRadius + 1f,
                    )
                }
                for (i in slots.indices) {
                    for (j in i + 1 until slots.size) {
                        val pairDist = (slots[i].center - slots[j].center).getDistance()
                        val minSep = (slots[i].diameterPx + slots[j].diameterPx) / 2f
                        assertTrue(
                            "slots $i and $j overlap for count=$count: pairDist=$pairDist, minSep=$minSep",
                            pairDist >= minSep - 1f,
                        )
                    }
                }
            }
        }
    }

    @Test
    fun orbFolderHitTest_matchesSlotCentersAndRejectsOutside() {
        val center = Offset(200f, 200f)
        val orbRadius = 140f
        val slots = orbFolderSlots(5, center, orbRadius, 28f, 56f)

        assertEquals(-1, orbFolderHitTest(center, center, orbRadius, emptyList(), 32f))
        assertEquals(
            -1,
            orbFolderHitTest(center + Offset(orbRadius * 1.3f, 0f), center, orbRadius, slots, 32f),
        )
        slots.forEachIndexed { idx, slot ->
            assertEquals(idx, orbFolderHitTest(slot.center, center, orbRadius, slots, 32f))
        }
    }
}
