package com.ytguard.mobile

import android.app.*
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executors

class Family(private val host: Activity, private val store: Store, private val exit: () -> Unit) {
    private val groups = listOf("Thời gian", "Hiển thị và chặn", "Ứng dụng", "Bảo mật", "Hệ thống")
    private val icons = listOf(R.drawable.nav_time,R.drawable.nav_display,R.drawable.nav_apps,
        R.drawable.nav_shield,R.drawable.nav_system)
    private val worker = Executors.newSingleThreadExecutor()
    private var screen = -1
    private var active = true
    private lateinit var page: Sheet
    private var modal: Dialog? = null
    private var apps: List<AppEntry>? = null

    fun close() {
        active = false
        modal?.dismiss()
        worker.shutdownNow()
    }
    fun back(): Boolean {
        if (screen < 0) return false
        show(if (screen == 5) 2 else -1)
        return true
    }
    private fun redraw() = show(screen, page.root.scrollY)

    fun show(i: Int = -1, offset: Int = 0) {
        if (!active) return
        screen = i
        page = Sheet(host)
        val parent = page.main
        val wide = page.wide && i in 0..4
        parent.text(if (i < 0) "Cài đặt bố mẹ" else groups.getOrNull(i) ?: "Kênh đã chặn", 27, -1, 8, true)
        parent.button(if (i < 0) "‹   Trang chính" else "‹   Quay lại") { if (!back()) exit() }
        val layout = parent.box(9, row = wide)
        layout.gravity = android.view.Gravity.TOP
        if (i < 0 || wide) {
            val menu = if (wide) layout.box(weight = 1f) else layout
            val descriptions = listOf("Lịch tuần, ngày lễ, nghỉ mắt", "Đồng hồ, lời nhắc, hết giờ",
                "YouTube, Shorts, kênh và ứng dụng", "Mã mở khóa và giờ máy", "Quyền, đặt lại và thông tin")
            for (g in groups.indices) menu.item(groups[g], if (wide) "" else descriptions[g], icons[g]) { show(g) }
            if (wide) layout.gap(22)
        }
        val body = if (wide) layout.box(weight = 1.8f) else layout
        when (i) {
            -1 -> with(body) {
                section("Hôm nay")
                switch("Tạm khóa các ứng dụng", store.manual) { store.manual = it }
                item("Cộng thêm giờ xem", "Đã cộng ${store.today().bonusMinutes} phút") { grant() }
            }
            0 -> body.schedule()
            1 -> body.appearance()
            2 -> body.applications()
            3 -> body.security()
            4 -> body.system()
            5 -> with(body) {
                if (store.blockedChannels.isEmpty()) text("Chưa có kênh nào. Tạm dừng video trong YouTube để chọn Chặn kênh.", 16, soft, 12)
                store.blockedChannels.sorted().forEach { name ->
                    item(name, "Bỏ chặn") { confirm("Bỏ chặn kênh?", name) { store.unblockChannel(name) } }
                }
            }
        }
        host.setContentView(page.root)
        if (offset > 0) page.root.post { page.root.scrollTo(0,offset) }
    }

    private fun LinearLayout.section(title: String) = text(title, 17, mint, 20, true)
    private fun LinearLayout.switch(name: String, value: Boolean, save: (Boolean) -> Unit) {
        item(name, if (value) "Bật" else "Tắt") { save(!value); redraw() }
    }
    private fun confirm(title: String, description: String, save: () -> Unit) {
        modal = AlertDialog.Builder(host).setTitle(title).setMessage(description)
            .setNegativeButton("Hủy", null).setPositiveButton("Xác nhận") { _, _ -> save(); redraw() }.show()
    }
    private fun choose(title: String, list: List<String>, current: Int, save: (Int) -> Unit) {
        modal = AlertDialog.Builder(host).setTitle(title)
            .setSingleChoiceItems(list.toTypedArray(), current) { d, i -> d.dismiss(); save(i); redraw() }
            .setNegativeButton("Hủy", null).show()
    }
    private fun LinearLayout.options(title: String, values: List<Int>, current: Int,
        label: (Int) -> String, save: (Int) -> Unit) {
        item(title, label(current)) { choose(title, values.map(label), values.indexOf(current)) { save(values[it]) } }
    }
    private fun grant() {
        choose("Gia hạn hôm nay", listOf("+15 phút", "+30 phút", "+60 phút","Xem tự do hôm nay"), -1) {
            store.grant(listOf(15,30,60,-1)[it])
        }
    }
    private fun LinearLayout.schedule() {
        section("Hạn mức mỗi ngày")
        fun limit(title: String, key: String) = options(title, Schedule.limits, store.limit(key),
            { if (it == 0) "Không giới hạn" else minutesText(it) }) { store.setLimit(key, it) }
        Schedule.days.forEach { limit(if (it == 1) "Chủ nhật" else "Thứ $it", Schedule.dayKey(it)) }
        section("Ngày lễ")
        options("Thay lịch tuần", listOf(0,1,2), store.holidayMode(), { Schedule.modes[it] }) { store.setHoliday(it) }
        limit("Hạn mức ngày lễ", "schedule.holiday")
        section("Nghỉ mắt")
        options("Nhắc nghỉ sau mỗi", listOf(0,15,30,45,60), store.sessionMinutes, { if (it == 0) "Tắt" else minutesText(it) }) { store.sessionMinutes = it }
        options("Nghỉ trong", listOf(1,3,5,10), store.restMinutes, ::minutesText) { store.restMinutes = it }
        section("Khung giờ cấm")
        WindowType.values().forEach { type ->
            val w = store.window(type)
            switch(type.label, w.enabled) { store.saveWindow(w.copy(enabled = it)) }
            if (w.enabled) {
                fun time(start: Boolean) {
                    val value = if (start) w.start else w.end
                    item(if (start) "Bắt đầu" else "Kết thúc", Schedule.time(value)) {
                        modal = TimePickerDialog(host, { _, h, m ->
                            val minutes = h * 60 + m
                            store.saveWindow(if (start) w.copy(start = minutes) else w.copy(end = minutes))
                            redraw()
                        }, value / 60, value % 60, true).apply { show() }
                    }
                }
                time(true); time(false)
                switch("Bỏ qua ngày lễ", w.skipHoliday) { store.saveWindow(w.copy(skipHoliday = it)) }
            }
        }
    }

    private fun LinearLayout.appearance() {
        section("Khi đang xem")
        switch("Đồng hồ góc", store.showClock) { store.showClock = it }
        options("Vị trí", (0..3).toList(), store.corner, { listOf("Trên phải","Dưới phải","Dưới trái","Trên trái")[it] }) { store.corner = it }
        options("Cỡ chữ", listOf(15,19), store.fontSize, { if (it == 15) "Nhỏ" else "Vừa" }) { store.fontSize = it }
        options("Độ mờ nền", listOf(30,60,90), store.opacity, { "$it%" }) { store.opacity = it }
        switch("Chỉ hiện dưới 10 phút", store.lastTenOnly) { store.lastTenOnly = it }
        section("Nhắc và chặn")
        options("Nhắc trước", listOf(0,3,5,10), store.warningMinutes, { if (it == 0) "Tắt" else minutesText(it) }) { store.warningMinutes = it }
        options("Tự ẩn lời nhắc", listOf(3,5,8,10), store.popupSeconds, { "$it giây" }) { store.popupSeconds = it }
        options("Lời nhắc", Reminders.choices, store.messageIndex,
            { Reminders.messages.getOrNull(it) ?: "Ngẫu nhiên" }) { store.messageIndex = it }
        options("Khi hết giờ", listOf(0,1,2), store.expiry,
            { listOf("Màn hình nghỉ","Về màn hình chính sau 10 giây","Chỉ nhắc nhẹ")[it] }) { store.expiry = it }
    }

    private fun LinearLayout.applications() {
        section("YouTube")
        switch("Chặn YouTube Shorts", store.blockShorts) { store.blockShorts = it }
        item("Trợ năng cho Shorts", if (ShortsService.connected) "Đã kết nối" else "Cần bật để nhận diện trình phát Shorts") {
            host.open(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        switch("Chặn kênh YouTube", store.blockChannels) { store.blockChannels = it }
        item("Truy cập thông báo", if (MediaAccess.connected) "Đã kết nối" else "Cần cho nhận diện kênh. Nhắc Con không xử lý nội dung thông báo.") {
            host.open(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        switch("Nút chặn khi tạm dừng", store.pauseShortcut) { store.pauseShortcut = it }
        item("Kênh đã chặn", "${store.blockedChannels.size} kênh") { show(5) }
        section("Dùng chung hạn mức")
        val list = apps
        if (list == null) {
            text("Đang tìm ứng dụng…", 15, soft, 10)
            worker.execute {
                val data = runCatching { AppCatalog(host.applicationContext).load() }.getOrDefault(emptyList())
                host.runOnUiThread {
                    apps = data
                    if (active && screen == 2) redraw()
                }
            }
        } else {
            if (list.isEmpty()) text("Chưa có ứng dụng phù hợp.", 15, soft, 10)
            list.forEach { app -> switch(app.label, store.enabled(app.pkg)) { store.setEnabled(app.pkg, it) } }
        }
    }

    private fun LinearLayout.security() {
        section("Quy tắc mã 4 số")
        val clock = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        item("Giờ trên máy • $clock", "Chỉnh ngày và giờ") { host.open(Intent(Settings.ACTION_DATE_SETTINGS)) }
        options("Mã bố mẹ", listOf(0,1,2), store.mode, { listOf("Giờ thực tế (HHmm)","Đảo phút và giờ (mmHH)","Cộng thêm phút")[it] }) { store.mode = it }
        if (store.mode == 2) item("Số phút cộng thêm", "${store.offsetMinutes} phút") {
            val n = NumberPicker(host).apply { minValue = 0; maxValue = 1439; value = store.offsetMinutes
                descendantFocusability = android.view.ViewGroup.FOCUS_BLOCK_DESCENDANTS }
            modal = AlertDialog.Builder(host).setTitle("Số phút cộng thêm").setView(n)
                .setPositiveButton("Lưu") { _, _ -> store.offsetMinutes = n.value; redraw() }
                .setNegativeButton("Hủy", null).show()
        }
        options("Ân hạn chuyển phút", listOf(0,10,20), store.graceSeconds, { "$it giây" }) { store.graceSeconds = it }
        options("Khóa bàn phím 30 giây sau", listOf(3,5), store.maxFailures, { "$it lần nhập sai" }) { store.maxFailures = it }
    }
    private fun LinearLayout.system() {
        val day = store.today()
        item("Đặt lại giờ xem hôm nay", "Đã xem " + duration(day.usedMs)) {
            confirm("Đặt lại giờ xem?", "Chỉ đưa thời gian đã xem hôm nay về 0.") { store.resetToday(day.date) }
        }
        item("Quyền ứng dụng", "Thông báo, pin và thông tin ứng dụng") {
            host.open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + host.packageName)))
        }
        item("Hiện trên ứng dụng khác", "Kiểm tra quyền") {
            host.open(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + host.packageName)))
        }
        item("Dữ liệu sử dụng", "Kiểm tra quyền") { host.open(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
        item("Tác giả", "Lê Kim Phi (@lekkmphi)\nNhắc Con • ${BuildConfig.VERSION_NAME} · MIT")
    }
}
