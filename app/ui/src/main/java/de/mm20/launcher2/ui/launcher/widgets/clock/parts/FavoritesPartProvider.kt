package de.mm20.launcher2.ui.launcher.widgets.clock.parts

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import de.mm20.launcher2.applications.AppRepository
import de.mm20.launcher2.preferences.ui.UiSettings
import de.mm20.launcher2.searchable.PinnedLevel
import de.mm20.launcher2.services.favorites.FavoritesService
import de.mm20.launcher2.ui.launcher.search.common.grid.SearchResultGrid
import de.mm20.launcher2.widgets.CalendarWidget
import de.mm20.launcher2.widgets.WidgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

internal fun <T> resolveDockItems(
    manualItems: List<T>,
    autoItems: List<T>,
    includeAutoItems: Boolean,
    limit: Int,
    keyOf: (T) -> String,
): List<T> {
    if (limit <= 0) return emptyList()
    if (!includeAutoItems) return manualItems.take(limit)
    val manualKeys = manualItems.mapTo(HashSet()) { keyOf(it) }
    val merged = ArrayList<T>(minOf(limit, manualItems.size + autoItems.size))
    for (item in manualItems) {
        if (merged.size >= limit) break
        merged.add(item)
    }
    for (item in autoItems) {
        if (merged.size >= limit) break
        if (keyOf(item) !in manualKeys) merged.add(item)
    }
    return merged
}

class FavoritesPartProvider : PartProvider, KoinComponent {

    private val favoritesService: FavoritesService by inject()
    private val appRepository: AppRepository by inject()
    private val widgetRepository: WidgetRepository by inject()
    private val uiSettings: UiSettings by inject()

    override fun getRanking(context: Context): Flow<Int> = flow {
        emit(Int.MAX_VALUE)
    }

    @Composable
    override fun Component(compactLayout: Boolean) {
        val dockColumns by uiSettings.dockColumns.collectAsState(5)
        val dockRows by uiSettings.dockRows.collectAsState(1)
        val dockAutoApps by uiSettings.dockAutoApps.collectAsState(true)
        val dockAppKeys by uiSettings.dockApps.collectAsState(emptyList())
        val installedApps by remember { appRepository.findMany() }.collectAsState(emptyList())
        val excludeCalendar by remember { widgetRepository.exists(CalendarWidget.Type) }.collectAsState(
            true
        )

        val manualApps = remember(dockAppKeys, installedApps) {
            if (dockAppKeys.isEmpty()) emptyList()
            else {
                val byKey = installedApps.associateBy { it.key }
                dockAppKeys.mapNotNull { byKey[it] }
            }
        }

        val limit = dockColumns * dockRows
        val autoFavorites by remember(dockColumns, dockRows, dockAutoApps, excludeCalendar) {
            if (!dockAutoApps || limit <= 0) flowOf(emptyList())
            else favoritesService.getFavorites(
                excludeTypes = if (excludeCalendar) listOf("calendar", "tag") else listOf("tag"),
                minPinnedLevel = PinnedLevel.FrequentlyUsed,
                limit = limit,
            )
        }.collectAsState(emptyList())

        val dockItems = remember(manualApps, autoFavorites, dockAutoApps, limit) {
            resolveDockItems(
                manualItems = manualApps,
                autoItems = autoFavorites,
                includeAutoItems = dockAutoApps,
                limit = limit,
                keyOf = { it.key },
            )
        }

        // Each icon gets a normal grid cell, centred, so a dock with fewer items than
        // dock columns doesn't stretch a few icons' touch areas across the whole screen.
        val used = dockColumns.coerceAtMost(dockItems.size)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (used > 0 && dockColumns > 0) {
                SearchResultGrid(
                    modifier = Modifier.fillMaxWidth(used / dockColumns.toFloat()),
                    items = dockItems,
                    showLabels = false,
                    columns = used,
                    transitionKey = null,
                )
            }
        }
    }
}