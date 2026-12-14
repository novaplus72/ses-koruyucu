package com.example

import com.example.audio.CountdownStateMachine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CountdownStateMachineTest {

    @Test
    fun `ring drops to zero starts 5 minute countdown and expires to restore`() {
        val sm = CountdownStateMachine()

        val t0 = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsZero = true,
            notifIsZero = false,
            delaySeconds = 300,
            nowElapsedMs = 1_000L,
        )
        assertTrue(t0 is CountdownStateMachine.Transition.Started)
        assertEquals(301_000L, sm.activeTargetEndElapsedMs)
        assertEquals(300, sm.remainingSeconds(1_000L))

        val mid = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsZero = true,
            notifIsZero = false,
            delaySeconds = 300,
            nowElapsedMs = 151_000L,
        )
        assertEquals(CountdownStateMachine.Transition.None, mid)
        assertEquals(150, sm.remainingSeconds(151_000L))

        val end = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsZero = true,
            notifIsZero = false,
            delaySeconds = 300,
            nowElapsedMs = 301_000L,
        )
        assertEquals(
            CountdownStateMachine.Transition.Expired(
                restoreRing = true,
                restoreNotification = false,
                restoreMusic = false,
            ),
            end,
        )
        assertNull(sm.activeTargetEndElapsedMs)
    }

    @Test
    fun `raising volume above zero cancels active countdown`() {
        val sm = CountdownStateMachine()
        sm.evaluate(
            autoRestoreEnabled = true,
            ringIsZero = true,
            notifIsZero = true,
            delaySeconds = 300,
            nowElapsedMs = 10_000L,
        )
        assertTrue(sm.activeTargetEndElapsedMs != null)

        val cancelled = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsZero = false,
            notifIsZero = false,
            delaySeconds = 300,
            nowElapsedMs = 50_000L,
        )
        assertEquals(CountdownStateMachine.Transition.CancelledByVolumeRaise, cancelled)
        assertNull(sm.activeTargetEndElapsedMs)
    }

    @Test
    fun `manual cancel suppresses restart until volume is raised above zero`() {
        val sm = CountdownStateMachine()
        sm.evaluate(
            autoRestoreEnabled = true,
            ringIsZero = true,
            notifIsZero = false,
            delaySeconds = 300,
            nowElapsedMs = 10_000L,
        )
        sm.cancelManually(ringIsZero = true, notifIsZero = false)
        assertNull(sm.activeTargetEndElapsedMs)

        // Hâlâ sıfırdayken tekrar başlamamalı
        val stillZero = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsZero = true,
            notifIsZero = false,
            delaySeconds = 300,
            nowElapsedMs = 20_000L,
        )
        assertEquals(CountdownStateMachine.Transition.None, stillZero)
        assertNull(sm.activeTargetEndElapsedMs)

        // Kullanıcı sesi açıp tekrar 0'a indirirse yeni sayaç başlamalı
        sm.evaluate(
            autoRestoreEnabled = true,
            ringIsZero = false,
            notifIsZero = false,
            delaySeconds = 300,
            nowElapsedMs = 30_000L,
        )
        val reTriggered = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsZero = true,
            notifIsZero = false,
            delaySeconds = 300,
            nowElapsedMs = 40_000L,
        )
        assertTrue(reTriggered is CountdownStateMachine.Transition.Started)
        assertFalse(sm.armedForNotif)
        assertTrue(sm.armedForRing)
    }

    @Test
    fun `music zero triggers countdown and restores media when enabled`() {
        val sm = CountdownStateMachine()
        val started = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsZero = false,
            notifIsZero = false,
            musicIsZero = true,
            delaySeconds = 300,
            nowElapsedMs = 5_000L,
        )
        assertTrue(started is CountdownStateMachine.Transition.Started)
        assertTrue(sm.armedForMusic)

        val expired = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsZero = false,
            notifIsZero = false,
            musicIsZero = true,
            delaySeconds = 300,
            nowElapsedMs = 305_000L,
        )
        assertEquals(
            CountdownStateMachine.Transition.Expired(
                restoreRing = false,
                restoreNotification = false,
                restoreMusic = true,
            ),
            expired,
        )
    }

    @Test
    fun `volume snapshot treats vibrate and stream mute as zero`() {
        val vibrateSnapshot = com.example.audio.VolumeSnapshot(
            ringVolume = 5,
            ringMaxVolume = 15,
            notificationVolume = 4,
            notificationMaxVolume = 15,
            musicVolume = 0,
            musicMaxVolume = 15,
            isRingMuted = false,
            isNotificationMuted = false,
            isMusicMuted = false,
            ringerMode = android.media.AudioManager.RINGER_MODE_VIBRATE,
        )
        assertTrue(vibrateSnapshot.isRingZero)
        assertEquals(0, vibrateSnapshot.ringPercent)
        assertFalse(vibrateSnapshot.isNotificationZero)
        assertTrue(vibrateSnapshot.isMusicZero)

        val mutedNotifSnapshot = com.example.audio.VolumeSnapshot(
            ringVolume = 8,
            ringMaxVolume = 15,
            notificationVolume = 4,
            notificationMaxVolume = 15,
            isRingMuted = false,
            isNotificationMuted = true,
            ringerMode = android.media.AudioManager.RINGER_MODE_NORMAL,
        )
        assertFalse(mutedNotifSnapshot.isRingZero)
        assertTrue(mutedNotifSnapshot.isNotificationZero)
        assertEquals(0, mutedNotifSnapshot.notificationPercent)
    }

    @Test
    fun `persisted countdown state restores remaining time accurately`() {
        val sm = CountdownStateMachine()
        sm.evaluate(
            autoRestoreEnabled = true,
            ringIsZero = true,
            notifIsZero = false,
            musicIsZero = true,
            delaySeconds = 300,
            nowElapsedMs = 1_000L,
        )
        val exported = sm.exportActiveState(nowWallMs = 1_000_000L, nowElapsedMs = 1_000L)
        assertTrue(exported != null && exported.isActive)

        val restoredSm = CountdownStateMachine()
        val restored = restoredSm.restoreFromPersisted(
            saved = exported!!,
            nowWallMs = 1_120_000L, // 120 saniye geçmiş
            nowElapsedMs = 50_000L,
        )
        assertTrue(restored)
        assertEquals(180, restoredSm.remainingSeconds(50_000L))
        assertTrue(restoredSm.armedForRing)
        assertFalse(restoredSm.armedForNotif)
        assertTrue(restoredSm.armedForMusic)
    }
}
