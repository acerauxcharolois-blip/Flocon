package com.flocon.app

import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.*
import android.widget.ImageView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var btn: ImageView
    private var frozen = false

    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("flocon", "Flocon", NotificationManager.IMPORTANCE_MIN))
        startForeground(1, Notification.Builder(this, "flocon")
            .setSmallIcon(android.R.drawable.ic_lock_idle_low_battery)
            .setContentTitle("Flocon actif").build())

        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val size = (44 * resources.displayMetrics.density).toInt()
        btn = ImageView(this).apply {
            setImageResource(R.drawable.ic_flocon)
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.BLACK)
            }
        }
        val lp = WindowManager.LayoutParams(size, size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START; x = 40; y = 300
        }
        var dx = 0f; var dy = 0f; var sx = 0; var sy = 0; var moved = false
        btn.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    dx = e.rawX; dy = e.rawY; sx = lp.x; sy = lp.y; moved = false
                    freeze(true)
                }
                MotionEvent.ACTION_MOVE -> {
                    val mx = (e.rawX - dx).toInt(); val my = (e.rawY - dy).toInt()
                    if (!moved && (Math.abs(mx) > 24 || Math.abs(my) > 24)) {
                        moved = true
                        freeze(false)
                    }
                    if (moved) { lp.x = sx + mx; lp.y = sy + my; wm.updateViewLayout(btn, lp) }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> freeze(false)
            }
            true
        }
        wm.addView(btn, lp)
    }

    private fun freeze(on: Boolean) {
        if (on == frozen) return
        frozen = on
        val i = Intent(this, FreezeVpnService::class.java)
        if (!on) i.action = "STOP"
        startService(i)
        btn.setColorFilter(if (on) 0xFF4FC3F7.toInt() else Color.WHITE)
    }

    override fun onDestroy() {
        freeze(false)
        try { wm.removeView(btn) } catch (e: Exception) {}
        super.onDestroy()
    }
}
