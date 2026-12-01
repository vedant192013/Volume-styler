package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.permissions.PermissionId
import com.example.data.permissions.PermissionStatus
import com.example.ui.components.PermissionStatusCard
import com.example.ui.viewmodel.PermissionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionCenterScreen(
    permissionViewModel: PermissionViewModel,
    onRunWizard: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val uiState by permissionViewModel.uiState.collectAsStateWithLifecycle()
    var showAccessibilityConsent by remember { mutableStateOf(false) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        permissionViewModel.markNotificationRequested()
        permissionViewModel.refreshPermissions(activity)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permissionViewModel.refreshPermissions(activity)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Permission Center") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("perm_center_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { permissionViewModel.refreshPermissions(activity) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh permission status")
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val profile = uiState.deviceProfile
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhoneAndroid,
                                contentDescription = "Device Profile",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${profile.manufacturerRaw} ${profile.model}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${profile.family.displayName} • Android ${profile.androidRelease} (API ${profile.sdkInt})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${uiState.grantedCount}/${uiState.totalCount}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = profile.overlayGuidance,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = profile.backgroundGuidance,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onRunWizard,
                            modifier = Modifier.fillMaxWidth().testTag("run_perm_wizard_button")
                        ) {
                            Text("Launch Guided Permission Setup")
                        }
                    }
                }
            }

            items(uiState.permissions, key = { it.id.name }) { item ->
                PermissionStatusCard(
                    item = item,
                    onEnableClick = {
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
                    onOpenSettingsClick = {
                        if (item.id == PermissionId.ACCESSIBILITY_INFO) {
                            showAccessibilityConsent = true
                        } else {
                            permissionViewModel.openSettingsFor(item.id)
                        }
                    }
                )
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

@Composable
fun HardwareVolumeConsentDialog(
    onConfirmOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Replace Phone Volume Slider") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Android requires an optional Accessibility listener so physical Volume Up and Volume Down buttons open your VOLUME OS theme instead of the phone's built-in slider.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Strict Privacy Guarantee:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "• Listens ONLY to hardware Volume Up / Volume Down keys.\n" +
                        "• Window & screen reading is disabled (canRetrieveWindowContent = false).\n" +
                        "• Never collects passwords, notifications, or typed text.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Next step: Tap 'Open Accessibility Settings', find 'VOLUME OS Hardware Volume Panel' under Downloaded apps, and toggle it ON.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirmOpenSettings) {
                Text("Open Accessibility Settings")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Not Now")
            }
        }
    )
}
