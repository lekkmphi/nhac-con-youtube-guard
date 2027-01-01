package com.ytguard.tv

import java.io.Reader
import java.net.URI
import java.net.URL
import java.net.URLDecoder
import java.text.Normalizer
import java.util.concurrent.atomic.AtomicBoolean
import javax.net.ssl.HttpsURLConnection

internal object ChannelLookup {
    private val domains = setOf("www.youtube.com", "m.youtube.com", "youtube.com")
    private val user = Regex("""[\p{L}\p{N}\p{M}._·-]{1,100}""")
    private val id = Regex("UC[A-Za-z0-9_-]{22}")
    private val tabs = setOf("videos", "shorts", "streams", "featured", "about", "community",
        "playlists", "posts", "live", "podcasts", "releases", "store")
    private val busy = AtomicBoolean()

    // Rebuild a path from validated components. Never connect to an input URL.
    fun path(input: String): String? {
        val text = input.trim()
        if (text.isEmpty() || text.length > 1024 || text.any { it.isISOControl() || it == '\\' }) return null
        val clean = text.substringBefore('?').substringBefore('#').trimEnd('/')
        val path = if ('/' in clean) {
            val uri = runCatching { URI(if ("://" in clean) clean else "https://$clean") }.getOrNull() ?: return null
            if (uri.host?.lowercase() !in domains || uri.rawUserInfo != null || uri.port != -1 ||
                uri.scheme.lowercase() !in setOf("https", "http")) return null
            uri.rawPath.removePrefix("/")
        } else {
            if (clean.lowercase() in domains) return null
            if (id.matches(clean)) "channel/$clean" else "@" + clean.removePrefix("@")
        }
        val parts = path.split('/').map {
            runCatching { Normalizer.normalize(URLDecoder.decode(it, "UTF-8"), Normalizer.Form.NFC) }
                .getOrNull() ?: return null
        }
        val handle = parts[0].startsWith("@")
        val size = if (handle) 1 else 2
        if (parts.size != size && !(parts.size == size + 1 && parts.last() in tabs)) return null
        val value = parts[size - 1].let { if (handle) it.removePrefix("@") else it }
        if (!user.matches(value) || value.none { it.isLetterOrDigit() }) return null
        return when {
            handle -> "/@$value"
            parts[0] == "channel" && id.matches(value) -> "/channel/$value"
            parts[0] == "user" || parts[0] == "c" -> "/${parts[0]}/$value"
            else -> null
        }
    }

    private val tags = Regex("""<meta\s+property="og:(title|url|type)"\s+content="([^"]{1,2048})""" + "\"")
    private val entity = Regex("""&(#x[0-9A-Fa-f]+|#[0-9]+|amp|lt|gt|quot|apos|nbsp);""")
    private fun unescape(text: String) = entity.replace(text) { match ->
        when (val key = match.groupValues[1]) {
            "amp" -> "&"
            "lt" -> "<"
            "gt" -> ">"
            "quot" -> "\""
            "apos" -> "'"
            "nbsp" -> " "
            else -> {
                val code = if (key.startsWith("#x")) key.drop(2).toIntOrNull(16) else key.drop(1).toIntOrNull()
                if (code != null && Character.isValidCodePoint(code) && code !in 0xd800..0xdfff)
                    String(Character.toChars(code)) else match.value
            }
        }
    }

    // YouTube sometimes places its profile tags after </head>. Scan a bounded
    // stream with a small overlap for tags split across reads.
    fun readName(reader: Reader, requested: String, expired: () -> Boolean = { false }): String? {
        val values = mutableMapOf<String, String>()
        val buffer = CharArray(16384)
        var tail = ""
        var remaining = 2_500_000
        while (remaining > 0 && !expired()) {
            val count = reader.read(buffer, 0, minOf(remaining, buffer.size))
            if (count <= 0) break
            remaining -= count
            val chunk = tail + String(buffer, 0, count)
            if ("og:" in chunk) for (tag in tags.findAll(chunk)) values[tag.groupValues[1]] = tag.groupValues[2]
            if (values.size == 3) {
                val canonical = path(values.getValue("url")) ?: return null
                if (values["type"] != "profile" || !canonical.startsWith("/channel/")) return null
                if (requested.startsWith("/channel/") && canonical != requested) return null
                return ChannelRules.name(unescape(values.getValue("title")))
            }
            tail = chunk.takeLast(2304)
        }
        return null
    }

    fun lookup(input: String): String? {
        var target = path(input) ?: return null
        if (!busy.compareAndSet(false, true)) return null
        val deadline = System.nanoTime() + 7_000_000_000L
        try {
            repeat(3) {
                val left = ((deadline - System.nanoTime()) / 1_000_000).toInt()
                if (left <= 0) return null
                val url = URL(URI("https", "www.youtube.com", target, null).toASCIIString())
                val conn = url.openConnection() as HttpsURLConnection
                try {
                    conn.instanceFollowRedirects = false
                    conn.useCaches = false
                    conn.connectTimeout = minOf(left, 3000)
                    conn.readTimeout = minOf(left, 3500)
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
                    conn.setRequestProperty("Accept-Language", "vi,en;q=0.8")
                    when (conn.responseCode) {
                        200 -> return conn.inputStream.bufferedReader(Charsets.UTF_8).use {
                            readName(it, target) { System.nanoTime() >= deadline }
                        }
                        301, 302, 303, 307, 308 -> {
                            val location = conn.getHeaderField("Location") ?: return null
                            val next = URL(url, location)
                            if (next.protocol != "https") return null
                            target = path(next.toString()) ?: return null
                        }
                        else -> return null
                    }
                } finally { conn.disconnect() }
            }
        } catch (_: Exception) {
            // Manual entry remains available without network access.
        } finally { busy.set(false) }
        return null
    }
}
