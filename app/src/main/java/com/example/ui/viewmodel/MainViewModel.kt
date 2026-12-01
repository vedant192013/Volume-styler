package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.audio.VolumeController
import com.example.data.local.LocalPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import com.example.data.model.AppSettings
import com.example.data.model.BuiltinThemes
import com.example.data.model.RingerModeOption
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemeStylePreset
import com.example.data.model.VolumeSnapshot
import com.example.data.model.VolumeStreamType
import com.example.data.model.VolumeTheme
import com.example.data.model.VolumeThemeConfig
import com.example.data.model.WidgetConfig
import com.example.data.model.WidgetStyleType
import com.example.data.permissions.PermissionManager
import com.example.service.VolumeKeyAccessibilityService
import com.example.service.VolumeOverlayService
import com.example.widgets.VolumeWidgetRenderer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val appContext: Context,
    private val volumeController: VolumeController,
    private val localPrefs: LocalPreferencesRepository,
    private val permissionManager: PermissionManager
) : ViewModel() {

    val volumeSnapshot: StateFlow<VolumeSnapshot> = volumeController.volumeState

    val settings: StateFlow<AppSettings> = localPrefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettings())

    val themeOverrides: StateFlow<Map<String, VolumeThemeConfig>> = localPrefs.themeOverridesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val localThemes: StateFlow<List<VolumeTheme>> = localPrefs.localThemesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val localFavoriteIds: StateFlow<Set<String>> = localPrefs.localFavoriteIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val recentThemeIds: StateFlow<List<String>> = localPrefs.recentThemeIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val widgetConfigs: StateFlow<Map<WidgetStyleType, WidgetConfig>> = localPrefs.widgetConfigsFlow
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            WidgetStyleType.entries.associateWith { WidgetConfig(styleType = it) }
        )

    val savedAvatarPath: StateFlow<String?> = localPrefs.savedAvatarPathFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val allBuiltInThemesResolved: StateFlow<List<VolumeTheme>> = themeOverrides
        .combine(localThemes) { overrides, _ ->
            BuiltinThemes.allThemes.map { base ->
                val overrideCfg = overrides[base.id]
                if (overrideCfg != null) base.copy(config = overrideCfg) else base
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), BuiltinThemes.allThemes)

    val activeTheme: StateFlow<VolumeTheme> = combine(
        localPrefs.activeThemeSnapshotFlow,
        themeOverrides
    ) { snapshot, overrides ->
        val overrideCfg = overrides[snapshot.id]
        if (overrideCfg != null) snapshot.copy(config = overrideCfg) else snapshot
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), BuiltinThemes.findById("android_17_concept"))

    private val _studioDraft = MutableStateFlow(
        VolumeTheme(
            id = "studio_draft",
            name = "My Custom Volume",
            description = "Original theme crafted in VOLUME OS Studio",
            category = ThemeCategory.CUSTOM,
            osCollection = com.example.data.model.OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.ANDROID_17_CONCEPT,
            sourceType = "PERSONAL",
            config = BuiltinThemes.findById("android_17_concept").config
        )
    )
    val studioDraft: StateFlow<VolumeTheme> = _studioDraft.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        volumeController.startObservingSystemChanges()
        viewModelScope.launch {
            val initial = localPrefs.settingsFlow.first()
            VolumeKeyAccessibilityService.overlayEnabledCached = initial.customOverlayEnabled
            if (initial.customOverlayEnabled && permissionManager.hasOverlayPermission()) {
                startOverlayService()
            }
            localPrefs.settingsFlow.collect { s ->
                VolumeKeyAccessibilityService.overlayEnabledCached = s.customOverlayEnabled
            }
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun showBanner(msg: String) {
        _statusBanner.value = msg
    }

    fun updateAvatarFromPicker(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                try {
                    val outFile = File(appContext.filesDir, "profile_avatar.jpg")
                    appContext.contentResolver.openInputStream(uri)?.use { input ->
                        outFile.outputStream().use { output -> input.copyTo(output) }
                    } ?: return@withContext null
                    outFile.absolutePath
                } catch (_: Exception) {
                    null
                }
            }
            if (savedPath != null) {
                localPrefs.setSavedAvatarPath(savedPath)
                _statusBanner.value = "Profile avatar updated via Android Photo Picker"
            } else {
                _statusBanner.value = "Could not load selected image"
            }
        }
    }

    fun setStreamFraction(streamType: VolumeStreamType, fraction: Float) {
        VolumeOverlayService.suppressExternalTriggersFor(550L)
        volumeController.setStreamFraction(
            streamType = streamType,
            fraction = fraction,
            haptic = settings.value.hapticFeedbackEnabled
        )
    }

    fun adjustSuggestedVolume(direction: Int) {
        volumeController.adjustSuggestedVolume(direction, settings.value.hapticFeedbackEnabled)
        if (permissionManager.hasOverlayPermission() && settings.value.customOverlayEnabled) {
            triggerOverlayPopupNow()
        }
    }

    fun toggleMute(streamType: VolumeStreamType) {
        VolumeOverlayService.suppressExternalTriggersFor(550L)
        volumeController.toggleMute(streamType, settings.value.hapticFeedbackEnabled)
    }

    fun setRingerMode(option: RingerModeOption): Boolean {
        VolumeOverlayService.suppressExternalTriggersFor(550L)
        val ok = volumeController.setRingerMode(option, settings.value.hapticFeedbackEnabled)
        if (!ok && option == RingerModeOption.SILENT) {
            _statusBanner.value = "Grant Do Not Disturb access in Permission Center to toggle Silent mode."
        }
        return ok
    }

    fun applyTheme(theme: VolumeTheme, startOverlayIfPermitted: Boolean = false) {
        viewModelScope.launch {
            val resolved = themeOverrides.value[theme.id]?.let { theme.copy(config = it) } ?: theme
            localPrefs.applyTheme(resolved)
            VolumeWidgetRenderer.refreshAllWidgets(appContext)
            if (startOverlayIfPermitted || settings.value.customOverlayEnabled) {
                if (permissionManager.hasOverlayPermission()) {
                    localPrefs.updateSettings { it.copy(customOverlayEnabled = true) }
                    VolumeKeyAccessibilityService.overlayEnabledCached = true
                    triggerOverlayPopupNow()
                    _statusBanner.value = if (permissionManager.hasAccessibilityVolumeServiceEnabled()) {
                        "Applied '${resolved.name}' to your phone's volume styler!"
                    } else {
                        "Applied '${resolved.name}'! Enable Hardware Volume Replacement in Permission Center to hide the stock slider."
                    }
                } else {
                    _statusBanner.value = "Applied '${resolved.name}'! Grant 'Display Over Other Apps' to show it over other apps."
                }
            } else {
                _statusBanner.value = "Applied '${resolved.name}'"
            }
        }
    }

    fun saveThemeCustomization(themeId: String, updatedConfig: VolumeThemeConfig) {
        viewModelScope.launch {
            localPrefs.saveThemeOverride(themeId, updatedConfig)
            _statusBanner.value = "Appearance settings saved for theme"
        }
    }

    fun resetThemeCustomization(themeId: String) {
        viewModelScope.launch {
            localPrefs.resetThemeOverride(themeId)
            _statusBanner.value = "Reset theme appearance to factory defaults"
        }
    }

    fun loadThemeIntoStudio(theme: VolumeTheme) {
        val resolved = themeOverrides.value[theme.id]?.let { theme.copy(config = it) } ?: theme
        _studioDraft.value = resolved.copy(
            id = if (resolved.sourceType == "PERSONAL") resolved.id else "local_${System.currentTimeMillis()}",
            sourceType = "PERSONAL"
        )
    }

    fun updateStudioDraft(transform: (VolumeTheme) -> VolumeTheme) {
        _studioDraft.value = transform(_studioDraft.value)
    }

    fun resetStudioDraft() {
        _studioDraft.value = VolumeTheme(
            id = "local_${System.currentTimeMillis()}",
            name = "My Custom Volume",
            description = "Original theme crafted in VOLUME OS Studio",
            category = ThemeCategory.CUSTOM,
            osCollection = com.example.data.model.OsCollection.GAMING_CREATIVE,
            stylePreset = ThemeStylePreset.ANDROID_17_CONCEPT,
            sourceType = "PERSONAL",
            config = BuiltinThemes.findById("android_17_concept").config
        )
    }

    fun saveStudioDraftLocally(asNewCopy: Boolean = false, customName: String? = null) {
        viewModelScope.launch {
            val cur = _studioDraft.value
            val targetId = if (asNewCopy || cur.id == "studio_draft") {
                "local_${System.currentTimeMillis()}"
            } else {
                cur.id
            }
            val saved = cur.copy(
                id = targetId,
                name = (customName ?: cur.name).trim().ifBlank { "Custom Volume" },
                sourceType = "PERSONAL"
            )
            _studioDraft.value = saved
            localPrefs.saveLocalTheme(saved)
            _statusBanner.value = "Saved '${saved.name}' to My Themes (Local)"
        }
    }

    fun deleteLocalTheme(themeId: String) {
        viewModelScope.launch {
            localPrefs.deleteLocalTheme(themeId)
            _statusBanner.value = "Deleted local theme"
        }
    }

    fun toggleLocalFavorite(themeId: String) {
        viewModelScope.launch {
            localPrefs.toggleLocalFavorite(themeId)
        }
    }

    suspend fun exportThemeJson(theme: VolumeTheme): String =
        localPrefs.exportThemeAsJson(theme)

    fun importThemeJson(jsonText: String): Boolean {
        val res = localPrefs.importThemeFromJson(jsonText)
        return res.fold(
            onSuccess = { imported ->
                viewModelScope.launch {
                    localPrefs.saveLocalTheme(imported)
                    _studioDraft.value = imported
                    _statusBanner.value = "Imported '${imported.name}'"
                }
                true
            },
            onFailure = { err ->
                _statusBanner.value = err.message ?: "Failed to parse theme JSON"
                false
            }
        )
    }

    suspend fun exportFullBackupJson(): String =
        localPrefs.exportFullBackupJson()

    fun restoreBackupJson(jsonText: String) {
        viewModelScope.launch {
            val res = localPrefs.restoreFromBackupJson(jsonText)
            _statusBanner.value = res.fold(
                onSuccess = { "Backup restored successfully" },
                onFailure = { it.message ?: "Invalid backup JSON" }
            )
        }
    }

    fun saveWidgetConfig(config: WidgetConfig) {
        viewModelScope.launch {
            localPrefs.saveWidgetConfig(config)
            VolumeWidgetRenderer.refreshAllWidgets(appContext)
            _statusBanner.value = "Updated ${config.styleType.title} settings"
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            localPrefs.updateSettings(transform)
            val latest = localPrefs.settingsFlow.first()
            VolumeKeyAccessibilityService.overlayEnabledCached = latest.customOverlayEnabled
            if (latest.customOverlayEnabled && permissionManager.hasOverlayPermission()) {
                startOverlayService()
            } else if (!latest.customOverlayEnabled) {
                stopOverlayService()
            }
        }
    }

    fun toggleCustomOverlay(enable: Boolean): Boolean {
        if (enable && !permissionManager.hasOverlayPermission()) {
            _statusBanner.value = "Display Over Other Apps permission is needed to enable the overlay."
            return false
        }
        viewModelScope.launch {
            localPrefs.updateSettings { it.copy(customOverlayEnabled = enable) }
            VolumeKeyAccessibilityService.overlayEnabledCached = enable
            if (enable) {
                triggerOverlayPopupNow()
                _statusBanner.value = "Custom Volume Overlay active"
            } else {
                stopOverlayService()
                _statusBanner.value = "Custom Volume Overlay disabled"
            }
        }
        return true
    }

    fun triggerOverlayPopupNow() {
        if (!permissionManager.hasOverlayPermission()) {
            _statusBanner.value = "Grant 'Display Over Other Apps' in Permission Center first."
            return
        }
        val intent = Intent(appContext, VolumeOverlayService::class.java).apply {
            action = VolumeOverlayService.ACTION_SHOW_PANEL
        }
        ContextCompat.startForegroundService(appContext, intent)
    }

    fun startOverlayService() {
        if (!permissionManager.hasOverlayPermission()) return
        val intent = Intent(appContext, VolumeOverlayService::class.java).apply {
            action = VolumeOverlayService.ACTION_START_IDLE
        }
        ContextCompat.startForegroundService(appContext, intent)
    }

    fun stopOverlayService() {
        val intent = Intent(appContext, VolumeOverlayService::class.java)
        appContext.stopService(intent)
    }

    fun resetAllDefaults() {
        viewModelScope.launch {
            stopOverlayService()
            localPrefs.resetAllToDefaults()
            _statusBanner.value = "All settings and theme customizations reset to defaults"
        }
    }

    override fun onCleared() {
        super.onCleared()
        volumeController.stopObservingSystemChanges()
    }
}
