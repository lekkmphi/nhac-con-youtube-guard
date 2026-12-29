package com.ytguard.tv

import android.content.Context
import android.os.*
import android.view.*
import android.widget.*

class PinPad(ctx: Context, private val store: Store, private val success: () -> Unit) {
    val page = Page(ctx, "Dành cho bố mẹ")
    private val dots = mutableListOf<TextView>()
    private val message: TextView
    private var pin = ""
    private var error = ""
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            val left = store.lockedSeconds
            val clock = page.ctx.getString(R.string.pin_clock, Schedule.time(Schedule.minute(java.util.Calendar.getInstance())))
            if (page.status.text != clock) page.status.text = clock
            val warning = if (left > 0) "Tạm khóa. Thử lại sau $left giây." else error
            val hint = warning.ifEmpty { page.ctx.getString(R.string.pin_hint) }
            if (message.text != hint) {
                message.text = hint
                message.setTextColor(if (warning.isEmpty()) SOFT else 0xffff996d.toInt())
            }
            handler.postDelayed(this, 500)
        }
    }

    init {
        page.status.apply {
            setBackgroundResource(R.drawable.pill)
            symbol(R.drawable.ic_clock, 16, MINT)
            setPadding(ctx.dp(12), ctx.dp(6), ctx.dp(12), ctx.dp(6))
        }
        page.column().apply {
            title("Nhập mật khẩu")
            label("Chọn 4 số bằng remote rồi nhấn OK.", top = 10)
            val cells = LinearLayout(ctx)
            addView(cells, LinearLayout.LayoutParams(-2, -2).apply { topMargin = ctx.dp(20) })
            repeat(4) {
                val dot = TextView(ctx).apply { text = "●"; textSize = 19f; gravity = Gravity.CENTER }
                cells.addView(dot, LinearLayout.LayoutParams(ctx.dp(49),ctx.dp(49)).apply { marginEnd = ctx.dp(10) })
                dots += dot
            }
            message = label("", 15, SOFT, 10)
        }
        val pad = page.column(.9f)
        val keys = mutableListOf<Button>()
        listOf("123", "456", "789", "X0K").forEach { values ->
            val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
            pad.addView(row, -1, -2)
            values.forEach { key ->
                val name = when (key) { 'X' -> "Xóa"; 'K' -> "OK"; else -> key.toString() }
                keys += row.button(name, key == '1', 59) { press(key) }.apply { id = View.generateViewId() }
            }
        }
        keys.forEachIndexed { i, key ->
            key.nextFocusUpId = keys[if (i >= 3) i-3 else i].id
            key.nextFocusDownId = keys[if (i < 9) i+3 else i].id
            key.nextFocusLeftId = keys[if (i % 3 == 0) i else i-1].id
            key.nextFocusRightId = keys[if (i % 3 == 2) i else i+1].id
        }
        page.root.label("▲▼◄►  Di chuyển  ·  OK  Chọn  ·  BACK  Quay lại", 14).apply {
            setPadding(ctx.dp(47), 0, 0, ctx.dp(24))
        }
        page.root.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = refresh()
            override fun onViewDetachedFromWindow(v: View) { handler.removeCallbacks(tick) }
        })
    }

    private fun refresh() {
        dots.forEachIndexed { i, cell ->
            cell.setBackgroundResource(when {
                i < pin.length -> R.drawable.pin_filled
                i == pin.length -> R.drawable.pin_active
                else -> R.drawable.pin_cell
            })
            cell.setTextColor(if (i < pin.length) MINT else 0x667aa2b5)
            cell.contentDescription = if (i < pin.length) "Đã nhập" else "Trống"
        }
        handler.removeCallbacks(tick)
        tick.run()
    }

    fun onKey(event: KeyEvent): Boolean {
        val key = when (val k = event.keyCode) {
            in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> '0' + (k - KeyEvent.KEYCODE_0)
            in KeyEvent.KEYCODE_NUMPAD_0..KeyEvent.KEYCODE_NUMPAD_9 -> '0' + (k - KeyEvent.KEYCODE_NUMPAD_0)
            KeyEvent.KEYCODE_DEL -> 'X'
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> 'K'
            else -> return false
        }
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) press(key)
        return true
    }
    private fun press(key: Char) {
        if (store.lockedSeconds > 0) return
        error = ""
        when (key) {
            'X' -> pin = pin.dropLast(1)
            'K' -> {
                if (pin.length < 4) error = "Vui lòng nhập đủ 4 số."
                else {
                    val valid = store.verify(pin)
                    pin = ""
                    if (valid) { success(); return }
                    if (store.lockedSeconds == 0) error = "Mã chưa đúng. Còn ${store.maxFailures - store.failures} lần thử."
                }
            }
            else -> if (pin.length < 4) pin += key
        }
        refresh()
    }
}
