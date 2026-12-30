package com.ytguard.mobile

import android.content.*
import android.graphics.Color
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.*
import android.view.*
import android.view.WindowManager.LayoutParams
import android.widget.*

class GuardViews(private val ctx: Context, private val store: Store) {
    private val wm = ctx.getSystemService(WindowManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private val media = ChannelPlayer(ctx)
    private val channelGate = ChannelGate()
    private val pauseGate = PauseShortcut()
    private var badge: TextView? = null
    private var notice: TextView? = null
    private var cover: View? = null
    private var rule: LockState? = null
    private var leavingAt = 0L
    private var countdown: TextView? = null
    private var channelCard: View? = null
    private var showingName: String? = null
    private var denying = false

    @Suppress("DEPRECATION")
    private fun params(touch: Boolean = false, full: Boolean = false): LayoutParams {
        val type = if (Build.VERSION.SDK_INT >= 26) LayoutParams.TYPE_APPLICATION_OVERLAY else LayoutParams.TYPE_PHONE
        val flags = LayoutParams.FLAG_NOT_FOCUSABLE or if (touch) 0 else LayoutParams.FLAG_NOT_TOUCHABLE
        val size = if (full) -1 else -2
        return LayoutParams(size, size, type, flags, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.CENTER
            if (!BuildConfig.DEBUG && touch) this.flags = this.flags or LayoutParams.FLAG_SECURE
        }
    }
    private fun remove(v: View?) { if (v != null) runCatching { wm.removeViewImmediate(v) } }
    private fun home() {
        runCatching {
            ctx.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure { Toast.makeText(ctx, "Hãy về màn hình chính.", Toast.LENGTH_SHORT).show() }
    }
    private fun chip(size: Int, opacity: Int) = TextView(ctx).apply {
        setTextColor(-1)
        textSize = size.toFloat()
        gravity = Gravity.CENTER
        pad(14, 9)
        background = ctx.shape(Color.argb(255 * opacity / 100, 9,33,49), 20, mint)
    }
    fun clock(label: String?) {
        if (label == null || channelCard != null) { remove(badge); badge = null; return }
        if (badge == null) {
            val v = chip(store.fontSize, store.opacity)
            wm.addView(v, params().apply {
                x = ctx.dp(12)
                y = ctx.dp(22)
                gravity = (if (store.corner in 1..2) Gravity.BOTTOM else Gravity.TOP) or
                    (if (store.corner > 1) Gravity.START else Gravity.END)
                // Non-touchable windows must allow touches to pass through on Android 12+.
                alpha = .75f
            })
            badge = v
        }
        badge?.text = label
    }
    fun warn(label: String) {
        remove(notice)
        val v = chip(16, 98).apply { text = label; maxWidth = ctx.dp(312) }
        wm.addView(v, params().apply { alpha = .79f })
        notice = v
        handler.postDelayed({ if (notice === v) { remove(v); notice = null } }, store.popupSeconds * 1000L)
    }
    private fun pause(pkg: String) {
        if (pkg == ShortsSignals.YOUTUBE && MediaAccess.connected) media.current()?.pause()
        runCatching {
            val audio = ctx.getSystemService(AudioManager::class.java)
            if (audio.isMusicActive) for (a in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP))
                audio.dispatchMediaKeyEvent(KeyEvent(a, KeyEvent.KEYCODE_MEDIA_PAUSE))
        }
    }

    private fun screen(): Sheet {
        val sheet = Sheet(ctx)
        sheet.outer.gravity = Gravity.CENTER
        remove(cover)
        wm.addView(sheet.root, params(touch = true, full = true))
        cover = sheet.root
        return sheet
    }

    fun lock(pkg: String, next: LockState) {
        if (next != rule || cover == null) {
            clear()
            rule = next
            pause(pkg)
            if (store.expiry == Store.AUTO_HOME && next.reason == LockReason.DAILY_LIMIT)
                leavingAt = SystemClock.elapsedRealtime() + 10000L
            lockScreen(next)
        }
        if (leavingAt > 0) {
            val seconds = (leavingAt - SystemClock.elapsedRealtime() + 999L) / 1000L
            if (seconds <= 0) { leavingAt = 0; home() }
            else countdown?.text = ctx.resources.getQuantityString(R.plurals.return_seconds, seconds.toInt(), seconds)
        } else if (next.reason == LockReason.SESSION_BREAK) {
            countdown?.text = ctx.getString(R.string.rest_left, duration((next.breakUntil - System.currentTimeMillis()).coerceAtLeast(0)))
        }
    }

    private fun lockScreen(next: LockState) {
        val sheet = screen()
        val (col, dial) = sheet.hero(true)
        dial.fraction = 0f
        val copy = next.copyForScreen(System.currentTimeMillis())
        col.text("NHẮC CON   •   TẠM NGHỈ", 14, gold, 8, true, true)
        col.text(copy.title, 26, -1, 12, true, true)
        val note = when (next.reason) {
            LockReason.DAILY_LIMIT -> store.nextOfficerNote().replace("cất điều khiển", "cất máy")
            LockReason.MANUAL_LOCK -> "Bố mẹ đã tạm khóa các ứng dụng hôm nay. Mình nghỉ ngơi nhé!"
            LockReason.SESSION_BREAK -> "Con thử nhìn ra xa để mắt được nghỉ một chút nhé!"
            else -> copy.note.replace("tắt TV", "cất máy")
        }
        col.text(note, 17, soft, 12, center = true)
        countdown = col.text("", 15, mint, 12, center = true)
        col.button("Về màn hình chính", gold, 16) { leavingAt = 0; home() }
        col.button("Mở khóa (Bố mẹ)") {
            leavingAt = 0
            val pin = screen()
            pin.main.apply {
                layoutParams.width = minOf(layoutParams.width, ctx.dp(365))
                text("Mã bố mẹ", 24, -1, 8, true, true)
                padCode(store) { choices(next) }
                button("Quay lại") { lockScreen(next) }
            }
        }
    }

    private fun choices(next: LockState) {
        val choice = screen()
        with(choice.main) {
            layoutParams.width = minOf(layoutParams.width, ctx.dp(420))
            text("Bố mẹ chọn thời gian", 24, -1, 8, true, true)
            when (next.reason) {
                LockReason.DAILY_LIMIT -> for (option in ViewingGrant.values()) {
                    button(option.label, if (option.minutes == null) gold else mint) {
                        store.grant(option)
                        unlock()
                    }
                }
                LockReason.MANUAL_LOCK -> button("Bỏ tạm khóa", gold) { store.manual = false; unlock() }
                LockReason.SESSION_BREAK -> button("Kết thúc nghỉ mắt", gold) { store.resetSession(); unlock() }
                LockReason.BLOCKED_WINDOW -> {
                    val w = requireNotNull(next.window)
                    text("Thao tác này tắt khung giờ cho cả các ngày sau.", 15, soft, 12)
                    button("Tắt khung " + w.type.label, gold) { store.saveWindow(w.copy(enabled = false)); unlock() }
                }
            }
            button("Quay lại") { lockScreen(next) }
        }
        handler.postDelayed({ if (cover === choice.root && rule == next) lockScreen(next) }, 30000L)
    }

    fun unlock() {
        remove(cover)
        cover = null
        countdown = null
        leavingAt = 0
        rule = null
    }

    private fun closeChannel() {
        remove(channelCard)
        channelCard = null
        showingName = null
        denying = false
    }

    private fun prompt(name: String, confirm: Boolean = false, blocked: Boolean = false) {
        closeChannel()
        clock(null)
        val box = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = ctx.shape(ink, 21, edge)
            pad(16)
            text(if (blocked) "Bố mẹ đã chặn kênh này" else if (confirm) "Chặn kênh này?" else "Nhắc Con", 16, mint, bold = true)
            text(name, 19, -1, 6, true).maxLines = 2
            if (blocked) {
                text("Con hãy chọn video khác nhé!", 16, soft, 8)
                button("Về màn hình chính", gold) { home(); closeChannel() }
            } else {
                if (confirm) text("Kênh trùng tên cũng bị chặn. Chỉ bố mẹ có thể bỏ chặn trong Cài đặt.", 15, soft, 6)
                box(row = true).apply {
                    button(if (confirm) "Hủy" else "Xem tiếp") {
                        closeChannel()
                        if (!confirm) media.current(true)?.takeIf { it.name == name && !it.playing }?.resume()
                    }
                    gap()
                    button("Chặn kênh", gold) {
                        val playback = media.current(true)
                        if (playback == null || playback.name != name || playback.playing) closeChannel()
                        else if (confirm) { store.blockChannel(name); prompt(name, blocked = true) }
                        else prompt(name, confirm = true)
                    }
                }
            }
        }
        wm.addView(box, params(touch = true).apply {
            width = ctx.dp(minOf(ctx.resources.configuration.screenWidthDp - 24, 395))
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = ctx.dp(32)
        })
        channelCard = box
        showingName = name
        denying = blocked
        handler.postDelayed({
            if (channelCard === box) {
                if (blocked && media.current(true)?.name == name) home()
                closeChannel()
            }
        }, if (blocked) 1800L else if (confirm) 20000L else 8000L)
    }

    fun channel(youtube: Boolean) {
        if (!youtube || !store.blockChannels || !MediaAccess.connected) {
            closeChannel(); pauseGate.reset(); channelGate.reset(); return
        }
        val playback = media.current(allowPaused = true)
        val name = playback?.name
        val playing = playback?.playing == true
        val blocked = name != null && name in store.blockedChannels
        if (showingName != null && (name != showingName || (playing && !denying))) closeChannel()
        if (denying) { if (playing) playback?.sendPauseKey(); return }
        val offer = pauseGate.sample(name, playing)
        if (channelGate.sample(name?.takeIf { playing && blocked }, SystemClock.elapsedRealtime()) && name != null) {
            playback?.pause()
            pauseGate.reset()
            prompt(name, blocked = true)
        } else if (offer && !blocked && name != null && store.pauseShortcut) prompt(name)
    }

    fun clear() {
        handler.removeCallbacksAndMessages(null)
        clock(null)
        remove(notice)
        notice = null
        unlock()
        closeChannel()
        pauseGate.reset()
        channelGate.reset()
    }
}
