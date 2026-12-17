package com.example.ui

import android.Manifest
import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioController
import com.example.audio.VolumeSnapshot
import com.example.data.SettingsRepository
import com.example.data.UserPreferences
import com.example.service.JobSchedulerHelper
import com.example.service.VolumeMonitorService
import com.example.service.VolumeMonitorStateHolder
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MainUiState(
    val autoRestoreEnabled: Boolean = true,
    val monitorMediaEnabled: Boolean = true,
    val delaySeconds: Int = UserPreferences.DEFAULT_DELAY_SECONDS,
    val thresholdPercent: Int = UserPreferences.DEFAULT_THRESHOLD_PERCENT,
    val darkModeOverride: Boolean? = null,
    val volumeSnapshot: VolumeSnapshot = VolumeSnapshot(),
    val isServiceRunning: Boolean = false,
    val isCountdownActive: Boolean = false,
    val remainingSeconds: Int = 0,
    val totalCountdownSeconds: Int = UserPreferences.DEFAULT_DELAY_SECONDS,
    val pendingRingRestore: Boolean = false,
    val pendingNotifRestore: Boolean = false,
    val pendingMusicRestore: Boolean = false,
    val pendingAlarmRestore: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val isIgnoringBatteryOptimizations: Boolean = false,
    val lastEventMessage: String? = null,
    val lastEventIsError: Boolean = false,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val settingsRepository = SettingsRepository(appContext)
    private val audioController = AudioController(appContext)

    private val localSnapshot = MutableStateFlow(audioController.readSnapshot())
    private val permissionState = MutableStateFlow(readPermissionFlags())

    private val mainHandler = Handler(Looper.getMainLooper())
    private val settingsObserver = object : ContentObserver(mainHandler) {
        override fun onChange(selfChange: Boolean) {
            super.onChange(selfChange)
            localSnapshot.value = audioController.readSnapshot()
        }
    }

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            localSnapshot.value = audioController.readSnapshot()
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        settingsRepository.preferencesFlow,
        VolumeMonitorStateHolder.state,
        localSnapshot,
        permissionState,
    ) { prefs, serviceState, liveSnapshot, perms ->
        // Eski/bayat servis verisinin güncel canlı ses okumasını ezmesini engelle
        val effectiveSnapshot = if (
            serviceState.isServiceRunning &&
            serviceState.volumeSnapshot.capturedAtElapsedMs >= liveSnapshot.capturedAtElapsedMs
        ) {
            serviceState.volumeSnapshot
        } else {
            liveSnapshot
        }

        MainUiState(
            autoRestoreEnabled = prefs.autoRestoreEnabled,
            monitorMediaEnabled = prefs.monitorMediaEnabled,
            delaySeconds = prefs.delaySeconds,
            thresholdPercent = prefs.thresholdPercent,
            darkModeOverride = prefs.darkModeOverride,
            volumeSnapshot = effectiveSnapshot,
            isServiceRunning = serviceState.isServiceRunning,
            isCountdownActive = serviceState.isCountdownActive && prefs.autoRestoreEnabled,
            remainingSeconds = serviceState.remainingSeconds,
            totalCountdownSeconds = serviceState.totalCountdownSeconds,
            pendingRingRestore = serviceState.pendingRingRestore,
            pendingNotifRestore = serviceState.pendingNotifRestore,
            pendingMusicRestore = serviceState.pendingMusicRestore,
            pendingAlarmRestore = serviceState.pendingAlarmRestore,
            hasNotificationPermission = perms.first,
            isIgnoringBatteryOptimizations = perms.second,
            lastEventMessage = serviceState.lastEventMessage,
            lastEventIsError = serviceState.lastEventIsError,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(
            volumeSnapshot = audioController.readSnapshot(),
            hasNotificationPermission = readPermissionFlags().first,
            isIgnoringBatteryOptimizations = readPermissionFlags().second,
        ),
    )

    init {
        registerLocalObservers()
        viewModelScope.launch {
            val prefs = settingsRepository.getPreferences()
            JobSchedulerHelper.ensureScheduled(appContext, prefs.autoRestoreEnabled)
            if (prefs.autoRestoreEnabled) {
                startMonitorService()
            }
        }
        viewModelScope.launch {
            while (isActive) {
                localSnapshot.value = audioController.readSnapshot()
                delay(350L)
            }
        }
    }

    override fun onCleared() {
        unregisterLocalObservers()
        super.onCleared()
    }

    fun refreshSystemStatus() {
        localSnapshot.value = audioController.readSnapshot()
        permissionState.value = readPermissionFlags()
        val enabled = uiState.value.autoRestoreEnabled
        JobSchedulerHelper.ensureScheduled(appContext, enabled)
        if (enabled) {
            startMonitorService(action = VolumeMonitorService.ACTION_REFRESH_STATE)
        }
    }

    fun setAutoRestoreEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAutoRestoreEnabled(enabled)
            JobSchedulerHelper.ensureScheduled(appContext, enabled)
            if (enabled) {
                startMonitorService()
            } else {
                stopMonitorService()
            }
        }
    }

    fun setMonitorMediaEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setMonitorMediaEnabled(enabled)
            notifyServiceRefresh()
        }
    }

    fun setDelaySeconds(seconds: Int) {
        viewModelScope.launch {
            settingsRepository.setDelaySeconds(seconds)
        }
    }

    fun setThresholdPercent(percent: Int) {
        viewModelScope.launch {
            settingsRepository.setThresholdPercent(percent)
            notifyServiceRefresh()
        }
    }

    fun setDarkModeEnabled(dark: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDarkModeEnabled(dark)
        }
    }

    fun cancelActiveTimer() {
        val intent = Intent(appContext, VolumeMonitorService::class.java).apply {
            action = VolumeMonitorService.ACTION_CANCEL_TIMER
        }
        try {
            appContext.startService(intent)
        } catch (_: Exception) {
            try {
                ContextCompat.startForegroundService(appContext, intent)
            } catch (_: Exception) {
            }
        }
    }

    fun setRingVolume(volume: Int) {
        val success = audioController.setStreamVolume(AudioManager.STREAM_RING, volume)
        localSnapshot.value = audioController.readSnapshot()
        if (!success && volume == 0) {
            VolumeMonitorStateHolder.update {
                it.copy(
                    lastEventMessage = "Bu cihazda sesi 0'a çekmek için Rahatsız Etmeyin (Bildirim İlkesi) izni gerekli.",
                    lastEventIsError = true,
                )
            }
        }
        notifyServiceRefresh()
    }

    fun setNotificationVolume(volume: Int) {
        val success = audioController.setStreamVolume(AudioManager.STREAM_NOTIFICATION, volume)
        localSnapshot.value = audioController.readSnapshot()
        if (!success && volume == 0) {
            VolumeMonitorStateHolder.update {
                it.copy(
                    lastEventMessage = "Bildirim sesini 0'a çekmek için Rahatsız Etmeyin (Bildirim İlkesi) izni gerekli.",
                    lastEventIsError = true,
                )
            }
        }
        notifyServiceRefresh()
    }

    fun setMusicVolume(volume: Int) {
        audioController.setStreamVolume(AudioManager.STREAM_MUSIC, volume)
        localSnapshot.value = audioController.readSnapshot()
        notifyServiceRefresh()
    }

    fun setAlarmVolume(volume: Int) {
        audioController.setStreamVolume(AudioManager.STREAM_ALARM, volume)
        localSnapshot.value = audioController.readSnapshot()
        notifyServiceRefresh()
    }

    fun dismissEventMessage() {
        VolumeMonitorStateHolder.clearEventMessage()
    }

    private fun notifyServiceRefresh() {
        if (!uiState.value.autoRestoreEnabled) return
        startMonitorService(action = VolumeMonitorService.ACTION_REFRESH_STATE)
    }

    private fun startMonitorService(action: String = VolumeMonitorService.ACTION_START_MONITORING) {
        val intent = Intent(appContext, VolumeMonitorService::class.java).apply {
            this.action = action
        }
        try {
            ContextCompat.startForegroundService(appContext, intent)
        } catch (e: Exception) {
            VolumeMonitorStateHolder.update {
                it.copy(
                    lastEventMessage = "Arka plan servisi başlatılamadı: ${e.localizedMessage ?: "Sistem kısıtlaması"}",
                    lastEventIsError = true,
                )
            }
        }
    }

    private fun stopMonitorService() {
        val intent = Intent(appContext, VolumeMonitorService::class.java).apply {
            action = VolumeMonitorService.ACTION_STOP_MONITORING
        }
        try {
            appContext.startService(intent)
        } catch (_: Exception) {
        }
    }

    private fun readPermissionFlags(): Pair<Boolean, Boolean> {
        val hasNotif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        val ignoringBattery = audioController.isIgnoringBatteryOptimizations()
        return hasNotif to ignoringBattery
    }

    private fun registerLocalObservers() {
        appContext.contentResolver.registerContentObserver(
            Settings.System.CONTENT_URI,
            true,
            settingsObserver,
        )
        val filter = IntentFilter().apply {
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction("android.media.INTERNAL_RINGER_MODE_CHANGED_ACTION")
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction("android.media.STREAM_MUTE_CHANGED_ACTION")
            addAction(android.app.NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
        }
        ContextCompat.registerReceiver(
            appContext,
            volumeReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED,
        )
    }

    private fun unregisterLocalObservers() {
        try {
            appContext.contentResolver.unregisterContentObserver(settingsObserver)
        } catch (_: Exception) {
        }
        try {
            appContext.unregisterReceiver(volumeReceiver)
        } catch (_: Exception) {
        }
    }
}
