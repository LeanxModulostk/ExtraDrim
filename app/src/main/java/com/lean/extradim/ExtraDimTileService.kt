package com.lean.extradim

import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class ExtraDimTileService : TileService() {

    private val keyActive = "reduce_bright_colors_activated"

    override fun onStartListening() = refresh()

    override fun onClick() {
        setActive(!isActive())
        refresh()
    }

    private fun isActive(): Boolean =
        Settings.Secure.getInt(contentResolver, keyActive, 0) == 1

    private fun setActive(on: Boolean) {
        val v = if (on) 1 else 0
        try {
            // Funciona si el módulo concedió WRITE_SECURE_SETTINGS
            Settings.Secure.putInt(contentResolver, keyActive, v)
        } catch (e: SecurityException) {
            // Fallback con root
            try {
                Runtime.getRuntime()
                    .exec(arrayOf("su", "-c", "settings put secure $keyActive $v"))
                    .waitFor()
            } catch (_: Exception) {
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
