package com.example.service

import com.example.audio.VolumeSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MonitorServiceState(
    val isServiceRunning: Boolean = false,
    val volumeSnapshot: VolumeSnapshot = VolumeSnapshot(),
    val isCountdownActive: Boolean = false,
    val remainingSeconds: Int = 0,
    val totalCountdownSeconds: Int = 300,
    val pendingRingRestore: Boolean = false,
    val pendingNotifRestore: Boolean = false,
    val pendingMusicRestore: Boolean = false,
    val pendingAlarmRestore: Boolean = false,
    val lastEventMessage: String? = null,
    val lastEventIsError: Boolean = false,
)

object VolumeMonitorStateHolder {
    private val _state = MutableStateFlow(MonitorServiceState())
    val state: StateFlow<MonitorServiceState> = _state.asStateFlow()

    fun update(transform: (MonitorServiceState) -> MonitorServiceState) {
        _state.update(transform)
    }

    fun clearEventMessage() {
        _state.update { it.copy(lastEventMessage = null, lastEventIsError = false) }
    }
}
