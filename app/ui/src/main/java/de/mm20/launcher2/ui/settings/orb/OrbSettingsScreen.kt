package de.mm20.launcher2.ui.settings.orb

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.BoxWithConstraints
import android.Manifest
import android.app.role.RoleManager
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.mm20.launcher2.applications.AppRepository
import kotlinx.coroutines.flow.map
import androidx.core.content.ContextCompat
import de.mm20.launcher2.orb.MediaRingAction
import de.mm20.launcher2.orb.MediaRingLayout
import de.mm20.launcher2.orb.MediaRingSlot
import de.mm20.launcher2.orb.MediaSkipOptions
import de.mm20.launcher2.orb.OrbFill
import de.mm20.launcher2.permissions.PermissionGroup
import de.mm20.launcher2.permissions.PermissionsManager
import de.mm20.launcher2.preferences.OrbThemePreset
import de.mm20.launcher2.preferences.ui.UiSettings
import de.mm20.launcher2.ui.settings.appearance.OrbThemePickerRow
import androidx.appcompat.app.AppCompatActivity
import android.content.ContextWrapper
import de.mm20.launcher2.orb.OrbShape
import de.mm20.launcher2.orb.pie.PieActionType
import de.mm20.launcher2.orb.pie.PieItem
import de.mm20.launcher2.orb.pie.PieRepository
import de.mm20.launcher2.ui.R
import de.mm20.launcher2.ui.launcher.orb.appPieId
import de.mm20.launcher2.ui.launcher.orb.folderId
import de.mm20.launcher2.ui.launcher.orb.BrushStrokeBuffers
import de.mm20.launcher2.ui.launcher.orb.drawBrushStroke
import de.mm20.launcher2.ui.launcher.orb.orbBodyPath
import de.mm20.launcher2.voice.AiProvider
import de.mm20.launcher2.voice.VoiceSettings
import de.mm20.launcher2.voice.WakeWordListener
import androidx.compose.material3.LinearProgressIndicator
import org.koin.compose.koinInject

/**
 * Orb's own settings: cloud voice configuration and the radial menu editor.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrbSettingsScreen(
    onBack: () -> Unit,
) {
    val voiceSettings: VoiceSettings = koinInject()
    val pieRepository: PieRepository = koinInject()
    val appRepository: AppRepository = koinInject()
    val uiSettings: UiSettings = koinInject()
    val orbThemePreset by uiSettings.orbThemePreset.collectAsState(initial = OrbThemePreset.Default)
    val context = LocalContext.current
    var isDefaultAssistant by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                (context.getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_ASSISTANT) == true)
        )
    }
    val assistantRoleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            isDefaultAssistant = context.getSystemService(RoleManager::class.java)
                ?.isRoleHeld(RoleManager.ROLE_ASSISTANT) == true
        }
    }

    var showVoiceCommands by remember { mutableStateOf(false) }
    if (showVoiceCommands) VoiceCommandsDialog(onDismiss = { showVoiceCommands = false })

    val wakeWordListener: WakeWordListener = koinInject()
    val wakeModel by wakeWordListener.modelState.collectAsState()
    var wakeEnabled by remember { mutableStateOf(voiceSettings.wakeWordEnabled) }
    var wakePhrase by remember { mutableStateOf(voiceSettings.wakePhrase) }

    var cloudEnabled by remember { mutableStateOf(voiceSettings.cloudEnabled) }
    var provider by remember { mutableStateOf(voiceSettings.provider) }
    var providerExpanded by remember { mutableStateOf(false) }
    var endpoint by remember { mutableStateOf(voiceSettings.endpoint) }
    var model by remember { mutableStateOf(voiceSettings.model) }
    var apiKey by remember { mutableStateOf(voiceSettings.apiKey) }

    var pieItems by remember { mutableStateOf(pieRepository.items()) }
    var showAppPicker by remember { mutableStateOf(false) }
    var orbShape by remember { mutableStateOf(pieRepository.orbShape()) }
    var orbFill by remember { mutableStateOf(pieRepository.orbFill()) }

    var mediaRingEnabled by remember { mutableStateOf(pieRepository.mediaRingEnabled()) }
    var mediaCoverArt by remember { mutableStateOf(pieRepository.mediaCoverArt()) }
    var mediaSlots by remember { mutableStateOf(pieRepository.mediaRing()) }
    var mediaArc by remember { mutableStateOf(pieRepository.mediaArc()) }
    var mediaLayout by remember { mutableStateOf(pieRepository.mediaRingLayout()) }
    var rewindSeconds by remember { mutableStateOf(pieRepository.mediaRewindSeconds()) }
    var forwardSeconds by remember { mutableStateOf(pieRepository.mediaForwardSeconds()) }
    var audioGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionsManager: PermissionsManager = koinInject()
    val hasMediaAccess by remember {
        permissionsManager.hasPermission(PermissionGroup.Notifications)
    }.collectAsState(initial = true)
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { audioGranted = it }

    fun persist(items: List<PieItem>) {
        pieItems = items
        pieRepository.save(items)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.preference_screen_orb)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.arrow_back_24px), contentDescription = "Back")
                    }
                },
            )
        },
    ) { insets ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { SectionTitle("Voice") }
            item {
                OutlinedCard(onClick = { showVoiceCommands = true }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Voice commands", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.size(4.dp))
                        Text(
                            "What you can say, plus call and timeout settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                OutlinedCard {
                    Column(Modifier.padding(16.dp)) {
                        Text("Default assistant", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.size(4.dp))
                        Text(
                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                                "Android's assistant app role requires Android 10 or later."
                            } else if (isDefaultAssistant) {
                                "Orb is your default assistant. Use your device's assistant gesture to open it."
                            } else {
                                "Let Android open Orb from your device's assistant gesture."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !isDefaultAssistant) {
                            Spacer(Modifier.size(12.dp))
                            Button(onClick = {
                                val roleManager = context.getSystemService(RoleManager::class.java)
                                if (roleManager?.isRoleAvailable(RoleManager.ROLE_ASSISTANT) == true) {
                                    assistantRoleLauncher.launch(
                                        roleManager.createRequestRoleIntent(RoleManager.ROLE_ASSISTANT)
                                    )
                                }
                            }) {
                                Text("Set Orb as assistant")
                            }
                        }
                    }
                }
            }
            item {
                OutlinedCard {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Wake word", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Say \"$wakePhrase\" while the home screen is showing to start the assistant. Listening happens on this phone only.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = wakeEnabled,
                                onCheckedChange = {
                                    wakeEnabled = it
                                    voiceSettings.wakeWordEnabled = it
                                    if (it && wakeModel !is WakeWordListener.ModelState.Ready) {
                                        wakeWordListener.downloadModel()
                                    }
                                },
                            )
                        }
                        if (wakeEnabled) {
                            Spacer(Modifier.size(12.dp))
                            OutlinedTextField(
                                value = wakePhrase,
                                onValueChange = {
                                    wakePhrase = it
                                    voiceSettings.wakePhrase = it
                                },
                                label = { Text("Wake phrase") },
                                supportingText = {
                                    Text("Use everyday words. The offline model may not know made-up names.")
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.size(8.dp))
                            when (val m = wakeModel) {
                                WakeWordListener.ModelState.Ready -> Text(
                                    "Speech model installed.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )

                                is WakeWordListener.ModelState.Downloading -> Column {
                                    Text(
                                        "Downloading the speech model… ${(m.progress * 100).toInt()}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.size(6.dp))
                                    LinearProgressIndicator(
                                        progress = { m.progress },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }

                                WakeWordListener.ModelState.Missing,
                                is WakeWordListener.ModelState.Failed -> Column {
                                    Text(
                                        if (m is WakeWordListener.ModelState.Failed) {
                                            "Download failed: ${m.message}"
                                        } else {
                                            "Needs a one-time 41 MB download of the offline speech model. It downloads by itself on Wi-Fi."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.size(8.dp))
                                    Button(onClick = { wakeWordListener.downloadModel() }) {
                                        Text(if (m is WakeWordListener.ModelState.Failed) "Retry download" else "Download now")
                                    }
                                }
                            }
                            if (!audioGranted) {
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    "Needs microphone access.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                Spacer(Modifier.size(8.dp))
                                Button(onClick = {
                                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }) {
                                    Text("Allow microphone")
                                }
                            }
                        }
                    }
                }
            }
            item {
                OutlinedCard {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Cloud commands", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Understand complex requests like \"meeting with Sam tomorrow at 3\".",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = cloudEnabled,
                                onCheckedChange = {
                                    cloudEnabled = it
                                    voiceSettings.cloudEnabled = it
                                },
                            )
                        }
                        if (cloudEnabled) {
                            Spacer(Modifier.size(12.dp))
                            ExposedDropdownMenuBox(
                                expanded = providerExpanded,
                                onExpandedChange = { providerExpanded = it },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                OutlinedTextField(
                                    value = AiProvider.fromName(provider).displayName,
                                    onValueChange = {},
                                    readOnly = true,
                                    singleLine = true,
                                    label = { Text("Provider") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = providerExpanded)
                                    },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                )
                                ExposedDropdownMenu(
                                    expanded = providerExpanded,
                                    onDismissRequest = { providerExpanded = false },
                                ) {
                                    AiProvider.entries.forEach { p ->
                                        DropdownMenuItem(
                                            text = { Text(p.displayName) },
                                            onClick = {
                                                provider = p.name
                                                voiceSettings.provider = p.name
                                                if (p.defaultEndpoint.isNotBlank()) {
                                                    endpoint = p.defaultEndpoint
                                                    voiceSettings.endpoint = p.defaultEndpoint
                                                }
                                                if (p.defaultModel.isNotBlank()) {
                                                    model = p.defaultModel
                                                    voiceSettings.model = p.defaultModel
                                                }
                                                providerExpanded = false
                                            },
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.size(8.dp))
                            OutlinedTextField(
                                value = endpoint,
                                onValueChange = {
                                    endpoint = it
                                    voiceSettings.endpoint = it
                                },
                                label = { Text("Endpoint") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.size(8.dp))
                            OutlinedTextField(
                                value = model,
                                onValueChange = {
                                    model = it
                                    voiceSettings.model = it
                                },
                                label = { Text("Model") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.size(8.dp))
                            OutlinedTextField(
                                value = apiKey,
                                onValueChange = {
                                    apiKey = it
                                    voiceSettings.apiKey = it
                                },
                                label = { Text("API key") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(
                                "On-device commands (open apps, call contacts, timers, alarms, flashlight, search) always work offline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item { SectionTitle(stringResource(R.string.preference_category_orb_themes)) }
            item {
                OutlinedCard {
                    Column(Modifier.padding(vertical = 16.dp)) {
                        Text(
                            text = stringResource(R.string.preference_orb_theme_summary),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        Spacer(Modifier.size(12.dp))
                        OrbThemePickerRow(
                            selected = orbThemePreset,
                            onSelect = { uiSettings.setOrbThemePreset(it) },
                            contentPadding = PaddingValues(horizontal = 16.dp),
                        )
                    }
                }
            }

            item { SectionTitle("Shape") }
            item {
                OutlinedCard {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Choose the orb's body shape.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.size(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                        ) {
                            OrbShape.entries.forEach { shape ->
                                ShapeOption(
                                    shape = shape,
                                    fill = orbFill,
                                    selected = shape == orbShape,
                                    onClick = {
                                        orbShape = shape
                                        pieRepository.saveOrbShape(shape)
                                    },
                                )
                            }
                        }
                        Spacer(Modifier.size(16.dp))
                        Text(
                            "Style",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.size(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OrbFill.entries.forEach { fill ->
                                FillOption(
                                    fill = fill,
                                    shape = orbShape,
                                    selected = fill == orbFill,
                                    onClick = {
                                        orbFill = fill
                                        pieRepository.saveOrbFill(fill)
                                    },
                                )
                            }
                        }
                    }
                }
            }

            item { SectionTitle("Music") }
            item {
                OutlinedCard {
                    Column(Modifier.padding(16.dp)) {
                        Text("Notification access", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (hasMediaAccess) {
                                "Granted. The orb can see what's playing for cover art, track info and controls."
                            } else {
                                "Needed for cover art, track info and the media controls ring."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (!hasMediaAccess) {
                            Spacer(Modifier.size(8.dp))
                            Button(onClick = {
                                var c: android.content.Context? = context
                                while (c is ContextWrapper && c !is AppCompatActivity) c = c.baseContext
                                (c as? AppCompatActivity)?.let {
                                    permissionsManager.requestPermission(it, PermissionGroup.Notifications)
                                }
                            }) { Text("Allow notification access") }
                        }
                        Spacer(Modifier.size(16.dp))
                        SwitchRow(
                            title = "Cover art",
                            subtitle = "The orb wears the playing track's artwork, rimmed in its colour.",
                            checked = mediaCoverArt,
                            onCheckedChange = {
                                mediaCoverArt = it
                                pieRepository.saveMediaCoverArt(it)
                            },
                        )
                        Spacer(Modifier.size(16.dp))
                        Text("Visualizer", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (audioGranted) {
                                "The orb's edge reacts to whatever is playing."
                            } else {
                                "Allow audio access so the orb's edge can follow the actual music. Without it, the edge pulses to a steady beat."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (!audioGranted) {
                            Spacer(Modifier.size(8.dp))
                            Button(onClick = {
                                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }) { Text("Allow audio access") }
                        }
                    }
                }
            }
            item {
                OutlinedCard {
                    Column(Modifier.padding(16.dp)) {
                        SwitchRow(
                            title = "Media controls",
                            subtitle = "While music plays, media controls appear around the pie. Drag out to one and release.",
                            checked = mediaRingEnabled,
                            onCheckedChange = {
                                mediaRingEnabled = it
                                pieRepository.saveMediaRingEnabled(it)
                            },
                        )
                        if (mediaRingEnabled) {
                            Spacer(Modifier.size(16.dp))
                            Text(
                                "Arrangement",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MediaRingLayout.entries.forEach { layout ->
                                    FilterChip(
                                        selected = mediaLayout == layout,
                                        onClick = {
                                            mediaLayout = layout
                                            pieRepository.saveMediaRingLayout(layout)
                                        },
                                        label = { Text(layout.label) },
                                    )
                                }
                            }
                            Text(
                                if (mediaLayout == MediaRingLayout.Arc) {
                                    "Controls sit side by side above the orb. Tap a position to choose its control; empty ones close the gap."
                                } else {
                                    "Each control sits at its own spot around the orb. Tap a position to choose its control."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.size(8.dp))
                            if (mediaLayout == MediaRingLayout.Arc) {
                                MediaArcEditor(
                                    actions = mediaArc,
                                    rewindSeconds = rewindSeconds,
                                    forwardSeconds = forwardSeconds,
                                    onChange = { index, action ->
                                        pieRepository.saveMediaArcSlot(index, action)
                                        mediaArc = pieRepository.mediaArc()
                                    },
                                )
                                TextButton(onClick = {
                                    pieRepository.resetMediaArc()
                                    mediaArc = pieRepository.mediaArc()
                                }) { Text("Reset arrangement") }
                            } else {
                                MediaRingEditor(
                                    slots = mediaSlots,
                                    rewindSeconds = rewindSeconds,
                                    forwardSeconds = forwardSeconds,
                                    onChange = { slot, action ->
                                        pieRepository.saveMediaRingSlot(slot, action)
                                        mediaSlots = pieRepository.mediaRing()
                                    },
                                )
                                TextButton(onClick = {
                                    pieRepository.resetMediaRing()
                                    mediaSlots = pieRepository.mediaRing()
                                }) { Text("Reset arrangement") }
                            }
                            Spacer(Modifier.size(8.dp))
                            SkipChooser(
                                title = "Skip back",
                                value = rewindSeconds,
                                onChange = {
                                    rewindSeconds = it
                                    pieRepository.saveMediaRewindSeconds(it)
                                },
                            )
                            Spacer(Modifier.size(8.dp))
                            SkipChooser(
                                title = "Skip forward",
                                value = forwardSeconds,
                                onChange = {
                                    forwardSeconds = it
                                    pieRepository.saveMediaForwardSeconds(it)
                                },
                            )
                        }
                    }
                }
            }

            item { SectionTitle("Pie menu") }
            items(pieItems, key = { it.id }) { item ->
                val index = pieItems.indexOf(item)
                OutlinedCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        TextButton(
                            enabled = index > 0,
                            onClick = {
                                val list = pieItems.toMutableList()
                                val moved = list.removeAt(index)
                                list.add(index - 1, moved)
                                persist(list)
                            },
                        ) { Text("Up") }
                        TextButton(
                            enabled = index < pieItems.lastIndex,
                            onClick = {
                                val list = pieItems.toMutableList()
                                val moved = list.removeAt(index)
                                list.add(index + 1, moved)
                                persist(list)
                            },
                        ) { Text("Down") }
                        TextButton(onClick = {
                            persist(pieItems.toMutableList().also { it.removeAt(index) })
                        }) { Text("Remove") }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AddActionButton(
                        existing = pieItems,
                        onAdd = { persist(pieItems + it) },
                    )
                    Button(onClick = { showAppPicker = true }) { Text("Add app") }
                    TextButton(onClick = {
                        persist(PieRepository.defaults())
                    }) { Text("Reset") }
                }
            }
            item { Spacer(Modifier.size(24.dp)) }
        }
    }

    if (showAppPicker) {
        AppPickerDialog(
            appRepository = appRepository,
            onDismiss = { showAppPicker = false },
            onPick = { packageName, className, label ->
                persist(
                    pieItems + PieItem.App(
                        id = appPieId(packageName, className),
                        label = label,
                    )
                )
                showAppPicker = false
            },
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/** The eight ring positions laid out around a mock orb, each opening a picker for its control. */
@Composable
private fun MediaRingEditor(
    slots: Map<MediaRingSlot, MediaRingAction>,
    rewindSeconds: Int,
    forwardSeconds: Int,
    onChange: (MediaRingSlot, MediaRingAction) -> Unit,
) {
    val grid = listOf(
        listOf(MediaRingSlot.TopLeft, MediaRingSlot.Top, MediaRingSlot.TopRight),
        listOf(MediaRingSlot.Left, null, MediaRingSlot.Right),
        listOf(MediaRingSlot.BottomLeft, MediaRingSlot.Bottom, MediaRingSlot.BottomRight),
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        for (row in grid) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                for (slot in row) {
                    Box(Modifier.weight(1f).height(64.dp), contentAlignment = Alignment.Center) {
                        if (slot == null) {
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            )
                        } else {
                            SlotCell(
                                title = slot.label,
                                action = slots.getValue(slot),
                                rewindSeconds = rewindSeconds,
                                forwardSeconds = forwardSeconds,
                                onPick = { onChange(slot, it) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotCell(
    title: String,
    action: MediaRingAction,
    rewindSeconds: Int,
    forwardSeconds: Int,
    onPick: (MediaRingAction) -> Unit,
    compact: Boolean = false,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp),
) {
    var expanded by remember { mutableStateOf(false) }
    fun name(a: MediaRingAction) = when (a) {
        MediaRingAction.Rewind -> "Back ${rewindSeconds}s"
        MediaRingAction.Forward -> "Forward ${forwardSeconds}s"
        else -> a.label
    }
    val empty = action == MediaRingAction.None
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .background(
                if (empty) MaterialTheme.colorScheme.surfaceContainerLow
                else MaterialTheme.colorScheme.secondaryContainer
            )
            .clickable { expanded = true }
            .padding(6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (empty) "—" else if (compact) shortName(action, rewindSeconds, forwardSeconds) else name(action),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = if (empty) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSecondaryContainer,
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
            MediaRingAction.entries.forEach { a ->
                DropdownMenuItem(
                    text = { Text(name(a)) },
                    onClick = {
                        onPick(a)
                        expanded = false
                    },
                )
            }
        }
    }
}

/** The arc positions drawn as they appear: side by side on an arc above a small orb. */
@Composable
private fun MediaArcEditor(
    actions: List<MediaRingAction>,
    rewindSeconds: Int,
    forwardSeconds: Int,
    onChange: (Int, MediaRingAction) -> Unit,
) {
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(200.dp),
    ) {
        val cell = 52.dp
        val orb = 64.dp
        val w = maxWidth
        val cx = w / 2
        val cy = maxHeight - orb / 2
        val radius = minOf(w / 2 - cell / 2, maxHeight - orb / 2 - cell / 2)
        Box(
            Modifier
                .offset(x = cx - orb / 2, y = cy - orb / 2)
                .size(orb)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        val n = actions.size
        val span = 150f
        actions.forEachIndexed { i, action ->
            val deg = -90f - span / 2 + span * i / (n - 1).coerceAtLeast(1)
            val rad = Math.toRadians(deg.toDouble())
            val x = cx + radius * kotlin.math.cos(rad).toFloat() - cell / 2
            val y = cy + radius * kotlin.math.sin(rad).toFloat() - cell / 2
            Box(Modifier.offset(x = x, y = y).size(cell)) {
                SlotCell(
                    title = "Position ${i + 1} from the left",
                    action = action,
                    rewindSeconds = rewindSeconds,
                    forwardSeconds = forwardSeconds,
                    onPick = { onChange(i, it) },
                    compact = true,
                    shape = CircleShape,
                )
            }
        }
    }
}

private fun shortName(a: MediaRingAction, rewindSeconds: Int, forwardSeconds: Int) = when (a) {
    MediaRingAction.None -> "—"
    MediaRingAction.OpenApp -> "Open"
    MediaRingAction.PlayPause -> "Play"
    MediaRingAction.Previous -> "Prev"
    MediaRingAction.Next -> "Next"
    MediaRingAction.Rewind -> "−${rewindSeconds}s"
    MediaRingAction.Forward -> "+${forwardSeconds}s"
    MediaRingAction.Aod -> "AOD"
}

@Composable
private fun SkipChooser(title: String, value: Int, onChange: (Int) -> Unit) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState()),
    ) {
        MediaSkipOptions.forEach { seconds ->
            FilterChip(
                selected = seconds == value,
                onClick = { onChange(seconds) },
                label = { Text("${seconds}s") },
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun ShapeOption(
    shape: OrbShape,
    fill: OrbFill,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center,
        ) {
            val brushBuffers = remember { BrushStrokeBuffers(sampleCount = 64) }
            Canvas(Modifier.size(34.dp)) {
                val r = size.minDimension / 2f
                val path = orbBodyPath(shape, Offset.Zero, r)
                val bounds = path.getBounds()
                val offset = Offset(
                    center.x - (bounds.left + bounds.width / 2f),
                    center.y - (bounds.top + bounds.height / 2f),
                )
                path.translate(offset)
                if (fill == OrbFill.Outline) {
                    drawBrushStroke(path, color = tint, baseWidth = r * 0.24f, buffers = brushBuffers)
                } else {
                    drawPath(path, color = tint)
                }
            }
        }
        Text(
            text = shape.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FillOption(
    fill: OrbFill,
    shape: OrbShape,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center,
        ) {
            val brushBuffers = remember { BrushStrokeBuffers(sampleCount = 64) }
            Canvas(Modifier.size(34.dp)) {
                val r = size.minDimension / 2f
                val path = orbBodyPath(shape, Offset.Zero, r)
                val bounds = path.getBounds()
                val offset = Offset(
                    center.x - (bounds.left + bounds.width / 2f),
                    center.y - (bounds.top + bounds.height / 2f),
                )
                path.translate(offset)
                if (fill == OrbFill.Outline) {
                    drawBrushStroke(path, color = tint, baseWidth = r * 0.24f, buffers = brushBuffers)
                } else {
                    drawPath(path, color = tint)
                }
            }
        }
        Text(
            text = fill.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AddActionButton(
    existing: List<PieItem>,
    onAdd: (PieItem) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val used = existing.filterIsInstance<PieItem.Action>().map { it.type }.toSet()
    val available = PieActionType.entries.filter { it !in used }

    Box {
        Button(onClick = { expanded = true }) { Text("Add action") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("App folder") },
                onClick = {
                    onAdd(PieItem.Folder(folderId(), "Folder"))
                    expanded = false
                },
            )
            if (available.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("All actions added") },
                    onClick = { expanded = false },
                )
            } else {
                available.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type.name) },
                        onClick = {
                            onAdd(PieItem.Action(type.name.lowercase(), type, type.name))
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppPickerDialog(
    appRepository: AppRepository,
    onDismiss: () -> Unit,
    onPick: (packageName: String, className: String, label: String) -> Unit,
) {
    val apps by remember { appRepository.findMany().map { it.toList() } }
        .collectAsState(emptyList())
    var query by remember { mutableStateOf("") }

    val filtered = remember(apps, query) {
        val all = apps.sortedBy { it.label.lowercase() }
        if (query.isBlank()) all.take(40)
        else all.filter { it.label.contains(query, ignoreCase = true) }.take(40)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        title = { Text("Add an app") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search apps") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.size(8.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(filtered, key = { appPieId(it.componentName.packageName, it.componentName.className) }) { app ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPick(
                                        app.componentName.packageName,
                                        app.componentName.className,
                                        app.label,
                                    )
                                }
                                .padding(vertical = 10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = app.label.take(1).uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        },
    )
}
