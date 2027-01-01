package com.ytguard.tv

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.os.SystemClock
import java.io.*
import java.net.*
import java.security.*
import java.security.cert.X509Certificate
import java.security.spec.ECGenParameterSpec
import java.util.*
import java.util.concurrent.*
import javax.net.ssl.*
import javax.security.auth.x500.X500Principal

internal data class Lan(val ip: Inet4Address, val prefix: Int) {
    val authority get() = "${ip.hostAddress}:8743"
    val url get() = "https://$authority"

    fun accepts(peer: InetAddress): Boolean {
        if (peer !is Inet4Address || !peer.isSiteLocalAddress || prefix !in 1..32) return false
        val remote = peer.address
        val local = ip.address
        return (0 until prefix).all { bit ->
            val mask = 128 shr (bit % 8)
            (remote[bit / 8].toInt() xor local[bit / 8].toInt()) and mask == 0
        }
    }

    companion object {
        fun active(ctx: Context): Lan? {
            val cm = ctx.getSystemService(ConnectivityManager::class.java)
            val net = cm.activeNetwork ?: return null
            val caps = cm.getNetworkCapabilities(net) ?: return null
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) ||
                !(caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                  caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))) return null
            val link = cm.getLinkProperties(net)?.linkAddresses?.firstOrNull {
                it.address is Inet4Address && it.address.isSiteLocalAddress && it.prefixLength in 1..32
            } ?: return null
            return Lan(link.address as Inet4Address, link.prefixLength)
        }
    }
}

internal data class LinkReply(val status: Int, val body: String = "{}", val cookie: String? = null)
internal data class LinkRequest(val path: String, val token: String, val agent: String, val body: String)

private class TvIdentity : X509ExtendedKeyManager() {
    private val alias = if (BuildConfig.DEBUG) "nhaccon-test-tls" else "nhaccon-connect"
    private val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    init {
        if (!keys.containsAlias(alias)) {
            val gen = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, "AndroidKeyStore")
            gen.initialize(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_SIGN)
                .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
                // Conscrypt passes the already hashed TLS handshake to AndroidKeyStore.
                .setDigests(KeyProperties.DIGEST_NONE, KeyProperties.DIGEST_SHA256, KeyProperties.DIGEST_SHA384, KeyProperties.DIGEST_SHA512)
                .setCertificateSubject(X500Principal("CN=Nhac Con TV"))
                .setCertificateNotAfter(Date(System.currentTimeMillis() + 10 * 365L * 86_400_000L))
                .build())
            gen.generateKeyPair()
        }
    }
    private val key = keys.getKey(alias, null) as PrivateKey
    private val cert = keys.getCertificate(alias) as X509Certificate
    val fingerprint = MessageDigest.getInstance("SHA-256").digest(cert.encoded).hex()
    override fun getCertificateChain(name: String?) = if (name == alias) arrayOf(cert) else null
    override fun getPrivateKey(name: String?) = if (name == alias) key else null
    override fun chooseServerAlias(type: String?, issuers: Array<out Principal>?, socket: Socket?) =
        if (type == "EC") alias else null
    override fun getServerAliases(type: String?, issuers: Array<out Principal>?) =
        if (type == "EC") arrayOf(alias) else null
    override fun getClientAliases(type: String?, issuers: Array<out Principal>?): Array<String>? = null
    override fun chooseClientAlias(types: Array<out String>?, issuers: Array<out Principal>?, socket: Socket?): String? = null
}

// Exactly one bounded HTTP/1.1 request per TLS connection. No wildcard bind, proxy or file paths.
internal class LocalHttps(
    val lan: Lan, private val ctx: Context, private val scheduler: ScheduledExecutorService,
    private val endpoint: (LocalHttps, LinkRequest) -> LinkReply
) : Closeable {
    private val identity = TvIdentity()
    val fingerprint get() = identity.fingerprint
    private val sockets = Collections.synchronizedSet(mutableSetOf<Socket>())
    private val workers = ThreadPoolExecutor(0, 5, 12, TimeUnit.SECONDS, SynchronousQueue())
    private val server = (SSLContext.getInstance("TLS").apply {
        init(arrayOf(identity), null, SecureRandom())
        serverSessionContext.sessionCacheSize = 8
    }.serverSocketFactory.createServerSocket() as SSLServerSocket).apply {
        enabledProtocols = supportedProtocols.filter { it == "TLSv1.2" || it == "TLSv1.3" }.toTypedArray()
        reuseAddress = true
        bind(InetSocketAddress(lan.ip, 8743), 6)
    }
    val open get() = !server.isClosed

    fun start() {
        Thread({
            try {
                while (open) {
                    val peer = server.accept() as SSLSocket
                    if (!lan.accepts(peer.inetAddress)) { peer.close(); continue }
                    sockets.add(peer)
                    try {
                        workers.execute {
                            try {
                                peer.use {
                                    // SO_TIMEOUT alone only bounds the gap between successive reads.
                                    val timeout = scheduler.schedule({ runCatching { peer.close() } }, 12, TimeUnit.SECONDS)
                                    try { handle(peer) } finally { timeout.cancel(false) }
                                }
                            }
                            catch (e: Exception) {
                                if (BuildConfig.DEBUG) android.util.Log.d(TAG, "HTTPS: ${e.javaClass.simpleName} ${e.cause?.javaClass?.simpleName}")
                            }
                            finally { sockets.remove(peer) }
                        }
                    } catch (_: RejectedExecutionException) {
                        sockets.remove(peer)
                        peer.close()
                    }
                }
            } catch (_: IOException) {
                // The service checks the listener again after a network change.
            } finally { close() }
        }, "NhacCon-local").start()
    }

    private fun handle(socket: SSLSocket) {
        socket.soTimeout = 4000
        socket.startHandshake()
        val start = SystemClock.elapsedRealtime()
        val input = socket.inputStream.buffered()
        var budget = 8192
        fun line(): String {
            val s = StringBuilder()
            while (--budget >= 0) {
                val c = input.read()
                if (c == 13) {
                    require(input.read() == 10)
                    return s.toString()
                }
                require(c in 32..126 && SystemClock.elapsedRealtime() - start < 6000)
                s.append(c.toChar())
            }
            throw IOException()
        }
        val out = socket.outputStream.buffered()
        fun send(status: Int, bytes: ByteArray, type: String, cookie: String? = null) {
            val label = when (status) {
                200 -> "OK"; 202 -> "Accepted"; 401 -> "Unauthorized"; 409 -> "Conflict"
                429 -> "Too Many Requests"; 503 -> "Service Unavailable"; else -> "Forbidden"
            }
            val h = listOfNotNull("HTTP/1.1 $status $label", "Content-Type: $type",
                "Content-Length: ${bytes.size}", "Connection: close", "Cache-Control: no-store",
                "X-Content-Type-Options: nosniff", "X-Frame-Options: DENY", "Referrer-Policy: no-referrer",
                "Content-Security-Policy: default-src 'none'; script-src 'self'; style-src 'self'; img-src 'self'; connect-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'none'",
                cookie?.let { "Set-Cookie: __Host-nhac=$it; Path=/; Secure; HttpOnly; SameSite=Strict; Max-Age=${if (it.isEmpty()) 0 else LinkSessions.LIFE}" })
            out.write((h.joinToString("\r\n") + "\r\n\r\n").toByteArray())
            out.write(bytes)
            out.flush()
        }
        fun json(reply: LinkReply) = send(reply.status, reply.body.toByteArray(), "application/json; charset=utf-8", reply.cookie)
        val parts = line().split(' ')
        if (parts.size != 3 || parts[2] != "HTTP/1.1") return
        val (method, path) = parts
        val headers = mutableMapOf<String, String>()
        while (true) {
            val h = line()
            if (h.isEmpty()) break
            val name = h.substringBefore(':').lowercase(Locale.US)
            if (!h.contains(':') || name in headers || name.trim() != name) return
            headers[name] = h.substringAfter(':').trim()
        }
        if (headers["host"] != lan.authority || "transfer-encoding" in headers ||
            headers["origin"]?.let { it != lan.url } == true) return json(LinkReply(403))
        if (method == "GET") {
            when (path) {
                "/", "/style.css", "/parent.js" -> {
                    val name = if (path == "/") "index.html" else path.drop(1)
                    val mime = when (path) { "/" -> "text/html"; "/style.css" -> "text/css"; else -> "text/javascript" }
                    ctx.assets.open("parent/$name").use { send(200, it.readBytes(), "$mime; charset=utf-8") }
                }
                // This nodpi drawable is the original WebP file, not drawable XML.
                "/officer.webp" -> @Suppress("ResourceType") ctx.resources.openRawResource(R.drawable.officer_board).use {
                    send(200, it.readBytes(), "image/webp")
                }
                else -> json(LinkReply(403))
            }
            return
        }
        if (method != "POST" || path !in listOf("/pair", "/state", "/action", "/forget", "/time", "/apps", "/channels", "/lookup") ||
            headers["origin"] != lan.url || headers["x-nhac-con"] != "1" ||
            headers["content-type"] != "application/json") return json(LinkReply(403))
        val length = headers["content-length"]?.toIntOrNull() ?: return
        val maxLength = when (path) {
            "/apps", "/time" -> 16384
            "/channels", "/lookup" -> 4096
            else -> 512
        }
        if (length !in 2..maxLength) return json(LinkReply(403))
        val data = ByteArray(length)
        DataInputStream(input).readFully(data)
        val token = headers["cookie"].orEmpty().split(';').map { it.trim() }
            .singleOrNull { it.startsWith("__Host-nhac=") }?.substringAfter('=').orEmpty()
        val agent = headers["user-agent"].orEmpty()
        val label = when {
            "iPhone" in agent -> "iPhone"
            "iPad" in agent -> "iPad"
            "Android" in agent -> "Android"
            "Macintosh" in agent -> "Mac / iPad"
            else -> "Máy tính"
        } + when {
            "Chrome" in agent || "CriOS" in agent -> " · Chrome"
            "Safari" in agent -> " · Safari"
            else -> ""
        }
        if (SystemClock.elapsedRealtime() - start > 7000 || !open) return
        json(endpoint(this, LinkRequest(path, token, label, String(data, Charsets.UTF_8))))
    }

    override fun close() {
        runCatching { server.close() }
        workers.shutdownNow()
        val peers = synchronized(sockets) { sockets.toList() }
        peers.forEach { runCatching { it.close() } }
    }
}
