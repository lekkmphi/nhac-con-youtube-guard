package com.ytguard.tv

import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class TvResetTest {
    private val day = "2026-12-29"

    @Test fun resetClearsOnlyTodaysUsageAndGrants() {
        val keep = mapOf("used.2026-12-28" to 42L, "bonus.2026-12-28" to 60,
            "free.2026-12-28" to true, "schedule.day.3" to 90, "schedule.holiday" to 120,
            "manualDate" to day, "restUntil" to 123L, "BED.enabled" to true)
        val data = keep.toMutableMap()
        data["used.$day"] = 900_000L
        data["bonus.$day"] = 30
        data["free.$day"] = true
        val keys = requireNotNull(Store.resetKeys(day, day))
        keys.forEach { data.remove(it) }
        assertEquals(keep, data)
        assertEquals(90 * 60_000L, GuardLogic.remaining(data.getValue("schedule.day.3") as Int,
            data["bonus.$day"] as? Int ?: 0, data["used.$day"] as? Long ?: 0L))
    }

    @Test fun holidayAndUnlimitedSchedulesArePreserved() {
        for (limit in listOf(120, 0)) {
            val data = mutableMapOf("schedule.holiday" to limit, "holidayMode" to 1,
                "schedule.day.3" to 90, "bonus.$day" to 60)
            requireNotNull(Store.resetKeys(day, day)).forEach { data.remove(it) }
            val restored = Schedule.effective(Calendar.TUESDAY, data.getValue("holidayMode"), day, day, data::getValue)
            val usage = DayUsage(day, 0, data["bonus.$day"] ?: 0, restored == 0, restored, true)
            assertEquals(if (limit == 0) "Không giới hạn" else "02:00:00", usage.copyForScreen().counter)
        }
    }

    @Test fun cannotRemoveGrantsAfterMidnight() {
        assertNull(Store.resetKeys(day, "2026-12-30"))
    }
}
