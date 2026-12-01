package com.example.data.model

import androidx.compose.ui.graphics.Color
import org.json.JSONObject

enum class PanelShape(val label: String) {
    ROUNDED("Rounded"),
    PILL("Pill"),
    SHARP("Sharp"),
    SQUIRCLE("Squircle"),
    CAPSULE("Capsule")
}

enum class PanelOrientation(val label: String) {
    VERTICAL("Vertical"),
    HORIZONTAL("Horizontal")
}

enum class PanelPosition(val label: String) {
    RIGHT("Right Edge"),
    LEFT("Left Edge"),
    TOP("Top"),
    BOTTOM("Bottom"),
    CENTER("Center")
}

enum class PanelSize(val label: String, val widthScale: Float) {
    COMPACT("Compact", 0.86f),
    STANDARD("Standard", 1.0f),
    EXPANDED("Expanded", 1.15f)
}

enum class SliderShape(val label: String) {
    PILL("Pill"),
    EXPRESSIVE_SPLIT("M3 Expressive"),
    ROUNDED("Rounded"),
    SQUARE("Sharp"),
    SEGMENTED("Segmented"),
    DOTTED("Dot Matrix")
}

enum class ThemeFontStyle(val label: String) {
    SPACE_GROTESK("Space Grotesk"),
    PLUS_JAKARTA("Plus Jakarta"),
    JETBRAINS_MONO("JetBrains Mono"),
    OUTFIT("Outfit")
}

enum class ThemeAnimationStyle(val label: String, val damping: Float, val stiffness: Float) {
    SPRING("Expressive Spring", 0.68f, 420f),
    SMOOTH("Silky Smooth", 0.92f, 260f),
    SNAPPY("Snappy OS", 0.82f, 650f),
    BOUNCE("Playful Bounce", 0.52f, 380f),
    LINEAR("Direct Linear", 1.0f, 900f)
}

enum class RgbAnimationMode(val label: String, val description: String) {
    RAINBOW("Rainbow", "Full 360-degree prism sweep around all four edges"),
    NEON_PULSE("Neon Pulse", "High-contrast rhythmic neon brightness pulse"),
    BREATHING("Breathing", "Calm organic inhale-exhale edge luminance"),
    GRADIENT_FLOW("Gradient Flow", "Smooth dual-hue liquid rotation along borders"),
    RGB_WAVE("RGB Wave", "Traveling wave crest sweeping corner to corner"),
    STATIC_COLOR("Static Color", "Clean constant neon edge glow"),
    DUAL_COLOR("Dual Color", "Split two-tone edge contrast with smooth blend"),
    AURORA("Aurora", "Northern lights cyan, emerald, and violet shimmer"),
    COLOR_CYCLING("Color Cycling", "Synchronized hue transition across entire frame"),
    SPECTRUM_FLOW("Spectrum Flow", "High-energy multi-stop studio spectrum")
}

enum class ThemeCategory(val label: String) {
    IOS("iOS"),
    SAMSUNG("Samsung"),
    ANDROID("Android"),
    MATERIAL("Material Design"),
    GAMING("Gaming"),
    RGB("RGB"),
    MINIMAL("Minimal"),
    TRANSPARENT("Transparent"),
    CREATIVE("Creative"),
    CUSTOM("Custom")
}

enum class OsCollection(val label: String) {
    ALL("All"),
    APPLE("Apple"),
    SAMSUNG("Samsung"),
    ANDROID_GOOGLE("Android & Google"),
    OTHER_OS("Other OS"),
    GAMING_CREATIVE("Gaming & RGB"),
    CONCEPT("Concept Editions")
}

enum class ThemeStylePreset {
    IOS_18,
    IOS_LIQUID_GLASS,
    IOS_27_CONCEPT,
    MACOS_GLASS,
    ONE_UI_7,
    ONE_UI_8,
    ONE_UI_9_CONCEPT,
    STOCK_ANDROID,
    ANDROID_16_MODERN,
    ANDROID_17_CONCEPT,
    GOOGLE_PIXEL,
    MATERIAL_3_EXPRESSIVE,
    MATERIAL_YOU_DYNAMIC,
    NOTHING_DOT_MATRIX,
    NOTHING_GLYPH,
    XIAOMI_HYPER_OS,
    ONEPLUS_OXYGEN,
    OPPO_COLOR_OS,
    WINDOWS_FLUENT,
    RGB_EDGE_EXCLUSIVE,
    CYBERPUNK_HUD,
    AMOLED_PURE,
    TRANSPARENT_GLASS,
    MINIMAL_LINE,
    RETRO_PIXEL,
    SYNTHWAVE_GRID,
    HOLOGRAPHIC_PRISM
}

data class VolumeThemeConfig(
    val backgroundOpacity: Int = 85,
    val blurIntensity: Int = 55,
    val backgroundColorHex: String = "#121826",
    val gradientStartHex: String = "#121826",
    val gradientEndHex: String = "#1D263B",
    val useGradient: Boolean = true,
    val backgroundBrightness: Int = 100,
    val backgroundSaturation: Int = 100,
    val glassTransparency: Int = 45,
    val borderOpacity: Int = 80,
    val borderThicknessDp: Int = 1,
    val borderColorHex: String = "#334155",
    val rgbGlowOpacity: Int = 85,
    val sliderTrackOpacity: Int = 35,
    val sliderFillOpacity: Int = 100,
    val iconOpacity: Int = 100,
    val shadowIntensity: Int = 50,
    val sliderThicknessDp: Int = 34,
    val sliderShape: SliderShape = SliderShape.PILL,
    val sliderFillHex: String = "#00E5FF",
    val sliderTrackHex: String = "#2A3448",
    val iconColorHex: String = "#FFFFFF",
    val textColorHex: String = "#F8FAFC",
    val fontStyle: ThemeFontStyle = ThemeFontStyle.SPACE_GROTESK,
    val animationStyle: ThemeAnimationStyle = ThemeAnimationStyle.SPRING,
    val hapticEnabled: Boolean = true,
    val rgbEnabled: Boolean = false,
    val rgbMode: RgbAnimationMode = RgbAnimationMode.RAINBOW,
    val rgbBrightness: Int = 90,
    val rgbSpeed: Int = 10, // 2..30 representing 0.2x..3.0x
    val rgbPrimaryHex: String = "#00E5FF",
    val rgbSecondaryHex: String = "#7C4DFF",
    val panelOrientation: PanelOrientation = PanelOrientation.VERTICAL,
    val panelShape: PanelShape = PanelShape.ROUNDED,
    val panelPosition: PanelPosition = PanelPosition.RIGHT,
    val panelSize: PanelSize = PanelSize.STANDARD,
    val darkPanelMode: Boolean = true,
    val glassAppearance: Boolean = true,
    val expandableByDefault: Boolean = false
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "backgroundOpacity" to backgroundOpacity.coerceIn(0, 100),
        "blurIntensity" to blurIntensity.coerceIn(0, 100),
        "backgroundColorHex" to sanitizeHex(backgroundColorHex, "#121826"),
        "gradientStartHex" to sanitizeHex(gradientStartHex, "#121826"),
        "gradientEndHex" to sanitizeHex(gradientEndHex, "#1D263B"),
        "useGradient" to useGradient,
        "backgroundBrightness" to backgroundBrightness.coerceIn(20, 200),
        "backgroundSaturation" to backgroundSaturation.coerceIn(0, 200),
        "glassTransparency" to glassTransparency.coerceIn(0, 100),
        "borderOpacity" to borderOpacity.coerceIn(0, 100),
        "borderThicknessDp" to borderThicknessDp.coerceIn(0, 8),
        "borderColorHex" to sanitizeHex(borderColorHex, "#334155"),
        "rgbGlowOpacity" to rgbGlowOpacity.coerceIn(0, 100),
        "sliderTrackOpacity" to sliderTrackOpacity.coerceIn(0, 100),
        "sliderFillOpacity" to sliderFillOpacity.coerceIn(0, 100),
        "iconOpacity" to iconOpacity.coerceIn(0, 100),
        "shadowIntensity" to shadowIntensity.coerceIn(0, 100),
        "sliderThicknessDp" to sliderThicknessDp.coerceIn(8, 56),
        "sliderShape" to sliderShape.name,
        "sliderFillHex" to sanitizeHex(sliderFillHex, "#00E5FF"),
        "sliderTrackHex" to sanitizeHex(sliderTrackHex, "#2A3448"),
        "iconColorHex" to sanitizeHex(iconColorHex, "#FFFFFF"),
        "textColorHex" to sanitizeHex(textColorHex, "#F8FAFC"),
        "fontStyle" to fontStyle.name,
        "animationStyle" to animationStyle.name,
        "hapticEnabled" to hapticEnabled,
        "rgbEnabled" to rgbEnabled,
        "rgbMode" to rgbMode.name,
        "rgbBrightness" to rgbBrightness.coerceIn(0, 100),
        "rgbSpeed" to rgbSpeed.coerceIn(2, 30),
        "rgbPrimaryHex" to sanitizeHex(rgbPrimaryHex, "#00E5FF"),
        "rgbSecondaryHex" to sanitizeHex(rgbSecondaryHex, "#7C4DFF"),
        "panelOrientation" to panelOrientation.name,
        "panelShape" to panelShape.name,
        "panelPosition" to panelPosition.name,
        "panelSize" to panelSize.name,
        "darkPanelMode" to darkPanelMode,
        "glassAppearance" to glassAppearance,
        "expandableByDefault" to expandableByDefault
    )

    fun toJson(): JSONObject = JSONObject(toFirestoreMap())

    companion object {
        private val HEX_REGEX = Regex("^#[0-9A-Fa-f]{6,8}$")

        fun sanitizeHex(raw: String?, fallback: String): String {
            val cleaned = raw?.trim().orEmpty()
            return if (HEX_REGEX.matches(cleaned)) cleaned else fallback
        }

        fun parseColor(hex: String, fallback: Color = Color(0xFF121826)): Color {
            return try {
                Color(android.graphics.Color.parseColor(sanitizeHex(hex, "#121826")))
            } catch (_: Exception) {
                fallback
            }
        }

        fun fromMap(raw: Map<String, Any?>?): VolumeThemeConfig {
            if (raw == null) return VolumeThemeConfig()
            fun intVal(key: String, def: Int, min: Int, max: Int): Int =
                ((raw[key] as? Number)?.toInt() ?: def).coerceIn(min, max)
            fun boolVal(key: String, def: Boolean): Boolean =
                (raw[key] as? Boolean) ?: def
            fun strVal(key: String): String? = raw[key] as? String

            return VolumeThemeConfig(
                backgroundOpacity = intVal("backgroundOpacity", 85, 0, 100),
                blurIntensity = intVal("blurIntensity", 55, 0, 100),
                backgroundColorHex = sanitizeHex(strVal("backgroundColorHex"), "#121826"),
                gradientStartHex = sanitizeHex(strVal("gradientStartHex"), "#121826"),
                gradientEndHex = sanitizeHex(strVal("gradientEndHex"), "#1D263B"),
                useGradient = boolVal("useGradient", true),
                backgroundBrightness = intVal("backgroundBrightness", 100, 20, 200),
                backgroundSaturation = intVal("backgroundSaturation", 100, 0, 200),
                glassTransparency = intVal("glassTransparency", 45, 0, 100),
                borderOpacity = intVal("borderOpacity", 80, 0, 100),
                borderThicknessDp = intVal("borderThicknessDp", 1, 0, 8),
                borderColorHex = sanitizeHex(strVal("borderColorHex"), "#334155"),
                rgbGlowOpacity = intVal("rgbGlowOpacity", 85, 0, 100),
                sliderTrackOpacity = intVal("sliderTrackOpacity", 35, 0, 100),
                sliderFillOpacity = intVal("sliderFillOpacity", 100, 0, 100),
                iconOpacity = intVal("iconOpacity", 100, 0, 100),
                shadowIntensity = intVal("shadowIntensity", 50, 0, 100),
                sliderThicknessDp = intVal("sliderThicknessDp", 34, 8, 56),
                sliderShape = enumValues<SliderShape>().firstOrNull { it.name == strVal("sliderShape") } ?: SliderShape.PILL,
                sliderFillHex = sanitizeHex(strVal("sliderFillHex"), "#00E5FF"),
                sliderTrackHex = sanitizeHex(strVal("sliderTrackHex"), "#2A3448"),
                iconColorHex = sanitizeHex(strVal("iconColorHex"), "#FFFFFF"),
                textColorHex = sanitizeHex(strVal("textColorHex"), "#F8FAFC"),
                fontStyle = enumValues<ThemeFontStyle>().firstOrNull { it.name == strVal("fontStyle") } ?: ThemeFontStyle.SPACE_GROTESK,
                animationStyle = enumValues<ThemeAnimationStyle>().firstOrNull { it.name == strVal("animationStyle") } ?: ThemeAnimationStyle.SPRING,
                hapticEnabled = boolVal("hapticEnabled", true),
                rgbEnabled = boolVal("rgbEnabled", false),
                rgbMode = enumValues<RgbAnimationMode>().firstOrNull { it.name == strVal("rgbMode") } ?: RgbAnimationMode.RAINBOW,
                rgbBrightness = intVal("rgbBrightness", 90, 0, 100),
                rgbSpeed = intVal("rgbSpeed", 10, 2, 30),
                rgbPrimaryHex = sanitizeHex(strVal("rgbPrimaryHex"), "#00E5FF"),
                rgbSecondaryHex = sanitizeHex(strVal("rgbSecondaryHex"), "#7C4DFF"),
                panelOrientation = enumValues<PanelOrientation>().firstOrNull { it.name == strVal("panelOrientation") } ?: PanelOrientation.VERTICAL,
                panelShape = enumValues<PanelShape>().firstOrNull { it.name == strVal("panelShape") } ?: PanelShape.ROUNDED,
                panelPosition = enumValues<PanelPosition>().firstOrNull { it.name == strVal("panelPosition") } ?: PanelPosition.RIGHT,
                panelSize = enumValues<PanelSize>().firstOrNull { it.name == strVal("panelSize") } ?: PanelSize.STANDARD,
                darkPanelMode = boolVal("darkPanelMode", true),
                glassAppearance = boolVal("glassAppearance", true),
                expandableByDefault = boolVal("expandableByDefault", false)
            )
        }

        fun fromJson(obj: JSONObject): VolumeThemeConfig {
            val map = mutableMapOf<String, Any?>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                map[key] = obj.opt(key)
            }
            return fromMap(map)
        }
    }
}

data class VolumeTheme(
    val id: String,
    val name: String,
    val description: String,
    val category: ThemeCategory,
    val osCollection: OsCollection,
    val stylePreset: ThemeStylePreset,
    val conceptTheme: Boolean = false,
    val exclusiveBadge: String? = null,
    val creatorName: String = "VOLUME OS Studio",
    val sourceType: String = "BUILTIN",
    val config: VolumeThemeConfig = VolumeThemeConfig()
)
