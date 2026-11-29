package com.lean.extradim

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import java.util.concurrent.TimeUnit

class PrefsActivity : Activity() {

    private val tag = "PrefsActivity"
    private val action = "android.settings.REDUCE_BRIGHT_COLORS_SETTINGS"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i(tag, "onCreate")
        if (!openWithRoot()) openDirect()
        finish()
    }

    private fun openWithRoot(): Boolean = try {
        val p = Runtime.getRuntime().exec(
            arrayOf("su", "-c", "am start -f 0x10008000 -a $action")
        )
        val done = p.waitFor(3, TimeUnit.SECONDS)
        val code = if (done) p.exitValue() else -1
        Log.i(tag, "root am start: terminó=$done código=$code")
        done && code == 0
    } catch (e: Exception) {
        Log.w(tag, "Root falló", e)
        false
    }

    private fun openDirect() {
        try {
            startActivity(
                Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            Log.i(tag, "apertura directa OK")
        } catch (e: Exception) {
            Log.w(tag, "Apertura directa falló", e)
        }
    }
}
