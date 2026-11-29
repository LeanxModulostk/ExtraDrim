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

    // Mantiene el mosaico sincronizado si el ajuste cambia desde otro sitio
    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = refresh()
    }

    override fun onStartListening() {
        contentResolver.registerContentObserver(Settings.Secure.getUriFor(key), false, observer)
        refresh()
    }

    override fun onStopListening() {
        contentResolver.unregisterContentObserver(observer)
    }

    override fun onClick() {
        val target = if (isOn()) 0 else 1
        if (!setValue(target)) {
            Toast.makeText(this, R.string.no_permission, Toast.LENGTH_LONG).show()
        }
        refresh()
    }

    private fun isOn() = Settings.Secure.getInt(contentResolver, key, 0) == 1

    /** Primero con WRITE_SECURE_SETTINGS; si falla o no se aplica, con root. */
    private fun setValue(v: Int): Boolean {
        try {
            Settings.Secure.putInt(contentResolver, key, v)
            if (Settings.Secure.getInt(contentResolver, key, -1) == v) return true
        } catch (e: SecurityException) {
            Log.w(tag, "Sin WRITE_SECURE_SETTINGS, probando root", e)
        }
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "settings put secure $key $v"))
            p.waitFor(3, TimeUnit.SECONDS) && p.exitValue() == 0
        } catch (e: Exception) {
            Log.w(tag, "Root falló", e)
            false
        }
    }

    private fun refresh() {
        val tile = qsTile ?: return
        tile.state = if (isOn()) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
