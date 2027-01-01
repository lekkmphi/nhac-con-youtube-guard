package com.ytguard.tv

import org.junit.Assert.*
import org.junit.Test
import com.ytguard.tv.ChannelExit.Player
import com.ytguard.tv.ChannelExit.Step

class ChannelRulesTest {
    @Test fun exitDismissesControlsThenPlayerAndOpensYouTubeHomeOnce() {
        val exit = ChannelExit(100)
        assertEquals(Step.BACK, exit.next(280, Player.SAME))
        assertEquals(Step.BACK, exit.next(900, Player.SAME))
        assertEquals(Step.WAIT, exit.next(1520, Player.CLOSED))
        assertEquals(Step.HOME, exit.next(1720, Player.CLOSED))
        assertEquals(Step.DONE, exit.next(2370, Player.CLOSED))
    }

    @Test fun oneBackIsEnoughIfPlayerClosesImmediately() {
        val exit = ChannelExit(0)
        assertEquals(Step.BACK, exit.next(180, Player.SAME))
        assertEquals(Step.WAIT, exit.next(800, Player.CLOSED))
        assertEquals(Step.WAIT, exit.next(1000, Player.UNKNOWN))
        assertEquals(Step.WAIT, exit.next(1200, Player.CLOSED))
        assertEquals(Step.HOME, exit.next(1400, Player.CLOSED))
        assertEquals(Step.DONE, exit.next(2050, Player.SAME))
    }

    @Test fun stopOnChangeTimeoutOrRetryLimit() {
        val exit = ChannelExit(0)
        repeat(3) { assertEquals(Step.BACK, exit.next(180L + it * 620L, Player.SAME)) }
        assertEquals(Step.DONE, exit.next(2040, Player.SAME))
        assertEquals(Step.DONE, ChannelExit(0).next(300, Player.CHANGED))
        assertEquals(Step.DONE, ChannelExit(0).next(4501, Player.SAME))
        assertEquals(Step.DONE, ChannelExit(0).next(4501, Player.UNKNOWN))
    }

    @Test fun offerOnceOnActualPauseAndRearmAfterResume() {
        val shortcut = PauseShortcut()
        assertFalse(shortcut.sample("A", false))
        assertFalse(shortcut.sample("A", true))
        assertTrue(shortcut.sample("A", false))
        assertFalse(shortcut.sample("A", false))
        assertFalse(shortcut.sample("A", true))
        assertTrue(shortcut.sample("A", false))
    }

    @Test fun noOfferForStaleMetadataMissingAuthorOrHome() {
        val shortcut = PauseShortcut()
        shortcut.sample("A", true)
        assertFalse(shortcut.sample("B", false))
        shortcut.sample("A", true)
        assertFalse(shortcut.sample(null, false))
        assertFalse(shortcut.sample("A", false))
        shortcut.sample("A", true)
        shortcut.reset()
        assertFalse(shortcut.sample("A", false))
    }

    @Test fun onlyUseAuthorFieldsAndNeverBlockARecognizedAd() {
        assertEquals("Kênh A", ChannelRules.fromMedia("Kênh A", "Kênh B", false))
        assertEquals("Kênh B", ChannelRules.fromMedia(null, "Kênh B", false))
        assertNull(ChannelRules.fromMedia(null, null, false))
        assertNull(ChannelRules.fromMedia("<unknown>", "Tên khác", false))
        assertNull(ChannelRules.fromMedia("Kênh A", "Kênh B", true))
    }

    @Test fun blockOnlyAnExplicitlySelectedNameAndStopAfterRemoval() {
        val gate = ChannelGate()
        val names = mutableSetOf("Kênh A")
        fun sample(name: String, time: Long) = gate.sample(name.takeIf { it in names }, time)
        assertFalse(sample("Kênh A TV", 0))
        assertFalse(sample("Kênh A TV", 500))
        assertFalse(sample("Kênh A", 900))
        assertTrue(sample("Kênh A", 1250))
        assertFalse(sample("Kênh B", 3000))
        assertFalse(sample("Kênh B", 3400))
        names.remove("Kênh A")
        assertFalse(sample("Kênh A", 4100))
        assertFalse(sample("Kênh A", 4500))
    }

    @Test fun channelNameIsAnExactUnicodeMatch() {
        val expected = "Bé học"
        assertEquals(expected, ChannelRules.name(" Be\u0301\u00a0 học  "))
        assertTrue(ChannelRules.matches(expected, ChannelRules.name("Bé học")))
        for (other in listOf("Bé học tiếng Anh", "Bé", "bé học", "Be hoc", null))
            assertFalse(ChannelRules.matches(expected, other))
    }

    @Test fun skipMissingUnknownAdOrMisleadingMetadata() {
        listOf(null, "", "  ", "\u200B", "<unknown>", "YouTube", "Quảng cáo",
            "ABC\nXYZ", "XY\u202eZ", "A".repeat(257)).forEach { assertNull(ChannelRules.name(it)) }
    }

    @Test fun freshSamplesRequiredAfterPauseOrChangingChannels() {
        val gate = ChannelGate()
        assertFalse(gate.sample("A", 0))
        assertFalse(gate.sample(null, 100))
        assertFalse(gate.sample("A", 300))
        assertFalse(gate.sample("B", 610))
        assertFalse(gate.sample("B", 820))
        assertTrue(gate.sample("B", 900))
        assertFalse(gate.sample("B", 1000))
        assertFalse(gate.sample("B", 1400))
        assertTrue(gate.sample("B", 2200))
    }

    @Test fun returningFromHomeRequiresReconfirmation() {
        val gate = ChannelGate()
        assertFalse(gate.sample("A", 500))
        gate.reset()
        assertFalse(gate.sample("A", 900))
        assertFalse(gate.sample("A", 5000))
        assertTrue(gate.sample("A", 5300))
    }

    @Test fun ignoreShortCancelledDuplicateOrStaleOk() {
        val key = HoldOk()
        key.down(40)
        assertFalse(key.release(3039, 3000))
        key.down(100)
        assertTrue(key.release(3100, 3000))
        assertFalse(key.release(3200, 3000))
        key.down(100)
        key.cancel()
        assertFalse(key.release(3100, 3000))
        key.down(100)
        assertFalse(key.release(30000, 3000))
    }
}
