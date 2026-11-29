package com.lean.extradim

import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.util.Log

/** Lee y escribe reduce_bright_colors_activated. Sin root: solo WRITE_SECURE_SETTINGS. */
object ExtraDim {
    private const val TAG = "ExtraDim"
    const val KEY = "reduce_bright_colors_activated"
    const val PERMISSION = "android.permission.WRITE_SECURE_SETTINGS"
    const val GRANT_COMMAND = "pm grant com.lean.extradim $PERMISSION"
    private const val PREFS = "extradim"

    fun hasPermission(ctx: Context): Boolean =
        ctx.checkSelfPermission(PERMISSION) == PackageManager.PERMISSION_GRANTED

    fun isActive(ctx: Context): Boolean {
        val v = try {
            Settings.Secure.getInt(ctx.contentResolver, KEY, 0)
        } catch (e: SecurityException) {
            // Si el sistema bloquea la lectura, uso el último valor conocido
            Log.w(TAG, "Lectura bloqueada, uso el último valor conocido", e)
            cached(ctx)
        }
        cache(ctx, v)
        return v == 1
    }

    fun setActive(ctx: Context, on: Boolean): Boolean {
        val v = if (on) 1 else 0
        return try {
            val ok = Settings.Secure.putInt(ctx.contentResolver, KEY, v)
            if (ok) cache(ctx, v)
            Log.d(TAG, "setActive($on) ok=$ok")
            ok
        } catch (e: SecurityException) {
            Log.e(TAG, "Falta el permiso WRITE_SECURE_SETTINGS", e)
            false
        }
    }

    private fun cached(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("v", 0)

    private fun cache(ctx: Context, v: Int) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("v", v).apply()
}
