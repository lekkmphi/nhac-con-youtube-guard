package com.ytguard.tv

import java.util.Calendar
import java.util.Locale

enum class LockReason { MANUAL_LOCK, BLOCKED_WINDOW, DAILY_LIMIT, SESSION_BREAK }

enum class WindowType(val label: String, val start: Int, val end: Int) {
    BED("Giờ đi ngủ", 21 * 60, 7 * 60),
    NOON("Nghỉ trưa", 12 * 60, 13 * 60 + 30),
    STUDY("Giờ học tối", 19 * 60, 20 * 60 + 30)
}

data class BlockWindow(val type: WindowType, val enabled: Boolean = false,
    val start: Int = type.start, val end: Int = type.end,
    val skipHoliday: Boolean = type == WindowType.STUDY) {
    fun active(minute: Int, holiday: Boolean): Boolean {
        if (!enabled || (holiday && skipHoliday) || start == end) return false
        return if (start < end) minute in start until end else minute >= start || minute < end
    }
}

data class LockState(val reason: LockReason, val window: BlockWindow? = null, val breakUntil: Long = 0)
data class DayUsage(val date: String, val usedMs: Long, val bonusMinutes: Int,
    val free: Boolean, val limit: Int, val holiday: Boolean) {
    val total get() = limit + bonusMinutes
    val remainingMs get() = GuardLogic.remaining(limit, bonusMinutes, usedMs)
    val expired get() = !free && remainingMs == 0L
}

object Schedule {
    val days = listOf(Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
        Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY)
    val limits = (0..360 step 15).toList()
    val modes = listOf("Tắt", "Chỉ hôm nay", "Bật dài ngày")
    private val priority = listOf(WindowType.BED, WindowType.STUDY, WindowType.NOON)

    fun minute(c: Calendar) = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
    fun time(min: Int) = String.format(Locale.US, "%02d:%02d", min / 60, min % 60)
    fun dayKey(day: Int) = "schedule.day.$day"
    fun holiday(mode: Int, saved: String?, day: String) = mode == 2 || (mode == 1 && saved == day)
    fun effective(day: Int, mode: Int, saved: String?, date: String, read: (String) -> Int): Int =
        read(if (holiday(mode, saved, date)) "schedule.holiday" else dayKey(day))

    fun migrate(old: Map<String, *>, fallback: Int): Map<String, Any> {
        val values = mutableMapOf<String, Any>()
        fun number(keys: List<String>, default: Int) = keys.firstNotNullOfOrNull {
            (old[it] as? Number)?.toInt()
        } ?: default
        fun seed(key: String, value: Any) { if (key !in old) values[key] = value }
        val common = number(listOf("limit"), fallback)
        fun limit(keys: List<String>): Int {
            val minutes = number(keys, common)
            return if (minutes <= 0) 0 else ((minutes.coerceAtMost(360) + 14) / 15) * 15
        }
        val weekday = limit(listOf("weekdayLimitMinutes", "weekdayLimit", "weekday_limit", "limitWeekday", "limit_weekday"))
        val weekend = limit(listOf("weekendLimitMinutes", "weekendLimit", "weekend_limit", "limitWeekend", "limit_weekend"))
        for (d in days) seed(dayKey(d), if (d == Calendar.SUNDAY || d == Calendar.SATURDAY) weekend else weekday)
        seed("schedule.holiday", number(listOf(dayKey(Calendar.SUNDAY)), weekend))
        seed("BED.enabled", old["bedtimeEnabled"] as? Boolean ?: old["bedtime_enabled"] as? Boolean ?: false)
        seed("BED.start", number(listOf("bedtimeStartMinutes", "bedtimeStart", "bedtime_start"), WindowType.BED.start))
        seed("BED.end", number(listOf("bedtimeEndMinutes", "bedtimeEnd", "bedtime_end"), WindowType.BED.end))
        return values
    }

    fun resolve(manual: Boolean, windows: List<BlockWindow>, minute: Int, holiday: Boolean,
                expired: Boolean, restUntil: Long, now: Long): LockState? {
        if (manual) return LockState(LockReason.MANUAL_LOCK)
        for (type in priority) {
            val hit = windows.firstOrNull { it.type == type && it.active(minute, holiday) }
            if (hit != null) return LockState(LockReason.BLOCKED_WINDOW, hit)
        }
        if (expired) return LockState(LockReason.DAILY_LIMIT)
        if (restUntil > now) return LockState(LockReason.SESSION_BREAK, breakUntil = restUntil)
        return null
    }
}

data class LockCopy(val status: String, val pill: String, val title: String, val note: String)

fun LockState.copyForScreen(now: Long): LockCopy {
    val prefix = "LỆNH NHẮC • "
    return when (reason) {
        LockReason.DAILY_LIMIT -> LockCopy("Đã khóa • Hết giờ xem", prefix + "HẾT GIỜ",
            "Tuýt còi! Hết giờ rồi con ơi!",
            "Hôm nay con đã xem hết giờ YouTube rồi!\nNgoan ngoãn tắt TV để bảo vệ đôi mắt sáng.\nHãy học bài thật ngoan và cố gắng đạt điểm cao vào ngày mai, chú sẽ cộng thêm giờ xem cho nhé!")
        LockReason.BLOCKED_WINDOW -> {
            val w = requireNotNull(window)
            val label = w.type.label
            LockCopy("Đã khóa • $label", prefix + label.uppercase(Locale.ROOT),
                "Tuýt còi! Đang giờ cấm xem!",
                "Đang trong khung giờ cấm: $label (${Schedule.time(w.start)}–${Schedule.time(w.end)}). Con ngoan ngoãn tắt TV nhé!")
        }
        LockReason.MANUAL_LOCK -> LockCopy("Đã khóa • Bố mẹ tạm khóa", prefix + "TẠM KHÓA",
            "Tuýt còi! Tạm nghỉ xem nhé!", "Bố mẹ đã tạm khóa YouTube hôm nay. Con cùng cả nhà nghỉ ngơi nhé!")
        LockReason.SESSION_BREAK -> LockCopy("Tạm nghỉ • Mắt cần nghỉ", prefix + "NGHỈ MẮT",
            "Tuýt còi! Cho mắt nghỉ chút nhé!",
            "Con nhìn ra xa và thư giãn đôi mắt nhé!\nThời gian nghỉ còn lại: " + duration((breakUntil - now).coerceAtLeast(0)))
    }
}

data class DashboardCopy(val counter: String, val remainingPercent: Int, val caption: String,
    val limitLine: String, val watched: String, val reminder: String)

fun DayUsage.copyForScreen(watching: Boolean = false, tip: String? = null): DashboardCopy {
    val seconds = (remainingMs + 999) / 1000
    val counter = if (free) "Không giới hạn" else String.format(Locale.US, "%02d:%02d:%02d",
        seconds / 3600, seconds / 60 % 60, seconds % 60)
    val spent = usedMs / 60_000
    val percent = if (free) 0 else if (total == 0) 100 else
        ((100 * usedMs) / (total * 60_000L)).coerceIn(0, 100).toInt()
    val caption = (if (free) "Không giới hạn" else "${100 - percent}% còn lại") +
        (if (spent == 0L) " · Chưa dùng phút nào" else " · Đã xem $spent phút")
    val line = "Hạn mức hôm nay: " + (if (free) "Không giới hạn" else if (limit < 60) minutesText(limit) else "${minutesText(limit)} ($limit phút)") +
        (if (bonusMinutes > 0) " +${bonusMinutes}p" else "") + if (holiday) " · Ngày lễ" else ""
    val phase = when { expired -> "Đã hết giờ"; watching || usedMs > 0 -> "Đang xem"; else -> "Sẵn sàng!" }
    val watched = "Đã xem hôm nay: ${spent.toString().padStart(2,'0')} phút ($percent%) · $phase"
    val intro = if (free) "Hôm nay con không giới hạn giờ xem YouTube." else
        "Hôm nay con có ${minutesText(total)} xem YouTube."
    val advice = tip ?: "Hãy xem những điều bổ ích, ngồi xa màn hình và nhớ cho mắt nghỉ ngơi nhé!"
    return DashboardCopy(counter, 100 - percent, caption, line, watched, "$intro $advice")
}
