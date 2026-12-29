package com.ytguard.tv

import java.text.Collator
import java.util.Locale

data class AppEntry(val pkg: String, val label: String)

object AppRules {
    val defaults = setOf("com.google.android.youtube.tv", "com.google.android.youtube.tvkids",
        "com.google.android.youtube.tvmusic")
    val protected = setOf("com.ytguard.tv", "com.android.settings", "com.android.tv.settings", "android",
        "com.android.systemui", "com.google.android.tvlauncher", "com.google.android.apps.tv.launcherx")
    private val terms = listOf("youtube", "tube", "video", "netflix", "browser", "chrome", "puffin",
        "tvbro", "silk", "web")
    fun allowed(pkg: String, system: Boolean, excluded: Set<String>) =
        pkg !in protected && pkg !in excluded && (!system || pkg in defaults)

    private fun priority(app: AppEntry) = terms.any {
        app.pkg.contains(it, ignoreCase = true) || app.label.contains(it, ignoreCase = true)
    }

    fun sorted(apps: List<AppEntry>): List<AppEntry> {
        val az = Collator.getInstance(Locale("vi")).apply { strength = Collator.SECONDARY }
        return apps.distinctBy { it.pkg }.sortedWith(compareByDescending<AppEntry> { priority(it) }
            .thenComparator { a, b -> az.compare(a.label, b.label) }.thenBy { it.pkg })
    }
}
