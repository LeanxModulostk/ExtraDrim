package com.lean.extradim

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log
import android.widget.Toast
import java.util.concurrent.TimeUnit

class ExtraDimTile : TileService() {

    private val key = "reduce_bright_colors_activated"
    private val tag = "ExtraDimTile"

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            Log.i(tag, "observer: $key = ${read()}")
            refresh()
        }
    }

    override fun onStartListening() {
        Log.i(tag, "onStartListening, $key = ${read()}")
        contentResolver.registerContentObserver(Settings.Secure.getUriFor(key), false, observer)
        refresh()
    }

    override fun onStopListening() {
        contentResolver.unregisterContentObserver(observer)
    }

    override fun onClick() {
        val before = read()
        val target = if (before == 1) 0 else 1
        val how = setValue(target)
        val after = read()
        Log.i(tag, "onClick: $before -> objetivo $target, via=$how, ahora=$after")
        Toast.makeText(this, "Atenuación: $before→$after ($how)", Toast.LENGTH_SHORT).show()
        refresh()
    }

    private fun read() = Settings.Secure.getInt(contentResolver, key, 0)
    private fun isOn() = read() == 1

    /** Devuelve "app", "root" o "fallo". */
    private fun setValue(v: Int): String {
        try {
            Settings.Secure.putInt(contentResolver, key, v)
            if (read() == v) return "app"
            Log.w(tag, "putInt no cambió el valor")
        } catch (e: SecurityException) {
            Log.w(tag, "Sin WRITE_SECURE_SETTINGS", e)
        }
        return try {
            val cmd = "content insert --uri content://settings/secure " +
                "--bind name:s:$key --bind value:s:$v"
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
            val ok = p.waitFor(3, TimeUnit.SECONDS) && p.exitValue() == 0
            if (ok) "root" else "fallo"
        } catch (e: Exception) {
            Log.w(tag, "Root falló", e)
            "fallo"
        }
    }

    private fun refresh() {
        val tile = qsTile ?: return
        tile.state = if (isOn()) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
