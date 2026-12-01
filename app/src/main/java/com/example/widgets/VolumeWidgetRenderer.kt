package com.example.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.audio.VolumeController
import com.example.data.local.LocalPreferencesRepository
import com.example.data.model.VolumeStreamType
import com.example.data.model.WidgetConfig
import com.example.data.model.WidgetStyleType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

object VolumeWidgetRenderer {

    const val ACTION_MEDIA_DOWN = "com.vedu.volumeos.widget.MEDIA_DOWN"
    const val ACTION_MEDIA_UP = "com.vedu.volumeos.widget.MEDIA_UP"
    const val ACTION_MEDIA_MUTE = "com.vedu.volumeos.widget.MEDIA_MUTE"
    const val ACTION_RING_STEP = "com.vedu.volumeos.widget.RING_STEP"
    const val ACTION_ALARM_STEP = "com.vedu.volumeos.widget.ALARM_STEP"

    fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        styleType: WidgetStyleType
    ) {
        val snapshot = VolumeController(context).readSnapshot()
        val media = snapshot.getStream(VolumeStreamType.MEDIA)
        val ring = snapshot.getStream(VolumeStreamType.RING)

        val config = runBlocking {
            try {
                LocalPreferencesRepository(context).widgetConfigsFlow.first()[styleType]
            } catch (_: Exception) {
                null
            }
        } ?: WidgetConfig(styleType = styleType)

        val views = RemoteViews(context.packageName, R.layout.widget_volume_base)
        views.setTextViewText(R.id.widget_title, styleType.title)
        views.setTextViewText(
            R.id.widget_media_percent,
            if (media.isMuted) "Media Muted" else "Media ${media.percentage}%"
        )
        views.setTextViewText(
            R.id.widget_ring_percent,
            if (ring.isMuted) "Ring Muted" else "Ring ${ring.percentage}%"
        )
        views.setProgressBar(R.id.widget_media_progress, 100, media.percentage, false)

        val bgColor = parseColorWithOpacity(config.bgHex, config.opacityPercent)
        val accentColor = parseColorWithOpacity(config.accentHex, 100)
        views.setInt(R.id.widget_root, "setBackgroundColor", bgColor)
        views.setTextColor(R.id.widget_media_percent, accentColor)
        views.setTextColor(R.id.widget_btn_mute, accentColor)

        views.setOnClickPendingIntent(
            R.id.widget_btn_down,
            actionPendingIntent(context, ACTION_MEDIA_DOWN, appWidgetId * 10 + 1)
        )
        views.setOnClickPendingIntent(
            R.id.widget_btn_up,
            actionPendingIntent(context, ACTION_MEDIA_UP, appWidgetId * 10 + 2)
        )
        views.setOnClickPendingIntent(
            R.id.widget_btn_mute,
            actionPendingIntent(context, ACTION_MEDIA_MUTE, appWidgetId * 10 + 3)
        )
        views.setOnClickPendingIntent(
            R.id.widget_ring_percent,
            actionPendingIntent(context, ACTION_RING_STEP, appWidgetId * 10 + 4)
        )

        val openApp = PendingIntent.getActivity(
            context,
            appWidgetId * 10 + 5,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_title, openApp)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    fun refreshAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        allProviderPairs().forEach { (cls, style) ->
            val ids = manager.getAppWidgetIds(ComponentName(context, cls))
            ids.forEach { id -> updateWidget(context, manager, id, style) }
        }
    }

    fun providerClassForStyle(style: WidgetStyleType): Class<*> = when (style) {
        WidgetStyleType.MINIMAL -> MinimalVolumeWidgetProvider::class.java
        WidgetStyleType.MATERIAL_3 -> Material3VolumeWidgetProvider::class.java
        WidgetStyleType.IOS_GLASS -> IosGlassWidgetProvider::class.java
        WidgetStyleType.RGB_NEON -> RgbNeonWidgetProvider::class.java
        WidgetStyleType.NOTHING_DOT -> NothingDotWidgetProvider::class.java
        WidgetStyleType.SAMSUNG_ONE_UI -> SamsungOneUiWidgetProvider::class.java
        WidgetStyleType.PIXEL_VOLUME -> PixelVolumeWidgetProvider::class.java
        WidgetStyleType.COMPACT -> CompactVolumeWidgetProvider::class.java
        WidgetStyleType.MEDIA_CONTROL -> MediaControlWidgetProvider::class.java
        WidgetStyleType.CUSTOM_RGB -> CustomRgbWidgetProvider::class.java
    }

    private fun allProviderPairs(): List<Pair<Class<*>, WidgetStyleType>> =
        WidgetStyleType.entries.map { providerClassForStyle(it) to it }

    private fun actionPendingIntent(context: Context, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, VolumeWidgetActionReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun parseColorWithOpacity(hex: String, opacityPercent: Int): Int {
        return try {
            val raw = Color.parseColor(hex)
            val alpha = ((opacityPercent.coerceIn(10, 100) / 100f) * 255).toInt()
            Color.argb(alpha, Color.red(raw), Color.green(raw), Color.blue(raw))
        } catch (_: Exception) {
            Color.argb(225, 18, 24, 38)
        }
    }
}
