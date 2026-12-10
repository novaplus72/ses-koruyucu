package com.example.audio

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.os.PowerManager
import kotlin.math.roundToInt

data class VolumeSnapshot(
    val ringVolume: Int = 0,
    val ringMaxVolume: Int = 15,
    val notificationVolume: Int = 0,
    val notificationMaxVolume: Int = 15,
    val isRingMuted: Boolean = false,
    val isNotificationMuted: Boolean = false,
    val ringerMode: Int = AudioManager.RINGER_MODE_NORMAL,
    val isDndActive: Boolean = false,
    val hasNotificationPolicyAccess: Boolean = false,
) {
    val ringPercent: Int
        get() = if (isRingZero) 0 else ((ringVolume.toFloat() / ringMaxVolume.coerceAtLeast(1)) * 100f).roundToInt()

    val notificationPercent: Int
        get() = if (isNotificationZero) 0 else ((notificationVolume.toFloat() / notificationMaxVolume.coerceAtLeast(1)) * 100f).roundToInt()

    val isRingZero: Boolean
        get() = ringVolume <= 0 || isRingMuted || ringerMode != AudioManager.RINGER_MODE_NORMAL

    val isNotificationZero: Boolean
        get() = notificationVolume <= 0 || isNotificationMuted || ringerMode == AudioManager.RINGER_MODE_SILENT
}

sealed interface RestoreResult {
    data class Restored(val restoredRing: Boolean, val restoredNotification: Boolean) : RestoreResult
    data object AlreadyAboveZero : RestoreResult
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
        val rawRingVol = audioManager.getStreamVolume(AudioManager.STREAM_RING).coerceIn(0, ringMax)
        val rawNotifVol = audioManager.getStreamVolume(AudioManager.STREAM_NOTIFICATION).coerceIn(0, notifMax)
        val ringerMode = audioManager.ringerMode
        val ringMuted = audioManager.isStreamMute(AudioManager.STREAM_RING)
        val notifMuted = audioManager.isStreamMute(AudioManager.STREAM_NOTIFICATION)
        val isDnd = notificationManager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL

        val effectiveRingVol = if (ringMuted || ringerMode != AudioManager.RINGER_MODE_NORMAL) 0 else rawRingVol
        val effectiveNotifVol = if (notifMuted || ringerMode == AudioManager.RINGER_MODE_SILENT) 0 else rawNotifVol

        return VolumeSnapshot(
            ringVolume = effectiveRingVol,
            ringMaxVolume = ringMax,
            notificationVolume = effectiveNotifVol,
            notificationMaxVolume = notifMax,
            isRingMuted = ringMuted,
            isNotificationMuted = notifMuted,
            ringerMode = ringerMode,
            isDndActive = isDnd,
            hasNotificationPolicyAccess = notificationManager.isNotificationPolicyAccessGranted,
        )
    }

    fun isIgnoringBatteryOptimizations(): Boolean {
        return powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    /**
     * Akış ses seviyesini ayarlar. DND izni yoksa ve 0'a çekilirken SecurityException oluşursa
     * önce Titreşim modu / ADJUST_MUTE yedeklerini dener; yine engellenirse false döner.
     */
    fun setStreamVolume(streamType: Int, volume: Int): Boolean {
        val max = audioManager.getStreamMaxVolume(streamType)
        val target = volume.coerceIn(0, max)
        return try {
            if (target > 0) {
                if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
                    if (notificationManager.isNotificationPolicyAccessGranted) {
                        audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
                    } else if (audioManager.ringerMode == AudioManager.RINGER_MODE_VIBRATE) {
                        // Titreşim modundan Normal'e geçiş çoğu cihazda DND izni gerektirmez
                        audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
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

    fun restoreStreamsToMax(restoreRing: Boolean, restoreNotification: Boolean): RestoreResult {
        val current = readSnapshot()
        val shouldRestoreRing = restoreRing && current.isRingZero
        val shouldRestoreNotif = restoreNotification && current.isNotificationZero

        if (!shouldRestoreRing && !shouldRestoreNotif) {
            return RestoreResult.AlreadyAboveZero
        }

        val needsRingerModeReset = current.ringerMode == AudioManager.RINGER_MODE_SILENT || current.isDndActive
        if (needsRingerModeReset && !current.hasNotificationPolicyAccess) {
            return RestoreResult.MissingDndPermission
        }

        return try {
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

            RestoreResult.Restored(
                restoredRing = shouldRestoreRing,
                restoredNotification = shouldRestoreNotif,
            )
        } catch (_: SecurityException) {
            RestoreResult.MissingDndPermission
        } catch (e: Exception) {
            RestoreResult.Failed(e.localizedMessage ?: "Bilinmeyen hata")
        }
    }
}
