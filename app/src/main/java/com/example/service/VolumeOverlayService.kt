package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import com.example.data.audio.VolumeController
import com.example.data.local.LocalPreferencesRepository
import com.example.data.model.AppSettings
import com.example.data.model.BuiltinThemes
import com.example.data.model.PanelPosition
import com.example.data.model.VolumeStreamType
import com.example.data.model.VolumeThemeConfig
import com.example.ui.components.VolumePanelPreview
import com.example.ui.theme.VolumeOsTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class VolumeOverlayService : Service(), LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {

    companion object {
        const val ACTION_START_IDLE = "com.vedu.volumeos.ACTION_START_IDLE"
        const val ACTION_SHOW_PANEL = "com.vedu.volumeos.ACTION_SHOW_PANEL"
        const val ACTION_HIDE_PANEL = "com.vedu.volumeos.ACTION_HIDE_PANEL"
        const val EXTRA_STREAM_TYPE = "extra_stream_type"
        private const val CHANNEL_ID = "volume_os_overlay_channel"
        private const val NOTIFICATION_ID = 4107

        @Volatile
        private var activeInstance: VolumeOverlayService? = null

        @Volatile
        private var suppressExternalTriggerUntilMs: Long = 0L

        fun suppressExternalTriggersFor(durationMs: Long = 550L) {
            suppressExternalTriggerUntilMs = System.currentTimeMillis() + durationMs
        }

        fun showFromKeyPress(context: Context, streamType: VolumeStreamType) {
            val inst = activeInstance
            if (inst != null && Settings.canDrawOverlays(context)) {
                inst.showFromExternalKey(streamType)
            } else if (Settings.canDrawOverlays(context)) {
                val intent = Intent(context, VolumeOverlayService::class.java).apply {
                    action = ACTION_SHOW_PANEL
                    putExtra(EXTRA_STREAM_TYPE, streamType.name)
                }
                ContextCompat.startForegroundService(context, intent)
            }
        }
    }

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private lateinit var volumeController: VolumeController
    private lateinit var localPrefs: LocalPreferencesRepository

    private var handleView: View? = null
    private var panelView: View? = null
    private val panelVisible = MutableStateFlow(false)
    private val activeStream = MutableStateFlow(VolumeStreamType.MEDIA)
    private var dismissJob: Job? = null
    private var volumeReceiverRegistered = false

    private var volumeObserver: ContentObserver? = null

    private val hardwareVolumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val prevSnapshot = volumeController.volumeState.value
            volumeController.refresh()
            if (!VolumeKeyAccessibilityService.overlayEnabledCached) return
            // Prevent showing a second competing slider beside Android's stock UI unless Accessibility replacement is active
            if (!VolumeKeyAccessibilityService.isServiceConnected && !panelVisible.value) return
            if (System.currentTimeMillis() < suppressExternalTriggerUntilMs) return
            val streamOrdinal = intent?.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", -1) ?: -1
            val detected = VolumeStreamType.entries.firstOrNull { it.audioStream == streamOrdinal }
                ?: detectChangedStream(prevSnapshot, volumeController.volumeState.value)
            if (detected != null) {
                activeStream.value = detected
            }
            showPanelWithTimeout(forceShow = false)
        }
    }

    override fun onCreate() {
        super.onCreate()
        activeInstance = this
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        volumeController = VolumeController(this)
        localPrefs = LocalPreferencesRepository(this)
        volumeController.startObservingSystemChanges()

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        registerHardwareVolumeListener()

        serviceScope.launch {
            localPrefs.settingsFlow.collect { settings ->
                VolumeKeyAccessibilityService.overlayEnabledCached = settings.customOverlayEnabled
                if (Settings.canDrawOverlays(this@VolumeOverlayService) && settings.showFloatingTrigger && settings.customOverlayEnabled) {
                    ensureFloatingHandleAttached()
                } else {
                    removeFloatingHandle()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        when (intent?.action) {
            ACTION_SHOW_PANEL -> {
                val streamName = intent.getStringExtra(EXTRA_STREAM_TYPE)
                enumValues<VolumeStreamType>().firstOrNull { it.name == streamName }?.let {
                    activeStream.value = it
                }
                volumeController.refresh()
                showPanelWithTimeout(forceShow = true)
            }
            ACTION_HIDE_PANEL -> hidePanel()
            else -> {
                serviceScope.launch {
                    val settings = localPrefs.settingsFlow.first()
                    VolumeKeyAccessibilityService.overlayEnabledCached = settings.customOverlayEnabled
                    if (settings.showFloatingTrigger && settings.customOverlayEnabled) {
                        ensureFloatingHandleAttached()
                    } else {
                        removeFloatingHandle()
                    }
                }
            }
        }
        return START_STICKY
    }

    fun showFromExternalKey(streamType: VolumeStreamType) {
        serviceScope.launch {
            activeStream.value = streamType
            volumeController.refresh()
            showPanelWithTimeout()
        }
    }

    private fun detectChangedStream(
        before: com.example.data.model.VolumeSnapshot,
        after: com.example.data.model.VolumeSnapshot
    ): VolumeStreamType? {
        return VolumeStreamType.entries.firstOrNull { stream ->
            before.getStream(stream).current != after.getStream(stream).current ||
                before.getStream(stream).isMuted != after.getStream(stream).isMuted
        }
    }

    private fun registerHardwareVolumeListener() {
        if (volumeReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction("android.media.STREAM_MUTE_CHANGED_ACTION")
        }
        // RECEIVER_EXPORTED is required on Android 13-16 so system_server broadcasts are delivered
        ContextCompat.registerReceiver(this, hardwareVolumeReceiver, filter, ContextCompat.RECEIVER_EXPORTED)

        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: android.net.Uri?) {
                val before = volumeController.volumeState.value
                volumeController.refresh()
                if (!VolumeKeyAccessibilityService.overlayEnabledCached) return
                if (!VolumeKeyAccessibilityService.isServiceConnected && !panelVisible.value) return
                if (System.currentTimeMillis() < suppressExternalTriggerUntilMs) return
                val after = volumeController.volumeState.value
                val changed = detectChangedStream(before, after)
                val key = uri?.lastPathSegment.orEmpty()
                if (changed != null || (panelVisible.value && (key.startsWith("volume_") || key == "mode_ringer"))) {
                    if (changed != null) activeStream.value = changed
                    showPanelWithTimeout(forceShow = false)
                }
            }
        }
        try {
            contentResolver.registerContentObserver(Settings.System.CONTENT_URI, true, observer)
            volumeObserver = observer
        } catch (_: Exception) {
        }
        volumeReceiverRegistered = true
    }

    private fun ensureFloatingHandleAttached() {
        if (handleView != null || !Settings.canDrawOverlays(this)) return
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            x = 0
            y = 0
        }

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@VolumeOverlayService)
            setViewTreeSavedStateRegistryOwner(this@VolumeOverlayService)
            setViewTreeViewModelStoreOwner(this@VolumeOverlayService)
            setContent {
                FloatingEdgeTrigger(onClick = { showPanelWithTimeout() })
            }
        }
        try {
            windowManager.addView(composeView, params)
            handleView = composeView
        } catch (_: Exception) {
        }
    }

    private fun removeFloatingHandle() {
        handleView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
            handleView = null
        }
    }

    private fun showPanelWithTimeout(forceShow: Boolean = false) {
        if (!Settings.canDrawOverlays(this)) return
        dismissJob?.cancel()
        dismissJob = serviceScope.launch {
            val currentSettings = localPrefs.settingsFlow.first()
            if (!forceShow && !currentSettings.customOverlayEnabled) {
                return@launch
            }
            val activeTheme = localPrefs.activeThemeSnapshotFlow.first()
            attachPanelOverlayIfNeeded(activeTheme.config.panelPosition)
            panelVisible.value = true
            val durationSec = currentSettings.panelDurationSeconds.coerceIn(2, 12)
            delay(durationSec * 1000L)
            hidePanel()
        }
    }

    private fun hidePanel() {
        panelVisible.value = false
        serviceScope.launch {
            delay(220L)
            if (!panelVisible.value) {
                removePanelOverlay()
            }
        }
    }

    private fun gravityForPosition(pos: PanelPosition): Int = when (pos) {
        PanelPosition.LEFT -> Gravity.START or Gravity.CENTER_VERTICAL
        PanelPosition.RIGHT -> Gravity.END or Gravity.CENTER_VERTICAL
        PanelPosition.TOP -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
        PanelPosition.BOTTOM -> Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        PanelPosition.CENTER -> Gravity.CENTER
    }

    private fun attachPanelOverlayIfNeeded(position: PanelPosition) {
        if (!Settings.canDrawOverlays(this)) return
        val gravityValue = gravityForPosition(position)
        val existing = panelView
        if (existing != null) {
            val lp = existing.layoutParams as? WindowManager.LayoutParams
            if (lp != null && lp.gravity != gravityValue) {
                lp.gravity = gravityValue
                lp.x = if (position == PanelPosition.LEFT || position == PanelPosition.RIGHT) 24 else 0
                lp.y = if (position == PanelPosition.TOP || position == PanelPosition.BOTTOM) 48 else 0
                try {
                    windowManager.updateViewLayout(existing, lp)
                } catch (_: Exception) {
                }
            }
            return
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = gravityValue
            x = if (position == PanelPosition.LEFT || position == PanelPosition.RIGHT) 24 else 0
            y = if (position == PanelPosition.TOP || position == PanelPosition.BOTTOM) 48 else 0
        }

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@VolumeOverlayService)
            setViewTreeSavedStateRegistryOwner(this@VolumeOverlayService)
            setViewTreeViewModelStoreOwner(this@VolumeOverlayService)
            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_OUTSIDE) {
                    hidePanel()
                    true
                } else {
                    false
                }
            }
            setContent {
                VolumeOsTheme(darkTheme = true) {
                    OverlayPanelContent()
                }
            }
        }
        try {
            windowManager.addView(composeView, params)
            panelView = composeView
        } catch (_: Exception) {
        }
    }

    private fun removePanelOverlay() {
        panelView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
            panelView = null
        }
    }

    @Composable
    private fun FloatingEdgeTrigger(onClick: () -> Unit) {
        val activeTheme by localPrefs.activeThemeSnapshotFlow.collectAsState(
            initial = BuiltinThemes.findById("android_17_concept")
        )
        val accent = VolumeThemeConfig.parseColor(activeTheme.config.sliderFillHex, Color(0xFF00E5FF))
        Box(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .width(22.dp)
                .height(76.dp)
                .clip(RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp))
                .background(Color(0xCC0D1320))
                .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Open VOLUME OS panel",
                    tint = accent,
                    modifier = Modifier.padding(2.dp)
                )
            }
        }
    }

    @Composable
    private fun OverlayPanelContent() {
        val visible by panelVisible.collectAsState()
        val currentStream by activeStream.collectAsState()
        val theme by localPrefs.activeThemeSnapshotFlow.collectAsState(
            initial = BuiltinThemes.findById("android_17_concept")
        )
        val snapshot by volumeController.volumeState.collectAsState()
        val settings by localPrefs.settingsFlow.collectAsState(initial = AppSettings())

        val enterAnim = when (theme.config.panelPosition) {
            PanelPosition.LEFT -> fadeIn() + slideInHorizontally(initialOffsetX = { -it })
            PanelPosition.RIGHT -> fadeIn() + slideInHorizontally(initialOffsetX = { it })
            PanelPosition.TOP -> fadeIn() + slideInVertically(initialOffsetY = { -it })
            PanelPosition.BOTTOM -> fadeIn() + slideInVertically(initialOffsetY = { it })
            PanelPosition.CENTER -> fadeIn() + scaleIn(initialScale = 0.92f)
        }
        val exitAnim = when (theme.config.panelPosition) {
            PanelPosition.LEFT -> fadeOut() + slideOutHorizontally(targetOffsetX = { -it })
            PanelPosition.RIGHT -> fadeOut() + slideOutHorizontally(targetOffsetX = { it })
            PanelPosition.TOP -> fadeOut() + slideOutVertically(targetOffsetY = { -it })
            PanelPosition.BOTTOM -> fadeOut() + slideOutVertically(targetOffsetY = { it })
            PanelPosition.CENTER -> fadeOut() + scaleOut(targetScale = 0.92f)
        }

        AnimatedVisibility(
            visible = visible,
            enter = enterAnim,
            exit = exitAnim
        ) {
            Column(
                modifier = Modifier.padding(6.dp),
                horizontalAlignment = when (theme.config.panelPosition) {
                    PanelPosition.LEFT -> Alignment.Start
                    PanelPosition.CENTER, PanelPosition.TOP, PanelPosition.BOTTOM -> Alignment.CenterHorizontally
                    PanelPosition.RIGHT -> Alignment.End
                }
            ) {
                VolumePanelPreview(
                    theme = theme,
                    volumeSnapshot = snapshot,
                    phoneSliderMode = true,
                    primaryStream = currentStream,
                    animationsEnabled = settings.animationsEnabled,
                    onStreamFractionChange = { stream, frac ->
                        suppressExternalTriggersFor(450L)
                        volumeController.setStreamFraction(stream, frac, settings.hapticFeedbackEnabled)
                        showPanelWithTimeout(forceShow = true)
                    },
                    onToggleMute = { stream ->
                        suppressExternalTriggersFor(450L)
                        volumeController.toggleMute(stream, settings.hapticFeedbackEnabled)
                        showPanelWithTimeout(forceShow = true)
                    },
                    onSelectRingerMode = { mode ->
                        suppressExternalTriggersFor(450L)
                        volumeController.setRingerMode(mode, settings.hapticFeedbackEnabled)
                        showPanelWithTimeout(forceShow = true)
                    },
                    onUserInteraction = {
                        showPanelWithTimeout(forceShow = true)
                    },
                    onOpenSettingsClick = {
                        hidePanel()
                        val launch = Intent(this@VolumeOverlayService, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        startActivity(launch)
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "VOLUME OS Custom Panel",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps custom volume panel trigger active when enabled"
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val showPanelIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, VolumeOverlayService::class.java).apply { action = ACTION_SHOW_PANEL },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_volumeos_monochrome)
            .setContentTitle("VOLUME OS Active")
            .setContentText("Tap to open your custom volume panel")
            .setContentIntent(showPanelIntent)
            .addAction(0, "Studio", openAppIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (activeInstance === this) activeInstance = null
        dismissJob?.cancel()
        if (volumeReceiverRegistered) {
            try {
                unregisterReceiver(hardwareVolumeReceiver)
            } catch (_: Exception) {
            }
        }
        volumeObserver?.let {
            try {
                contentResolver.unregisterContentObserver(it)
            } catch (_: Exception) {
            }
            volumeObserver = null
        }
        volumeController.stopObservingSystemChanges()
        removeFloatingHandle()
        removePanelOverlay()
        serviceScope.cancel()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
