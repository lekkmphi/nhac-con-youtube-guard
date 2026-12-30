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
    private enum class Screen(val title: String, val icon: Int = 0, val description: String = "") {
        HOME("Cài đặt bố mẹ"),
        TIME("Thời gian", R.drawable.nav_time, "Lịch tuần, ngày lễ, nghỉ mắt"),
        EXTRA("Xin thêm giờ", R.drawable.ic_extra_time, "Gia hạn hoặc cho xem tự do hôm nay"),
        DISPLAY("Hiển thị và chặn", R.drawable.nav_display, "Đồng hồ, lời nhắc, hết giờ"),
        APPS("Ứng dụng", R.drawable.nav_apps, "YouTube, Shorts, kênh và ứng dụng"),
        SECURITY("Bảo mật", R.drawable.nav_shield, "Mã mở khóa và giờ máy"),
        SYSTEM("Hệ thống", R.drawable.nav_system, "Quyền, đặt lại và thông tin"),
        CHANNELS("Kênh đã chặn")
    }
    private val worker = Executors.newSingleThreadExecutor()
    private var screen = Screen.HOME
    private var grantStatus: TextView? = null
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
        if (screen == Screen.HOME) return false
        show(if (screen == Screen.CHANNELS) Screen.APPS else Screen.HOME)
        return true
    }
    private fun redraw() = show(screen, page.root.scrollY)

    fun show() = show(Screen.HOME)

    private fun show(next: Screen, offset: Int = 0) {
        if (!active) return
        screen = next
        grantStatus = null
        page = Sheet(host)
        val parent = page.main
        val wide = page.wide && next.icon != 0
        parent.text(next.title, 27, -1, 8, true)
        parent.button(if (next == Screen.HOME) "‹   Trang chính" else "‹   Quay lại") { if (!back()) exit() }
        val layout = parent.box(9, row = wide)
        layout.gravity = android.view.Gravity.TOP
        if (next == Screen.HOME || wide) {
            val menu = if (wide) layout.box(weight = 1f) else layout
            for (tab in Screen.values()) if (tab.icon != 0) {
                menu.item(tab.title, if (wide) "" else tab.description, tab.icon, selected = tab == next) { show(tab) }
            }
            if (wide) layout.gap(22)
        }
        val body = if (wide) layout.box(weight = 1.8f) else layout
        when (next) {
            Screen.HOME -> with(body) {
                section("Hôm nay")
                switch("Tạm khóa các ứng dụng", store.manual) { store.manual = it }
            }
            Screen.TIME -> body.schedule()
            Screen.EXTRA -> body.extraTime()
            Screen.DISPLAY -> body.appearance()
            Screen.APPS -> body.applications()
            Screen.SECURITY -> body.security()
            Screen.SYSTEM -> body.system()
            Screen.CHANNELS -> with(body) {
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
    fun refresh() {
        val status = grantStatus ?: return
        val day = store.today()
        val message = when {
            day.limit == 0 -> "Lịch hôm nay không giới hạn giờ xem."
            day.free -> "Đã cho xem tự do đến hết hôm nay."
            else -> "Còn ${duration(day.remainingMs)}  •  Đã cộng ${day.bonusMinutes} phút"
        }
        if (status.text != message) status.text = message
    }

    private fun LinearLayout.extraTime() {
        grantStatus = text("", 17, mint, 12, true, true)
        refresh()
        val amounts = if (page.compact && page.width >= 620) box(row = true) else this
        for (option in ViewingGrant.values()) {
            val target = if (option.minutes == null) this else amounts
            if (target !== this && target.childCount > 0) target.gap(8)
            target.button(option.label, if (option.minutes == null) gold else tile) {
                val changed = store.grant(option)
                refresh()
                val message = when {
                    !changed -> "Hôm nay đã không giới hạn giờ xem."
                    option.minutes == null -> "Đã cho xem tự do hôm nay."
                    else -> "Đã cộng ${option.minutes} phút cho hôm nay."
                }
                Toast.makeText(host, message, Toast.LENGTH_SHORT).show()
            }
        }
        text("Chỉ áp dụng hôm nay. Giờ cấm, tạm khóa và nghỉ mắt vẫn có hiệu lực.", 15, soft, 16)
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
        item("Kênh đã chặn", "${store.blockedChannels.size} kênh") { show(Screen.CHANNELS) }
        section("Dùng chung hạn mức")
        val list = apps
        if (list == null) {
            text("Đang tìm ứng dụng…", 15, soft, 10)
            worker.execute {
                val data = runCatching { AppCatalog(host.applicationContext).load() }.getOrDefault(emptyList())
                host.runOnUiThread {
                    apps = data
                    if (active && screen == Screen.APPS) redraw()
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
        item("Đặt lại giờ xem hôm nay", "Đã xem " + duration(store.today().usedMs)) {
            val day = store.today()
            val limit = if (day.limit == 0) "không giới hạn" else minutesText(day.limit)
            confirm("Đặt lại giờ xem hôm nay?",
                "Xóa giờ đã xem, giờ cộng thêm và quyền xem tự do hôm nay. Hạn mức theo lịch là $limit.") {
                val done = store.resetToday(day.date)
                Toast.makeText(host, if (done) "Đã đặt lại giờ xem hôm nay theo lịch."
                    else "Đã sang ngày mới. Số giờ xem được giữ nguyên.", Toast.LENGTH_SHORT).show()
            }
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
