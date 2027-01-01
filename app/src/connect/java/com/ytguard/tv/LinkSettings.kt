package com.ytguard.tv

import java.security.MessageDigest

// The browser can update only fields explicitly registered for this screen.
internal class LinkSettings {
    private val current = linkedMapOf<String, Any>()
    private val writers = mutableMapOf<String, (Any) -> (() -> Unit)?>()
    val values: Map<String, Any> get() = current
    val revision: String get() {
        val snapshot = current.toSortedMap().entries.joinToString("\n") { (key, value) -> "$key=$value" }
        return MessageDigest.getInstance("SHA-256").digest(snapshot.toByteArray()).hex()
    }

    fun number(key: String, value: Int, choices: Iterable<Int>, save: (Int) -> Unit) {
        current[key] = value
        writers[key] = { next ->
            if (next is Int && next in choices) ({ save(next) }) else null
        }
    }

    fun toggle(key: String, value: Boolean, save: (Boolean) -> Unit) {
        current[key] = value
        writers[key] = { next ->
            if (next is Boolean) ({ save(next) }) else null
        }
    }

    // Validate the whole edit before invoking any setters. An unchanged session length
    // must not reset the child's current eye break or continuous viewing time.
    fun update(changes: Map<String, Any>): Boolean {
        if (changes.isEmpty()) return false
        val actions = changes.map { (key, value) ->
            val write = writers[key]?.invoke(value) ?: return false
            write.takeIf { current[key] != value }
        }
        actions.filterNotNull().forEach { it() }
        return true
    }

    companion object {
        fun time(store: Store) = LinkSettings().apply {
            number("holidayMode", store.holidayMode(), Schedule.modes.indices, store::setHoliday)
            fun limit(key: String) = number(key, store.limit(key), Schedule.limits) { store.setLimit(key, it) }
            limit("schedule.holiday")
            Schedule.days.forEach { limit(Schedule.dayKey(it)) }
            for (type in WindowType.values()) {
                val w = store.window(type)
                // Read the latest window for each edit so changing both endpoints composes.
                toggle("$type.enabled", w.enabled) { store.saveWindow(store.window(type).copy(enabled = it)) }
                number("$type.start", w.start, 0 until 1440 step 15) { store.saveWindow(store.window(type).copy(start = it)) }
                number("$type.end", w.end, 0 until 1440 step 15) { store.saveWindow(store.window(type).copy(end = it)) }
                toggle("$type.skip", w.skipHoliday) { store.saveWindow(store.window(type).copy(skipHoliday = it)) }
            }
            number("session", store.sessionMinutes, listOf(0, 15, 30, 45, 60)) { store.sessionMinutes = it }
            number("rest", store.restMinutes, listOf(1, 3, 5, 10)) { store.restMinutes = it }
            number("warning", store.warningMinutes, listOf(0, 3, 5, 10)) { store.warningMinutes = it }
            number("popup", store.popupSeconds, listOf(3, 5, 8, 10)) { store.popupSeconds = it }
        }

        fun apps(store: Store, catalog: List<AppEntry>) = LinkSettings().apply {
            toggle("shorts", store.blockShorts) { store.blockShorts = it }
            toggle("channels", store.blockChannels) { store.blockChannels = it }
            number("hold", store.holdSeconds, listOf(2, 3, 5)) { store.holdSeconds = it }
            toggle("pause", store.pauseShortcut) { store.pauseShortcut = it }
            for (app in catalog) {
                if (app.pkg !in AppRules.protected)
                    toggle("app.${app.pkg}", store.enabled(app.pkg)) { store.setEnabled(app.pkg, it) }
            }
        }
    }
}
