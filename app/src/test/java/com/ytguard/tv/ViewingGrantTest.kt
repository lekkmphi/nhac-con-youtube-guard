package com.ytguard.tv

import org.junit.Assert.*
import org.junit.Test

class ViewingGrantTest {
    private val day = DayUsage("2026-12-30", 15 * 60_000L, 0, false, 90, false)

    @Test fun addTimeBeforeTheLimitWithoutChangingUsageOrSchedule() {
        val first = ViewingGrant.FIFTEEN.applyTo(day)
        val second = ViewingGrant.THIRTY.applyTo(first)
        val third = ViewingGrant.SIXTY.applyTo(second)
        assertEquals(day.copy(bonusMinutes = 105), third)
        assertEquals("01:30:00", first.copyForScreen().counter)
        assertEquals("02:00:00", second.copyForScreen().counter)
        assertEquals("03:00:00", third.copyForScreen().counter)
    }

    @Test fun grantAfterExpiryStillAddsTheFullDuration() {
        val expired = day.copy(usedMs = 105 * 60_000L, bonusMinutes = 15)
        val overrun = expired.copy(usedMs = 115 * 60_000L)
        for (state in listOf(expired, overrun)) {
            assertEquals(30 * 60_000L, ViewingGrant.THIRTY.applyTo(state).remainingMs)
        }
    }

    @Test fun freeForTodayPreservesHolidayLimitAndDoesNotAccumulateHiddenTime() {
        val holiday = day.copy(holiday = true, limit = 120, bonusMinutes = 30)
        val free = ViewingGrant.FREE_TODAY.applyTo(holiday)
        assertEquals(holiday.copy(free = true), free)
        assertEquals("Không giới hạn", free.copyForScreen().counter)
        for (state in listOf(free, day.copy(limit = 0, free = true))) {
            for (option in ViewingGrant.values()) assertEquals(state, option.applyTo(state))
        }
    }
}
