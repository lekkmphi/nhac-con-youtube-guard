package com.ytguard.mobile

import java.text.Collator
import java.util.Locale

data class AppEntry(val pkg: String, val label: String)

object AppRules {
    val defaults = setOf(ShortsSignals.YOUTUBE, "com.google.android.apps.youtube.kids",
        "com.google.android.apps.youtube.music")
    val protected = setOf(BuildConfig.APPLICATION_ID, "com.ytguard.mobile", "com.ytguard.mobile.debug",
        "com.ytguard.tv", "android", "com.android.systemui", "com.android.settings", "com.android.phone",
        "com.android.dialer", "com.google.android.dialer", "com.android.emergency",
        "com.android.permissioncontroller", "com.google.android.permissioncontroller")

    fun allowed(pkg: String, system: Boolean, excluded: Set<String>) =
        pkg !in protected && pkg !in excluded && (!system || pkg in defaults)

    fun sorted(apps: List<AppEntry>): List<AppEntry> {
        val az = Collator.getInstance(Locale("vi"))
        return apps.distinctBy { it.pkg }.sortedWith(compareByDescending<AppEntry> { it.pkg in defaults }
            .thenByDescending { it.pkg.contains("browser", true) || it.label.contains("video", true) }
            .thenComparator { a, b -> az.compare(a.label, b.label) })
    }
}

object ShortsSignals {
    const val YOUTUBE = "com.google.android.youtube"
    private val ids = setOf("reel_watch_fragment_root", "reel_player_page_container",
        "reel_watch_player", "shorts_player", "shorts_player_container", "reel_player_view")
    fun isPlayer(id: String?) = id?.startsWith("$YOUTUBE:id/") == true && id.substringAfterLast('/') in ids
}

class WatchInterval {
    private var previous: String? = null
    private var last = 0L
    fun sample(elapsed: Long, foreground: String?): Long {
        val diff = elapsed - last
        val delta = if (foreground != null && previous == foreground && diff in 1..3000) diff else 0L
        last = elapsed
        previous = foreground
        return delta
    }
}
