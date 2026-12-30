package com.ytguard.mobile

import android.app.*
import android.app.usage.*
import android.content.*
import android.content.pm.ServiceInfo
import android.os.*
import android.provider.Settings
import android.util.Log
import java.util.Calendar
import kotlin.math.abs

object Access {
    @Suppress("DEPRECATION")
    fun usage(ctx: Context) = runCatching {
        ctx.getSystemService(AppOpsManager::class.java).checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName) == AppOpsManager.MODE_ALLOWED
    }.getOrDefault(false)
    fun ready(ctx: Context) = Settings.canDrawOverlays(ctx) && usage(ctx)
}

class StartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) GuardService.start(context)
    }
}

class GuardService : Service() {
    companion object {
        var running = false
            private set
        fun start(ctx: Context) {
            if (running || !Access.ready(ctx)) return
            try {
                val intent = Intent(ctx, GuardService::class.java)
                if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(intent) else ctx.startService(intent)
            } catch (_: RuntimeException) { Log.w(TAG, "Hệ thống hạn chế chạy nền") }
        }
    }

    private val handler = Handler(Looper.getMainLooper())
    private val store by lazy { Store(this) }
    private val views by lazy { GuardViews(this, store) }
    private val catalog by lazy { AppCatalog(this) }
    private val watch = WatchInterval()
    private var last = 0L
    private var stamp = 0L
    private var current: String? = null
    private var selected: String? = null
    private var safe = false
    private var lastWarning: String? = null
    private var lastSoft: String? = null
    private val events by lazy { getSystemService(UsageStatsManager::class.java) }

    override fun onBind(intent: Intent?) = null
    override fun onStartCommand(intent: Intent?, flags: Int, id: Int) = START_STICKY

    @Suppress("DEPRECATION")
    override fun onCreate() {
        super.onCreate()
        try {
            val builder = if (Build.VERSION.SDK_INT >= 26) {
                getSystemService(NotificationManager::class.java).createNotificationChannel(
                    NotificationChannel("guard", "Theo dõi thời gian", NotificationManager.IMPORTANCE_LOW))
                Notification.Builder(this, "guard")
            } else Notification.Builder(this)
            val message = builder.setSmallIcon(R.drawable.notification).setContentTitle("Nhắc Con")
                .setContentText("Đang theo dõi thời gian của ứng dụng đã chọn").setOngoing(true)
                .setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE)).build()
            if (Build.VERSION.SDK_INT >= 34) startForeground(1, message, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            else startForeground(1, message)
            running = true
            handler.post(ticker)
        } catch (_: RuntimeException) {
            Log.w(TAG, "Không khởi động được theo dõi")
            stopSelf()
        }
    }

    private val ticker = object : Runnable {
        override fun run() {
            if (!Access.ready(this@GuardService)) { stopSelf(); return }
            try { poll() } catch (e: RuntimeException) {
                Log.w(TAG, "Theo dõi tạm dừng: ${e.javaClass.simpleName}")
                stopCounting()
            }
            handler.postDelayed(this, 850L)
        }
    }

    private fun stopCounting() {
        watch.sample(0, null)
        views.clear()
    }

    @Suppress("DEPRECATION")
    private fun poll() {
        if (!getSystemService(PowerManager::class.java).isInteractive ||
            getSystemService(KeyguardManager::class.java).isKeyguardLocked) {
            stopCounting()
            return
        }
        val now = Calendar.getInstance()
        val ms = now.timeInMillis
        val elapsed = SystemClock.elapsedRealtime()
        val fresh = last == 0L || abs(ms - last - (elapsed - stamp)) > 5000L
        if (fresh) { current = null; watch.sample(elapsed, null) }
        val stream = events.queryEvents(if (fresh) ms - 86400000 else last - 4000, ms + 1) ?: return stopCounting()
        val event = UsageEvents.Event()
        while (stream.hasNextEvent()) {
            stream.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> current = event.packageName
                UsageEvents.Event.MOVE_TO_BACKGROUND -> if (event.packageName == current) current = null
            }
        }
        last = ms
        stamp = elapsed
        val pkg = current
        if (pkg == null) return stopCounting()
        val enabled = store.enabled(pkg)
        if (selected != pkg || (safe && !enabled)) {
            views.clear()
            selected = pkg
            safe = enabled && catalog.safeToManage(pkg)
        }
        if (!safe || !enabled) {
            watch.sample(elapsed, null)
            views.channel(pkg == ShortsSignals.YOUTUBE)
            return
        }
        var day = store.today(now)
        var rule = store.reason(now, day)
        val delta = watch.sample(elapsed, pkg.takeIf { rule == null })
        if (delta > 0) {
            val before = day.remainingMs
            store.addUsage(if (day.free || store.expiry == Store.SOFT_ONLY) delta else minOf(delta, before), now)
            day = store.today(now)
            rule = store.reason(now, day)
            if (!day.free && GuardLogic.warning(before, day.remainingMs, store.warningMinutes) &&
                lastWarning != day.date) {
                views.warn(store.nextReminder(ReminderPlace.POPUP) + "\nCòn ${store.warningMinutes} phút")
                lastWarning = day.date
            }
        }
        if (rule != null) {
            views.lock(pkg, rule)
            return
        }
        views.unlock()
        if (day.expired && lastSoft != day.date) {
            views.warn("Hôm nay con đã xem đủ giờ rồi!")
            lastSoft = day.date
        }
        val visible = store.showClock && !day.free && GuardLogic.clockVisible(day.remainingMs, store.lastTenOnly)
        views.clock(if (visible) duration(day.remainingMs) else null)
        views.channel(pkg == ShortsSignals.YOUTUBE)
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        views.clear()
    }
    override fun onDestroy() {
        running = false
        handler.removeCallbacksAndMessages(null)
        views.clear()
        super.onDestroy()
    }
}
