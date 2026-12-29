package com.ytguard.tv

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.view.*
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executors

class SettingsActivity : Activity() {
    private val store by lazy { Store(this) }
    private val access by lazy { Access(this) }
    private val handler = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()
    private val format = SimpleDateFormat("HH:mm", Locale.US)
    private val groups = listOf("Thời gian", "Hiển thị & Chặn", "Ứng dụng", "Bảo mật", "Hệ thống")
    private val icons = listOf(R.drawable.nav_time, R.drawable.nav_display, R.drawable.nav_apps,
        R.drawable.nav_shield, R.drawable.nav_system)
    private val menu = mutableListOf<Button>()
    private lateinit var heading: TextView
    private lateinit var hint: TextView
    private lateinit var scroller: ScrollView
    private lateinit var rows: LinearLayout
    private lateinit var badge: TextView
    private var clockRow: TextView? = null
    private var group = -1
    private var apps: List<AppEntry>? = null
    private var confirmationIndex: Int? = null
    private var enterOnLoad = false

    private val tick = object : Runnable {
        override fun run() {
            val stamp = getString(R.string.tv_clock, format.format(Date())) + if (store.holidayMode() != 0) " · Ngày lễ" else ""
            if (badge.text != stamp) badge.text = stamp
            clockRow?.let { if (it.text != stamp) it.text = stamp }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        if (!BuildConfig.DEBUG) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        if (state != null || !access.ready) { finish(); return }
        val page = Page(this, "")
        badge = page.status
        page.column(.76f).apply {
            label("Cài đặt", 29, -1, bold = true)
            groups.forEachIndexed { index, name ->
                val item = button(name, height = 48) { enter() }
                menu.add(item)
                item.gravity = Gravity.START or Gravity.CENTER_VERTICAL
                item.setPadding(dp(14), 0, dp(10), 0)
                item.setCompoundDrawablesRelativeWithIntrinsicBounds(icons[index], 0, 0, 0)
                item.compoundDrawablePadding = dp(11)
                item.compoundDrawableTintList = getColorStateList(R.color.action_text)
                item.setBackgroundResource(R.drawable.setting_bg)
                item.setOnFocusChangeListener { _, focused ->
                    if (focused && (group != index || confirmationIndex != null)) display(index)
                }
            }
            label("OK  Chọn     •     Back  Quay lại", 13, SOFT, 16)
        }
        page.column(1.85f).apply {
            heading = label("", 25, -1, bold = true)
            hint = label("", 14, MINT, 3)
            scroller = object : ScrollView(context) {
                override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                    // Fit only complete rows so the first and last labels stay readable.
                    val available = MeasureSpec.getSize(heightMeasureSpec)
                    val rowHeight = context.dp(44) + context.dp(6)
                    val height = if (available >= rowHeight) available / rowHeight * rowHeight else available
                    super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY))
                }
            }.apply {
                isFocusable = false
                isVerticalScrollBarEnabled = true
                isSmoothScrollingEnabled = false
            }
            rows = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
            scroller.addView(rows, -1, -2)
            addView(scroller, LinearLayout.LayoutParams(-1, 0, 1f))
            layoutParams.height = LinearLayout.LayoutParams.MATCH_PARENT
            setPadding(dp(16), dp(24), dp(4), dp(10))
        }
        display(0)
        setContentView(page.root)
        menu[0].requestFocus()
        tick.run()
        val catalog = AppCatalog(applicationContext)
        worker.execute {
            val result = runCatching { catalog.load() }.getOrDefault(emptyList())
            handler.post {
                if (!isFinishing && !isDestroyed) {
                    apps = result
                    if (group == 2) {
                        val enter = enterOnLoad
                        display(2)
                        if (enter) enter()
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        handler.removeCallbacksAndMessages(null)
        worker.shutdownNow()
        finish()
    }

    private fun enter() {
        if (group == 2 && apps == null) enterOnLoad = true
        else rows.getChildAt(0)?.requestFocus()
    }

    @Deprecated("TV remote")
    override fun onBackPressed() {
        when {
            confirmationIndex != null -> closeConfirmation()
            rows.hasFocus() -> menu[group].requestFocus()
            else -> finish()
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            val key = event.keyCode
            if (menu.any { it.hasFocus() }) {
                when (key) {
                    KeyEvent.KEYCODE_DPAD_RIGHT -> enter()
                    KeyEvent.KEYCODE_DPAD_DOWN -> menu[(group + 1).coerceAtMost(menu.lastIndex)].requestFocus()
                    KeyEvent.KEYCODE_DPAD_UP -> menu[(group - 1).coerceAtLeast(0)].requestFocus()
                    else -> return super.dispatchKeyEvent(event)
                }
                return true
            }
            if (rows.hasFocus() && (key == KeyEvent.KEYCODE_DPAD_DOWN || key == KeyEvent.KEYCODE_DPAD_UP)) {
                val at = rows.indexOfChild(rows.focusedChild)
                val next = at + if (key == KeyEvent.KEYCODE_DPAD_DOWN) 1 else -1
                rows.getChildAt(next)?.takeIf { it.isFocusable }?.requestFocus()
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun display(index: Int) {
        group = index
        confirmationIndex = null
        enterOnLoad = false
        menu.forEachIndexed { i, b -> b.isSelected = i == group }
        heading.text = groups[index]
        hint.setText(R.string.step_hint)
        clockRow = null
        badge.visibility = if (index == 3) View.INVISIBLE else View.VISIBLE
        rows.removeAllViews()
        scroller.scrollTo(0, 0)
        when (index) {
            0 -> time()
            1 -> appearance()
            2 -> applications()
            3 -> security()
            4 -> system()
        }
    }

    private fun row(name: String, value: String, adjust: ((Int) -> Unit)? = null, click: () -> Unit): View {
        val view = layoutInflater.inflate(R.layout.setting_row, rows, false)
        view.findViewById<TextView>(R.id.key).text = name
        view.findViewById<TextView>(R.id.value).text = value
        view.setOnClickListener { click() }
        view.setOnKeyListener { _, code, e ->
            val dir = when (code) {
                KeyEvent.KEYCODE_DPAD_LEFT -> -1
                KeyEvent.KEYCODE_DPAD_RIGHT -> 1
                else -> return@setOnKeyListener false
            }
            if (e.action == KeyEvent.ACTION_DOWN) {
                if (adjust != null) adjust(dir)
                else if (dir == -1) menu[group].requestFocus()
            }
            true
        }
        rows.addView(view)
        return view
    }

    private fun step(name: String, text: () -> String, change: (Int) -> Unit): () -> Unit {
        lateinit var update: () -> Unit
        val apply: (Int) -> Unit = { dir -> change(dir); update() }
        val value = row(name, "", apply) { apply(1) }.findViewById<TextView>(R.id.value)
        update = { value.text = getString(R.string.selection, text()) }
        update()
        return update
    }

    private fun <T> choice(name: String, values: List<T>, current: () -> T, save: (T) -> Unit,
                           label: (T) -> String) {
        step(name, { label(current()) }) { delta ->
            val i = values.indexOf(current())
            save(values[(i + values.size + delta) % values.size])
        }
    }

    private fun time() {
        choice("Chế độ Ngày lễ", listOf(0,1,2), { store.holidayMode() }, store::setHoliday) { Schedule.modes[it] }
        fun limitRow(name: String, key: String) {
            choice(name, Schedule.limits, { store.limit(key) }, { store.setLimit(key, it) }) {
                if (it == 0) "Tắt · Không giới hạn" else minutesText(it)
            }
        }
        limitRow("Hạn mức Ngày lễ", "schedule.holiday")
        Schedule.days.forEach { day ->
            limitRow(if (day == Calendar.SUNDAY) "Chủ nhật" else "Thứ $day", Schedule.dayKey(day))
        }
        for (type in WindowType.values()) {
            fun current() = store.window(type)
            fun times(name: String, start: Boolean) {
                fun value() = if (start) current().start else current().end
                step("${type.label} · $name", { Schedule.time(value()) }) { d ->
                    val t = (value() + d * 15 + 1440) % 1440
                    store.saveWindow(if (start) current().copy(start = t) else current().copy(end = t))
                }
            }
            step(type.label, { state(current().enabled) }) {
                store.saveWindow(current().copy(enabled = !current().enabled))
            }
            times("Bắt đầu", true)
            times("Kết thúc", false)
            step("${type.label} · Bỏ qua khi Ngày lễ", { state(current().skipHoliday) }) {
                store.saveWindow(current().copy(skipHoliday = !current().skipHoliday))
            }
        }
        choice("Nghỉ mắt sau mỗi", listOf(0,15,30,45,60), { store.sessionMinutes }, { store.sessionMinutes = it }) {
            if (it == 0) "Tắt" else minutesText(it)
        }
        choice("Thời gian nghỉ mắt", listOf(1,3,5,10), { store.restMinutes }, { store.restMinutes = it }) { "$it phút" }
        choice("Nhắc trước", listOf(0,3,5,10), { store.warningMinutes }, { store.warningMinutes = it }) {
            if (it == 0) "Tắt" else "$it phút"
        }
        choice("Tự ẩn lời nhắc", listOf(3,5,8,10), { store.popupSeconds }, { store.popupSeconds = it }) { "$it giây" }
    }

    private fun state(value: Boolean) = if (value) "Bật" else "Tắt"

    private fun appearance() {
        step("Đồng hồ góc", { if (store.showClock) "Bật" else "Tắt" }) { store.showClock = !store.showClock }
        val corners = listOf("Trên phải", "Dưới phải", "Dưới trái", "Trên trái")
        choice("Vị trí", corners.indices.toList(), { store.corner }, { store.corner = it }) { corners[it] }
        choice("Cỡ chữ", listOf(15,19), { store.fontSize }, { store.fontSize = it }) { if (it == 15) "Nhỏ" else "Vừa" }
        choice("Độ mờ nền", listOf(30,60,90), { store.opacity }, { store.opacity = it }) { "$it%" }
        step("Chỉ hiện khi còn dưới 10 phút", { if (store.lastTenOnly) "Bật" else "Tắt" }) {
            store.lastTenOnly = !store.lastTenOnly
        }
        val endings = listOf("Màn hình khóa", "Khóa rồi tự về Home sau 10 giây", "Chỉ nhắc nhẹ")
        choice("Khi hết giờ", endings.indices.toList(), { store.expiry }, { store.expiry = it }) { endings[it] }
        choice("Tự tắt TV sau khi khóa", listOf(0, 30, 60), { store.sleepSeconds }, { store.sleepSeconds = it }) {
            if (it == 0) "Tắt" else "$it giây"
        }
        choice("Lời nhắc", Reminders.choices, { store.messageIndex }, { store.messageIndex = it }) {
            if (it == Reminders.RANDOM) "Ngẫu nhiên" else Reminders.messages[it]
        }
    }

    private fun applications() {
        val list = apps
        if (list == null || list.isEmpty()) {
            hint.text = if (list == null) "Đang đọc danh sách ứng dụng…" else "Không có ứng dụng phù hợp."
            return
        }
        fun count() {
            hint.text = getString(R.string.app_count, list.count { store.enabled(it.pkg) }, list.size)
        }
        count()
        list.forEach { app ->
            val pkg = app.pkg
            fun text() = if (store.enabled(pkg)) "✓   Đang bật" else "○   Tắt"
            lateinit var item: View
            item = row(app.label, text()) {
                store.setEnabled(pkg, !store.enabled(pkg))
                item.findViewById<TextView>(R.id.value).text = text()
                count()
            }
            item.isSelected = store.enabled(pkg)
            item.setOnFocusChangeListener { v, focused -> if (!focused) v.isSelected = store.enabled(pkg) }
        }
    }

    private fun security() {
        hint.setText(R.string.security_hint)
        clockRow = row(badge.text.toString(), "Chỉnh ngày & giờ TV   ›") {
            try {
                startActivity(Intent(Settings.ACTION_DATE_SETTINGS))
            } catch (_: RuntimeException) {
                Toast.makeText(this, "TV không cho mở trực tiếp phần Ngày và giờ.", Toast.LENGTH_LONG).show()
            }
        }.findViewById(R.id.key)
        choice("Ân hạn chuyển phút", listOf(0,10,20), { store.graceSeconds }, { store.graceSeconds = it }) { "$it giây" }
        choice("Tạm khóa khi nhập sai", listOf(3,5), { store.maxFailures }, { store.maxFailures = it }) { "$it lần" }
        val rules = listOf("Giờ thực tế (HHmm)", "Đảo ngược (mmHH)", "Cộng thêm N phút")
        choice("Mã mở khóa", rules.indices.toList(), { store.mode }, { store.mode = it }) { rules[it] }
        step("Số phút cộng thêm (N)", { "${store.offsetMinutes} phút" }) {
            store.offsetMinutes = (store.offsetMinutes + it + 1440) % 1440
        }
    }

    private fun closeConfirmation() {
        val index = confirmationIndex ?: return
        confirmationIndex = null
        menu[4].requestFocus()
        display(4)
        rows.getChildAt(index)?.requestFocus()
    }

    private fun confirm(title: String, detail: String, action: String, onConfirm: () -> Unit) {
        // Move focus before replacing rows so TV does not jump to the first tab.
        val index = rows.indexOfChild(rows.focusedChild).coerceAtLeast(0)
        menu[4].requestFocus()
        confirmationIndex = index
        rows.removeAllViews()
        scroller.scrollTo(0, 0)
        heading.text = title
        hint.text = detail
        row("Hủy", "‹") { closeConfirmation() }.requestFocus()
        row(action, "›") { onConfirm() }
    }

    private fun system() {
        hint.text = if (access.adminAvailable) "Quản lý quyền của ứng dụng." else "TV này không hỗ trợ chống gỡ ứng dụng."
        step("Thao tác nhanh · Ngày lễ", { Schedule.modes[store.holidayMode()] }) {
            store.setHoliday(if (store.holidayMode() == 0) 1 else 0)
        }
        step("Thao tác nhanh · Tạm khóa hôm nay", { state(store.manual) }) {
            store.manual = !store.manual
        }
        row("Đặt lại giờ xem hôm nay", getString(R.string.used_today, duration(store.today().usedMs))) {
            val day = store.today()
            confirm(getString(R.string.reset_title), getString(R.string.reset_hint, duration(day.usedMs)),
                getString(R.string.reset_action)) {
                val done = store.resetToday(day.date)
                closeConfirmation()
                Toast.makeText(this, if (done) R.string.reset_done else R.string.reset_new_date, Toast.LENGTH_SHORT).show()
            }
        }
        row("Quyền hệ thống", "Kiểm tra   ›") {
            startActivity(Intent(this, MainActivity::class.java).putExtra("permissions", true))
        }
        row("Gỡ ứng dụng an toàn", "›") {
            confirm(getString(R.string.remove_title), getString(R.string.remove_hint), "Tiếp tục gỡ") {
                runCatching {
                    if (access.active) access.policy.removeActiveAdmin(access.admin)
                    startActivity(Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName")))
                }.onFailure { Toast.makeText(this, "Hãy thử lại trong Cài đặt TV.", Toast.LENGTH_LONG).show() }
            }
        }
        rows.card {
            label(getString(R.string.author_credit), 16, MINT, bold = true)
            label(getString(R.string.project_credit, BuildConfig.VERSION_NAME), 14, SOFT, 5)
        }
    }
}
