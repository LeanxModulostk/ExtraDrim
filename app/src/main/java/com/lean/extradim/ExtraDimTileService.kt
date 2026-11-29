package com.lean.extradim

import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log

class ExtraDimTileService : TileService() {

    private val tag = "ExtraDim"
    private val keyActive = "reduce_bright_colors_activated"

    override fun onTileAdded() { Log.d(tag, "onTileAdded"); refresh() }
    override fun onStartListening() { Log.d(tag, "onStartListening"); refresh() }

    override fun onClick() {
        val target = !isActive()
        Log.d(tag, "onClick -> $target")
        setActive(target)
        refresh()
    }

    private fun isActive(): Boolean =
        Settings.Secure.getInt(contentResolver, keyActive, 0) == 1

    private fun setActive(on: Boolean) {
        val v = if (on) 1 else 0
        try {
            val ok = Settings.Secure.putInt(contentResolver, keyActive, v)
            Log.d(tag, "putInt ok=$ok")
        } catch (e: SecurityException) {
            Log.e(tag, "Sin WRITE_SECURE_SETTINGS, uso su", e)
            try {
                val rc = Runtime.getRuntime()
                    .exec(arrayOf("su", "-c", "settings put secure $keyActive $v"))
                    .waitFor()
                Log.d(tag, "su rc=$rc")
            } catch (e2: Exception) {
                Log.e(tag, "su falló", e2)
            }
        }
    }

    private fun refresh() {
        val tile = qsTile ?: return
        tile.state = if (isActive()) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_label)
        tile.updateTile()
    }
}
