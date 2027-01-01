package com.ytguard.tv

import org.junit.Assert.*
import org.junit.Test

class LinkSettingsTest {
    private var day = 90
    private var start = 1260
    private var on = false
    private fun form() = LinkSettings().apply {
        number("day", day, Schedule.limits) { day = it }
        number("start", start, 0 until 1440 step 15) { start = it }
        toggle("app.video", on) { on = it }
    }

    @Test fun validatesTheWholeFormBeforeSavingAnyField() {
        for (bad in listOf("app.com.android.settings" to true, "mode" to 2, "day" to 365,
            "day" to 3, "start" to -15, "start" to 1440, "start" to 121, "app.video" to 1, "day" to "45")) {
            assertFalse(form().update(mapOf("start" to 420, "day" to 60, bad)))
            assertEquals(90, day)
            assertEquals(1260, start)
            assertFalse(on)
        }
    }

    @Test fun revisionTracksActualSettingsAndWritesOnlyChanges() {
        val a = form()
        val before = a.revision
        assertEquals(before, form().revision)
        a.number("session", 15, listOf(0,15)) { fail("Unchanged break interval should not be reset") }
        assertTrue(a.update(mapOf("start" to 1425, "day" to 0, "app.video" to true, "session" to 15)))
        assertNotEquals(before, form().revision)
        assertEquals(1425, start)
        assertEquals(0, day)
        assertTrue(on)
        assertTrue(form().update(mapOf("day" to 360, "start" to 0)))
        assertEquals(360,day)
        assertEquals(0,start)
    }
}
