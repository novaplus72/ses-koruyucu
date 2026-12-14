package com.example.audio

import com.example.data.ActiveCountdownState

/**
 * Zil, bildirim ve isteğe bağlı medya sesi geri sayım durumunu yöneten saf durum makinesi.
 * Zamanlayıcının ne zaman başlayacağını, iptal edileceğini veya tetikleneceğini belirler.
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

    private var suppressedRingZero: Boolean = false
    private var suppressedNotifZero: Boolean = false
    private var suppressedMusicZero: Boolean = false

    sealed interface Transition {
        data object None : Transition
        data class Started(val targetEndElapsedMs: Long, val delaySeconds: Int) : Transition
        data object CancelledByVolumeRaise : Transition
        data object CancelledByDisable : Transition
        data class Expired(
            val restoreRing: Boolean,
            val restoreNotification: Boolean,
            val restoreMusic: Boolean,
        ) : Transition
    }

    fun evaluate(
        autoRestoreEnabled: Boolean,
        ringIsZero: Boolean,
        notifIsZero: Boolean,
        musicIsZero: Boolean = false,
        delaySeconds: Int,
        nowElapsedMs: Long,
    ): Transition {
        if (!autoRestoreEnabled) {
            val wasActive = activeTargetEndElapsedMs != null
            resetAll()
            return if (wasActive) Transition.CancelledByDisable else Transition.None
        }

        // Ses kullanıcının müdahalesiyle 0'ın üzerine çıktıysa ilgili bastırma ve hedef bayraklarını temizle
        if (!ringIsZero) {
            suppressedRingZero = false
            armedForRing = false
        }
        if (!notifIsZero) {
            suppressedNotifZero = false
            armedForNotif = false
        }
        if (!musicIsZero) {
            suppressedMusicZero = false
            armedForMusic = false
        }

        // Aktif zamanlayıcı varsa ve beklenen tüm akışlar artık 0 değilse iptal et
        if (activeTargetEndElapsedMs != null && !armedForRing && !armedForNotif && !armedForMusic) {
            activeTargetEndElapsedMs = null
            return Transition.CancelledByVolumeRaise
        }

        // Yeni sıfıra düşen akış var mı?
        val newRingZero = ringIsZero && !suppressedRingZero && !armedForRing
        val newNotifZero = notifIsZero && !suppressedNotifZero && !armedForNotif
        val newMusicZero = musicIsZero && !suppressedMusicZero && !armedForMusic

        if (newRingZero) armedForRing = true
        if (newNotifZero) armedForNotif = true
        if (newMusicZero) armedForMusic = true

        // Zamanlayıcı zaten aktifse sürenin dolup dolmadığını kontrol et
        val currentTarget = activeTargetEndElapsedMs
        if (currentTarget != null) {
            if (nowElapsedMs >= currentTarget) {
                val restoreRing = armedForRing && ringIsZero
                val restoreNotif = armedForNotif && notifIsZero
                val restoreMusic = armedForMusic && musicIsZero
                activeTargetEndElapsedMs = null
                armedForRing = false
                armedForNotif = false
                armedForMusic = false
                return if (restoreRing || restoreNotif || restoreMusic) {
                    Transition.Expired(
                        restoreRing = restoreRing,
                        restoreNotification = restoreNotif,
                        restoreMusic = restoreMusic,
                    )
                } else {
                    Transition.CancelledByVolumeRaise
                }
            }
            return Transition.None
        }

        // Henüz aktif zamanlayıcı yoksa ve yeni sıfıra düşen akış varsa geri sayımı başlat
        if (newRingZero || newNotifZero || newMusicZero) {
            val safeDelay = delaySeconds.coerceAtLeast(1)
            val targetEnd = nowElapsedMs + safeDelay * 1000L
            activeTargetEndElapsedMs = targetEnd
            totalDurationSeconds = safeDelay
            return Transition.Started(targetEndElapsedMs = targetEnd, delaySeconds = safeDelay)
        }

        return Transition.None
    }

    fun cancelManually(ringIsZero: Boolean, notifIsZero: Boolean, musicIsZero: Boolean = false) {
        if (ringIsZero) suppressedRingZero = true
        if (notifIsZero) suppressedNotifZero = true
        if (musicIsZero) suppressedMusicZero = true
        armedForRing = false
        armedForNotif = false
        armedForMusic = false
        activeTargetEndElapsedMs = null
    }

    fun suppressWhileZero(ringIsZero: Boolean, notifIsZero: Boolean, musicIsZero: Boolean = false) {
        if (ringIsZero) suppressedRingZero = true
        if (notifIsZero) suppressedNotifZero = true
        if (musicIsZero) suppressedMusicZero = true
        armedForRing = false
        armedForNotif = false
        armedForMusic = false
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
        )
    }

    private fun resetAll() {
        activeTargetEndElapsedMs = null
        armedForRing = false
        armedForNotif = false
        armedForMusic = false
        suppressedRingZero = false
        suppressedNotifZero = false
        suppressedMusicZero = false
    }
}
