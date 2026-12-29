package com.ytguard.tv

import android.Manifest
import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.Intent
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.view.*
import android.widget.*

class MainActivity : Activity() {
    companion object {
        fun openSettings(c: android.content.Context) {
            val i = Intent(c, SettingsActivity::class.java)
            if (c !is Activity) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { c.startActivity(i) }.onFailure {
                Toast.makeText(c, "Hãy mở Cài đặt trong ứng dụng.", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private var pin: PinPad? = null
    private val access by lazy { Access(this) }
    private val store by lazy { Store(this) }
    private var reviewingPermissions = false

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        if (!LockActivity.visible) PauseAudio.restore(this)
        pin = null
        if (intent.getBooleanExtra("permissions", false)) {
            intent.removeExtra("permissions")
            reviewingPermissions = true
        }
        if (!reviewingPermissions && access.ready && access.finished) dashboard() else setup()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (pin?.onKey(event) == true) return true
        return super.dispatchKeyEvent(event)
    }

    @Deprecated("TV remote")
    override fun onBackPressed() {
        if (pin != null || (reviewingPermissions && access.ready)) {
            pin = null
            dashboard()
        } else finish()
    }

    private fun setup() {
        val page = Page(this, "Thiết lập ban đầu")
        val hint = page.column().run {
            label("BẮT ĐẦU", 15, MINT, bold = true)
            title("Cấp quyền cho TV")
            label("Hai quyền đầu giúp nhận biết ứng dụng đang mở và hiện màn hình nghỉ khi hết giờ.", top = 12)
            label(if (access.adminAvailable) "Quản trị viên giúp hạn chế việc gỡ ứng dụng." else
                "TV này không hỗ trợ quản trị viên thiết bị. Không thể chặn gỡ ứng dụng.", 15, GOLD, 20)
        }
        fun open(vararg intents: Intent) {
            for (intent in intents) {
                if (runCatching { startActivity(intent) }.isSuccess) return
            }
            hint.setText(R.string.hidden_permission)
        }
        val data = Uri.parse("package:$packageName")
        val need = when {
            !access.overlay -> 0
            !access.usage -> 1
            !access.notifyOk -> 2
            access.adminAvailable && !access.active -> 3
            else -> 4
        }
        page.column(1.12f).apply {
            fun row(i: Int, name: String, ok: Boolean, action: () -> Unit) {
                button(name + if (ok) "    ✓" else "    ›", i == need) {
                    if (!ok) action() else setup()
                }
            }
            row(0, "Hiện trên ứng dụng khác", access.overlay) {
                open(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, data), Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
            }
            row(1, "Truy cập dữ liệu sử dụng", access.usage) {
                open(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, data), Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }
            if (Build.VERSION.SDK_INT >= 33) row(2, "Cho phép thông báo", access.notifyOk) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            }
            if (access.adminAvailable) row(3, "Quản trị viên thiết bị", access.active) {
                open(Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                    .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, access.admin)
                    .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                        "Cho phép khóa màn hình khi hết đếm ngược và hạn chế việc gỡ ứng dụng."))
            }
            button(if (access.ready) "Hoàn tất" else "Kiểm tra lại quyền", need == 4) {
                if (access.ready) {
                    access.finished = true
                    dashboard()
                } else setup()
            }
        }
        setContentView(page.root)
    }

    private fun dashboard() {
        reviewingPermissions = false
        val started = GuardService.start(this)
        val view = Dashboard(this, store, started, settings = {
            pin = PinPad(this, store) { openSettings(this) }
            setContentView(pin!!.page.root)
        }, home = {
            startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
        })
        setContentView(view.page.root)
    }
}
