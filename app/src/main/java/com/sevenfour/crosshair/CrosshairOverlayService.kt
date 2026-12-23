package com.sevenfour.crosshair

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager

class CrosshairOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var crosshairView: CrosshairView? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotification()
        startForeground(NOTIFICATION_ID, notification())
        getSharedPreferences("crosshair", MODE_PRIVATE).edit().putBoolean("overlay_running", true).apply()
        showOverlay(CrosshairConfig.load(this))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) { stopSelf(); return START_NOT_STICKY }
        if (intent?.action == ACTION_UPDATE) {
            val config = CrosshairConfig.load(this)
            if (crosshairView == null) showOverlay(config) else crosshairView?.update(config)
        }
        return START_STICKY
    }

    private fun showOverlay(config: CrosshairConfig) {
        if (crosshairView != null) return
        val view = CrosshairView(this, config)
        crosshairView = view
        val size = (config.size * 2.8f).toInt().coerceIn(90, 220)
        val params = WindowManager.LayoutParams(
            size, size,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
            x = 0; y = 0
        }
        try { windowManager.addView(view, params) } catch (_: Exception) { crosshairView = null }
    }

    override fun onDestroy() {
        crosshairView?.let { try { windowManager.removeView(it) } catch (_: Exception) {} }
        crosshairView = null
        getSharedPreferences("crosshair", MODE_PRIVATE).edit().putBoolean("overlay_running", false).apply()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Crosshair overlay", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun notification(): Notification {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        val pending = PendingIntent.getActivity(this, 0, launch, PendingIntent.FLAG_UPDATE_CURRENT or
            (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0))
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        return builder.setContentTitle("7i4 Crosshair")
            .setContentText("نقطة التصويب العائمة تعمل")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentIntent(pending).setOngoing(true).build()
    }

    companion object {
        const val ACTION_UPDATE = "com.sevenfour.crosshair.UPDATE"
        const val ACTION_STOP = "com.sevenfour.crosshair.STOP"
        private const val CHANNEL_ID = "crosshair_overlay"
        private const val NOTIFICATION_ID = 714
    }
}
