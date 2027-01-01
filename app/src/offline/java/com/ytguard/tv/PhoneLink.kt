package com.ytguard.tv

import android.content.Context
import android.widget.LinearLayout
import android.widget.TextView

// Offline never packages the server, its web assets or network permissions.
@Suppress("UNUSED_PARAMETER")
internal object PhoneLink {
    const val available = false
    const val edits = 0L
    fun start(context: Context, store: Store) {}
    fun sample(watching: Boolean, youtube: Boolean) {}
    fun stop() {}
}

@Suppress("UNUSED_PARAMETER")
internal class LinkPanel(host: SettingsActivity, rows: LinearLayout, hint: TextView, tab: android.widget.Button) {
    fun refresh() {}
    fun close() {}
}
