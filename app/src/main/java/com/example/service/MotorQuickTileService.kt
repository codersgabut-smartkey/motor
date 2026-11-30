package com.example.service

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.WifiMotorApp
import com.example.data.MotorAction
import com.example.network.MotorCommandResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import java.util.concurrent.atomic.AtomicBoolean

/**
 * Quick Settings Tile in the Android notification pull-down shade.
 * Allows starting (langsung%20hidup) or shutting off (s1off) the motorcycle in one tap
 * without opening the app or enabling the floating overlay.
 */
class MotorQuickTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val isClickInFlight = AtomicBoolean(false)
    @Volatile private var lastTileClickAtMs = 0L

    override fun onStartListening() {
        super.onStartListening()
        val tile = qsTile ?: return
        scope.launch {
            val repo = (application as WifiMotorApp).repository
            val settings = repo.getSettingsOnce()
            val motor = repo.getSelectedMotorOnce()
            val activeSerial = motor?.serialNumber?.takeIf { it.isNotBlank() } ?: settings.deviceSerial
            val targetIp = settings.lastConnectedIp.ifBlank { settings.activeIp }

            if (activeSerial.trim().length < 6) {
                withContext(Dispatchers.Main) {
                    tile.state = Tile.STATE_INACTIVE
                    tile.label = "Bikora"
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        tile.subtitle = "Atur Kode Perangkat"
                    }
                    tile.updateTile()
                }
                return@launch
            }

            val result = repo.executeAction(
                action = MotorAction.STATUS,
                triggerHaptic = false,
                allowMdnsFallback = true
            )
            val resolvedIp = repo.getSelectedMotorOnce()?.ipAddress ?: targetIp
            withContext(Dispatchers.Main) {
                when (result) {
                    is MotorCommandResult.Success -> {
                        val parsed = result.parsedStatus
                        val isIgnitionOn = parsed?.ignitionOn == true
                        val isLockedAman = parsed?.lockModeAman == true
                        tile.state = if (isIgnitionOn) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
                        tile.label = when {
                            isIgnitionOn -> "Motor Hidup"
                            isLockedAman -> "Mode Aman"
                            else -> "Bikora"
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            tile.subtitle = when {
                                isIgnitionOn -> "Ketuk: Matikan"
                                isLockedAman -> "Terkunci Aman"
                                else -> "Ketuk: Hidupkan"
                            }
                        }
                    }
                    is MotorCommandResult.Failure -> {
                        tile.state = Tile.STATE_INACTIVE
                        tile.label = "Bikora"
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            tile.subtitle = when (result.statusCode) {
                                401, 404 -> "Kode tidak cocok"
                                429 -> "Terkunci sementara"
                                else -> "Belum terhubung"
                            }
                        }
                    }
                }
                tile.updateTile()
            }
        }
    }

    override fun onClick() {
        super.onClick()
        if (isLocked) {
            unlockAndRun { executeTileClick() }
        } else {
            executeTileClick()
        }
    }

    private fun executeTileClick() {
        val nowMs = System.currentTimeMillis()
        if (isClickInFlight.get() || (nowMs - lastTileClickAtMs) < 900L) return
        if (!isClickInFlight.compareAndSet(false, true)) return
        lastTileClickAtMs = nowMs

        val tile = qsTile ?: run {
            isClickInFlight.set(false)
            return
        }

        val repo = (application as WifiMotorApp).repository
        val snap = repo.liveSnapshot.value
        val currentlyOn = tile.state == Tile.STATE_ACTIVE || (snap.updatedAtMs > 0L && snap.ignitionOn)
        val actionToSend = if (currentlyOn) MotorAction.IGNITION_OFF else MotorAction.DIRECT_START

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = "Mengirim..."
            tile.updateTile()
        }

        scope.launch {
            try {
                val settings = repo.getSettingsOnce()
                val motor = repo.getSelectedMotorOnce()
                val activeSerial = motor?.serialNumber?.takeIf { it.isNotBlank() } ?: settings.deviceSerial
                if (activeSerial.trim().length < 6) {
                    withContext(Dispatchers.Main) {
                        tile.state = Tile.STATE_INACTIVE
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            tile.subtitle = "Atur Kode Perangkat"
                        }
                        tile.updateTile()
                    }
                    return@launch
                }

                val latestSnap = repo.liveSnapshot.value
                if (actionToSend == MotorAction.DIRECT_START &&
                    latestSnap.updatedAtMs > 0L &&
                    latestSnap.ignitionOn &&
                    latestSnap.engineStartedInCycle
                ) {
                    withContext(Dispatchers.Main) {
                        tile.state = Tile.STATE_ACTIVE
                        tile.label = "Motor Hidup"
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            tile.subtitle = "Mesin sudah hidup"
                        }
                        tile.updateTile()
                    }
                    return@launch
                }

                val result = repo.executeAction(
                    action = actionToSend,
                    triggerHaptic = true,
                    allowMdnsFallback = true
                )
                withContext(Dispatchers.Main) {
                    when (result) {
                        is MotorCommandResult.Success -> {
                            val newOn = result.parsedStatus?.ignitionOn ?: (actionToSend == MotorAction.DIRECT_START)
                            tile.state = if (newOn) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
                            tile.label = if (newOn) "Motor Hidup" else "Bikora"
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                tile.subtitle = if (newOn) "Kontak Aktif" else "Kontak Mati"
                            }
                        }
                        is MotorCommandResult.Failure -> {
                            tile.state = Tile.STATE_INACTIVE
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                tile.subtitle = when (result.statusCode) {
                                    401, 404 -> "Kode tidak cocok"
                                    429 -> "Terkunci sementara"
                                    else -> "Belum terhubung"
                                }
                            }
                        }
                    }
                    tile.updateTile()
                }
            } finally {
                isClickInFlight.set(false)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
