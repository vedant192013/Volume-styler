package com.example.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import com.example.data.audio.VolumeController
import com.example.data.model.VolumeStreamType
import com.example.data.model.WidgetStyleType

abstract class BaseVolumeWidgetProvider(
    private val styleType: WidgetStyleType
) : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id ->
            VolumeWidgetRenderer.updateWidget(context, appWidgetManager, id, styleType)
        }
    }
}

class MinimalVolumeWidgetProvider : BaseVolumeWidgetProvider(WidgetStyleType.MINIMAL)
class Material3VolumeWidgetProvider : BaseVolumeWidgetProvider(WidgetStyleType.MATERIAL_3)
class IosGlassWidgetProvider : BaseVolumeWidgetProvider(WidgetStyleType.IOS_GLASS)
class RgbNeonWidgetProvider : BaseVolumeWidgetProvider(WidgetStyleType.RGB_NEON)
class NothingDotWidgetProvider : BaseVolumeWidgetProvider(WidgetStyleType.NOTHING_DOT)
class SamsungOneUiWidgetProvider : BaseVolumeWidgetProvider(WidgetStyleType.SAMSUNG_ONE_UI)
class PixelVolumeWidgetProvider : BaseVolumeWidgetProvider(WidgetStyleType.PIXEL_VOLUME)
class CompactVolumeWidgetProvider : BaseVolumeWidgetProvider(WidgetStyleType.COMPACT)
class MediaControlWidgetProvider : BaseVolumeWidgetProvider(WidgetStyleType.MEDIA_CONTROL)
class CustomRgbWidgetProvider : BaseVolumeWidgetProvider(WidgetStyleType.CUSTOM_RGB)

class VolumeWidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val controller = VolumeController(context)
        when (intent.action) {
            VolumeWidgetRenderer.ACTION_MEDIA_DOWN ->
                controller.stepVolume(VolumeStreamType.MEDIA, AudioManager.ADJUST_LOWER, haptic = true)
            VolumeWidgetRenderer.ACTION_MEDIA_UP ->
                controller.stepVolume(VolumeStreamType.MEDIA, AudioManager.ADJUST_RAISE, haptic = true)
            VolumeWidgetRenderer.ACTION_MEDIA_MUTE ->
                controller.toggleMute(VolumeStreamType.MEDIA, haptic = true)
            VolumeWidgetRenderer.ACTION_RING_STEP ->
                controller.stepVolume(VolumeStreamType.RING, AudioManager.ADJUST_RAISE, haptic = true)
            VolumeWidgetRenderer.ACTION_ALARM_STEP ->
                controller.stepVolume(VolumeStreamType.ALARM, AudioManager.ADJUST_RAISE, haptic = true)
        }
        VolumeWidgetRenderer.refreshAllWidgets(context)
    }
}
