package com.ytguard.tv

import android.content.Context
import android.app.Application
import android.os.*
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Calendar
import java.util.concurrent.*

internal object PhoneLink {
    const val available = true
    val names = listOf("TV phòng khách", "TV phòng ngủ", "TV phòng con", "TV tầng 1", "TV tầng 2", "TV ông bà")
    private val main = Handler(Looper.getMainLooper())
    private var live: LinkRuntime? = null
    private lateinit var context: Application
    private lateinit var store: Store
    var ready = false
        private set
    var edits = 0L
        private set
    private val prefs get() = context.getSharedPreferences(
        if (BuildConfig.DEBUG) "link-test-${BuildConfig.TRIAL_MINUTES}" else "phone-link", Context.MODE_PRIVATE)
    var watching = false
        private set
    var youtube = false
        private set
    val running get() = live?.server?.takeIf { it.open }
    val status get() = live?.status ?: "Chưa hoạt động"
    var enabled: Boolean
        get() = prefs.getBoolean("on", false)
        set(value) {
            prefs.edit().putBoolean("on", value).apply()
            if (value && ready) open() else disconnect()
        }
    var name: String
        get() = names.getOrElse(prefs.getInt("name", 0)) { names.first() }
        set(value) { prefs.edit().putInt("name", names.indexOf(value)).apply() }

    lateinit var sessions: LinkSessions
        private set

    fun start(context: Context, store: Store) {
        this.context = context.applicationContext as Application
        this.store = store
        ready = true
        if (enabled) open()
    }

    private fun open() {
        if (live != null) return
        val saved = runCatching {
            val data = JSONArray(prefs.getString("parents", "[]"))
            (0 until data.length()).map { i ->
                val item = data.getJSONObject(i)
                ParentDevice(item.getString("id"), item.getString("name"), item.getLong("expires"))
            }
        }.getOrDefault(emptyList())
        sessions = LinkSessions(SystemClock::elapsedRealtime, System::currentTimeMillis, saved) { list ->
            val data = JSONArray()
            list.forEach { data.put(JSONObject().put("id", it.id).put("name", it.name).put("expires", it.expires)) }
            prefs.edit().putString("parents", data.toString()).apply()
        }
        live = LinkRuntime(context, ::serve).also { it.start() }
    }

    private fun serve(source: LocalHttps, req: LinkRequest): LinkReply {
        fun onMain(block: () -> LinkReply): LinkReply {
            val work = FutureTask {
                if (source !== running || !context.getSystemService(PowerManager::class.java).isInteractive)
                    LinkReply(503)
                else block()
            }
            main.post(work)
            return try { work.get(2, TimeUnit.SECONDS) }
            catch (_: Exception) { work.cancel(false); LinkReply(503) }
        }

        if (req.path == "/lookup") {
            val data = parseBody(req.body) ?: return LinkReply(403)
            val input = data.opt("input") as? String ?: return LinkReply(403)
            val auth = onMain {
                val device = sessions.device(req.token) ?: return@onMain LinkReply(401)
                if (!sessions.consume(device, data.optString("nonce"))) LinkReply(409) else LinkReply(200)
            }
            if (auth.status != 200) return auth
            val valid = ChannelLookup.path(input) != null
            val title = if (valid) ChannelLookup.lookup(input) else null
            return onMain {
                val device = sessions.device(req.token) ?: return@onMain LinkReply(401)
                LinkReply(200, JSONObject().put("valid", valid).put("title", title.orEmpty())
                    .put("nonce", sessions.nonce(device)).toString())
            }
        }

        // Query Android only on demand and off the main thread. Recheck the session
        // before returning labels or applying changes, in case it was revoked meanwhile.
        val apps = if (req.path == "/apps") {
            val auth = onMain { LinkReply(if (sessions.device(req.token) == null) 401 else 200) }
            if (auth.status != 200) return auth
            runCatching { AppCatalog(context).load() }.getOrElse { return LinkReply(503) }
        } else emptyList()
        return onMain { handle(req, apps) }
    }

    fun sample(watching: Boolean, youtube: Boolean) {
        this.watching = watching
        this.youtube = youtube
    }

    fun stop() {
        ready = false
        sample(false, false)
        disconnect()
    }

    private fun disconnect() {
        val old = live ?: return
        live = null
        sessions.cancel()
        old.close()
    }

    private fun parseBody(body: String): JSONObject? {
        // Count structural delimiters only. Channel names may contain brackets.
        var quoted = false
        var escaped = false
        var objects = 0
        for (c in body) when {
            escaped -> escaped = false
            quoted && c == '\\' -> escaped = true
            c == '"' -> quoted = !quoted
            !quoted && (c == '[' || c == '{' && ++objects > 2) -> return null
        }
        return runCatching { JSONObject(body) }.getOrNull()
    }

    private fun channelRevision() = MessageDigest.getInstance("SHA-256")
        .digest(store.blockedChannels.sorted().joinToString("\n").toByteArray()).hex()

    private fun handle(req: LinkRequest, apps: List<AppEntry>): LinkReply {
        val data = parseBody(req.body) ?: return LinkReply(403)
        val s = sessions
        val device = s.device(req.token)
        if (req.path == "/pair") {
            if (device != null) return LinkReply(409)
            val secret = s.request(data.optString("code"), req.agent)
            if (secret != null) return LinkReply(202, JSONObject().put("check", s.pending?.check).toString(), secret)
            return if (s.locked > 0) LinkReply(429) else LinkReply(403)
        }
        if (device == null) {
            val waiting = s.waiting(req.token)
            if (waiting != null && req.path == "/state")
                return LinkReply(202, JSONObject().put("check", waiting.check).toString())
            return LinkReply(401)
        }
        if (req.path == "/forget") {
            if (!s.consume(device, data.optString("nonce"))) return LinkReply(409)
            s.revoke(device.id)
            return LinkReply(200, cookie = "")
        }
        val now = Calendar.getInstance()
        val options = if (req.path == "/channels") {
            if (data.has("action")) {
                val add = when (data.optString("action")) {
                    "block" -> true
                    "unblock" -> false
                    else -> return LinkReply(403)
                }
                val channel = ChannelRules.name(data.opt("name") as? String) ?: return LinkReply(403)
                if (data.optString("date") != GuardLogic.date(now) ||
                    data.optString("revision") != channelRevision() ||
                    (channel in store.blockedChannels) == add ||
                    !s.consume(device, data.optString("nonce"))) return LinkReply(409)
                if (add) store.blockChannel(channel) else store.unblockChannel(channel)
                edits++
            }
            JSONObject().put("names", JSONArray(store.blockedChannels.sortedBy { it.lowercase() }))
                .put("revision", channelRevision()).put("enabled", store.blockChannels)
                .put("access", ShortsService.connected).put("media", MediaAccess.connected)
        } else if (req.path == "/time" || req.path == "/apps") {
            fun read() = if (req.path == "/time") LinkSettings.time(store) else LinkSettings.apps(store, apps)
            var fields = read()
            if (data.has("changes")) {
                if (data.optString("date") != GuardLogic.date(now) ||
                    data.optString("revision") != fields.revision) return LinkReply(409)
                val changes = data.optJSONObject("changes") ?: return LinkReply(403)
                if (!s.consume(device, data.optString("nonce"))) return LinkReply(409)
                if (!fields.update(changes.keys().asSequence().associateWith { changes.get(it) })) return LinkReply(403)
                edits++
                fields = read()
            }
            JSONObject().put("values", JSONObject(fields.values)).put("revision", fields.revision).apply {
                if (req.path == "/apps") {
                    put("apps", JSONArray().apply {
                        for (app in apps) put(JSONObject().put("pkg", app.pkg).put("label", app.label.take(120)))
                    })
                    put("access", ShortsService.connected)
                    put("media", MediaAccess.connected)
                }
            }
        } else null
        if (req.path == "/action") {
            val date = data.optString("date")
            if (date != GuardLogic.date(now) || !s.consume(device, data.optString("nonce"))) return LinkReply(409)
            val applied = when (data.optString("action")) {
                "15" -> store.grant(ViewingGrant.FIFTEEN)
                "30" -> store.grant(ViewingGrant.THIRTY)
                "60" -> store.grant(ViewingGrant.SIXTY)
                "free" -> store.grant(ViewingGrant.FREE_TODAY)
                "lock", "unlock" -> {
                    store.manual = data.getString("action") == "lock"
                    true
                }
                "reset" -> store.resetToday(date)
                else -> return LinkReply(403)
            }
            if (!applied) return LinkReply(409)
            edits++
        }
        val day = store.today(now)
        val reason = store.reason(now, day)
        val status = JSONObject().put("name", name).put("date", day.date).put("nonce", s.nonce(device))
            .put("limit", day.limit).put("used", day.usedMs).put("bonus", day.bonusMinutes)
            .put("free", day.free).put("holiday", day.holiday).put("manual", store.manual)
            .put("watching", watching && reason == null).put("youtube", youtube)
            .put("reason", reason?.reason?.name ?: "")
        if (options != null) status.put(if (req.path == "/channels") "channelList" else "settings", options)
        return LinkReply(200, status.toString())
    }
}

private class LinkRuntime(private val context: Application, private val handler: (LocalHttps, LinkRequest) -> LinkReply) {
    private val executor = ScheduledThreadPoolExecutor(1).apply { removeOnCancelPolicy = true }
    @Volatile private var closed = false
    @Volatile var server: LocalHttps? = null
        private set
    @Volatile var status = "Đang khởi động…"
        private set

    fun start() {
        executor.scheduleWithFixedDelay({
            try {
                val next = Lan.active(context)
                val old = server
                if (old == null || next != old.lan || !old.open) {
                    server = null
                    old?.close()
                    if (next == null) status = "Chưa có mạng Wi-Fi hoặc LAN nội bộ."
                    else if (!closed) {
                        val listener = LocalHttps(next, context, executor, handler)
                        server = listener
                        if (closed) listener.close() else listener.start()
                    }
                }
            } catch (e: Exception) {
                server?.close()
                server = null
                status = "Chưa mở được HTTPS. Đang thử lại…"
                Log.w(TAG, "Connect: ${e.javaClass.simpleName}")
            }
        }, 0, 5, TimeUnit.SECONDS)
    }

    fun close() {
        closed = true
        executor.execute { server?.close() }
        executor.shutdown()
    }
}
