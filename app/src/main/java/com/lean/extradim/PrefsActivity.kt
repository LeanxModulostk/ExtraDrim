package com.lean.extradim

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * Se lanza al mantener pulsado el mosaico (ACTION_QS_TILE_PREFERENCES).
 * Abre los ajustes de Atenuación extra y se cierra sin mostrar nada.
 */
class PrefsActivity : Activity() {

    private val action = "android.settings.REDUCE_BRIGHT_COLORS_SETTINGS"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            // Respaldo con root
            try {
                Runtime.getRuntime().exec(arrayOf("su", "-c", "am start -a $action"))
            } catch (_: Exception) { }
        }
        finish()
    }
}
