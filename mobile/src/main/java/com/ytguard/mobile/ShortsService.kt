package com.ytguard.mobile

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.*
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class ShortsService : AccessibilityService() {
    private val store by lazy { Store(this) }
    private val handler = Handler(Looper.getMainLooper())
    private val gate = ChannelGate()
    private var sent = false
    private var scheduled = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        connected = true
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.packageName?.toString() == ShortsSignals.YOUTUBE && !scheduled && store.blockShorts) {
            schedule(70L)
        }
    }
    private fun schedule(delay: Long) {
        scheduled = true
        handler.postDelayed(check, delay)
    }
    private val check = Runnable {
        scheduled = false
        if (!store.blockShorts || !getSystemService(PowerManager::class.java).isInteractive) {
            onInterrupt()
            return@Runnable
        }
        val running = runCatching { inspect() }.getOrDefault(false)
        if (!running) onInterrupt()
    }

    private fun inspect(): Boolean {
        val root = rootInActiveWindow ?: return false
        try {
            if (root.packageName?.toString() != ShortsSignals.YOUTUBE) return false
            var budget = 120
            fun search(node: AccessibilityNodeInfo, depth: Int): Boolean {
                if (depth > 20 || budget-- <= 0 || node.packageName?.toString() != ShortsSignals.YOUTUBE) return false
                if (node.isVisibleToUser && ShortsSignals.isPlayer(node.viewIdResourceName)) return true
                for (i in 0 until node.childCount) {
                    if (budget <= 0) break
                    val child = node.getChild(i) ?: continue
                    try { if (search(child, depth + 1)) return true } finally { recycle(child) }
                }
                return false
            }
            val matched = search(root, 0)
            if (!matched) sent = false
            val block = gate.sample(if (matched) root.windowId.toString() else null, SystemClock.elapsedRealtime())
            if (block && !sent) {
                val active = rootInActiveWindow ?: return false
                try {
                    if (active.windowId != root.windowId || active.packageName?.toString() != ShortsSignals.YOUTUBE) return false
                    sent = performGlobalAction(GLOBAL_ACTION_BACK)
                    if (sent) Toast.makeText(this, "Bố mẹ đã chặn Shorts. Con chọn video khác nhé!", Toast.LENGTH_SHORT).show()
                } finally { recycle(active) }
            }
            schedule(if (matched && !sent) 280L else 800L)
            return true
        } finally { recycle(root) }
    }
    @Suppress("DEPRECATION")
    private fun recycle(node: AccessibilityNodeInfo) { if (Build.VERSION.SDK_INT < 33) node.recycle() }
    override fun onInterrupt() {
        handler.removeCallbacksAndMessages(null)
        scheduled = false
        sent = false
        gate.reset()
    }
    override fun onUnbind(intent: Intent): Boolean {
        connected = false
        onInterrupt()
        return super.onUnbind(intent)
    }
    override fun onDestroy() {
        connected = false
        onInterrupt()
        super.onDestroy()
    }
    companion object {
        var connected = false
            private set
    }
}
