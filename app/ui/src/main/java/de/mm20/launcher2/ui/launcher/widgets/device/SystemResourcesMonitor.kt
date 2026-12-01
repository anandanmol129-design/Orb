package de.mm20.launcher2.ui.launcher.widgets.device

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.os.SystemClock
import android.provider.Settings
import android.view.Display
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import de.mm20.launcher2.ktx.tryStartActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class PluggedType {
    None,
    Ac,
    Usb,
    Wireless,
}

data class BatteryInfo(
    val level: Int,
    val charging: Boolean,
    val full: Boolean,
    val pluggedType: PluggedType = PluggedType.None,
    /** Degrees Celsius. */
    val temperatureC: Float? = null,
    val voltageMv: Int? = null,
    /** Signed current in mA (magnitude used for wattage). */
    val currentMa: Int? = null,
    val powerWatts: Float? = null,
    val fullInMillis: Long? = null,
    val powerSaveMode: Boolean = false,
)

data class UsageInfo(
    val used: Long,
    val total: Long,
    val lowMemory: Boolean = false,
) {
    val fraction: Float get() = if (total <= 0L) 0f else (used.toFloat() / total).coerceIn(0f, 1f)
    val free: Long get() = (total - used).coerceAtLeast(0L)
    val usedPercent: Int get() = (fraction * 100f).roundToInt()
}

enum class ThermalLevel {
    Normal,
    Light,
    Moderate,
    Severe,
    Critical,
    Emergency,
}

data class ThermalInfo(
    val level: ThermalLevel,
    /** 0.0..1.0+ from PowerManager.getThermalHeadroom on API 30+. */
    val headroom: Float? = null,
)

enum class NetworkTransport {
    Wifi,
    Cellular,
    Ethernet,
    Vpn,
    Offline,
}

data class NetworkInfo(
    val transport: NetworkTransport,
    val rxBytesPerSec: Long = 0L,
    val txBytesPerSec: Long = 0L,
    val totalRxBytes: Long = 0L,
    val totalTxBytes: Long = 0L,
)

data class SystemDeviceInfo(
    val uptimeElapsedMs: Long,
    val awakeMs: Long,
    val cpuCores: Int,
    val refreshRateHz: Int?,
)

data class SystemResourcesSnapshot(
    val battery: BatteryInfo? = null,
    val memory: UsageInfo? = null,
    val storage: UsageInfo? = null,
    val externalStorage: UsageInfo? = null,
    val thermal: ThermalInfo? = null,
    val network: NetworkInfo? = null,
    val system: SystemDeviceInfo? = null,
)

@Composable
fun rememberSystemResources(
    context: Context,
    observeBattery: Boolean = true,
    pollPowerDetails: Boolean = false,
    pollMemory: Boolean = false,
    pollStorage: Boolean = false,
    pollNetwork: Boolean = false,
    pollThermal: Boolean = false,
    pollSystem: Boolean = false,
    intervalMs: Long = 2000L,
): State<SystemResourcesSnapshot> {
    val lifecycleOwner = LocalLifecycleOwner.current
    val state = remember { mutableStateOf(SystemResourcesSnapshot()) }

    DisposableEffect(context, observeBattery, pollPowerDetails) {
        if (!observeBattery) {
            return@DisposableEffect onDispose {}
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                val info = intent.toBatteryInfo(ctx, includePowerDetails = pollPowerDetails)
                if (info != null) {
                    state.value = state.value.copy(battery = info)
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED).apply {
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )?.let { sticky ->
            val info = sticky.toBatteryInfo(context, includePowerDetails = pollPowerDetails)
            if (info != null) {
                state.value = state.value.copy(battery = info)
            }
        }
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
            }
        }
    }

    val needsPolling = pollMemory || pollStorage || pollNetwork || pollThermal || pollSystem || (observeBattery && pollPowerDetails)
    LaunchedEffect(
        context,
        needsPolling,
        pollPowerDetails,
        pollMemory,
        pollStorage,
        pollNetwork,
        pollThermal,
        pollSystem,
        intervalMs,
    ) {
        if (!needsPolling) return@LaunchedEffect
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var tick = 0
            var prevRx = readTrafficBytes(rx = true)
            var prevTx = readTrafficBytes(rx = false)
            var prevTimeMs = SystemClock.elapsedRealtime()
            var cachedHeadroom: Float? = null
            var lastHeadroomPollMs = 0L

            while (true) {
                val nowMs = SystemClock.elapsedRealtime()
                var current = state.value

                val existingBattery = current.battery
                if (observeBattery && pollPowerDetails && existingBattery != null) {
                    current = current.copy(
                        battery = refreshBatteryPowerDetails(context, existingBattery),
                    )
                }

                if (pollMemory) {
                    current = current.copy(memory = readMemoryInfo(context))
                }

                if (pollStorage && tick % 20 == 0) {
                    val (internal, external) = readStorageInfo(context)
                    current = current.copy(storage = internal, externalStorage = external)
                }

                if (pollNetwork) {
                    val rx = readTrafficBytes(rx = true)
                    val tx = readTrafficBytes(rx = false)
                    val elapsedSec = ((nowMs - prevTimeMs) / 1000.0).coerceAtLeast(0.5)
                    val rxRate = if (tick == 0 || rx < 0L || prevRx < 0L) {
                        0L
                    } else {
                        ((rx - prevRx).coerceAtLeast(0L) / elapsedSec).toLong()
                    }
                    val txRate = if (tick == 0 || tx < 0L || prevTx < 0L) {
                        0L
                    } else {
                        ((tx - prevTx).coerceAtLeast(0L) / elapsedSec).toLong()
                    }
                    prevRx = rx
                    prevTx = tx
                    prevTimeMs = nowMs
                    current = current.copy(
                        network = NetworkInfo(
                            transport = readNetworkTransport(context),
                            rxBytesPerSec = rxRate,
                            txBytesPerSec = txRate,
                            totalRxBytes = rx.coerceAtLeast(0L),
                            totalTxBytes = tx.coerceAtLeast(0L),
                        ),
                    )
                }

                if (pollThermal) {
                    val shouldPollHeadroom = tick == 0 || (nowMs - lastHeadroomPollMs) >= 15_000L
                    if (shouldPollHeadroom) {
                        readThermalHeadroom(context)?.let { cachedHeadroom = it }
                        lastHeadroomPollMs = nowMs
                    }
                    current = current.copy(
                        thermal = readThermalInfo(context, cachedHeadroom),
                    )
                }

                if (pollSystem) {
                    current = current.copy(
                        system = readSystemDeviceInfo(context),
                    )
                }

                state.value = current
                tick++
                delay(intervalMs)
            }
        }
    }

    return state
}

internal fun normalizeCurrentMa(rawCurrent: Int): Int? {
    if (rawCurrent == Int.MIN_VALUE || rawCurrent == 0) return null
    // Android's BATTERY_PROPERTY_CURRENT_NOW is documented in microamperes (µA),
    // though a few OEMs report milliamperes (mA).
    return if (abs(rawCurrent) > 10_000) {
        (rawCurrent / 1000f).roundToInt()
    } else {
        rawCurrent
    }
}

internal fun calculatePowerWatts(currentMa: Int?, voltageMv: Int?): Float? {
    if (currentMa == null || voltageMv == null || voltageMv <= 0) return null
    val watts = abs(currentMa).toFloat() * voltageMv.toFloat() / 1_000_000f
    return watts.takeIf { it >= 0.05f }
}

internal fun formatTemperatureValue(celsius: Float, imperial: Boolean): String {
    return if (imperial) {
        "${(celsius * 9f / 5f + 32f).roundToInt()}°F"
    } else {
        "${celsius.roundToInt()}°C"
    }
}

internal fun formatSpeed(bytesPerSec: Long, compact: Boolean = false): String {
    val bps = bytesPerSec.coerceAtLeast(0L)
    return when {
        bps < 1_024L -> if (compact) "${bps}B/s" else "$bps B/s"
        bps < 1_024L * 1_024L -> {
            val kb = bps / 1_024.0
            if (kb >= 100) {
                if (compact) "${kb.roundToInt()}K/s" else "${kb.roundToInt()} KB/s"
            } else {
                String.format(Locale.getDefault(), if (compact) "%.0fK/s" else "%.1f KB/s", kb)
            }
        }
        bps < 1_024L * 1_024L * 1_024L -> {
            val mb = bps / (1_024.0 * 1_024.0)
            String.format(Locale.getDefault(), if (compact) "%.1fM/s" else "%.1f MB/s", mb)
        }
        else -> {
            val gb = bps / (1_024.0 * 1_024.0 * 1_024.0)
            String.format(Locale.getDefault(), if (compact) "%.1fG/s" else "%.2f GB/s", gb)
        }
    }
}

internal fun formatDurationShort(millis: Long): String {
    val totalMinutes = (millis.coerceAtLeast(0L) / 60_000L)
    if (totalMinutes < 1L) return "<1m"
    val days = totalMinutes / (24L * 60L)
    val hours = (totalMinutes % (24L * 60L)) / 60L
    val minutes = totalMinutes % 60L
    return when {
        days > 0L -> if (hours > 0L) "${days}d ${hours}h" else "${days}d"
        hours > 0L -> if (minutes > 0L) "${hours}h ${minutes}m" else "${hours}h"
        else -> "${minutes}m"
    }
}

private fun Intent.toBatteryInfo(context: Context, includePowerDetails: Boolean): BatteryInfo? {
    val level = getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    if (level < 0 || scale <= 0) return null
    val status = getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val full = status == BatteryManager.BATTERY_STATUS_FULL
    val charging = full || status == BatteryManager.BATTERY_STATUS_CHARGING
    val plugged = getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
    val pluggedType = when {
        plugged and BatteryManager.BATTERY_PLUGGED_AC != 0 -> PluggedType.Ac
        plugged and BatteryManager.BATTERY_PLUGGED_USB != 0 -> PluggedType.Usb
        plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS != 0 -> PluggedType.Wireless
        else -> PluggedType.None
    }
    val temperature = getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
        .takeIf { it != Int.MIN_VALUE && it != 0 }
        ?.let { it / 10f }
    val voltageMv = getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
        .takeIf { it > 0 }
    val batteryManager = context.getSystemService<BatteryManager>()
    val fullIn = if (charging && !full && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        batteryManager?.computeChargeTimeRemaining()?.takeIf { it > 0 }
    } else null
    val currentMa = if (includePowerDetails) {
        batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            ?.let(::normalizeCurrentMa)
    } else null
    val powerWatts = calculatePowerWatts(currentMa, voltageMv)
    val powerSave = context.getSystemService<PowerManager>()?.isPowerSaveMode == true

    return BatteryInfo(
        level = (level * 100f / scale).roundToInt(),
        charging = charging,
        full = full,
        pluggedType = pluggedType,
        temperatureC = temperature,
        voltageMv = voltageMv,
        currentMa = currentMa,
        powerWatts = powerWatts,
        fullInMillis = fullIn,
        powerSaveMode = powerSave,
    )
}

private fun refreshBatteryPowerDetails(context: Context, existing: BatteryInfo): BatteryInfo {
    val batteryManager = context.getSystemService<BatteryManager>()
    val currentMa = batteryManager
        ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        ?.let(::normalizeCurrentMa)
        ?: existing.currentMa
    val fullIn = if (existing.charging && !existing.full && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        batteryManager?.computeChargeTimeRemaining()?.takeIf { it > 0 }
    } else null
    val powerSave = context.getSystemService<PowerManager>()?.isPowerSaveMode == true
    return existing.copy(
        currentMa = currentMa,
        powerWatts = calculatePowerWatts(currentMa, existing.voltageMv),
        fullInMillis = fullIn,
        powerSaveMode = powerSave,
    )
}

private fun readMemoryInfo(context: Context): UsageInfo? {
    val activityManager = context.getSystemService<ActivityManager>() ?: return null
    val info = ActivityManager.MemoryInfo()
    activityManager.getMemoryInfo(info)
    return UsageInfo(
        used = (info.totalMem - info.availMem).coerceAtLeast(0L),
        total = info.totalMem,
        lowMemory = info.lowMemory,
    )
}

private suspend fun readStorageInfo(context: Context): Pair<UsageInfo?, UsageInfo?> =
    withContext(Dispatchers.IO) {
        val internal = try {
            val stat = StatFs(Environment.getDataDirectory().path)
            UsageInfo(
                used = (stat.totalBytes - stat.availableBytes).coerceAtLeast(0L),
                total = stat.totalBytes,
            )
        } catch (_: IllegalArgumentException) {
            null
        }

        val external = try {
            val dirs = context.getExternalFilesDirs(null)
            val removableDir = dirs.drop(1).firstOrNull { dir ->
                dir != null &&
                    Environment.getExternalStorageState(dir) == Environment.MEDIA_MOUNTED &&
                    Environment.isExternalStorageRemovable(dir)
            }
            removableDir?.let { dir ->
                val stat = StatFs(dir.path)
                if (stat.totalBytes > 0L) {
                    UsageInfo(
                        used = (stat.totalBytes - stat.availableBytes).coerceAtLeast(0L),
                        total = stat.totalBytes,
                    )
                } else null
            }
        } catch (_: Exception) {
            null
        }

        internal to external
    }

private fun readTrafficBytes(rx: Boolean): Long {
    val value = if (rx) TrafficStats.getTotalRxBytes() else TrafficStats.getTotalTxBytes()
    return if (value == TrafficStats.UNSUPPORTED.toLong()) -1L else value
}

private fun readNetworkTransport(context: Context): NetworkTransport {
    val cm = context.getSystemService<ConnectivityManager>() ?: return NetworkTransport.Offline
    val caps = cm.getNetworkCapabilities(cm.activeNetwork ?: return NetworkTransport.Offline)
        ?: return NetworkTransport.Offline
    return when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkTransport.Wifi
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkTransport.Cellular
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkTransport.Ethernet
        caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> NetworkTransport.Vpn
        else -> NetworkTransport.Offline
    }
}

private fun readThermalHeadroom(context: Context): Float? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
    val pm = context.getSystemService<PowerManager>() ?: return null
    return try {
        val value = pm.getThermalHeadroom(10)
        if (value.isNaN() || value < 0f) null else value
    } catch (_: Exception) {
        null
    }
}

private fun readThermalInfo(context: Context, cachedHeadroom: Float?): ThermalInfo? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
    val pm = context.getSystemService<PowerManager>() ?: return null
    val level = when (pm.currentThermalStatus) {
        PowerManager.THERMAL_STATUS_NONE -> ThermalLevel.Normal
        PowerManager.THERMAL_STATUS_LIGHT -> ThermalLevel.Light
        PowerManager.THERMAL_STATUS_MODERATE -> ThermalLevel.Moderate
        PowerManager.THERMAL_STATUS_SEVERE -> ThermalLevel.Severe
        PowerManager.THERMAL_STATUS_CRITICAL -> ThermalLevel.Critical
        PowerManager.THERMAL_STATUS_EMERGENCY,
        PowerManager.THERMAL_STATUS_SHUTDOWN -> ThermalLevel.Emergency
        else -> ThermalLevel.Normal
    }
    return ThermalInfo(level = level, headroom = cachedHeadroom)
}

private fun readSystemDeviceInfo(context: Context): SystemDeviceInfo {
    val refreshRate = try {
        val display = context.getSystemService<DisplayManager>()
            ?.getDisplay(Display.DEFAULT_DISPLAY)
        display?.refreshRate?.roundToInt()?.takeIf { it > 0 }
    } catch (_: Exception) {
        null
    }
    return SystemDeviceInfo(
        uptimeElapsedMs = SystemClock.elapsedRealtime(),
        awakeMs = SystemClock.uptimeMillis(),
        cpuCores = Runtime.getRuntime().availableProcessors(),
        refreshRateHz = refreshRate,
    )
}

fun openBatterySettings(context: Context) {
    val launched = context.tryStartActivity(
        Intent(Intent.ACTION_POWER_USAGE_SUMMARY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
    if (!launched) {
        context.tryStartActivity(
            Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

fun openStorageSettings(context: Context) {
    val launched = context.tryStartActivity(
        Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
    if (!launched) {
        context.tryStartActivity(
            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

fun openMemorySettings(context: Context) {
    val launched = context.tryStartActivity(
        Intent(Settings.ACTION_APPLICATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
    if (!launched) {
        context.tryStartActivity(
            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

fun openNetworkSettings(context: Context, transport: NetworkTransport? = null) {
    val primaryAction = when (transport) {
        NetworkTransport.Wifi -> Settings.ACTION_WIFI_SETTINGS
        else -> Settings.ACTION_WIRELESS_SETTINGS
    }
    val launched = context.tryStartActivity(
        Intent(primaryAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
    if (!launched) {
        context.tryStartActivity(
            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

fun openDeviceInfoSettings(context: Context) {
    val launched = context.tryStartActivity(
        Intent(Settings.ACTION_DEVICE_INFO_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
    if (!launched) {
        context.tryStartActivity(
            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
