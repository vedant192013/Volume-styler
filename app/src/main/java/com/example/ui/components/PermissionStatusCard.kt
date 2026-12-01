package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.permissions.PermissionId
import com.example.data.permissions.PermissionItemState
import com.example.data.permissions.PermissionStatus
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonMint
import com.example.ui.theme.SolarAmber

@Composable
fun PermissionStatusCard(
    item: PermissionItemState,
    onEnableClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (statusLabel, statusColor, statusIcon) = when (item.status) {
        PermissionStatus.GRANTED -> Triple("Granted", NeonMint, Icons.Rounded.CheckCircle)
        PermissionStatus.NOT_REQUIRED -> Triple("Auto-Granted", NeonMint, Icons.Rounded.CheckCircle)
        PermissionStatus.PERMANENTLY_DENIED -> Triple("Blocked in Settings", NeonCoral, Icons.Rounded.ErrorOutline)
        PermissionStatus.NOT_GRANTED -> Triple(
            if (item.isOptional) "Optional • Not Granted" else "Required • Not Granted",
            if (item.isRequiredForOverlay) SolarAmber else MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.ErrorOutline
        )
        PermissionStatus.INFO_ONLY -> Triple("Privacy-First", MaterialTheme.colorScheme.primary, Icons.Rounded.Info)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = iconForPermission(item.id),
                            contentDescription = item.title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.permissionName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = statusLabel,
                            tint = statusColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.dependencyNote,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val showActions = item.status == PermissionStatus.NOT_GRANTED ||
                item.status == PermissionStatus.PERMANENTLY_DENIED ||
                (item.canOpenSystemSettings && item.id == PermissionId.BATTERY_OPTIMIZATION) ||
                (item.canOpenSystemSettings && item.id == PermissionId.BOOT_STARTUP)

            if (showActions) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (item.status == PermissionStatus.NOT_GRANTED) {
                        Button(
                            onClick = onEnableClick,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("enable_perm_${item.id.name}")
                        ) {
                            Text("Enable")
                        }
                    }
                    if (item.canOpenSystemSettings) {
                        OutlinedButton(
                            onClick = onOpenSettingsClick,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_perm_${item.id.name}")
                        ) {
                            Text("Settings")
                        }
                    }
                }
            }
        }
    }
}

fun iconForPermission(id: PermissionId): ImageVector = when (id) {
    PermissionId.OVERLAY -> Icons.Rounded.Layers
    PermissionId.NOTIFICATIONS -> Icons.Rounded.Notifications
    PermissionId.DND_POLICY -> Icons.Rounded.DoNotDisturbOn
    PermissionId.BATTERY_OPTIMIZATION -> Icons.Rounded.BatteryChargingFull
    PermissionId.AUDIO_CONTROL -> Icons.AutoMirrored.Rounded.VolumeUp
    PermissionId.INTERNET -> Icons.Rounded.Public
    PermissionId.PHOTO_PICKER -> Icons.Rounded.PhotoLibrary
    PermissionId.BOOT_STARTUP -> Icons.Rounded.PowerSettingsNew
    PermissionId.ACCESSIBILITY_INFO -> Icons.Rounded.Security
}
