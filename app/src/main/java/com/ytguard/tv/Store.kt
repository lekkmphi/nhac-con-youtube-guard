package com.ytguard.tv

import android.content.Context
import android.os.SystemClock
import java.util.Calendar

class Store(context: Context) {
    // Keep short, artificial test limits out of the family's daily totals.
    private val p = context.getSharedPreferences(
        if (BuildConfig.DEBUG) "trial-${BuildConfig.TRIAL_MINUTES}" else "guard", Context.MODE_PRIVATE)
    private fun option(key: String, default: Int, allowed: List<Int>) =
        p.getInt(key, default).takeIf { it in allowed } ?: default
    private fun save(key: String, v: Int) = p.edit().putInt(key, v).apply()
    var blockShorts: Boolean
        get() = p.getBoolean("blockShorts", false)
        set(value) = p.edit().putBoolean("blockShorts", value).apply()
    var blockChannels: Boolean
        // Granting this dedicated listener opts in, unless the parent turned blocking off.
        get() = p.getBoolean("blockChannels", MediaAccess.connected)
        set(value) = p.edit().putBoolean("blockChannels", value).apply()
    var holdSeconds: Int
        get() = option("holdSeconds", 3, listOf(2, 3, 5))
        set(value) = save("holdSeconds", value)
    var pauseShortcut: Boolean
        get() = p.getBoolean("pauseShortcut", true)
        set(value) = p.edit().putBoolean("pauseShortcut", value).apply()
    val blockedChannels: Set<String>
        get() = p.getStringSet("blockedChannels", emptySet()).orEmpty()

    fun blockChannel(name: String) {
        val channel = ChannelRules.name(name) ?: return
        p.edit().putStringSet("blockedChannels", blockedChannels + channel).apply()
    }

    fun unblockChannel(name: String) {
        p.edit().putStringSet("blockedChannels", blockedChannels - name).apply()
    }
    var warningMinutes: Int
        get() = option("warning", 5, listOf(0, 3, 5, 10))
        set(v) = save("warning", v)
    var popupSeconds: Int
        get() = option("popup", 5, listOf(3, 5, 8, 10))
        set(v) = save("popup", v)
    var corner: Int
        get() = p.getInt("corner", 0).coerceIn(0, 3)
        set(v) = save("corner", v)
    var fontSize: Int
        get() = option("clockSize", 15, listOf(15, 19))
        set(v) = save("clockSize", v)
    var opacity: Int
        get() = option("opacity", 90, listOf(30, 60, 90))
        set(v) = save("opacity", v)
    var lastTenOnly: Boolean
        get() = p.getBoolean("lastTen", false)
        set(v) = p.edit().putBoolean("lastTen", v).apply()
    var expiry: Int
        get() = p.getInt("expiry", BLOCK).coerceIn(BLOCK, SOFT_ONLY)
        set(v) = save("expiry", v)
    var sleepSeconds: Int
        get() = option("sleepSeconds", 60, listOf(0, 30, 60))
        set(v) = save("sleepSeconds", v)
    var messageIndex: Int
        get() = option("message", 0, Reminders.choices)
        set(v) = save("message", v)
    fun nextReminder(place: ReminderPlace): String {
        val key = "lastReminder.${place.name}"
        val selected = messageIndex
        val index = Reminders.pick(selected, p.getInt(key, -1))
        if (selected == Reminders.RANDOM) save(key, index)
        return Reminders.messages[index]
    }
    fun nextOfficerNote(): String {
        val draw = Reminders.drawOfficerNote(p.getStringSet("officerRemaining", null).orEmpty(),
            p.getString("officerLast", null))
        p.edit().putStringSet("officerRemaining", draw.remaining).putString("officerLast", draw.note).apply()
        return draw.note
    }
    var graceSeconds: Int
        get() = option("grace", 10, listOf(0, 10, 20))
        set(v) = save("grace", v)
    var maxFailures: Int
        get() = option("maxFailures", 5, listOf(3, 5))
        set(v) = save("maxFailures", v)
    companion object {
        const val BLOCK = 0
        const val AUTO_HOME = 1
        const val SOFT_ONLY = 2

        internal fun resetKeys(confirmedDate: String, today: String): List<String>? {
            val usage = GuardLogic.resetKey(confirmedDate, today) ?: return null
            return listOf(usage, "bonus.$today", "free.$today")
        }
    }
    init {
        val missing = Schedule.migrate(p.all, BuildConfig.TRIAL_MINUTES)
        if (missing.isNotEmpty()) {
            val edit = p.edit()
            for ((k, value) in missing) when (value) {
                is Int -> edit.putInt(k, value)
                is Boolean -> edit.putBoolean(k, value)
            }
            edit.apply()
        }
    }

    fun limit(key: String) = p.getInt(key, 90)
    fun setLimit(key: String, value: Int) = save(key, value)
    private fun date() = GuardLogic.date(Calendar.getInstance())
    fun holidayMode(day: String = date()): Int {
        val mode = p.getInt("holidayMode", 0)
        if (Schedule.holiday(mode, p.getString("holidayDate", null), day)) return mode
        if (mode != 0) setHoliday(0)
        return 0
    }
    fun setHoliday(mode: Int) {
        p.edit().putInt("holidayMode", mode).putString("holidayDate", if (mode == 1) date() else null).apply()
    }
    var manual: Boolean
        get() = p.getString("manualDate", null) == date()
        set(v) = p.edit().putString("manualDate", if (v) date() else null).apply()

    fun window(type: WindowType) = BlockWindow(type, p.getBoolean("$type.enabled", false),
        p.getInt("$type.start", type.start), p.getInt("$type.end", type.end),
        p.getBoolean("$type.skip", type == WindowType.STUDY))
    fun saveWindow(w: BlockWindow) {
        val key = w.type.name
        p.edit().putBoolean("$key.enabled", w.enabled).putInt("$key.start", w.start)
            .putInt("$key.end", w.end).putBoolean("$key.skip", w.skipHoliday).apply()
    }
    var sessionMinutes: Int
        get() = p.getInt("sessionMinutes", 0)
        set(v) { save("sessionMinutes", v); resetSession() }
    var restMinutes: Int
        get() = p.getInt("restMinutes", 5)
        set(v) = save("restMinutes", v)
    fun resetSession() {
        p.edit().remove("sessionUsed").remove("lastViewed").remove("restUntil").apply()
    }
    fun reason(now: Calendar, d: DayUsage): LockState? = Schedule.resolve(
        p.getString("manualDate", null) == d.date, WindowType.values().map(::window),
        Schedule.minute(now), d.holiday, d.expired && expiry != SOFT_ONLY,
        if (sessionMinutes > 0) p.getLong("restUntil", 0) else 0, now.timeInMillis)
    var showClock: Boolean
        get() = p.getBoolean("countdown", true)
        set(v) = p.edit().putBoolean("countdown", v).apply()
    var mode: Int
        get() = p.getInt("mode", 0)
        set(v) = p.edit().putInt("mode", v).apply()
    var offsetMinutes: Int
        get() = p.getInt("offset", 0)
        set(v) = p.edit().putInt("offset", v.coerceIn(0, 1439)).apply()

    // Retain the original keys for the three default apps on upgrade.
    private fun key(pkg: String) = if (pkg in AppRules.defaults) pkg else "app.$pkg"
    fun enabled(pkg: String?) = pkg != null && pkg !in AppRules.protected &&
        p.getBoolean(key(pkg), pkg in AppRules.defaults)
    fun setEnabled(pkg: String, value: Boolean) {
        if (pkg !in AppRules.protected) p.edit().putBoolean(key(pkg), value).apply()
    }

    fun today(now: Calendar = Calendar.getInstance()): DayUsage {
        val day = GuardLogic.date(now)
        val used = p.getLong("used.$day", 0)
        val extra = p.getInt("bonus.$day", 0)
        val holiday = holidayMode(day)
        val limit = Schedule.effective(now.get(Calendar.DAY_OF_WEEK), holiday, p.getString("holidayDate", null),
            day, ::limit)
        return DayUsage(day, used, extra, p.getBoolean("free.$day", false) || limit == 0, limit, holiday != 0)
    }

    fun resetToday(confirmedDate: String): Boolean {
        val keys = resetKeys(confirmedDate, date()) ?: return false
        val edit = p.edit()
        for (key in keys) edit.remove(key)
        edit.apply()
        return true
    }

    fun addUsage(ms: Long, now: Calendar) {
        val edit = p.edit()
        if (sessionMinutes > 0) {
            val wall = now.timeInMillis
            val rest = restMinutes * 60_000L
            val spent = if (wall - p.getLong("lastViewed", 0) >= rest) ms else p.getLong("sessionUsed", 0) + ms
            edit.putLong("lastViewed", wall)
            if (spent >= sessionMinutes * 60_000L) {
                edit.putLong("restUntil", wall + rest).putLong("sessionUsed", 0)
            } else edit.putLong("sessionUsed", spent)
        }
        GuardLogic.split(now, ms) { day, delta ->
            val key = "used.$day"
            edit.putLong(key, p.getLong(key, 0) + delta)
        }
        edit.apply()
    }

    internal fun grant(option: ViewingGrant): Boolean {
        val day = today()
        val updated = option.applyTo(day)
        if (updated == day) return false
        if (updated.free) p.edit().putBoolean("free.${day.date}", true).apply()
        else save("bonus.${day.date}", updated.bonusMinutes)
        return true
    }

    val failures get() = p.getInt("failures", 0)
    val lockedSeconds: Int get() {
        val left = p.getLong("until", 0) - SystemClock.elapsedRealtime()
        return if (left in 1..30_000) ((left + 999) / 1000).toInt() else 0
    }
    fun verify(pin: String): Boolean {
        if (lockedSeconds > 0) return false
        val ok = GuardLogic.valid(pin, Calendar.getInstance(), mode, offsetMinutes, graceSeconds)
        val next = GuardLogic.afterAttempt(failures, ok, maxFailures, SystemClock.elapsedRealtime())
        p.edit().putInt("failures", next.failures).putLong("until", next.until).apply()
        return ok
    }
}
