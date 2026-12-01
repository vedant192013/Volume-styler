package com.example.ui.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalPreferencesRepository
import com.example.data.permissions.DeviceCompatibilityProfile
import com.example.data.permissions.PermissionId
import com.example.data.permissions.PermissionItemState
import com.example.data.permissions.PermissionManager
import com.example.data.permissions.PermissionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class PermissionDashboardUiState(
    val deviceProfile: DeviceCompatibilityProfile,
    val permissions: List<PermissionItemState> = emptyList(),
    val overlayGranted: Boolean = false,
    val notificationGranted: Boolean = false,
    val dndGranted: Boolean = false,
    val hardwareKeyReplacementGranted: Boolean = false,
    val isOnline: Boolean = true,
    val grantedCount: Int = 0,
    val totalCount: Int = 0
)

class PermissionViewModel(
    private val permissionManager: PermissionManager,
    private val localPrefs: LocalPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PermissionDashboardUiState(
            deviceProfile = permissionManager.detectDeviceProfile()
        )
    )
    val uiState: StateFlow<PermissionDashboardUiState> = _uiState.asStateFlow()

    init {
        refreshPermissions(null)
    }

    fun refreshPermissions(activity: Activity? = null) {
        viewModelScope.launch {
            val askedBefore = localPrefs.notificationAskedBeforeFlow.first()
            val list = permissionManager.collectAllPermissions(activity, askedBefore)
            val granted = list.count {
                it.status == PermissionStatus.GRANTED || it.status == PermissionStatus.NOT_REQUIRED
            }
            _uiState.value = PermissionDashboardUiState(
                deviceProfile = permissionManager.detectDeviceProfile(),
                permissions = list,
                overlayGranted = permissionManager.hasOverlayPermission(),
                notificationGranted = permissionManager.hasNotificationPermission(),
                dndGranted = permissionManager.hasDndPolicyAccess(),
                hardwareKeyReplacementGranted = permissionManager.hasAccessibilityVolumeServiceEnabled(),
                isOnline = permissionManager.isNetworkConnected(),
                grantedCount = granted,
                totalCount = list.size
            )
        }
    }

    fun markNotificationRequested() {
        viewModelScope.launch {
            localPrefs.setNotificationAskedBefore(true)
        }
    }

    fun openSettingsFor(id: PermissionId): Boolean {
        return when (id) {
            PermissionId.OVERLAY -> permissionManager.openOverlaySettings()
            PermissionId.NOTIFICATIONS -> permissionManager.openNotificationSettings()
            PermissionId.DND_POLICY -> permissionManager.openDndPolicySettings()
            PermissionId.BATTERY_OPTIMIZATION -> permissionManager.openBatteryOptimizationSettings()
            PermissionId.INTERNET -> permissionManager.openWirelessSettings()
            PermissionId.BOOT_STARTUP -> permissionManager.openOemAutoStartOrAppSettings()
            PermissionId.ACCESSIBILITY_INFO -> permissionManager.openAccessibilitySettings()
            else -> permissionManager.openAppDetailsSettings()
        }
    }

    fun canApplySystemOverlay(): Boolean = permissionManager.hasOverlayPermission()
}
