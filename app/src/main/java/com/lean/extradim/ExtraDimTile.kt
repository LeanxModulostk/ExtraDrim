package com.lean.extradim

import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast

class ExtraDimTile : TileService() {

    private val key = "reduce_bright_colors_activated"

    override fun onStartListening() = refresh()

    override fun onClick() {
        val on = isOn()
        try {
            Settings.Secure.putInt(contentResolver, key, if (on) 0 else 1)
        } catch (e: SecurityException) {
            Toast.makeText(this, R.string.no_permission, Toast.LENGTH_LONG).show()
        }
        refresh()
    }

    private fun isOn() = Settings.Secure.getInt(contentResolver, key, 0) == 1

    private fun refresh() {
        val tile = qsTile ?: return
        tile.state = if (isOn()) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
