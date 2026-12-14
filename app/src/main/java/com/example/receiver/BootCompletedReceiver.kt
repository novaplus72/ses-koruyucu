package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.SettingsRepository
import com.example.service.JobSchedulerHelper
import com.example.service.NotificationHelper
import com.example.service.VolumeMonitorService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Cihaz yeniden başlatıldığında kullanıcı ayarı aktifse JobScheduler görevlerini
 * ve izleme servisini başlatır.
 * Android 15+ arka plan ön plan servisi kısıtlamalarına takılırsa kullanıcıya bildirim gösterir.
 */
class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_LOCKED_BOOT_COMPLETED &&
            action != "android.intent.action.QUICKBOOT_POWERON"
        ) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = SettingsRepository(context).getPreferences()
                if (prefs.autoRestoreEnabled) {
                    JobSchedulerHelper.ensureScheduled(context, enabled = true)
                    val serviceIntent = Intent(context, VolumeMonitorService::class.java).apply {
                        this.action = VolumeMonitorService.ACTION_START_MONITORING
                    }
                    try {
                        ContextCompat.startForegroundService(context, serviceIntent)
                    } catch (e: Exception) {
                        // Android 15 (API 35+) bazı FGS tiplerini BOOT_COMPLETED'dan başlatmayı engelleyebilir
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            NotificationHelper.createChannels(context)
                            NotificationHelper.showBootRestartPrompt(context)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
