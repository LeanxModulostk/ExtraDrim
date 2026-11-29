package com.lean.extradim

import android.content.Context
import android.provider.Settings
import android.util.Log

/** Lee y escribe reduce_bright_colors_activated sin crashear. */
object ExtraDim {
    private const val TAG = "ExtraDim"
    const val KEY = "reduce_bright_colors_activated"
    private const val PREFS = "extradim"

    fun isActive(ctx: Context): Boolean {
        val v = try {
            Settings.Secure.getInt(ctx.contentResolver, KEY, 0)
        } catch (e: SecurityException) {
            // Android 12+: las claves @hide no son legibles para apps normales
            Log.w(TAG, "Lectura bloqueada, uso su", e)
            su("settings get secure $KEY")?.toIntOrNull() ?: cached(ctx)
        }
        cache(ctx, v)
        return v == 1
    }

    fun setActive(ctx: Context, on: Boolean): Boolean {
        val v = if (on) 1 else 0
        val ok = try {
            Settings.Secure.putInt(ctx.contentResolver, KEY, v)
        } catch (e: SecurityException) {
            Log.w(TAG, "Sin WRITE_SECURE_SETTINGS, uso su", e)
            su("settings put secure $KEY $v") != null
        }
        Log.d(TAG, "setActive($on) ok=$ok")
        if (ok) cache(ctx, v)
        return ok
    }

    private fun su(cmd: String): String? = try {
        val p = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
        val out = p.inputStream.bufferedReader().readText().trim()
        p.waitFor()
        out
    } catch (e: Exception) {
        Log.e(TAG, "su falló", e)
        null
    }

    private fun cached(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("v", 0)

    private fun cache(ctx: Context, v: Int) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("v", v).apply()
}
