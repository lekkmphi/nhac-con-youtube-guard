package com.ytguard.tv

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import android.view.KeyEvent
import android.widget.Toast

internal class ChannelGuard(
    private val service: AccessibilityService,
    private val store: Store,
    private val inYouTube: () -> Boolean
) {
    private val handler = Handler(Looper.getMainLooper())
    private val player = ChannelPlayer(service)
    private val panel = ChannelPanel(service)
    private val power = service.getSystemService(PowerManager::class.java)
    private val hold = HoldOk()
    private val gate = ChannelGate()
    private val pauseShortcut = PauseShortcut()
    private var active = false
    private var heldName: String? = null
    private var menuDown = false
    private var ignorePauseUntil = 0L
    private var exit: ChannelExit? = null
    val showing get() = panel.visible || exit != null

    private fun ready() = store.blockChannels &&
        power.isInteractive && !LockActivity.visible

    fun foreground(youtube: Boolean) {
        val enable = youtube && ready()
        if (enable == active) return
        runCatching {
            val info = service.serviceInfo ?: return@runCatching
            val flag = AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
            info.flags = if (enable) info.flags or flag else info.flags and flag.inv()
            service.serviceInfo = info
        }.onFailure { Log.w(TAG, "TV không nhận phím chặn nhanh") }
        active = enable
        if (enable) handler.post(monitor) else clear()
    }

    fun clear() {
        active = false
        exit = null
        handler.removeCallbacksAndMessages(null)
        panel.hide()
        hold.cancel()
        heldName = null
        menuDown = false
        ignorePauseUntil = 0L
        gate.reset()
        pauseShortcut.reset()
    }

    private fun notice(text: String) {
        Toast.makeText(service, text, Toast.LENGTH_SHORT).show()
    }

    // Pass both halves of OK through, so short presses still operate YouTube.
    fun key(event: KeyEvent): Boolean {
        if (!active || !ready() || panel.visible) return false
        if (exit != null) {
            if (event.action == KeyEvent.ACTION_DOWN && event.keyCode != KeyEvent.KEYCODE_BACK) exit = null
            return false
        }
        if (event.keyCode == KeyEvent.KEYCODE_BACK) {
            ignorePauseUntil = SystemClock.elapsedRealtime() + 1600L
            return false
        }
        val menu = event.keyCode == KeyEvent.KEYCODE_MENU
        if (!menu && event.keyCode != KeyEvent.KEYCODE_DPAD_CENTER &&
            event.keyCode != KeyEvent.KEYCODE_ENTER) return false
        if (event.action == KeyEvent.ACTION_DOWN) {
            if (event.repeatCount == 0) {
                if (!inYouTube()) return false
                hold.down(event.eventTime)
                heldName = if (MediaAccess.connected) player.current(allowPaused = true)?.name else null
                if (menu && heldName == null && MediaAccess.connected) {
                    hold.cancel()
                    return false
                }
                menuDown = menu
            }
            return menu && menuDown
        }
        if (event.action != KeyEvent.ACTION_UP) return false
        val wasMenu = menu && menuDown
        val longPress = hold.release(event.eventTime, store.holdSeconds * 1000)
        val name = heldName
        heldName = null
        menuDown = false
        if (!event.isCanceled && (wasMenu || (!menu && longPress))) {
            ignorePauseUntil = SystemClock.elapsedRealtime() + 700L
            handler.postDelayed({ ask(name) }, 160L)
        }
        return wasMenu
    }

    private fun ask(name: String?) {
        if (!active || !ready() || panel.visible || !inYouTube()) return
        if (!MediaAccess.connected) {
            notice("Cần bật Truy cập thông báo cho Nhắc Con để chặn kênh.")
            return
        }
        val current = player.current(allowPaused = true)
        if (name == null || !ChannelRules.matches(name, current?.name)) {
            notice("Chưa xác định được kênh. Hãy thử lại khi video đang phát.")
            return
        }
        if (name in store.blockedChannels) {
            stop(name)
            return
        }
        runCatching {
            panel.show(name, confirm = {
                if (active && ready() && ChannelRules.matches(name, player.current(true)?.name)) {
                    store.blockChannel(name)
                    handler.postDelayed({ stop(name) }, 130L)
                } else notice("Kênh đã thay đổi. Hãy thử lại khi đang xem.")
            }, leave = {})
        }.onFailure { notice("TV không thể mở bảng chặn kênh.") }
    }

    private fun showPauseShortcut(name: String) {
        if (!inYouTube() || panel.visible) return
        runCatching {
            panel.paused(name, resume = {
                handler.postDelayed({
                    if (active && ready() && inYouTube() && name !in store.blockedChannels) {
                        player.current(true)?.takeIf { !it.playing && it.name == name }?.resume()
                    }
                }, 160L)
            }, block = { handler.postDelayed({ ask(name) }, 160L) })
        }.onFailure { Log.w(TAG, "TV không mở được nút chặn khi tạm dừng") }
    }

    private fun inspect() {
        val paused = panel.pausedChannel
        if (panel.visible && paused == null) {
            gate.reset()
            pauseShortcut.reset()
            return
        }
        val playback = player.current(allowPaused = true)
        if (paused != null) {
            if (playback == null || playback.playing || playback.name != paused) panel.hide()
            return
        }
        val name = playback?.name
        val playing = playback?.playing == true
        val blocked = name != null && name in store.blockedChannels
        val offer = pauseShortcut.sample(name, playing)
        if (gate.sample(name?.takeIf { playing && blocked }, SystemClock.elapsedRealtime()) && name != null) {
            stop(name)
        } else if (offer && !blocked && name != null && store.pauseShortcut &&
            SystemClock.elapsedRealtime() >= ignorePauseUntil) {
            showPauseShortcut(name)
        }
    }

    private val monitor = object : Runnable {
        override fun run() {
            if (!active || !ready()) {
                foreground(false)
                return
            }
            if (!MediaAccess.connected) {
                panel.hide()
                pauseShortcut.reset()
                gate.reset()
            } else if (exit == null && (store.pauseShortcut || store.blockedChannels.isNotEmpty())) inspect()
            handler.postDelayed(this, 350L)
        }
    }

    private fun stop(name: String) {
        if (!active || !ready() || !inYouTube() || showing || name !in store.blockedChannels) return
        val current = player.current(true) ?: return
        if (!ChannelRules.matches(name, current.name)) return
        pauseShortcut.reset()
        current.pause()
        // Retry only on the same YouTube channel, never pause another app or mute the TV.
        handler.postDelayed({
            if (active && ready() && panel.visible && name in store.blockedChannels) {
                player.current()?.takeIf { it.name == name }?.sendPauseKey()
            }
        }, 450L)
        Log.i(TAG, "Blocked YouTube channel")
        fun leave() = leaveBlockedPlayer(current)
        runCatching { panel.show(name, confirm = null, leave = ::leave) }
            .onFailure { notice("Con hãy chọn một video khác nhé!"); leave() }
    }

    private fun leaveBlockedPlayer(original: ChannelPlayer.Playback) {
        if (exit != null) return
        val attempt = ChannelExit(SystemClock.elapsedRealtime())
        exit = attempt
        pauseShortcut.reset()
        gate.reset()
        handler.postDelayed(object : Runnable {
            override fun run() {
                if (exit !== attempt) return
                if (!active || !ready() || panel.visible || !MediaAccess.connected ||
                    original.name !in store.blockedChannels) {
                    exit = null
                    return
                }
                val state = if (inYouTube()) player.exitState(original) else ChannelExit.Player.UNKNOWN
                val step = attempt.next(SystemClock.elapsedRealtime(), state)
                if (BuildConfig.DEBUG) Log.d(TAG, "Channel exit: $state -> $step")
                when (step) {
                    ChannelExit.Step.DONE -> exit = null
                    ChannelExit.Step.WAIT -> handler.postDelayed(this, 200L)
                    ChannelExit.Step.BACK -> {
                        if (inYouTube()) service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
                        handler.postDelayed(this, 620L)
                    }
                    ChannelExit.Step.HOME -> {
                        // Keep the navigation inside the TV app, even if a browser is installed.
                        if (inYouTube()) runCatching {
                            service.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/"))
                                .setPackage(ShortsSignals.YOUTUBE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }.onFailure { Log.w(TAG, "Không mở được trang chủ YouTube") }
                        handler.postDelayed(this, 650L)
                    }
                }
            }
        }, 180L)
    }
}
