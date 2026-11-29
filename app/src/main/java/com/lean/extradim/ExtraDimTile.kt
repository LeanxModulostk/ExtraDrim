package com.lean.extradim

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log
import android.widget.Toast

class ExtraDimTile : TileService() {

    private val tag = "ExtraDimTile"

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            Log.i(tag, "observer: ${DimControl.read(this@ExtraDimTile)}")
            refresh()
        }
    }

    override fun onTileAdded() { Log.i(tag, "onTileAdded"); refresh() }

    override fun onStartListening() {
        Log.i(tag, "onStartListening, valor=${DimControl.read(this)}")
        contentResolver.registerContentObserver(
            Settings.Secure.getUriFor(DimControl.KEY), false, observer)
        refresh()
    }

    override fun onStopListening() {
        contentResolver.unregisterContentObserver(observer)
    }

    override fun onClick() {
        Log.i(tag, "onClick")
        val r = DimControl.toggle(this)
        Toast.makeText(this, "Atenuación: $r", Toast.LENGTH_SHORT).show()
        refresh()
    }

    private fun refresh() {
        val tile = qsTile ?: return
        tile.state = if (DimControl.read(this) == 1) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
