package de.mm20.launcher2.ui.launcher.widgets.device

import android.text.format.Formatter
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.mm20.launcher2.preferences.MeasurementSystem
import de.mm20.launcher2.ui.R
import de.mm20.launcher2.ui.locals.LocalMeasurementSystem
import de.mm20.launcher2.widgets.DeviceWidget
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceWidget(widget: DeviceWidget) {
    val context = LocalContext.current
    val imperial = LocalMeasurementSystem.current == MeasurementSystem.UnitedStates
    val config = widget.config

    val resources by rememberSystemResources(
        context = context,
        observeBattery = true,
        pollPowerDetails = config.showPower,
        pollMemory = config.showMemory,
        pollStorage = config.showStorage,
        pollNetwork = config.showNetwork,
        pollThermal = config.showTemperature,
        pollSystem = config.showSystem,
        intervalMs = 2000L,
    )

    val battery = resources.battery
    val storage = resources.storage
    val externalStorage = resources.externalStorage
    val memory = resources.memory
    val thermal = resources.thermal
    val network = resources.network
    val system = resources.system

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            BatteryRing(
                state = battery,
                modifier = Modifier
                    .size(108.dp)
                    .clip(CircleShape)
                    .clickable { openBatterySettings(context) },
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = when {
                                battery == null -> stringResource(R.string.device_widget_battery)
                                battery.full -> stringResource(R.string.device_widget_full)
                                battery.charging -> battery.fullInMillis?.let {
                                    val minutes = (it / 60000).toInt().coerceAtLeast(1)
                                    pluralStringResource(
                                        R.plurals.battery_part_remaining_charge_time,
                                        minutes,
                                        minutes,
                                    )
                                } ?: stringResource(R.string.battery_part_charging)

                                else -> stringResource(R.string.device_widget_battery)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (config.showPower && battery?.powerSaveMode == true) {
                            StatusBadge(
                                text = stringResource(R.string.device_widget_power_saver),
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }

                    // Temperature & thermal status row
                    if (config.showTemperature) {
                        val temperature = battery?.temperatureC
                        if (temperature != null || thermal != null) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (temperature != null) {
                                    val hot = temperature >= 42f
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            painterResource(R.drawable.device_thermostat_24px),
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = if (hot) MaterialTheme.colorScheme.error
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = formatTemperatureValue(temperature, imperial),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (hot) MaterialTheme.colorScheme.error
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(start = 2.dp),
                                        )
                                    }
                                }
                                if (thermal != null) {
                                    val thermalHot = thermal.level.ordinal >= ThermalLevel.Moderate.ordinal
                                    val label = thermalLabel(thermal.level)
                                    val headroomText = thermal.headroom?.let {
                                        " · ${(it * 100f).roundToInt()}%"
                                    }.orEmpty()
                                    Text(
                                        text = "$label$headroomText",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (thermalHot) MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    // Power details row (plugged type, wattage, current, voltage)
                    if (config.showPower && battery != null) {
                        val parts = buildList {
                            when (battery.pluggedType) {
                                PluggedType.Ac -> add(stringResource(R.string.device_widget_plugged_ac))
                                PluggedType.Usb -> add(stringResource(R.string.device_widget_plugged_usb))
                                PluggedType.Wireless -> add(stringResource(R.string.device_widget_plugged_wireless))
                                PluggedType.None -> {}
                            }
                            battery.powerWatts?.let {
                                add(String.format(Locale.getDefault(), "%.1f W", it))
                            }
                            battery.currentMa?.let {
                                add("${abs(it)} mA")
                            }
                            battery.voltageMv?.let {
                                add(String.format(Locale.getDefault(), "%.2f V", it / 1000f))
                            }
                        }
                        if (parts.isNotEmpty()) {
                            Text(
                                text = parts.joinToString(" · "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (config.showStorage) {
                    storage?.let {
                        UsageMeter(
                            icon = R.drawable.hard_disk_24px,
                            label = stringResource(R.string.device_widget_storage),
                            usage = it,
                            onClick = { openStorageSettings(context) },
                        )
                    }
                    externalStorage?.let {
                        UsageMeter(
                            icon = R.drawable.hard_disk_24px,
                            label = stringResource(R.string.device_widget_external_storage),
                            usage = it,
                            onClick = { openStorageSettings(context) },
                        )
                    }
                }
                if (config.showMemory) {
                    memory?.let {
                        UsageMeter(
                            icon = R.drawable.speed_24px,
                            label = if (it.lowMemory) {
                                stringResource(R.string.device_widget_memory_low)
                            } else {
                                stringResource(R.string.device_widget_memory)
                            },
                            usage = it,
                            criticalOverride = it.lowMemory,
                            onClick = { openMemorySettings(context) },
                        )
                    }
                }
            }
        }

        val showBottomSection = (config.showNetwork && network != null) || (config.showSystem && system != null)
        if (showBottomSection) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            )
        }

        if (config.showNetwork && network != null) {
            NetworkRow(
                network = network,
                onClick = { openNetworkSettings(context, network.transport) },
            )
        }

        if (config.showSystem && system != null) {
            SystemRow(
                system = system,
                onClick = { openDeviceInfoSettings(context) },
            )
        }
    }
}

@Composable
private fun NetworkRow(
    network: NetworkInfo,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val transportLabel = when (network.transport) {
        NetworkTransport.Wifi -> stringResource(R.string.device_widget_network_wifi)
        NetworkTransport.Cellular -> stringResource(R.string.device_widget_network_cellular)
        NetworkTransport.Ethernet -> stringResource(R.string.device_widget_network_ethernet)
        NetworkTransport.Vpn -> stringResource(R.string.device_widget_network_vpn)
        NetworkTransport.Offline -> stringResource(R.string.device_widget_network_offline)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            painterResource(R.drawable.swap_vert_24px),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = transportLabel,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
                Text(
                    text = "↓ ${formatSpeed(network.rxBytesPerSec)}  ↑ ${formatSpeed(network.txBytesPerSec)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (network.totalRxBytes > 0L || network.totalTxBytes > 0L) {
                Text(
                    text = "↓ ${Formatter.formatShortFileSize(context, network.totalRxBytes)} · ↑ ${Formatter.formatShortFileSize(context, network.totalTxBytes)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SystemRow(
    system: SystemDeviceInfo,
    onClick: () -> Unit,
) {
    val uptimeText = formatDurationShort(system.uptimeElapsedMs)
    val awakeText = stringResource(R.string.device_widget_awake, formatDurationShort(system.awakeMs))
    val coresText = stringResource(R.string.device_widget_cores, system.cpuCores)
    val meta = buildList {
        add(coresText)
        system.refreshRateHz?.let { add("$it Hz") }
    }.joinToString(" · ")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            painterResource(R.drawable.schedule_24px),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${stringResource(R.string.device_widget_uptime)} $uptimeText · $awakeText",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

@Composable
private fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(containerColor)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
internal fun thermalLabel(level: ThermalLevel): String = when (level) {
    ThermalLevel.Normal -> stringResource(R.string.device_widget_thermal_normal)
    ThermalLevel.Light -> stringResource(R.string.device_widget_thermal_light)
    ThermalLevel.Moderate -> stringResource(R.string.device_widget_thermal_moderate)
    ThermalLevel.Severe -> stringResource(R.string.device_widget_thermal_severe)
    ThermalLevel.Critical -> stringResource(R.string.device_widget_thermal_critical)
    ThermalLevel.Emergency -> stringResource(R.string.device_widget_thermal_emergency)
}

@Composable
private fun BatteryRing(state: BatteryInfo?, modifier: Modifier = Modifier) {
    val level = state?.level ?: 0
    val charging = state?.charging == true
    val low = state != null && !charging && level <= 15

    val sweep by animateFloatAsState(
        targetValue = level / 100f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 60f),
        label = "batteryLevel",
    )
    val color by animateColorAsState(
        when {
            low -> MaterialTheme.colorScheme.error
            charging -> MaterialTheme.colorScheme.tertiary
            else -> MaterialTheme.colorScheme.primary
        },
        label = "batteryColor",
    )
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)

    // While charging, a highlight keeps running along the filled part of the ring.
    val shimmer = if (state != null && state.charging && !state.full) {
        val transition = rememberInfiniteTransition(label = "charging")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
            label = "chargingShimmer",
        ).value
    } else null

    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(6.dp)) {
            val stroke = 10.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke),
            )
            if (sweep > 0.005f) {
                rotate(-90f) {
                    drawArc(
                        color = color,
                        startAngle = 0f,
                        sweepAngle = 360f * sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                    if (shimmer != null) {
                        val length = 28f.coerceAtMost(360f * sweep)
                        val head = (360f * sweep) * shimmer
                        drawArc(
                            color = Color.White.copy(alpha = 0.45f * (1f - shimmer)),
                            startAngle = (head - length).coerceAtLeast(0f),
                            sweepAngle = length.coerceAtMost(head.coerceAtLeast(0.1f)),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(stroke, cap = StrokeCap.Round),
                        )
                    }
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (charging) {
                Icon(
                    painterResource(R.drawable.bolt_24px_filled),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = color,
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = if (state == null) "–" else level.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (low) color else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 1.dp, bottom = 5.dp),
                )
            }
        }
    }
}

@Composable
private fun UsageMeter(
    @DrawableRes icon: Int,
    label: String,
    usage: UsageInfo,
    criticalOverride: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val fraction by animateFloatAsState(
        usage.fraction,
        animationSpec = spring(stiffness = 80f),
        label = "usage",
    )
    val critical = criticalOverride || usage.fraction >= 0.9f
    val color by animateColorAsState(
        if (critical) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
        label = "usageColor",
    )
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ) else Modifier
            ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (critical) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (critical) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(start = 4.dp, end = 8.dp)
                    .weight(1f),
                maxLines = 1,
            )
            Text(
                text = stringResource(
                    R.string.device_widget_free_of,
                    Formatter.formatShortFileSize(context, usage.free),
                    Formatter.formatShortFileSize(context, usage.total),
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
        ) {
            val radius = CornerRadius(size.height / 2)
            drawRoundRect(track, cornerRadius = radius)
            drawRoundRect(
                color,
                size = Size((size.width * fraction).coerceAtLeast(size.height), size.height),
                cornerRadius = radius,
            )
        }
    }
}
