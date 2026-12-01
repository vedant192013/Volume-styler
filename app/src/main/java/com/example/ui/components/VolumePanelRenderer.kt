package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RingVolume
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PanelOrientation
import com.example.data.model.PanelShape
import com.example.data.model.RgbAnimationMode
import com.example.data.model.RingerModeOption
import com.example.data.model.SliderShape
import com.example.data.model.ThemeFontStyle
import com.example.data.model.ThemeStylePreset
import com.example.data.model.VolumeSnapshot
import com.example.data.model.VolumeStreamType
import com.example.data.model.VolumeTheme
import com.example.data.model.VolumeThemeConfig
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PlusJakartaFamily
import com.example.ui.theme.SpaceGroteskFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VolumePanelPreview(
    theme: VolumeTheme,
    volumeSnapshot: VolumeSnapshot,
    onStreamFractionChange: (VolumeStreamType, Float) -> Unit,
    onToggleMute: (VolumeStreamType) -> Unit,
    onSelectRingerMode: (RingerModeOption) -> Unit,
    modifier: Modifier = Modifier,
    compactPreviewOnly: Boolean = false,
    phoneSliderMode: Boolean = false,
    primaryStream: VolumeStreamType = VolumeStreamType.MEDIA,
    animationsEnabled: Boolean = true,
    onOpenSettingsClick: (() -> Unit)? = null,
    onUserInteraction: (() -> Unit)? = null
) {
    val cfg = theme.config
    var expanded by remember(theme.id, cfg.expandableByDefault, phoneSliderMode) {
        mutableStateOf(cfg.expandableByDefault && !compactPreviewOnly && !phoneSliderMode)
    }

    val fontFamily = remember(cfg.fontStyle) {
        when (cfg.fontStyle) {
            ThemeFontStyle.SPACE_GROTESK -> SpaceGroteskFamily
            ThemeFontStyle.PLUS_JAKARTA -> PlusJakartaFamily
            ThemeFontStyle.JETBRAINS_MONO -> JetBrainsMonoFamily
            ThemeFontStyle.OUTFIT -> OutfitFamily
        }
    }

    val cornerRadius = remember(cfg.panelShape) {
        when (cfg.panelShape) {
            PanelShape.SHARP -> 6.dp
            PanelShape.ROUNDED -> 24.dp
            PanelShape.SQUIRCLE -> 30.dp
            PanelShape.PILL -> 36.dp
            PanelShape.CAPSULE -> 42.dp
        }
    }

    val baseBg = remember(cfg.backgroundColorHex, cfg.backgroundBrightness, cfg.backgroundSaturation) {
        adjustColorHsv(
            VolumeThemeConfig.parseColor(cfg.backgroundColorHex, Color(0xFF121826)),
            cfg.backgroundBrightness / 100f,
            cfg.backgroundSaturation / 100f
        )
    }
    val gradStart = remember(cfg.gradientStartHex, cfg.backgroundBrightness, cfg.backgroundSaturation) {
        adjustColorHsv(
            VolumeThemeConfig.parseColor(cfg.gradientStartHex, baseBg),
            cfg.backgroundBrightness / 100f,
            cfg.backgroundSaturation / 100f
        )
    }
    val gradEnd = remember(cfg.gradientEndHex, cfg.backgroundBrightness, cfg.backgroundSaturation) {
        adjustColorHsv(
            VolumeThemeConfig.parseColor(cfg.gradientEndHex, baseBg),
            cfg.backgroundBrightness / 100f,
            cfg.backgroundSaturation / 100f
        )
    }

    val bgAlpha = (cfg.backgroundOpacity / 100f).coerceIn(0f, 1f)
    val glassFactor = (cfg.glassTransparency / 100f).coerceIn(0f, 1f)
    val borderColor = VolumeThemeConfig.parseColor(cfg.borderColorHex, Color.White)
        .copy(alpha = (cfg.borderOpacity / 100f).coerceIn(0f, 1f))
    val sliderFill = VolumeThemeConfig.parseColor(cfg.sliderFillHex, Color(0xFF00E5FF))
        .copy(alpha = (cfg.sliderFillOpacity / 100f).coerceIn(0.05f, 1f))
    val sliderTrack = VolumeThemeConfig.parseColor(cfg.sliderTrackHex, Color(0xFF2A3448))
        .copy(alpha = (cfg.sliderTrackOpacity / 100f).coerceIn(0.05f, 1f))
    val iconColor = VolumeThemeConfig.parseColor(cfg.iconColorHex, Color.White)
        .copy(alpha = (cfg.iconOpacity / 100f).coerceIn(0.1f, 1f))
    val textColor = VolumeThemeConfig.parseColor(cfg.textColorHex, Color.White)

    // RGB animation clock (battery-efficient single infinite transition when rgbEnabled)
    val infiniteTransition = rememberInfiniteTransition(label = "rgb_edge")
    val speedDuration = ((4200f / (cfg.rgbSpeed / 10f).coerceIn(0.2f, 3.0f)).toInt()).coerceIn(600, 14000)
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = speedDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rgb_phase"
    )
    val phase = if (animationsEnabled && cfg.rgbEnabled) animPhase else 0.25f

    val rgbColors = remember(cfg.rgbMode, cfg.rgbPrimaryHex, cfg.rgbSecondaryHex, cfg.rgbBrightness, phase) {
        computeRgbEdgeColors(
            mode = cfg.rgbMode,
            primary = VolumeThemeConfig.parseColor(cfg.rgbPrimaryHex, Color(0xFF00E5FF)),
            secondary = VolumeThemeConfig.parseColor(cfg.rgbSecondaryHex, Color(0xFF7C4DFF)),
            brightness = (cfg.rgbBrightness / 100f).coerceIn(0.1f, 1f),
            phase = phase
        )
    }

    val shadowDp = ((cfg.shadowIntensity / 100f) * 20f).dp
    val streamsToShow = remember(expanded, compactPreviewOnly, phoneSliderMode, primaryStream) {
        when {
            compactPreviewOnly -> listOf(VolumeStreamType.MEDIA, VolumeStreamType.RING)
            expanded -> VolumeStreamType.entries
            phoneSliderMode -> listOf(primaryStream)
            else -> listOf(VolumeStreamType.MEDIA, VolumeStreamType.RING, VolumeStreamType.ALARM)
        }
    }

    val bgBrush = if (cfg.useGradient) {
        Brush.linearGradient(
            colors = listOf(gradStart.copy(alpha = bgAlpha), gradEnd.copy(alpha = bgAlpha))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(baseBg.copy(alpha = bgAlpha), baseBg.copy(alpha = bgAlpha))
        )
    }

    val isNothingCompact = phoneSliderMode && !expanded &&
        (theme.stylePreset == ThemeStylePreset.NOTHING_DOT_MATRIX || theme.stylePreset == ThemeStylePreset.NOTHING_GLYPH)
    val isIosCompact = phoneSliderMode && !expanded &&
        (theme.stylePreset == ThemeStylePreset.IOS_27_CONCEPT ||
            theme.stylePreset == ThemeStylePreset.IOS_LIQUID_GLASS ||
            theme.stylePreset == ThemeStylePreset.IOS_18)

    if (isNothingCompact) {
        val stream = primaryStream
        val info = volumeSnapshot.getStream(stream)
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = {
                    onUserInteraction?.invoke()
                    val nextMode = when (volumeSnapshot.ringerMode) {
                        RingerModeOption.NORMAL -> RingerModeOption.VIBRATE
                        RingerModeOption.VIBRATE -> RingerModeOption.SILENT
                        RingerModeOption.SILENT -> RingerModeOption.NORMAL
                    }
                    onSelectRingerMode(nextMode)
                },
                shape = CircleShape,
                color = baseBg.copy(alpha = bgAlpha),
                modifier = Modifier
                    .size(40.dp)
                    .border(1.dp, borderColor, CircleShape)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = when (volumeSnapshot.ringerMode) {
                            RingerModeOption.NORMAL -> Icons.AutoMirrored.Rounded.VolumeUp
                            RingerModeOption.VIBRATE -> Icons.Rounded.Vibration
                            RingerModeOption.SILENT -> Icons.Rounded.NotificationsOff
                        },
                        contentDescription = "Cycle ringer mode",
                        tint = textColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .shadow(elevation = shadowDp, shape = RoundedCornerShape(cornerRadius), clip = false)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(bgBrush)
                    .border(1.dp, borderColor, RoundedCornerShape(cornerRadius))
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    VerticalThemeSlider(
                        streamType = stream,
                        fraction = info.fraction,
                        percentage = info.percentage,
                        isMuted = info.isMuted,
                        sliderWidth = cfg.sliderThicknessDp.coerceIn(22, 34).dp,
                        sliderHeight = 162.dp,
                        sliderShape = cfg.sliderShape,
                        fillColor = sliderFill,
                        trackColor = sliderTrack,
                        iconColor = iconColor,
                        textColor = textColor,
                        fontFamily = fontFamily,
                        damping = cfg.animationStyle.damping,
                        stiffness = cfg.animationStyle.stiffness,
                        animationsEnabled = animationsEnabled,
                        showLabels = false,
                        onFractionChange = { onStreamFractionChange(stream, it) },
                        onToggleMute = { onToggleMute(stream) }
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Expand panel",
                        tint = iconColor.copy(alpha = 0.72f),
                        modifier = Modifier
                            .size(20.dp)
                            .clickable {
                                onUserInteraction?.invoke()
                                expanded = true
                            }
                    )
                }
            }

            Surface(
                onClick = {
                    onUserInteraction?.invoke()
                    expanded = true
                },
                shape = RoundedCornerShape(50),
                color = baseBg.copy(alpha = bgAlpha),
                modifier = Modifier
                    .width(42.dp)
                    .height(26.dp)
                    .border(1.dp, borderColor, RoundedCornerShape(50))
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Open all sliders",
                        tint = textColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
        return
    }

    if (isIosCompact) {
        val stream = primaryStream
        val info = volumeSnapshot.getStream(stream)
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .shadow(elevation = shadowDp, shape = RoundedCornerShape(cornerRadius), clip = false)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(bgBrush)
            ) {
                if (cfg.glassAppearance || cfg.blurIntensity > 15) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.22f * glassFactor),
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.10f * glassFactor)
                                    )
                                )
                            )
                    )
                }
                VerticalThemeSlider(
                    streamType = stream,
                    fraction = info.fraction,
                    percentage = info.percentage,
                    isMuted = info.isMuted,
                    sliderWidth = cfg.sliderThicknessDp.coerceAtLeast(46).dp,
                    sliderHeight = 192.dp,
                    sliderShape = SliderShape.PILL,
                    fillColor = sliderFill,
                    trackColor = sliderTrack,
                    iconColor = iconColor,
                    textColor = textColor,
                    fontFamily = fontFamily,
                    damping = cfg.animationStyle.damping,
                    stiffness = cfg.animationStyle.stiffness,
                    animationsEnabled = animationsEnabled,
                    showLabels = false,
                    onFractionChange = { onStreamFractionChange(stream, it) },
                    onToggleMute = { onToggleMute(stream) }
                )
                if (cfg.borderThicknessDp > 0 && cfg.borderOpacity > 0) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .border(
                                width = cfg.borderThicknessDp.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(cornerRadius)
                            )
                    )
                }
            }

            Surface(
                onClick = {
                    onUserInteraction?.invoke()
                    expanded = true
                },
                shape = RoundedCornerShape(50),
                color = baseBg.copy(alpha = (bgAlpha + 0.15f).coerceAtMost(0.75f)),
                modifier = Modifier
                    .height(22.dp)
                    .border(1.dp, borderColor.copy(alpha = 0.45f), RoundedCornerShape(50))
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "Expand all volume sliders",
                        tint = textColor.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        return
    }

    val panelModifier = modifier
        .shadow(elevation = shadowDp, shape = RoundedCornerShape(cornerRadius), clip = false)
        .clip(RoundedCornerShape(cornerRadius))
        .background(bgBrush)

    Box(modifier = panelModifier) {
        // Frosted glass sheen + blur simulation layer
        if (cfg.glassAppearance || cfg.blurIntensity > 15) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f * glassFactor),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.06f * glassFactor)
                            )
                        )
                    )
            )
        }

        // Standard border or animated 4-side RGB Edge Glow
        if (cfg.rgbEnabled) {
            val glowAlpha = (cfg.rgbGlowOpacity / 100f).coerceIn(0.1f, 1f)
            val borderPx = cfg.borderThicknessDp.coerceAtLeast(2).dp
            Canvas(modifier = Modifier.matchParentSize()) {
                val radiusPx = cornerRadius.toPx()
                val angle = phase * 2f * PI.toFloat()
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = maxOf(size.width, size.height)
                val start = Offset(cx + cos(angle) * r * 0.6f, cy + sin(angle) * r * 0.6f)
                val end = Offset(cx - cos(angle) * r * 0.6f, cy - sin(angle) * r * 0.6f)
                val brush = Brush.linearGradient(
                    colors = rgbColors.map { it.copy(alpha = glowAlpha) },
                    start = start,
                    end = end
                )
                // Soft outer neon halo
                drawRoundRect(
                    brush = brush,
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(width = (borderPx.toPx() * 2.6f)),
                    alpha = 0.35f * glowAlpha
                )
                // Crisp 4-side RGB edge border
                drawRoundRect(
                    brush = brush,
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(width = borderPx.toPx())
                )
            }
        } else if (cfg.borderThicknessDp > 0 && cfg.borderOpacity > 0) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(
                        width = cfg.borderThicknessDp.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(cornerRadius)
                    )
            )
        }

        // Inner content
        Column(
            modifier = Modifier
                .animateContentSize()
                .padding(horizontal = if (phoneSliderMode && !expanded) 10.dp else 14.dp, vertical = if (phoneSliderMode && !expanded) 12.dp else 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!compactPreviewOnly && (!phoneSliderMode || expanded)) {
                val isNothingStyle = theme.stylePreset == ThemeStylePreset.NOTHING_DOT_MATRIX ||
                    theme.stylePreset == ThemeStylePreset.NOTHING_GLYPH
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isNothingStyle) Arrangement.SpaceBetween else Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isNothingStyle) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF2A2A))
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onOpenSettingsClick != null) {
                            IconButton(
                                onClick = {
                                    onUserInteraction?.invoke()
                                    onOpenSettingsClick()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Volume Settings",
                                    tint = iconColor.copy(alpha = 0.8f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                onUserInteraction?.invoke()
                                expanded = !expanded
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (expanded) "Collapse streams" else "Expand all streams",
                                tint = iconColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            } else if (phoneSliderMode && !expanded) {
                // Compact real-phone-slider top circular ringer mode button
                Surface(
                    onClick = {
                        onUserInteraction?.invoke()
                        val nextMode = when (volumeSnapshot.ringerMode) {
                            RingerModeOption.NORMAL -> RingerModeOption.VIBRATE
                            RingerModeOption.VIBRATE -> RingerModeOption.SILENT
                            RingerModeOption.SILENT -> RingerModeOption.NORMAL
                        }
                        onSelectRingerMode(nextMode)
                    },
                    shape = CircleShape,
                    color = sliderFill,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = when (volumeSnapshot.ringerMode) {
                                RingerModeOption.NORMAL -> Icons.AutoMirrored.Rounded.VolumeUp
                                RingerModeOption.VIBRATE -> Icons.Rounded.Vibration
                                RingerModeOption.SILENT -> Icons.Rounded.NotificationsOff
                            },
                            contentDescription = "Cycle ringer mode",
                            tint = iconTintOverSurface(sliderFill, iconColor),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (cfg.panelOrientation == PanelOrientation.VERTICAL) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(if (compactPreviewOnly) 10.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    streamsToShow.forEach { stream ->
                        val info = volumeSnapshot.getStream(stream)
                        VerticalThemeSlider(
                            streamType = stream,
                            fraction = info.fraction,
                            percentage = info.percentage,
                            isMuted = info.isMuted,
                            sliderWidth = (cfg.sliderThicknessDp * if (compactPreviewOnly) 0.85f else 1f).dp,
                            sliderHeight = when {
                                compactPreviewOnly -> 118.dp
                                phoneSliderMode && !expanded -> 178.dp
                                else -> 164.dp
                            },
                            sliderShape = cfg.sliderShape,
                            fillColor = sliderFill,
                            trackColor = sliderTrack,
                            iconColor = iconColor,
                            textColor = textColor,
                            fontFamily = fontFamily,
                            damping = cfg.animationStyle.damping,
                            stiffness = cfg.animationStyle.stiffness,
                            animationsEnabled = animationsEnabled,
                            showLabels = !(phoneSliderMode && !expanded),
                            onFractionChange = { onStreamFractionChange(stream, it) },
                            onToggleMute = { onToggleMute(stream) }
                        )
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    streamsToShow.forEach { stream ->
                        val info = volumeSnapshot.getStream(stream)
                        HorizontalThemeSlider(
                            streamType = stream,
                            fraction = info.fraction,
                            percentage = info.percentage,
                            isMuted = info.isMuted,
                            sliderHeight = (cfg.sliderThicknessDp * 0.72f).coerceIn(14f, 40f).dp,
                            sliderShape = cfg.sliderShape,
                            fillColor = sliderFill,
                            trackColor = sliderTrack,
                            iconColor = iconColor,
                            textColor = textColor,
                            fontFamily = fontFamily,
                            damping = cfg.animationStyle.damping,
                            stiffness = cfg.animationStyle.stiffness,
                            animationsEnabled = animationsEnabled,
                            onFractionChange = { onStreamFractionChange(stream, it) },
                            onToggleMute = { onToggleMute(stream) }
                        )
                    }
                }
            }

            if (phoneSliderMode && !expanded) {
                Spacer(modifier = Modifier.height(6.dp))
                IconButton(
                    onClick = {
                        onUserInteraction?.invoke()
                        expanded = true
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "Expand all volume sliders",
                        tint = iconColor.copy(alpha = 0.9f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else if (!compactPreviewOnly) {
                Spacer(modifier = Modifier.height(12.dp))
                // Sound profile shortcuts row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RingerModeOption.entries.forEach { option ->
                        val selected = volumeSnapshot.ringerMode == option
                        val chipBg = if (selected) sliderFill.copy(alpha = 0.25f) else sliderTrack.copy(alpha = 0.65f)
                        val chipBorder = if (selected) sliderFill else Color.Transparent
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = chipBg,
                            modifier = Modifier
                                .border(1.dp, chipBorder, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onUserInteraction?.invoke()
                                    onSelectRingerMode(option)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = when (option) {
                                        RingerModeOption.NORMAL -> Icons.AutoMirrored.Rounded.VolumeUp
                                        RingerModeOption.VIBRATE -> Icons.Rounded.Vibration
                                        RingerModeOption.SILENT -> Icons.Rounded.NotificationsOff
                                    },
                                    contentDescription = option.label,
                                    tint = if (selected) sliderFill else iconColor.copy(alpha = 0.8f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = option.label,
                                    color = textColor,
                                    fontFamily = fontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerticalThemeSlider(
    streamType: VolumeStreamType,
    fraction: Float,
    percentage: Int,
    isMuted: Boolean,
    sliderWidth: Dp,
    sliderHeight: Dp,
    sliderShape: SliderShape,
    fillColor: Color,
    trackColor: Color,
    iconColor: Color,
    textColor: Color,
    fontFamily: FontFamily,
    damping: Float,
    stiffness: Float,
    animationsEnabled: Boolean,
    showLabels: Boolean = true,
    onFractionChange: (Float) -> Unit,
    onToggleMute: () -> Unit
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (animationsEnabled) spring(damping, stiffness) else tween(0),
        label = "v_slider_${streamType.name}"
    )

    val corner = when (sliderShape) {
        SliderShape.SQUARE, SliderShape.SEGMENTED -> 6.dp
        SliderShape.ROUNDED -> 14.dp
        SliderShape.EXPRESSIVE_SPLIT -> 12.dp
        SliderShape.PILL, SliderShape.DOTTED -> sliderWidth / 2
    }

    val containerWidth = if (sliderShape == SliderShape.EXPRESSIVE_SPLIT) sliderWidth + 8.dp else sliderWidth

    val latestOnFractionChange by rememberUpdatedState(onFractionChange)
    val latestOnToggleMute by rememberUpdatedState(onToggleMute)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (showLabels) {
            Text(
                text = "$percentage%",
                color = textColor.copy(alpha = 0.85f),
                fontFamily = fontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Box(
            modifier = Modifier
                .width(containerWidth)
                .height(sliderHeight)
                .then(
                    if (sliderShape == SliderShape.EXPRESSIVE_SPLIT) {
                        Modifier
                    } else {
                        Modifier
                            .clip(RoundedCornerShape(corner))
                            .background(trackColor)
                    }
                )
                .pointerInput(streamType) {
                    detectTapGestures { offset ->
                        val f = 1f - (offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                        latestOnFractionChange(f)
                    }
                }
                .pointerInput(streamType) {
                    detectVerticalDragGestures { change, _ ->
                        change.consume()
                        val f = 1f - (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                        latestOnFractionChange(f)
                    }
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            when (sliderShape) {
                SliderShape.EXPRESSIVE_SPLIT -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val trackW = sliderWidth.toPx().coerceAtMost(size.width)
                        val trackLeft = (size.width - trackW) / 2f
                        val handleH = 4.dp.toPx()
                        val gap = 3.dp.toPx()
                        val outerR = minOf(12.dp.toPx(), trackW / 2f)
                        val innerR = 3.dp.toPx()
                        val minCenterY = handleH / 2f + 2.dp.toPx()
                        val maxCenterY = size.height - handleH / 2f - 2.dp.toPx()
                        val handleCenterY = (size.height * (1f - animatedFraction)).coerceIn(minCenterY, maxCenterY)
                        val handleTop = handleCenterY - handleH / 2f
                        val handleBottom = handleCenterY + handleH / 2f

                        val unfilledBottom = (handleTop - gap).coerceAtLeast(0f)
                        if (unfilledBottom > 2f) {
                            val topPath = Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        rect = Rect(trackLeft, 0f, trackLeft + trackW, unfilledBottom),
                                        topLeft = CornerRadius(outerR, outerR),
                                        topRight = CornerRadius(outerR, outerR),
                                        bottomLeft = CornerRadius(innerR, innerR),
                                        bottomRight = CornerRadius(innerR, innerR)
                                    )
                                )
                            }
                            drawPath(topPath, color = trackColor)
                            if (unfilledBottom > 12.dp.toPx()) {
                                drawCircle(
                                    color = fillColor.copy(alpha = 0.85f),
                                    radius = 2.dp.toPx(),
                                    center = Offset(size.width / 2f, 7.dp.toPx())
                                )
                            }
                        }

                        val filledTop = (handleBottom + gap).coerceAtMost(size.height)
                        if (size.height - filledTop > 2f) {
                            val bottomPath = Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        rect = Rect(trackLeft, filledTop, trackLeft + trackW, size.height),
                                        topLeft = CornerRadius(innerR, innerR),
                                        topRight = CornerRadius(innerR, innerR),
                                        bottomLeft = CornerRadius(outerR, outerR),
                                        bottomRight = CornerRadius(outerR, outerR)
                                    )
                                )
                            }
                            drawPath(bottomPath, color = fillColor)
                        }

                        drawRoundRect(
                            color = fillColor,
                            topLeft = Offset(0f, handleTop),
                            size = Size(size.width, handleH),
                            cornerRadius = CornerRadius(handleH / 2f, handleH / 2f)
                        )
                    }
                }
                SliderShape.DOTTED -> {
                    Canvas(modifier = Modifier.fillMaxSize().padding(vertical = 36.dp)) {
                        val dots = 12
                        val activeDots = ((animatedFraction * dots) + 0.35f).toInt().coerceIn(0, dots)
                        val step = size.height / dots
                        val radius = (size.width * 0.16f).coerceIn(2.5.dp.toPx(), 4.dp.toPx())
                        for (i in 0 until dots) {
                            val cy = size.height - (i + 0.5f) * step
                            val isActive = i < activeDots
                            drawCircle(
                                color = if (isActive) fillColor else Color.White.copy(alpha = 0.22f),
                                radius = radius,
                                center = Offset(size.width / 2f, cy)
                            )
                        }
                    }
                }
                SliderShape.SEGMENTED -> {
                    Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                        val segs = 10
                        val activeSegs = (animatedFraction * segs).toInt()
                        val gap = 4.dp.toPx()
                        val segH = (size.height - gap * (segs - 1)) / segs
                        for (i in 0 until segs) {
                            val top = size.height - (i + 1) * segH - i * gap
                            val isActive = i < activeSegs
                            drawRoundRect(
                                color = if (isActive) fillColor else Color.White.copy(alpha = 0.14f),
                                topLeft = Offset(0f, top),
                                size = Size(size.width, segH),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                        }
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(animatedFraction.coerceAtLeast(0.03f))
                            .clip(RoundedCornerShape(corner))
                            .background(fillColor)
                    )
                }
            }

            val iconVisibleOnFill = animatedFraction > 0.22f && sliderShape != SliderShape.DOTTED
            val effectiveIconTint = when {
                sliderShape == SliderShape.DOTTED -> iconTintOverSurface(trackColor, textColor)
                iconVisibleOnFill -> iconTintOverSurface(fillColor, iconColor)
                else -> iconTintOverSurface(trackColor, textColor)
            }

            IconButton(
                onClick = { latestOnToggleMute() },
                modifier = Modifier
                    .padding(bottom = 6.dp)
                    .size(32.dp)
            ) {
                Icon(
                    imageVector = streamIcon(streamType, isMuted),
                    contentDescription = "Toggle ${streamType.label} mute",
                    tint = effectiveIconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (showLabels) {
            Text(
                text = streamType.shortCode,
                color = textColor.copy(alpha = 0.72f),
                fontFamily = fontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun HorizontalThemeSlider(
    streamType: VolumeStreamType,
    fraction: Float,
    percentage: Int,
    isMuted: Boolean,
    sliderHeight: Dp,
    sliderShape: SliderShape,
    fillColor: Color,
    trackColor: Color,
    iconColor: Color,
    textColor: Color,
    fontFamily: FontFamily,
    damping: Float,
    stiffness: Float,
    animationsEnabled: Boolean,
    onFractionChange: (Float) -> Unit,
    onToggleMute: () -> Unit
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (animationsEnabled) spring(damping, stiffness) else tween(0),
        label = "h_slider_${streamType.name}"
    )

    val corner = when (sliderShape) {
        SliderShape.SQUARE, SliderShape.SEGMENTED -> 6.dp
        SliderShape.ROUNDED, SliderShape.EXPRESSIVE_SPLIT -> 10.dp
        SliderShape.PILL, SliderShape.DOTTED -> sliderHeight / 2
    }

    val boxHeight = if (sliderShape == SliderShape.EXPRESSIVE_SPLIT) sliderHeight + 8.dp else sliderHeight

    val latestOnFractionChange by rememberUpdatedState(onFractionChange)
    val latestOnToggleMute by rememberUpdatedState(onToggleMute)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconButton(
            onClick = { latestOnToggleMute() },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = streamIcon(streamType, isMuted),
                contentDescription = "Mute ${streamType.label}",
                tint = textColor.copy(alpha = 0.9f),
                modifier = Modifier.size(18.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(boxHeight)
                .then(
                    if (sliderShape == SliderShape.EXPRESSIVE_SPLIT) {
                        Modifier
                    } else {
                        Modifier
                            .clip(RoundedCornerShape(corner))
                            .background(trackColor)
                    }
                )
                .pointerInput(streamType) {
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        latestOnFractionChange(f)
                    }
                }
                .pointerInput(streamType) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val f = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        latestOnFractionChange(f)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            when (sliderShape) {
                SliderShape.EXPRESSIVE_SPLIT -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val trackH = sliderHeight.toPx().coerceAtMost(size.height)
                        val trackTop = (size.height - trackH) / 2f
                        val handleW = 4.dp.toPx()
                        val gap = 3.dp.toPx()
                        val outerR = minOf(10.dp.toPx(), trackH / 2f)
                        val innerR = 3.dp.toPx()
                        val minCenterX = handleW / 2f + 2.dp.toPx()
                        val maxCenterX = size.width - handleW / 2f - 2.dp.toPx()
                        val handleCenterX = (size.width * animatedFraction).coerceIn(minCenterX, maxCenterX)
                        val handleLeft = handleCenterX - handleW / 2f
                        val handleRight = handleCenterX + handleW / 2f

                        val filledRight = (handleLeft - gap).coerceAtLeast(0f)
                        if (filledRight > 2f) {
                            val leftPath = Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        rect = Rect(0f, trackTop, filledRight, trackTop + trackH),
                                        topLeft = CornerRadius(outerR, outerR),
                                        bottomLeft = CornerRadius(outerR, outerR),
                                        topRight = CornerRadius(innerR, innerR),
                                        bottomRight = CornerRadius(innerR, innerR)
                                    )
                                )
                            }
                            drawPath(leftPath, color = fillColor)
                        }

                        val unfilledLeft = (handleRight + gap).coerceAtMost(size.width)
                        if (size.width - unfilledLeft > 2f) {
                            val rightPath = Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        rect = Rect(unfilledLeft, trackTop, size.width, trackTop + trackH),
                                        topLeft = CornerRadius(innerR, innerR),
                                        bottomLeft = CornerRadius(innerR, innerR),
                                        topRight = CornerRadius(outerR, outerR),
                                        bottomRight = CornerRadius(outerR, outerR)
                                    )
                                )
                            }
                            drawPath(rightPath, color = trackColor)
                            if (size.width - unfilledLeft > 12.dp.toPx()) {
                                drawCircle(
                                    color = fillColor.copy(alpha = 0.85f),
                                    radius = 2.dp.toPx(),
                                    center = Offset(size.width - 7.dp.toPx(), size.height / 2f)
                                )
                            }
                        }

                        drawRoundRect(
                            color = fillColor,
                            topLeft = Offset(handleLeft, 0f),
                            size = Size(handleW, size.height),
                            cornerRadius = CornerRadius(handleW / 2f, handleW / 2f)
                        )
                    }
                }
                SliderShape.DOTTED -> {
                    Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp)) {
                        val dots = 14
                        val active = (animatedFraction * dots).toInt()
                        val step = size.width / dots
                        val radius = (size.height * 0.25f).coerceAtLeast(3f)
                        for (i in 0 until dots) {
                            drawCircle(
                                color = if (i < active) fillColor else Color.White.copy(alpha = 0.16f),
                                radius = radius,
                                center = Offset((i + 0.5f) * step, size.height / 2f)
                            )
                        }
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedFraction.coerceAtLeast(0.03f))
                            .clip(RoundedCornerShape(corner))
                            .background(fillColor)
                    )
                }
            }
        }

        Text(
            text = "$percentage%",
            color = textColor,
            fontFamily = fontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(36.dp)
        )
    }
}

private fun streamIcon(type: VolumeStreamType, muted: Boolean): ImageVector {
    if (muted) return Icons.AutoMirrored.Rounded.VolumeOff
    return when (type) {
        VolumeStreamType.MEDIA -> Icons.Rounded.MusicNote
        VolumeStreamType.RING -> Icons.Rounded.RingVolume
        VolumeStreamType.NOTIFICATION -> Icons.Rounded.Notifications
        VolumeStreamType.ALARM -> Icons.Rounded.Alarm
        VolumeStreamType.SYSTEM -> Icons.Rounded.PhoneAndroid
        VolumeStreamType.VOICE_CALL -> Icons.Rounded.Call
    }
}

private fun iconTintOverSurface(surfaceColor: Color, preferredIconColor: Color): Color {
    val bgLuma = 0.299f * surfaceColor.red + 0.587f * surfaceColor.green + 0.114f * surfaceColor.blue
    val fgLuma = 0.299f * preferredIconColor.red + 0.587f * preferredIconColor.green + 0.114f * preferredIconColor.blue
    return when {
        bgLuma > 0.56f && fgLuma > 0.56f -> Color(0xFF1C1B1F)
        bgLuma <= 0.44f && fgLuma <= 0.44f -> Color(0xFFF8FAFC)
        else -> preferredIconColor
    }
}

fun adjustColorHsv(color: Color, brightnessScale: Float, saturationScale: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(
        android.graphics.Color.argb(
            (color.alpha * 255).toInt(),
            (color.red * 255).toInt(),
            (color.green * 255).toInt(),
            (color.blue * 255).toInt()
        ),
        hsv
    )
    hsv[1] = (hsv[1] * saturationScale).coerceIn(0f, 1f)
    hsv[2] = (hsv[2] * brightnessScale).coerceIn(0f, 1f)
    return Color(android.graphics.Color.HSVToColor((color.alpha * 255).toInt(), hsv))
}

fun computeRgbEdgeColors(
    mode: RgbAnimationMode,
    primary: Color,
    secondary: Color,
    brightness: Float,
    phase: Float
): List<Color> {
    fun scale(c: Color, factor: Float = brightness): Color =
        Color(
            red = (c.red * factor).coerceIn(0f, 1f),
            green = (c.green * factor).coerceIn(0f, 1f),
            blue = (c.blue * factor).coerceIn(0f, 1f),
            alpha = 1f
        )

    return when (mode) {
        RgbAnimationMode.RAINBOW -> List(6) { idx ->
            val hue = ((phase * 360f) + idx * 60f) % 360f
            Color.hsv(hue, 0.95f, brightness)
        }
        RgbAnimationMode.SPECTRUM_FLOW -> List(7) { idx ->
            val hue = ((phase * 360f) + idx * 51f) % 360f
            Color.hsv(hue, 1f, brightness)
        }
        RgbAnimationMode.NEON_PULSE -> {
            val pulse = 0.45f + 0.55f * absSin(phase * PI.toFloat() * 2f)
            listOf(scale(primary, brightness * pulse), scale(secondary, brightness * pulse), scale(primary, brightness * pulse))
        }
        RgbAnimationMode.BREATHING -> {
            val breath = 0.30f + 0.70f * ((sin(phase * 2f * PI.toFloat()) + 1f) / 2f)
            listOf(scale(primary, brightness * breath), scale(primary, brightness * breath * 0.7f))
        }
        RgbAnimationMode.GRADIENT_FLOW -> listOf(
            scale(primary),
            scale(secondary),
            scale(primary),
            scale(secondary)
        )
        RgbAnimationMode.RGB_WAVE -> listOf(
            Color.hsv((phase * 360f) % 360f, 1f, brightness),
            scale(primary),
            Color.hsv(((phase * 360f) + 140f) % 360f, 1f, brightness),
            scale(secondary)
        )
        RgbAnimationMode.STATIC_COLOR -> listOf(scale(primary), scale(primary))
        RgbAnimationMode.DUAL_COLOR -> listOf(scale(primary), scale(primary), scale(secondary), scale(secondary))
        RgbAnimationMode.AURORA -> listOf(
            Color.hsv(155f + 25f * sin(phase * 6.28f), 0.85f, brightness),
            Color.hsv(190f + 20f * cos(phase * 6.28f), 0.9f, brightness),
            Color.hsv(265f + 25f * sin(phase * 6.28f), 0.85f, brightness)
        )
        RgbAnimationMode.COLOR_CYCLING -> {
            val c = Color.hsv((phase * 360f) % 360f, 0.92f, brightness)
            listOf(c, c)
        }
    }
}

private fun absSin(x: Float): Float = kotlin.math.abs(sin(x))
