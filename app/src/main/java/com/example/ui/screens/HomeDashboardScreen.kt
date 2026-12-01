package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.permissions.PermissionId
import com.example.ui.components.FlowingNeonWaveCanvas
import com.example.ui.components.GlassSurfaceCard
import com.example.ui.components.VolumeOsAmbientBackground
import com.example.ui.components.VolumePanelPreview
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.PermissionViewModel
import com.google.firebase.auth.FirebaseUser

@Suppress("UNUSED_PARAMETER")
@Composable
fun HomeDashboardScreen(
    mainViewModel: MainViewModel,
    permissionViewModel: PermissionViewModel,
    currentUser: FirebaseUser?,
    onOpenThemeStore: () -> Unit,
    onOpenMyThemes: () -> Unit,
    onOpenCommunity: () -> Unit,
    onOpenRgbStudio: () -> Unit,
    onOpenOpacityEditor: (String) -> Unit,
    onOpenThemeStudio: () -> Unit,
    onOpenAiSliderStudio: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenThemeDetail: (String) -> Unit
) {
    val activeTheme by mainViewModel.activeTheme.collectAsStateWithLifecycle()
    val volumeSnapshot by mainViewModel.volumeSnapshot.collectAsStateWithLifecycle()
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()
    val permState by permissionViewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val activity = context as? Activity
    var showHardwareVolumeConsent by remember { mutableStateOf(false) }
    var showProTip by rememberSaveable { mutableStateOf(true) }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permissionViewModel.refreshPermissions(activity)
    }

    VolumeOsAmbientBackground(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Custom Top Header matching Volume Styler reference
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_volumeos_fg),
                            contentDescription = "VOLUME OS Logo",
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = if (isDark) 0.14f else 0.08f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "VOLUME OS",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Style • Customize • Control",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeaderCircleIconButton(
                            icon = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            onClick = onOpenSettings,
                            testTag = "home_settings_button"
                        )
                        HeaderCircleIconButton(
                            icon = Icons.Rounded.Palette,
                            contentDescription = "RGB & Style Studio",
                            onClick = onOpenRgbStudio,
                            testTag = "home_palette_button"
                        )
                    }
                }
            }

            // Card 1: Custom Volume Overlay Toggle
            item {
                val overlayActive = settings.customOverlayEnabled && permState.overlayGranted
                GlassSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = "Custom Volume Overlay",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Custom Volume Overlay",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = when {
                                            !permState.overlayGranted ->
                                                "Allow Display Over Other Apps to activate"
                                            overlayActive && permState.hardwareKeyReplacementGranted ->
                                                "Replacing phone volume panel • Active"
                                            overlayActive ->
                                                "Add a stylish overlay to your volume panel"
                                            else ->
                                                "Add a stylish overlay to your volume panel"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = overlayActive,
                                onCheckedChange = { wantEnable ->
                                    val ok = mainViewModel.toggleCustomOverlay(wantEnable)
                                    if (!ok) {
                                        onOpenPermissions()
                                    } else if (wantEnable && !permState.hardwareKeyReplacementGranted) {
                                        showHardwareVolumeConsent = true
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = MaterialTheme.colorScheme.secondary,
                                    uncheckedThumbColor = Color(0xFFCBD5E1),
                                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    uncheckedBorderColor = MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.testTag("home_overlay_switch")
                            )
                        }

                        if (permState.overlayGranted && !permState.hardwareKeyReplacementGranted) {
                            FilledTonalButton(
                                onClick = { showHardwareVolumeConsent = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Hide Mobile's Default Volume Slider")
                            }
                        }
                    }
                }
            }

            // Card 2: Active Theme Hero Banner with Glowing Wave
            item {
                GlassSurfaceCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenThemeDetail(activeTheme.id) }
                        .testTag("home_active_theme_banner"),
                    cornerRadius = 24.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        FlowingNeonWaveCanvas(
                            modifier = Modifier.matchParentSize(),
                            intensity = if (isDark) 1f else 0.45f
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "ACTIVE THEME",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = activeTheme.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Inspect active theme",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = activeTheme.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Card 3: Volume Preview Card (exclusively previews the active volume slider style)
            item {
                GlassSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        FlowingNeonWaveCanvas(
                            modifier = Modifier.matchParentSize(),
                            intensity = if (isDark) 0.42f else 0.18f
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Equalizer,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Volume Preview",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Surface(
                                    onClick = { onOpenOpacityEditor(activeTheme.id) },
                                    shape = RoundedCornerShape(50),
                                    color = if (isDark) Color(0xFF1F2742) else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .border(
                                            1.dp,
                                            Color.White.copy(alpha = if (isDark) 0.10f else 0.05f),
                                            RoundedCornerShape(50)
                                        )
                                        .testTag("home_customize_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit volume style",
                                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Edit",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            VolumePanelPreview(
                                theme = activeTheme,
                                volumeSnapshot = volumeSnapshot,
                                animationsEnabled = settings.animationsEnabled,
                                onStreamFractionChange = { stream, frac ->
                                    mainViewModel.setStreamFraction(stream, frac)
                                },
                                onToggleMute = { stream ->
                                    mainViewModel.toggleMute(stream)
                                },
                                onSelectRingerMode = { mode ->
                                    mainViewModel.setRingerMode(mode)
                                }
                            )
                        }
                    }
                }
            }

            // Row 4: Browse Styles (Cyan Gradient Pill) & Create Style (Dark Glass Pill)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(50.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            )
                            .clickable(onClick = onOpenThemeStore)
                            .testTag("shortcut_theme_store"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Browse Styles",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(50.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isDark) Color(0xD8141A30) else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = if (isDark) 0.10f else 0.14f),
                                shape = RoundedCornerShape(50)
                            )
                            .clickable(onClick = onOpenThemeStudio)
                            .testTag("shortcut_creator"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Create Style",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Card 5: Dismissible Pro Tip Banner
            if (showProTip) {
                item {
                    AnimatedVisibility(visible = showProTip) {
                        GlassSurfaceCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 22.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = "Pro Tip",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Pro Tip",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = "Use custom styles to make your volume panel unique!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { showProTip = false },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss tip",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Tools Strip (AI Slider, RGB Edge, Widgets, Permissions) cleanly below the main viewport
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactQuickToolPill(
                            label = "AI Slider",
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = onOpenAiSliderStudio,
                            modifier = Modifier.weight(1f),
                            testTag = "shortcut_ai_slider"
                        )
                        CompactQuickToolPill(
                            label = "RGB Edge",
                            icon = Icons.Rounded.Flare,
                            onClick = onOpenRgbStudio,
                            modifier = Modifier.weight(1f),
                            testTag = "shortcut_rgb_studio"
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactQuickToolPill(
                            label = "Widgets",
                            icon = Icons.Rounded.Widgets,
                            onClick = onOpenWidgets,
                            modifier = Modifier.weight(1f),
                            testTag = "shortcut_widgets"
                        )
                        CompactQuickToolPill(
                            label = "Permissions",
                            icon = Icons.Rounded.Security,
                            onClick = onOpenPermissions,
                            modifier = Modifier.weight(1f),
                            testTag = "shortcut_permissions"
                        )
                    }
                }
            }
        }
    }

    if (showHardwareVolumeConsent) {
        HardwareVolumeConsentDialog(
            onConfirmOpenSettings = {
                showHardwareVolumeConsent = false
                permissionViewModel.openSettingsFor(PermissionId.ACCESSIBILITY_INFO)
            },
            onDismiss = { showHardwareVolumeConsent = false }
        )
    }
}

@Composable
private fun HeaderCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(42.dp)
            .clip(CircleShape)
            .background(if (isDark) Color(0xCC181F36) else MaterialTheme.colorScheme.surfaceVariant)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = if (isDark) 0.12f else 0.08f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun CompactQuickToolPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    GlassSurfaceCard(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag),
        cornerRadius = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
