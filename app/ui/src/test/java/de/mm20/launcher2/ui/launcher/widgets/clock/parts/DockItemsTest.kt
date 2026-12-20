package de.mm20.launcher2.ui.launcher.widgets.clock.parts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DockItemsTest {

    @Test
    fun resolveDockItems_manualFirstAndDeduplicatesAuto() {
        val manual = listOf("app:c", "app:a")
        val auto = listOf("app:a", "app:b", "app:c", "app:d", "app:e")

        val result = resolveDockItems(
            manualItems = manual,
            autoItems = auto,
            includeAutoItems = true,
            limit = 4,
            keyOf = { it },
        )

        assertEquals(listOf("app:c", "app:a", "app:b", "app:d"), result)
    }

    @Test
    fun resolveDockItems_excludesAutoWhenDisabled() {
        val manual = listOf("app:x", "app:y")
        val auto = listOf("app:a", "app:b", "app:c")

        val result = resolveDockItems(
            manualItems = manual,
            autoItems = auto,
            includeAutoItems = false,
            limit = 5,
            keyOf = { it },
        )

        assertEquals(listOf("app:x", "app:y"), result)
    }

    @Test
    fun resolveDockItems_respectsLimitAndNonPositiveLimit() {
        val manual = listOf("app:1", "app:2", "app:3", "app:4")
        val auto = listOf("app:5")

        assertEquals(
            listOf("app:1", "app:2"),
            resolveDockItems(manual, auto, includeAutoItems = true, limit = 2, keyOf = { it }),
        )
        assertTrue(
            resolveDockItems(manual, auto, includeAutoItems = true, limit = 0, keyOf = { it }).isEmpty(),
        )
        assertTrue(
            resolveDockItems(manual, auto, includeAutoItems = false, limit = -1, keyOf = { it }).isEmpty(),
        )
    }
}
