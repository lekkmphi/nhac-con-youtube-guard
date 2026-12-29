package com.ytguard.tv

import android.os.SystemClock
import android.view.*
import android.widget.*

@android.annotation.SuppressLint("ViewConstructor")
class LockPanel(private val host: LockActivity, private val store: Store, val reason: LockState) : FrameLayout(host) {
    private var breakNote: TextView? = null
    private val dailyNote = if (reason.reason == LockReason.DAILY_LIMIT) store.nextOfficerNote() else null
    private var pad: PinPad? = null
    private var atStart = true
    private var countdown: TextView? = null
    private val canLockScreen = Access(host).active

    init { locked() }

    fun showCountdown(timer: LockTimer?, elapsed: Long) {
        val label = countdown ?: return
        label.visibility = if (timer == null) GONE else VISIBLE
        if (timer == null) return
        val id = if (timer.action == LockAction.SLEEP && canLockScreen) R.plurals.sleep_timer
            else R.plurals.home_timer
        val seconds = timer.secondsLeft(elapsed)
        label.text = resources.getQuantityString(id, seconds, seconds)
    }

    private fun show(page: Page, initial: Boolean = false) {
        atStart = initial
        val bar = page.status.parent as LinearLayout
        countdown = bar.label("", 15, GOLD, bold = true).apply {
            layoutParams.width = LayoutParams.WRAP_CONTENT
            symbol(R.drawable.ic_clock, 16, GOLD)
            setPadding(context.dp(18), 0, 0, 0)
        }
        showCountdown(host.timer, SystemClock.elapsedRealtime())
        removeAllViews()
        addView(page.root, -1, -1)
        if (findFocus() == null) page.root.requestFocus()
    }

    private fun locked() {
        pad = null
        val text = reason.copyForScreen(System.currentTimeMillis(), dailyNote)
        val page = Page(context, text.status)
        page.status.apply {
            setTextColor(0xffff9b79.toInt())
            symbol(R.drawable.status_orange, 11, 0xffff926b.toInt())
        }
        page.column(1.08f).apply {
            pill(text.pill, true)
            label(text.title, if (reason.reason == LockReason.SESSION_BREAK) 27 else 30,
                0xffffe8b0.toInt(), 13, true)
            breakNote = officerNote(text.note, true)
            button("Về màn hình chính", true, 52) { host.goHome() }.actionIcon(R.drawable.ic_home)
            button("Mở khóa (Bố mẹ)", height = 54) {
                host.enterPin()
                val pin = PinPad(context, store) {
                    host.authenticated()
                    grants()
                }
                pad = pin
                show(pin.page)
            }.actionIcon(R.drawable.ic_lock)
        }
        page.art(true)
        page.root.label("▲▼  Chọn  ·  OK  Xác nhận", 14).setPadding(context.dp(48), 0, 0, context.dp(22))
        show(page, true)
    }

    fun updateBreak() {
        if (atStart && reason.reason == LockReason.SESSION_BREAK)
            breakNote?.text = reason.copyForScreen(System.currentTimeMillis()).note
    }

    private fun grants() {
        pad = null
        val page = Page(context, "Dành cho bố mẹ")
        page.column().apply {
            title(if (reason.reason == LockReason.DAILY_LIMIT) "Cho xem thêm" else "Quản lý thời gian")
            label(when (reason.reason) {
                LockReason.BLOCKED_WINDOW -> "Vào Cài đặt để thay đổi khung giờ cấm xem."
                LockReason.MANUAL_LOCK -> "Bố mẹ đang tạm khóa hôm nay."
                LockReason.SESSION_BREAK -> "Con đang trong thời gian nghỉ mắt."
                LockReason.DAILY_LIMIT -> "Thời gian thêm chỉ có hiệu lực đến hết hôm nay."
            }, top = 12)
        }
        page.column().apply {
            if (reason.reason == LockReason.MANUAL_LOCK) button("Bỏ tạm khóa", true) {
                store.manual = false
                host.finish()
            }
            if (reason.reason == LockReason.SESSION_BREAK) button("Kết thúc nghỉ mắt", true) {
                store.resetSession()
                host.finish()
            }
            if (reason.reason == LockReason.DAILY_LIMIT) for (n in listOf(15, 30, 60, -1)) {
                button(if (n < 0) "Cho xem tự do hôm nay" else "+$n phút", n == 15) {
                    store.grant(n)
                    host.finish()
                }
            }
            button("Vào Cài đặt", reason.reason == LockReason.BLOCKED_WINDOW) {
                MainActivity.openSettings(context)
                host.finish()
            }
        }
        show(page)
    }

    fun back() {
        if (!atStart) locked()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BACK || event.keyCode == KeyEvent.KEYCODE_ESCAPE) {
            if (event.action == KeyEvent.ACTION_UP) back()
            return true
        }
        if (pad?.onKey(event) == true) return true
        return super.dispatchKeyEvent(event)
    }
}
