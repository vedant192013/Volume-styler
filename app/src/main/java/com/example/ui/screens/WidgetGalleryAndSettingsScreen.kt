package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppColorPreset
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.VolumeStreamType
import com.example.data.model.VolumeThemeConfig
import com.example.data.model.WidgetConfig
import com.example.data.model.WidgetSizeOption
import com.example.data.model.WidgetStyleType
import com.example.ui.components.LabeledPercentSlider
import com.example.ui.viewmodel.MainViewModel
import com.example.widgets.CompactVolumeWidgetProvider
import com.example.widgets.CustomRgbWidgetProvider
import com.example.widgets.IosGlassWidgetProvider
import com.example.widgets.Material3VolumeWidgetProvider
import com.example.widgets.MediaControlWidgetProvider
import com.example.widgets.MinimalVolumeWidgetProvider
import com.example.widgets.NothingDotWidgetProvider
import com.example.widgets.PixelVolumeWidgetProvider
import com.example.widgets.RgbNeonWidgetProvider
import com.example.widgets.SamsungOneUiWidgetProvider
import com.example.widgets.VolumeWidgetRenderer
import kotlinx.coroutines.launch

private val widgetAccentSwatches = listOf("#00E5FF", "#7C4DFF", "#3B82F6", "#22C55E", "#EC4899", "#FACC15", "#FF2A2A", "#FFFFFF")
private val widgetBgSwatches = listOf("#141824", "#090D16", "#1E293B", "#0C0C0E", "#1E1B2E", "#000000")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetGalleryScreen(
    mainViewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val configs by mainViewModel.widgetConfigs.collectAsStateWithLifecycle()
    val volumeSnapshot by mainViewModel.volumeSnapshot.collectAsStateWithLifecycle()
    var editingStyle by remember { mutableStateOf<WidgetStyleType?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Home Screen Widgets")
                        Text("10 interactive Android volume widgets", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(WidgetStyleType.entries, key = { it.id }) { style ->
                val cfg = configs[style] ?: WidgetConfig(styleType = style)
                val bg = VolumeThemeConfig.parseColor(cfg.bgHex, Color(0xFF141824)).copy(alpha = cfg.opacityPercent / 100f)
                val accent = VolumeThemeConfig.parseColor(cfg.accentHex, Color(0xFF00E5FF))

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(style.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(style.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = cfg.sizeOption.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Interactive preview of the widget
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = bg,
                            border = if (style.hasRgbBorder) {
                                BorderStroke(
                                    2.dp,
                                    Brush.linearGradient(listOf(Color(0xFF00E5FF), accent, Color(0xFFEC4899)))
                                )
                            } else {
                                BorderStroke(1.dp, accent.copy(alpha = 0.25f))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Surface(shape = CircleShape, color = accent.copy(alpha = 0.22f)) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.padding(8.dp).size(18.dp)
                                        )
                                    }
                                    Column {
                                        val mediaInfo = volumeSnapshot.getStream(VolumeStreamType.MEDIA)
                                        Text(
                                            text = "MEDIA ${mediaInfo.percentage}%",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Opacity ${cfg.opacityPercent}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    val mediaFraction = volumeSnapshot.getStream(VolumeStreamType.MEDIA).fraction
                                    IconButton(onClick = {
                                        val next = (mediaFraction - 0.1f).coerceAtLeast(0f)
                                        mainViewModel.setStreamFraction(VolumeStreamType.MEDIA, next)
                                    }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Volume down", tint = Color.White)
                                    }
                                    IconButton(onClick = { mainViewModel.toggleMute(VolumeStreamType.MEDIA) }) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeMute, contentDescription = "Mute", tint = accent)
                                    }
                                    IconButton(onClick = {
                                        val next = (mediaFraction + 0.1f).coerceAtMost(1f)
                                        mainViewModel.setStreamFraction(VolumeStreamType.MEDIA, next)
                                    }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Volume up", tint = Color.White)
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { editingStyle = style },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Customize")
                            }
                            Button(
                                onClick = {
                                    val mgr = AppWidgetManager.getInstance(context)
                                    val providerClass = widgetProviderClassFor(style)
                                    val component = ComponentName(context, providerClass)
                                    if (mgr.isRequestPinAppWidgetSupported) {
                                        val requested = mgr.requestPinAppWidget(component, null, null)
                                        if (requested) {
                                            mainViewModel.showBanner("Pin prompt sent for ${style.title}")
                                        } else {
                                            mainViewModel.showBanner("Add ${style.title} from your launcher's Widgets tray.")
                                        }
                                    } else {
                                        mainViewModel.showBanner("Long-press your Home Screen -> Widgets -> VOLUME OS to add ${style.title}.")
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Widget")
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingStyle != null) {
        val style = editingStyle!!
        var tempConfig by remember(style) { mutableStateOf(configs[style] ?: WidgetConfig(styleType = style)) }
        AlertDialog(
            onDismissRequest = { editingStyle = null },
            title = { Text("Customize ${style.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Widget Size", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(WidgetSizeOption.entries) { sz ->
                            FilterChip(
                                selected = tempConfig.sizeOption == sz,
                                onClick = { tempConfig = tempConfig.copy(sizeOption = sz) },
                                label = { Text(sz.label) }
                            )
                        }
                    }
                    LabeledPercentSlider(
                        label = "Widget Opacity",
                        value = tempConfig.opacityPercent,
                        onValueChange = { tempConfig = tempConfig.copy(opacityPercent = it.coerceIn(15, 100)) },
                        valueRange = 15..100
                    )
                    Text("Accent Color", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(widgetAccentSwatches) { hex ->
                            val c = VolumeThemeConfig.parseColor(hex, Color.Cyan)
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        width = if (tempConfig.accentHex == hex) 3.dp else 1.dp,
                                        color = if (tempConfig.accentHex == hex) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.25f),
                                        shape = CircleShape
                                    )
                                    .clickable { tempConfig = tempConfig.copy(accentHex = hex) }
                            )
                        }
                    }
                    Text("Background Color", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(widgetBgSwatches) { hex ->
                            val c = VolumeThemeConfig.parseColor(hex, Color.Black)
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        width = if (tempConfig.bgHex == hex) 3.dp else 1.dp,
                                        color = if (tempConfig.bgHex == hex) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.25f),
                                        shape = CircleShape
                                    )
                                    .clickable { tempConfig = tempConfig.copy(bgHex = hex) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    mainViewModel.saveWidgetConfig(tempConfig)
                    VolumeWidgetRenderer.refreshAllWidgets(context)
                    editingStyle = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingStyle = null }) { Text("Cancel") }
            }
        )
    }
}

private fun widgetProviderClassFor(style: WidgetStyleType): Class<*> = when (style) {
    WidgetStyleType.MINIMAL -> MinimalVolumeWidgetProvider::class.java
    WidgetStyleType.MATERIAL_3 -> Material3VolumeWidgetProvider::class.java
    WidgetStyleType.IOS_GLASS -> IosGlassWidgetProvider::class.java
    WidgetStyleType.RGB_NEON -> RgbNeonWidgetProvider::class.java
    WidgetStyleType.NOTHING_DOT -> NothingDotWidgetProvider::class.java
    WidgetStyleType.SAMSUNG_ONE_UI -> SamsungOneUiWidgetProvider::class.java
    WidgetStyleType.PIXEL_VOLUME -> PixelVolumeWidgetProvider::class.java
    WidgetStyleType.COMPACT -> CompactVolumeWidgetProvider::class.java
    WidgetStyleType.MEDIA_CONTROL -> MediaControlWidgetProvider::class.java
    WidgetStyleType.CUSTOM_RGB -> CustomRgbWidgetProvider::class.java
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenPermissions: () -> Unit,
    onRunPermissionWizard: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()
    val allThemes by mainViewModel.allBuiltInThemesResolved.collectAsStateWithLifecycle()

    var showDefaultThemePicker by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = mainViewModel.exportFullBackupJson()
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) }
                    mainViewModel.showBanner("VOLUME OS backup saved")
                } catch (_: Exception) {
                    mainViewModel.showBanner("Could not save backup file")
                }
            }
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText().orEmpty()
                mainViewModel.restoreBackupJson(json)
            } catch (_: Exception) {
                mainViewModel.showBanner("Unable to read backup file")
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Volume Overlay & Behavior", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        SettingSwitchRow(
                            title = "Custom Volume Overlay",
                            subtitle = "Show styled overlay panel when volume changes or trigger is tapped",
                            checked = settings.customOverlayEnabled,
                            onCheckedChange = { enabled ->
                                val ok = mainViewModel.toggleCustomOverlay(enabled)
                                if (!ok) onOpenPermissions()
                            }
                        )
                        SettingSwitchRow(
                            title = "Optional Floating Edge Button",
                            subtitle = "Off by default — leave off to trigger only with phone volume buttons",
                            checked = settings.showFloatingTrigger,
                            onCheckedChange = { v -> mainViewModel.updateSettings { it.copy(showFloatingTrigger = v) } }
                        )
                        SettingSwitchRow(
                            title = "Restore Overlay on Device Boot",
                            subtitle = "Automatically restore overlay preferences after reboot",
                            checked = settings.startOnBoot,
                            onCheckedChange = { v -> mainViewModel.updateSettings { it.copy(startOnBoot = v) } }
                        )
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Panel Auto-Hide Duration", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text("${settings.panelDurationSeconds}s", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = settings.panelDurationSeconds.toFloat(),
                                onValueChange = { s ->
                                    mainViewModel.updateSettings { it.copy(panelDurationSeconds = s.toInt().coerceIn(2, 12)) }
                                },
                                valueRange = 2f..12f
                            )
                        }
                        FilledTonalButton(
                            onClick = { mainViewModel.triggerOverlayPopupNow() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Test Live Overlay Panel Now")
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Feedback & Motion", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        SettingSwitchRow(
                            title = "Haptic Feedback",
                            subtitle = "Tactile ticks while scrubbing volume sliders",
                            checked = settings.hapticFeedbackEnabled,
                            onCheckedChange = { v -> mainViewModel.updateSettings { it.copy(hapticFeedbackEnabled = v) } }
                        )
                        SettingSwitchRow(
                            title = "Spring & RGB Animations",
                            subtitle = "Enable fluid motion and animated RGB edge glow",
                            checked = settings.animationsEnabled,
                            onCheckedChange = { v -> mainViewModel.updateSettings { it.copy(animationsEnabled = v) } }
                        )
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppThemeAndColorSection(
                            settings = settings,
                            onUpdateSettings = { transform -> mainViewModel.updateSettings(transform) }
                        )
                        val defaultThemeName = allThemes.firstOrNull { it.id == settings.defaultThemeId }?.name ?: "Android 17 Concept"
                        OutlinedButton(
                            onClick = { showDefaultThemePicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Default Startup Volume Style: $defaultThemeName")
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Permissions & Compatibility", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = onOpenPermissions, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Universal Permission Center")
                        }
                        OutlinedButton(onClick = onRunPermissionWizard, modifier = Modifier.fillMaxWidth()) {
                            Text("Re-run Guided Permission Wizard")
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Backup, Restore & Privacy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        SettingSwitchRow(
                            title = "Privacy First (Opt-out of Diagnostics)",
                            subtitle = "No Accessibility snooping, no broad storage permissions",
                            checked = settings.analyticsOptOut,
                            onCheckedChange = { v -> mainViewModel.updateSettings { it.copy(analyticsOptOut = v) } }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { exportBackupLauncher.launch("volume_os_backup.json") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Export Backup")
                            }
                            OutlinedButton(
                                onClick = { restoreBackupLauncher.launch(arrayOf("application/json", "text/plain")) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Restore")
                            }
                        }
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset All Settings to Defaults")
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).clickable(onClick = onOpenAbout)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("App Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("VOLUME OS v1.0 • Privacy & Play Policy", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showDefaultThemePicker) {
        AlertDialog(
            onDismissRequest = { showDefaultThemePicker = false },
            title = { Text("Select Default Startup Theme") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(allThemes, key = { it.id }) { t ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (t.id == settings.defaultThemeId) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                                mainViewModel.updateSettings { it.copy(defaultThemeId = t.id) }
                                mainViewModel.applyTheme(t, false)
                                showDefaultThemePicker = false
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(t.name, fontWeight = FontWeight.Medium)
                                if (t.id == settings.defaultThemeId) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDefaultThemePicker = false }) { Text("Close") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Everything to Defaults?") },
            text = { Text("This clears per-theme opacity/color overrides and resets app settings to factory defaults.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        mainViewModel.resetAllDefaults()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Information") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("VOLUME OS", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Your Volume. Your Style. Your Control.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text("Package: com.vedu.volumeos • Version 1.0 • Target SDK 36 (Android 16)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Built with Jetpack Compose, Material 3 Expressive, real Android AudioManager controls, 36+ OS-inspired & concept volume themes, 4-side RGB Edge Lighting, 10 home screen widgets, universal OEM permission diagnostics, and Firebase Cloud sync.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Privacy & Play Policy Commitment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("• Privacy-first optional volume key listener — intercepts only Volume Up/Down keys (never reads screen content).", style = MaterialTheme.typography.bodySmall)
                        Text("• Zero broad storage permissions — uses Android Photo Picker & Storage Access Framework.", style = MaterialTheme.typography.bodySmall)
                        Text("• Zero-trust Firebase security rules — your private library & email stay isolated under your UID.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun AppThemeAndColorSection(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit
) {
    var showCustomColorDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text("App Theme & Color", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        Text("Theme Mode", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AppThemeMode.entries) { mode ->
                FilterChip(
                    selected = settings.appThemeMode == mode,
                    onClick = { onUpdateSettings { it.copy(appThemeMode = mode) } },
                    label = { Text(mode.label) }
                )
            }
        }

        Text("App Accent Palette", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(AppColorPreset.entries) { preset ->
                val primary = VolumeThemeConfig.parseColor(preset.primaryHex, Color.Cyan)
                val secondary = VolumeThemeConfig.parseColor(preset.secondaryHex, Color.Magenta)
                val selected = !settings.useDynamicColors &&
                    settings.customAppColorHex.isNullOrBlank() &&
                    settings.appColorPreset == preset

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onUpdateSettings {
                                it.copy(
                                    appColorPreset = preset,
                                    customAppColorHex = null,
                                    useDynamicColors = false
                                )
                            }
                        }
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(primary, secondary)))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.onBackground else Color.White.copy(alpha = 0.2f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "${preset.label} selected",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            item {
                val customSelected = !settings.useDynamicColors && !settings.customAppColorHex.isNullOrBlank()
                val customColor = settings.customAppColorHex
                    ?.let { VolumeThemeConfig.parseColor(it, MaterialTheme.colorScheme.primary) }
                    ?: MaterialTheme.colorScheme.primary
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showCustomColorDialog = true }
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (customSelected) Brush.linearGradient(listOf(customColor, customColor.copy(alpha = 0.7f)))
                                else Brush.linearGradient(listOf(Color(0xFF22D3EE), Color(0xFFA855F7), Color(0xFFF43F5E)))
                            )
                            .border(
                                width = if (customSelected) 3.dp else 1.dp,
                                color = if (customSelected) MaterialTheme.colorScheme.onBackground else Color.White.copy(alpha = 0.25f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Colorize,
                            contentDescription = "Pick Custom App Color",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "Custom",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (customSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (customSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            SettingSwitchRow(
                title = "Material You Dynamic Color",
                subtitle = "Adapt app accents to your Android wallpaper palette",
                checked = settings.useDynamicColors,
                onCheckedChange = { v -> onUpdateSettings { it.copy(useDynamicColors = v) } }
            )
        }
    }

    if (showCustomColorDialog) {
        CustomAppColorPickerDialog(
            initialHex = settings.customAppColorHex ?: settings.appColorPreset.primaryHex,
            onDismiss = { showCustomColorDialog = false },
            onConfirmHex = { hex ->
                onUpdateSettings {
                    it.copy(
                        customAppColorHex = hex,
                        useDynamicColors = false
                    )
                }
                showCustomColorDialog = false
            }
        )
    }
}

@Composable
fun AppThemeAndColorDialog(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("App Theme & Color") },
        text = {
            AppThemeAndColorSection(
                settings = settings,
                onUpdateSettings = onUpdateSettings
            )
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun CustomAppColorPickerDialog(
    initialHex: String,
    onDismiss: () -> Unit,
    onConfirmHex: (String) -> Unit
) {
    val startColor = remember(initialHex) { VolumeThemeConfig.parseColor(initialHex, Color(0xFF22D3EE)) }
    val startHsv = remember(startColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(startColor.toArgb(), it) }
    }
    var hue by remember { mutableFloatStateOf(startHsv[0]) }
    var saturation by remember { mutableFloatStateOf(startHsv[1].coerceIn(0.35f, 1f)) }
    var brightness by remember { mutableFloatStateOf(startHsv[2].coerceIn(0.55f, 1f)) }

    val previewColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, brightness)))
    val previewHex = String.format(java.util.Locale.US, "#%06X", 0xFFFFFF and previewColor.toArgb())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom App Accent Color") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(previewColor)
                            .border(2.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                    )
                    Column {
                        Text("Selected Accent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(previewHex, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Column {
                    Text("Hue (${hue.toInt()}°)", style = MaterialTheme.typography.labelSmall)
                    Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)
                }
                Column {
                    Text("Vibrance (${(saturation * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                    Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0.25f..1f)
                }
                Column {
                    Text("Brightness (${(brightness * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                    Slider(value = brightness, onValueChange = { brightness = it }, valueRange = 0.45f..1f)
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirmHex(previewHex) }) {
                Text("Apply Color")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
