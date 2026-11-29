package com.lean.extradim

import android.app.Activity
import android.content.Intent
import android.os.Bundle

class PrefsTrampoline : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val action = "android.settings.REDUCE_BRIGHT_COLORS_SETTINGS"
        try {
            startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            try {
                Runtime.getRuntime().exec(arrayOf("su", "-c", "am start -a $action"))
            } catch (_: Exception) {
            }
        }
        finish()
    }
}
