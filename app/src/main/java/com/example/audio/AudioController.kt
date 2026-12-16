package com.example.audio

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.os.PowerManager
import android.os.SystemClock
import com.example.data.UserPreferences
import kotlin.math.roundToInt

data class VolumeSnapshot(
    val ringVolume: Int = 0,
    val ringMaxVolume: Int = 15,
    val notificationVolume: Int = 0,
    val notificationMaxVolume: Int = 15,
    val musicVolume: Int = 0,
    val musicMaxVolume: Int = 15,
    val alarmVolume: Int = 0,
    val alarmMaxVolume: Int = 15,
    val isRingMuted: Boolean = false,
    val isNotificationMuted: Boolean = false,
    val isMusicMuted: Boolean = false,
    val isAlarmMuted: Boolean = false,
    val ringerMode: Int = AudioManager.RINGER_MODE_NORMAL,
    val isDndActive: Boolean = false,
    val hasNotificationPolicyAccess: Boolean = false,
    val capturedAtElapsedMs: Long = 0L,
) {
    val ringPercent: Int
        get() = if (isRingZero) 0 else ((ringVolume.toFloat() / ringMaxVolume.coerceAtLeast(1)) * 100f).roundToInt()

    val notificationPercent: Int
        get() = if (isNotificationZero) 0 else ((notificationVolume.toFloat() / notificationMaxVolume.coerceAtLeast(1)) * 100f).roundToInt()

    val musicPercent: Int
        get() = if (isMusicZero) 0 else ((musicVolume.toFloat() / musicMaxVolume.coerceAtLeast(1)) * 100f).roundToInt()

    val alarmPercent: Int
        get() = if (isAlarmZero) 0 else ((alarmVolume.toFloat() / alarmMaxVolume.coerceAtLeast(1)) * 100f).roundToInt()

    val isRingZero: Boolean
        get() = ringVolume <= 0 || isRingMuted || ringerMode != AudioManager.RINGER_MODE_NORMAL

    val isNotificationZero: Boolean
        get() = notificationVolume <= 0 || isNotificationMuted || ringerMode == AudioManager.RINGER_MODE_SILENT

    val isMusicZero: Boolean
        get() = musicVolume <= 0 || isMusicMuted

    val isAlarmZero: Boolean
        get() = alarmVolume <= 0 || isAlarmMuted

    fun isRingBelowThreshold(thresholdPercent: Int): Boolean {
        return isRingZero || (thresholdPercent > 0 && ringPercent < thresholdPercent)
    }

    fun isNotificationBelowThreshold(thresholdPercent: Int): Boolean {
        return isNotificationZero || (thresholdPercent > 0 && notificationPercent < thresholdPercent)
    }

    fun isMusicBelowThreshold(thresholdPercent: Int): Boolean {
        return isMusicZero || (thresholdPercent > 0 && musicPercent < thresholdPercent)
    }

    fun isAlarmBelowThreshold(thresholdPercent: Int): Boolean {
        return isAlarmZero || (thresholdPercent > 0 && alarmPercent < thresholdPercent)
    }
}

sealed interface RestoreResult {
    data class Restored(
        val restoredRing: Boolean,
        val restoredNotification: Boolean,
        val restoredMusic: Boolean,
        val restoredAlarm: Boolean = false,
    ) : RestoreResult
    data object AlreadyAboveThreshold : RestoreResult
    data object MissingDndPermission : RestoreResult
    data class Failed(val errorMessage: String) : RestoreResult
}

class AudioController(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager

    fun readSnapshot(): VolumeSnapshot {
        val ringMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_RING).coerceAtLeast(1)
        val notifMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION).coerceAtLeast(1)
        val musicMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val alarmMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM).coerceAtLeast(1)

        val rawRingVol = audioManager.getStreamVolume(AudioManager.STREAM_RING).coerceIn(0, ringMax)
        val rawNotifVol = audioManager.getStreamVolume(AudioManager.STREAM_NOTIFICATION).coerceIn(0, notifMax)
        val rawMusicVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, musicMax)
        val rawAlarmVol = audioManager.getStreamVolume(AudioManager.STREAM_ALARM).coerceIn(0, alarmMax)

        val ringerMode = audioManager.ringerMode
        val ringMuted = audioManager.isStreamMute(AudioManager.STREAM_RING)
        val notifMuted = audioManager.isStreamMute(AudioManager.STREAM_NOTIFICATION)
        val musicMuted = audioManager.isStreamMute(AudioManager.STREAM_MUSIC)
        val alarmMuted = audioManager.isStreamMute(AudioManager.STREAM_ALARM)
        val isDnd = notificationManager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL

        val effectiveRingVol = if (ringMuted || ringerMode != AudioManager.RINGER_MODE_NORMAL) 0 else rawRingVol
        val effectiveNotifVol = if (notifMuted || ringerMode == AudioManager.RINGER_MODE_SILENT) 0 else rawNotifVol
        val effectiveMusicVol = if (musicMuted) 0 else rawMusicVol
        val effectiveAlarmVol = if (alarmMuted) 0 else rawAlarmVol

        return VolumeSnapshot(
            ringVolume = effectiveRingVol,
            ringMaxVolume = ringMax,
            notificationVolume = effectiveNotifVol,
            notificationMaxVolume = notifMax,
            musicVolume = effectiveMusicVol,
            musicMaxVolume = musicMax,
            alarmVolume = effectiveAlarmVol,
            alarmMaxVolume = alarmMax,
            isRingMuted = ringMuted,
            isNotificationMuted = notifMuted,
            isMusicMuted = musicMuted,
            isAlarmMuted = alarmMuted,
            ringerMode = ringerMode,
            isDndActive = isDnd,
            hasNotificationPolicyAccess = notificationManager.isNotificationPolicyAccessGranted,
            capturedAtElapsedMs = SystemClock.elapsedRealtime(),
        )
    }

    fun isIgnoringBatteryOptimizations(): Boolean {
        return powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun setStreamVolume(streamType: Int, volume: Int): Boolean {
        val max = audioManager.getStreamMaxVolume(streamType)
        val target = volume.coerceIn(0, max)
        return try {
            if (target > 0) {
                if (streamType == AudioManager.STREAM_RING || streamType == AudioManager.STREAM_NOTIFICATION) {
                    if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
                        if (notificationManager.isNotificationPolicyAccessGranted) {
                            audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
                        } else if (audioManager.ringerMode == AudioManager.RINGER_MODE_VIBRATE) {
                            audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
                        }
                    }
                }
                audioManager.adjustStreamVolume(streamType, AudioManager.ADJUST_UNMUTE, 0)
            }
            audioManager.setStreamVolume(streamType, target, 0)
            true
        } catch (_: SecurityException) {
            if (target == 0) {
                try {
                    if (streamType == AudioManager.STREAM_RING) {
                        audioManager.ringerMode = AudioManager.RINGER_MODE_VIBRATE
                        return true
                    } else {
                        audioManager.adjustStreamVolume(streamType, AudioManager.ADJUST_MUTE, 0)
                        return audioManager.getStreamVolume(streamType) == 0 ||
                            audioManager.isStreamMute(streamType)
                    }
                } catch (_: SecurityException) {
                    false
                }
            } else {
                false
            }
        }
    }

    fun restoreStreamsToMax(
        restoreRing: Boolean,
        restoreNotification: Boolean,
        restoreMusic: Boolean = false,
        restoreAlarm: Boolean = false,
        thresholdPercent: Int = UserPreferences.DEFAULT_THRESHOLD_PERCENT,
    ): RestoreResult {
        val current = readSnapshot()
        val shouldRestoreRing = restoreRing && current.isRingBelowThreshold(thresholdPercent)
        val shouldRestoreNotif = restoreNotification && current.isNotificationBelowThreshold(thresholdPercent)
        val shouldRestoreMusic = restoreMusic && current.isMusicBelowThreshold(thresholdPercent)
        val shouldRestoreAlarm = restoreAlarm && current.isAlarmBelowThreshold(thresholdPercent)

        if (!shouldRestoreRing && !shouldRestoreNotif && !shouldRestoreMusic && !shouldRestoreAlarm) {
            return RestoreResult.AlreadyAboveThreshold
        }

        val needsRingerModeReset = (shouldRestoreRing || shouldRestoreNotif) &&
            (current.ringerMode == AudioManager.RINGER_MODE_SILENT || current.isDndActive)
        if (needsRingerModeReset && !current.hasNotificationPolicyAccess) {
            return RestoreResult.MissingDndPermission
        }

        return try {
            if (shouldRestoreRing || shouldRestoreNotif) {
                if (current.hasNotificationPolicyAccess) {
                    if (current.isDndActive) {
                        notificationManager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
                    }
                    if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
                        audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
                    }
                } else if (audioManager.ringerMode == AudioManager.RINGER_MODE_VIBRATE) {
                    audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
                }
            }

            if (shouldRestoreRing) {
                audioManager.adjustStreamVolume(AudioManager.STREAM_RING, AudioManager.ADJUST_UNMUTE, 0)
                val maxRing = audioManager.getStreamMaxVolume(AudioManager.STREAM_RING)
                audioManager.setStreamVolume(AudioManager.STREAM_RING, maxRing, 0)
            }
            if (shouldRestoreNotif) {
                audioManager.adjustStreamVolume(AudioManager.STREAM_NOTIFICATION, AudioManager.ADJUST_UNMUTE, 0)
                val maxNotif = audioManager.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION)
                audioManager.setStreamVolume(AudioManager.STREAM_NOTIFICATION, maxNotif, 0)
            }
            if (shouldRestoreMusic) {
                audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0)
                val maxMusic = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxMusic, 0)
            }
            if (shouldRestoreAlarm) {
                audioManager.adjustStreamVolume(AudioManager.STREAM_ALARM, AudioManager.ADJUST_UNMUTE, 0)
                val maxAlarm = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
                audioManager.setStreamVolume(AudioManager.STREAM_ALARM, maxAlarm, 0)
            }

            RestoreResult.Restored(
                restoredRing = shouldRestoreRing,
                restoredNotification = shouldRestoreNotif,
                restoredMusic = shouldRestoreMusic,
                restoredAlarm = shouldRestoreAlarm,
            )
        } catch (_: SecurityException) {
            RestoreResult.MissingDndPermission
        } catch (e: Exception) {
            RestoreResult.Failed(e.localizedMessage ?: "Bilinmeyen hata")
        }
    }
}
