package com.example

import com.example.audio.CountdownStateMachine
import com.example.audio.VolumeSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CountdownStateMachineTest {

    @Test
    fun `ring below threshold starts 5 minute countdown and expires to restore`() {
        val sm = CountdownStateMachine()

        val t0 = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = true,
            notifIsLow = false,
            delaySeconds = 300,
            nowElapsedMs = 1_000L,
        )
        assertTrue(t0 is CountdownStateMachine.Transition.Started)
        assertEquals(301_000L, sm.activeTargetEndElapsedMs)
        assertEquals(300, sm.remainingSeconds(1_000L))

        val mid = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = true,
            notifIsLow = false,
            delaySeconds = 300,
            nowElapsedMs = 151_000L,
        )
        assertEquals(CountdownStateMachine.Transition.None, mid)
        assertEquals(150, sm.remainingSeconds(151_000L))

        val end = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = true,
            notifIsLow = false,
            delaySeconds = 300,
            nowElapsedMs = 301_000L,
        )
        assertEquals(
            CountdownStateMachine.Transition.Expired(
                restoreRing = true,
                restoreNotification = false,
                restoreMusic = false,
                restoreAlarm = false,
            ),
            end,
        )
        assertNull(sm.activeTargetEndElapsedMs)
    }

    @Test
    fun `raising volume above threshold cancels active countdown`() {
        val sm = CountdownStateMachine()
        sm.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = true,
            notifIsLow = true,
            delaySeconds = 300,
            nowElapsedMs = 10_000L,
        )
        assertTrue(sm.activeTargetEndElapsedMs != null)

        val cancelled = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = false,
            notifIsLow = false,
            delaySeconds = 300,
            nowElapsedMs = 50_000L,
        )
        assertEquals(CountdownStateMachine.Transition.CancelledByVolumeRaise, cancelled)
        assertNull(sm.activeTargetEndElapsedMs)
    }

    @Test
    fun `manual cancel suppresses restart until volume is raised above threshold`() {
        val sm = CountdownStateMachine()
        sm.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = true,
            notifIsLow = false,
            delaySeconds = 300,
            nowElapsedMs = 10_000L,
        )
        sm.cancelManually(ringIsLow = true, notifIsLow = false)
        assertNull(sm.activeTargetEndElapsedMs)

        // Hâlâ %85 altındayken tekrar başlamamalı
        val stillLow = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = true,
            notifIsLow = false,
            delaySeconds = 300,
            nowElapsedMs = 20_000L,
        )
        assertEquals(CountdownStateMachine.Transition.None, stillLow)
        assertNull(sm.activeTargetEndElapsedMs)

        // Kullanıcı sesi %85 üzerine çıkarıp tekrar altına indirirse yeni sayaç başlamalı
        sm.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = false,
            notifIsLow = false,
            delaySeconds = 300,
            nowElapsedMs = 30_000L,
        )
        val reTriggered = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = true,
            notifIsLow = false,
            delaySeconds = 300,
            nowElapsedMs = 40_000L,
        )
        assertTrue(reTriggered is CountdownStateMachine.Transition.Started)
        assertFalse(sm.armedForNotif)
        assertTrue(sm.armedForRing)
    }

    @Test
    fun `music and alarm below threshold trigger countdown and restore`() {
        val sm = CountdownStateMachine()
        val started = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = false,
            notifIsLow = false,
            musicIsLow = true,
            alarmIsLow = true,
            delaySeconds = 300,
            nowElapsedMs = 5_000L,
        )
        assertTrue(started is CountdownStateMachine.Transition.Started)
        assertTrue(sm.armedForMusic)
        assertTrue(sm.armedForAlarm)

        val expired = sm.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = false,
            notifIsLow = false,
            musicIsLow = true,
            alarmIsLow = true,
            delaySeconds = 300,
            nowElapsedMs = 305_000L,
        )
        assertEquals(
            CountdownStateMachine.Transition.Expired(
                restoreRing = false,
                restoreNotification = false,
                restoreMusic = true,
                restoreAlarm = true,
            ),
            expired,
        )
    }

    @Test
    fun `volume snapshot evaluates 85 percent threshold and alarm stream correctly`() {
        // 12/15 = %80 -> %85 altı (tetikler), 13/15 = %87 -> %85 üstü (tetiklemez)
        val snapshot = VolumeSnapshot(
            ringVolume = 12,
            ringMaxVolume = 15,
            notificationVolume = 13,
            notificationMaxVolume = 15,
            musicVolume = 8,
            musicMaxVolume = 15,
            alarmVolume = 5,
            alarmMaxVolume = 7, // 5/7 = %71 -> %85 altı
            ringerMode = android.media.AudioManager.RINGER_MODE_NORMAL,
        )
        assertEquals(80, snapshot.ringPercent)
        assertTrue(snapshot.isRingBelowThreshold(85))

        assertEquals(87, snapshot.notificationPercent)
        assertFalse(snapshot.isNotificationBelowThreshold(85))

        assertTrue(snapshot.isMusicBelowThreshold(85))

        assertEquals(71, snapshot.alarmPercent)
        assertTrue(snapshot.isAlarmBelowThreshold(85))

        // Özel eşik %50 iken %80, %87 ve %71 tetiklemez; %0 eşiği yalnızca tam sessizde tetikler
        assertFalse(snapshot.isRingBelowThreshold(50))
        assertFalse(snapshot.isAlarmBelowThreshold(50))
        assertFalse(snapshot.isRingBelowThreshold(0))
    }

    @Test
    fun `volume snapshot treats vibrate and stream mute as zero`() {
        val vibrateSnapshot = VolumeSnapshot(
            ringVolume = 5,
            ringMaxVolume = 15,
            notificationVolume = 14,
            notificationMaxVolume = 15,
            musicVolume = 0,
            musicMaxVolume = 15,
            alarmVolume = 15,
            alarmMaxVolume = 15,
            isRingMuted = false,
            isNotificationMuted = false,
            isMusicMuted = false,
            isAlarmMuted = false,
            ringerMode = android.media.AudioManager.RINGER_MODE_VIBRATE,
        )
        assertTrue(vibrateSnapshot.isRingZero)
        assertTrue(vibrateSnapshot.isRingBelowThreshold(85))
        assertTrue(vibrateSnapshot.isRingBelowThreshold(0))
        assertEquals(0, vibrateSnapshot.ringPercent)
        assertFalse(vibrateSnapshot.isNotificationZero)
        assertFalse(vibrateSnapshot.isNotificationBelowThreshold(85))
        assertTrue(vibrateSnapshot.isMusicZero)
        assertTrue(vibrateSnapshot.isMusicBelowThreshold(0))
        assertFalse(vibrateSnapshot.isAlarmBelowThreshold(85))

        val mutedNotifSnapshot = VolumeSnapshot(
            ringVolume = 14,
            ringMaxVolume = 15,
            notificationVolume = 14,
            notificationMaxVolume = 15,
            isRingMuted = false,
            isNotificationMuted = true,
            ringerMode = android.media.AudioManager.RINGER_MODE_NORMAL,
        )
        assertFalse(mutedNotifSnapshot.isRingZero)
        assertTrue(mutedNotifSnapshot.isNotificationZero)
        assertTrue(mutedNotifSnapshot.isNotificationBelowThreshold(85))
        assertEquals(0, mutedNotifSnapshot.notificationPercent)
    }

    @Test
    fun `persisted countdown state restores remaining time and armed alarm accurately`() {
        val sm = CountdownStateMachine()
        sm.evaluate(
            autoRestoreEnabled = true,
            ringIsLow = true,
            notifIsLow = false,
            musicIsLow = true,
            alarmIsLow = true,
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
        assertTrue(restoredSm.armedForAlarm)
    }
}
