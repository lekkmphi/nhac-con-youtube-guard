package com.ytguard.tv

import android.app.AlertDialog
import android.app.Dialog
import android.graphics.*
import android.view.*
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

internal class LinkPanel(private val host: SettingsActivity, private val rows: LinearLayout, private val hint: TextView,
                         private val tab: Button) {
    private var toggle: Button? = null
    private var toggleState: Boolean? = null
    private var name: Button? = null
    private var devices: Button? = null
    private var dialog: Dialog? = null
    private var timer: TextView? = null
    private var pairing: LocalHttps? = null
    private var approval: PairRequest? = null
    private var lastStatus = ""

    private fun say(s: String) = Toast.makeText(host, s, Toast.LENGTH_SHORT).show()

    fun close() {
        if (pairing != null) PhoneLink.sessions.cancel()
        pairing = null
        approval = null
        timer = null
        dialog?.dismiss()
        dialog = null
    }

    fun refresh() {
        if (!PhoneLink.ready) {
            close()
            if (rows.hasFocus()) tab.requestFocus()
            rows.removeAllViews()
            toggleState = null
            lastStatus = ""
            hint.setText(R.string.link_restart)
            return
        }
        val on = PhoneLink.enabled
        if (toggleState != on) {
            val focus = rows.hasFocus()
            if (focus) tab.requestFocus()
            rows.removeAllViews()
            toggleState = on
            toggle = rows.button(if (on) "Liên kết điện thoại    •    Bật" else "Liên kết điện thoại    •    Tắt", height = 44) {
                PhoneLink.enabled = !PhoneLink.enabled
                refresh()
            }
            if (focus) toggle?.requestFocus()
            if (on) {
                name = rows.button(host.getString(R.string.link_name, PhoneLink.name), height = 44) {
                    val list = PhoneLink.names
                    dialog = AlertDialog.Builder(host).setTitle("Tên thiết bị").setSingleChoiceItems(
                        list.toTypedArray(), list.indexOf(PhoneLink.name)) { d, index ->
                        PhoneLink.name = list[index]
                        name?.text = host.getString(R.string.link_name, PhoneLink.name)
                        d.dismiss()
                    }.show()
                }
                rows.button("Thêm điện thoại mới", height = 44) { pair() }
                devices = rows.button("", height = 44) { manage() }
                rows.button("Ngắt tất cả liên kết", height = 44) { revoke(null) }
                rows.button("Kiểm tra chứng chỉ HTTPS", height = 44) {
                    val server = PhoneLink.running ?: return@button say(PhoneLink.status)
                    dialog = AlertDialog.Builder(host).setTitle("Dấu vân tay SHA-256")
                        .setMessage(server.fingerprint.chunked(4).chunked(4).joinToString("\n") { it.joinToString("  ") } +
                            "\n\nĐối chiếu với chứng chỉ trên điện thoại. Nếu khác, hãy dừng kết nối.")
                        .setNegativeButton("Đóng", null).show()
                }
            } else {
                rows.label("Bật để bố mẹ quản lý thời gian từ Safari hoặc Chrome trên cùng mạng Wi-Fi. Chỉ dùng trên mạng gia đình tin cậy.", 16, SOFT, 20)
                rows.label("Khi tắt, TV ngừng nhận lệnh. Các điện thoại đã liên kết được giữ lại.", 15, MINT, 14)
            }
        }
        val server = PhoneLink.running
        val status = if (!on) "Quản lý trên TV" else server?.let { "Đang hoạt động   •   ${it.lan.url}" } ?: PhoneLink.status
        if (status != lastStatus) { lastStatus = status; hint.text = status }
        if (!on) return
        val s = PhoneLink.sessions
        val count = "Thiết bị đã liên kết   ·   ${s.list().size} / ${LinkSessions.MAX}"
        if (devices?.text != count) devices?.text = count
        if (pairing == null) return
        if (pairing !== server || s.left == 0L) {
            close()
            say(if (s.locked > 0) "Nhập sai 5 lần. Thử lại sau ${s.locked} giây." else "Phiên ghép nối đã kết thúc.")
            return
        }
        timer?.text = host.resources.getQuantityString(R.plurals.link_timer, s.left.toInt(), s.left)
        val request = s.pending
        if (request != null && approval == null) {
            approval = request
            approve(request)
        }
    }

    private fun pair() {
        val server = PhoneLink.running ?: return say(PhoneLink.status)
        val s = PhoneLink.sessions
        if (!s.begin()) return say(if (s.locked > 0) "Thử lại sau ${s.locked} giây." else "Hãy ngắt một thiết bị trước khi thêm máy mới.")
        pairing = server
        approval = null
        val d = Dialog(host, android.R.style.Theme_Material_NoActionBar_Fullscreen)
        if (!BuildConfig.DEBUG) d.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        d.setOnDismissListener {
            if (dialog === d) {
                s.cancel()
                timer = null
                pairing = null
                approval = null
                dialog = null
            }
        }
        dialog = d
        val page = Page(host, PhoneLink.name)
        page.column(1.4f).apply {
            title("Thêm điện thoại")
            label("1. Dùng cùng Wi-Fi. Quét mã QR hoặc mở", 16, SOFT, 12)
            label(server.lan.url, 19, MINT, 5, true)
            label("2. Đối chiếu chứng chỉ HTTPS trước khi nhập mã.", 16, SOFT, 13)
            label("SHA-256   " + server.fingerprint.chunked(4).chunked(8).joinToString("\n") { it.joinToString(" ") },
                13, MINT, 5).typeface = Typeface.MONOSPACE
            label("3. Nhập mã 6 số trên điện thoại rồi xác nhận tại TV.", 16, SOFT, 14)
            label(s.code.orEmpty().chunked(3).joinToString("  "), 40, GOLD, 6, true)
            timer = label("", 16, MINT, 2)
            button("Hủy", true, 42) { d.dismiss() }
            button("Tạo mã mới", height = 42) {
                if (s.pending == null) {
                    close()
                    if (!host.isFinishing) pair()
                }
            }
        }
        val matrix = ConnectQr.matrix(server.lan.url)
        page.column().apply {
            val qr = object : View(host) {
                val ink = Paint().apply { color = Color.BLACK }
                override fun onDraw(canvas: Canvas) {
                    val unit = minOf(width, height) / 33
                    val x = (width - unit * 25) / 2f
                    val y = (height - unit * 25) / 2f
                    canvas.drawColor(Color.WHITE)
                    matrix.forEachIndexed { j, row ->
                        row.forEachIndexed { i, dark ->
                            if (dark) canvas.drawRect(x+i*unit, y+j*unit, x+(i+1)*unit, y+(j+1)*unit, ink)
                        }
                    }
                }
            }
            addView(qr, LinearLayout.LayoutParams(host.dp(266), host.dp(266)).apply { gravity = Gravity.CENTER_HORIZONTAL })
        }
        d.setContentView(page.root)
        d.show()
        refresh()
    }

    private fun approve(request: PairRequest) {
        val d = dialog ?: return
        val page = Page(host, PhoneLink.name)
        page.column().apply {
            title("Cho phép liên kết?")
            label(request.device.name, 21, MINT, 14, true)
            label("Chỉ đồng ý nếu điện thoại của bố mẹ đang hiện cùng số đối chiếu.", 17, SOFT, 12)
            label(request.check, 42, GOLD, 12, true)
            timer = label("", 15, MINT, 6)
        }
        page.column().apply {
            button("Từ chối", true) { d.dismiss() }
            button("Cho phép") {
                val ok = pairing === PhoneLink.running && PhoneLink.sessions.approve(request)
                d.dismiss()
                say(if (ok) "Đã liên kết điện thoại." else "Hãy ghép nối lại.")
            }
        }
        d.setContentView(page.root)
    }

    private fun manage() {
        val list = PhoneLink.sessions.list()
        if (list.isEmpty()) return say("Chưa có điện thoại nào được liên kết.")
        val labels = list.mapIndexed { i, p ->
            val state = when {
                p.seen == 0L -> "Chưa kết nối lại"
                System.currentTimeMillis() - p.seen < 16000L -> "Đang kết nối"
                else -> SimpleDateFormat("HH:mm dd/MM", Locale.US).format(Date(p.seen))
            }
            "${i+1}. ${p.name}  ·  $state"
        }
        dialog = AlertDialog.Builder(host).setTitle("Chọn thiết bị để thu hồi quyền")
            .setItems(labels.toTypedArray()) { _, i -> revoke(list[i]) }
            .setNegativeButton("Đóng", null).show()
    }

    private fun revoke(parent: ParentDevice?) {
        dialog = AlertDialog.Builder(host).setTitle(if (parent == null) "Ngắt tất cả liên kết?" else "Thu hồi quyền của ${parent.name}?")
            .setMessage("Điện thoại phải ghép nối lại để tiếp tục quản lý.")
            .setNegativeButton("Hủy", null).setPositiveButton("Ngắt liên kết") { _, _ ->
                PhoneLink.sessions.revoke(parent?.id)
                refresh()
            }.show()
    }
}
