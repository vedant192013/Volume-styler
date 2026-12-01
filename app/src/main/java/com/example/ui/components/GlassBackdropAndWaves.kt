package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Full-bleed midnight obsidian backdrop with subtle glowing waves tinted by the user's selected app colors.
 * Adapts cleanly when Light Mode is active in settings.
 */
@Composable
fun VolumeOsAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bg = MaterialTheme.colorScheme.background
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val isDark = bg.luminance() < 0.35f
    Box(
        modifier = modifier.background(bg)
    ) {
        if (isDark) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                // Top-right soft primary/secondary glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.20f),
                            secondary.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.85f, h * 0.08f),
                        radius = w * 0.72f
                    ),
                    center = Offset(w * 0.85f, h * 0.08f),
                    radius = w * 0.72f
                )

                // Mid-lower secondary aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            secondary.copy(alpha = 0.17f),
                            primary.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.15f, h * 0.62f),
                        radius = w * 0.78f
                    ),
                    center = Offset(w * 0.15f, h * 0.62f),
                    radius = w * 0.78f
                )

                // Sweeping bottom-right nebula wave
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            lerp(primary, secondary, 0.5f).copy(alpha = 0.16f),
                            secondary.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.9f, h * 0.88f),
                        radius = w * 0.68f
                    ),
                    center = Offset(w * 0.9f, h * 0.88f),
                    radius = w * 0.68f
                )
            }
        }
        content()
    }
}

/**
 * Translucent glass card matching the rounded bordered surfaces in the reference UI.
 */
@Composable
fun GlassSurfaceCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    containerBrush: Brush? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    val primary = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(cornerRadius)
    val defaultBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                lerp(Color(0xD8151B32), primary, 0.05f),
                Color(0xCC0F1426)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.surface,
                MaterialTheme.colorScheme.surface
            )
        )
    }
    val borderBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.13f),
                Color.White.copy(alpha = 0.04f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                MaterialTheme.colorScheme.outline.copy(alpha = 0.20f)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(containerBrush ?: defaultBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

/**
 * Flowing glowing wave ribbon graphic for Active Theme and Preview glass cards,
 * tinted dynamically by the user's selected App Color Theme.
 */
@Composable
fun FlowingNeonWaveCanvas(
    modifier: Modifier = Modifier,
    intensity: Float = 1f
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val mid = lerp(primary, secondary, 0.5f)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val wave1 = Path().apply {
            moveTo(w * 0.28f, h * 1.1f)
            cubicTo(
                w * 0.48f, h * 0.45f,
                w * 0.65f, h * 0.10f,
                w * 1.08f, h * 0.05f
            )
            lineTo(w * 1.08f, h * 1.1f)
            close()
        }
        drawPath(
            path = wave1,
            brush = Brush.linearGradient(
                colors = listOf(
                    primary.copy(alpha = 0f),
                    primary.copy(alpha = 0.42f * intensity),
                    secondary.copy(alpha = 0.52f * intensity)
                ),
                start = Offset(w * 0.3f, h),
                end = Offset(w, 0f)
            )
        )

        val wave2 = Path().apply {
            moveTo(w * 0.38f, h * 1.1f)
            cubicTo(
                w * 0.58f, h * 0.65f,
                w * 0.72f, h * 0.25f,
                w * 1.05f, h * 0.35f
            )
            lineTo(w * 1.05f, h * 1.1f)
            close()
        }
        drawPath(
            path = wave2,
            brush = Brush.linearGradient(
                colors = listOf(
                    primary.copy(alpha = 0.28f * intensity),
                    mid.copy(alpha = 0.40f * intensity),
                    secondary.copy(alpha = 0.48f * intensity)
                ),
                start = Offset(w * 0.4f, h),
                end = Offset(w, h * 0.3f)
            )
        )
    }
}
