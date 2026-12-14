package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import com.example.MainActivity
import com.example.receiver.VolumeAlarmReceiver

/**
 * Geri sayım sona erdiğinde Doze ve üretici pil tasarrufunu aşarak zamanında tetiklenen
 * AlarmManager.setAlarmClock zamanlayıcısı.
 */
object AlarmScheduler {

    private const val ALARM_REQUEST_CODE = 4201
    private const val SHOW_APP_REQUEST_CODE = 4202

    fun scheduleAlarmClock(context: Context, targetElapsedMs: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val operation = alarmPendingIntent(context)
        val remainingMs = (targetElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(1_000L)
        val triggerWallClockMs = System.currentTimeMillis() + remainingMs

        val showIntent = PendingIntent.getActivity(
            context,
            SHOW_APP_REQUEST_CODE,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        try {
            val info = AlarmManager.AlarmClockInfo(triggerWallClockMs, showIntent)
            alarmManager.setAlarmClock(info, operation)
        } catch (_: SecurityException) {
            scheduleFallbackAlarm(alarmManager, targetElapsedMs, operation)
        } catch (_: Exception) {
            scheduleFallbackAlarm(alarmManager, targetElapsedMs, operation)
        }
    }

    private fun scheduleFallbackAlarm(
        alarmManager: AlarmManager,
        targetElapsedMs: Long,
        operation: PendingIntent,
    ) {
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        if (canExact) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    targetElapsedMs,
                    operation,
                )
                return
            } catch (_: SecurityException) {
            }
        }
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.ELAPSED_REALTIME_WAKEUP,
            targetElapsedMs,
            operation,
        )
    }

    fun cancelAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(alarmPendingIntent(context))
    }

    private fun alarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, VolumeAlarmReceiver::class.java).apply {
            putExtra(VolumeMonitorService.EXTRA_FROM_ALARM, true)
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
