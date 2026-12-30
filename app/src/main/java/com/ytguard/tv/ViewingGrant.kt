package com.ytguard.tv

internal enum class ViewingGrant(val minutes: Int?) {
    FIFTEEN(15), THIRTY(30), SIXTY(60), FREE_TODAY(null);

    val label get() = minutes?.let { "+$it phút" } ?: "Cho xem tự do hôm nay"

    fun applyTo(day: DayUsage): DayUsage {
        if (day.free) return day
        if (minutes == null) return day.copy(free = true)
        // A soft limit may already have been exceeded when the parent grants time.
        val overrun = ((day.usedMs + 59_999L) / 60_000L).toInt() - day.limit
        return day.copy(bonusMinutes = maxOf(day.bonusMinutes, overrun) + minutes)
    }
}
