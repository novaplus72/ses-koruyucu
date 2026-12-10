package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.audio.AudioController
import com.example.audio.RestoreResult
import com.example.service.NotificationHelper
import com.example.service.VolumeMonitorService

/**
 * AlarmManager tetiklendiğinde Doze modunda bile ön plan servisine
 * geri sayım süresinin dolduğunu iletir.
 */
class VolumeAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val serviceIntent = Intent(context, VolumeMonitorService::class.java).apply {
            action = VolumeMonitorService.ACTION_EXECUTE_RESTORE
        }
        try {
            ContextCompat.startForegroundService(context, serviceIntent)
        } catch (_: Exception) {
            // Ön plan servisi başlatılamazsa doğrudan ses geri yüklemeyi dene
            val result = AudioController(context).restoreStreamsToMax(
                restoreRing = true,
                restoreNotification = true,
            )
            if (result is RestoreResult.Restored) {
                NotificationHelper.createChannels(context)
                NotificationHelper.showRestoredNotification(context)
            }
        }
    }
}
