package com.lean.extradim

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log

class ExtraDimTileService : TileService() {

    private val tag = "ExtraDim"

    override fun onTileAdded() { Log.d(tag, "onTileAdded"); refresh() }
    override fun onStartListening() { Log.d(tag, "onStartListening"); refresh() }

    override fun onClick() {
        val target = !ExtraDim.isActive(this)
        Log.d(tag, "onClick -> $target")
        ExtraDim.setActive(this, target)
        refresh()
    }

    private fun refresh() {
        val tile = qsTile ?: return
        tile.state = if (ExtraDim.isActive(this)) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_label)
        tile.updateTile()
    }
}
