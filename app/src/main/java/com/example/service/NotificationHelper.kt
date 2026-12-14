package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import java.util.Locale

object NotificationHelper {

    const val CHANNEL_MONITOR_ID = "volume_monitor_channel"
    const val CHANNEL_ALERT_ID = "volume_alert_channel"

    const val NOTIFICATION_FOREGROUND_ID = 1001
    const val NOTIFICATION_RESTORED_ID = 1002
    const val NOTIFICATION_PERMISSION_ID = 1003
    const val NOTIFICATION_BOOT_ID = 1004

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val monitorChannel = NotificationChannel(
                CHANNEL_MONITOR_ID,
                context.getString(R.string.channel_monitor_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = context.getString(R.string.channel_monitor_desc)
                setShowBadge(false)
            }

            val alertChannel = NotificationChannel(
                CHANNEL_ALERT_ID,
                context.getString(R.string.channel_alert_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.channel_alert_desc)
            }

            manager.createNotificationChannel(monitorChannel)
            manager.createNotificationChannel(alertChannel)
        }
    }

    fun buildMonitorNotification(
        context: Context,
        isCountdownActive: Boolean,
        remainingSeconds: Int,
    ): Notification {
        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_MONITOR_ID)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppIntent)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)

        if (isCountdownActive) {
            val formatted = formatDurationMmSs(remainingSeconds)
            builder
                .setContentTitle(context.getString(R.string.notif_countdown_title, formatted))
                .setContentText(context.getString(R.string.notif_countdown_body, formatted))

            val cancelIntent = PendingIntent.getService(
                context,
                1,
                Intent(context, VolumeMonitorService::class.java).apply {
                    action = VolumeMonitorService.ACTION_CANCEL_TIMER
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            builder.addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                context.getString(R.string.notif_action_cancel),
                cancelIntent,
            )
        } else {
            builder
                .setContentTitle(context.getString(R.string.notif_monitoring_title))
                .setContentText(context.getString(R.string.notif_monitoring_body))
        }

        return builder.build()
    }

    fun showRestoredNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val openAppIntent = PendingIntent.getActivity(
            context,
            2,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERT_ID)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle(context.getString(R.string.notif_restored_title))
            .setContentText(context.getString(R.string.notif_restored_body))
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .build()
        try {
            manager.notify(NOTIFICATION_RESTORED_ID, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS izni henüz verilmemişse sessizce geç
        }
    }

    fun showDndPermissionNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val openAppIntent = PendingIntent.getActivity(
            context,
            3,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERT_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(context.getString(R.string.notif_dnd_missing_title))
            .setContentText(context.getString(R.string.notif_dnd_missing_body))
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .build()
        try {
            manager.notify(NOTIFICATION_PERMISSION_ID, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS izni henüz verilmemişse sessizce geç
        }
    }

    fun showBootRestartPrompt(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val openAppIntent = PendingIntent.getActivity(
            context,
            4,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERT_ID)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle(context.getString(R.string.notif_boot_restart_title))
            .setContentText(context.getString(R.string.notif_boot_restart_body))
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .build()
        try {
            manager.notify(NOTIFICATION_BOOT_ID, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS izni henüz verilmemişse sessizce geç
        }
    }

    fun formatDurationMmSs(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val minutes = safe / 60
        val seconds = safe % 60
        return String.format(Locale.forLanguageTag("tr-TR"), "%02d:%02d", minutes, seconds)
    }
}
