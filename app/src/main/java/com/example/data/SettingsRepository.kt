package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ses_koruyucu_prefs")

data class UserPreferences(
    val autoRestoreEnabled: Boolean = true,
    val monitorMediaEnabled: Boolean = true,
    val delaySeconds: Int = DEFAULT_DELAY_SECONDS,
    val thresholdPercent: Int = DEFAULT_THRESHOLD_PERCENT,
    val darkModeOverride: Boolean? = null,
) {
    companion object {
        const val DEFAULT_DELAY_SECONDS = 300 // 5 dakika
        const val DEFAULT_THRESHOLD_PERCENT = 85
    }
}

data class ActiveCountdownState(
    val targetEndWallMs: Long = 0L,
    val totalDurationSeconds: Int = UserPreferences.DEFAULT_DELAY_SECONDS,
    val armedRing: Boolean = false,
    val armedNotif: Boolean = false,
    val armedMusic: Boolean = false,
    val armedAlarm: Boolean = false,
) {
    val isActive: Boolean
        get() = targetEndWallMs > 0L && (armedRing || armedNotif || armedMusic || armedAlarm)
}

class SettingsRepository(private val context: Context) {

    private object Keys {
        val AUTO_RESTORE_ENABLED = booleanPreferencesKey("auto_restore_enabled")
        val MONITOR_MEDIA_ENABLED = booleanPreferencesKey("monitor_media_enabled")
        val DELAY_SECONDS = intPreferencesKey("delay_seconds")
        val THRESHOLD_PERCENT = intPreferencesKey("threshold_percent")
        val DARK_MODE_OVERRIDE = booleanPreferencesKey("dark_mode_override")

        val COUNTDOWN_TARGET_WALL_MS = longPreferencesKey("countdown_target_wall_ms")
        val COUNTDOWN_TOTAL_SECONDS = intPreferencesKey("countdown_total_seconds")
        val COUNTDOWN_ARMED_RING = booleanPreferencesKey("countdown_armed_ring")
        val COUNTDOWN_ARMED_NOTIF = booleanPreferencesKey("countdown_armed_notif")
        val COUNTDOWN_ARMED_MUSIC = booleanPreferencesKey("countdown_armed_music")
        val COUNTDOWN_ARMED_ALARM = booleanPreferencesKey("countdown_armed_alarm")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            autoRestoreEnabled = prefs[Keys.AUTO_RESTORE_ENABLED] ?: true,
            monitorMediaEnabled = prefs[Keys.MONITOR_MEDIA_ENABLED] ?: true,
            delaySeconds = (prefs[Keys.DELAY_SECONDS] ?: UserPreferences.DEFAULT_DELAY_SECONDS)
                .coerceIn(MIN_DELAY_SECONDS, MAX_DELAY_SECONDS),
            thresholdPercent = (prefs[Keys.THRESHOLD_PERCENT] ?: UserPreferences.DEFAULT_THRESHOLD_PERCENT)
                .coerceIn(MIN_THRESHOLD_PERCENT, MAX_THRESHOLD_PERCENT),
            darkModeOverride = prefs[Keys.DARK_MODE_OVERRIDE],
        )
    }

    suspend fun getPreferences(): UserPreferences = preferencesFlow.first()

    suspend fun setAutoRestoreEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_RESTORE_ENABLED] = enabled
        }
    }

    suspend fun setMonitorMediaEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MONITOR_MEDIA_ENABLED] = enabled
        }
    }

    suspend fun setDelaySeconds(seconds: Int) {
        val clamped = seconds.coerceIn(MIN_DELAY_SECONDS, MAX_DELAY_SECONDS)
        context.dataStore.edit { prefs ->
            prefs[Keys.DELAY_SECONDS] = clamped
        }
    }

    suspend fun setThresholdPercent(percent: Int) {
        val clamped = percent.coerceIn(MIN_THRESHOLD_PERCENT, MAX_THRESHOLD_PERCENT)
        context.dataStore.edit { prefs ->
            prefs[Keys.THRESHOLD_PERCENT] = clamped
        }
    }

    suspend fun setDarkModeEnabled(dark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE_OVERRIDE] = dark
        }
    }

    suspend fun getActiveCountdown(): ActiveCountdownState {
        val prefs = context.dataStore.data.first()
        return ActiveCountdownState(
            targetEndWallMs = prefs[Keys.COUNTDOWN_TARGET_WALL_MS] ?: 0L,
            totalDurationSeconds = prefs[Keys.COUNTDOWN_TOTAL_SECONDS] ?: UserPreferences.DEFAULT_DELAY_SECONDS,
            armedRing = prefs[Keys.COUNTDOWN_ARMED_RING] ?: false,
            armedNotif = prefs[Keys.COUNTDOWN_ARMED_NOTIF] ?: false,
            armedMusic = prefs[Keys.COUNTDOWN_ARMED_MUSIC] ?: false,
            armedAlarm = prefs[Keys.COUNTDOWN_ARMED_ALARM] ?: false,
        )
    }

    suspend fun saveActiveCountdown(state: ActiveCountdownState) {
        context.dataStore.edit { prefs ->
            prefs[Keys.COUNTDOWN_TARGET_WALL_MS] = state.targetEndWallMs
            prefs[Keys.COUNTDOWN_TOTAL_SECONDS] = state.totalDurationSeconds
            prefs[Keys.COUNTDOWN_ARMED_RING] = state.armedRing
            prefs[Keys.COUNTDOWN_ARMED_NOTIF] = state.armedNotif
            prefs[Keys.COUNTDOWN_ARMED_MUSIC] = state.armedMusic
            prefs[Keys.COUNTDOWN_ARMED_ALARM] = state.armedAlarm
        }
    }

    suspend fun clearActiveCountdown() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.COUNTDOWN_TARGET_WALL_MS)
            prefs.remove(Keys.COUNTDOWN_TOTAL_SECONDS)
            prefs.remove(Keys.COUNTDOWN_ARMED_RING)
            prefs.remove(Keys.COUNTDOWN_ARMED_NOTIF)
            prefs.remove(Keys.COUNTDOWN_ARMED_MUSIC)
            prefs.remove(Keys.COUNTDOWN_ARMED_ALARM)
        }
    }

    companion object {
        const val MIN_DELAY_SECONDS = 10
        const val MAX_DELAY_SECONDS = 3600 // 60 dakika
        const val MIN_THRESHOLD_PERCENT = 0
        const val MAX_THRESHOLD_PERCENT = 95
    }
}
