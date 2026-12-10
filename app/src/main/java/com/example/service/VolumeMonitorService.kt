package com.example.service

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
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
import com.example.receiver.VolumeAlarmReceiver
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
 * Zil (STREAM_RING), bildirim (STREAM_NOTIFICATION) ve isteğe bağlı medya (STREAM_MUSIC)
 * seslerini gerçek zamanlı izleyen ön plan servisi (Foreground Service).
 */
class VolumeMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var audioController: AudioController
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var alarmManager: AlarmManager
    private lateinit var notificationManager: NotificationManager

    private val stateMachine = CountdownStateMachine()
    private var currentPrefs = UserPreferences()
    private var monitorLoopJob: Job? = null
    private var isReceiversRegistered = false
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
        alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        NotificationHelper.createChannels(this)

        serviceScope.launch {
            settingsRepository.preferencesFlow.collectLatest { prefs ->
                val delayChanged = prefs.delaySeconds != currentPrefs.delaySeconds
                currentPrefs = prefs
                if (!prefs.autoRestoreEnabled) {
                    cancelAlarm()
                    stopMonitorLoop()
                    stateMachine.evaluate(
                        autoRestoreEnabled = false,
                        ringIsZero = false,
                        notifIsZero = false,
                        musicIsZero = false,
                        delaySeconds = prefs.delaySeconds,
                        nowElapsedMs = SystemClock.elapsedRealtime(),
                    )
                    publishState()
                    stopForegroundAndSelf()
                } else {
                    if (delayChanged && stateMachine.activeTargetEndElapsedMs != null) {
                        val newTarget = stateMachine.rescheduleIfActive(
                            newDelaySeconds = prefs.delaySeconds,
                            nowElapsedMs = SystemClock.elapsedRealtime(),
                        )
                        if (newTarget != null) {
                            scheduleWakeupAlarm(newTarget)
                        }
                    }
                    startMonitorLoop()
                    evaluateCurrentAudioState()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startAsForeground()
        registerSystemObservers()
        startMonitorLoop()

        when (intent?.action) {
            ACTION_STOP_MONITORING -> {
                cancelAlarm()
                stopMonitorLoop()
                stopForegroundAndSelf()
                return START_NOT_STICKY
            }

            ACTION_CANCEL_TIMER -> {
                val snapshot = audioController.readSnapshot()
                stateMachine.cancelManually(
                    ringIsZero = snapshot.isRingZero,
                    notifIsZero = snapshot.isNotificationZero,
                    musicIsZero = currentPrefs.monitorMediaEnabled && snapshot.isMusicZero,
                )
                cancelAlarm()
                VolumeMonitorStateHolder.update {
                    it.copy(
                        lastEventMessage = "Zamanlayıcı kullanıcı tarafından iptal edildi.",
                        lastEventIsError = false,
                    )
                }
                publishState()
            }

            ACTION_EXECUTE_RESTORE, ACTION_REFRESH_STATE -> {
                evaluateCurrentAudioState()
            }

            else -> {
                evaluateCurrentAudioState()
            }
        }

        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Kullanıcı uygulamayı son uygulamalardan kapatsa bile aktif izleme sürdürülür
        if (currentPrefs.autoRestoreEnabled) {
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
        cancelAlarm()
        stopMonitorLoop()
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

    private fun startMonitorLoop() {
        if (monitorLoopJob?.isActive == true) return
        monitorLoopJob = serviceScope.launch {
            while (isActive) {
                evaluateCurrentAudioState()
                delay(500L)
            }
        }
    }

    private fun stopMonitorLoop() {
        monitorLoopJob?.cancel()
        monitorLoopJob = null
    }

    private fun evaluateCurrentAudioState() {
        val snapshot = audioController.readSnapshot()
        val nowElapsed = SystemClock.elapsedRealtime()
        val effectiveMusicZero = currentPrefs.monitorMediaEnabled && snapshot.isMusicZero

        val transition = stateMachine.evaluate(
            autoRestoreEnabled = currentPrefs.autoRestoreEnabled,
            ringIsZero = snapshot.isRingZero,
            notifIsZero = snapshot.isNotificationZero,
            musicIsZero = effectiveMusicZero,
            delaySeconds = currentPrefs.delaySeconds,
            nowElapsedMs = nowElapsed,
        )

        when (transition) {
            is CountdownStateMachine.Transition.Started -> {
                scheduleWakeupAlarm(transition.targetEndElapsedMs)
                VolumeMonitorStateHolder.clearEventMessage()
            }

            is CountdownStateMachine.Transition.CancelledByVolumeRaise -> {
                cancelAlarm()
                VolumeMonitorStateHolder.update {
                    it.copy(
                        lastEventMessage = "Ses manuel olarak artırıldığı için geri sayım iptal edildi.",
                        lastEventIsError = false,
                    )
                }
            }

            is CountdownStateMachine.Transition.CancelledByDisable -> {
                cancelAlarm()
            }

            is CountdownStateMachine.Transition.Expired -> {
                cancelAlarm()
                executeRestore(
                    restoreRing = transition.restoreRing,
                    restoreNotification = transition.restoreNotification,
                    restoreMusic = transition.restoreMusic,
                )
            }

            is CountdownStateMachine.Transition.None -> Unit
        }

        publishState(snapshot)
    }

    private fun executeRestore(
        restoreRing: Boolean,
        restoreNotification: Boolean,
        restoreMusic: Boolean,
    ) {
        when (val result = audioController.restoreStreamsToMax(restoreRing, restoreNotification, restoreMusic)) {
            is RestoreResult.Restored -> {
                NotificationHelper.showRestoredNotification(this)
                VolumeMonitorStateHolder.update {
                    it.copy(
                        lastEventMessage = "Süre doldu: Ses otomatik olarak maksimum düzeye çıkarıldı.",
                        lastEventIsError = false,
                    )
                }
            }

            is RestoreResult.AlreadyAboveZero -> {
                VolumeMonitorStateHolder.update {
                    it.copy(
                        lastEventMessage = "Ses zaten 0'ın üzerinde olduğu için değişiklik yapılmadı.",
                        lastEventIsError = false,
                    )
                }
            }

            is RestoreResult.MissingDndPermission -> {
                val snapshot = audioController.readSnapshot()
                stateMachine.suppressWhileZero(
                    ringIsZero = snapshot.isRingZero,
                    notifIsZero = snapshot.isNotificationZero,
                    musicIsZero = currentPrefs.monitorMediaEnabled && snapshot.isMusicZero,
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

    private fun scheduleWakeupAlarm(targetElapsedMs: Long) {
        val pendingIntent = alarmPendingIntent()
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                targetElapsedMs,
                pendingIntent,
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                targetElapsedMs,
                pendingIntent,
            )
        }
    }

    private fun cancelAlarm() {
        alarmManager.cancel(alarmPendingIntent())
    }

    private fun alarmPendingIntent(): PendingIntent {
        val intent = Intent(this, VolumeAlarmReceiver::class.java)
        return PendingIntent.getBroadcast(
            this,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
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

        private const val ACTION_VOLUME_CHANGED = "android.media.VOLUME_CHANGED_ACTION"
        private const val ACTION_STREAM_MUTE_CHANGED = "android.media.STREAM_MUTE_CHANGED_ACTION"
        private const val ACTION_INTERNAL_RINGER_MODE_CHANGED = "android.media.INTERNAL_RINGER_MODE_CHANGED_ACTION"
        private const val ALARM_REQUEST_CODE = 4201
    }
}
