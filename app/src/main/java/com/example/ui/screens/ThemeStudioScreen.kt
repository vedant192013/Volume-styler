package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PanelOrientation
import com.example.data.model.PanelPosition
import com.example.data.model.PanelShape
import com.example.data.model.PanelSize
import com.example.data.model.RgbAnimationMode
import com.example.data.model.SliderShape
import com.example.data.model.ThemeAnimationStyle
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemeFolder
import com.example.data.model.ThemeFontStyle
import com.example.ui.components.AiSliderGeneratorTab
import com.example.ui.components.LabeledPercentSlider
import com.example.ui.components.VolumePanelPreview
import com.example.ui.viewmodel.AiSliderUiState
import com.example.ui.viewmodel.AiSliderViewModel
import com.example.ui.viewmodel.CloudViewModel
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStudioScreen(
    mainViewModel: MainViewModel,
    aiSliderViewModel: AiSliderViewModel,
    cloudViewModel: CloudViewModel?,
    onRequireSignIn: () -> Unit,
    onOpenLivePreview: () -> Unit,
    initialTab: Int = 0,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val draft by mainViewModel.studioDraft.collectAsStateWithLifecycle()
    val volumeSnapshot by mainViewModel.volumeSnapshot.collectAsStateWithLifecycle()
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()
    val aiState by aiSliderViewModel.uiState.collectAsStateWithLifecycle()

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    var lastLoadedAiId by remember { mutableStateOf<String?>(null) }
    var showPublishDialog by remember { mutableStateOf(false) }
    var showSaveAsDialog by remember { mutableStateOf(false) }
    var saveAsName by remember(draft.name) { mutableStateOf("${draft.name} Copy") }

    LaunchedEffect(aiState) {
        val success = aiState as? AiSliderUiState.Success
        if (success != null && success.theme.id != lastLoadedAiId) {
            lastLoadedAiId = success.theme.id
            mainViewModel.loadThemeIntoStudio(success.theme)
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText().orEmpty()
                mainViewModel.importThemeJson(content)
            } catch (_: Exception) {
                mainViewModel.showBanner("Unable to read selected theme file")
            }
        }
    }

    val tabs = listOf("AI Create", "Layout", "Opacity", "Sliders", "RGB Edge")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Theme Creator Studio", fontWeight = FontWeight.Bold)
                        Text(draft.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    TextButton(onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) }) {
                        Text("Import")
                    }
                    TextButton(onClick = { mainViewModel.resetStudioDraft() }) {
                        Text("Reset")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Live interactive preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.padding(14.dp)) {
                    VolumePanelPreview(
                        theme = draft,
                        volumeSnapshot = volumeSnapshot,
                        animationsEnabled = settings.animationsEnabled,
                        onStreamFractionChange = { s, f -> mainViewModel.setStreamFraction(s, f) },
                        onToggleMute = { s -> mainViewModel.toggleMute(s) },
                        onSelectRingerMode = { m -> mainViewModel.setRingerMode(m) }
                    )
                }
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 8.dp
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, maxLines = 1) },
                        modifier = Modifier.testTag("studio_tab_$idx")
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                when (selectedTab) {
                    0 -> {
                        item {
                            AiSliderGeneratorTab(
                                aiState = aiState,
                                onGenerate = { prompt, requirements, tags ->
                                    aiSliderViewModel.generateSlider(prompt, requirements, tags)
                                },
                                onClearError = { aiSliderViewModel.clearError() },
                                onApplyGenerated = { mainViewModel.applyTheme(draft, true) },
                                onSaveGenerated = {
                                    mainViewModel.saveStudioDraftLocally(asNewCopy = false)
                                    cloudViewModel?.savePersonalThemeToCloud(draft, ThemeFolder.SAVED)
                                },
                                onSwitchToCustomize = { selectedTab = 1 }
                            )
                        }
                    }
                    1 -> {
                        item {
                            OutlinedTextField(
                                value = draft.name,
                                onValueChange = { name -> mainViewModel.updateStudioDraft { it.copy(name = name.take(60)) } },
                                label = { Text("Theme Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("studio_theme_name")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = draft.description,
                                onValueChange = { desc -> mainViewModel.updateStudioDraft { it.copy(description = desc.take(300)) } },
                                label = { Text("Description") },
                                maxLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            Text("Panel Shape", style = MaterialTheme.typography.titleMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PanelShape.entries) { shape ->
                                    FilterChip(
                                        selected = draft.config.panelShape == shape,
                                        onClick = { mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(panelShape = shape)) } },
                                        label = { Text(shape.label) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Orientation & Size", style = MaterialTheme.typography.titleMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PanelOrientation.entries) { ori ->
                                    FilterChip(
                                        selected = draft.config.panelOrientation == ori,
                                        onClick = { mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(panelOrientation = ori)) } },
                                        label = { Text(ori.label) }
                                    )
                                }
                                items(PanelSize.entries) { sz ->
                                    FilterChip(
                                        selected = draft.config.panelSize == sz,
                                        onClick = { mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(panelSize = sz)) } },
                                        label = { Text(sz.label) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Panel Position", style = MaterialTheme.typography.titleMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PanelPosition.entries) { pos ->
                                    FilterChip(
                                        selected = draft.config.panelPosition == pos,
                                        onClick = { mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(panelPosition = pos)) } },
                                        label = { Text(pos.label) }
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        item {
                            val cfg = draft.config
                            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    LabeledPercentSlider("Background Opacity", cfg.backgroundOpacity, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(backgroundOpacity = v)) } })
                                    LabeledPercentSlider("Blur Intensity", cfg.blurIntensity, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(blurIntensity = v)) } })
                                    LabeledPercentSlider("Glass Transparency", cfg.glassTransparency, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(glassTransparency = v)) } })
                                    LabeledPercentSlider("Border Opacity", cfg.borderOpacity, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(borderOpacity = v)) } })
                                    LabeledPercentSlider("Border Thickness", cfg.borderThicknessDp, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(borderThicknessDp = v)) } }, 0..8, "dp")
                                    LabeledPercentSlider("Shadow Intensity", cfg.shadowIntensity, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(shadowIntensity = v)) } })
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Background Color", style = MaterialTheme.typography.labelMedium)
                            ColorSwatchRow(cfg.backgroundColorHex) { hex ->
                                mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(backgroundColorHex = hex, gradientStartHex = hex)) }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Gradient End Color", style = MaterialTheme.typography.labelMedium)
                            ColorSwatchRow(cfg.gradientEndHex) { hex ->
                                mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(gradientEndHex = hex, useGradient = true)) }
                            }
                        }
                    }
                    3 -> {
                        item {
                            val cfg = draft.config
                            LabeledPercentSlider("Slider Thickness", cfg.sliderThicknessDp, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(sliderThicknessDp = v)) } }, 10..52, "dp")
                            LabeledPercentSlider("Slider Fill Opacity", cfg.sliderFillOpacity, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(sliderFillOpacity = v)) } })
                            LabeledPercentSlider("Slider Track Opacity", cfg.sliderTrackOpacity, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(sliderTrackOpacity = v)) } })
                            LabeledPercentSlider("Icon Opacity", cfg.iconOpacity, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(iconOpacity = v)) } })
                            Text("Slider Shape", style = MaterialTheme.typography.titleMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(SliderShape.entries) { sh ->
                                    FilterChip(
                                        selected = cfg.sliderShape == sh,
                                        onClick = { mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(sliderShape = sh)) } },
                                        label = { Text(sh.label) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Slider Fill Color", style = MaterialTheme.typography.labelMedium)
                            ColorSwatchRow(cfg.sliderFillHex) { hex ->
                                mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(sliderFillHex = hex)) }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Font & Animation", style = MaterialTheme.typography.titleMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ThemeFontStyle.entries) { font ->
                                    FilterChip(
                                        selected = cfg.fontStyle == font,
                                        onClick = { mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(fontStyle = font)) } },
                                        label = { Text(font.label) }
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ThemeAnimationStyle.entries) { anim ->
                                    FilterChip(
                                        selected = cfg.animationStyle == anim,
                                        onClick = { mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(animationStyle = anim)) } },
                                        label = { Text(anim.label) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Haptic Feedback on Scrub", style = MaterialTheme.typography.bodyMedium)
                                Switch(
                                    checked = cfg.hapticEnabled,
                                    onCheckedChange = { h -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(hapticEnabled = h)) } }
                                )
                            }
                        }
                    }
                    4 -> {
                        item {
                            val cfg = draft.config
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Enable 4-Side RGB Edge Lighting", style = MaterialTheme.typography.titleMedium)
                                Switch(
                                    checked = cfg.rgbEnabled,
                                    onCheckedChange = { en -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(rgbEnabled = en)) } }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(RgbAnimationMode.entries) { mode ->
                                    FilterChip(
                                        selected = cfg.rgbMode == mode,
                                        onClick = { mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(rgbMode = mode, rgbEnabled = true)) } },
                                        label = { Text(mode.label) }
                                    )
                                }
                            }
                            LabeledPercentSlider("RGB Brightness", cfg.rgbBrightness, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(rgbBrightness = v)) } })
                            LabeledPercentSlider("RGB Glow Opacity", cfg.rgbGlowOpacity, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(rgbGlowOpacity = v)) } })
                            LabeledPercentSlider("RGB Speed", cfg.rgbSpeed, { v -> mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(rgbSpeed = v)) } }, 2..30, "x/10")
                            Text("Primary Neon Color", style = MaterialTheme.typography.labelMedium)
                            ColorSwatchRow(cfg.rgbPrimaryHex) { hex ->
                                mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(rgbPrimaryHex = hex)) }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Secondary Neon Color", style = MaterialTheme.typography.labelMedium)
                            ColorSwatchRow(cfg.rgbSecondaryHex) { hex ->
                                mainViewModel.updateStudioDraft { it.copy(config = it.config.copy(rgbSecondaryHex = hex)) }
                            }
                        }
                    }
                }
            }

            // Action Buttons Bar: Preview, Save, Save As, Apply, Export, Publish
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onOpenLivePreview, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Text("Preview", maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = {
                            mainViewModel.saveStudioDraftLocally(asNewCopy = false)
                            cloudViewModel?.savePersonalThemeToCloud(draft, ThemeFolder.SAVED)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save", maxLines = 1)
                    }
                    OutlinedButton(onClick = { showSaveAsDialog = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Text("Save As", maxLines = 1)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { mainViewModel.applyTheme(draft, true) },
                        modifier = Modifier.weight(1f).testTag("studio_apply_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Apply", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val json = mainViewModel.exportThemeJson(draft)
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "${draft.name}.volumeos.json")
                                    putExtra(Intent.EXTRA_TEXT, json)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Export VOLUME OS Theme"))
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Export", maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = {
                            if (cloudViewModel == null) {
                                onRequireSignIn()
                            } else {
                                showPublishDialog = true
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("studio_publish_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Publish", maxLines = 1)
                    }
                }
            }
        }
    }

    if (showSaveAsDialog) {
        AlertDialog(
            onDismissRequest = { showSaveAsDialog = false },
            title = { Text("Save Theme As") },
            text = {
                OutlinedTextField(
                    value = saveAsName,
                    onValueChange = { saveAsName = it.take(60) },
                    label = { Text("New Theme Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    mainViewModel.saveStudioDraftLocally(asNewCopy = true, customName = saveAsName)
                    showSaveAsDialog = false
                }) {
                    Text("Save Copy")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveAsDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showPublishDialog && cloudViewModel != null) {
        PublishThemeModal(
            initialName = draft.name,
            initialDesc = draft.description,
            initialCategory = draft.category,
            onDismiss = { showPublishDialog = false },
            onConfirmPublish = { name, desc, cat ->
                cloudViewModel.publishTheme(name, desc, cat, draft)
                showPublishDialog = false
            }
        )
    }
}

@Composable
fun PublishThemeModal(
    initialName: String,
    initialDesc: String,
    initialCategory: ThemeCategory,
    onDismiss: () -> Unit,
    onConfirmPublish: (String, String, ThemeCategory) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var description by remember { mutableStateOf(initialDesc) }
    var category by remember { mutableStateOf(initialCategory) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish to Community Store") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("Theme Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(300) },
                    label = { Text("Description") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Category", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ThemeCategory.entries) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                Text(
                    text = "Live preview snapshot will be generated from your safe theme configuration (no executable scripts allowed).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmPublish(name, description, category) },
                enabled = name.trim().length >= 2
            ) {
                Text("Publish Now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
