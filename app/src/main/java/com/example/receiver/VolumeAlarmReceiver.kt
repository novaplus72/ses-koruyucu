package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.audio.AudioController
import com.example.audio.RestoreResult
import com.example.data.SettingsRepository
import com.example.service.NotificationHelper
import com.example.service.VolumeMonitorService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * AlarmClock / AlarmManager tetiklendiğinde Doze modunda bile ön plan servisine
 * geri sayım süresinin dolduğunu iletir. Ön plan servisi başlatılamazsa doğrudan geri yükler.
 */
class VolumeAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val serviceIntent = Intent(context, VolumeMonitorService::class.java).apply {
            action = VolumeMonitorService.ACTION_EXECUTE_RESTORE
            putExtra(VolumeMonitorService.EXTRA_FROM_ALARM, true)
        }
        try {
            ContextCompat.startForegroundService(context, serviceIntent)
            return
        } catch (_: Exception) {
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = SettingsRepository(context)
                val prefs = repo.getPreferences()
                if (!prefs.autoRestoreEnabled) return@launch

                val threshold = prefs.thresholdPercent
                val saved = repo.getActiveCountdown()
                val audioController = AudioController(context)
                val snapshot = audioController.readSnapshot()
                val restoreRing = if (saved.isActive) saved.armedRing else snapshot.isRingBelowThreshold(threshold)
                val restoreNotif = if (saved.isActive) saved.armedNotif else snapshot.isNotificationBelowThreshold(threshold)
                val restoreMusic = if (saved.isActive) {
                    saved.armedMusic
                } else {
                    prefs.monitorMediaEnabled && snapshot.isMusicBelowThreshold(threshold)
                }
                val restoreAlarm = if (saved.isActive) saved.armedAlarm else snapshot.isAlarmBelowThreshold(threshold)

                repo.clearActiveCountdown()

                when (
                    audioController.restoreStreamsToMax(
                        restoreRing = restoreRing,
                        restoreNotification = restoreNotif,
                        restoreMusic = restoreMusic,
                        restoreAlarm = restoreAlarm,
                        thresholdPercent = threshold,
                    )
                ) {
                    is RestoreResult.Restored -> {
                        NotificationHelper.createChannels(context)
                        NotificationHelper.showRestoredNotification(context)
                    }

                    is RestoreResult.MissingDndPermission -> {
                        NotificationHelper.createChannels(context)
                        NotificationHelper.showDndPermissionNotification(context)
                    }

                    else -> Unit
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
