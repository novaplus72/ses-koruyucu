package com.example.service

import android.app.job.JobParameters
import android.app.job.JobService
import android.content.Intent
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.example.audio.AudioController
import com.example.audio.CountdownStateMachine
import com.example.audio.RestoreResult
import com.example.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Sistem ses ayarları değiştiğinde veya periyodik bakım penceresinde tetiklenen JobService.
 * Ön plan servisi sistem tarafından kapatılmışsa yeniden canlandırır veya
 * arka plan kısıtlaması varsa doğrudan geri sayım alarmını kurar.
 */
class VolumeWatchdogJobService : JobService() {

    private val jobScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartJob(params: JobParameters?): Boolean {
        val jobId = params?.jobId ?: -1
        jobScope.launch {
            try {
                val repo = SettingsRepository(applicationContext)
                val prefs = repo.getPreferences()
                if (!prefs.autoRestoreEnabled) {
                    JobSchedulerHelper.cancelAll(applicationContext)
                    return@launch
                }

                if (jobId == JobSchedulerHelper.JOB_ID_CONTENT_OBSERVER) {
                    JobSchedulerHelper.scheduleContentTriggerJob(applicationContext)
                }
                JobSchedulerHelper.ensurePeriodicHealthJob(applicationContext)

                val fgsStarted = tryStartMonitorService()
                if (!fgsStarted) {
                    evaluateInBackgroundWithoutFgs(
                        repo = repo,
                        delaySeconds = prefs.delaySeconds,
                        monitorMediaEnabled = prefs.monitorMediaEnabled,
                        thresholdPercent = prefs.thresholdPercent,
                    )
                }
            } finally {
                jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        jobScope.cancel()
        return true
    }

    override fun onDestroy() {
        jobScope.cancel()
        super.onDestroy()
    }

    private fun tryStartMonitorService(): Boolean {
        val intent = Intent(applicationContext, VolumeMonitorService::class.java).apply {
            action = VolumeMonitorService.ACTION_REFRESH_STATE
        }
        return try {
            ContextCompat.startForegroundService(applicationContext, intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private suspend fun evaluateInBackgroundWithoutFgs(
        repo: SettingsRepository,
        delaySeconds: Int,
        monitorMediaEnabled: Boolean,
        thresholdPercent: Int,
    ) {
        val audioController = AudioController(applicationContext)
        val snapshot = audioController.readSnapshot()
        val nowWall = System.currentTimeMillis()
        val nowElapsed = SystemClock.elapsedRealtime()

        val stateMachine = CountdownStateMachine()
        val savedCountdown = repo.getActiveCountdown()
        if (savedCountdown.isActive) {
            stateMachine.restoreFromPersisted(savedCountdown, nowWall, nowElapsed)
        }

        val transition = stateMachine.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = snapshot.isRingBelowThreshold(thresholdPercent),
            notifIsLow = snapshot.isNotificationBelowThreshold(thresholdPercent),
            musicIsLow = monitorMediaEnabled && snapshot.isMusicBelowThreshold(thresholdPercent),
            alarmIsLow = snapshot.isAlarmBelowThreshold(thresholdPercent),
            delaySeconds = delaySeconds,
            nowElapsedMs = nowElapsed,
        )

        when (transition) {
            is CountdownStateMachine.Transition.Started -> {
                AlarmScheduler.scheduleAlarmClock(applicationContext, transition.targetEndElapsedMs)
                stateMachine.exportActiveState(nowWall, nowElapsed)?.let {
                    repo.saveActiveCountdown(it)
                }
            }

            is CountdownStateMachine.Transition.CancelledByVolumeRaise,
            is CountdownStateMachine.Transition.CancelledByDisable -> {
                AlarmScheduler.cancelAlarm(applicationContext)
                repo.clearActiveCountdown()
            }

            is CountdownStateMachine.Transition.Expired -> {
                AlarmScheduler.cancelAlarm(applicationContext)
                repo.clearActiveCountdown()
                val result = audioController.restoreStreamsToMax(
                    restoreRing = transition.restoreRing,
                    restoreNotification = transition.restoreNotification,
                    restoreMusic = transition.restoreMusic,
                    restoreAlarm = transition.restoreAlarm,
                    thresholdPercent = thresholdPercent,
                )
                if (result is RestoreResult.Restored) {
                    NotificationHelper.createChannels(applicationContext)
                    NotificationHelper.showRestoredNotification(applicationContext)
                }
            }

            is CountdownStateMachine.Transition.None -> Unit
        }
    }
}
