package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.data.local.LocalPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            return
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = LocalPreferencesRepository(context.applicationContext)
                val settings = repo.settingsFlow.first()
                if (settings.startOnBoot &&
                    settings.customOverlayEnabled &&
                    Settings.canDrawOverlays(context.applicationContext)
                ) {
                    val serviceIntent = Intent(context.applicationContext, VolumeOverlayService::class.java).apply {
                        action = VolumeOverlayService.ACTION_START_IDLE
                    }
                    ContextCompat.startForegroundService(context.applicationContext, serviceIntent)
                }
            } catch (_: Exception) {
            } finally {
                pendingResult.finish()
            }
        }
    }
}
