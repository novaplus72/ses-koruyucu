package com.example.service

import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.database.ContentObserver
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.audio.AudioController
import com.example.audio.CountdownStateMachine
import com.example.audio.RestoreResult
import com.example.data.SettingsRepository
import com.example.data.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Zil (STREAM_RING), bildirim (STREAM_NOTIFICATION), alarm (STREAM_ALARM) ve
 * isteğe bağlı medya (STREAM_MUSIC) seslerini olay tabanlı (event-driven) izleyen ön plan servisi.
 *
 * Ses seviyesi kullanıcının belirlediği eşiğin altına düştüğünde AlarmManager.setAlarmClock ile çalışır.
 */
class VolumeMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var audioController: AudioController
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var notificationManager: NotificationManager

    private val stateMachine = CountdownStateMachine()
    private var currentPrefs = UserPreferences()
    private var countdownTickerJob: Job? = null
    private var isReceiversRegistered = false
    private var isInitializedFromStorage = false
    private var lastNotificationSeconds: Int = -1
    private var lastNotificationActive: Boolean? = null

    private val mainHandler = Handler(Looper.getMainLooper())

    private val settingsObserver = object : ContentObserver(mainHandler) {
        override fun onChange(selfChange: Boolean) {
            super.onChange(selfChange)
            evaluateCurrentAudioState()
        }
    }

    private val audioChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            evaluateCurrentAudioState()
        }
    }

    override fun onCreate() {
        super.onCreate()
        audioController = AudioController(this)
        settingsRepository = SettingsRepository(this)
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        NotificationHelper.createChannels(this)

        serviceScope.launch {
            restorePersistedCountdownIfNeeded()
            isInitializedFromStorage = true

            settingsRepository.preferencesFlow.collectLatest { prefs ->
                val delayChanged = prefs.delaySeconds != currentPrefs.delaySeconds
                currentPrefs = prefs
                if (!prefs.autoRestoreEnabled) {
                    AlarmScheduler.cancelAlarm(this@VolumeMonitorService)
                    JobSchedulerHelper.cancelAll(this@VolumeMonitorService)
                    stopCountdownTicker()
                    stateMachine.evaluate(
                        autoRestoreEnabled = false,
                        ringIsLow = false,
                        notifIsLow = false,
                        musicIsLow = false,
                        alarmIsLow = false,
                        delaySeconds = prefs.delaySeconds,
                        nowElapsedMs = SystemClock.elapsedRealtime(),
                    )
                    settingsRepository.clearActiveCountdown()
                    publishState()
                    stopForegroundAndSelf()
                } else {
                    JobSchedulerHelper.ensureScheduled(this@VolumeMonitorService, enabled = true)
                    if (delayChanged && stateMachine.activeTargetEndElapsedMs != null) {
                        val nowElapsed = SystemClock.elapsedRealtime()
                        val newTarget = stateMachine.rescheduleIfActive(
                            newDelaySeconds = prefs.delaySeconds,
                            nowElapsedMs = nowElapsed,
                        )
                        if (newTarget != null) {
                            AlarmScheduler.scheduleAlarmClock(this@VolumeMonitorService, newTarget)
                            persistCountdownSnapshot(nowElapsed)
                        }
                    }
                    evaluateCurrentAudioState()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startAsForeground()
        registerSystemObservers()

        when (intent?.action) {
            ACTION_STOP_MONITORING -> {
                AlarmScheduler.cancelAlarm(this)
                JobSchedulerHelper.cancelAll(this)
                stopCountdownTicker()
                serviceScope.launch { settingsRepository.clearActiveCountdown() }
                stopForegroundAndSelf()
                return START_NOT_STICKY
            }

            ACTION_CANCEL_TIMER -> {
                val threshold = currentPrefs.thresholdPercent
                val snapshot = audioController.readSnapshot()
                stateMachine.cancelManually(
                    ringIsLow = snapshot.isRingBelowThreshold(threshold),
                    notifIsLow = snapshot.isNotificationBelowThreshold(threshold),
                    musicIsLow = currentPrefs.monitorMediaEnabled && snapshot.isMusicBelowThreshold(threshold),
                    alarmIsLow = snapshot.isAlarmBelowThreshold(threshold),
                )
                stopCountdownTicker()
                AlarmScheduler.cancelAlarm(this)
                serviceScope.launch { settingsRepository.clearActiveCountdown() }
                VolumeMonitorStateHolder.update {
                    it.copy(
                        lastEventMessage = "Zamanlayıcı kullanıcı tarafından iptal edildi.",
                        lastEventIsError = false,
                    )
                }
                publishState(snapshot)
            }

            ACTION_EXECUTE_RESTORE -> {
                val fromAlarm = intent.getBooleanExtra(EXTRA_FROM_ALARM, false)
                serviceScope.launch {
                    if (!isInitializedFromStorage) {
                        currentPrefs = settingsRepository.getPreferences()
                        restorePersistedCountdownIfNeeded()
                        isInitializedFromStorage = true
                    }
                    if (!currentPrefs.autoRestoreEnabled) {
                        stopForegroundAndSelf()
                        return@launch
                    }
                    if (fromAlarm && stateMachine.activeTargetEndElapsedMs == null) {
                        val saved = settingsRepository.getActiveCountdown()
                        val snapshot = audioController.readSnapshot()
                        val threshold = currentPrefs.thresholdPercent
                        val restoreRing = if (saved.isActive) saved.armedRing else snapshot.isRingBelowThreshold(threshold)
                        val restoreNotif = if (saved.isActive) saved.armedNotif else snapshot.isNotificationBelowThreshold(threshold)
                        val restoreMusic = if (saved.isActive) {
                            saved.armedMusic
                        } else {
                            currentPrefs.monitorMediaEnabled && snapshot.isMusicBelowThreshold(threshold)
                        }
                        val restoreAlarm = if (saved.isActive) saved.armedAlarm else snapshot.isAlarmBelowThreshold(threshold)
                        AlarmScheduler.cancelAlarm(this@VolumeMonitorService)
                        settingsRepository.clearActiveCountdown()
                        executeRestore(restoreRing, restoreNotif, restoreMusic, restoreAlarm)
                        publishState(audioController.readSnapshot())
                    } else {
                        evaluateCurrentAudioState()
                    }
                }
            }

            ACTION_REFRESH_STATE, ACTION_START_MONITORING, null -> {
                JobSchedulerHelper.ensureScheduled(this, currentPrefs.autoRestoreEnabled)
                evaluateCurrentAudioState()
            }

            else -> {
                evaluateCurrentAudioState()
            }
        }

        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (currentPrefs.autoRestoreEnabled) {
            JobSchedulerHelper.ensureScheduled(applicationContext, enabled = true)
            val restartIntent = Intent(applicationContext, VolumeMonitorService::class.java).apply {
                action = ACTION_START_MONITORING
            }
            try {
                ContextCompat.startForegroundService(applicationContext, restartIntent)
            } catch (_: Exception) {
            }
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        unregisterSystemObservers()
        stopCountdownTicker()
        VolumeMonitorStateHolder.update {
            it.copy(
                isServiceRunning = false,
                isCountdownActive = false,
                remainingSeconds = 0,
            )
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private suspend fun restorePersistedCountdownIfNeeded() {
        val saved = settingsRepository.getActiveCountdown()
        if (saved.isActive) {
            stateMachine.restoreFromPersisted(
                saved = saved,
                nowWallMs = System.currentTimeMillis(),
                nowElapsedMs = SystemClock.elapsedRealtime(),
            )
        }
    }

    private fun persistCountdownSnapshot(nowElapsed: Long) {
        val export = stateMachine.exportActiveState(
            nowWallMs = System.currentTimeMillis(),
            nowElapsedMs = nowElapsed,
        ) ?: return
        serviceScope.launch {
            settingsRepository.saveActiveCountdown(export)
        }
    }

    private fun startAsForeground() {
        val remaining = stateMachine.remainingSeconds(SystemClock.elapsedRealtime())
        val isActive = stateMachine.activeTargetEndElapsedMs != null
        val notification = NotificationHelper.buildMonitorNotification(
            context = this,
            isCountdownActive = isActive,
            remainingSeconds = remaining,
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                NotificationHelper.NOTIFICATION_FOREGROUND_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            ServiceCompat.startForeground(
                this,
                NotificationHelper.NOTIFICATION_FOREGROUND_ID,
                notification,
                0,
            )
        }
    }

    private fun registerSystemObservers() {
        if (isReceiversRegistered) return
        contentResolver.registerContentObserver(
            Settings.System.CONTENT_URI,
            true,
            settingsObserver,
        )

        val filter = IntentFilter().apply {
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction(ACTION_INTERNAL_RINGER_MODE_CHANGED)
            addAction(ACTION_VOLUME_CHANGED)
            addAction(ACTION_STREAM_MUTE_CHANGED)
            addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
        }
        ContextCompat.registerReceiver(
            this,
            audioChangeReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED,
        )
        isReceiversRegistered = true
    }

    private fun unregisterSystemObservers() {
        if (!isReceiversRegistered) return
        try {
            contentResolver.unregisterContentObserver(settingsObserver)
        } catch (_: Exception) {
        }
        try {
            unregisterReceiver(audioChangeReceiver)
        } catch (_: Exception) {
        }
        isReceiversRegistered = false
    }

    private fun ensureCountdownTickerRunning() {
        if (countdownTickerJob?.isActive == true) return
        countdownTickerJob = serviceScope.launch {
            while (isActive && stateMachine.activeTargetEndElapsedMs != null) {
                delay(1000L)
                evaluateCurrentAudioState()
            }
            countdownTickerJob = null
        }
    }

    private fun stopCountdownTicker() {
        countdownTickerJob?.cancel()
        countdownTickerJob = null
    }

    private fun evaluateCurrentAudioState() {
        val snapshot = audioController.readSnapshot()
        val nowElapsed = SystemClock.elapsedRealtime()
        val threshold = currentPrefs.thresholdPercent
        val effectiveMusicLow = currentPrefs.monitorMediaEnabled && snapshot.isMusicBelowThreshold(threshold)

        val transition = stateMachine.evaluate(
            autoRestoreEnabled = currentPrefs.autoRestoreEnabled,
            ringIsLow = snapshot.isRingBelowThreshold(threshold),
            notifIsLow = snapshot.isNotificationBelowThreshold(threshold),
            musicIsLow = effectiveMusicLow,
            alarmIsLow = snapshot.isAlarmBelowThreshold(threshold),
            delaySeconds = currentPrefs.delaySeconds,
            nowElapsedMs = nowElapsed,
        )

        when (transition) {
            is CountdownStateMachine.Transition.Started -> {
                AlarmScheduler.scheduleAlarmClock(this, transition.targetEndElapsedMs)
                persistCountdownSnapshot(nowElapsed)
                ensureCountdownTickerRunning()
                VolumeMonitorStateHolder.clearEventMessage()
            }

            is CountdownStateMachine.Transition.CancelledByVolumeRaise -> {
                stopCountdownTicker()
                AlarmScheduler.cancelAlarm(this)
                serviceScope.launch { settingsRepository.clearActiveCountdown() }
                val thresholdMsg = if (threshold == 0) {
                    "Ses 0'ın üzerine çıkarıldığı için geri sayım iptal edildi."
                } else {
                    "Ses %$threshold üzerine çıkarıldığı için geri sayım iptal edildi."
                }
                VolumeMonitorStateHolder.update {
                    it.copy(
                        lastEventMessage = thresholdMsg,
                        lastEventIsError = false,
                    )
                }
            }

            is CountdownStateMachine.Transition.CancelledByDisable -> {
                stopCountdownTicker()
                AlarmScheduler.cancelAlarm(this)
                serviceScope.launch { settingsRepository.clearActiveCountdown() }
            }

            is CountdownStateMachine.Transition.Expired -> {
                stopCountdownTicker()
                AlarmScheduler.cancelAlarm(this)
                serviceScope.launch { settingsRepository.clearActiveCountdown() }
                executeRestore(
                    restoreRing = transition.restoreRing,
                    restoreNotification = transition.restoreNotification,
                    restoreMusic = transition.restoreMusic,
                    restoreAlarm = transition.restoreAlarm,
                )
            }

            is CountdownStateMachine.Transition.None -> {
                if (stateMachine.activeTargetEndElapsedMs != null) {
                    ensureCountdownTickerRunning()
                } else {
                    stopCountdownTicker()
                }
            }
        }

        publishState(snapshot)
    }

    private fun executeRestore(
        restoreRing: Boolean,
        restoreNotification: Boolean,
        restoreMusic: Boolean,
        restoreAlarm: Boolean,
    ) {
        val threshold = currentPrefs.thresholdPercent
        when (
            val result = audioController.restoreStreamsToMax(
                restoreRing = restoreRing,
                restoreNotification = restoreNotification,
                restoreMusic = restoreMusic,
                restoreAlarm = restoreAlarm,
                thresholdPercent = threshold,
            )
        ) {
            is RestoreResult.Restored -> {
                NotificationHelper.showRestoredNotification(this)
                VolumeMonitorStateHolder.update {
                    it.copy(
                        lastEventMessage = "Süre doldu: Ses otomatik olarak maksimum düzeye çıkarıldı.",
                        lastEventIsError = false,
                    )
                }
            }

            is RestoreResult.AlreadyAboveThreshold -> {
                VolumeMonitorStateHolder.update {
                    it.copy(
                        lastEventMessage = "Ses zaten belirlenen eşiğin üzerinde olduğu için değişiklik yapılmadı.",
                        lastEventIsError = false,
                    )
                }
            }

            is RestoreResult.MissingDndPermission -> {
                val snapshot = audioController.readSnapshot()
                stateMachine.suppressWhileLow(
                    ringIsLow = snapshot.isRingBelowThreshold(threshold),
                    notifIsLow = snapshot.isNotificationBelowThreshold(threshold),
                    musicIsLow = currentPrefs.monitorMediaEnabled && snapshot.isMusicBelowThreshold(threshold),
                    alarmIsLow = snapshot.isAlarmBelowThreshold(threshold),
                )
                NotificationHelper.showDndPermissionNotification(this)
                VolumeMonitorStateHolder.update {
                    it.copy(
                        lastEventMessage = "Sessiz moddan çıkmak için Rahatsız Etmeyin erişimi gerekiyor.",
                        lastEventIsError = true,
                    )
                }
            }

            is RestoreResult.Failed -> {
                VolumeMonitorStateHolder.update {
                    it.copy(
                        lastEventMessage = "Ses yükseltilemedi: ${result.errorMessage}",
                        lastEventIsError = true,
                    )
                }
            }
        }
    }

    private fun publishState(snapshot: com.example.audio.VolumeSnapshot = audioController.readSnapshot()) {
        val now = SystemClock.elapsedRealtime()
        val isActive = stateMachine.activeTargetEndElapsedMs != null
        val remaining = if (isActive) stateMachine.remainingSeconds(now) else 0

        VolumeMonitorStateHolder.update {
            it.copy(
                isServiceRunning = true,
                volumeSnapshot = snapshot,
                isCountdownActive = isActive,
                remainingSeconds = remaining,
                totalCountdownSeconds = stateMachine.totalDurationSeconds,
                pendingRingRestore = stateMachine.armedForRing,
                pendingNotifRestore = stateMachine.armedForNotif,
                pendingMusicRestore = stateMachine.armedForMusic,
                pendingAlarmRestore = stateMachine.armedForAlarm,
            )
        }

        if (lastNotificationActive != isActive || lastNotificationSeconds != remaining) {
            lastNotificationActive = isActive
            lastNotificationSeconds = remaining
            val updatedNotification = NotificationHelper.buildMonitorNotification(
                context = this,
                isCountdownActive = isActive,
                remainingSeconds = remaining,
            )
            try {
                notificationManager.notify(NotificationHelper.NOTIFICATION_FOREGROUND_ID, updatedNotification)
            } catch (_: SecurityException) {
            }
        }
    }

    private fun stopForegroundAndSelf() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    companion object {
        const val ACTION_START_MONITORING = "com.example.action.START_MONITORING"
        const val ACTION_STOP_MONITORING = "com.example.action.STOP_MONITORING"
        const val ACTION_CANCEL_TIMER = "com.example.action.CANCEL_TIMER"
        const val ACTION_EXECUTE_RESTORE = "com.example.action.EXECUTE_RESTORE"
        const val ACTION_REFRESH_STATE = "com.example.action.REFRESH_STATE"
        const val EXTRA_FROM_ALARM = "extra_from_alarm"

        private const val ACTION_VOLUME_CHANGED = "android.media.VOLUME_CHANGED_ACTION"
        private const val ACTION_STREAM_MUTE_CHANGED = "android.media.STREAM_MUTE_CHANGED_ACTION"
        private const val ACTION_INTERNAL_RINGER_MODE_CHANGED = "android.media.INTERNAL_RINGER_MODE_CHANGED_ACTION"
    }
}
