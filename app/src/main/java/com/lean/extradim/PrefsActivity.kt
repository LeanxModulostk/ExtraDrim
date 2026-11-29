package com.lean.extradim

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import java.util.concurrent.TimeUnit

/**
 * Se lanza al mantener pulsado el mosaico (ACTION_QS_TILE_PREFERENCES).
 * Abre los ajustes de Atenuación extra y se cierra sin mostrar nada.
 */
class PrefsActivity : Activity() {

    private val action = "android.settings.REDUCE_BRIGHT_COLORS_SETTINGS"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!openWithRoot()) openDirect()
        finish()
    }

    // NEW_TASK | CLEAR_TASK (0x10008000): evita que una instancia vieja de Ajustes bloquee la apertura
    private fun openWithRoot(): Boolean = try {
        val p = Runtime.getRuntime().exec(
            arrayOf("su", "-c", "am start -f 0x10008000 -a $action")
        )
        p.waitFor(3, TimeUnit.SECONDS) && p.exitValue() == 0
    } catch (e: Exception) {
        Log.w("PrefsActivity", "Root falló", e)
        false
    }

    private fun openDirect() {
        try {
            startActivity(
                Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        } catch (e: Exception) {
            Log.w("PrefsActivity", "Apertura directa falló", e)
        }
    }
}
