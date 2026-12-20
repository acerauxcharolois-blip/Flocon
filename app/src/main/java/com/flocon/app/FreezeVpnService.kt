package com.flocon.app

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor

class FreezeVpnService : VpnService() {
    @Volatile private var run = false
    private var t: Thread? = null

    override fun onStartCommand(i: Intent?, f: Int, s: Int): Int {
        if (i?.action == "STOP") { halt(); stopSelf(); return START_NOT_STICKY }
        if (!run) {
            run = true
            t = Thread { loop() }.also { it.start() }
        }
        return START_NOT_STICKY
    }

    private fun loop() {
        while (run) {
            var p: ParcelFileDescriptor? = null
            try {
                p = Builder().setSession("Flocon")
                    .addAddress("10.1.0.2", 32).addRoute("0.0.0.0", 0)
                    .addAddress("fd00::2", 128).addRoute("::", 0)
                    .establish()
                Thread.sleep(1200)
            } catch (e: Exception) {
            } finally {
                p?.close()
            }
            if (!run) break
            try { Thread.sleep(500) } catch (e: Exception) {}
        }
    }

    private fun halt() { run = false; t?.interrupt() }

    override fun onDestroy() { halt(); super.onDestroy() }
}
