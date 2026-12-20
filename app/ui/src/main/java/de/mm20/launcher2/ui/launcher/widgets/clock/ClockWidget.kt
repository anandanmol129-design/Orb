package de.mm20.launcher2.ui.launcher.widgets.clock

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.mm20.launcher2.preferences.BatteryStatusVisibility
import de.mm20.launcher2.preferences.ClockWidgetColors
import de.mm20.launcher2.preferences.ClockWidgetStyle
import de.mm20.launcher2.preferences.ui.ClockWidgetSettings
import de.mm20.launcher2.preferences.ui.ClockWidgetStats
import de.mm20.launcher2.ui.R
import de.mm20.launcher2.ui.base.LocalTime
import de.mm20.launcher2.ui.component.Banner
import de.mm20.launcher2.ui.component.DismissableBottomSheet
import de.mm20.launcher2.ui.component.preferences.SwitchPreference
import de.mm20.launcher2.ui.component.preferences.ListPreference
import de.mm20.launcher2.ui.launcher.widgets.clock.clocks.AnalogClock
import de.mm20.launcher2.ui.launcher.widgets.clock.clocks.BinaryClock
import de.mm20.launcher2.ui.launcher.widgets.clock.clocks.CustomClock
import de.mm20.launcher2.ui.launcher.widgets.clock.clocks.DigitalClock1
import de.mm20.launcher2.ui.launcher.widgets.clock.clocks.DigitalClock2
import de.mm20.launcher2.ui.launcher.widgets.clock.clocks.OrbitClock
import de.mm20.launcher2.ui.launcher.widgets.clock.clocks.FlipClock
import de.mm20.launcher2.ui.launcher.widgets.clock.clocks.ParticleClock
import de.mm20.launcher2.ui.launcher.widgets.clock.clocks.SunArcClock
import de.mm20.launcher2.ui.launcher.widgets.clock.clocks.SegmentClock
import de.mm20.launcher2.ui.launcher.widgets.clock.parts.DatePartProvider
import de.mm20.launcher2.ui.launcher.widgets.clock.parts.PartProvider
import de.mm20.launcher2.ui.launcher.wallpaper.depth.depthForeground
import de.mm20.launcher2.ui.launcher.wallpaper.depth.reportClockPlacement
import de.mm20.launcher2.ui.locals.LocalPreferDarkContentOverWallpaper
import de.mm20.launcher2.ui.locals.LocalTimeFormat
import de.mm20.launcher2.ui.theme.LocalOrbTheme
import de.mm20.launcher2.ui.settings.clockwidget.ClockWidgetSettingsScreenVM
import de.mm20.launcher2.ui.utils.isTwentyFourHours
import org.koin.compose.koinInject

@Composable
fun ClockWidget(
    modifier: Modifier = Modifier,
    editMode: Boolean = false,
    /** Only the clock itself, for the depth wallpaper editor: no depth overlay or dock. */
    preview: Boolean = false,
) {
    val viewModel: ClockWidgetVM = viewModel()
    val context = LocalContext.current
    val compact by viewModel.compactLayout.collectAsState()
    val clockStyle by viewModel.clockStyle.collectAsState()
    val color by viewModel.color.collectAsState()
    val size by viewModel.size.collectAsState()
    val time = LocalTime.current

    val orbTheme = LocalOrbTheme.current
    val effectiveClockStyle = orbTheme.clockStyleOverride ?: clockStyle

    val darkColors =
        color == ClockWidgetColors.Auto && LocalPreferDarkContentOverWallpaper.current || color == ClockWidgetColors.Dark

    val contentColor = orbTheme.clockColorOverride ?: if (darkColors) {
        Color(0, 0, 0, 180)
    } else {
        Color.White
    }

    LaunchedEffect(time) {
        viewModel.updateTime(time)
    }

    val partProvider by remember { viewModel.getActivePart(context) }.collectAsStateWithLifecycle(
        null
    )

    AnimatedContent(editMode, label = "ClockWidget") {
        if (it) {
            var configure by remember { mutableStateOf(false) }
            Column {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shadowElevation = 2.dp,
                    tonalElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(24.dp))
                        Text(
                            text = stringResource(id = R.string.preference_screen_clockwidget),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                        IconButton(onClick = {
                            configure = true
                        }) {
                            Icon(
                                painterResource(R.drawable.tune_24px),
                                contentDescription = stringResource(R.string.settings)
                            )
                        }
                    }
                }
                HorizontalDivider()
                ConfigureClockWidgetSheet(expanded = configure, onDismiss = { configure = false })
            }
        } else {
            Column(modifier = modifier) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (preview) Modifier
                            else Modifier.reportClockPlacement().depthForeground()
                        )
                        .padding(horizontal = if (compact == true) 0.dp else 24.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides contentColor
                    ) {
                        if (compact == false) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier.clickable(
                                        enabled = effectiveClockStyle !is ClockWidgetStyle.Empty,
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ) {
                                        viewModel.launchClockApp(context)
                                    }
                                ) {
                                    ClockFace(
                                        style = effectiveClockStyle,
                                        compact = false,
                                        darkColors = darkColors,
                                        width = size.first,
                                        height = size.second,
                                    )
                                }

                                PartWithWeather(
                                    modifier = Modifier.padding(bottom = 8.dp),
                                    compact = false,
                                    provider = partProvider,
                                    darkColors = darkColors,
                                )
                            }
                        }
                        if (compact == true) {
                            // The time matches the date's two rows: as tall and as wide.
                            var dateSize by remember { mutableStateOf<DpSize?>(null) }
                            val density = LocalDensity.current
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 8.dp, bottom = 16.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                PartWithWeather(
                                    modifier = Modifier.weight(1f),
                                    compact = true,
                                    provider = partProvider,
                                    darkColors = darkColors,
                                    onZoneSize = {
                                        // The date is a text button: drop its 12dp × 8dp padding
                                        // so the time matches the text itself.
                                        dateSize = with(density) {
                                            DpSize(
                                                (it.width.toDp() - 24.dp).coerceAtLeast(48.dp),
                                                (it.height.toDp() - 16.dp).coerceAtLeast(24.dp),
                                            )
                                        }
                                    },
                                )
                                if (effectiveClockStyle !is ClockWidgetStyle.Empty) {
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 16.dp)
                                            .padding(top = 8.dp)
                                            .height(dateSize?.height ?: 56.dp)
                                            .width(2.dp)
                                            .background(
                                                LocalContentColor.current
                                            ),
                                    )
                                }
                                Box(
                                    modifier = Modifier.padding(top = 8.dp).clickable(
                                        enabled = effectiveClockStyle !is ClockWidgetStyle.Empty,
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ) {
                                        viewModel.launchClockApp(context)
                                    }
                                ) {
                                    ClockFace(
                                        style = effectiveClockStyle,
                                        compact = true,
                                        darkColors = darkColors,
                                        width = size.first,
                                        height = size.second,
                                        compactBox = dateSize,
                                    )
                                }
                            }
                        }
                    }
                }
                val dockProvider by viewModel.dockProvider.collectAsState()
                if (dockProvider != null && !preview) {
                    // The dock belongs at the bottom of the screen, above the search bar,
                    // not right under the clock.
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        dockProvider?.Component(false)
                    }
                }
            }
        }
    }
}

/**
 * Only the home-screen clock face, forced to light content over pure black for AOD mode.
 * No date, weather, click handler, or dock.
 */
@Composable
fun AodClock(modifier: Modifier = Modifier) {
    val viewModel: ClockWidgetVM = viewModel()
    val compact by viewModel.compactLayout.collectAsState()
    val clockStyle by viewModel.clockStyle.collectAsState()
    val size by viewModel.size.collectAsState()
    val time = LocalTime.current

    LaunchedEffect(time) {
        viewModel.updateTime(time)
    }

    val effectiveBaseStyle = LocalOrbTheme.current.clockStyleOverride ?: clockStyle
    val effectiveStyle = if (effectiveBaseStyle is ClockWidgetStyle.Empty) {
        ClockWidgetStyle.Digital1()
    } else {
        effectiveBaseStyle
    }
    val isCompact = if (effectiveBaseStyle is ClockWidgetStyle.Empty) true else (compact == true)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            ClockFace(
                style = effectiveStyle,
                compact = isCompact,
                darkColors = false,
                width = size.first,
                height = size.second,
            )
        }
    }
}

/**
 * @param darkColors: use dark content color / suited for light backgrounds
 */
@Composable
fun Clock(
    style: ClockWidgetStyle?,
    compact: Boolean,
    darkColors: Boolean = false
) {
    val time = LocalTime.current
    val timeFormat = LocalTimeFormat.current
    val context = LocalContext.current
    val clockSettings: ClockWidgetSettings = koinInject()
    val showSeconds by clockSettings.showSeconds.collectAsState(initial = false)
    val monospaced by clockSettings.monospaced.collectAsState(initial = false)
    val useThemeColor by clockSettings.useThemeColor.collectAsState(initial = false)


    val isTwentyFourHours = timeFormat.isTwentyFourHours(context)

    when (style) {
        is ClockWidgetStyle.Digital1 -> DigitalClock1(
            time = time,
            compact = compact,
            showSeconds = showSeconds,
            twentyFourHours = isTwentyFourHours,
            monospaced = monospaced,
            useThemeColor = useThemeColor,
            darkColors = darkColors,
            style = style,
        )

        is ClockWidgetStyle.Digital2 -> DigitalClock2(
            time = time,
            compact = compact,
            showSeconds = showSeconds,
            twentyFourHours = isTwentyFourHours,
            monospaced = monospaced,
            useThemeColor = useThemeColor,
            darkColors = darkColors,
        )

        is ClockWidgetStyle.Binary -> BinaryClock(
            time = time,
            compact = compact,
            showSeconds = showSeconds,
            twentyFourHours = isTwentyFourHours,
            useThemeColor = useThemeColor,
            darkColors = darkColors,
        )

        is ClockWidgetStyle.Analog -> AnalogClock(
            time,
            compact,
            showSeconds,
            useThemeColor,
            darkColors,
            style
        )

        is ClockWidgetStyle.Orbit -> OrbitClock(
            time = time,
            compact = compact,
            showSeconds = showSeconds,
            twentyFourHours = isTwentyFourHours,
            monospaced = monospaced,
            useThemeColor = useThemeColor,
            darkColors = darkColors,
        )

        is ClockWidgetStyle.Segment -> SegmentClock(
            time = time,
            compact = compact,
            showSeconds = showSeconds,
            twentyFourHours = isTwentyFourHours,
            useThemeColor = useThemeColor,
            darkColors = darkColors,
        )

        is ClockWidgetStyle.Flip -> FlipClock(
            time = time,
            compact = compact,
            showSeconds = showSeconds,
            twentyFourHours = isTwentyFourHours,
            useThemeColor = useThemeColor,
            darkColors = darkColors,
        )

        is ClockWidgetStyle.Particles -> ParticleClock(
            time = time,
            compact = compact,
            showSeconds = showSeconds,
            twentyFourHours = isTwentyFourHours,
            useThemeColor = useThemeColor,
            darkColors = darkColors,
        )

        is ClockWidgetStyle.SunArc -> SunArcClock(
            time = time,
            compact = compact,
            showSeconds = showSeconds,
            twentyFourHours = isTwentyFourHours,
            useThemeColor = useThemeColor,
            darkColors = darkColors,
        )

        is ClockWidgetStyle.Custom -> CustomClock(style, compact, useThemeColor, darkColors)
        is ClockWidgetStyle.Empty -> {}
        else -> {}
    }
}

/**
 * The dynamic zone with the current weather and optional system resource stats.
 * Automatically places a single item beside the date when space allows, or flows multiple items
 * neatly underneath the date/calendar line.
 */
@Composable
private fun PartWithWeather(
    modifier: Modifier,
    compact: Boolean,
    provider: PartProvider?,
    darkColors: Boolean,
    onZoneSize: (IntSize) -> Unit = {},
) {
    val clockSettings: ClockWidgetSettings = koinInject()
    val showWeather by clockSettings.showWeather.collectAsState(initial = true)
    val stats by clockSettings.stats.collectAsState(initial = ClockWidgetStats())
    var showWeatherPopup by remember { mutableStateOf(false) }

    val weather: (@Composable () -> Unit)? = if (showWeather) {
        {
            ClockWeather(
                compact = compact,
                darkColors = darkColors,
                onClick = { showWeatherPopup = true },
            )
        }
    } else null

    val isDateOrEmpty = provider == null || provider is DatePartProvider
    val placeStatsBesideDate = shouldPlaceStatsBesideDate(
        compact = compact,
        showWeather = showWeather,
        enabledStatCount = stats.enabledCount,
        isDatePart = isDateOrEmpty,
    )

    if (!compact && isDateOrEmpty) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (provider != null) DynamicZone(compact = false, provider = provider)
                weather?.invoke()
                if (placeStatsBesideDate) {
                    ClockStats(
                        stats = stats,
                        compact = false,
                    )
                }
            }
            if (stats.anyEnabled && !placeStatsBesideDate) {
                ClockStats(
                    stats = stats,
                    compact = false,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    } else if (!compact) {
        Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
            weather?.invoke()
            DynamicZone(compact = false, provider = provider)
            if (stats.anyEnabled) {
                ClockStats(
                    stats = stats,
                    compact = false,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    } else {
        Column(modifier = modifier) {
            if (provider != null) DynamicZone(
                modifier = Modifier.onSizeChanged(onZoneSize),
                compact = true,
                provider = provider,
            )
            // Lines up with the date button's text.
            if (stats.anyEnabled) {
                ClockStats(
                    stats = stats,
                    compact = true,
                    modifier = Modifier.padding(start = 12.dp, top = 2.dp),
                    leadingContent = weather,
                )
            } else if (weather != null) {
                Box(modifier = Modifier.padding(start = 12.dp)) { weather() }
            }
        }
    }

    if (showWeatherPopup) {
        WeatherWidgetPopupDialog(
            onDismiss = { showWeatherPopup = false },
        )
    }
}

@Composable
fun DynamicZone(
    modifier: Modifier = Modifier,
    compact: Boolean,
    provider: PartProvider?,
) {
    Column(
        modifier = modifier
    ) {
        provider?.Component(compact)
    }
}

@Composable
fun ConfigureClockWidgetSheet(
    expanded: Boolean,
    onDismiss: () -> Unit,
) {
    DismissableBottomSheet(expanded = expanded, onDismissRequest = onDismiss) {
        val viewModel: ClockWidgetSettingsScreenVM = viewModel()
        val compact by viewModel.compact.collectAsState()
        val color by viewModel.color.collectAsState()
        val style by viewModel.clockStyle.collectAsState()
        val showSeconds by viewModel.showSeconds.collectAsState()
        val monospaced by viewModel.monospaced.collectAsState()
        val useAccentColor by viewModel.useThemeColor.collectAsState()
        val parts by viewModel.parts.collectAsState()
        val smartspacer by viewModel.useSmartspacer.collectAsState()
        val clockSize by viewModel.size.collectAsState()
        val showWeather by viewModel.showWeather.collectAsState()

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .padding(16.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
            ) {
                ToggleButton(
                    modifier = Modifier.weight(1f),
                    checked = compact == false,
                    onCheckedChange = {
                        if (it) viewModel.setCompact(false)
                    },
                    shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                ) {
                    Icon(
                        painterResource(if (compact == false) R.drawable.check_20px else R.drawable.splitscreen_top_20px),
                        null,
                        modifier = Modifier
                            .padding(end = ToggleButtonDefaults.IconSpacing)
                            .size(ToggleButtonDefaults.IconSize)
                    )
                    Text(text = stringResource(R.string.preference_clockwidget_layout_vertical))
                }
                ToggleButton(
                    modifier = Modifier.weight(1f),
                    checked = compact == true,
                    onCheckedChange = {
                        if (it) viewModel.setCompact(true)
                    },
                    shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                ) {
                    Icon(
                        painterResource(if (compact == true) R.drawable.check_20px else R.drawable.splitscreen_right_20px),
                        null,
                        modifier = Modifier
                            .padding(end = ToggleButtonDefaults.IconSpacing)
                            .size(ToggleButtonDefaults.IconSize)
                    )
                    Text(text = stringResource(R.string.preference_clockwidget_layout_horizontal))
                }
            }

            val availableStyles by viewModel.availableClockStyles.collectAsState()

            if (color != null && compact != null && availableStyles.isNotEmpty()) {
                WatchFaceSelector(
                    styles = availableStyles,
                    compact = compact!!,
                    colors = color!!,
                    themeColors = useAccentColor,
                    selected = style,
                    onSelect = {
                        viewModel.setClockStyle(it)
                    },
                    clockWidth = clockSize.first,
                    clockHeight = clockSize.second,
                    onResize = { w, h -> viewModel.setSize(w, h) },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
            ) {
                ToggleButton(
                    modifier = Modifier.weight(1f),
                    checked = color == ClockWidgetColors.Auto,
                    onCheckedChange = {
                        if (it) viewModel.setColor(ClockWidgetColors.Auto)
                    },
                    shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                ) {
                    Icon(
                        painterResource(R.drawable.auto_awesome_24dp),
                        contentDescription = null,
                    )
                }
                ToggleButton(
                    modifier = Modifier.weight(1f),
                    checked = color == ClockWidgetColors.Dark,
                    onCheckedChange = {
                        if (it) viewModel.setColor(ClockWidgetColors.Dark)
                    },
                    shapes = ButtonGroupDefaults.connectedMiddleButtonShapes(),
                ) {
                    Icon(
                        painterResource(R.drawable.light_mode_24px),
                        contentDescription = null,
                    )
                }
                ToggleButton(
                    modifier = Modifier.weight(1f),
                    checked = color == ClockWidgetColors.Light,
                    onCheckedChange = {
                        if (it) viewModel.setColor(ClockWidgetColors.Light)
                    },
                    shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                ) {
                    Icon(
                        painterResource(R.drawable.dark_mode_24px),
                        contentDescription = null,
                    )
                }
            }
            OutlinedCard(
                modifier = Modifier.padding(top = 16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SwitchPreference(
                        title = stringResource(R.string.widget_use_theme_colors),
                        icon = R.drawable.palette_24px,
                        value = useAccentColor,
                        onValueChanged = {
                            viewModel.setUseThemeColor(it)
                        }
                    )
                    AnimatedVisibility(style !is ClockWidgetStyle.Custom && style !is ClockWidgetStyle.Empty) {
                        SwitchPreference(
                            title = stringResource(R.string.preference_clock_widget_show_weather),
                            summary = stringResource(R.string.preference_clock_widget_show_weather_summary),
                            icon = R.drawable.light_mode_24px,
                            value = showWeather,
                            onValueChanged = {
                                viewModel.setShowWeather(it)
                            }
                        )
                    }
                    AnimatedVisibility(compact == false && style !is ClockWidgetStyle.Custom) {
                        SwitchPreference(
                            title = stringResource(R.string.preference_clock_widget_show_seconds),
                            icon = R.drawable.timer_24px,
                            value = showSeconds,
                            onValueChanged = {
                                viewModel.setShowSeconds(it)
                            }
                        )
                    }
                    AnimatedVisibility(
                        style is ClockWidgetStyle.Digital1 ||
                                style is ClockWidgetStyle.Digital2 ||
                                style is ClockWidgetStyle.Orbit
                    ) {
                        SwitchPreference(
                            title = stringResource(R.string.preference_clock_widget_monospaced),
                            icon = R.drawable._123_24px,
                            value = monospaced,
                            onValueChanged = {
                                viewModel.setMonospaced(it)
                            }
                        )
                    }
                }
            }

            Text(
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
                text = stringResource(R.string.preference_clockwidget_dynamic_zone)
            )
            OutlinedCard(
                modifier = Modifier,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (smartspacer == true) {
                        Banner(
                            modifier = Modifier.padding(16.dp),
                            text = stringResource(R.string.preference_clockwidget_smartspacer),
                            icon = R.drawable.info_24px,
                            primaryAction = {
                                Button(
                                    onClick = {
                                        viewModel.disableSmartspacer()
                                    }
                                ) {
                                    Text(stringResource(R.string.turn_off))
                                }
                            }
                        )
                    }
                    if (smartspacer == false) {
                        SwitchPreference(
                            title = stringResource(R.string.preference_clockwidget_date_part),
                            summary = stringResource(R.string.preference_clockwidget_date_part_summary),
                            icon = R.drawable.today_24px,
                            value = parts?.date == true,
                            onValueChanged = {
                                viewModel.setDatePart(it)
                            }
                        )
                        SwitchPreference(
                            title = stringResource(R.string.preference_clockwidget_alarm_part),
                            summary = stringResource(R.string.preference_clockwidget_alarm_part_summary),
                            icon = R.drawable.alarm_24px,
                            value = parts?.alarm == true,
                            onValueChanged = {
                                viewModel.setAlarmPart(it)
                            }
                        )
                        ListPreference(
                            title = stringResource(R.string.preference_clockwidget_battery_part),
                            icon = R.drawable.battery_full_24px,
                            value = parts?.battery,
                            onValueChanged = {
                                    if (it != null) viewModel.setBatteryPart(it)
                            },
                            items = listOf(
                                stringResource(R.string.preference_clockwidget_battery_part_hide) to BatteryStatusVisibility.Hide,
                                stringResource(R.string.preference_clockwidget_battery_part_show) to BatteryStatusVisibility.Show,
                                stringResource(R.string.preference_clockwidget_battery_part_always_show) to BatteryStatusVisibility.Always
                            )
                        )
                    }
                }
            }
        }
    }
}
