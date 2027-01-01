package com.ytguard.tv

import java.security.MessageDigest
import java.security.SecureRandom

internal data class ParentDevice(val id: String, val name: String, val expires: Long, var seen: Long = 0L)
internal data class PairRequest(val device: ParentDevice, val check: String)

internal fun ByteArray.hex(): String {
    val symbols = "0123456789abcdef"
    return buildString(size * 2) {
        for (b in this@hex) {
            append(symbols[(b.toInt() ushr 4) and 15])
            append(symbols[b.toInt() and 15])
        }
    }
}

// Calls from the TV and HTTPS handlers are serialized on the service's main looper.
internal class LinkSessions(
    private val elapsed: () -> Long,
    private val wall: () -> Long,
    saved: List<ParentDevice> = emptyList(),
    private val persist: (List<ParentDevice>) -> Unit = {}
) {
    companion object {
        const val MAX = 3
        const val LIFE = 90 * 86400
    }
    private val random = SecureRandom()
    private val devices = saved.take(MAX).toMutableList()
    private val nonces = mutableMapOf<String, String>()
    private var end = 0L
    private var failures = 0
    private var lockedUntil = 0L
    var code: String? = null
        private set
    var pending: PairRequest? = null
        private set
    private fun secret() = ByteArray(32).also(random::nextBytes).hex()
    private fun id(token: String) = MessageDigest.getInstance("SHA-256").digest(token.toByteArray()).hex()
    val locked get() = ((lockedUntil - elapsed() + 999) / 1000).coerceAtLeast(0)
    val left get() = ((end - elapsed() + 999) / 1000).coerceAtLeast(0)

    fun list(): List<ParentDevice> {
        if (devices.removeAll { it.expires <= wall() }) {
            nonces.keys.retainAll(devices.map { it.id }.toSet())
            persist(devices)
        }
        return devices.toList()
    }

    fun begin(): Boolean {
        if (locked > 0 || list().size >= MAX) return false
        pending = null
        end = elapsed() + 120_000
        code = random.nextInt(1_000_000).toString().padStart(6, '0')
        return true
    }

    fun cancel() {
        end = 0
        pending = null
        code = null
    }

    fun request(input: String, name: String): String? {
        if (left == 0L || locked > 0 || code == null || pending != null) return null
        if (input != code) {
            if (++failures >= 5) {
                cancel()
                failures = 0
                lockedUntil = elapsed() + 30_000
            }
            return null
        }
        failures = 0
        code = null
        val token = secret()
        pending = PairRequest(ParentDevice(id(token), name, wall() + LIFE * 1000L),
            random.nextInt(10_000).toString().padStart(4, '0'))
        return token
    }

    fun approve(request: PairRequest): Boolean {
        if (pending !== request || left == 0L || list().size >= MAX) return false
        devices.add(request.device)
        cancel()
        persist(devices)
        return true
    }

    fun waiting(token: String) = pending?.takeIf { left > 0 && it.device.id == id(token) }

    fun device(token: String): ParentDevice? {
        if (token.length != 64) return null
        val key = id(token)
        return list().firstOrNull { it.id == key }?.also { it.seen = wall() }
    }

    fun revoke(key: String?) {
        cancel()
        devices.removeAll { key == null || key == it.id }
        if (key == null) nonces.clear() else nonces.remove(key)
        persist(devices)
    }

    fun nonce(device: ParentDevice) = nonces.getOrPut(device.id, ::secret)

    fun consume(device: ParentDevice, nonce: String): Boolean {
        if (nonce != nonces[device.id] || device !in devices) return false
        nonces.remove(device.id)
        return true
    }
}
