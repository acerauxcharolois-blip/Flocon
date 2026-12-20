package com.flocon.app

import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.*
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var btn: TextView
    private lateinit var bg: GradientDrawable
    private var frozen = false
    private val handler = Handler(Looper.getMainLooper())
    private val autoRelease = Runnable { if (frozen) toggle() }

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
        bg = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(0xFF1E88E5.toInt()) }
        btn = TextView(this).apply {
            text = "❄"; textSize = 28f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); background = bg
        }
        val lp = WindowManager.LayoutParams(150, 150,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START; x = 40; y = 300
        }
        var dx = 0f; var dy = 0f; var sx = 0; var sy = 0; var moved = false
        btn.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { dx = e.rawX; dy = e.rawY; sx = lp.x; sy = lp.y; moved = false }
                MotionEvent.ACTION_MOVE -> {
                    val mx = (e.rawX - dx).toInt(); val my = (e.rawY - dy).toInt()
                    if (Math.abs(mx) > 12 || Math.abs(my) > 12) moved = true
                    if (moved) { lp.x = sx + mx; lp.y = sy + my; wm.updateViewLayout(btn, lp) }
                }
                MotionEvent.ACTION_UP -> if (!moved) toggle()
            }
            true
        }
        wm.addView(btn, lp)
    }

    private fun toggle() {
        frozen = !frozen
        handler.removeCallbacks(autoRelease)
        val i = Intent(this, FreezeVpnService::class.java)
        if (frozen) handler.postDelayed(autoRelease, 3000) else i.action = "STOP"
        startService(i)
        bg.setColor(if (frozen) 0xFFE53935.toInt() else 0xFF1E88E5.toInt())
    }

    override fun onDestroy() {
        handler.removeCallbacks(autoRelease)
        try { wm.removeView(btn) } catch (e: Exception) {}
        super.onDestroy()
    }
}
