package com.lean.extradim

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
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
        if (!ExtraDim.setActive(this, target)) {
            // Sin permiso: abro la app para mostrar cómo concederlo
            openApp()
            return
        }
        refresh()
    }

    private fun openApp() {
        val i = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(
                PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_IMMUTABLE)
            )
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(i)
        }
    }

    private fun refresh() {
        val tile = qsTile ?: return
        tile.state = if (ExtraDim.isActive(this)) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_label)
        tile.updateTile()
    }
}
