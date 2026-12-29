package com.ytguard.tv

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.provider.Settings

@Suppress("DEPRECATION")
class AppCatalog(context: Context) {
    private val pm = context.applicationContext.packageManager
    private fun main(category: String) = Intent(Intent.ACTION_MAIN).addCategory(category)

    private fun excluded(): Set<String> {
        val home = main(Intent.CATEGORY_HOME)
        val result = mutableSetOf<String>()
        for (intent in listOf(home, Intent(Settings.ACTION_SETTINGS))) {
            pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.let { result += it.packageName }
            pm.queryIntentActivities(intent, 0).forEach { result += it.activityInfo.packageName }
        }
        return result
    }

    private fun allowed(info: ApplicationInfo, excluded: Set<String>): Boolean {
        val system = info.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
        return info.enabled && AppRules.allowed(info.packageName, system, excluded)
    }

    // Repeat the safety check when the selected package enters the foreground.
    fun safeToManage(pkg: String) = runCatching {
        allowed(pm.getApplicationInfo(pkg, 0), excluded())
    }.getOrDefault(false)

    fun load(): List<AppEntry> {
        val blocked = excluded()
        val apps = listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)
            .flatMap { pm.queryIntentActivities(main(it), 0) }
            .map { it.activityInfo.applicationInfo }
            .distinctBy { it.packageName }
            .filter { allowed(it, blocked) }
            .map { info ->
                val name = runCatching { info.loadLabel(pm).toString().trim() }.getOrNull()
                AppEntry(info.packageName, name?.takeIf { it.isNotEmpty() } ?: info.packageName)
            }
        return AppRules.sorted(apps)
    }
}
