package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.OsCollection
import com.example.data.model.PanelOrientation
import com.example.data.model.PanelPosition
import com.example.data.model.PanelShape
import com.example.data.model.PanelSize
import com.example.data.model.RgbAnimationMode
import com.example.data.model.SliderShape
import com.example.data.model.ThemeAnimationStyle
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemeFontStyle
import com.example.data.model.ThemeStylePreset
import com.example.data.model.VolumeTheme
import com.example.data.model.VolumeThemeConfig
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "AiSliderViewModel"

sealed interface AiSliderUiState {
    data object Idle : AiSliderUiState
    data object Loading : AiSliderUiState
    data class Success(
        val theme: VolumeTheme,
        val designNotes: String
    ) : AiSliderUiState
    data class Error(val message: String) : AiSliderUiState
}

class AiSliderViewModel : ViewModel() {

    private val sliderSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "name" to Schema.string("Short, memorable 2-4 word theme title"),
                "description" to Schema.string("Concise 1-sentence description of the volume panel design"),
                "designNotes" to Schema.string("Brief explanation of how the colors, geometry, and motion satisfy the user prompt and requirements"),
                "category" to Schema.enumeration(
                    values = ThemeCategory.entries.map { it.name },
                    description = "Theme category"
                ),
                "stylePreset" to Schema.enumeration(
                    values = ThemeStylePreset.entries.map { it.name },
                    description = "Closest visual preset style"
                ),
                "panelShape" to Schema.enumeration(
                    values = PanelShape.entries.map { it.name },
                    description = "Outer panel corner style"
                ),
                "panelOrientation" to Schema.enumeration(
                    values = PanelOrientation.entries.map { it.name },
                    description = "VERTICAL or HORIZONTAL layout"
                ),
                "panelPosition" to Schema.enumeration(
                    values = PanelPosition.entries.map { it.name },
                    description = "Overlay screen anchor position"
                ),
                "panelSize" to Schema.enumeration(
                    values = PanelSize.entries.map { it.name },
                    description = "Panel scale: COMPACT, STANDARD, or EXPANDED"
                ),
                "sliderShape" to Schema.enumeration(
                    values = SliderShape.entries.map { it.name },
                    description = "Slider bar geometry: PILL, EXPRESSIVE_SPLIT, ROUNDED, SQUARE, SEGMENTED, or DOTTED"
                ),
                "sliderThicknessDp" to Schema.integer("Slider thickness in dp between 14 and 46"),
                "backgroundColorHex" to Schema.string("6-digit hex color like #101624"),
                "gradientStartHex" to Schema.string("6-digit hex color for gradient start"),
                "gradientEndHex" to Schema.string("6-digit hex color for gradient end"),
                "useGradient" to Schema.boolean("True to blend gradientStartHex to gradientEndHex"),
                "backgroundOpacity" to Schema.integer("Background opacity percentage between 28 and 100"),
                "blurIntensity" to Schema.integer("Frosted blur intensity between 0 and 100"),
                "glassTransparency" to Schema.integer("Glass highlight sheen between 0 and 100"),
                "borderColorHex" to Schema.string("6-digit hex color for panel border"),
                "borderOpacity" to Schema.integer("Border opacity percentage between 0 and 100"),
                "borderThicknessDp" to Schema.integer("Border thickness in dp between 0 and 4"),
                "sliderFillHex" to Schema.string("High-contrast 6-digit hex color for active slider fill"),
                "sliderTrackHex" to Schema.string("6-digit hex color for inactive slider track"),
                "iconColorHex" to Schema.string("Legible 6-digit hex color for volume icons"),
                "textColorHex" to Schema.string("Legible 6-digit hex color for labels and percentage readout"),
                "fontStyle" to Schema.enumeration(
                    values = ThemeFontStyle.entries.map { it.name },
                    description = "Typography family"
                ),
                "animationStyle" to Schema.enumeration(
                    values = ThemeAnimationStyle.entries.map { it.name },
                    description = "Motion physics preset"
                ),
                "rgbEnabled" to Schema.boolean("Enable animated 4-side RGB edge lighting"),
                "rgbMode" to Schema.enumeration(
                    values = RgbAnimationMode.entries.map { it.name },
                    description = "RGB edge animation mode"
                ),
                "rgbPrimaryHex" to Schema.string("6-digit hex color for primary RGB edge glow"),
                "rgbSecondaryHex" to Schema.string("6-digit hex color for secondary RGB edge glow"),
                "rgbSpeed" to Schema.integer("RGB speed multiplier integer between 4 and 26"),
                "darkPanelMode" to Schema.boolean("True for dark panel surface, false for light panel surface"),
                "glassAppearance" to Schema.boolean("True for translucent glass overlay sheen")
            )
        )
    }

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = sliderSchema
                temperature = 0.85f
            },
            systemInstruction = content {
                text(
                    "You are the lead UI/UX designer for VOLUME OS, an Android custom volume panel styler. " +
                        "Given a user prompt and explicit design requirements, produce a cohesive, visually striking, " +
                        "high-contrast VolumeTheme configuration JSON matching the schema strictly. " +
                        "Ensure iconColorHex, textColorHex, and sliderFillHex always remain legible against " +
                        "backgroundColorHex and gradientStartHex/gradientEndHex. " +
                        "Honor every user requirement (such as orientation, slider shape, RGB edge glow, glass opacity, " +
                        "or dark/light surface) faithfully."
                )
            }
        )
    }

    private val _uiState = MutableStateFlow<AiSliderUiState>(AiSliderUiState.Idle)
    val uiState: StateFlow<AiSliderUiState> = _uiState.asStateFlow()

    fun generateSlider(
        prompt: String,
        requirements: String,
        selectedQuickRequirements: Set<String>
    ) {
        val cleanPrompt = prompt.trim()
        val cleanReqs = requirements.trim()
        if (cleanPrompt.isEmpty() && cleanReqs.isEmpty() && selectedQuickRequirements.isEmpty()) {
            _uiState.value = AiSliderUiState.Error("Enter a style prompt or requirements first.")
            return
        }

        val combinedRequirements = buildList {
            if (selectedQuickRequirements.isNotEmpty()) {
                add("Quick tags: ${selectedQuickRequirements.joinToString(", ")}")
            }
            if (cleanReqs.isNotEmpty()) {
                add("User requirements: $cleanReqs")
            }
        }.joinToString("\n")

        val fullPrompt = buildString {
            appendLine("Design a custom Android volume slider theme for VOLUME OS.")
            if (cleanPrompt.isNotEmpty()) {
                appendLine("Creative style prompt: $cleanPrompt")
            }
            if (combinedRequirements.isNotEmpty()) {
                appendLine(combinedRequirements)
            }
            appendLine("Return balanced hex colors, clear contrast, and tailored slider proportions.")
        }

        viewModelScope.launch {
            _uiState.value = AiSliderUiState.Loading
            try {
                val response = withTimeout(60_000L) {
                    model.generateContent(fullPrompt)
                }
                val jsonText = response.text
                if (jsonText.isNullOrBlank()) {
                    _uiState.value = AiSliderUiState.Error("Gemini returned an empty response. Please try again.")
                    return@launch
                }

                val parsed = parseThemeFromJson(jsonText)
                _uiState.value = AiSliderUiState.Success(
                    theme = parsed.first,
                    designNotes = parsed.second
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI slider generation timed out", e)
                _uiState.value = AiSliderUiState.Error(
                    "Generation timed out after 60 seconds. Check your connection and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI slider generation failed", e)
                _uiState.value = AiSliderUiState.Error(
                    e.localizedMessage ?: "Unable to generate slider with Gemini."
                )
            }
        }
    }

    fun clearError() {
        if (_uiState.value is AiSliderUiState.Error) {
            _uiState.value = AiSliderUiState.Idle
        }
    }

    private fun parseThemeFromJson(jsonText: String): Pair<VolumeTheme, String> {
        val obj = JSONObject(jsonText)

        fun <T : Enum<T>> enumOrDefault(values: Array<T>, key: String, fallback: T): T {
            val raw = obj.optString(key, "")
            return values.firstOrNull { it.name == raw } ?: fallback
        }

        val category = enumOrDefault(ThemeCategory.entries.toTypedArray(), "category", ThemeCategory.CUSTOM)
        val stylePreset = enumOrDefault(ThemeStylePreset.entries.toTypedArray(), "stylePreset", ThemeStylePreset.ANDROID_17_CONCEPT)
        val rgbEnabled = obj.optBoolean("rgbEnabled", false)

        val collection = when {
            category == ThemeCategory.IOS -> OsCollection.APPLE
            category == ThemeCategory.SAMSUNG -> OsCollection.SAMSUNG
            category == ThemeCategory.GAMING || category == ThemeCategory.RGB || rgbEnabled -> OsCollection.GAMING_CREATIVE
            category == ThemeCategory.ANDROID || category == ThemeCategory.MATERIAL -> OsCollection.ANDROID_GOOGLE
            else -> OsCollection.CONCEPT
        }

        val config = VolumeThemeConfig(
            backgroundOpacity = obj.optInt("backgroundOpacity", 84).coerceIn(28, 100),
            blurIntensity = obj.optInt("blurIntensity", 55).coerceIn(0, 100),
            backgroundColorHex = VolumeThemeConfig.sanitizeHex(obj.optString("backgroundColorHex"), "#121826"),
            gradientStartHex = VolumeThemeConfig.sanitizeHex(obj.optString("gradientStartHex"), "#121826"),
            gradientEndHex = VolumeThemeConfig.sanitizeHex(obj.optString("gradientEndHex"), "#1D263B"),
            useGradient = obj.optBoolean("useGradient", true),
            glassTransparency = obj.optInt("glassTransparency", 48).coerceIn(0, 100),
            borderColorHex = VolumeThemeConfig.sanitizeHex(obj.optString("borderColorHex"), "#334155"),
            borderOpacity = obj.optInt("borderOpacity", 75).coerceIn(0, 100),
            borderThicknessDp = obj.optInt("borderThicknessDp", 1).coerceIn(0, 4),
            sliderThicknessDp = obj.optInt("sliderThicknessDp", 34).coerceIn(12, 48),
            sliderShape = enumOrDefault(SliderShape.entries.toTypedArray(), "sliderShape", SliderShape.PILL),
            sliderFillHex = VolumeThemeConfig.sanitizeHex(obj.optString("sliderFillHex"), "#00E5FF"),
            sliderTrackHex = VolumeThemeConfig.sanitizeHex(obj.optString("sliderTrackHex"), "#2A3448"),
            iconColorHex = VolumeThemeConfig.sanitizeHex(obj.optString("iconColorHex"), "#FFFFFF"),
            textColorHex = VolumeThemeConfig.sanitizeHex(obj.optString("textColorHex"), "#F8FAFC"),
            fontStyle = enumOrDefault(ThemeFontStyle.entries.toTypedArray(), "fontStyle", ThemeFontStyle.SPACE_GROTESK),
            animationStyle = enumOrDefault(ThemeAnimationStyle.entries.toTypedArray(), "animationStyle", ThemeAnimationStyle.SPRING),
            rgbEnabled = rgbEnabled,
            rgbMode = enumOrDefault(RgbAnimationMode.entries.toTypedArray(), "rgbMode", RgbAnimationMode.GRADIENT_FLOW),
            rgbPrimaryHex = VolumeThemeConfig.sanitizeHex(obj.optString("rgbPrimaryHex"), "#00E5FF"),
            rgbSecondaryHex = VolumeThemeConfig.sanitizeHex(obj.optString("rgbSecondaryHex"), "#7C4DFF"),
            rgbSpeed = obj.optInt("rgbSpeed", 10).coerceIn(4, 26),
            panelOrientation = enumOrDefault(PanelOrientation.entries.toTypedArray(), "panelOrientation", PanelOrientation.VERTICAL),
            panelShape = enumOrDefault(PanelShape.entries.toTypedArray(), "panelShape", PanelShape.ROUNDED),
            panelPosition = enumOrDefault(PanelPosition.entries.toTypedArray(), "panelPosition", PanelPosition.RIGHT),
            panelSize = enumOrDefault(PanelSize.entries.toTypedArray(), "panelSize", PanelSize.STANDARD),
            darkPanelMode = obj.optBoolean("darkPanelMode", true),
            glassAppearance = obj.optBoolean("glassAppearance", true)
        )

        val name = obj.optString("name", "AI Custom Slider").trim().ifBlank { "AI Custom Slider" }.take(60)
        val description = obj.optString("description", "Custom volume slider generated with Gemini").trim()
            .ifBlank { "Custom volume slider generated with Gemini" }.take(260)
        val designNotes = obj.optString("designNotes", "Configured automatically from your prompt and requirements.").trim()
            .ifBlank { "Configured automatically from your prompt and requirements." }

        val theme = VolumeTheme(
            id = "ai_${UUID.randomUUID().toString().replace("-", "").take(10)}",
            name = name,
            description = description,
            category = category,
            osCollection = collection,
            stylePreset = stylePreset,
            conceptTheme = true,
            exclusiveBadge = "AI",
            creatorName = "Gemini AI Designer",
            sourceType = "PERSONAL",
            config = config
        )
        return theme to designNotes
    }
}
