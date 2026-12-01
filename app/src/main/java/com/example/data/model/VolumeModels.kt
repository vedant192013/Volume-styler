package com.example.data.model

import android.media.AudioManager

enum class VolumeStreamType(
    val label: String,
    val audioStream: Int,
    val shortCode: String
) {
    MEDIA("Media", AudioManager.STREAM_MUSIC, "MED"),
    RING("Ring", AudioManager.STREAM_RING, "RNG"),
    NOTIFICATION("Notification", AudioManager.STREAM_NOTIFICATION, "NTF"),
    ALARM("Alarm", AudioManager.STREAM_ALARM, "ALM"),
    SYSTEM("System", AudioManager.STREAM_SYSTEM, "SYS"),
    VOICE_CALL("Voice Call", AudioManager.STREAM_VOICE_CALL, "CAL")
}

enum class RingerModeOption(val label: String, val audioManagerMode: Int) {
    NORMAL("Sound", AudioManager.RINGER_MODE_NORMAL),
    VIBRATE("Vibrate", AudioManager.RINGER_MODE_VIBRATE),
    SILENT("Silent", AudioManager.RINGER_MODE_SILENT)
}

data class StreamVolumeInfo(
    val streamType: VolumeStreamType,
    val current: Int,
    val min: Int,
    val max: Int,
    val isMuted: Boolean,
    val isSupported: Boolean = true
) {
    val fraction: Float
        get() {
            val range = (max - min).coerceAtLeast(1)
            return ((current - min).toFloat() / range.toFloat()).coerceIn(0f, 1f)
        }

    val percentage: Int
        get() = (fraction * 100f).toInt().coerceIn(0, 100)
}

data class VolumeSnapshot(
    val streams: Map<VolumeStreamType, StreamVolumeInfo> = emptyMap(),
    val ringerMode: RingerModeOption = RingerModeOption.NORMAL,
    val hasDndPolicyAccess: Boolean = false
) {
    fun getStream(type: VolumeStreamType): StreamVolumeInfo =
        streams[type] ?: StreamVolumeInfo(type, 8, 0, 15, isMuted = false)
}
