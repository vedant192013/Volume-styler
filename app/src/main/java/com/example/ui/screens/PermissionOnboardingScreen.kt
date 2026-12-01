package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.permissions.PermissionId
import com.example.data.permissions.PermissionStatus
import com.example.ui.components.iconForPermission
import com.example.ui.theme.NeonMint
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.PermissionViewModel

@Composable
fun PermissionOnboardingScreen(
    permissionViewModel: PermissionViewModel,
    onFinishWizard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val uiState by permissionViewModel.uiState.collectAsStateWithLifecycle()

    val wizardSteps = remember(uiState.permissions) {
        uiState.permissions.filter {
            it.id == PermissionId.OVERLAY ||
                it.id == PermissionId.ACCESSIBILITY_INFO ||
                it.id == PermissionId.NOTIFICATIONS ||
                it.id == PermissionId.DND_POLICY ||
                it.id == PermissionId.BATTERY_OPTIMIZATION
        }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var showAccessibilityConsent by remember { mutableStateOf(false) }
    val showSummary = currentIndex >= wizardSteps.size

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        permissionViewModel.markNotificationRequested()
        permissionViewModel.refreshPermissions(activity)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permissionViewModel.refreshPermissions(activity)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(20.dp)
                .widthIn(max = 580.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Branding & Progress
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_volumeos_fg),
                        contentDescription = "VOLUME OS Logo",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (showSummary) "Permission Setup Complete" else "Permission Setup",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${uiState.deviceProfile.family.displayName} • Android ${uiState.deviceProfile.androidRelease}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!showSummary) {
                        TextButton(onClick = { currentIndex = wizardSteps.size }) {
                            Text("Summary")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                val totalSteps = (wizardSteps.size + 1).coerceAtLeast(1)
                val progress = ((currentIndex + 1).toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (showSummary) "Setup Summary" else "Step ${currentIndex + 1} of ${wizardSteps.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!showSummary && wizardSteps.isNotEmpty()) {
                val item = wizardSteps[currentIndex.coerceIn(0, wizardSteps.lastIndex)]
                val isGranted = item.status == PermissionStatus.GRANTED ||
                    item.status == PermissionStatus.NOT_REQUIRED

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(22.dp)) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Icon(
                                imageVector = iconForPermission(item.id),
                                contentDescription = item.title,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.permissionName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.manualInstructions,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isGranted) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                                contentDescription = "Status",
                                tint = if (isGranted) NeonMint else SolarAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (item.status) {
                                    PermissionStatus.GRANTED -> "Status: Granted"
                                    PermissionStatus.NOT_REQUIRED -> "Status: Not required on this Android version"
                                    PermissionStatus.PERMANENTLY_DENIED -> "Status: Disabled in Android Settings"
                                    else -> "Status: Not Granted"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isGranted) NeonMint else SolarAmber
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!isGranted) {
                        Button(
                            onClick = {
                                when {
                                    item.id == PermissionId.ACCESSIBILITY_INFO -> {
                                        showAccessibilityConsent = true
                                    }
                                    item.id == PermissionId.NOTIFICATIONS &&
                                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        item.status != PermissionStatus.PERMANENTLY_DENIED -> {
                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    else -> {
                                        permissionViewModel.openSettingsFor(item.id)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("wizard_enable_permission_button")
                        ) {
                            Text("Enable Permission")
                        }
                    }

                    OutlinedButton(
                        onClick = { currentIndex++ },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("wizard_next_or_skip_button")
                    ) {
                        Text(if (isGranted) "Continue" else if (item.isOptional) "Skip Optional Permission" else "Continue Without Overlay")
                    }
                }
            } else {
                // Permission Setup Completion Summary
                val grantedItems = uiState.permissions.filter {
                    it.status == PermissionStatus.GRANTED || it.status == PermissionStatus.NOT_REQUIRED
                }
                val skippedItems = uiState.permissions.filter {
                    it.status == PermissionStatus.NOT_GRANTED || it.status == PermissionStatus.PERMANENTLY_DENIED
                }

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Granted & Ready (${grantedItems.size})", style = MaterialTheme.typography.titleMedium, color = NeonMint)
                            Spacer(modifier = Modifier.height(8.dp))
                            grantedItems.forEach { p ->
                                Text("• ${p.title}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    if (skippedItems.isNotEmpty()) {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Not Yet Enabled (${skippedItems.size})", style = MaterialTheme.typography.titleMedium, color = SolarAmber)
                                Spacer(modifier = Modifier.height(8.dp))
                                skippedItems.forEach { p ->
                                    Text("• ${p.title}: ${p.dependencyNote}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Features Available Now", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = buildString {
                                    append("• All 36+ OS Volume Themes, Theme Studio & RGB Editor\n")
                                    append("• Real Android AudioManager Stream Sliders & Widgets\n")
                                    append(if (uiState.overlayGranted) "• System-Wide Volume Panel Overlay Ready\n" else "• In-App & Widget Controls (enable Overlay in Permission Center anytime)")
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onFinishWizard,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("continue_to_volume_os_button")
                    ) {
                        Text("Continue to VOLUME OS", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showAccessibilityConsent) {
        HardwareVolumeConsentDialog(
            onConfirmOpenSettings = {
                showAccessibilityConsent = false
                permissionViewModel.openSettingsFor(PermissionId.ACCESSIBILITY_INFO)
            },
            onDismiss = { showAccessibilityConsent = false }
        )
    }
}
