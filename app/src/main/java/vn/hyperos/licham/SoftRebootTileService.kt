package vn.hyperos.licham

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class SoftRebootTileService : TileService() {
    override fun onStartListening() {
        qsTile?.apply {
            state = Tile.STATE_INACTIVE
            label = "Khởi động lại mềm"
            updateTile()
        }
    }

    override fun onClick() {
        val run = Runnable {
            Thread {
                try {
                    Runtime.getRuntime().exec(arrayOf("su", "-c", "setprop ctl.restart zygote")).waitFor()
                } catch (_: Throwable) {}
            }.start()
        }
        if (isLocked) unlockAndRun(run) else run.run()
    }
}
