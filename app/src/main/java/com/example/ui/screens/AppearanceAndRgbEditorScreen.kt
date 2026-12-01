package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.BuiltinThemes
import com.example.data.model.PanelShape
import com.example.data.model.RgbAnimationMode
import com.example.data.model.VolumeTheme
import com.example.data.model.VolumeThemeConfig
import com.example.ui.components.LabeledPercentSlider
import com.example.ui.components.VolumePanelPreview
import com.example.ui.viewmodel.MainViewModel

private val studioSwatchHexes = listOf(
    "#00E5FF", "#7C4DFF", "#3B82F6", "#22C55E",
    "#EC4899", "#F97316", "#FACC15", "#FFFFFF",
    "#121826", "#090D16", "#1E1B4B", "#000000"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackgroundAppearanceEditorScreen(
    baseTheme: VolumeTheme,
    mainViewModel: MainViewModel,
    onBack: () -> Unit
) {
    val volumeSnapshot by mainViewModel.volumeSnapshot.collectAsStateWithLifecycle()
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()
    var editingConfig by remember(baseTheme.id) { mutableStateOf(baseTheme.config) }
    val previewTheme = remember(baseTheme, editingConfig) { baseTheme.copy(config = editingConfig) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Opacity & Appearance")
                        Text(baseTheme.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val defaultCfg = BuiltinThemes.findById(baseTheme.id).config
                        editingConfig = defaultCfg
                        mainViewModel.resetThemeCustomization(baseTheme.id)
                    }) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset theme appearance")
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
            // Sticky live preview over wallpaper-like studio texture so transparency is obvious!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_welcome_hero),
                    contentDescription = "Transparency test backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.65f)
                )
                Box(modifier = Modifier.padding(16.dp)) {
                    VolumePanelPreview(
                        theme = previewTheme,
                        volumeSnapshot = volumeSnapshot,
                        animationsEnabled = settings.animationsEnabled,
                        onStreamFractionChange = { s, f -> mainViewModel.setStreamFraction(s, f) },
                        onToggleMute = { s -> mainViewModel.toggleMute(s) },
                        onSelectRingerMode = { m -> mainViewModel.setRingerMode(m) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Background & Glass Opacity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            LabeledPercentSlider("Background Opacity", editingConfig.backgroundOpacity, { editingConfig = editingConfig.copy(backgroundOpacity = it) })
                            LabeledPercentSlider("Background Blur Intensity", editingConfig.blurIntensity, { editingConfig = editingConfig.copy(blurIntensity = it) })
                            LabeledPercentSlider("Glass Transparency", editingConfig.glassTransparency, { editingConfig = editingConfig.copy(glassTransparency = it) })
                            LabeledPercentSlider("Background Brightness", editingConfig.backgroundBrightness, { editingConfig = editingConfig.copy(backgroundBrightness = it) }, 30..180)
                            LabeledPercentSlider("Background Saturation", editingConfig.backgroundSaturation, { editingConfig = editingConfig.copy(backgroundSaturation = it) }, 0..180)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Use Gradient Background", style = MaterialTheme.typography.bodyMedium)
                                Switch(
                                    checked = editingConfig.useGradient,
                                    onCheckedChange = { editingConfig = editingConfig.copy(useGradient = it) }
                                )
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Element & Border Opacity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            LabeledPercentSlider("Border Opacity", editingConfig.borderOpacity, { editingConfig = editingConfig.copy(borderOpacity = it) })
                            LabeledPercentSlider("RGB Glow Opacity", editingConfig.rgbGlowOpacity, { editingConfig = editingConfig.copy(rgbGlowOpacity = it) })
                            LabeledPercentSlider("Slider Track Opacity", editingConfig.sliderTrackOpacity, { editingConfig = editingConfig.copy(sliderTrackOpacity = it) })
                            LabeledPercentSlider("Slider Fill Opacity", editingConfig.sliderFillOpacity, { editingConfig = editingConfig.copy(sliderFillOpacity = it) })
                            LabeledPercentSlider("Icon Opacity", editingConfig.iconOpacity, { editingConfig = editingConfig.copy(iconOpacity = it) })
                            LabeledPercentSlider("Shadow Intensity", editingConfig.shadowIntensity, { editingConfig = editingConfig.copy(shadowIntensity = it) })
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Background & Slider Colors", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Background Color", style = MaterialTheme.typography.labelMedium)
                            ColorSwatchRow(editingConfig.backgroundColorHex) { hex ->
                                editingConfig = editingConfig.copy(backgroundColorHex = hex, gradientStartHex = hex)
                            }
                            Text("Slider Accent Color", style = MaterialTheme.typography.labelMedium)
                            ColorSwatchRow(editingConfig.sliderFillHex) { hex ->
                                editingConfig = editingConfig.copy(sliderFillHex = hex)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { mainViewModel.saveThemeCustomization(baseTheme.id, editingConfig) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save for Theme")
                }
                Button(
                    onClick = {
                        mainViewModel.saveThemeCustomization(baseTheme.id, editingConfig)
                        mainViewModel.applyTheme(previewTheme, true)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save & Apply")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RgbLightingStudioScreen(
    mainViewModel: MainViewModel,
    onBack: () -> Unit
) {
    val allThemes by mainViewModel.allBuiltInThemesResolved.collectAsStateWithLifecycle()
    val rgbBase = remember(allThemes) { allThemes.first { it.id == "rgb_edge_volume" } }
    val volumeSnapshot by mainViewModel.volumeSnapshot.collectAsStateWithLifecycle()
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()

    var cfg by remember(rgbBase.id) {
        mutableStateOf(rgbBase.config.copy(rgbEnabled = true))
    }
    val previewTheme = remember(rgbBase, cfg) { rgbBase.copy(config = cfg) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RGB Lighting Studio") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF070A12)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_rgb_studio_banner),
                    contentDescription = "RGB studio backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.32f)
                )
                Box(modifier = Modifier.padding(16.dp)) {
                    VolumePanelPreview(
                        theme = previewTheme,
                        volumeSnapshot = volumeSnapshot,
                        animationsEnabled = settings.animationsEnabled,
                        onStreamFractionChange = { s, f -> mainViewModel.setStreamFraction(s, f) },
                        onToggleMute = { s -> mainViewModel.toggleMute(s) },
                        onSelectRingerMode = { m -> mainViewModel.setRingerMode(m) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    Text("10 RGB Animation Modes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(RgbAnimationMode.entries) { mode ->
                            FilterChip(
                                selected = cfg.rgbMode == mode,
                                onClick = { cfg = cfg.copy(rgbMode = mode, rgbEnabled = true) },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = cfg.rgbMode.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LabeledPercentSlider("RGB Brightness", cfg.rgbBrightness, { cfg = cfg.copy(rgbBrightness = it) })
                            LabeledPercentSlider("RGB Glow Opacity", cfg.rgbGlowOpacity, { cfg = cfg.copy(rgbGlowOpacity = it) })
                            LabeledPercentSlider("Animation Speed", cfg.rgbSpeed, { cfg = cfg.copy(rgbSpeed = it) }, 2..30, "x/10")
                            LabeledPercentSlider("Edge Thickness", cfg.borderThicknessDp, { cfg = cfg.copy(borderThicknessDp = it) }, 1..8, "dp")
                            LabeledPercentSlider("Transparent Background Opacity", cfg.backgroundOpacity, { cfg = cfg.copy(backgroundOpacity = it) })
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Custom RGB Colors & Corners", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Primary Neon Color", style = MaterialTheme.typography.labelMedium)
                            ColorSwatchRow(cfg.rgbPrimaryHex) { hex -> cfg = cfg.copy(rgbPrimaryHex = hex, sliderFillHex = hex) }
                            Text("Secondary Neon Color", style = MaterialTheme.typography.labelMedium)
                            ColorSwatchRow(cfg.rgbSecondaryHex) { hex -> cfg = cfg.copy(rgbSecondaryHex = hex) }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PanelShape.entries) { shape ->
                                    FilterChip(
                                        selected = cfg.panelShape == shape,
                                        onClick = { cfg = cfg.copy(panelShape = shape) },
                                        label = { Text(shape.label) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    mainViewModel.saveThemeCustomization(rgbBase.id, cfg)
                    mainViewModel.applyTheme(previewTheme, true)
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(52.dp)
            ) {
                Text("Save & Apply RGB EDGE VOLUME")
            }
        }
    }
}

@Composable
fun ColorSwatchRow(
    selectedHex: String,
    onSelect: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(studioSwatchHexes) { hex ->
            val selected = hex.equals(selectedHex, ignoreCase = true)
            val color = VolumeThemeConfig.parseColor(hex)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.35f),
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) }
            )
        }
    }
}
