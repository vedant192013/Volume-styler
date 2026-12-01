package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.AppColorPreset
import com.example.data.model.VolumeThemeConfig

private fun buildDarkColorScheme(primary: Color, secondary: Color) = darkColorScheme(
    primary = primary,
    onPrimary = if (primary.luminance() > 0.55f) Color(0xFF06131E) else Color.White,
    primaryContainer = lerp(ObsidianBg, primary, 0.28f),
    onPrimaryContainer = lerp(primary, Color.White, 0.72f),
    secondary = secondary,
    onSecondary = if (secondary.luminance() > 0.55f) Color(0xFF0A1020) else Color.White,
    secondaryContainer = lerp(ObsidianSurface, secondary, 0.42f),
    onSecondaryContainer = Color.White,
    tertiary = NeonMint,
    onTertiary = Color(0xFF00210E),
    background = ObsidianBg,
    onBackground = Color(0xFFF8FAFC),
    surface = ObsidianSurface,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = Color(0xFF94A3C0),
    outline = ObsidianOutline,
    error = NeonCoral,
    onError = Color.White
)

private fun buildLightColorScheme(primary: Color, secondary: Color) = lightColorScheme(
    primary = primary,
    onPrimary = Color.White,
    primaryContainer = lerp(Color.White, primary, 0.18f),
    onPrimaryContainer = lerp(primary, Color.Black, 0.65f),
    secondary = secondary,
    onSecondary = Color.White,
    secondaryContainer = lerp(Color.White, secondary, 0.20f),
    onSecondaryContainer = lerp(secondary, Color.Black, 0.65f),
    tertiary = Color(0xFF007A43),
    onTertiary = Color.White,
    background = LightBg,
    onBackground = Color(0xFF0F172A),
    surface = LightSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF475569),
    outline = LightOutline,
    error = Color(0xFFDC2626),
    onError = Color.White
)

val VolumeOsShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun VolumeOsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    colorPreset: AppColorPreset = AppColorPreset.CYBER_NEON,
    customAccentHex: String? = null,
    content: @Composable () -> Unit
) {
    val customColor = customAccentHex
        ?.takeIf { it.isNotBlank() }
        ?.let { VolumeThemeConfig.parseColor(it, CyberCyan) }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> {
            val primary = customColor ?: VolumeThemeConfig.parseColor(colorPreset.primaryHex, CyberCyan)
            val secondary = customColor?.let { lerp(it, ElectricViolet, 0.45f) }
                ?: VolumeThemeConfig.parseColor(colorPreset.secondaryHex, ElectricViolet)
            buildDarkColorScheme(primary, secondary)
        }
        else -> {
            val primary = customColor?.let { lerp(it, Color.Black, 0.25f) }
                ?: VolumeThemeConfig.parseColor(colorPreset.lightPrimaryHex, LightPrimary)
            val secondary = customColor?.let { lerp(it, LightSecondary, 0.45f) }
                ?: VolumeThemeConfig.parseColor(colorPreset.lightSecondaryHex, LightSecondary)
            buildLightColorScheme(primary, secondary)
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VolumeOsTypography,
        shapes = VolumeOsShapes,
        content = content
    )
}
