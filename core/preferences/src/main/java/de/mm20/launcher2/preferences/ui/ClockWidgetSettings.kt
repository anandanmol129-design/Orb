package de.mm20.launcher2.preferences.ui

import de.mm20.launcher2.preferences.BatteryStatusVisibility
import de.mm20.launcher2.preferences.ClockWidgetColors
import de.mm20.launcher2.preferences.ClockWidgetStyle
import de.mm20.launcher2.preferences.ClockWidgetStyleEnum
import de.mm20.launcher2.preferences.LauncherDataStore
import de.mm20.launcher2.preferences.TimeFormat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

data class ClockWidgetParts(
    val date: Boolean,
    val music: Boolean = false,
    val battery: BatteryStatusVisibility = BatteryStatusVisibility.Hide,
    val alarm: Boolean = false,
)

data class ClockWidgetStats(
    val battery: Boolean = false,
    val memory: Boolean = false,
    val storage: Boolean = false,
    val network: Boolean = false,
    val thermal: Boolean = false,
    val uptime: Boolean = false,
) {
    val enabledCount: Int
        get() = (if (battery) 1 else 0) +
            (if (memory) 1 else 0) +
            (if (storage) 1 else 0) +
            (if (network) 1 else 0) +
            (if (thermal) 1 else 0) +
            (if (uptime) 1 else 0)

    val anyEnabled: Boolean get() = enabledCount > 0
}

class ClockWidgetSettings internal constructor(
    private val launcherDataStore: LauncherDataStore,
) {
    val compact
        get() = launcherDataStore.data.map { it.clockWidgetCompact }.distinctUntilChanged()

    fun setCompact(compact: Boolean) {
        launcherDataStore.update {
            it.copy(clockWidgetCompact = compact)
        }
    }

    val parts
        get() = launcherDataStore.data.map {
            ClockWidgetParts(
                date = it.clockWidgetDatePart,
                music = it.clockWidgetMusicPart,
                battery = it.clockWidgetBatteryPart,
                alarm = it.clockWidgetAlarmPart,
            )
        }.distinctUntilChanged()

    fun setDatePart(datePart: Boolean) {
        launcherDataStore.update {
            it.copy(clockWidgetDatePart = datePart)
        }
    }

    fun setMusicPart(musicPart: Boolean) {
        launcherDataStore.update {
            it.copy(clockWidgetMusicPart = musicPart)
        }
    }

    fun setBatteryPart(batteryPart: BatteryStatusVisibility) {
        launcherDataStore.update {
            it.copy(clockWidgetBatteryPart = batteryPart)
        }
    }

    fun setAlarmPart(alarmPart: Boolean) {
        launcherDataStore.update {
            it.copy(clockWidgetAlarmPart = alarmPart)
        }
    }

    val dock
        get() = launcherDataStore.data.map { it.homeScreenDock }.distinctUntilChanged()

    val clockStyle: Flow<ClockWidgetStyle>
        get() = launcherDataStore.data.map {
            when (it.clockWidgetStyle) {
                ClockWidgetStyleEnum.Digital1 -> it.clockWidgetDigital1
                ClockWidgetStyleEnum.Digital2 -> ClockWidgetStyle.Digital2
                ClockWidgetStyleEnum.Orbit -> ClockWidgetStyle.Orbit
                ClockWidgetStyleEnum.Analog -> it.clockWidgetAnalog
                ClockWidgetStyleEnum.Binary -> ClockWidgetStyle.Binary
                ClockWidgetStyleEnum.Segment -> ClockWidgetStyle.Segment
                ClockWidgetStyleEnum.Flip -> ClockWidgetStyle.Flip
                ClockWidgetStyleEnum.SunArc -> ClockWidgetStyle.SunArc
                ClockWidgetStyleEnum.Particles -> ClockWidgetStyle.Particles
                ClockWidgetStyleEnum.Liquid,
                ClockWidgetStyleEnum.Pendulum,
                ClockWidgetStyleEnum.Reactor,
                ClockWidgetStyleEnum.EclipseBloom,
                ClockWidgetStyleEnum.AuroraDrift,
                ClockWidgetStyleEnum.RetroRadar,
                ClockWidgetStyleEnum.LiquidChrome -> ClockWidgetStyle.Digital2
                ClockWidgetStyleEnum.Empty -> ClockWidgetStyle.Empty
                ClockWidgetStyleEnum.Custom -> it.clockWidgetCustom
            }
        }.distinctUntilChanged()

    val digital1: Flow<ClockWidgetStyle.Digital1>
        get() = launcherDataStore.data.map { it.clockWidgetDigital1 }.distinctUntilChanged()

    val analog: Flow<ClockWidgetStyle.Analog>
        get() = launcherDataStore.data.map { it.clockWidgetAnalog }.distinctUntilChanged()

    val custom: Flow<ClockWidgetStyle.Custom>
        get() = launcherDataStore.data.map { it.clockWidgetCustom }.distinctUntilChanged()

    fun setClockStyle(clockStyle: ClockWidgetStyle) {
        launcherDataStore.update {
            it.copy(
                clockWidgetStyle = clockStyle.enumValue,
                clockWidgetDigital1 = clockStyle as? ClockWidgetStyle.Digital1 ?: it.clockWidgetDigital1,
                clockWidgetAnalog = clockStyle as? ClockWidgetStyle.Analog ?: it.clockWidgetAnalog,
                clockWidgetCustom = clockStyle as? ClockWidgetStyle.Custom ?: it.clockWidgetCustom,
            )
        }
    }

    val color
        get() = launcherDataStore.data.map { it.clockWidgetColors }.distinctUntilChanged()

    fun setColor(color: ClockWidgetColors) {
        launcherDataStore.update {
            it.copy(clockWidgetColors = color)
        }
    }

    val showSeconds
        get() = launcherDataStore.data.map { it.clockWidgetShowSeconds }.distinctUntilChanged()

    fun setShowSeconds(enabled: Boolean) {
        launcherDataStore.update {
            it.copy(clockWidgetShowSeconds = enabled)
        }
    }

    val monospaced
        get() = launcherDataStore.data.map { it.clockWidgetMonospaced }.distinctUntilChanged()

    fun setMonospaced(enabled: Boolean) {
        launcherDataStore.update {
            it.copy(clockWidgetMonospaced = enabled)
        }
    }

    val useThemeColor
        get() = launcherDataStore.data.map { it.clockWidgetUseThemeColor }.distinctUntilChanged()

    fun setUseThemeColor(enabled: Boolean) {
        launcherDataStore.update {
            it.copy(clockWidgetUseThemeColor = enabled)
        }
    }

    /** (width, height) of the built-in clock in dp; null entries mean "automatic". */
    val size: Flow<Pair<Int?, Int?>>
        get() = launcherDataStore.data.map { it.clockWidgetWidth to it.clockWidgetHeight }
            .distinctUntilChanged()

    fun setSize(width: Int?, height: Int?) {
        launcherDataStore.update {
            it.copy(clockWidgetWidth = width, clockWidgetHeight = height)
        }
    }

    val showWeather
        get() = launcherDataStore.data.map { it.clockWidgetShowWeather }.distinctUntilChanged()

    fun setShowWeather(enabled: Boolean) {
        launcherDataStore.update {
            it.copy(clockWidgetShowWeather = enabled)
        }
    }

    val stats: Flow<ClockWidgetStats>
        get() = launcherDataStore.data.map {
            ClockWidgetStats(
                battery = it.clockWidgetStatBattery,
                memory = it.clockWidgetStatMemory,
                storage = it.clockWidgetStatStorage,
                network = it.clockWidgetStatNetwork,
                thermal = it.clockWidgetStatThermal,
                uptime = it.clockWidgetStatUptime,
            )
        }.distinctUntilChanged()

    fun setStatBattery(enabled: Boolean) {
        launcherDataStore.update { it.copy(clockWidgetStatBattery = enabled) }
    }

    fun setStatMemory(enabled: Boolean) {
        launcherDataStore.update { it.copy(clockWidgetStatMemory = enabled) }
    }

    fun setStatStorage(enabled: Boolean) {
        launcherDataStore.update { it.copy(clockWidgetStatStorage = enabled) }
    }

    fun setStatNetwork(enabled: Boolean) {
        launcherDataStore.update { it.copy(clockWidgetStatNetwork = enabled) }
    }

    fun setStatThermal(enabled: Boolean) {
        launcherDataStore.update { it.copy(clockWidgetStatThermal = enabled) }
    }

    fun setStatUptime(enabled: Boolean) {
        launcherDataStore.update { it.copy(clockWidgetStatUptime = enabled) }
    }

    val useSmartspacer
        get() = launcherDataStore.data.map { it.clockWidgetSmartspacer }.distinctUntilChanged()

    fun setUseSmartspacer(enabled: Boolean) {
        launcherDataStore.update {
            it.copy(clockWidgetSmartspacer = enabled)
        }
    }

}

internal val ClockWidgetStyle.enumValue
    get() = when (this) {
        is ClockWidgetStyle.Digital1 -> ClockWidgetStyleEnum.Digital1
        is ClockWidgetStyle.Digital2 -> ClockWidgetStyleEnum.Digital2
        is ClockWidgetStyle.Orbit -> ClockWidgetStyleEnum.Orbit
        is ClockWidgetStyle.Analog -> ClockWidgetStyleEnum.Analog
        is ClockWidgetStyle.Binary -> ClockWidgetStyleEnum.Binary
        is ClockWidgetStyle.Segment -> ClockWidgetStyleEnum.Segment
        is ClockWidgetStyle.Flip -> ClockWidgetStyleEnum.Flip
        is ClockWidgetStyle.SunArc -> ClockWidgetStyleEnum.SunArc
        is ClockWidgetStyle.Liquid -> ClockWidgetStyleEnum.Liquid
        is ClockWidgetStyle.Particles -> ClockWidgetStyleEnum.Particles
        is ClockWidgetStyle.Pendulum -> ClockWidgetStyleEnum.Pendulum
        is ClockWidgetStyle.Reactor -> ClockWidgetStyleEnum.Reactor
        is ClockWidgetStyle.EclipseBloom -> ClockWidgetStyleEnum.EclipseBloom
        is ClockWidgetStyle.AuroraDrift -> ClockWidgetStyleEnum.AuroraDrift
        is ClockWidgetStyle.RetroRadar -> ClockWidgetStyleEnum.RetroRadar
        is ClockWidgetStyle.LiquidChrome -> ClockWidgetStyleEnum.LiquidChrome
        is ClockWidgetStyle.Empty -> ClockWidgetStyleEnum.Empty
        is ClockWidgetStyle.Custom -> ClockWidgetStyleEnum.Custom
    }
