package com.ytguard.tv

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Rect
import android.media.AudioManager
import android.os.*
import android.util.Log
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import java.lang.ref.WeakReference

class ShortsService : AccessibilityService() {
    private val store by lazy { Store(this) }
    private val power by lazy { getSystemService(PowerManager::class.java) }
    private val audio by lazy { getSystemService(AudioManager::class.java) }
    private val gate = ShortsGate()
    private val channels by lazy {
        ChannelGuard(this, store) { runCatching { stillInYouTube(null) }.getOrDefault(false) }
    }
    private val handler = Handler(Looper.getMainLooper())
    private var scheduled = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        current = WeakReference(this)
        Log.i(TAG, "Shorts service connected")
    }

    private fun enabled() = store.blockShorts && power.isInteractive && !LockActivity.visible && !channels.showing

    override fun onKeyEvent(event: KeyEvent): Boolean = channels.key(event)

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.packageName?.toString() == ShortsSignals.YOUTUBE) checkWhenIdle()
    }

    private fun checkWhenIdle() {
        if (!scheduled && enabled()) schedule(100L)
    }

    private fun schedule(delay: Long) {
        scheduled = true
        handler.postDelayed(checkPlayer, delay)
    }

    // The TV player can switch to Shorts without any window or content event.
    private val checkPlayer = Runnable {
        scheduled = false
        try {
            if (enabled() && inspect()) return@Runnable
        } catch (e: RuntimeException) {
            Log.w(TAG, "Không đọc được giao diện YouTube", e)
        }
        gate.reset()
    }

    private fun inspect(): Boolean {
        val root = rootInActiveWindow ?: return false
        try {
            if (root.packageName?.toString() != ShortsSignals.YOUTUBE || !root.refresh()) return false
            val window = Rect()
            root.getBoundsInScreen(window)
            val scan = Scan(window)
            scan.visit(root, 0)
            val playing = scan.frame && audio.isMusicActive
            val block = gate.sample(root.windowId, SystemClock.elapsedRealtime(), playing, scan.frame, scan.explicit)
            if (block) {
                if (!enabled() || !stillInYouTube(root.windowId)) return false
                if (performGlobalAction(GLOBAL_ACTION_BACK)) {
                    Toast.makeText(this, R.string.shorts_notice, Toast.LENGTH_SHORT).show()
                    Log.i(TAG, "Shorts blocked")
                } else gate.reset()
            }
            schedule(if (gate.awaitingConfirmation) 190L else 450L)
            return true
        } finally {
            recycle(root)
        }
    }

    private fun stillInYouTube(id: Int?): Boolean {
        val active = rootInActiveWindow ?: return false
        return try {
            (id == null || active.windowId == id) && active.packageName?.toString() == ShortsSignals.YOUTUBE
        } finally { recycle(active) }
    }

    private class Scan(private val window: Rect) {
        private val bounds = Rect()
        private var budget = 72
        var explicit = false
        var frame = false

        fun visit(node: AccessibilityNodeInfo, depth: Int) {
            budget--
            if (depth > 16 || node.packageName?.toString() != ShortsSignals.YOUTUBE) return
            val layer = node.childCount == 0 && node.className == "android.view.View"
            if (layer) {
                node.getBoundsInScreen(bounds)
                // Skip the tiny virtual navigation nodes on YouTube TV.
                if (bounds.height() > window.height() / 2 && !node.refresh()) return
            }
            if (!node.isVisibleToUser) return
            if (ShortsSignals.isPlayerId(node.viewIdResourceName)) explicit = true
            if (layer) {
                node.getBoundsInScreen(bounds)
                frame = frame || ShortsSignals.isShortsFrame(window.width(), window.height(),
                    bounds.left - window.left, bounds.top - window.top,
                    bounds.right - window.left, bounds.bottom - window.top)
            }
            for (i in 0 until node.childCount) {
                if (explicit || budget <= 0) break
                val child = node.getChild(i) ?: continue
                try { visit(child, depth + 1) } finally { recycle(child) }
            }
        }
    }

    override fun onInterrupt() {
        handler.removeCallbacks(checkPlayer)
        scheduled = false
        gate.reset()
    }

    private fun disconnect() {
        if (current?.get() === this) current = null
        channels.clear()
        onInterrupt()
    }

    override fun onUnbind(intent: Intent): Boolean {
        disconnect()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        disconnect()
        super.onDestroy()
    }

    companion object {
        private var current: WeakReference<ShortsService>? = null
        val connected get() = current?.get() != null

        // Resume after a transient empty window or a service restart without a new UI event.
        fun foreground(youtube: Boolean) {
            val service = current?.get() ?: return
            if (youtube) service.checkWhenIdle()
            service.channels.foreground(youtube)
        }

        @Suppress("DEPRECATION")
        private fun recycle(node: AccessibilityNodeInfo) {
            if (Build.VERSION.SDK_INT < 33) node.recycle()
        }
    }
}
