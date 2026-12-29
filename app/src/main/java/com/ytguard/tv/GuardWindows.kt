package com.ytguard.tv

import android.content.*
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.*
import android.view.*
import android.view.WindowManager.LayoutParams
import android.widget.*

class GuardWindows(private val c: Context, private val store: Store) {
    private val wm = c.getSystemService(WindowManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private var timer: TextView? = null
    private var warning: TextView? = null
    private var panel: LockPanel? = null
    private val audio = PauseAudio(c)
    private var retryAfter = 0L
    private var remindedDay: String? = null

    @Suppress("DEPRECATION")
    private fun params(block: Boolean): LayoutParams {
        val type = if (Build.VERSION.SDK_INT >= 26) LayoutParams.TYPE_APPLICATION_OVERLAY else LayoutParams.TYPE_PHONE
        val size = if (block) -1 else -2
        val flags = if (block) LayoutParams.FLAG_FULLSCREEN or LayoutParams.FLAG_LAYOUT_IN_SCREEN
            else LayoutParams.FLAG_NOT_FOCUSABLE or LayoutParams.FLAG_NOT_TOUCHABLE
        return LayoutParams(size, size, type, flags, PixelFormat.TRANSLUCENT)
    }

    private fun chip(size: Int, opacity: Int = 95) = TextView(c).apply {
        textSize = size.toFloat()
        gravity = Gravity.CENTER
        setShadowLayer(3f, 0f, 1f, 0xcc000000.toInt())
        setTextColor(-1)
        setPadding(c.dp(size), c.dp(size/2), c.dp(size), c.dp(size/2))
        background = GradientDrawable().apply {
            cornerRadius = c.dp(24).toFloat()
            setColor(android.graphics.Color.argb(255 * opacity / 100, 10, 33, 50))
            setStroke(c.dp(1), MINT)
        }
    }

    fun countdown(text: String?) {
        remindedDay = null
        clearPanel()
        if (text == null) {
            remove(timer)
            timer = null
            return
        }
        if (timer == null) {
            val v = chip(store.fontSize, store.opacity)
            wm.addView(v, params(false).apply {
                gravity = when (store.corner) {
                    1 -> Gravity.BOTTOM or Gravity.END
                    2 -> Gravity.BOTTOM or Gravity.START
                    3 -> Gravity.TOP or Gravity.START
                    else -> Gravity.TOP or Gravity.END
                }
                x = c.dp(21)
                y = c.dp(16)
            })
            timer = v
        }
        timer?.text = c.getString(R.string.time_left, text)
    }

    private fun remove(view: View?) {
        if (view != null) runCatching { wm.removeViewImmediate(view) }
    }

    fun gentle(day: String) {
        if (remindedDay == day) return
        hide()
        warn(true)
        remindedDay = day
    }

    fun warn(expired: Boolean = false) {
        clearWarning()
        val title = if (expired) "Đã hết thời gian" else "Còn ${store.warningMinutes} phút"
        val v = chip(21).apply { text = listOf(title, Store.MESSAGES[store.messageIndex]).joinToString("\n") }
        wm.addView(v, params(false).apply { gravity = Gravity.CENTER })
        warning = v
        if (BuildConfig.DEBUG) v.postDelayed({
            android.util.Log.i(TAG, "reminder visible=${v.isShown} expired=$expired")
        }, 300)
        handler.postDelayed({ if (warning == v) clearWarning() }, store.popupSeconds * 1000L)
    }
    private fun clearWarning() {
        if (warning != null && BuildConfig.DEBUG) android.util.Log.i(TAG, "Reminder hidden")
        remove(warning)
        warning = null
    }

    fun hide() {
        countdown(null)
        clearWarning()
    }

    private fun clearPanel() {
        if (panel != null) {
            remove(panel)
            panel = null
            audio.release()
        }
    }

    fun lock(reason: LockState) {
        if (panel?.reason == reason) {
            panel?.updateBreak()
            return
        }
        if (SystemClock.elapsedRealtime() < retryAfter) return
        hide()
        val view = LockPanel(c, store, reason) {
            retryAfter = SystemClock.elapsedRealtime() + 800
            clearPanel()
        }
        wm.addView(view, params(true))
        panel = view
        audio.pause()
    }
}
