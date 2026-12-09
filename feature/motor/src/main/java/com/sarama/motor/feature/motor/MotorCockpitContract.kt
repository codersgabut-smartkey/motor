package com.sarama.motor.feature.motor

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Kontrak state terisolasi untuk kokpit :feature:motor.
 * - Profil standar ("Bikora"): kontrol inti & utilitas penuh, badge telemetri tetap bersih.
 * - Profil tingkat lanjut ("Bikora Pro"): mengaktifkan badge telemetri & kanal koneksi dekat.
 */
@Immutable
data class MotorCockpitState(
    val isConnected: Boolean = false,
    val isBikoraPro: Boolean = false,
    val hasSeatActuator: Boolean = false,
    val ignitionOn: Boolean = false,
    val engineStartedInCycle: Boolean = false,
    val lockModeAman: Boolean = true,
    val keylessAutoStartOn: Boolean = false,
    val vibrationSensorOn: Boolean = true,
    val silenceModeOn: Boolean = false,
    val warmUpRunning: Boolean = false,
    val warmUpRemainingSeconds: Int = 0,
    val battV: Float? = null,
    val crankMinV: Float? = null,
    val tempC: Float? = null,
    val battLow: Boolean = false,
    val battHigh: Boolean = false,
    val bleActive: Boolean = false
)

@Immutable
data class MotorCockpitPalette(
    val isDark: Boolean,
    val neonCyan: Color,
    val neonAmber: Color,
    val neonGreen: Color,
    val neonRed: Color,
    val neonGold: Color
)

data class MotorCockpitCallbacks(
    val onModeAman: () -> Unit,
    val onModeNormal: () -> Unit,
    val onToggleIgnition: () -> Unit,
    val onDirectStart: () -> Unit,
    val onIgnitionOff: () -> Unit,
    val onFindMotor: () -> Unit,
    val onOpenSeat: () -> Unit,
    val onToggleGloveMode: () -> Unit,
    val onOpenWarmUp: () -> Unit,
    val onToggleVibration: () -> Unit,
    val onToggleSilence: () -> Unit,
    val onToggleKeyless: () -> Unit,
    val onRequestPowerSave: () -> Unit = {},
    val onOpenBatteryHistory: () -> Unit = {}
)
