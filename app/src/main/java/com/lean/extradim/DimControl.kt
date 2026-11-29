package com.lean.extradim

import android.content.Context
import android.provider.Settings
import android.util.Log
import java.util.concurrent.TimeUnit

object DimControl {
    const val KEY = "reduce_bright_colors_activated"
    private const val TAG = "DimControl"

    fun read(ctx: Context): Int = Settings.Secure.getInt(ctx.contentResolver, KEY, 0)

    /** Cambia el ajuste. Devuelve "app", "root" o "fallo". */
    fun set(ctx: Context, v: Int): String {
        try {
            Settings.Secure.putInt(ctx.contentResolver, KEY, v)
            if (read(ctx) == v) return "app"
            Log.w(TAG, "putInt no cambió el valor")
        } catch (e: SecurityException) {
            Log.w(TAG, "Sin WRITE_SECURE_SETTINGS", e)
        }
        return try {
            val cmd = "content insert --uri content://settings/secure " +
                "--bind name:s:$KEY --bind value:s:$v"
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
            val ok = p.waitFor(3, TimeUnit.SECONDS) && p.exitValue() == 0
            if (ok) "root" else "fallo"
        } catch (e: Exception) {
            Log.w(TAG, "Root falló", e)
            "fallo"
        }
    }

    fun toggle(ctx: Context): String {
        val before = read(ctx)
        val how = set(ctx, if (before == 1) 0 else 1)
        Log.i(TAG, "toggle: $before -> ${read(ctx)} via=$how")
        return "$before→${read(ctx)} ($how)"
    }
}
