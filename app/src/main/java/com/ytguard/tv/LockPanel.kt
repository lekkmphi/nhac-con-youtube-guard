package com.ytguard.tv

import android.content.*
import android.os.*
import android.view.*
import android.widget.*

@android.annotation.SuppressLint("ViewConstructor") // Attached directly to WindowManager.
class LockPanel(c: Context, private val store: Store, val reason: LockState, private val dismiss: () -> Unit) : FrameLayout(c) {
    private var breakNote: TextView? = null
    private var pad: PinPad? = null
    private var atStart = true
    private var autoHome = store.expiry == Store.AUTO_HOME
    private val homeTask = Runnable {
        if (isAttachedToWindow && atStart && autoHome) goHome()
    }

    init { locked() }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (autoHome) postDelayed(homeTask, 10_000)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(homeTask)
        super.onDetachedFromWindow()
    }

    private fun goHome() {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(home) }.onSuccess { dismiss() }
    }

    private fun show(page: Page, initial: Boolean = false) {
        atStart = initial
        removeAllViews()
        addView(page.root, -1, -1)
        if (findFocus() == null) page.root.requestFocus()
    }

    private fun locked() {
        pad = null
        val text = reason.copyForScreen(System.currentTimeMillis())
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
            button("Về màn hình chính", true, 52) { goHome() }.actionIcon(R.drawable.ic_home)
            button("Mở khóa (Bố mẹ)", height = 54) {
                autoHome = false
                removeCallbacks(homeTask)
                val pin = PinPad(context, store) { grants() }
                pad = pin
                show(pin.page)
            }.actionIcon(R.drawable.ic_lock)
        }
        page.art(true)
        page.root.label(if (autoHome) "▲▼  Chọn  ·  OK  Xác nhận  ·  Tự về Home sau 10 giây" else
            "▲▼  Chọn  ·  OK  Xác nhận", 14).setPadding(context.dp(48), 0, 0, context.dp(22))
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
                dismiss()
            }
            if (reason.reason == LockReason.SESSION_BREAK) button("Kết thúc nghỉ mắt", true) {
                store.resetSession()
                dismiss()
            }
            if (reason.reason == LockReason.DAILY_LIMIT) for (n in listOf(15, 30, 60, -1)) {
                button(if (n < 0) "Cho xem tự do hôm nay" else "+$n phút", n == 15) {
                    store.grant(n)
                    dismiss()
                }
            }
            button("Vào Cài đặt", reason.reason == LockReason.BLOCKED_WINDOW) {
                MainActivity.openSettings(context)
                dismiss()
            }
        }
        show(page)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BACK || event.keyCode == KeyEvent.KEYCODE_ESCAPE) {
            if (event.action == KeyEvent.ACTION_UP && !atStart) locked()
            return true
        }
        if (pad?.onKey(event) == true) return true
        return super.dispatchKeyEvent(event)
    }
}
