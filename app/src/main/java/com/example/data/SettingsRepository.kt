package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ses_koruyucu_prefs")

data class UserPreferences(
    val autoRestoreEnabled: Boolean = true,
    val monitorMediaEnabled: Boolean = true,
    val delaySeconds: Int = DEFAULT_DELAY_SECONDS,
) {
    companion object {
        const val DEFAULT_DELAY_SECONDS = 300 // 5 dakika
    }
}

class SettingsRepository(private val context: Context) {

    private object Keys {
        val AUTO_RESTORE_ENABLED = booleanPreferencesKey("auto_restore_enabled")
        val MONITOR_MEDIA_ENABLED = booleanPreferencesKey("monitor_media_enabled")
        val DELAY_SECONDS = intPreferencesKey("delay_seconds")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            autoRestoreEnabled = prefs[Keys.AUTO_RESTORE_ENABLED] ?: true,
            monitorMediaEnabled = prefs[Keys.MONITOR_MEDIA_ENABLED] ?: true,
            delaySeconds = (prefs[Keys.DELAY_SECONDS] ?: UserPreferences.DEFAULT_DELAY_SECONDS)
                .coerceIn(MIN_DELAY_SECONDS, MAX_DELAY_SECONDS),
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

    companion object {
        const val MIN_DELAY_SECONDS = 10
        const val MAX_DELAY_SECONDS = 3600 // 60 dakika
    }
}
