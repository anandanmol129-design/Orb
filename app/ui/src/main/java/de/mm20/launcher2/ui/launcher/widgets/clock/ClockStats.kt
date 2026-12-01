package de.mm20.launcher2.ui.launcher.widgets.clock

import android.text.format.Formatter
import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import de.mm20.launcher2.preferences.MeasurementSystem
import de.mm20.launcher2.preferences.ui.ClockWidgetStats
import de.mm20.launcher2.ui.R
import de.mm20.launcher2.ui.launcher.widgets.device.BatteryInfo
import de.mm20.launcher2.ui.launcher.widgets.device.NetworkTransport
import de.mm20.launcher2.ui.launcher.widgets.device.ThermalLevel
import de.mm20.launcher2.ui.launcher.widgets.device.formatDurationShort
import de.mm20.launcher2.ui.launcher.widgets.device.formatSpeed
import de.mm20.launcher2.ui.launcher.widgets.device.formatTemperatureValue
import de.mm20.launcher2.ui.launcher.widgets.device.openBatterySettings
import de.mm20.launcher2.ui.launcher.widgets.device.openDeviceInfoSettings
import de.mm20.launcher2.ui.launcher.widgets.device.openMemorySettings
import de.mm20.launcher2.ui.launcher.widgets.device.openNetworkSettings
import de.mm20.launcher2.ui.launcher.widgets.device.openStorageSettings
import de.mm20.launcher2.ui.launcher.widgets.device.rememberSystemResources
import de.mm20.launcher2.ui.launcher.widgets.device.thermalLabel
import de.mm20.launcher2.ui.launcher.widgets.weather.WeatherWidget
import de.mm20.launcher2.ui.locals.LocalMeasurementSystem
import de.mm20.launcher2.widgets.WeatherWidget
import java.util.UUID

private val ClockWeatherPopupWidgetId = UUID(0x4F524257L, 0x45415448L)

/**
 * Decides whether toggled mini status items fit cleanly beside the date line in vertical mode,
 * or should be placed in their own row underneath the date/weather line.
 */
internal fun shouldPlaceStatsBesideDate(
    compact: Boolean,
    showWeather: Boolean,
    enabledStatCount: Int,
    isDatePart: Boolean,
): Boolean {
    if (compact || !isDatePart || enabledStatCount <= 0) return false
    return enabledStatCount == 1 && !showWeather
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClockStats(
    stats: ClockWidgetStats,
    compact: Boolean,
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    val context = LocalContext.current
    val imperial = LocalMeasurementSystem.current == MeasurementSystem.UnitedStates

    val resources by rememberSystemResources(
        context = context,
        observeBattery = stats.battery || stats.thermal,
        pollPowerDetails = false,
        pollMemory = stats.memory,
        pollStorage = stats.storage,
        pollNetwork = stats.network,
        pollThermal = stats.thermal,
        pollSystem = stats.uptime,
        intervalMs = 3000L,
    )

    val textStyle = if (compact) {
        MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium)
    } else {
        MaterialTheme.typography.titleMedium
    }
    val iconSize = if (compact) 18.dp else 18.dp

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(
            space = 10.dp,
            alignment = if (compact) Alignment.Start else Alignment.CenterHorizontally,
        ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        leadingContent?.invoke()

        if (stats.battery) {
            resources.battery?.let { battery ->
                MiniStatChip(
                    icon = batteryIconFor(battery),
                    text = "${battery.level}%",
                    iconSize = iconSize,
                    textStyle = textStyle,
                    onClick = { openBatterySettings(context) },
                )
            }
        }

        if (stats.memory) {
            resources.memory?.let { mem ->
                MiniStatChip(
                    icon = R.drawable.speed_24px,
                    text = "${mem.usedPercent}%",
                    iconSize = iconSize,
                    textStyle = textStyle,
                    onClick = { openMemorySettings(context) },
                )
            }
        }

        if (stats.storage) {
            resources.storage?.let { storage ->
                MiniStatChip(
                    icon = R.drawable.hard_disk_24px,
                    text = Formatter.formatShortFileSize(context, storage.free),
                    iconSize = iconSize,
                    textStyle = textStyle,
                    onClick = { openStorageSettings(context) },
                )
            }
        }

        if (stats.network) {
            resources.network?.let { net ->
                val netText = if (net.transport == NetworkTransport.Offline) {
                    stringResource(R.string.device_widget_network_offline)
                } else {
                    "↓${formatSpeed(net.rxBytesPerSec, compact = true)}"
                }
                MiniStatChip(
                    icon = R.drawable.swap_vert_24px,
                    text = netText,
                    iconSize = iconSize,
                    textStyle = textStyle,
                    onClick = { openNetworkSettings(context, net.transport) },
                )
            }
        }

        if (stats.thermal) {
            val tempC = resources.battery?.temperatureC
            val thermal = resources.thermal
            val label = when {
                thermal != null && thermal.level.ordinal >= ThermalLevel.Moderate.ordinal -> {
                    val tempPart = tempC?.let { " ${formatTemperatureValue(it, imperial)}" }.orEmpty()
                    "${thermalLabel(thermal.level)}$tempPart"
                }
                tempC != null -> formatTemperatureValue(tempC, imperial)
                thermal != null -> thermalLabel(thermal.level)
                else -> null
            }
            if (label != null) {
                MiniStatChip(
                    icon = R.drawable.device_thermostat_24px,
                    text = label,
                    iconSize = iconSize,
                    textStyle = textStyle,
                    onClick = { openBatterySettings(context) },
                )
            }
        }

        if (stats.uptime) {
            resources.system?.let { sys ->
                MiniStatChip(
                    icon = R.drawable.schedule_24px,
                    text = formatDurationShort(sys.uptimeElapsedMs),
                    iconSize = iconSize,
                    textStyle = textStyle,
                    onClick = { openDeviceInfoSettings(context) },
                )
            }
        }
    }
}

@Composable
private fun MiniStatChip(
    @DrawableRes icon: Int,
    text: String,
    iconSize: androidx.compose.ui.unit.Dp,
    textStyle: androidx.compose.ui.text.TextStyle,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = LocalContentColor.current,
        )
        Text(
            text = text,
            modifier = Modifier.padding(start = 4.dp),
            style = textStyle,
            color = LocalContentColor.current,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@DrawableRes
private fun batteryIconFor(battery: BatteryInfo): Int {
    if (battery.charging) return R.drawable.bolt_24px_filled
    return when {
        battery.level >= 95 -> R.drawable.battery_full_24px
        battery.level >= 80 -> R.drawable.battery_6_bar_24px
        battery.level >= 65 -> R.drawable.battery_5_bar_24px
        battery.level >= 50 -> R.drawable.battery_4_bar_24px
        battery.level >= 35 -> R.drawable.battery_3_bar_24px
        battery.level >= 20 -> R.drawable.battery_2_bar_24px
        battery.level >= 10 -> R.drawable.battery_1_bar_24px
        else -> R.drawable.battery_0_bar_24px
    }
}

@Composable
fun WeatherWidgetPopupDialog(
    onDismiss: () -> Unit,
) {
    val widget = remember { WeatherWidget(id = ClockWeatherPopupWidgetId) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(horizontal = 16.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
            ) {
                Box(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                ) {
                    WeatherWidget(widget = widget)
                }
            }
        }
    }
}
