package com.example.audio

import com.example.data.ActiveCountdownState

/**
 * Zil, bildirim, alarm ve isteğe bağlı medya sesi geri sayım durumunu yöneten saf durum makinesi.
 * Ses düzeyi %85 eşiğinin altına düştüğünde zamanlayıcının ne zaman başlayacağını,
 * iptal edileceğini veya tetikleneceğini belirler.
 */
class CountdownStateMachine {

    var activeTargetEndElapsedMs: Long? = null
        private set

    var totalDurationSeconds: Int = 300
        private set

    var armedForRing: Boolean = false
        private set

    var armedForNotif: Boolean = false
        private set

    var armedForMusic: Boolean = false
        private set

    var armedForAlarm: Boolean = false
        private set

    private var suppressedRingLow: Boolean = false
    private var suppressedNotifLow: Boolean = false
    private var suppressedMusicLow: Boolean = false
    private var suppressedAlarmLow: Boolean = false

    sealed interface Transition {
        data object None : Transition
        data class Started(val targetEndElapsedMs: Long, val delaySeconds: Int) : Transition
        data object CancelledByVolumeRaise : Transition
        data object CancelledByDisable : Transition
        data class Expired(
            val restoreRing: Boolean,
            val restoreNotification: Boolean,
            val restoreMusic: Boolean,
            val restoreAlarm: Boolean = false,
        ) : Transition
    }

    fun evaluate(
        autoRestoreEnabled: Boolean,
        ringIsLow: Boolean,
        notifIsLow: Boolean,
        musicIsLow: Boolean = false,
        alarmIsLow: Boolean = false,
        delaySeconds: Int,
        nowElapsedMs: Long,
    ): Transition {
        if (!autoRestoreEnabled) {
            val wasActive = activeTargetEndElapsedMs != null
            resetAll()
            return if (wasActive) Transition.CancelledByDisable else Transition.None
        }

        // Ses kullanıcının müdahalesiyle eşiğin (%85) üzerine çıktıysa ilgili bastırma ve hedef bayraklarını temizle
        if (!ringIsLow) {
            suppressedRingLow = false
            armedForRing = false
        }
        if (!notifIsLow) {
            suppressedNotifLow = false
            armedForNotif = false
        }
        if (!musicIsLow) {
            suppressedMusicLow = false
            armedForMusic = false
        }
        if (!alarmIsLow) {
            suppressedAlarmLow = false
            armedForAlarm = false
        }

        // Aktif zamanlayıcı varsa ve beklenen tüm akışlar artık eşiğin üzerindeyse iptal et
        if (activeTargetEndElapsedMs != null &&
            !armedForRing && !armedForNotif && !armedForMusic && !armedForAlarm
        ) {
            activeTargetEndElapsedMs = null
            return Transition.CancelledByVolumeRaise
        }

        // Yeni eşiğin altına düşen akış var mı?
        val newRingLow = ringIsLow && !suppressedRingLow && !armedForRing
        val newNotifLow = notifIsLow && !suppressedNotifLow && !armedForNotif
        val newMusicLow = musicIsLow && !suppressedMusicLow && !armedForMusic
        val newAlarmLow = alarmIsLow && !suppressedAlarmLow && !armedForAlarm

        if (newRingLow) armedForRing = true
        if (newNotifLow) armedForNotif = true
        if (newMusicLow) armedForMusic = true
        if (newAlarmLow) armedForAlarm = true

        // Zamanlayıcı zaten aktifse sürenin dolup dolmadığını kontrol et
        val currentTarget = activeTargetEndElapsedMs
        if (currentTarget != null) {
            if (nowElapsedMs >= currentTarget) {
                val restoreRing = armedForRing && ringIsLow
                val restoreNotif = armedForNotif && notifIsLow
                val restoreMusic = armedForMusic && musicIsLow
                val restoreAlarm = armedForAlarm && alarmIsLow
                activeTargetEndElapsedMs = null
                armedForRing = false
                armedForNotif = false
                armedForMusic = false
                armedForAlarm = false
                return if (restoreRing || restoreNotif || restoreMusic || restoreAlarm) {
                    Transition.Expired(
                        restoreRing = restoreRing,
                        restoreNotification = restoreNotif,
                        restoreMusic = restoreMusic,
                        restoreAlarm = restoreAlarm,
                    )
                } else {
                    Transition.CancelledByVolumeRaise
                }
            }
            return Transition.None
        }

        // Henüz aktif zamanlayıcı yoksa ve yeni eşiğin altına düşen akış varsa geri sayımı başlat
        if (newRingLow || newNotifLow || newMusicLow || newAlarmLow) {
            val safeDelay = delaySeconds.coerceAtLeast(1)
            val targetEnd = nowElapsedMs + safeDelay * 1000L
            activeTargetEndElapsedMs = targetEnd
            totalDurationSeconds = safeDelay
            return Transition.Started(targetEndElapsedMs = targetEnd, delaySeconds = safeDelay)
        }

        return Transition.None
    }

    fun cancelManually(
        ringIsLow: Boolean,
        notifIsLow: Boolean,
        musicIsLow: Boolean = false,
        alarmIsLow: Boolean = false,
    ) {
        if (ringIsLow) suppressedRingLow = true
        if (notifIsLow) suppressedNotifLow = true
        if (musicIsLow) suppressedMusicLow = true
        if (alarmIsLow) suppressedAlarmLow = true
        armedForRing = false
        armedForNotif = false
        armedForMusic = false
        armedForAlarm = false
        activeTargetEndElapsedMs = null
    }

    fun suppressWhileLow(
        ringIsLow: Boolean,
        notifIsLow: Boolean,
        musicIsLow: Boolean = false,
        alarmIsLow: Boolean = false,
    ) {
        if (ringIsLow) suppressedRingLow = true
        if (notifIsLow) suppressedNotifLow = true
        if (musicIsLow) suppressedMusicLow = true
        if (alarmIsLow) suppressedAlarmLow = true
        armedForRing = false
        armedForNotif = false
        armedForMusic = false
        armedForAlarm = false
        activeTargetEndElapsedMs = null
    }

    fun rescheduleIfActive(newDelaySeconds: Int, nowElapsedMs: Long): Long? {
        if (activeTargetEndElapsedMs == null) return null
        val safeDelay = newDelaySeconds.coerceAtLeast(1)
        val newTarget = nowElapsedMs + safeDelay * 1000L
        activeTargetEndElapsedMs = newTarget
        totalDurationSeconds = safeDelay
        return newTarget
    }

    fun remainingSeconds(nowElapsedMs: Long): Int {
        val target = activeTargetEndElapsedMs ?: return 0
        val diffMs = (target - nowElapsedMs).coerceAtLeast(0L)
        return ((diffMs + 999L) / 1000L).toInt()
    }

    /**
     * Süreç sistem tarafından sonlandırılıp yeniden başlatıldığında kayıtlı geri sayımı yükler.
     */
    fun restoreFromPersisted(
        saved: ActiveCountdownState,
        nowWallMs: Long,
        nowElapsedMs: Long,
    ): Boolean {
        if (!saved.isActive) return false
        val maxWindowMs = saved.totalDurationSeconds.coerceAtLeast(1) * 1000L
        val remainingMs = (saved.targetEndWallMs - nowWallMs).coerceIn(0L, maxWindowMs)
        activeTargetEndElapsedMs = nowElapsedMs + remainingMs
        totalDurationSeconds = saved.totalDurationSeconds.coerceAtLeast(1)
        armedForRing = saved.armedRing
        armedForNotif = saved.armedNotif
        armedForMusic = saved.armedMusic
        armedForAlarm = saved.armedAlarm
        return true
    }

    fun exportActiveState(nowWallMs: Long, nowElapsedMs: Long): ActiveCountdownState? {
        val targetElapsed = activeTargetEndElapsedMs ?: return null
        val remainingMs = (targetElapsed - nowElapsedMs).coerceAtLeast(0L)
        return ActiveCountdownState(
            targetEndWallMs = nowWallMs + remainingMs,
            totalDurationSeconds = totalDurationSeconds,
            armedRing = armedForRing,
            armedNotif = armedForNotif,
            armedMusic = armedForMusic,
            armedAlarm = armedForAlarm,
        )
    }

    private fun resetAll() {
        activeTargetEndElapsedMs = null
        armedForRing = false
        armedForNotif = false
        armedForMusic = false
        armedForAlarm = false
        suppressedRingLow = false
        suppressedNotifLow = false
        suppressedMusicLow = false
        suppressedAlarmLow = false
    }
}
