package de.mm20.launcher2.ui.launcher.orb

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs

class OrbFolderTest {

    @Test
    fun orbFolderRingSlots_emptyAndInvalidReturnEmpty() {
        assertTrue(orbFolderRingSlots(0, 0.0, Offset(200f, 200f), 180f, 62f, 44f).isEmpty())
        assertTrue(orbFolderRingSlots(-2, 0.0, Offset(200f, 200f), 180f, 62f, 44f).isEmpty())
        assertTrue(orbFolderRingSlots(4, 0.0, Offset(200f, 200f), 0f, 62f, 44f).isEmpty())
    }

    @Test
    fun orbFolderRingSlots_fansOutBothCwAndAcwOnPieRing() {
        val center = Offset(300f, 400f)
        val ringRadius = 180f
        val folderAngle = -PI / 2.0

        val slots = orbFolderRingSlots(
            count = 6,
            folderAngleRad = folderAngle,
            center = center,
            ringRadiusPx = ringRadius,
            baseDiameterPx = 62f,
            minDiameterPx = 44f,
        )

        assertEquals(6, slots.size)
        val cwCount = slots.count { it.deltaAngleRad > 0.0 }
        val acwCount = slots.count { it.deltaAngleRad < 0.0 }
        assertEquals("expected symmetric CW fan-out", 3, cwCount)
        assertEquals("expected symmetric ACW fan-out", 3, acwCount)

        for (slot in slots) {
            val dist = (slot.targetCenter - center).getDistance()
            assertEquals(ringRadius, dist, 1e-2f)
            assertTrue("icon should stay full/readable size", slot.diameterPx >= 44f)
            assertTrue("icon should not exceed base size", slot.diameterPx <= 62f)
        }
    }

    @Test
    fun orbFolderRingHitTest_rejectsDeadZoneAndMatchesEachSlot() {
        val center = Offset(200f, 200f)
        val ringRadius = 180f
        val deadZone = 110f
        val slots = orbFolderRingSlots(5, -PI / 2.0, center, ringRadius, 62f, 44f)

        assertEquals(-1, orbFolderRingHitTest(center, center, deadZone, emptyList()))
        assertEquals(-1, orbFolderRingHitTest(center, center, deadZone, slots))
        assertEquals(-1, orbFolderRingHitTest(center + Offset(deadZone * 0.5f, 0f), center, deadZone, slots))

        slots.forEachIndexed { idx, slot ->
            assertEquals(idx, orbFolderRingHitTest(slot.targetCenter, center, deadZone, slots))
        }
        assertTrue(abs(slots[0].deltaAngleRad) > 0.0)
    }
}
