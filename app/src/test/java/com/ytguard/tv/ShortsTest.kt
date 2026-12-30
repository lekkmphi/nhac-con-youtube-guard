package com.ytguard.tv

import org.junit.Assert.*
import org.junit.Test

class ShortsTest {
    @Test fun shortsLayoutsObservedOnMiBoxAndScaled() {
        assertTrue(ShortsSignals.isShortsFrame(1920, 1080, 592, 0, 1200, 1080))
        assertTrue(ShortsSignals.isShortsFrame(1920, 1080, 390, 0, 1200, 1080))
        assertTrue(ShortsSignals.isShortsFrame(1280, 720, 395, 0, 800, 720))
        assertTrue(ShortsSignals.isShortsFrame(3840, 2160, 1184, 0, 2400, 2160))
    }

    @Test fun rejectRegularPlaybackAndThumbnails() {
        for ((left, right) in listOf(0 to 1920, 240 to 1680, 656 to 1264, 420 to 1500))
            assertFalse(ShortsSignals.isShortsFrame(1920, 1080, left, 0, right, 1080))
        assertFalse(ShortsSignals.isShortsFrame(1920, 1080, 592, 100, 1200, 980))
        assertFalse(ShortsSignals.isShortsFrame(1920, 1080, 0, 0, 10, 10))
        assertFalse(ShortsSignals.isShortsFrame(0, 0, 0, 0, 0, 0))
    }

    @Test fun shelfOrTitleIsNotAPlayerId() {
        assertFalse(ShortsSignals.isPlayerId("Shorts"))
        assertFalse(ShortsSignals.isPlayerId("com.google.android.youtube.tv:id/shorts_shelf"))
        assertFalse(ShortsSignals.isPlayerId(null))
        assertTrue(ShortsSignals.isPlayerId("com.google.android.youtube.tv:id/shorts_player"))
    }

    @Test fun pausedFrameAfterBackAndAudioAloneDoNotTrigger() {
        val gate = ShortsGate()
        for (i in 0..6) {
            assertFalse(gate.sample(2, i * 500L, false, true, false))
            assertFalse(gate.sample(2, i * 500L + 100, true, false, false))
        }
    }

    @Test fun requireTwoSamplesInSameWindowAndStopAfterOneBack() {
        val gate = ShortsGate()
        fun read(time: Long, window: Int = 5) = gate.sample(window, time, true, true, false)
        assertFalse(read(0, 4))
        assertFalse(read(200))
        assertFalse(read(250))
        assertTrue(read(400))
        assertFalse(read(2000))
        assertFalse(gate.sample(5, 2100, false, true, false))
        assertFalse(read(2500))
        assertTrue(read(2700))
    }

    @Test fun briefTransitionsAndCooldown() {
        val gate = ShortsGate()
        fun read(time: Long) = gate.sample(7, time, false, false, true)
        assertFalse(read(0))
        assertFalse(read(2000))
        assertTrue(read(2200))
        gate.reset()
        assertFalse(read(2500))
        assertFalse(read(2800))
        assertFalse(read(3600))
        assertTrue(read(3800))
    }

    @Test fun lostWindowCancelsPendingConfirmationAndReentryNeedsFreshSamples() {
        val gate = ShortsGate()
        fun read(time: Long) = gate.sample(8, time, true, true, false)
        assertFalse(read(0))
        assertTrue(gate.awaitingConfirmation)
        gate.reset()
        assertFalse(gate.awaitingConfirmation)
        assertFalse(read(220))
        assertTrue(read(410))
        assertFalse(gate.awaitingConfirmation)
        assertFalse(read(2300))
    }
}
