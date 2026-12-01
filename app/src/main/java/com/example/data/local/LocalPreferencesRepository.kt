package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppColorPreset
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.BuiltinThemes
import com.example.data.model.CommunityThemeDto
import com.example.data.model.OsCollection
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemeStylePreset
import com.example.data.model.VolumeTheme
import com.example.data.model.VolumeThemeConfig
import com.example.data.model.WidgetConfig
import com.example.data.model.WidgetSizeOption
import com.example.data.model.WidgetStyleType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.volumeOsDataStore: DataStore<Preferences> by preferencesDataStore(name = "volume_os_prefs")

class LocalPreferencesRepository(context: Context) {

    private val appContext = context.applicationContext
    private val dataStore = appContext.volumeOsDataStore

    private object Keys {
        val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
        val ACTIVE_THEME_SNAPSHOT_JSON = stringPreferencesKey("active_theme_snapshot_json")
        val THEME_OVERRIDES_JSON = stringPreferencesKey("theme_overrides_json")
        val LOCAL_THEMES_JSON = stringPreferencesKey("local_themes_json")
        val RECENT_THEME_IDS_JSON = stringPreferencesKey("recent_theme_ids_json")
        val LOCAL_FAVORITE_IDS_JSON = stringPreferencesKey("local_favorite_ids_json")
        val CACHED_COMMUNITY_JSON = stringPreferencesKey("cached_community_json")
        val WIDGET_CONFIGS_JSON = stringPreferencesKey("widget_configs_json")

        val OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
        val FLOATING_TRIGGER = booleanPreferencesKey("floating_edge_button_opt_in")
        val START_ON_BOOT = booleanPreferencesKey("start_on_boot")
        val PANEL_DURATION_SEC = intPreferencesKey("panel_duration_sec")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val ANIMATION_SPEED = floatPreferencesKey("animation_speed")
        val APP_THEME_MODE = stringPreferencesKey("app_theme_mode")
        val APP_COLOR_PRESET = stringPreferencesKey("app_color_preset")
        val CUSTOM_APP_COLOR_HEX = stringPreferencesKey("custom_app_color_hex")
        val USE_DYNAMIC_COLORS = booleanPreferencesKey("use_dynamic_colors")
        val DEFAULT_THEME_ID = stringPreferencesKey("default_theme_id")
        val CLOUD_AUTO_SYNC = booleanPreferencesKey("cloud_auto_sync")
        val ANALYTICS_OPT_OUT = booleanPreferencesKey("analytics_opt_out")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val PERMISSION_WIZARD_COMPLETED = booleanPreferencesKey("permission_wizard_completed")
        val NOTIFICATION_ASKED_BEFORE = booleanPreferencesKey("notification_asked_before")
        val SAVED_AVATAR_PATH = stringPreferencesKey("saved_avatar_path")
    }

    val settingsFlow: Flow<AppSettings> = dataStore.data.map { prefs ->
        AppSettings(
            customOverlayEnabled = prefs[Keys.OVERLAY_ENABLED] ?: false,
            showFloatingTrigger = prefs[Keys.FLOATING_TRIGGER] ?: false,
            startOnBoot = prefs[Keys.START_ON_BOOT] ?: false,
            panelDurationSeconds = (prefs[Keys.PANEL_DURATION_SEC] ?: 3).coerceIn(2, 12),
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            animationSpeedMultiplier = (prefs[Keys.ANIMATION_SPEED] ?: 1.0f).coerceIn(0.4f, 2.0f),
            appThemeMode = enumValues<AppThemeMode>().firstOrNull { it.name == prefs[Keys.APP_THEME_MODE] }
                ?: AppThemeMode.DARK,
            appColorPreset = enumValues<AppColorPreset>().firstOrNull { it.name == prefs[Keys.APP_COLOR_PRESET] }
                ?: AppColorPreset.CYBER_NEON,
            customAppColorHex = prefs[Keys.CUSTOM_APP_COLOR_HEX]?.takeIf { it.isNotBlank() },
            useDynamicColors = prefs[Keys.USE_DYNAMIC_COLORS] ?: false,
            defaultThemeId = prefs[Keys.DEFAULT_THEME_ID] ?: "android_17_concept",
            cloudAutoSync = prefs[Keys.CLOUD_AUTO_SYNC] ?: true,
            analyticsOptOut = prefs[Keys.ANALYTICS_OPT_OUT] ?: true,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            permissionWizardCompleted = prefs[Keys.PERMISSION_WIZARD_COMPLETED] ?: false
        )
    }

    val activeThemeIdFlow: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_THEME_ID] ?: (prefs[Keys.DEFAULT_THEME_ID] ?: "android_17_concept")
    }

    val activeThemeSnapshotFlow: Flow<VolumeTheme> = dataStore.data.map { prefs ->
        val raw = prefs[Keys.ACTIVE_THEME_SNAPSHOT_JSON]
        if (!raw.isNullOrBlank()) {
            parseThemeFromJson(raw) ?: BuiltinThemes.findById("android_17_concept")
        } else {
            val id = prefs[Keys.ACTIVE_THEME_ID] ?: "android_17_concept"
            BuiltinThemes.findById(id)
        }
    }

    val themeOverridesFlow: Flow<Map<String, VolumeThemeConfig>> = dataStore.data.map { prefs ->
        parseOverridesMap(prefs[Keys.THEME_OVERRIDES_JSON])
    }

    val localThemesFlow: Flow<List<VolumeTheme>> = dataStore.data.map { prefs ->
        parseThemeList(prefs[Keys.LOCAL_THEMES_JSON])
    }

    val recentThemeIdsFlow: Flow<List<String>> = dataStore.data.map { prefs ->
        parseStringList(prefs[Keys.RECENT_THEME_IDS_JSON])
    }

    val localFavoriteIdsFlow: Flow<Set<String>> = dataStore.data.map { prefs ->
        parseStringList(prefs[Keys.LOCAL_FAVORITE_IDS_JSON]).toSet()
    }

    val notificationAskedBeforeFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.NOTIFICATION_ASKED_BEFORE] ?: false
    }

    val widgetConfigsFlow: Flow<Map<WidgetStyleType, WidgetConfig>> = dataStore.data.map { prefs ->
        parseWidgetConfigs(prefs[Keys.WIDGET_CONFIGS_JSON])
    }

    val cachedCommunityThemesFlow: Flow<List<CommunityThemeDto>> = dataStore.data.map { prefs ->
        parseCachedCommunity(prefs[Keys.CACHED_COMMUNITY_JSON])
    }

    val savedAvatarPathFlow: Flow<String?> = dataStore.data.map { prefs ->
        prefs[Keys.SAVED_AVATAR_PATH]?.takeIf { it.isNotBlank() }
    }

    suspend fun setSavedAvatarPath(path: String?) {
        dataStore.edit { prefs ->
            if (path.isNullOrBlank()) {
                prefs.remove(Keys.SAVED_AVATAR_PATH)
            } else {
                prefs[Keys.SAVED_AVATAR_PATH] = path
            }
        }
    }

    suspend fun setNotificationAskedBefore(asked: Boolean) {
        dataStore.edit { it[Keys.NOTIFICATION_ASKED_BEFORE] = asked }
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val current = settingsFlow.first()
        val updated = transform(current)
        dataStore.edit { prefs ->
            prefs[Keys.OVERLAY_ENABLED] = updated.customOverlayEnabled
            prefs[Keys.FLOATING_TRIGGER] = updated.showFloatingTrigger
            prefs[Keys.START_ON_BOOT] = updated.startOnBoot
            prefs[Keys.PANEL_DURATION_SEC] = updated.panelDurationSeconds.coerceIn(2, 12)
            prefs[Keys.HAPTIC_ENABLED] = updated.hapticFeedbackEnabled
            prefs[Keys.ANIMATIONS_ENABLED] = updated.animationsEnabled
            prefs[Keys.ANIMATION_SPEED] = updated.animationSpeedMultiplier
            prefs[Keys.APP_THEME_MODE] = updated.appThemeMode.name
            prefs[Keys.APP_COLOR_PRESET] = updated.appColorPreset.name
            val customHex = updated.customAppColorHex?.takeIf { it.isNotBlank() }
            if (customHex == null) {
                prefs.remove(Keys.CUSTOM_APP_COLOR_HEX)
            } else {
                prefs[Keys.CUSTOM_APP_COLOR_HEX] = customHex
            }
            prefs[Keys.USE_DYNAMIC_COLORS] = updated.useDynamicColors
            prefs[Keys.DEFAULT_THEME_ID] = updated.defaultThemeId
            prefs[Keys.CLOUD_AUTO_SYNC] = updated.cloudAutoSync
            prefs[Keys.ANALYTICS_OPT_OUT] = updated.analyticsOptOut
            prefs[Keys.ONBOARDING_COMPLETED] = updated.onboardingCompleted
            prefs[Keys.PERMISSION_WIZARD_COMPLETED] = updated.permissionWizardCompleted
        }
    }

    suspend fun applyTheme(theme: VolumeTheme) {
        dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_THEME_ID] = theme.id
            prefs[Keys.ACTIVE_THEME_SNAPSHOT_JSON] = themeToJson(theme).toString()
            val recent = parseStringList(prefs[Keys.RECENT_THEME_IDS_JSON]).toMutableList()
            recent.remove(theme.id)
            recent.add(0, theme.id)
            if (recent.size > 12) {
                recent.subList(12, recent.size).clear()
            }
            prefs[Keys.RECENT_THEME_IDS_JSON] = JSONArray(recent).toString()
        }
    }

    suspend fun saveThemeOverride(themeId: String, config: VolumeThemeConfig) {
        dataStore.edit { prefs ->
            val map = parseOverridesMap(prefs[Keys.THEME_OVERRIDES_JSON]).toMutableMap()
            map[themeId] = config
            val root = JSONObject()
            map.forEach { (k, v) -> root.put(k, v.toJson()) }
            prefs[Keys.THEME_OVERRIDES_JSON] = root.toString()

            // If overriding currently active theme, refresh active snapshot too
            if (prefs[Keys.ACTIVE_THEME_ID] == themeId) {
                val active = parseThemeFromJson(prefs[Keys.ACTIVE_THEME_SNAPSHOT_JSON] ?: "")
                    ?: BuiltinThemes.findById(themeId)
                prefs[Keys.ACTIVE_THEME_SNAPSHOT_JSON] = themeToJson(active.copy(config = config)).toString()
            }
        }
    }

    suspend fun resetThemeOverride(themeId: String) {
        dataStore.edit { prefs ->
            val map = parseOverridesMap(prefs[Keys.THEME_OVERRIDES_JSON]).toMutableMap()
            map.remove(themeId)
            val root = JSONObject()
            map.forEach { (k, v) -> root.put(k, v.toJson()) }
            prefs[Keys.THEME_OVERRIDES_JSON] = root.toString()
            if (prefs[Keys.ACTIVE_THEME_ID] == themeId) {
                val baseTheme = parseThemeList(prefs[Keys.LOCAL_THEMES_JSON]).firstOrNull { it.id == themeId }
                    ?: BuiltinThemes.findById(themeId)
                prefs[Keys.ACTIVE_THEME_SNAPSHOT_JSON] = themeToJson(baseTheme).toString()
            }
        }
    }

    suspend fun saveLocalTheme(theme: VolumeTheme) {
        dataStore.edit { prefs ->
            val list = parseThemeList(prefs[Keys.LOCAL_THEMES_JSON]).toMutableList()
            val index = list.indexOfFirst { it.id == theme.id }
            if (index >= 0) {
                list[index] = theme
            } else {
                list.add(0, theme)
            }
            val arr = JSONArray()
            list.forEach { arr.put(themeToJson(it)) }
            prefs[Keys.LOCAL_THEMES_JSON] = arr.toString()
        }
    }

    suspend fun deleteLocalTheme(themeId: String) {
        dataStore.edit { prefs ->
            val list = parseThemeList(prefs[Keys.LOCAL_THEMES_JSON]).filterNot { it.id == themeId }
            val arr = JSONArray()
            list.forEach { arr.put(themeToJson(it)) }
            prefs[Keys.LOCAL_THEMES_JSON] = arr.toString()
        }
    }

    suspend fun toggleLocalFavorite(themeId: String): Boolean {
        var added = false
        dataStore.edit { prefs ->
            val current = parseStringList(prefs[Keys.LOCAL_FAVORITE_IDS_JSON]).toMutableList()
            if (current.contains(themeId)) {
                current.remove(themeId)
                added = false
            } else {
                current.add(0, themeId)
                added = true
            }
            prefs[Keys.LOCAL_FAVORITE_IDS_JSON] = JSONArray(current).toString()
        }
        return added
    }

    suspend fun saveWidgetConfig(config: WidgetConfig) {
        dataStore.edit { prefs ->
            val map = parseWidgetConfigs(prefs[Keys.WIDGET_CONFIGS_JSON]).toMutableMap()
            map[config.styleType] = config
            val root = JSONObject()
            map.forEach { (style, cfg) ->
                root.put(
                    style.id,
                    JSONObject().apply {
                        put("size", cfg.sizeOption.name)
                        put("accentHex", cfg.accentHex)
                        put("bgHex", cfg.bgHex)
                        put("opacityPercent", cfg.opacityPercent)
                    }
                )
            }
            prefs[Keys.WIDGET_CONFIGS_JSON] = root.toString()
        }
    }

    suspend fun cacheCommunityThemes(themes: List<CommunityThemeDto>) {
        val arr = JSONArray()
        themes.take(40).forEach { dto ->
            arr.put(
                JSONObject().apply {
                    put("id", dto.id)
                    put("creatorId", dto.creatorId)
                    put("creatorUsername", dto.creatorUsername)
                    put("themeName", dto.themeName)
                    put("description", dto.description)
                    put("category", dto.category)
                    put("stylePreset", dto.stylePreset)
                    put("visibility", dto.visibility)
                    put("downloads", dto.downloads)
                    put("likes", dto.likes)
                    put("ratingSum", dto.ratingSum)
                    put("ratingCount", dto.ratingCount)
                    put("config", VolumeThemeConfig.fromMap(dto.config).toJson())
                }
            )
        }
        dataStore.edit { prefs ->
            prefs[Keys.CACHED_COMMUNITY_JSON] = arr.toString()
        }
    }

    suspend fun exportThemeAsJson(theme: VolumeTheme): String {
        return JSONObject().apply {
            put("format", "volumeos_theme_v1")
            put("theme", themeToJson(theme))
        }.toString(2)
    }

    fun importThemeFromJson(jsonText: String): Result<VolumeTheme> {
        return try {
            val root = JSONObject(jsonText)
            val themeObj = if (root.has("theme")) root.getJSONObject("theme") else root
            val parsed = parseThemeFromJsonObj(themeObj)
                ?: return Result.failure(IllegalArgumentException("Invalid VOLUME OS theme JSON"))
            // Assign fresh safe local ID on import
            val cleanId = "local_${System.currentTimeMillis()}"
            Result.success(
                parsed.copy(
                    id = cleanId,
                    sourceType = "PERSONAL"
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportFullBackupJson(): String {
        val prefs = dataStore.data.first()
        val settings = settingsFlow.first()
        return JSONObject().apply {
            put("format", "volumeos_backup_v1")
            put("exportedAtMillis", System.currentTimeMillis())
            put("activeThemeId", prefs[Keys.ACTIVE_THEME_ID] ?: "android_17_concept")
            put("settings", JSONObject().apply {
                put("customOverlayEnabled", settings.customOverlayEnabled)
                put("showFloatingTrigger", settings.showFloatingTrigger)
                put("startOnBoot", settings.startOnBoot)
                put("panelDurationSeconds", settings.panelDurationSeconds)
                put("hapticFeedbackEnabled", settings.hapticFeedbackEnabled)
                put("animationsEnabled", settings.animationsEnabled)
                put("appThemeMode", settings.appThemeMode.name)
                put("appColorPreset", settings.appColorPreset.name)
                if (!settings.customAppColorHex.isNullOrBlank()) {
                    put("customAppColorHex", settings.customAppColorHex)
                }
                put("useDynamicColors", settings.useDynamicColors)
                put("defaultThemeId", settings.defaultThemeId)
            })
            put("localThemes", JSONArray(prefs[Keys.LOCAL_THEMES_JSON] ?: "[]"))
            put("themeOverrides", JSONObject(prefs[Keys.THEME_OVERRIDES_JSON] ?: "{}"))
            put("favorites", JSONArray(prefs[Keys.LOCAL_FAVORITE_IDS_JSON] ?: "[]"))
        }.toString(2)
    }

    suspend fun restoreFromBackupJson(jsonText: String): Result<Unit> {
        return try {
            val root = JSONObject(jsonText)
            val format = root.optString("format")
            if (format != "volumeos_backup_v1") {
                return Result.failure(IllegalArgumentException("Unrecognized backup file format"))
            }
            val sObj = root.optJSONObject("settings")
            if (sObj != null) {
                updateSettings { cur ->
                    cur.copy(
                        showFloatingTrigger = sObj.optBoolean("showFloatingTrigger", cur.showFloatingTrigger),
                        startOnBoot = sObj.optBoolean("startOnBoot", cur.startOnBoot),
                        panelDurationSeconds = sObj.optInt("panelDurationSeconds", cur.panelDurationSeconds).coerceIn(2, 12),
                        hapticFeedbackEnabled = sObj.optBoolean("hapticFeedbackEnabled", cur.hapticFeedbackEnabled),
                        animationsEnabled = sObj.optBoolean("animationsEnabled", cur.animationsEnabled),
                        appThemeMode = enumValues<AppThemeMode>().firstOrNull { it.name == sObj.optString("appThemeMode") } ?: cur.appThemeMode,
                        appColorPreset = enumValues<AppColorPreset>().firstOrNull { it.name == sObj.optString("appColorPreset") } ?: cur.appColorPreset,
                        customAppColorHex = sObj.optString("customAppColorHex").takeIf { it.isNotBlank() } ?: cur.customAppColorHex,
                        useDynamicColors = sObj.optBoolean("useDynamicColors", cur.useDynamicColors),
                        defaultThemeId = sObj.optString("defaultThemeId", cur.defaultThemeId)
                    )
                }
            }
            val themesArr = root.optJSONArray("localThemes")
            val restoredThemes = if (themesArr != null) {
                parseThemeList(themesArr.toString())
            } else {
                emptyList()
            }
            if (themesArr != null) {
                val cleanArr = JSONArray()
                restoredThemes.forEach { cleanArr.put(themeToJson(it)) }
                dataStore.edit { it[Keys.LOCAL_THEMES_JSON] = cleanArr.toString() }
            }
            val overridesObj = root.optJSONObject("themeOverrides")
            val restoredOverrides = if (overridesObj != null) {
                parseOverridesMap(overridesObj.toString())
            } else {
                emptyMap()
            }
            if (overridesObj != null) {
                val cleanObj = JSONObject()
                restoredOverrides.forEach { (k, v) -> cleanObj.put(k, v.toJson()) }
                dataStore.edit { it[Keys.THEME_OVERRIDES_JSON] = cleanObj.toString() }
            }
            val favArr = root.optJSONArray("favorites")
            if (favArr != null) {
                val cleanFavs = parseStringList(favArr.toString())
                dataStore.edit { it[Keys.LOCAL_FAVORITE_IDS_JSON] = JSONArray(cleanFavs).toString() }
            }
            val restoredActiveId = root.optString("activeThemeId").trim()
            if (restoredActiveId.isNotBlank()) {
                val resolvedBase = restoredThemes.firstOrNull { it.id == restoredActiveId }
                    ?: BuiltinThemes.allThemes.firstOrNull { it.id == restoredActiveId }
                if (resolvedBase != null) {
                    val cfg = restoredOverrides[restoredActiveId] ?: resolvedBase.config
                    dataStore.edit { prefs ->
                        prefs[Keys.ACTIVE_THEME_ID] = restoredActiveId
                        prefs[Keys.ACTIVE_THEME_SNAPSHOT_JSON] = themeToJson(resolvedBase.copy(config = cfg)).toString()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetAllToDefaults() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.THEME_OVERRIDES_JSON)
            prefs.remove(Keys.ACTIVE_THEME_SNAPSHOT_JSON)
            prefs[Keys.ACTIVE_THEME_ID] = "android_17_concept"
            prefs[Keys.DEFAULT_THEME_ID] = "android_17_concept"
            prefs[Keys.OVERLAY_ENABLED] = false
            prefs[Keys.FLOATING_TRIGGER] = false
            prefs[Keys.START_ON_BOOT] = false
            prefs[Keys.PANEL_DURATION_SEC] = 3
            prefs[Keys.HAPTIC_ENABLED] = true
            prefs[Keys.ANIMATIONS_ENABLED] = true
            prefs[Keys.ANIMATION_SPEED] = 1.0f
            prefs[Keys.APP_THEME_MODE] = AppThemeMode.DARK.name
            prefs[Keys.APP_COLOR_PRESET] = AppColorPreset.CYBER_NEON.name
            prefs.remove(Keys.CUSTOM_APP_COLOR_HEX)
            prefs[Keys.USE_DYNAMIC_COLORS] = false
        }
    }

    private fun themeToJson(theme: VolumeTheme): JSONObject = JSONObject().apply {
        put("id", theme.id)
        put("name", theme.name.take(60))
        put("description", theme.description.take(300))
        put("category", theme.category.name)
        put("osCollection", theme.osCollection.name)
        put("stylePreset", theme.stylePreset.name)
        put("conceptTheme", theme.conceptTheme)
        put("creatorName", theme.creatorName.take(40))
        put("sourceType", theme.sourceType)
        put("config", theme.config.toJson())
    }

    private fun parseThemeFromJson(raw: String): VolumeTheme? {
        return try {
            parseThemeFromJsonObj(JSONObject(raw))
        } catch (_: Exception) {
            null
        }
    }

    private fun parseThemeFromJsonObj(obj: JSONObject): VolumeTheme? {
        val name = obj.optString("name").trim()
        if (name.isBlank()) return null
        val cfgObj = obj.optJSONObject("config") ?: JSONObject()
        val cat = enumValues<ThemeCategory>().firstOrNull { it.name == obj.optString("category") } ?: ThemeCategory.CUSTOM
        val col = enumValues<OsCollection>().firstOrNull { it.name == obj.optString("osCollection") } ?: OsCollection.GAMING_CREATIVE
        val preset = enumValues<ThemeStylePreset>().firstOrNull { it.name == obj.optString("stylePreset") } ?: ThemeStylePreset.ANDROID_17_CONCEPT
        return VolumeTheme(
            id = obj.optString("id").ifBlank { "custom_${System.currentTimeMillis()}" },
            name = name.take(60),
            description = obj.optString("description").take(300),
            category = cat,
            osCollection = col,
            stylePreset = preset,
            conceptTheme = obj.optBoolean("conceptTheme", false),
            creatorName = obj.optString("creatorName", "VOLUME OS User").take(40),
            sourceType = obj.optString("sourceType", "PERSONAL"),
            config = VolumeThemeConfig.fromJson(cfgObj)
        )
    }

    private fun parseThemeList(raw: String?): List<VolumeTheme> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                arr.optJSONObject(idx)?.let { parseThemeFromJsonObj(it) }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseOverridesMap(raw: String?): Map<String, VolumeThemeConfig> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, VolumeThemeConfig>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                obj.optJSONObject(k)?.let { result[k] = VolumeThemeConfig.fromJson(it) }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun parseStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseWidgetConfigs(raw: String?): Map<WidgetStyleType, WidgetConfig> {
        val defaults = WidgetStyleType.entries.associateWith { WidgetConfig(styleType = it) }.toMutableMap()
        if (raw.isNullOrBlank()) return defaults
        return try {
            val root = JSONObject(raw)
            WidgetStyleType.entries.forEach { style ->
                val obj = root.optJSONObject(style.id)
                if (obj != null) {
                    val size = enumValues<WidgetSizeOption>().firstOrNull { it.name == obj.optString("size") }
                        ?: WidgetSizeOption.MEDIUM
                    defaults[style] = WidgetConfig(
                        styleType = style,
                        sizeOption = size,
                        accentHex = VolumeThemeConfig.sanitizeHex(obj.optString("accentHex"), style.defaultAccentHex),
                        bgHex = VolumeThemeConfig.sanitizeHex(obj.optString("bgHex"), style.defaultBgHex),
                        opacityPercent = obj.optInt("opacityPercent", 88).coerceIn(10, 100)
                    )
                }
            }
            defaults
        } catch (_: Exception) {
            defaults
        }
    }

    private fun parseCachedCommunity(raw: String?): List<CommunityThemeDto> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val cfgMap = VolumeThemeConfig.fromJson(obj.optJSONObject("config") ?: JSONObject()).toFirestoreMap()
                CommunityThemeDto(
                    id = obj.optString("id"),
                    creatorId = obj.optString("creatorId"),
                    creatorUsername = obj.optString("creatorUsername"),
                    themeName = obj.optString("themeName"),
                    description = obj.optString("description"),
                    category = obj.optString("category", ThemeCategory.CUSTOM.name),
                    stylePreset = obj.optString("stylePreset", ThemeStylePreset.ANDROID_17_CONCEPT.name),
                    visibility = obj.optString("visibility", "PUBLIC"),
                    config = cfgMap,
                    downloads = obj.optLong("downloads", 0L),
                    likes = obj.optLong("likes", 0L),
                    ratingSum = obj.optLong("ratingSum", 0L),
                    ratingCount = obj.optLong("ratingCount", 0L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
