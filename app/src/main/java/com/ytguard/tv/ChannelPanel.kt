package com.ytguard.tv

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.view.WindowManager.LayoutParams
import android.widget.LinearLayout

/** Shown over YouTube only. This panel never offers an unblock action. */
internal class ChannelPanel(private val context: Context) {
    private val handler = Handler(Looper.getMainLooper())
    private var dialog: Dialog? = null
    val visible get() = dialog != null
    var pausedChannel: String? = null
        private set

    fun hide() {
        handler.removeCallbacksAndMessages(null)
        val old = dialog
        dialog = null
        pausedChannel = null
        old?.setOnDismissListener(null)
        runCatching { old?.dismiss() }
    }

    fun paused(name: String, resume: () -> Unit, block: () -> Unit) {
        hide()
        val panel = Dialog(context, R.style.AppTheme)
        val window = requireNotNull(panel.window)
        window.setType(LayoutParams.TYPE_ACCESSIBILITY_OVERLAY)
        if (!BuildConfig.DEBUG) window.addFlags(LayoutParams.FLAG_SECURE)
        window.clearFlags(LayoutParams.FLAG_DIM_BEHIND)
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL)
        window.attributes = window.attributes.apply { y = context.dp(26) }
        val box = LinearLayout(panel.context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(context.dp(14), context.dp(12), context.dp(14), context.dp(14))
            background = GradientDrawable().apply {
                cornerRadius = context.dp(16).toFloat()
                setColor(0xfa0c2739.toInt())
                setStroke(context.dp(1), 0xff35606e.toInt())
            }
            label("NHẮC CON    •    Back để đóng", 13, MINT, bold = true)
            label(name, 19, -1, 4, true).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            val buttons = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            addView(buttons, -1, -2)
            buttons.button("Xem tiếp", true, 42) { hide(); resume() }
            buttons.button("Chặn kênh", height = 42) { hide(); block() }
        }
        panel.setContentView(box)
        panel.setOnDismissListener { if (dialog === panel) hide() }
        panel.show()
        window.setLayout(minOf(context.dp(398), context.resources.displayMetrics.widthPixels), -2)
        dialog = panel
        pausedChannel = name
        handler.postDelayed({ if (dialog === panel) hide() }, 8000L)
    }

    fun show(name: String, confirm: (() -> Unit)?, leave: () -> Unit) {
        hide()
        val asking = confirm != null
        val panel = Dialog(context, R.style.AppTheme)
        val window = requireNotNull(panel.window)
        window.setType(LayoutParams.TYPE_ACCESSIBILITY_OVERLAY)
        if (!BuildConfig.DEBUG) window.addFlags(LayoutParams.FLAG_SECURE)
        val page = Page(panel.context, if (asking) "Dành cho bố mẹ" else "Kênh đã chặn")
        val col = page.column(1.14f)
        col.pill(if (asking) "YOUTUBE  •  CHẶN NHANH" else "YOUTUBE", false)
        col.label(if (asking) "Chặn kênh này?" else "Con chọn kênh khác nhé!", 29, -1, 10, true)
        col.label(name, 23, GOLD, 9, true).apply {
            maxLines = 3
            ellipsize = TextUtils.TruncateAt.END
        }
        if (confirm != null) {
            col.label("Nhắc Con chặn theo tên. Kênh trùng tên cũng sẽ bị chặn. Chỉ bố mẹ có thể bỏ chặn trong Cài đặt.", 16, SOFT, 12)
            val actions = LinearLayout(panel.context).apply { orientation = LinearLayout.HORIZONTAL }
            col.addView(actions, -1, -2)
            actions.button("Hủy", true) { hide() }
            actions.button("Chặn kênh") { hide(); confirm() }
            panel.setOnCancelListener { hide() }
        } else {
            col.officerNote("Bố mẹ đã chặn kênh này. Con hãy tìm một video khác nhé!", true)
            col.button("Chọn video khác", true) { hide(); leave() }
            col.label("Tự quay lại sau 3 giây", 14, MINT, 8)
            panel.setOnCancelListener { hide(); leave() }
        }
        page.art(lock = true)
        panel.setContentView(page.root)
        panel.setCanceledOnTouchOutside(false)
        panel.setOnDismissListener { if (dialog === panel) hide() }
        panel.show()
        window.setLayout(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        dialog = panel
        handler.postDelayed({
            if (dialog === panel) {
                hide()
                if (!asking) leave()
            }
        }, if (asking) 30000L else 3000L)
    }
}
