package com.ytguard.mobile

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.view.*
import android.widget.*
import java.util.Calendar

class MainActivity : Activity() {
    private val store by lazy { Store(this) }
    private val handler = Handler(Looper.getMainLooper())
    private var entry = 0
    private var family: Family? = null
    private var refresh: (() -> Unit)? = null
    private val tick = object : Runnable {
        override fun run() {
            refresh?.invoke()
            family?.refresh()
            handler.postDelayed(this, 1000)
        }
    }
    override fun onResume() {
        super.onResume()
        val ready = Access.ready(this)
        if (ready) GuardService.start(this)
        if (!ready) setup() else if (entry == 0 || entry == 1) home()
        handler.removeCallbacks(tick)
        tick.run()
    }
    override fun onPause() {
        handler.removeCallbacks(tick)
        super.onPause()
    }
    override fun onStop() {
        family?.close()
        family = null
        entry = 0
        refresh = null
        super.onStop()
    }
    @Deprecated("Android Back")
    override fun onBackPressed() {
        when {
            family?.back() == true -> Unit
            entry >= 2 -> home()
            else -> finish()
        }
    }

    private fun page(next: Int): Sheet {
        entry = next
        refresh = null
        family?.close()
        family = null
        if (entry >= 2 && !BuildConfig.DEBUG) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        return Sheet(this).also { setContentView(it.root) }
    }

    private fun setup() {
        val sheet = page(1)
        sheet.main.apply {
            text("NHẮC CON    /    THIẾT LẬP", 14, mint, 12, true)
            text("Bắt đầu cùng con", 30, -1, 12, true)
            text("Bật hai quyền đầu để tính giờ và hiện màn hình nghỉ. Quay lại Nhắc Con sau mỗi bước.", 16, soft, 10)
            val data = Uri.parse("package:$packageName")
            item("1. Hiện trên ứng dụng khác", if (Settings.canDrawOverlays(this@MainActivity)) "Đã bật" else
                "Hiển thị lời nhắc và màn hình nghỉ.", R.drawable.nav_display) {
                open(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, data), Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
            }
            item("2. Truy cập dữ liệu sử dụng", if (Access.usage(this@MainActivity)) "Đã bật" else
                "Chỉ tính giờ khi mở ứng dụng đã chọn.", R.drawable.nav_time) {
                open(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, data), Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }
            if (Build.VERSION.SDK_INT >= 33) item("3. Thông báo", if (notifyOk()) "Đã bật" else
                "Tùy chọn • Xem trạng thái theo dõi", R.drawable.ic_clock) {
                if (!notifyOk()) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
            }
            button("Kiểm tra lại quyền", gold, 22) {
                if (Access.ready(this@MainActivity)) { GuardService.start(this@MainActivity); home() }
                else setup()
            }
            text("Mọi thiết lập nằm trên máy. Không cần Internet hoặc tài khoản. Bố mẹ có thể bật chặn Shorts và kênh sau.",14,soft,20)
        }
    }
    private fun notifyOk() = Build.VERSION.SDK_INT < 33 ||
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun home() {
        val sheet = page(0)
        val header = sheet.main.box(row = true)
        header.put(ImageView(this).apply { setImageResource(R.drawable.icon) }, w = dp(34), h = dp(34))
        header.gap()
        header.text("Nhắc Con", 23, -1, bold = true, weight = 1f)
        val status = header.text("", 13, mint, bold = true)
        val (col, dial) = sheet.hero()
        col.text("THỜI GIAN CÒN LẠI", 14, mint, 5, true, true)
        val counter = col.text("", 45, -1, 6, true, true)
        val line = col.text("", 15, soft, 8, center = true)
        val tip = store.nextReminder(ReminderPlace.DASHBOARD)
        val card = col.box(if (sheet.compact) 8 else 20).apply {
            background = shape(tile, 18, edge)
            pad(16, if (sheet.compact) 8 else 16)
        }
        card.text("Chú công an nhắc con", 15, gold, bold = true)
        val note = card.text("", 16, -1, 6)
        col.button("Mở YouTube", gold, if (sheet.compact) 8 else 18) {
            val app = packageManager.getLaunchIntentForPackage(ShortsSignals.YOUTUBE)
            if (app != null) open(app)
            else Toast.makeText(this, "Chưa tìm thấy YouTube trên máy.", Toast.LENGTH_SHORT).show()
        }
        col.button("Cài đặt bố mẹ") { pin() }
        refresh = {
            val now = Calendar.getInstance()
            val day = store.today(now)
            val reason = store.reason(now, day)
            val copy = day.copyForScreen()
            counter.text = if (reason == null) copy.counter else if (reason.reason == LockReason.SESSION_BREAK)
                duration(reason.breakUntil - now.timeInMillis) else "Tạm nghỉ"
            counter.textSize = if (day.free || reason != null || sheet.compact) 32f else 45f
            dial.fraction = copy.remainingPercent / 100f
            line.text = getString(R.string.today_used, duration(day.usedMs),
                if (day.free) getString(R.string.free) else minutesText(day.total))
            note.text = when (reason?.reason) {
                LockReason.BLOCKED_WINDOW -> "Đang trong khung " + reason.window!!.type.label.lowercase() + "."
                LockReason.MANUAL_LOCK -> "Bố mẹ đã tạm khóa giờ xem hôm nay."
                LockReason.DAILY_LIMIT -> "Hôm nay con đã xem đủ giờ rồi. Cùng nghỉ ngơi nhé!"
                LockReason.SESSION_BREAK -> "Con nhìn ra xa để mắt được nghỉ nhé!"
                null -> tip
            }
            status.text = if (GuardService.running) "●  Đang hoạt động" else "Đang khởi động"
        }
        refresh?.invoke()
    }
    private fun pin() {
        val sheet = page(2)
        sheet.outer.gravity = Gravity.CENTER
        with(sheet.main) {
            layoutParams.width = minOf(dp(365), (layoutParams.width))
            text("Dành cho bố mẹ", 26, -1, 8, true, true)
            padCode(store) {
                page(3)
                family = Family(this@MainActivity, store, ::home).also { it.show() }
            }
            button("Quay lại") { home() }
        }
    }
}

fun Activity.open(vararg options: Intent) {
    for (intent in options) if (runCatching { startActivity(intent) }.isSuccess) return
    Toast.makeText(this, "Máy không hỗ trợ mở mục này. Hãy vào Cài đặt Android.", Toast.LENGTH_LONG).show()
}
