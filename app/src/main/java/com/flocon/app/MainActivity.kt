package com.flocon.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.net.VpnService
import android.os.Bundle
import android.provider.Settings

class MainActivity : Activity() {
    private var asked = false

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        step()
    }

    override fun onResume() {
        super.onResume()
        if (asked) { asked = false; step() }
    }

    private fun step() {
        if (!Settings.canDrawOverlays(this)) {
            asked = true
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")))
            return
        }
        val i = VpnService.prepare(this)
        if (i != null) { startActivityForResult(i, 1); return }
        startForegroundService(Intent(this, OverlayService::class.java))
        finish()
    }

    override fun onActivityResult(r: Int, c: Int, d: Intent?) {
        super.onActivityResult(r, c, d)
        if (c == RESULT_OK) step() else finish()
    }
}
