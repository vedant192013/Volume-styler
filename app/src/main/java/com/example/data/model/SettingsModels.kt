package com.example.data.model

enum class AppThemeMode(val label: String) {
    DARK("Dark Obsidian"),
    LIGHT("Crisp Light"),
    SYSTEM("Follow System")
}

enum class AppColorPreset(
    val label: String,
    val primaryHex: String,
    val secondaryHex: String,
    val lightPrimaryHex: String,
    val lightSecondaryHex: String
) {
    CYBER_NEON("Cyber Neon", "#22D3EE", "#7C4DFF", "#006B82", "#5B35D5"),
    ELECTRIC_BLUE("Electric Blue", "#3B82F6", "#06B6D4", "#1D4ED8", "#0284C7"),
    EMERALD_PULSE("Emerald Pulse", "#10B981", "#14B8A6", "#047857", "#0F766E"),
    CRIMSON_GLOW("Crimson Glow", "#F43F5E", "#FB7185", "#BE123C", "#E11D48"),
    AMETHYST_DREAM("Amethyst", "#A855F7", "#EC4899", "#7E22CE", "#BE185D"),
    SOLAR_AMBER("Solar Gold", "#F59E0B", "#F97316", "#B45309", "#C2410C"),
    SYNTHWAVE("Synthwave", "#EC4899", "#8B5CF6", "#BE185D", "#6D28D9"),
    MONOCHROME("Monochrome", "#E2E8F0", "#94A3B8", "#334155", "#475569")
}

data class AppSettings(
    val customOverlayEnabled: Boolean = false,
    val showFloatingTrigger: Boolean = false,
    val startOnBoot: Boolean = false,
    val panelDurationSeconds: Int = 3,
    val hapticFeedbackEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val animationSpeedMultiplier: Float = 1.0f,
    val appThemeMode: AppThemeMode = AppThemeMode.DARK,
    val appColorPreset: AppColorPreset = AppColorPreset.CYBER_NEON,
    val customAppColorHex: String? = null,
    val useDynamicColors: Boolean = false,
    val defaultThemeId: String = "android_17_concept",
    val cloudAutoSync: Boolean = true,
    val analyticsOptOut: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val permissionWizardCompleted: Boolean = false
)

enum class WidgetStyleType(
    val id: String,
    val title: String,
    val subtitle: String,
    val defaultBgHex: String,
    val defaultAccentHex: String,
    val hasRgbBorder: Boolean = false
) {
    MINIMAL("minimal", "Minimal Volume Widget", "Ultra-clean single-bar quick adjuster", "#141824", "#FFFFFF"),
    MATERIAL_3("material_3", "Material 3 Volume Widget", "Expressive rounded M3 pill controls", "#1B2338", "#7CD4FF"),
    IOS_GLASS("ios_glass", "iOS Glass Widget", "Frosted translucent Apple pill bar", "#1E293B", "#F8FAFC"),
    RGB_NEON("rgb_neon", "RGB Neon Widget", "Animated neon spectrum edge frame", "#090D16", "#00E5FF", true),
    NOTHING_DOT("nothing_dot", "Nothing Dot Widget", "Monochrome dot-matrix N-Dot readout", "#0C0C0E", "#FF2A2A"),
    SAMSUNG_ONE_UI("samsung_one_ui", "Samsung One UI Widget", "Wide squircle top-pill controller", "#171C28", "#3B82F6"),
    PIXEL_VOLUME("pixel_volume", "Pixel Volume Widget", "Soft pastel capsule with stream chips", "#1E1B2E", "#C4B5FD"),
    COMPACT("compact", "Compact Volume Widget", "Space-saving 2x1 quick mute & step", "#111827", "#34D399"),
    MEDIA_CONTROL("media_control", "Media Control Widget", "Media volume + Alarm quick rocker", "#18181B", "#F472B6"),
    CUSTOM_RGB("custom_rgb", "Custom RGB Widget", "User-tinted RGB accent & corner glow", "#0A0F1D", "#A855F7", true)
}

enum class WidgetSizeOption(val label: String) {
    SMALL("Compact (2x1)"),
    MEDIUM("Standard (4x1)"),
    LARGE("Expanded (4x2)")
}

data class WidgetConfig(
    val styleType: WidgetStyleType = WidgetStyleType.MATERIAL_3,
    val sizeOption: WidgetSizeOption = WidgetSizeOption.MEDIUM,
    val accentHex: String = styleType.defaultAccentHex,
    val bgHex: String = styleType.defaultBgHex,
    val opacityPercent: Int = 88
)
