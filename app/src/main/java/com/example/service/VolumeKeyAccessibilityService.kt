package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.Settings
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.ContextCompat
import com.example.data.local.LocalPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Privacy-first opt-in AccessibilityService that intercepts ONLY hardware
 * Volume Up and Volume Down key presses when the user explicitly enables it
 * to replace the default OEM volume slider with VOLUME OS.
 *
 * - canRetrieveWindowContent = false (never inspects screen UI or text)
 * - accessibilityEventTypes = none (ignores window/notification events)
 */
class VolumeKeyAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var isServiceConnected: Boolean = false
            private set

        @Volatile
        var overlayEnabledCached: Boolean = true
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var audioManager: AudioManager
    private lateinit var localPrefs: LocalPreferencesRepository

    override fun onServiceConnected() {
        super.onServiceConnected()
        isServiceConnected = true
        try {
            serviceInfo = serviceInfo?.apply {
                flags = flags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
            }
        } catch (_: Exception) {
        }
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        localPrefs = LocalPreferencesRepository(this)
        scope.launch {
            localPrefs.settingsFlow.collect { settings ->
                overlayEnabledCached = settings.customOverlayEnabled
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally unused: zero screen content or event inspection.
    }

    override fun onInterrupt() {
        // Nothing to interrupt.
    }

    override fun onKeyEvent(event: KeyEvent?): Boolean {
        if (event == null) return false
        val code = event.keyCode
        if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return false
        }
        if (!overlayEnabledCached || !Settings.canDrawOverlays(this)) {
            return false
        }

        if (event.action == KeyEvent.ACTION_DOWN) {
            val direction = if (code == KeyEvent.KEYCODE_VOLUME_UP) {
                AudioManager.ADJUST_RAISE
            } else {
                AudioManager.ADJUST_LOWER
            }
            val activeStreamType = when {
                audioManager.mode == AudioManager.MODE_IN_CALL ||
                    audioManager.mode == AudioManager.MODE_IN_COMMUNICATION -> com.example.data.model.VolumeStreamType.VOICE_CALL
                audioManager.isMusicActive -> com.example.data.model.VolumeStreamType.MEDIA
                else -> com.example.data.model.VolumeStreamType.RING
            }
            VolumeOverlayService.suppressExternalTriggersFor(450L)
            try {
                // Adjust suggested active stream with flags = 0 to suppress the stock OEM slider
                audioManager.adjustSuggestedStreamVolume(
                    direction,
                    AudioManager.USE_DEFAULT_STREAM_TYPE,
                    0
                )
            } catch (_: Exception) {
            }

            VolumeOverlayService.showFromKeyPress(this, activeStreamType)
        }
        // Consume both ACTION_DOWN and ACTION_UP for volume keys so stock panel stays hidden
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceConnected = false
        scope.cancel()
    }
}
