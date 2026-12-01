package com.example.data.permissions

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.data.model.VolumeStreamType

enum class PermissionId {
    OVERLAY,
    NOTIFICATIONS,
    DND_POLICY,
    BATTERY_OPTIMIZATION,
    AUDIO_CONTROL,
    INTERNET,
    PHOTO_PICKER,
    BOOT_STARTUP,
    ACCESSIBILITY_INFO
}

enum class PermissionStatus {
    GRANTED,
    NOT_GRANTED,
    PERMANENTLY_DENIED,
    NOT_REQUIRED,
    INFO_ONLY
}

enum class ManufacturerFamily(val displayName: String) {
    OPPO_COLOROS("OPPO / ColorOS"),
    ONEPLUS("OnePlus / OxygenOS"),
    REALME("Realme / realme UI"),
    SAMSUNG("Samsung / One UI"),
    XIAOMI("Xiaomi / HyperOS & MIUI"),
    VIVO("Vivo / iQOO / FuntouchOS"),
    GOOGLE("Google Pixel"),
    NOTHING("Nothing OS"),
    MOTOROLA("Motorola"),
    TECNO_INFINIX("Tecno / Infinix / HiOS"),
    GENERIC("Android AOSP")
}

data class PermissionItemState(
    val id: PermissionId,
    val title: String,
    val permissionName: String,
    val description: String,
    val status: PermissionStatus,
    val isRequiredForOverlay: Boolean,
    val isOptional: Boolean,
    val dependencyNote: String,
    val manualInstructions: String,
    val canOpenSystemSettings: Boolean = true
)

data class DeviceCompatibilityProfile(
    val manufacturerRaw: String,
    val brandRaw: String,
    val model: String,
    val androidRelease: String,
    val sdkInt: Int,
    val family: ManufacturerFamily,
    val backgroundGuidance: String,
    val overlayGuidance: String,
    val hasOemAutoStartIntent: Boolean
)

class PermissionManager(private val context: Context) {

    private val appContext = context.applicationContext

    fun detectDeviceProfile(): DeviceCompatibilityProfile {
        val mfg = Build.MANUFACTURER.orEmpty()
        val brand = Build.BRAND.orEmpty()
        val combined = "$mfg $brand".lowercase()
        val family = when {
            combined.contains("oppo") -> ManufacturerFamily.OPPO_COLOROS
            combined.contains("oneplus") -> ManufacturerFamily.ONEPLUS
            combined.contains("realme") -> ManufacturerFamily.REALME
            combined.contains("samsung") -> ManufacturerFamily.SAMSUNG
            combined.contains("xiaomi") || combined.contains("redmi") || combined.contains("poco") -> ManufacturerFamily.XIAOMI
            combined.contains("vivo") || combined.contains("iqoo") -> ManufacturerFamily.VIVO
            combined.contains("google") -> ManufacturerFamily.GOOGLE
            combined.contains("nothing") -> ManufacturerFamily.NOTHING
            combined.contains("motorola") || combined.contains("moto") -> ManufacturerFamily.MOTOROLA
            combined.contains("tecno") || combined.contains("infinix") || combined.contains("itel") -> ManufacturerFamily.TECNO_INFINIX
            else -> ManufacturerFamily.GENERIC
        }

        val (bgGuide, overlayGuide) = when (family) {
            ManufacturerFamily.OPPO_COLOROS,
            ManufacturerFamily.ONEPLUS,
            ManufacturerFamily.REALME -> Pair(
                "On ColorOS / OxygenOS / realme UI, open App Info > Battery usage and enable 'Allow background activity' plus 'Auto-launch' if you want the custom volume panel to stay responsive after reboot.",
                "ColorOS may hide overlays over secure screens (like lock screen or banking apps). Enable 'Display over other apps' and use the Floating Edge Handle or Quick Settings tile as instant triggers."
            )
            ManufacturerFamily.SAMSUNG -> Pair(
                "On Samsung One UI, go to Settings > Apps > VOLUME OS > Battery and set to 'Unrestricted' so Sleeping Apps does not pause the overlay service.",
                "Enable 'Appear on top' in Special Access settings. One UI supports system-wide overlays except on secure system dialogs."
            )
            ManufacturerFamily.XIAOMI -> Pair(
                "On HyperOS / MIUI, enable 'Autostart' and set Battery Saver to 'No restrictions' in App Info.",
                "Xiaomi devices also include 'Display pop-up windows while running in the background' under Other Permissions in App Info."
            )
            ManufacturerFamily.VIVO -> Pair(
                "On Vivo / iQOO, enable 'Allow background power consumption' in Battery Settings for reliable overlay uptime.",
                "Enable 'Display over other apps' in App Permissions > Floating Window."
            )
            ManufacturerFamily.GOOGLE,
            ManufacturerFamily.NOTHING,
            ManufacturerFamily.MOTOROLA -> Pair(
                "Standard Android adaptive battery applies. Set Battery usage to Unrestricted only if you keep the persistent volume overlay service active.",
                "Standard 'Display over other apps' permission enables the floating volume panel across apps."
            )
            ManufacturerFamily.TECNO_INFINIX,
            ManufacturerFamily.GENERIC -> Pair(
                "If your OEM pauses background services, open App Info > Battery and allow background execution.",
                "Enable 'Display over other apps' in Android Special App Access settings."
            )
        }

        return DeviceCompatibilityProfile(
            manufacturerRaw = mfg.ifBlank { "Android" },
            brandRaw = brand.ifBlank { "Device" },
            model = Build.MODEL.orEmpty().ifBlank { "Smartphone" },
            androidRelease = Build.VERSION.RELEASE.orEmpty().ifBlank { "16" },
            sdkInt = Build.VERSION.SDK_INT,
            family = family,
            backgroundGuidance = bgGuide,
            overlayGuidance = overlayGuide,
            hasOemAutoStartIntent = resolveOemAutoStartIntent() != null
        )
    }

    fun hasOverlayPermission(): Boolean = Settings.canDrawOverlays(appContext)

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun hasDndPolicyAccess(): Boolean {
        val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return nm.isNotificationPolicyAccessGranted
    }

    fun isIgnoringBatteryOptimizations(): Boolean {
        val pm = appContext.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(appContext.packageName)
    }

    fun hasAccessibilityVolumeServiceEnabled(): Boolean {
        if (com.example.service.VolumeKeyAccessibilityService.isServiceConnected) return true
        return try {
            val enabledServices = Settings.Secure.getString(
                appContext.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ).orEmpty()
            val expectedName = "${appContext.packageName}/${com.example.service.VolumeKeyAccessibilityService::class.java.name}"
            val shortName = "${appContext.packageName}/.service.VolumeKeyAccessibilityService"
            enabledServices.contains(expectedName, ignoreCase = true) ||
                enabledServices.contains(shortName, ignoreCase = true)
        } catch (_: Exception) {
            false
        }
    }

    fun isNetworkConnected(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun isNotificationPermanentlyDenied(activity: Activity?, wasAskedBefore: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        if (hasNotificationPermission()) return false
        if (!wasAskedBefore || activity == null) return false
        return !ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.POST_NOTIFICATIONS
        )
    }

    fun getSupportedAudioStreamsCount(): Int {
        val am = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return VolumeStreamType.entries.count {
            try {
                am.getStreamMaxVolume(it.audioStream) > 0
            } catch (_: Exception) {
                false
            }
        }
    }

    fun collectAllPermissions(
        activity: Activity? = null,
        notificationAskedBefore: Boolean = false
    ): List<PermissionItemState> {
        val profile = detectDeviceProfile()
        val overlayGranted = hasOverlayPermission()
        val notifStatus = when {
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU -> PermissionStatus.NOT_REQUIRED
            hasNotificationPermission() -> PermissionStatus.GRANTED
            isNotificationPermanentlyDenied(activity, notificationAskedBefore) -> PermissionStatus.PERMANENTLY_DENIED
            else -> PermissionStatus.NOT_GRANTED
        }
        val dndGranted = hasDndPolicyAccess()
        val batteryIgnored = isIgnoringBatteryOptimizations()
        val online = isNetworkConnected()
        val streamCount = getSupportedAudioStreamsCount()

        return listOf(
            PermissionItemState(
                id = PermissionId.OVERLAY,
                title = "Display Over Other Apps",
                permissionName = "android.permission.SYSTEM_ALERT_WINDOW",
                description = "Required to render your custom VOLUME OS panel, RGB edge overlays, and interactive sliders over any app.",
                status = if (overlayGranted) PermissionStatus.GRANTED else PermissionStatus.NOT_GRANTED,
                isRequiredForOverlay = true,
                isOptional = false,
                dependencyNote = if (overlayGranted) {
                    "Custom volume panel & floating edge handle are ready."
                } else {
                    "Without this permission, the system-wide overlay cannot appear over other apps. In-app controls & home widgets still work."
                },
                manualInstructions = "${profile.overlayGuidance} Path: Settings > Apps > VOLUME OS > Display over other apps."
            ),
            PermissionItemState(
                id = PermissionId.NOTIFICATIONS,
                title = "Notifications",
                permissionName = "android.permission.POST_NOTIFICATIONS",
                description = "Shows the lightweight quick-trigger status notification while the custom overlay service is active on Android 13+.",
                status = notifStatus,
                isRequiredForOverlay = false,
                isOptional = true,
                dependencyNote = if (notifStatus == PermissionStatus.GRANTED || notifStatus == PermissionStatus.NOT_REQUIRED) {
                    "Overlay service notifications enabled."
                } else {
                    "Main volume controls and widgets still work normally if denied."
                },
                manualInstructions = "Open Settings > Apps > VOLUME OS > Notifications and enable notifications."
            ),
            PermissionItemState(
                id = PermissionId.DND_POLICY,
                title = "Do Not Disturb Policy Access",
                permissionName = "android.permission.ACCESS_NOTIFICATION_POLICY",
                description = "Allows Sound / Vibrate / Silent ringer mode shortcuts to toggle Silent mode without Android security blocks.",
                status = if (dndGranted) PermissionStatus.GRANTED else PermissionStatus.NOT_GRANTED,
                isRequiredForOverlay = false,
                isOptional = true,
                dependencyNote = if (dndGranted) {
                    "Silent & Do Not Disturb mode shortcuts are unlocked."
                } else {
                    "Media & Alarm sliders still work; Silent toggle prompts for DND access."
                },
                manualInstructions = "Open Settings > Sound & vibration / Apps > Special access > Do Not Disturb access > VOLUME OS."
            ),
            PermissionItemState(
                id = PermissionId.BATTERY_OPTIMIZATION,
                title = "Battery & Background Optimization",
                permissionName = "Manufacturer Background Execution",
                description = "Helps keep the custom volume panel and floating handle responsive on ${profile.family.displayName} without aggressive killing.",
                status = if (batteryIgnored) PermissionStatus.GRANTED else PermissionStatus.NOT_GRANTED,
                isRequiredForOverlay = false,
                isOptional = true,
                dependencyNote = if (batteryIgnored) {
                    "Unrestricted battery mode detected."
                } else {
                    "Optional. On ${profile.family.displayName}, restricting background battery may close the floating overlay handle."
                },
                manualInstructions = profile.backgroundGuidance
            ),
            PermissionItemState(
                id = PermissionId.AUDIO_CONTROL,
                title = "Android AudioManager Streams",
                permissionName = "android.media.AudioManager",
                description = "Direct system volume control across $streamCount supported audio streams (Media, Ring, Notification, Alarm, System, Voice Call).",
                status = PermissionStatus.GRANTED,
                isRequiredForOverlay = false,
                isOptional = false,
                dependencyNote = "Active via official Android AudioManager APIs (no special runtime permission required).",
                manualInstructions = "Managed automatically by Android OS.",
                canOpenSystemSettings = false
            ),
            PermissionItemState(
                id = PermissionId.INTERNET,
                title = "Internet & Cloud Sync",
                permissionName = "android.permission.INTERNET",
                description = "Powers Google Sign-In, Personal Cloud Theme Library, Community Store downloads, and cross-device sync.",
                status = if (online) PermissionStatus.GRANTED else PermissionStatus.NOT_GRANTED,
                isRequiredForOverlay = false,
                isOptional = true,
                dependencyNote = if (online) {
                    "Connected — cloud library & community marketplace available."
                } else {
                    "Offline mode — all 36 built-in themes, Theme Studio, cached themes, and real volume controls remain available."
                },
                manualInstructions = "Connect to Wi-Fi or mobile data to sync cloud themes.",
                canOpenSystemSettings = true
            ),
            PermissionItemState(
                id = PermissionId.PHOTO_PICKER,
                title = "Zero-Permission Photo Picker",
                permissionName = "ActivityResultContracts.PickVisualMedia",
                description = "Lets you pick profile avatars or custom artwork safely without broad storage permissions.",
                status = PermissionStatus.GRANTED,
                isRequiredForOverlay = false,
                isOptional = true,
                dependencyNote = "Uses Android Photo Picker — zero storage permissions requested.",
                manualInstructions = "Handled automatically by Android system Photo Picker.",
                canOpenSystemSettings = false
            ),
            PermissionItemState(
                id = PermissionId.BOOT_STARTUP,
                title = "Restore Preferences on Boot",
                permissionName = "android.permission.RECEIVE_BOOT_COMPLETED",
                description = "Restores your selected theme preferences and overlay trigger after device restart when 'Start on Boot' is enabled.",
                status = PermissionStatus.GRANTED,
                isRequiredForOverlay = false,
                isOptional = true,
                dependencyNote = "Declared in manifest. Some OEMs require manual Auto-launch approval in Settings.",
                manualInstructions = profile.backgroundGuidance
            ),
            PermissionItemState(
                id = PermissionId.ACCESSIBILITY_INFO,
                title = "Hardware Volume Key Replacement (Optional)",
                permissionName = "VOLUME OS Volume Button Listener",
                description = "Optional opt-in service that intercepts ONLY Volume Up/Down key presses so your chosen VOLUME OS theme replaces the default phone volume panel.",
                status = if (hasAccessibilityVolumeServiceEnabled()) PermissionStatus.GRANTED else PermissionStatus.NOT_GRANTED,
                isRequiredForOverlay = false,
                isOptional = true,
                dependencyNote = if (hasAccessibilityVolumeServiceEnabled()) {
                    "Active — physical volume buttons now open your custom VOLUME OS panel instead of the stock slider."
                } else {
                    "Optional. Without this, pressing physical volume buttons shows the system slider alongside your custom overlay. Zero screen reading or data collection."
                },
                manualInstructions = "Settings > Accessibility > Downloaded apps > VOLUME OS Hardware Volume Panel > Turn ON (requires Display Over Other Apps).",
                canOpenSystemSettings = true
            )
        )
    }

    fun openOverlaySettings(): Boolean {
        val pkgUri = Uri.parse("package:${appContext.packageName}")
        val overlayIntent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkgUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startIntentSafely(overlayIntent) || openAppDetailsSettings()
    }

    fun openNotificationSettings(): Boolean {
        val notifIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, appContext.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startIntentSafely(notifIntent) || openAppDetailsSettings()
    }

    fun openDndPolicySettings(): Boolean {
        val dndIntent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startIntentSafely(dndIntent) || openAppDetailsSettings()
    }

    fun openBatteryOptimizationSettings(): Boolean {
        val batteryIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startIntentSafely(batteryIntent) || openAppDetailsSettings()
    }

    fun openWirelessSettings(): Boolean {
        val netIntent = Intent(Settings.ACTION_WIRELESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startIntentSafely(netIntent)
    }

    fun openOemAutoStartOrAppSettings(): Boolean {
        val oemIntent = resolveOemAutoStartIntent()
        return if (oemIntent != null && startIntentSafely(oemIntent)) {
            true
        } else {
            openAppDetailsSettings()
        }
    }

    fun openAccessibilitySettings(): Boolean {
        val accIntent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startIntentSafely(accIntent) || openAppDetailsSettings()
    }

    fun openAppDetailsSettings(): Boolean {
        val details = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", appContext.packageName, null)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startIntentSafely(details)
    }

    private fun resolveOemAutoStartIntent(): Intent? {
        val candidates = listOf(
            ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
            ComponentName("com.oplus.safecenter", "com.oplus.safecenter.permission.startup.StartupAppListActivity"),
            ComponentName("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity"),
            ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
            ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"),
            ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
            ComponentName("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity")
        )
        val pm = appContext.packageManager
        for (cn in candidates) {
            val intent = Intent().setComponent(cn).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val resolved = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            if (resolved != null) return intent
        }
        return null
    }

    private fun startIntentSafely(intent: Intent): Boolean {
        return try {
            val resolved = appContext.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            if (resolved != null) {
                appContext.startActivity(intent)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }
}
