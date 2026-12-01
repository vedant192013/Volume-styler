package com.example.data.audio

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat
import com.example.data.model.RingerModeOption
import com.example.data.model.StreamVolumeInfo
import com.example.data.model.VolumeSnapshot
import com.example.data.model.VolumeStreamType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class VolumeController(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private val _volumeState = MutableStateFlow(readSnapshot())
    val volumeState: StateFlow<VolumeSnapshot> = _volumeState.asStateFlow()

    private var receiverRegistered = false

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            refresh()
        }
    }

    private var settingsObserver: android.database.ContentObserver? = null

    fun startObservingSystemChanges() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction("android.media.STREAM_MUTE_CHANGED_ACTION")
        }
        ContextCompat.registerReceiver(
            appContext,
            volumeReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
        val observer = object : android.database.ContentObserver(android.os.Handler(android.os.Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                refresh()
            }
        }
        try {
            appContext.contentResolver.registerContentObserver(
                android.provider.Settings.System.CONTENT_URI,
                true,
                observer
            )
            settingsObserver = observer
        } catch (_: Exception) {
        }
        receiverRegistered = true
        refresh()
    }

    fun stopObservingSystemChanges() {
        if (!receiverRegistered) return
        try {
            appContext.unregisterReceiver(volumeReceiver)
        } catch (_: Exception) {
        }
        settingsObserver?.let {
            try {
                appContext.contentResolver.unregisterContentObserver(it)
            } catch (_: Exception) {
            }
            settingsObserver = null
        }
        receiverRegistered = false
    }

    fun refresh() {
        _volumeState.value = readSnapshot()
    }

    fun readSnapshot(): VolumeSnapshot {
        val streamMap = VolumeStreamType.entries.associateWith { type ->
            val max = try {
                audioManager.getStreamMaxVolume(type.audioStream).coerceAtLeast(1)
            } catch (_: Exception) {
                15
            }
            val min = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                try {
                    audioManager.getStreamMinVolume(type.audioStream).coerceAtLeast(0)
                } catch (_: Exception) {
                    0
                }
            } else {
                0
            }
            val current = try {
                audioManager.getStreamVolume(type.audioStream).coerceIn(min, max)
            } catch (_: Exception) {
                min
            }
            val muted = try {
                audioManager.isStreamMute(type.audioStream)
            } catch (_: Exception) {
                current <= min
            }
            StreamVolumeInfo(
                streamType = type,
                current = current,
                min = min,
                max = max,
                isMuted = muted || current <= min,
                isSupported = true
            )
        }

        val ringer = when (audioManager.ringerMode) {
            AudioManager.RINGER_MODE_VIBRATE -> RingerModeOption.VIBRATE
            AudioManager.RINGER_MODE_SILENT -> RingerModeOption.SILENT
            else -> RingerModeOption.NORMAL
        }

        return VolumeSnapshot(
            streams = streamMap,
            ringerMode = ringer,
            hasDndPolicyAccess = notificationManager.isNotificationPolicyAccessGranted
        )
    }

    fun setStreamFraction(streamType: VolumeStreamType, fraction: Float, haptic: Boolean = false) {
        val info = readSnapshot().getStream(streamType)
        val range = (info.max - info.min).coerceAtLeast(1)
        val target = (info.min + (fraction.coerceIn(0f, 1f) * range).toInt()).coerceIn(info.min, info.max)
        setStreamVolume(streamType, target, haptic)
    }

    fun setStreamVolume(streamType: VolumeStreamType, value: Int, haptic: Boolean = false) {
        val info = readSnapshot().getStream(streamType)
        val clamped = value.coerceIn(info.min, info.max)
        try {
            if ((streamType == VolumeStreamType.RING || streamType == VolumeStreamType.NOTIFICATION) &&
                clamped == 0 && !notificationManager.isNotificationPolicyAccessGranted
            ) {
                // Avoid SecurityException when DND policy access is not granted
                audioManager.setStreamVolume(streamType.audioStream, info.min.coerceAtLeast(1).coerceAtMost(info.max), 0)
            } else {
                audioManager.setStreamVolume(streamType.audioStream, clamped, 0)
            }
            if (haptic && clamped != info.current) {
                triggerTickHaptic()
            }
        } catch (_: SecurityException) {
            // DND restriction on Ring/Notification silent; refresh actual state
        } catch (_: Exception) {
        }
        refresh()
    }

    fun stepVolume(streamType: VolumeStreamType, direction: Int, haptic: Boolean = true) {
        try {
            audioManager.adjustStreamVolume(streamType.audioStream, direction, 0)
            if (haptic) triggerTickHaptic()
        } catch (_: SecurityException) {
        } catch (_: Exception) {
        }
        refresh()
    }

    fun adjustSuggestedVolume(direction: Int, haptic: Boolean = true) {
        try {
            audioManager.adjustSuggestedStreamVolume(direction, AudioManager.USE_DEFAULT_STREAM_TYPE, 0)
            if (haptic) triggerTickHaptic()
        } catch (_: SecurityException) {
        } catch (_: Exception) {
        }
        refresh()
    }

    fun toggleMute(streamType: VolumeStreamType, haptic: Boolean = true) {
        val info = readSnapshot().getStream(streamType)
        try {
            val direction = if (info.isMuted || info.current <= info.min) {
                AudioManager.ADJUST_UNMUTE
            } else {
                AudioManager.ADJUST_MUTE
            }
            audioManager.adjustStreamVolume(streamType.audioStream, direction, 0)
            if (haptic) triggerTickHaptic()
        } catch (_: SecurityException) {
            // Fallback to setting volume to min/mid
            val fallback = if (info.current > info.min + 1) (info.min + 1) else (info.max / 2).coerceAtLeast(1)
            setStreamVolume(streamType, fallback, haptic)
        } catch (_: Exception) {
        }
        refresh()
    }

    fun setRingerMode(option: RingerModeOption, haptic: Boolean = true): Boolean {
        return try {
            if (option == RingerModeOption.SILENT && !notificationManager.isNotificationPolicyAccessGranted) {
                false
            } else {
                audioManager.ringerMode = option.audioManagerMode
                if (haptic) triggerTickHaptic()
                refresh()
                true
            }
        } catch (_: SecurityException) {
            false
        }
    }

    fun triggerTickHaptic() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(12L)
                }
            }
        } catch (_: Exception) {
        }
    }
}
