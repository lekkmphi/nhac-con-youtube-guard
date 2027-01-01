package com.ytguard.tv

import org.junit.Assert.*
import org.junit.Test
import java.net.Inet4Address
import java.net.InetAddress

class LinkSessionsTest {
    private var elapsed = 12_345L
    private var clock = 1_800_000_000_000L
    private var saved = emptyList<ParentDevice>()
    private fun restore() = LinkSessions({ elapsed }, { clock }, saved) { devices ->
        saved = devices.map { it.copy(seen = 0L) }
    }
    private val links = restore()

    private fun request(): String {
        assertTrue(links.begin())
        val code = links.code!!
        assertTrue(code.matches(Regex("[0-9]{6}")))
        val token = links.request(code, "Android")!!
        assertNull(links.request(code, "Second"))
        assertNull(links.device(token))
        assertTrue(links.waiting(token)!!.check.matches(Regex("[0-9]{4}")))
        return token
    }

    private fun pair(): String {
        val token = request()
        assertTrue(links.approve(links.pending!!))
        assertNull(links.waiting(token))
        return token
    }

    @Test fun onlyAnActiveRequestCanBeApproved() {
        val cancelled = request()
        val stale = links.pending!!
        links.cancel()
        assertNull(links.waiting(cancelled))
        val token = request()
        assertFalse(links.approve(stale))
        val current = links.pending!!
        assertTrue(links.approve(current))
        assertFalse(links.approve(current))
        assertNull(links.device(cancelled))
        assertNotNull(links.device(token))
    }

    @Test fun pairingDeadlineCoversApprovalAndIgnoresClockChanges() {
        val token = request()
        val pending = links.pending!!
        clock += 3_600_000
        elapsed += 119_999
        assertEquals(1L, links.left)
        assertNotNull(links.waiting(token))
        elapsed++
        assertNull(links.waiting(token))
        assertFalse(links.approve(pending))
        assertTrue(links.begin())
        elapsed += 120_000
        assertNull(links.request(links.code!!, "Late"))
    }

    @Test fun fiveIncorrectCodesRequireThirtySecondsAndAFreshCode() {
        assertTrue(links.begin())
        val code = links.code!!
        val wrong = if (code == "000000") "000001" else "000000"
        repeat(4) { assertNull(links.request(wrong, "Android")) }
        assertEquals(0L, links.locked)
        assertNull(links.request(wrong, "Android"))
        assertNull(links.code)
        assertEquals(30L, links.locked)
        elapsed += 29_999
        assertFalse(links.begin())
        elapsed++
        assertNull(links.request(code, "Android"))
        assertTrue(links.begin())
    }

    @Test fun threeSlotsAndIndependentRevocation() {
        val tokens = List(3) { pair() }
        assertFalse(links.begin())
        val revoked = links.device(tokens[1])!!
        val nonce = links.nonce(revoked)
        links.revoke(revoked.id)
        assertFalse(links.consume(revoked, nonce))
        assertNull(links.device(tokens[1]))
        assertNotNull(links.device(tokens.first()))
        assertNotNull(links.device(tokens.last()))
        pair()
        links.revoke(null)
        assertTrue(restore().list().isEmpty())
    }

    @Test fun restartRestoresOnlyApprovedHashesAndExpiresAtNinetyDays() {
        val token = pair()
        val pending = request()
        assertNotEquals(token, saved.single().id)
        val restored = restore()
        assertNull(restored.waiting(pending))
        assertNull(restored.device(pending))
        clock += 90L * 86_400_000 - 1
        assertNotNull(restored.device(token))
        clock++
        assertNull(restored.device(token))
        assertTrue(saved.isEmpty())
    }

    @Test fun actionsAreSingleUseAndBoundToOneDeviceAndServiceLifetime() {
        val first = pair()
        val one = links.device(first)!!
        val two = links.device(pair())!!
        val nonce = links.nonce(one)
        assertEquals(nonce, links.nonce(one))
        assertFalse(links.consume(two, nonce))
        assertTrue(links.consume(one, nonce))
        assertFalse(links.consume(one, nonce))
        val next = links.nonce(one)
        assertNotEquals(nonce, next)
        val restored = restore()
        val reopened = restored.device(first)!!
        assertNotEquals(next, restored.nonce(reopened))
        assertFalse(restored.consume(reopened, next))
    }

    @Test fun lanRequiresPrivateIpv4AndSameSubnet() {
        fun ip(last: Int) = InetAddress.getByAddress(byteArrayOf(10, 1, 2, last.toByte())) as Inet4Address
        val network = Lan(ip(130), 25)
        assertTrue(network.accepts(ip(129)))
        assertFalse(network.accepts(ip(127)))
        assertFalse(network.copy(prefix = 0).accepts(ip(129)))
        assertFalse(network.copy(prefix = 1).accepts(InetAddress.getByAddress(byteArrayOf(8,8,8,8))))
        assertFalse(network.accepts(InetAddress.getByAddress(ByteArray(16))))
    }

    @Test fun qrFitsTheLongestAddressAndIncludesThreeFinderPatterns() {
        val grid = ConnectQr.matrix("https://192.168.255.254:8743")
        assertEquals(25, grid.size)
        assertTrue(grid.all { it.size == 25 })
        for ((x, y) in listOf(0 to 0, 0 to 18, 18 to 0)) {
            assertArrayEquals(booleanArrayOf(true,false,true,true,true,false,true),
                grid[y+3].copyOfRange(x, x+7))
        }
        assertTrue(runCatching { ConnectQr.matrix("a".repeat(33)) }.isFailure)
    }
}
