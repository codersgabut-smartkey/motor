package com.sarama.motor.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.sarama.motor.R
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.data.MenuLayoutStyle
import com.sarama.motor.data.MotorAction
import com.sarama.motor.data.VehicleMode
import com.sarama.motor.viewmodel.WifiMotorUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// Palet Warna Premium Otomotif
private val ObsidianBgTop = Color(0xFF0B0E14)
private val ObsidianBgBottom = Color(0xFF121826)
private val ObsidianCard = Color(0xFF151C2C)
private val ObsidianBorder = Color(0x1EFFFFFF)
private val MotorCyan = Color(0xFF00E5C4)
private val MotorEmerald = Color(0xFF10B981)
private val CarIceBlue = Color(0xFF38BDF8)
private val CarSilver = Color(0xFFCBD5E1)
private val AlertCrimson = Color(0xFFFF3B57)
private val HazardAmber = Color(0xFFFF9500)

private val RacingBgTop = Color(0xFF08090C)
private val RacingBgBottom = Color(0xFF141114)
private val RacingCard = Color(0xFF16181F)
private val RacingAmber = Color(0xFFFF6B00)
private val RacingRed = Color(0xFFFF2E43)

private val PearlBg = Color(0xFFF3F6FA)
private val PearlCard = Color(0xFFFFFFFF)
private val PearlBorder = Color(0xFFE2E8F0)
private val PearlInk = Color(0xFF0F172A)
private val PearlMuted = Color(0xFF64748B)
private val PearlBlue = Color(0xFF2563EB)

// Tinggi seragam untuk kotak gambar motor/mobil di SELURUH tema agar proporsional & muat 1 layar penuh
private val UNIFORM_HERO_IMAGE_HEIGHT = 114.dp

/**
 * Kokpit Otomotif Premium 3-Tema (Obsidian Radar, Sport Racing HUD, Daylight Pearl)
 * Mendukung penuh mode Motor (BIKORA PRO V1.0) dan Mobil (AUTORA PRO V1.0).
 */
@Composable
fun PremiumAutomotiveCockpit(
    uiState: WifiMotorUiState,
    onSelectVehicleMode: (VehicleMode) -> Unit,
    onCycleThemeStyle: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    onToggleIgnition: () -> Unit,
    onToggleAutoStart: () -> Unit,
    onToggleSilence: () -> Unit,
    onToggleVibrationSensor: () -> Unit,
    onOpenWarmUpSheet: () -> Unit,
    onOpenVehiclePicker: () -> Unit,
    onRefreshConnection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = uiState.settings.menuLayoutStyle
    val isDarkTheme = isCockpitDarkTheme()

    // Mode Terang & Mode Gelap 100% terpisah (tanpa campur gelap-terang):
    // - Mode Gelap (isDarkTheme = true)  -> seluruh tampilan gelap (Obsidian Radar / Sport HUD Carbon) + render gelap
    // - Mode Terang (isDarkTheme = false) -> seluruh tampilan terang (Daylight Pearl / Sport HUD Titanium) + render terang
    val effectiveVisualKey = Pair(style, isDarkTheme)

    AnimatedContent(
        targetState = effectiveVisualKey,
        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
        label = "premium_cockpit_style",
        modifier = modifier.fillMaxWidth()
    ) { (activeStyle, darkActive) ->
        when (activeStyle) {
            MenuLayoutStyle.MODERN_COMPACT -> {
                HyperGlassFloatingCockpit(
                    uiState = uiState,
                    isDarkTheme = darkActive,
                    onSelectVehicleMode = onSelectVehicleMode,
                    onCycleThemeStyle = onCycleThemeStyle,
                    onExecuteAction = onExecuteAction,
                    onToggleIgnition = onToggleIgnition,
                    onToggleAutoStart = onToggleAutoStart,
                    onToggleSilence = onToggleSilence,
                    onToggleVibrationSensor = onToggleVibrationSensor,
                    onOpenWarmUpSheet = onOpenWarmUpSheet,
                    onOpenVehiclePicker = onOpenVehiclePicker,
                    onRefreshConnection = onRefreshConnection
                )
            }

            MenuLayoutStyle.SPORT_HUD -> {
                SportRacingHudCockpit(
                    uiState = uiState,
                    isDarkTheme = darkActive,
                    onSelectVehicleMode = onSelectVehicleMode,
                    onCycleThemeStyle = onCycleThemeStyle,
                    onExecuteAction = onExecuteAction,
                    onToggleIgnition = onToggleIgnition,
                    onToggleAutoStart = onToggleAutoStart,
                    onToggleSilence = onToggleSilence,
                    onToggleVibrationSensor = onToggleVibrationSensor,
                    onOpenWarmUpSheet = onOpenWarmUpSheet,
                    onOpenVehiclePicker = onOpenVehiclePicker,
                    onRefreshConnection = onRefreshConnection
                )
            }

            MenuLayoutStyle.MINIMAL_ZEN -> {
                OneHandThumbCockpit(
                    uiState = uiState,
                    isDarkTheme = darkActive,
                    onSelectVehicleMode = onSelectVehicleMode,
                    onCycleThemeStyle = onCycleThemeStyle,
                    onExecuteAction = onExecuteAction,
                    onToggleIgnition = onToggleIgnition,
                    onToggleAutoStart = onToggleAutoStart,
                    onToggleSilence = onToggleSilence,
                    onToggleVibrationSensor = onToggleVibrationSensor,
                    onOpenWarmUpSheet = onOpenWarmUpSheet,
                    onOpenVehiclePicker = onOpenVehiclePicker,
                    onRefreshConnection = onRefreshConnection
                )
            }

            MenuLayoutStyle.CLASSIC -> {
                if (!darkActive) {
                    DaylightPearlCockpit(
                        uiState = uiState,
                        onSelectVehicleMode = onSelectVehicleMode,
                        onCycleThemeStyle = onCycleThemeStyle,
                        onExecuteAction = onExecuteAction,
                        onToggleIgnition = onToggleIgnition,
                        onToggleAutoStart = onToggleAutoStart,
                        onToggleSilence = onToggleSilence,
                        onToggleVibrationSensor = onToggleVibrationSensor,
                        onOpenWarmUpSheet = onOpenWarmUpSheet,
                        onOpenVehiclePicker = onOpenVehiclePicker,
                        onRefreshConnection = onRefreshConnection
                    )
                } else {
                    ObsidianRadarCockpit(
                        uiState = uiState,
                        onSelectVehicleMode = onSelectVehicleMode,
                        onCycleThemeStyle = onCycleThemeStyle,
                        onExecuteAction = onExecuteAction,
                        onToggleIgnition = onToggleIgnition,
                        onToggleAutoStart = onToggleAutoStart,
                        onToggleSilence = onToggleSilence,
                        onToggleVibrationSensor = onToggleVibrationSensor,
                        onOpenWarmUpSheet = onOpenWarmUpSheet,
                        onOpenVehiclePicker = onOpenVehiclePicker,
                        onRefreshConnection = onRefreshConnection
                    )
                }
            }
        }
    }
}

// ============================================================================
// KONSEP A: OBSIDIAN RADAR COCKPIT (BIKORA PRO EMERALD-CYAN / AUTORA ICE-BLUE)
// ============================================================================
@Composable
private fun ObsidianRadarCockpit(
    uiState: WifiMotorUiState,
    onSelectVehicleMode: (VehicleMode) -> Unit,
    onCycleThemeStyle: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    onToggleIgnition: () -> Unit,
    onToggleAutoStart: () -> Unit,
    onToggleSilence: () -> Unit,
    onToggleVibrationSensor: () -> Unit,
    onOpenWarmUpSheet: () -> Unit,
    onOpenVehiclePicker: () -> Unit,
    onRefreshConnection: () -> Unit
) {
    val isCar = uiState.isCarMode
    val isRunning = uiState.ignitionOn || uiState.engineStartedInCycle
    val isAlarm = uiState.alarmVibrationAlert != null || uiState.carAlarmDoor || uiState.carAlarmBrake
    val primaryAccent by animateColorAsState(
        targetValue = when {
            isAlarm -> AlertCrimson
            uiState.lockModeAman -> HazardAmber
            isCar -> CarIceBlue
            else -> MotorCyan
        },
        animationSpec = tween(350),
        label = "obsidian_accent"
    )
    val startRingColor by animateColorAsState(
        targetValue = when {
            isAlarm -> AlertCrimson
            uiState.lockModeAman -> AlertCrimson
            isRunning -> MotorEmerald
            isCar -> CarIceBlue
            else -> MotorCyan
        },
        animationSpec = tween(300),
        label = "obsidian_ring"
    )

    val vehicleTitle = uiState.selectedMotor?.name?.ifBlank { null }
        ?: if (isCar) "AUTORA PRO · MOBIL" else "BIKORA PRO · MOTOR"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ObsidianBorder, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        color = ObsidianBgTop,
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(ObsidianBgTop, ObsidianBgBottom)
                    )
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Bar: BLE/Wi-Fi badge + Switcher AUTO/MOTOR/MOBIL + Ganti Tema
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ConnectionMiniPill(
                    isConnected = uiState.isModuleConnected,
                    isBle = uiState.isBleActive,
                    rssi = uiState.moduleRssi,
                    accent = primaryAccent,
                    darkSurface = true,
                    onClick = onRefreshConnection
                )

                CompactVehiclePillSwitcher(
                    selected = uiState.settings.vehicleMode,
                    effective = uiState.effectiveVehicleMode,
                    accent = primaryAccent,
                    darkSurface = true,
                    onSelect = onSelectVehicleMode
                )

                ThemeCycleChip(
                    label = "Utama",
                    accent = primaryAccent,
                    darkSurface = true,
                    onClick = onCycleThemeStyle
                )
            }

            // Hero Vehicle Silhouette + Animated Proximity Radar / Hazard Lights
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(UNIFORM_HERO_IMAGE_HEIGHT)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                primaryAccent.copy(alpha = 0.16f),
                                Color(0xFF0C111C)
                            )
                        )
                    )
                    .border(1.dp, primaryAccent.copy(alpha = 0.20f), RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenVehiclePicker),
                contentAlignment = Alignment.Center
            ) {
                VehicleRadarCanvas(
                    isCar = isCar,
                    accent = primaryAccent,
                    radarActive = uiState.settings.autoStartEnabled || uiState.isBleActive,
                    hazardBlink = isCar && (uiState.carHazardOn || isAlarm),
                    engineGlow = isRunning,
                    isLightMode = false,
                    modifier = Modifier.fillMaxSize()
                )

                // Nama Kendaraan (kiri atas)
                Text(
                    text = vehicleTitle.uppercase(),
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )

                // Badge status (bawah tengah)
                val statusBadge = when {
                    isAlarm -> "ALARM AKTIF!"
                    isCar && uiState.carDoorsLocked -> "PINTU TERKUNCI"
                    uiState.lockModeAman -> "KUNCI PENGAMAN AKTIF"
                    isRunning -> "MESIN / KONTAK AKTIF"
                    else -> "SIAGA · SIAP JALAN"
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xCC0B0E14))
                        .border(1.dp, primaryAccent.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.lockModeAman || uiState.carDoorsLocked) Icons.Default.Lock else Icons.Default.Shield,
                            contentDescription = null,
                            tint = primaryAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = statusBadge,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }

            // 3-Column Digital Speedometer Telemetry Strip
            TelemetryStripRow(
                batteryVolts = uiState.moduleBatteryVolts,
                moduleTempC = uiState.moduleTempC,
                isBle = uiState.isBleActive,
                isConnected = uiState.isModuleConnected,
                statusText = when {
                    uiState.lockModeAman -> "AMAN"
                    isRunning -> "HIDUP"
                    else -> "SIAGA"
                },
                accent = primaryAccent,
                darkSurface = true
            )

            // Centerpiece: Tactile Brushed-Metal Push-to-Start Circular Button
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TactileStartStopButton(
                    isRunning = isRunning,
                    isLocked = uiState.lockModeAman,
                    ringColor = startRingColor,
                    isLightMode = false,
                    onTriggerStartStop = {
                        if (isCar) {
                            onExecuteAction(if (isRunning) MotorAction.CAR_ENGINE_STOP else MotorAction.CAR_ENGINE_START)
                        } else {
                            onExecuteAction(if (isRunning) MotorAction.IGNITION_OFF else MotorAction.DIRECT_START)
                        }
                    }
                )
            }

            // 2x2 Frosted Glass Action Grid
            if (isCar) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassActionTile(
                        title = "KUNCI PINTU",
                        subtitle = if (uiState.carDoorsLocked) "Pintu Terkunci" else "Ketuk untuk Kunci",
                        iconRes = R.drawable.ic_btn_lock_door,
                        active = uiState.carDoorsLocked,
                        accent = HazardAmber,
                        darkSurface = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onExecuteAction(MotorAction.CAR_LOCK) }
                    )
                    GlassActionTile(
                        title = "BUKA PINTU",
                        subtitle = if (!uiState.carDoorsLocked && uiState.isModuleConnected) "Pintu Terbuka" else "Ketuk untuk Buka",
                        iconRes = R.drawable.ic_btn_unlock_door,
                        active = !uiState.carDoorsLocked && uiState.isModuleConnected,
                        accent = CarIceBlue,
                        darkSurface = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onExecuteAction(MotorAction.CAR_UNLOCK) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassActionTile(
                        title = "AC & AUDIO",
                        subtitle = if (uiState.carAcOn) "ACC & AC Menyala" else "ACC & AC Mati",
                        iconRes = R.drawable.ic_btn_ac_fan,
                        active = uiState.carAcOn,
                        accent = CarIceBlue,
                        darkSurface = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onExecuteAction(if (uiState.carAcOn) MotorAction.CAR_AC_OFF else MotorAction.CAR_AC_ON) }
                    )
                    GlassActionTile(
                        title = "LAMPU HAZARD",
                        subtitle = if (uiState.carHazardOn) "Lampu Berkedip" else "Lampu Mati",
                        iconRes = R.drawable.ic_btn_hazard,
                        active = uiState.carHazardOn,
                        accent = HazardAmber,
                        darkSurface = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onExecuteAction(MotorAction.CAR_HAZARD_TOGGLE) }
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassActionTile(
                        title = "KONTAK MOTOR",
                        subtitle = if (uiState.ignitionOn) "Kontak Menyala" else "Kontak Mati",
                        iconRes = R.drawable.ic_btn_ignition_key,
                        active = uiState.ignitionOn,
                        accent = MotorEmerald,
                        darkSurface = true,
                        modifier = Modifier.weight(1f),
                        onClick = onToggleIgnition
                    )
                    GlassActionTile(
                        title = "BUKA JOK",
                        subtitle = "Buka Bagasi Jok",
                        iconRes = R.drawable.ic_btn_seat_open,
                        active = false,
                        accent = MotorCyan,
                        darkSurface = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onExecuteAction(MotorAction.SEAT) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassActionTile(
                        title = "CARI MOTOR",
                        subtitle = "Buzzer & Lampu Sein",
                        iconRes = R.drawable.ic_btn_finder_radar,
                        active = false,
                        accent = CarIceBlue,
                        darkSurface = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onExecuteAction(MotorAction.FIND_MOTOR) }
                    )
                    GlassActionTile(
                        title = if (uiState.lockModeAman) "MODE AMAN" else "MODE NORMAL",
                        subtitle = if (uiState.lockModeAman) "Terkunci Aman • Aktif" else "Siap Jalan • Aktif",
                        iconRes = R.drawable.ic_btn_shield_safe,
                        active = true,
                        accent = if (uiState.lockModeAman) AlertCrimson else MotorEmerald,
                        darkSurface = true,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onExecuteAction(if (uiState.lockModeAman) MotorAction.MODE_NORMAL else MotorAction.MODE_AMAN)
                        }
                    )
                }
            }

            // Row Otomatisasi Aktif (Dibedakan sesuai fitur modul Motor vs Mobil)
            if (isCar) {
                CarAutomationPillsRow(
                    title = "OTOMATISASI MOBIL",
                    proximityOn = uiState.settings.autoStartEnabled,
                    alarmRemOn = uiState.carAlarmBrake,
                    modeAmanOn = uiState.lockModeAman,
                    silentOn = uiState.settings.silenceMode,
                    accent = primaryAccent,
                    onToggleProximity = { onExecuteAction(if (uiState.settings.autoStartEnabled) MotorAction.CAR_PROXIMITY_OFF else MotorAction.CAR_PROXIMITY_ON) },
                    onToggleAlarmRem = { onExecuteAction(if (uiState.carAlarmBrake) MotorAction.CAR_ALARM_REM_OFF else MotorAction.CAR_ALARM_REM_ON) },
                    onToggleModeAman = { onExecuteAction(if (uiState.lockModeAman) MotorAction.CAR_MODE_NORMAL else MotorAction.CAR_MODE_AMAN) },
                    onToggleSilent = { onExecuteAction(if (uiState.settings.silenceMode) MotorAction.CAR_SILENT_OFF else MotorAction.CAR_SILENT_ON) }
                )
            } else {
                AutomationPillsRow(
                    title = "OTOMATISASI MOTOR",
                    proximityOn = uiState.settings.autoStartEnabled,
                    vibrationOn = uiState.settings.vibrationSensorEnabled,
                    warmUpRunning = uiState.warmUpTimer.isRunning,
                    warmUpLabel = if (uiState.warmUpTimer.isRunning) uiState.warmUpTimer.formattedRemaining else "PEMANAS",
                    silentOn = uiState.settings.silenceMode,
                    accent = primaryAccent,
                    darkSurface = true,
                    onToggleProximity = onToggleAutoStart,
                    onToggleVibration = onToggleVibrationSensor,
                    onClickWarmUp = onOpenWarmUpSheet,
                    onToggleSilent = onToggleSilence
                )
            }
        }
    }
}

// ============================================================================
// KONSEP B: SPORT RACING CARBON HUD (DUCATI / PORSCHE GT — SLIDE-TO-START)
// ============================================================================
@Composable
private fun SportRacingHudCockpit(
    uiState: WifiMotorUiState,
    isDarkTheme: Boolean,
    onSelectVehicleMode: (VehicleMode) -> Unit,
    onCycleThemeStyle: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    onToggleIgnition: () -> Unit,
    onToggleAutoStart: () -> Unit,
    onToggleSilence: () -> Unit,
    onToggleVibrationSensor: () -> Unit,
    onOpenWarmUpSheet: () -> Unit,
    onOpenVehiclePicker: () -> Unit,
    onRefreshConnection: () -> Unit
) {
    val isCar = uiState.isCarMode
    val isRunning = uiState.ignitionOn || uiState.engineStartedInCycle
    val tempSuffix = uiState.moduleTempC?.let { " • %.0f°C".format(it) }.orEmpty()
    val battText = (uiState.moduleBatteryVolts?.let { "%.1fV".format(it) } ?: "--.-V") + tempSuffix
    val hudBgColors = if (isDarkTheme) listOf(RacingBgTop, RacingBgBottom) else listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0))
    val hudSurface = if (isDarkTheme) RacingBgTop else Color(0xFFF8FAFC)
    val hudInk = if (isDarkTheme) Color.White else PearlInk
    val hudMuted = if (isDarkTheme) Color(0xFF94A3B8) else PearlMuted

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, RacingAmber.copy(alpha = if (isDarkTheme) 0.28f else 0.40f), RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = hudSurface,
        shadowElevation = if (isDarkTheme) 10.dp else 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(hudBgColors))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Top Racing Telemetry Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CompactVehiclePillSwitcher(
                    selected = uiState.settings.vehicleMode,
                    effective = uiState.effectiveVehicleMode,
                    accent = RacingAmber,
                    darkSurface = isDarkTheme,
                    onSelect = onSelectVehicleMode
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (uiState.isBleActive) "BLE 5.0" else if (uiState.isModuleConnected) "WI-FI" else "TERPUTUS",
                        color = if (uiState.isModuleConnected) hudInk else hudMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onRefreshConnection)
                    )
                    Text(
                        text = battText,
                        color = RacingAmber,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Normal,
                        fontFamily = FontFamily.Monospace
                    )
                    ThemeCycleChip(
                        label = "Telemetri",
                        accent = RacingAmber,
                        darkSurface = isDarkTheme,
                        onClick = onCycleThemeStyle
                    )
                }
            }

            // 3-Column Cyber Telemetry Deck Strip (AKI 12V | SINYAL | STATUS)
            val deckCardBg = if (isDarkTheme) RacingCard else PearlCard
            val deckBorder = if (isDarkTheme) Color(0x26FFFFFF) else PearlBorder
            val signalText = uiState.moduleRssi?.let { "${it} dBm" }
                ?: if (uiState.isBleActive) "BLE 5.0" else if (uiState.isModuleConnected) "WI-FI" else "TERPUTUS"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(deckCardBg)
                        .border(1.dp, deckBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text("AKI 12V", color = hudMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text(battText, color = RacingAmber, fontSize = 13.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(deckCardBg)
                        .border(1.dp, deckBorder, RoundedCornerShape(12.dp))
                        .clickable(onClick = onRefreshConnection)
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text("SINYAL", color = hudMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text(signalText, color = hudInk, fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, maxLines = 1)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(deckCardBg)
                        .border(1.dp, deckBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text("STATUS", color = hudMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (uiState.lockModeAman) "AMAN" else if (isRunning) "AKTIF" else "SIAGA",
                        color = if (uiState.lockModeAman) RacingRed else if (isRunning) MotorEmerald else RacingAmber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // HUD Telemetry Arc + Vehicle Silhouette
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(UNIFORM_HERO_IMAGE_HEIGHT)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isDarkTheme) Color(0xFF0B0D12) else PearlCard)
                    .border(1.dp, Color(0x33FF6B00), RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenVehiclePicker),
                contentAlignment = Alignment.Center
            ) {
                RacingHudArcCanvas(
                    isCar = isCar,
                    isRunning = isRunning,
                    isLocked = uiState.lockModeAman,
                    batteryVolts = uiState.moduleBatteryVolts ?: 12.6f,
                    isLightMode = !isDarkTheme,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Status Strip: KONTAK / KELISTRIKAN | SARAMA | KEAMANAN
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isCar) {
                        if (uiState.carAcOn || uiState.ignitionOn) "MESIN AKTIF" else "MESIN MATI"
                    } else {
                        if (uiState.ignitionOn) "KONTAK AKTIF" else "KONTAK MATI"
                    },
                    color = if (uiState.ignitionOn || (isCar && uiState.carAcOn)) RacingAmber else hudMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Normal
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SARAMA",
                        color = hudInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Normal,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = if (isCar) "AUTORA PRO MOBIL" else "BIKORA PRO MOTOR",
                        color = RacingAmber,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
                Text(
                    text = if (uiState.lockModeAman) "TERKUNCI AMAN" else "SIAP PAKAI",
                    color = if (uiState.lockModeAman) RacingRed else MotorEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Normal
                )
            }

            // Interactive Slide-to-Start / Stop Bar
            SlideToStartBar(
                isRunning = isRunning,
                isLocked = uiState.lockModeAman,
                isDarkTheme = isDarkTheme,
                onConfirmed = {
                    if (isCar) {
                        onExecuteAction(if (isRunning) MotorAction.CAR_ENGINE_STOP else MotorAction.CAR_ENGINE_START)
                    } else {
                        onExecuteAction(if (isRunning) MotorAction.IGNITION_OFF else MotorAction.DIRECT_START)
                    }
                }
            )

            // 2x2 Angular Racing Switches with Top LED Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RacingLedSwitchTile(
                    title = if (isCar) "KUNCI PINTU" else if (uiState.lockModeAman) "MODE AMAN" else "MODE NORMAL",
                    subtitle = if (isCar) {
                        if (uiState.carDoorsLocked) "PINTU TERKUNCI" else "KETUK KUNCI"
                    } else {
                        if (uiState.lockModeAman) "TERKUNCI • AKTIF" else "SIAP JALAN • AKTIF"
                    },
                    ledActive = if (isCar) uiState.carDoorsLocked else true,
                    ledColor = if (isCar || uiState.lockModeAman) RacingRed else MotorEmerald,
                    darkSurface = isDarkTheme,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (isCar) {
                            onExecuteAction(MotorAction.CAR_LOCK)
                        } else {
                            onExecuteAction(if (uiState.lockModeAman) MotorAction.MODE_NORMAL else MotorAction.MODE_AMAN)
                        }
                    }
                )
                RacingLedSwitchTile(
                    title = if (isCar) "BUKA PINTU" else "BUKA JOK",
                    subtitle = if (isCar) {
                        if (!uiState.carDoorsLocked && uiState.isModuleConnected) "PINTU TERBUKA" else "KETUK BUKA"
                    } else {
                        "BUKA BAGASI JOK"
                    },
                    ledActive = isCar && !uiState.carDoorsLocked,
                    ledColor = RacingAmber,
                    darkSurface = isDarkTheme,
                    modifier = Modifier.weight(1f),
                    onClick = { onExecuteAction(if (isCar) MotorAction.CAR_UNLOCK else MotorAction.SEAT) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RacingLedSwitchTile(
                    title = if (isCar) "LAMPU HAZARD" else "CARI MOTOR",
                    subtitle = if (isCar) {
                        if (uiState.carHazardOn) "BERKEDIP AKTIF" else "HAZARD MATI"
                    } else {
                        "BUZZER & SEIN"
                    },
                    ledActive = uiState.carHazardOn,
                    ledColor = RacingAmber,
                    darkSurface = isDarkTheme,
                    modifier = Modifier.weight(1f),
                    onClick = { onExecuteAction(if (isCar) MotorAction.CAR_HAZARD_TOGGLE else MotorAction.FIND_MOTOR) }
                )
                RacingLedSwitchTile(
                    title = if (isCar) "AC & AUDIO" else "KONTAK MOTOR",
                    subtitle = if (isCar) {
                        if (uiState.carAcOn) "KELISTRIKAN AKTIF" else "KELISTRIKAN MATI"
                    } else {
                        if (uiState.ignitionOn) "KONTAK AKTIF" else "KONTAK MATI"
                    },
                    ledActive = if (isCar) uiState.carAcOn else uiState.ignitionOn,
                    ledColor = MotorEmerald,
                    darkSurface = isDarkTheme,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (isCar) onExecuteAction(if (uiState.carAcOn) MotorAction.CAR_AC_OFF else MotorAction.CAR_AC_ON)
                        else onToggleIgnition()
                    }
                )
            }

            // Racing Automation Dock (Dibedakan sesuai fitur modul Motor vs Mobil)
            if (isCar) {
                CarAutomationPillsRow(
                    title = "OTOMATISASI · MOBIL",
                    proximityOn = uiState.settings.autoStartEnabled,
                    alarmRemOn = uiState.carAlarmBrake,
                    modeAmanOn = uiState.lockModeAman,
                    silentOn = uiState.settings.silenceMode,
                    accent = RacingAmber,
                    darkSurface = isDarkTheme,
                    onToggleProximity = { onExecuteAction(if (uiState.settings.autoStartEnabled) MotorAction.CAR_PROXIMITY_OFF else MotorAction.CAR_PROXIMITY_ON) },
                    onToggleAlarmRem = { onExecuteAction(if (uiState.carAlarmBrake) MotorAction.CAR_ALARM_REM_OFF else MotorAction.CAR_ALARM_REM_ON) },
                    onToggleModeAman = { onExecuteAction(if (uiState.lockModeAman) MotorAction.CAR_MODE_NORMAL else MotorAction.CAR_MODE_AMAN) },
                    onToggleSilent = { onExecuteAction(if (uiState.settings.silenceMode) MotorAction.CAR_SILENT_OFF else MotorAction.CAR_SILENT_ON) }
                )
            } else {
                AutomationPillsRow(
                    title = "OTOMATISASI · MOTOR",
                    proximityOn = uiState.settings.autoStartEnabled,
                    vibrationOn = uiState.settings.vibrationSensorEnabled,
                    warmUpRunning = uiState.warmUpTimer.isRunning,
                    warmUpLabel = if (uiState.warmUpTimer.isRunning) uiState.warmUpTimer.formattedRemaining else "PEMANAS",
                    silentOn = uiState.settings.silenceMode,
                    accent = RacingAmber,
                    darkSurface = isDarkTheme,
                    onToggleProximity = onToggleAutoStart,
                    onToggleVibration = onToggleVibrationSensor,
                    onClickWarmUp = onOpenWarmUpSheet,
                    onToggleSilent = onToggleSilence
                )
            }
        }
    }
}

// ============================================================================
// KONSEP C: DAYLIGHT PEARL LUXURY (APPLE CARKEY / TESLA — OUTDOOR READABLE)
// ============================================================================
@Composable
private fun DaylightPearlCockpit(
    uiState: WifiMotorUiState,
    onSelectVehicleMode: (VehicleMode) -> Unit,
    onCycleThemeStyle: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    onToggleIgnition: () -> Unit,
    onToggleAutoStart: () -> Unit,
    onToggleSilence: () -> Unit,
    onToggleVibrationSensor: () -> Unit,
    onOpenWarmUpSheet: () -> Unit,
    onOpenVehiclePicker: () -> Unit,
    onRefreshConnection: () -> Unit
) {
    val isCar = uiState.isCarMode
    val isRunning = uiState.ignitionOn || uiState.engineStartedInCycle
    val tempSuffix = uiState.moduleTempC?.let { " • %.0f°C".format(it) }.orEmpty()
    val battLabel = (uiState.moduleBatteryVolts?.let { "%.1fV Aki".format(it) } ?: "12V Siaga") + tempSuffix

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PearlBorder, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        color = PearlBg,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Bar: SARAMA + MOTOR|MOBIL + BLE Connected + Theme
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "SARAMA",
                    color = PearlInk,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                CompactVehiclePillSwitcher(
                    selected = uiState.settings.vehicleMode,
                    effective = uiState.effectiveVehicleMode,
                    accent = PearlBlue,
                    darkSurface = false,
                    onSelect = onSelectVehicleMode
                )
                ThemeCycleChip(
                    label = "Utama",
                    accent = PearlBlue,
                    darkSurface = false,
                    onClick = onCycleThemeStyle
                )
            }

            // Studio Pedestal Vehicle Hero Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(UNIFORM_HERO_IMAGE_HEIGHT)
                    .clickable(onClick = onOpenVehiclePicker),
                shape = RoundedCornerShape(22.dp),
                color = PearlCard,
                shadowElevation = 2.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    VehicleRadarCanvas(
                        isCar = isCar,
                        accent = PearlBlue,
                        radarActive = uiState.settings.autoStartEnabled,
                        hazardBlink = isCar && uiState.carHazardOn,
                        engineGlow = isRunning,
                        isLightMode = true,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Status koneksi kiri atas
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .clickable(onClick = onRefreshConnection),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (uiState.isModuleConnected) MotorEmerald else PearlMuted)
                        )
                        Text(
                            text = if (uiState.isBleActive) "BLE 5.0 · Terhubung" else if (uiState.isModuleConnected) "Wi-Fi · Aktif" else "Terputus",
                            color = PearlMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    // Floating pill kanan atas: Terkunci · 12.6V Aki
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        shape = RoundedCornerShape(50),
                        color = PearlBg
                    ) {
                        Text(
                            text = "${if (uiState.lockModeAman || uiState.carDoorsLocked) "Terkunci" else "Siap"} · $battLabel",
                            color = PearlInk,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Centerpiece: Mode Aman / Kunci | Circular HIDUPKAN | Mode Normal / Buka
            val lockActive = if (isCar) uiState.carDoorsLocked else uiState.lockModeAman
            val normalActive = !lockActive
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (lockActive) AlertCrimson else PearlCard,
                    shadowElevation = if (lockActive) 0.dp else 2.dp,
                    modifier = Modifier
                        .border(
                            width = if (lockActive) 1.5.dp else 1.dp,
                            color = if (lockActive) AlertCrimson else PearlBorder,
                            shape = RoundedCornerShape(50)
                        )
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onExecuteAction(if (isCar) MotorAction.CAR_LOCK else MotorAction.MODE_AMAN)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (lockActive) Color.White else PearlBorder)
                        )
                        Text(
                            text = if (isCar) "Kunci Pintu" else "Mode Aman",
                            color = if (lockActive) Color.White else PearlInk,
                            fontSize = 11.5.sp,
                            fontWeight = if (lockActive) FontWeight.Bold else FontWeight.SemiBold
                        )
                    }
                }

                TactileStartStopButton(
                    isRunning = isRunning,
                    isLocked = uiState.lockModeAman,
                    ringColor = if (isRunning) MotorEmerald else PearlBlue,
                    isLightMode = true,
                    onTriggerStartStop = {
                        if (isCar) {
                            onExecuteAction(if (isRunning) MotorAction.CAR_ENGINE_STOP else MotorAction.CAR_ENGINE_START)
                        } else {
                            onExecuteAction(if (isRunning) MotorAction.IGNITION_OFF else MotorAction.DIRECT_START)
                        }
                    }
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (normalActive) MotorEmerald else PearlCard,
                    shadowElevation = if (normalActive) 0.dp else 2.dp,
                    modifier = Modifier
                        .border(
                            width = if (normalActive) 1.5.dp else 1.dp,
                            color = if (normalActive) MotorEmerald else PearlBorder,
                            shape = RoundedCornerShape(50)
                        )
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onExecuteAction(if (isCar) MotorAction.CAR_UNLOCK else MotorAction.MODE_NORMAL)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (normalActive) Color.White else PearlBorder)
                        )
                        Text(
                            text = if (isCar) "Buka Pintu" else "Mode Normal",
                            color = if (normalActive) Color.White else PearlInk,
                            fontSize = 11.5.sp,
                            fontWeight = if (normalActive) FontWeight.Bold else FontWeight.SemiBold
                        )
                    }
                }
            }

            // 2x2 Minimalist White Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassActionTile(
                    title = if (isCar) "AC & Audio" else "Kontak Motor",
                    subtitle = if (isCar) {
                        if (uiState.carAcOn) "Kelistrikan Aktif" else "Kelistrikan Mati"
                    } else {
                        if (uiState.ignitionOn) "Kontak Aktif" else "Kontak Mati"
                    },
                    iconRes = if (isCar) R.drawable.ic_btn_ac_fan else R.drawable.ic_btn_ignition_key,
                    active = if (isCar) uiState.carAcOn else uiState.ignitionOn,
                    accent = PearlBlue,
                    darkSurface = false,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (isCar) onExecuteAction(if (uiState.carAcOn) MotorAction.CAR_AC_OFF else MotorAction.CAR_AC_ON)
                        else onToggleIgnition()
                    }
                )
                GlassActionTile(
                    title = if (isCar) "Lampu Hazard" else "Buka Jok",
                    subtitle = if (isCar) {
                        if (uiState.carHazardOn) "Lampu Berkedip" else "Lampu Mati"
                    } else {
                        "Buka Bagasi Jok"
                    },
                    iconRes = if (isCar) R.drawable.ic_btn_hazard else R.drawable.ic_btn_seat_open,
                    active = isCar && uiState.carHazardOn,
                    accent = MotorEmerald,
                    darkSurface = false,
                    modifier = Modifier.weight(1f),
                    onClick = { onExecuteAction(if (isCar) MotorAction.CAR_HAZARD_TOGGLE else MotorAction.SEAT) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassActionTile(
                    title = if (isCar) "Cari Mobil" else "Cari Motor",
                    subtitle = if (isCar) "Sirine & Lampu Sein" else "Buzzer & Lampu Sein",
                    iconRes = if (isCar) R.drawable.ic_btn_siren_horn else R.drawable.ic_btn_finder_radar,
                    active = false,
                    accent = PearlBlue,
                    darkSurface = false,
                    modifier = Modifier.weight(1f),
                    onClick = { onExecuteAction(if (isCar) MotorAction.CAR_SIRINE_ON else MotorAction.FIND_MOTOR) }
                )
                GlassActionTile(
                    title = if (isCar) {
                        if (uiState.lockModeAman) "Mode Aman" else "Mode Normal"
                    } else {
                        "Pemanas Mesin"
                    },
                    subtitle = if (isCar) {
                        if (uiState.lockModeAman) "Terkunci Aman • Aktif" else "Siap Jalan • Aktif"
                    } else {
                        if (uiState.warmUpTimer.isRunning) uiState.warmUpTimer.formattedRemaining else "Atur Waktu Panas"
                    },
                    iconRes = if (isCar) R.drawable.ic_btn_shield_safe else R.drawable.ic_btn_warmup_timer,
                    active = if (isCar) true else uiState.warmUpTimer.isRunning,
                    accent = if (isCar && uiState.lockModeAman) AlertCrimson else MotorEmerald,
                    darkSurface = false,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (isCar) {
                            onExecuteAction(if (uiState.lockModeAman) MotorAction.CAR_MODE_NORMAL else MotorAction.CAR_MODE_AMAN)
                        } else {
                            onOpenWarmUpSheet()
                        }
                    }
                )
            }

            // Clean iOS-Style Automation Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PearlCard,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PearlBorder, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isCar) "Otomatisasi Mobil" else "Otomatisasi Motor",
                        color = PearlInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isCar) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PearlSwitchItem("Otomatis", uiState.settings.autoStartEnabled) {
                                onExecuteAction(if (uiState.settings.autoStartEnabled) MotorAction.CAR_PROXIMITY_OFF else MotorAction.CAR_PROXIMITY_ON)
                            }
                            PearlSwitchItem("Alarm Rem", uiState.carAlarmBrake) {
                                onExecuteAction(if (uiState.carAlarmBrake) MotorAction.CAR_ALARM_REM_OFF else MotorAction.CAR_ALARM_REM_ON)
                            }
                            PearlSwitchItem(if (uiState.settings.silenceMode) "Senyap" else "Bunyi", uiState.settings.silenceMode) {
                                onExecuteAction(if (uiState.settings.silenceMode) MotorAction.CAR_SILENT_OFF else MotorAction.CAR_SILENT_ON)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PearlSwitchItem("Otomatis", uiState.settings.autoStartEnabled, onToggleAutoStart)
                            PearlSwitchItem("Getar", uiState.settings.vibrationSensorEnabled, onToggleVibrationSensor)
                            PearlSwitchItem(if (uiState.settings.silenceMode) "Senyap" else "Bunyi", uiState.settings.silenceMode, onToggleSilence)
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// KOMPONEN PENDUKUNG & ANIMASI CANVAS
// ============================================================================

@Composable
private fun TactileStartStopButton(
    isRunning: Boolean,
    isLocked: Boolean,
    ringColor: Color,
    isLightMode: Boolean,
    onTriggerStartStop: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var isHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }
    val animatedSweep by animateFloatAsState(
        targetValue = if (isHolding) holdProgress else if (isRunning) 1f else 0.72f,
        animationSpec = tween(120),
        label = "start_ring_sweep"
    )

    val outerSize = if (isLightMode) 88.dp else 96.dp

    Box(
        modifier = Modifier
            .size(outerSize)
            .clip(CircleShape)
            .pointerInput(isRunning, isLocked) {
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val job = scope.launch {
                            val steps = 16
                            for (i in 1..steps) {
                                holdProgress = i / steps.toFloat()
                                delay(35L)
                            }
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTriggerStartStop()
                            isHolding = false
                            holdProgress = 0f
                        }
                        tryAwaitRelease()
                        if (job.isActive) {
                            job.cancel()
                            isHolding = false
                            holdProgress = 0f
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Outer metallic ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isLightMode) {
                        listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFFCBD5E1))
                    } else {
                        listOf(Color(0xFF283244), Color(0xFF141923), Color(0xFF0A0D12))
                    },
                    center = center,
                    radius = radius
                ),
                radius = radius - 4.dp.toPx()
            )

            // Soft LED glow halo
            drawCircle(
                color = ringColor.copy(alpha = if (isHolding) 0.35f else 0.16f),
                radius = radius - 6.dp.toPx(),
                style = Stroke(width = 8.dp.toPx())
            )

            // Sweep LED progress ring
            val strokePx = 4.5.dp.toPx()
            val inset = 9.dp.toPx()
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2, size.height - inset * 2),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (isLightMode) "" else "MESIN",
                color = if (isLightMode) PearlMuted else Color(0xFF94A3B8),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp
            )
            Text(
                text = when {
                    isLocked -> "TERKUNCI"
                    isRunning -> "MATIKAN"
                    isLightMode -> "HIDUPKAN"
                    else -> "HIDUP / MATI"
                },
                color = if (isLightMode) PearlInk else Color.White,
                fontSize = if (isLightMode) 13.sp else 11.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
            if (!isLightMode) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isHolding) "MENYALAKAN..." else if (isRunning) "TAHAN MATI" else "TAHAN HIDUP",
                    color = ringColor.copy(alpha = 0.90f),
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
private fun SlideToStartBar(
    isRunning: Boolean,
    isLocked: Boolean,
    isDarkTheme: Boolean = true,
    onConfirmed: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    val animatedOffset by animateFloatAsState(
        targetValue = dragOffsetPx,
        animationSpec = spring(stiffness = 500f),
        label = "slide_offset"
    )

    val trackGradient = when {
        isDarkTheme && isRunning -> listOf(Color(0xFF1E293B), Color(0xFF7F1D1D))
        isDarkTheme -> listOf(Color(0xFF5C0F14), Color(0xFF991B1B), Color(0xFFB45309))
        isRunning -> listOf(Color(0xFFFEE2E2), Color(0xFFFECACA))
        else -> listOf(Color(0xFFFFF7ED), Color(0xFFFFEDD5), Color(0xFFFEE2E2))
    }
    val labelInk = if (isDarkTheme) Color.White.copy(alpha = 0.92f) else Color(0xFF9A3412)
    val borderColor = if (isDarkTheme) RacingAmber.copy(alpha = 0.65f) else RacingAmber.copy(alpha = 0.50f)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(trackGradient))
            .border(1.5.dp, borderColor, RoundedCornerShape(24.dp))
            .padding(4.dp)
    ) {
        val thumbSizePx = with(density) { 38.dp.toPx() }
        val maxDragPx = (constraints.maxWidth - thumbSizePx).coerceAtLeast(1f)

        Text(
            text = when {
                isLocked -> "BUKA MODE AMAN DULU"
                isRunning -> "GESER UNTUK MATIKAN MESIN  >>>"
                else -> "GESER UNTUK HIDUPKAN MESIN  >>>"
            },
            color = labelInk,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Normal,
            letterSpacing = 0.8.sp,
            modifier = Modifier.align(Alignment.Center)
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .size(38.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(RacingAmber, RacingRed)))
                .border(1.5.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                .pointerInput(isLocked, isRunning, maxDragPx) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (!isLocked && dragOffsetPx >= maxDragPx * 0.78f) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onConfirmed()
                            }
                            dragOffsetPx = 0f
                        },
                        onDragCancel = { dragOffsetPx = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            if (!isLocked) {
                                dragOffsetPx = (dragOffsetPx + dragAmount).coerceIn(0f, maxDragPx)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_btn_engine_power),
                contentDescription = "Start",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun VehicleRadarCanvas(
    isCar: Boolean,
    accent: Color,
    radarActive: Boolean,
    hazardBlink: Boolean,
    engineGlow: Boolean,
    isLightMode: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "radar_anim")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "radar_pulse"
    )
    val blink by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(450, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hazard_blink"
    )

    val vehicleDrawableRes = when {
        isCar && isLightMode -> R.drawable.hero_car_pearl
        isCar -> R.drawable.hero_car_dark
        isLightMode -> R.drawable.hero_motor_pearl
        else -> R.drawable.hero_motor_dark
    }

    Box(
        modifier = modifier.background(if (isLightMode) Color.White else Color(0xFF0B0D12)),
        contentAlignment = Alignment.Center
    ) {
        // Studio 3D Vehicle Render (adaptif & proporsional di Mode Gelap maupun Mode Terang)
        Image(
            painter = painterResource(id = vehicleDrawableRes),
            contentDescription = if (isCar) "Mobil AUTORA PRO" else "Motor BIKORA PRO",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 4.dp)
        )

        // Overlay animasi radar proximity, engine glow, & lampu hazard
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            if (radarActive) {
                for (i in 0..2) {
                    val frac = (pulse + i / 3f) % 1f
                    val r = (size.minDimension * 0.22f) + frac * (size.minDimension * 0.50f)
                    drawCircle(
                        color = accent.copy(alpha = (1f - frac) * (if (isLightMode) 0.26f else 0.36f)),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                }
            }

            if (engineGlow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(MotorEmerald.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = size.minDimension * 0.48f
                    ),
                    radius = size.minDimension * 0.48f,
                    center = Offset(cx, cy)
                )
            }

            if (isCar && hazardBlink) {
                val glowR = 14.dp.toPx()
                drawCircle(color = HazardAmber.copy(alpha = blink * 0.65f), radius = glowR, center = Offset(cx - 72.dp.toPx(), cy + 8.dp.toPx()))
                drawCircle(color = HazardAmber.copy(alpha = blink * 0.65f), radius = glowR, center = Offset(cx + 72.dp.toPx(), cy + 8.dp.toPx()))
            }
        }
    }
}

@Composable
private fun RacingHudArcCanvas(
    isCar: Boolean,
    isRunning: Boolean,
    isLocked: Boolean,
    batteryVolts: Float,
    isLightMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val accent = if (isLocked) RacingRed else RacingAmber
    val vehicleDrawableRes = when {
        isCar && isLightMode -> R.drawable.hero_car_pearl
        isCar -> R.drawable.hero_car_dark
        isLightMode -> R.drawable.hero_motor_pearl
        else -> R.drawable.hero_motor_dark
    }

    Box(
        modifier = modifier.background(if (isLightMode) Color.White else Color(0xFF0B0D12)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = vehicleDrawableRes),
            contentDescription = if (isCar) "Mobil AUTORA PRO HUD" else "Motor BIKORA PRO HUD",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 4.dp)
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.44f

            // Left & right HUD gauge arcs
            drawArc(
                color = accent.copy(alpha = 0.40f),
                startAngle = 140f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = Offset(cx - r * 1.55f, cy - r),
                size = Size(r * 3.1f, r * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = accent.copy(alpha = 0.40f),
                startAngle = -40f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = Offset(cx - r * 1.55f, cy - r),
                size = Size(r * 3.1f, r * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Voltage active arc segment
            val voltFrac = ((batteryVolts - 10.5f) / 4.5f).coerceIn(0.1f, 1f)
            drawArc(
                color = if (isRunning) MotorEmerald else accent,
                startAngle = 220f - (80f * voltFrac),
                sweepAngle = 80f * voltFrac,
                useCenter = false,
                topLeft = Offset(cx - r * 1.55f, cy - r),
                size = Size(r * 3.1f, r * 2f),
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun TelemetryStripRow(
    batteryVolts: Float?,
    moduleTempC: Float? = null,
    isBle: Boolean,
    isConnected: Boolean,
    statusText: String,
    accent: Color,
    darkSurface: Boolean
) {
    val bg = if (darkSurface) ObsidianCard else PearlCard
    val border = if (darkSurface) ObsidianBorder else PearlBorder
    val ink = if (darkSurface) Color.White else PearlInk
    val battText = batteryVolts?.let { "%.1fV".format(it) } ?: "--.-V"
    val battColor = when {
        batteryVolts == null -> PearlMuted
        batteryVolts < 11.6f -> AlertCrimson
        batteryVolts > 14.8f -> HazardAmber
        else -> MotorEmerald
    }
    val tempColor = when {
        moduleTempC == null -> PearlMuted
        moduleTempC >= 75f -> AlertCrimson
        moduleTempC >= 60f -> HazardAmber
        else -> MotorEmerald
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Aki
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = battText,
                    color = ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
                Text(text = "AKI", color = PearlMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.10f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(((batteryVolts ?: 12.4f) - 10.5f).div(4.2f).coerceIn(0.15f, 1f))
                        .height(3.dp)
                        .background(battColor)
                )
            }
        }

        if (moduleTempC != null) {
            Column(
                modifier = Modifier.weight(0.85f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "%.0f°C".format(moduleTempC),
                        color = if (moduleTempC >= 60f) tempColor else ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(text = "SUHU", color = PearlMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(((moduleTempC - 20f) / 65f).coerceIn(0.15f, 1f))
                            .height(3.dp)
                            .background(tempColor)
                    )
                }
            }
        }

        // BLE / Wi-Fi
        Text(
            text = if (isBle) "BLE 5.0" else if (isConnected) "WI-FI" else "TERPUTUS",
            color = if (isConnected) accent else PearlMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )

        // Shield status
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = statusText,
                color = ink,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun GlassActionTile(
    title: String,
    subtitle: String,
    @androidx.annotation.DrawableRes iconRes: Int,
    active: Boolean,
    accent: Color,
    darkSurface: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = when {
        darkSurface && active -> accent.copy(alpha = 0.18f)
        darkSurface -> ObsidianCard
        active -> accent.copy(alpha = 0.12f)
        else -> PearlCard
    }
    val border = if (active) accent.copy(alpha = 0.75f) else if (darkSurface) ObsidianBorder else PearlBorder
    val titleColor = if (darkSurface) Color.White else PearlInk
    val subColor = if (active) accent else PearlMuted

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(if (active) 1.5.dp else 1.dp, border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = if (active) 0.24f else 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = if (active || !darkSurface) accent else Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(16.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = titleColor,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = subColor,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (active) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
    }
}

@Composable
private fun RacingLedSwitchTile(
    title: String,
    subtitle: String,
    ledActive: Boolean,
    ledColor: Color,
    darkSurface: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tileBg = if (darkSurface) RacingCard else PearlCard
    val tileBorder = when {
        ledActive -> ledColor.copy(alpha = 0.65f)
        darkSurface -> Color(0x26FFFFFF)
        else -> PearlBorder
    }
    val inactiveLed = if (darkSurface) Color(0xFF334155) else Color(0xFFCBD5E1)
    val titleColor = if (darkSurface) Color.White else PearlInk
    val subColor = if (ledActive) ledColor else if (darkSurface) Color(0xFF94A3B8) else PearlMuted

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(tileBg)
            .border(1.dp, tileBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Top Glowing LED Strip
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (ledActive) ledColor else inactiveLed)
        )
        Text(
            text = title,
            color = titleColor,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Normal,
            maxLines = 1
        )
        Text(
            text = subtitle,
            color = subColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun CarAutomationPillsRow(
    title: String,
    proximityOn: Boolean,
    alarmRemOn: Boolean,
    modeAmanOn: Boolean,
    silentOn: Boolean,
    accent: Color,
    darkSurface: Boolean = true,
    onToggleProximity: () -> Unit,
    onToggleAlarmRem: () -> Unit,
    onToggleModeAman: () -> Unit,
    onToggleSilent: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            color = if (darkSurface) Color(0xFF94A3B8) else PearlMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AutoPillChip("OTOMATIS", proximityOn, accent, darkSurface, Modifier.weight(1f), onToggleProximity)
            AutoPillChip("ALARM REM", alarmRemOn, HazardAmber, darkSurface, Modifier.weight(1f), onToggleAlarmRem)
            AutoPillChip(
                label = if (modeAmanOn) "AMAN" else "NORMAL",
                active = true,
                accent = if (modeAmanOn) AlertCrimson else MotorEmerald,
                darkSurface = darkSurface,
                modifier = Modifier.weight(1f),
                onClick = onToggleModeAman
            )
            AutoPillChip(
                label = if (silentOn) "SENYAP" else "BUNYI",
                active = true,
                accent = if (silentOn) HazardAmber else MotorEmerald,
                darkSurface = darkSurface,
                modifier = Modifier.weight(1f),
                onClick = onToggleSilent
            )
        }
    }
}

@Composable
private fun AutomationPillsRow(
    title: String,
    proximityOn: Boolean,
    vibrationOn: Boolean,
    warmUpRunning: Boolean,
    warmUpLabel: String,
    silentOn: Boolean,
    accent: Color,
    darkSurface: Boolean,
    onToggleProximity: () -> Unit,
    onToggleVibration: () -> Unit,
    onClickWarmUp: () -> Unit,
    onToggleSilent: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            color = if (darkSurface) Color(0xFF94A3B8) else PearlMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AutoPillChip("OTOMATIS", proximityOn, accent, darkSurface, Modifier.weight(1f), onToggleProximity)
            AutoPillChip("GETAR", vibrationOn, accent, darkSurface, Modifier.weight(1f), onToggleVibration)
            AutoPillChip(warmUpLabel, warmUpRunning, MotorEmerald, darkSurface, Modifier.weight(1f), onClickWarmUp)
            AutoPillChip(
                label = if (silentOn) "SENYAP" else "BUNYI",
                active = true,
                accent = if (silentOn) HazardAmber else MotorEmerald,
                darkSurface = darkSurface,
                modifier = Modifier.weight(1f),
                onClick = onToggleSilent
            )
        }
    }
}

@Composable
private fun AutoPillChip(
    label: String,
    active: Boolean,
    accent: Color,
    darkSurface: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = when {
        active && darkSurface -> accent.copy(alpha = 0.18f)
        active -> accent.copy(alpha = 0.12f)
        darkSurface -> Color(0xFF151A26)
        else -> PearlCard
    }
    val border = when {
        active -> accent
        darkSurface -> Color(0x22FFFFFF)
        else -> PearlBorder
    }
    val dotColor = if (active) accent else if (darkSurface) Color(0xFF475569) else Color(0xFFCBD5E1)
    val labelColor = when {
        active && darkSurface -> Color.White
        active -> PearlInk
        darkSurface -> Color(0xFF94A3B8)
        else -> PearlMuted
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            color = labelColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ConnectionMiniPill(
    isConnected: Boolean,
    isBle: Boolean,
    rssi: Int?,
    accent: Color,
    darkSurface: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (darkSurface) ObsidianCard else PearlCard)
            .border(1.dp, if (darkSurface) ObsidianBorder else PearlBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Radar,
            contentDescription = null,
            tint = if (isConnected) accent else PearlMuted,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = rssi?.let { "${it}dBm" } ?: if (isConnected) "ON" else "OFF",
            color = if (darkSurface) Color.White else PearlInk,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun CompactVehiclePillSwitcher(
    selected: VehicleMode,
    effective: VehicleMode,
    accent: Color,
    darkSurface: Boolean,
    onSelect: (VehicleMode) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (darkSurface) ObsidianCard else Color(0xFFE2E8F0))
            .border(1.dp, if (darkSurface) ObsidianBorder else PearlBorder, RoundedCornerShape(50))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        VehicleMode.entries.forEach { mode ->
            val isSel = selected == mode
            val isEff = selected == VehicleMode.AUTO && effective == mode
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isSel) accent else Color.Transparent)
                    .clickable { onSelect(mode) }
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = mode.shortLabel.uppercase(),
                    color = when {
                        isSel -> if (darkSurface) Color(0xFF090D16) else Color.White
                        isEff -> accent
                        darkSurface -> Color(0xFF94A3B8)
                        else -> PearlMuted
                    },
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun ThemeCycleChip(
    label: String,
    accent: Color,
    darkSurface: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (darkSurface) ObsidianCard else PearlCard)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Palette,
            contentDescription = "Ganti Tema",
            tint = accent,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            color = if (darkSurface) Color.White else PearlInk,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PearlSwitchItem(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.clickable(onClick = onToggle)
    ) {
        Text(
            text = label,
            color = PearlInk,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PearlBlue,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFCBD5E1)
            )
        )
    }
}

// ============================================================================
// KONSEP 1: HYPER-GLASS FLOATING (APPLE CARPLAY ULTRA / TESLA VISION)
// ============================================================================
@Composable
private fun HyperGlassFloatingCockpit(
    uiState: WifiMotorUiState,
    isDarkTheme: Boolean,
    onSelectVehicleMode: (VehicleMode) -> Unit,
    onCycleThemeStyle: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    onToggleIgnition: () -> Unit,
    onToggleAutoStart: () -> Unit,
    onToggleSilence: () -> Unit,
    onToggleVibrationSensor: () -> Unit,
    onOpenWarmUpSheet: () -> Unit,
    onOpenVehiclePicker: () -> Unit,
    onRefreshConnection: () -> Unit
) {
    val isCar = uiState.isCarMode
    val isRunning = uiState.ignitionOn || uiState.engineStartedInCycle
    val accent = when {
        uiState.lockModeAman -> HazardAmber
        isCar && isDarkTheme -> CarIceBlue
        isCar -> PearlBlue
        isDarkTheme -> MotorCyan
        else -> MotorEmerald
    }
    val surfaceBg = if (isDarkTheme) Color(0xFF070A0F) else Color(0xFFF6F8FC)
    val cardBg = if (isDarkTheme) Color(0xFF111622) else Color.White
    val borderCol = if (isDarkTheme) Color(0x18FFFFFF) else PearlBorder
    val ink = if (isDarkTheme) Color.White else PearlInk
    val muted = if (isDarkTheme) Color(0xFF94A3B8) else PearlMuted
    val tempSuffix = uiState.moduleTempC?.let { " • %.0f°C".format(it) }.orEmpty()
    val battText = (uiState.moduleBatteryVolts?.let { "%.1fV".format(it) } ?: "12V") + tempSuffix

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderCol, RoundedCornerShape(30.dp)),
        shape = RoundedCornerShape(30.dp),
        color = surfaceBg,
        shadowElevation = if (isDarkTheme) 10.dp else 5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Clean Header: Brand + Vehicle Switcher + Theme Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.clickable(onClick = onOpenVehiclePicker)) {
                    Text(
                        text = if (isCar) "AUTORA PRO" else "BIKORA PRO",
                        color = ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = uiState.selectedMotor?.name ?: if (isCar) "SmartKey Mobil" else "SmartKey Motor",
                        color = muted,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                CompactVehiclePillSwitcher(
                    selected = uiState.settings.vehicleMode,
                    effective = uiState.effectiveVehicleMode,
                    accent = accent,
                    darkSurface = isDarkTheme,
                    onSelect = onSelectVehicleMode
                )
                ThemeCycleChip(
                    label = "Melayang",
                    accent = accent,
                    darkSurface = isDarkTheme,
                    onClick = onCycleThemeStyle
                )
            }

            // Seamless Floating Vehicle Stage
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (isDarkTheme) Color(0xFF0B0D12) else Color.White)
                    .border(1.dp, borderCol, RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenVehiclePicker)
                    .padding(bottom = 6.dp)
            ) {
                VehicleRadarCanvas(
                    isCar = isCar,
                    accent = accent,
                    radarActive = uiState.settings.autoStartEnabled,
                    hazardBlink = isCar && uiState.carHazardOn,
                    engineGlow = isRunning,
                    isLightMode = !isDarkTheme,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(UNIFORM_HERO_IMAGE_HEIGHT)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .clickable(onClick = onRefreshConnection),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "● ${if (uiState.isBleActive) "BLE 5.0" else if (uiState.isModuleConnected) "Wi-Fi" else "Terputus"} · $battText",
                        color = if (uiState.isModuleConnected) accent else muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (uiState.lockModeAman) "TERKUNCI" else if (isRunning) "MESIN AKTIF" else "SIAGA",
                        color = if (uiState.lockModeAman) HazardAmber else if (isRunning) MotorEmerald else muted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            // Floating 3-Action Bar: Mode Aman/Normal | Circular HIDUPKAN | Buka Pintu/Jok
            val leftLockAccent = if (isCar) {
                if (uiState.carDoorsLocked) HazardAmber else borderCol
            } else {
                if (uiState.lockModeAman) AlertCrimson else MotorEmerald
            }
            val leftIsHighlighted = if (isCar) uiState.carDoorsLocked else true
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (leftIsHighlighted) leftLockAccent.copy(alpha = if (isDarkTheme) 0.18f else 0.12f) else cardBg)
                        .border(if (leftIsHighlighted) 1.5.dp else 1.dp, leftLockAccent, RoundedCornerShape(18.dp))
                        .clickable {
                            onExecuteAction(
                                if (isCar) MotorAction.CAR_LOCK
                                else if (uiState.lockModeAman) MotorAction.MODE_NORMAL else MotorAction.MODE_AMAN
                            )
                        }
                        .padding(vertical = 11.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (leftIsHighlighted) leftLockAccent else muted.copy(alpha = 0.4f))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isCar) {
                            if (uiState.carDoorsLocked) "Terkunci" else "Kunci Pintu"
                        } else {
                            if (uiState.lockModeAman) "Mode Aman" else "Mode Normal"
                        },
                        color = if (leftIsHighlighted) leftLockAccent else ink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(if (isRunning) MotorEmerald else accent)
                        .border(2.dp, Color.White.copy(alpha = if (isDarkTheme) 0.35f else 0.85f), CircleShape)
                        .clickable {
                            if (isCar) {
                                onExecuteAction(if (isRunning) MotorAction.CAR_ENGINE_STOP else MotorAction.CAR_ENGINE_START)
                            } else {
                                onExecuteAction(if (isRunning) MotorAction.IGNITION_OFF else MotorAction.DIRECT_START)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_btn_engine_power),
                            contentDescription = "Hidupkan atau Matikan",
                            tint = if (isDarkTheme) Color(0xFF06121A) else Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = if (isRunning) "MATIKAN" else "HIDUPKAN",
                            color = if (isDarkTheme) Color(0xFF06121A) else Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                val rightUnlockActive = isCar && !uiState.carDoorsLocked && uiState.isModuleConnected
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (rightUnlockActive) MotorEmerald.copy(alpha = if (isDarkTheme) 0.18f else 0.12f) else cardBg)
                        .border(if (rightUnlockActive) 1.5.dp else 1.dp, if (rightUnlockActive) MotorEmerald else borderCol, RoundedCornerShape(18.dp))
                        .clickable { onExecuteAction(if (isCar) MotorAction.CAR_UNLOCK else MotorAction.SEAT) }
                        .padding(vertical = 11.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = if (isCar) R.drawable.ic_btn_unlock_door else R.drawable.ic_btn_seat_open),
                        contentDescription = null,
                        tint = if (rightUnlockActive) MotorEmerald else accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isCar) {
                            if (rightUnlockActive) "Terbuka" else "Buka Pintu"
                        } else {
                            "Buka Jok"
                        },
                        color = if (rightUnlockActive) MotorEmerald else ink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            // 2x2 Status-Dot Floating Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HyperStatusPill(
                    label = if (isCar) {
                        if (uiState.carAcOn) "AC & Audio Aktif" else "AC & Audio"
                    } else {
                        if (uiState.ignitionOn) "Kontak Aktif" else "Kontak Motor"
                    },
                    iconRes = if (isCar) R.drawable.ic_btn_ac_fan else R.drawable.ic_btn_ignition_key,
                    active = if (isCar) uiState.carAcOn else uiState.ignitionOn,
                    accent = accent,
                    cardBg = cardBg,
                    borderCol = borderCol,
                    ink = ink,
                    muted = muted,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (isCar) onExecuteAction(if (uiState.carAcOn) MotorAction.CAR_AC_OFF else MotorAction.CAR_AC_ON)
                        else onToggleIgnition()
                    }
                )
                HyperStatusPill(
                    label = if (isCar) {
                        if (uiState.carHazardOn) "Hazard Aktif" else "Lampu Hazard"
                    } else {
                        "Cari Motor"
                    },
                    iconRes = if (isCar) R.drawable.ic_btn_hazard else R.drawable.ic_btn_finder_radar,
                    active = isCar && uiState.carHazardOn,
                    accent = HazardAmber,
                    cardBg = cardBg,
                    borderCol = borderCol,
                    ink = ink,
                    muted = muted,
                    modifier = Modifier.weight(1f),
                    onClick = { onExecuteAction(if (isCar) MotorAction.CAR_HAZARD_TOGGLE else MotorAction.FIND_MOTOR) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HyperStatusPill(
                    label = if (isCar) {
                        "Sirine Mobil"
                    } else {
                        if (uiState.warmUpTimer.isRunning) "Pemanas ${uiState.warmUpTimer.formattedRemaining}" else "Pemanas Mesin"
                    },
                    iconRes = if (isCar) R.drawable.ic_btn_siren_horn else R.drawable.ic_btn_warmup_timer,
                    active = !isCar && uiState.warmUpTimer.isRunning,
                    accent = MotorEmerald,
                    cardBg = cardBg,
                    borderCol = borderCol,
                    ink = ink,
                    muted = muted,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (isCar) onExecuteAction(MotorAction.CAR_SIRINE_ON)
                        else onOpenWarmUpSheet()
                    }
                )
                HyperStatusPill(
                    label = if (isCar) {
                        if (uiState.lockModeAman) "Mode Aman" else "Mode Normal"
                    } else {
                        if (uiState.settings.silenceMode) "Mode Senyap" else "Mode Bunyi"
                    },
                    iconRes = if (isCar) R.drawable.ic_btn_shield_safe else R.drawable.ic_btn_siren_horn,
                    active = true,
                    accent = if (isCar) {
                        if (uiState.lockModeAman) AlertCrimson else MotorEmerald
                    } else {
                        if (uiState.settings.silenceMode) HazardAmber else MotorEmerald
                    },
                    cardBg = cardBg,
                    borderCol = borderCol,
                    ink = ink,
                    muted = muted,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (isCar) onExecuteAction(if (uiState.lockModeAman) MotorAction.CAR_MODE_NORMAL else MotorAction.CAR_MODE_AMAN)
                        else onToggleSilence()
                    }
                )
            }

            // Bottom Micro Automation Strip
            if (isCar) {
                CarAutomationPillsRow(
                    title = "OTOMATISASI · MOBIL",
                    proximityOn = uiState.settings.autoStartEnabled,
                    alarmRemOn = uiState.carAlarmBrake,
                    modeAmanOn = uiState.lockModeAman,
                    silentOn = uiState.settings.silenceMode,
                    accent = accent,
                    darkSurface = isDarkTheme,
                    onToggleProximity = { onExecuteAction(if (uiState.settings.autoStartEnabled) MotorAction.CAR_PROXIMITY_OFF else MotorAction.CAR_PROXIMITY_ON) },
                    onToggleAlarmRem = { onExecuteAction(if (uiState.carAlarmBrake) MotorAction.CAR_ALARM_REM_OFF else MotorAction.CAR_ALARM_REM_ON) },
                    onToggleModeAman = { onExecuteAction(if (uiState.lockModeAman) MotorAction.CAR_MODE_NORMAL else MotorAction.CAR_MODE_AMAN) },
                    onToggleSilent = { onExecuteAction(if (uiState.settings.silenceMode) MotorAction.CAR_SILENT_OFF else MotorAction.CAR_SILENT_ON) }
                )
            } else {
                AutomationPillsRow(
                    title = "OTOMATISASI · MOTOR",
                    proximityOn = uiState.settings.autoStartEnabled,
                    vibrationOn = uiState.settings.vibrationSensorEnabled,
                    warmUpRunning = uiState.warmUpTimer.isRunning,
                    warmUpLabel = if (uiState.warmUpTimer.isRunning) uiState.warmUpTimer.formattedRemaining else "PEMANAS",
                    silentOn = uiState.settings.silenceMode,
                    accent = accent,
                    darkSurface = isDarkTheme,
                    onToggleProximity = onToggleAutoStart,
                    onToggleVibration = onToggleVibrationSensor,
                    onClickWarmUp = onOpenWarmUpSheet,
                    onToggleSilent = onToggleSilence
                )
            }
        }
    }
}

@Composable
private fun HyperStatusPill(
    label: String,
    @androidx.annotation.DrawableRes iconRes: Int,
    active: Boolean,
    accent: Color,
    cardBg: Color,
    borderCol: Color,
    ink: Color,
    muted: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) accent.copy(alpha = 0.16f) else cardBg)
            .border(if (active) 1.5.dp else 1.dp, if (active) accent.copy(alpha = 0.75f) else borderCol, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = if (active) accent else ink,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                color = if (active) accent else ink,
                fontSize = 11.5.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (active) accent else muted.copy(alpha = 0.30f))
        )
    }
}

// ============================================================================
// KONSEP 3: ONE-HAND THUMB COCKPIT (ERGONOMIS 1 JEMPOL)
// ============================================================================
@Composable
private fun OneHandThumbCockpit(
    uiState: WifiMotorUiState,
    isDarkTheme: Boolean,
    onSelectVehicleMode: (VehicleMode) -> Unit,
    onCycleThemeStyle: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    onToggleIgnition: () -> Unit,
    onToggleAutoStart: () -> Unit,
    onToggleSilence: () -> Unit,
    onToggleVibrationSensor: () -> Unit,
    onOpenWarmUpSheet: () -> Unit,
    onOpenVehiclePicker: () -> Unit,
    onRefreshConnection: () -> Unit
) {
    val isCar = uiState.isCarMode
    val isRunning = uiState.ignitionOn || uiState.engineStartedInCycle
    val accent = when {
        uiState.lockModeAman -> HazardAmber
        isCar && isDarkTheme -> CarIceBlue
        isCar -> PearlBlue
        isDarkTheme -> MotorCyan
        else -> MotorEmerald
    }
    val heroBg = if (isDarkTheme) Color(0xFF0B0D12) else Color.White
    val sheetBg = if (isDarkTheme) Color(0xFF10141F) else Color(0xFFF3F6FA)
    val tileBg = if (isDarkTheme) Color(0xFF181F30) else Color.White
    val borderCol = if (isDarkTheme) Color(0x1EFFFFFF) else PearlBorder
    val ink = if (isDarkTheme) Color.White else PearlInk
    val muted = if (isDarkTheme) Color(0xFF94A3B8) else PearlMuted
    val tempSuffix = uiState.moduleTempC?.let { " • %.0f°C".format(it) }.orEmpty()
    val battText = (uiState.moduleBatteryVolts?.let { "%.1fV".format(it) } ?: "12V") + tempSuffix

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderCol, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        color = heroBg,
        shadowElevation = if (isDarkTheme) 10.dp else 5.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Uninterrupted Showcase Half
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(heroBg)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isCar) "AUTORA" else "BIKORA",
                        color = ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        modifier = Modifier.clickable(onClick = onOpenVehiclePicker)
                    )
                    CompactVehiclePillSwitcher(
                        selected = uiState.settings.vehicleMode,
                        effective = uiState.effectiveVehicleMode,
                        accent = accent,
                        darkSurface = isDarkTheme,
                        onSelect = onSelectVehicleMode
                    )
                    ThemeCycleChip(
                        label = "1 Jempol",
                        accent = accent,
                        darkSurface = isDarkTheme,
                        onClick = onCycleThemeStyle
                    )
                }

                VehicleRadarCanvas(
                    isCar = isCar,
                    accent = accent,
                    radarActive = uiState.settings.autoStartEnabled,
                    hazardBlink = isCar && uiState.carHazardOn,
                    engineGlow = isRunning,
                    isLightMode = !isDarkTheme,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(UNIFORM_HERO_IMAGE_HEIGHT)
                        .clickable(onClick = onOpenVehiclePicker)
                )
            }

            // Bottom Elevated Thumb-Zone Control Sheet
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(sheetBg)
                    .border(1.dp, borderCol, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // Status mini strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onRefreshConnection),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "● ${if (uiState.isModuleConnected) "TERHUBUNG" else "TERPUTUS"} · $battText",
                        color = if (uiState.isModuleConnected) accent else muted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (uiState.lockModeAman) "MODE AMAN" else if (isRunning) "MESIN HIDUP" else "SIAGA",
                        color = if (uiState.lockModeAman) HazardAmber else if (isRunning) MotorEmerald else muted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Big 3-Column Thumb Primary Row: [Mode Aman/Normal] | [GIANT MESIN] | [Buka/Jok]
                val thumbLockAccent = if (isCar) {
                    if (uiState.carDoorsLocked) HazardAmber else borderCol
                } else {
                    if (uiState.lockModeAman) AlertCrimson else MotorEmerald
                }
                val thumbLeftActive = if (isCar) uiState.carDoorsLocked else true
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (thumbLeftActive) thumbLockAccent.copy(alpha = if (isDarkTheme) 0.18f else 0.12f) else tileBg)
                            .border(if (thumbLeftActive) 1.5.dp else 1.dp, thumbLockAccent, RoundedCornerShape(18.dp))
                            .clickable {
                                onExecuteAction(
                                    if (isCar) MotorAction.CAR_LOCK
                                    else if (uiState.lockModeAman) MotorAction.MODE_NORMAL else MotorAction.MODE_AMAN
                                )
                            }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (thumbLeftActive) thumbLockAccent else muted.copy(alpha = 0.35f))
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_btn_lock_door),
                            contentDescription = null,
                            tint = if (thumbLeftActive) thumbLockAccent else ink,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isCar) {
                                if (uiState.carDoorsLocked) "Terkunci" else "Kunci Pintu"
                            } else {
                                if (uiState.lockModeAman) "Mode Aman" else "Mode Normal"
                            },
                            color = if (thumbLeftActive) thumbLockAccent else ink,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (isRunning) MotorEmerald else accent)
                            .clickable {
                                if (isCar) {
                                    onExecuteAction(if (isRunning) MotorAction.CAR_ENGINE_STOP else MotorAction.CAR_ENGINE_START)
                                } else {
                                    onExecuteAction(if (isRunning) MotorAction.IGNITION_OFF else MotorAction.DIRECT_START)
                                }
                            }
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_btn_engine_power),
                            contentDescription = "Engine",
                            tint = if (isDarkTheme) Color(0xFF06131A) else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = if (isRunning) "MATIKAN" else if (isCar) "NYALAKAN" else "STARTER",
                            color = if (isDarkTheme) Color(0xFF06131A) else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(tileBg)
                            .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                            .clickable { onExecuteAction(if (isCar) MotorAction.CAR_UNLOCK else MotorAction.SEAT) }
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = if (isCar) R.drawable.ic_btn_unlock_door else R.drawable.ic_btn_seat_open),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isCar) {
                                if (!uiState.carDoorsLocked && uiState.isModuleConnected) "Terbuka" else "Buka Pintu"
                            } else {
                                "Buka Jok"
                            },
                            color = ink,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                // Secondary Wide Thumb Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HyperStatusPill(
                        label = if (isCar) {
                            if (uiState.carAcOn) "AC & Audio ON" else "AC & Audio"
                        } else {
                            if (uiState.ignitionOn) "Kontak ON" else "Kontak Motor"
                        },
                        iconRes = if (isCar) R.drawable.ic_btn_ac_fan else R.drawable.ic_btn_ignition_key,
                        active = if (isCar) uiState.carAcOn else uiState.ignitionOn,
                        accent = accent,
                        cardBg = tileBg,
                        borderCol = borderCol,
                        ink = ink,
                        muted = muted,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (isCar) onExecuteAction(if (uiState.carAcOn) MotorAction.CAR_AC_OFF else MotorAction.CAR_AC_ON)
                            else onToggleIgnition()
                        }
                    )
                    HyperStatusPill(
                        label = if (isCar) {
                            if (uiState.carHazardOn) "Hazard Aktif" else "Lampu Hazard"
                        } else {
                            "Cari Motor"
                        },
                        iconRes = if (isCar) R.drawable.ic_btn_hazard else R.drawable.ic_btn_finder_radar,
                        active = isCar && uiState.carHazardOn,
                        accent = HazardAmber,
                        cardBg = tileBg,
                        borderCol = borderCol,
                        ink = ink,
                        muted = muted,
                        modifier = Modifier.weight(1f),
                        onClick = { onExecuteAction(if (isCar) MotorAction.CAR_HAZARD_TOGGLE else MotorAction.FIND_MOTOR) }
                    )
                }

                // Compact Bottom Automation Bar with clear active indicator badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AutoPillChip(
                        label = "OTOMATIS",
                        active = uiState.settings.autoStartEnabled,
                        accent = accent,
                        darkSurface = isDarkTheme,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (isCar) onExecuteAction(if (uiState.settings.autoStartEnabled) MotorAction.CAR_PROXIMITY_OFF else MotorAction.CAR_PROXIMITY_ON)
                            else onToggleAutoStart()
                        }
                    )
                    AutoPillChip(
                        label = if (isCar) "ALARM REM" else "GETAR",
                        active = if (isCar) uiState.carAlarmBrake else uiState.settings.vibrationSensorEnabled,
                        accent = if (isCar) HazardAmber else accent,
                        darkSurface = isDarkTheme,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (isCar) onExecuteAction(if (uiState.carAlarmBrake) MotorAction.CAR_ALARM_REM_OFF else MotorAction.CAR_ALARM_REM_ON)
                            else onToggleVibrationSensor()
                        }
                    )
                    AutoPillChip(
                        label = if (isCar) {
                            if (uiState.lockModeAman) "AMAN" else "NORMAL"
                        } else {
                            if (uiState.warmUpTimer.isRunning) uiState.warmUpTimer.formattedRemaining else "PEMANAS"
                        },
                        active = if (isCar) true else uiState.warmUpTimer.isRunning,
                        accent = if (isCar && uiState.lockModeAman) AlertCrimson else MotorEmerald,
                        darkSurface = isDarkTheme,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (isCar) onExecuteAction(if (uiState.lockModeAman) MotorAction.CAR_MODE_NORMAL else MotorAction.CAR_MODE_AMAN)
                            else onOpenWarmUpSheet()
                        }
                    )
                    AutoPillChip(
                        label = if (uiState.settings.silenceMode) "SENYAP" else "BUNYI",
                        active = true,
                        accent = if (uiState.settings.silenceMode) HazardAmber else MotorEmerald,
                        darkSurface = isDarkTheme,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (isCar) onExecuteAction(if (uiState.settings.silenceMode) MotorAction.CAR_SILENT_OFF else MotorAction.CAR_SILENT_ON)
                            else onToggleSilence()
                        }
                    )
                }
            }
        }
    }
}

/**
 * Dock Utilitas & Asisten Suara yang 100% menyatu dengan gaya visual tema kokpit aktif
 * (Obsidian Radar, Sport Racing HUD, Daylight Pearl, HyperGlass Floating, One-Hand Thumb)
 * serta dipadatkan agar seluruh kokpit muat penuh dalam 1 layar tanpa perlu scroll.
 */
@Composable
fun ThemedCockpitUtilityDock(
    uiState: WifiMotorUiState,
    onToggleRemoteFisik: () -> Unit,
    onOpenParkingSheet: () -> Unit,
    onRequestSleepMode: () -> Unit,
    onToggleFloating: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    onLaunchVoiceCommand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = uiState.settings.menuLayoutStyle
    val isDarkTheme = isCockpitDarkTheme()
    val isCar = uiState.isCarMode
    val hasSeatActuator = !isCar && (uiState.selectedMotor?.hasSeatActuator ?: true)
    val hasSavedParking = uiState.settings.lastParkingSpot != null
    val floatingRunning = uiState.settings.floatingServiceRunning
    var showVoiceGuideDialog by remember { mutableStateOf(false) }

    val isHudStyle = style == MenuLayoutStyle.SPORT_HUD
    val shellCorner = when (style) {
        MenuLayoutStyle.SPORT_HUD -> 20.dp
        MenuLayoutStyle.MODERN_COMPACT -> 26.dp
        else -> 24.dp
    }
    val tileCorner = when (style) {
        MenuLayoutStyle.SPORT_HUD -> 12.dp
        MenuLayoutStyle.MINIMAL_ZEN -> 16.dp
        else -> 14.dp
    }
    val shellBgColors = when (style) {
        MenuLayoutStyle.SPORT_HUD -> if (isDarkTheme) listOf(RacingBgTop, RacingBgBottom) else listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0))
        MenuLayoutStyle.MODERN_COMPACT -> if (isDarkTheme) listOf(Color(0xFF070A0F), Color(0xFF0B101B)) else listOf(Color(0xFFF6F8FC), Color(0xFFF6F8FC))
        MenuLayoutStyle.MINIMAL_ZEN -> if (isDarkTheme) listOf(Color(0xFF10141F), Color(0xFF0D111A)) else listOf(Color(0xFFF3F6FA), Color(0xFFF3F6FA))
        MenuLayoutStyle.CLASSIC -> if (isDarkTheme) listOf(ObsidianBgTop, ObsidianBgBottom) else listOf(PearlBg, PearlBg)
    }
    val shellBorder = when (style) {
        MenuLayoutStyle.SPORT_HUD -> RacingAmber.copy(alpha = if (isDarkTheme) 0.28f else 0.40f)
        MenuLayoutStyle.MODERN_COMPACT -> if (isDarkTheme) Color(0x18FFFFFF) else PearlBorder
        MenuLayoutStyle.MINIMAL_ZEN -> if (isDarkTheme) Color(0x1EFFFFFF) else PearlBorder
        MenuLayoutStyle.CLASSIC -> if (isDarkTheme) ObsidianBorder else PearlBorder
    }
    val tileBg = when (style) {
        MenuLayoutStyle.SPORT_HUD -> if (isDarkTheme) RacingCard else PearlCard
        MenuLayoutStyle.MODERN_COMPACT -> if (isDarkTheme) Color(0xFF111622) else Color.White
        MenuLayoutStyle.MINIMAL_ZEN -> if (isDarkTheme) Color(0xFF181F30) else Color.White
        MenuLayoutStyle.CLASSIC -> if (isDarkTheme) ObsidianCard else PearlCard
    }
    val tileBorder = when (style) {
        MenuLayoutStyle.SPORT_HUD -> if (isDarkTheme) Color(0x26FFFFFF) else PearlBorder
        MenuLayoutStyle.MODERN_COMPACT -> if (isDarkTheme) Color(0x18FFFFFF) else PearlBorder
        MenuLayoutStyle.MINIMAL_ZEN -> if (isDarkTheme) Color(0x1EFFFFFF) else PearlBorder
        MenuLayoutStyle.CLASSIC -> if (isDarkTheme) ObsidianBorder else PearlBorder
    }
    val ink = if (isDarkTheme) Color.White else PearlInk
    val muted = if (isDarkTheme) Color(0xFF94A3B8) else PearlMuted
    val primaryAccent = when {
        isHudStyle -> RacingAmber
        uiState.lockModeAman -> HazardAmber
        isCar && isDarkTheme -> CarIceBlue
        isCar -> PearlBlue
        isDarkTheme -> MotorCyan
        else -> PearlBlue
    }
    val emeraldAccent = MotorEmerald
    val skyAccent = if (isDarkTheme) CarIceBlue else PearlBlue

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, shellBorder, RoundedCornerShape(shellCorner)),
        shape = RoundedCornerShape(shellCorner),
        color = shellBgColors.first(),
        shadowElevation = if (isDarkTheme) 8.dp else 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(shellBgColors))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isCar) {
                    ThemedUtilityTile(
                        label = if (hasSavedParking) "Parkir ✓" else "Parkir",
                        iconRes = R.drawable.ic_btn_parking_pin,
                        active = hasSavedParking,
                        accent = skyAccent,
                        tileBg = tileBg,
                        tileBorder = tileBorder,
                        ink = ink,
                        muted = muted,
                        corner = tileCorner,
                        showHudLed = isHudStyle,
                        darkSurface = isDarkTheme,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenParkingSheet
                    )
                    ThemedUtilityTile(
                        label = "Sirine",
                        iconRes = R.drawable.ic_btn_siren_horn,
                        active = false,
                        accent = primaryAccent,
                        tileBg = tileBg,
                        tileBorder = tileBorder,
                        ink = ink,
                        muted = muted,
                        corner = tileCorner,
                        showHudLed = isHudStyle,
                        darkSurface = isDarkTheme,
                        modifier = Modifier.weight(1f),
                        onClick = { onExecuteAction(MotorAction.CAR_SIRINE_ON) }
                    )
                    ThemedUtilityTile(
                        label = if (floatingRunning) "Melayang ✓" else "Melayang",
                        iconRes = R.drawable.ic_btn_floating_widget,
                        active = floatingRunning,
                        accent = emeraldAccent,
                        tileBg = tileBg,
                        tileBorder = tileBorder,
                        ink = ink,
                        muted = muted,
                        corner = tileCorner,
                        showHudLed = isHudStyle,
                        darkSurface = isDarkTheme,
                        modifier = Modifier.weight(1f),
                        onClick = onToggleFloating
                    )
                } else {
                    ThemedUtilityTile(
                        label = "Remot Fisik",
                        iconRes = R.drawable.ic_btn_remote_rf,
                        active = uiState.remoteFisikOn,
                        accent = primaryAccent,
                        tileBg = tileBg,
                        tileBorder = tileBorder,
                        ink = ink,
                        muted = muted,
                        corner = tileCorner,
                        showHudLed = isHudStyle,
                        darkSurface = isDarkTheme,
                        modifier = Modifier.weight(1f),
                        onClick = onToggleRemoteFisik
                    )
                    ThemedUtilityTile(
                        label = if (hasSavedParking) "Parkir ✓" else "Parkir",
                        iconRes = R.drawable.ic_btn_parking_pin,
                        active = hasSavedParking,
                        accent = skyAccent,
                        tileBg = tileBg,
                        tileBorder = tileBorder,
                        ink = ink,
                        muted = muted,
                        corner = tileCorner,
                        showHudLed = isHudStyle,
                        darkSurface = isDarkTheme,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenParkingSheet
                    )
                    ThemedUtilityTile(
                        label = "Hemat Aki",
                        iconRes = R.drawable.ic_btn_battery_saver,
                        active = false,
                        accent = emeraldAccent,
                        tileBg = tileBg,
                        tileBorder = tileBorder,
                        ink = ink,
                        muted = muted,
                        corner = tileCorner,
                        showHudLed = isHudStyle,
                        darkSurface = isDarkTheme,
                        modifier = Modifier.weight(1f),
                        onClick = onRequestSleepMode
                    )
                    ThemedUtilityTile(
                        label = "Melayang",
                        iconRes = R.drawable.ic_btn_floating_widget,
                        active = floatingRunning,
                        accent = emeraldAccent,
                        tileBg = tileBg,
                        tileBorder = tileBorder,
                        ink = ink,
                        muted = muted,
                        corner = tileCorner,
                        showHudLed = isHudStyle,
                        darkSurface = isDarkTheme,
                        modifier = Modifier.weight(1f),
                        onClick = onToggleFloating
                    )
                }
            }

            if (!isCar && uiState.settings.autoStartEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(tileCorner))
                        .background(tileBg)
                        .border(1.dp, tileBorder, RoundedCornerShape(tileCorner))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Radar,
                            contentDescription = null,
                            tint = skyAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Jarak Otomatis (${uiState.rssiThresholdDbm} dBm)",
                            color = ink,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(skyAccent.copy(alpha = 0.14f))
                                .border(1.dp, skyAccent.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .clickable { onExecuteAction(MotorAction.JARAK_MIN) }
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text("−", color = skyAccent, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(skyAccent.copy(alpha = 0.14f))
                                .border(1.dp, skyAccent.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .clickable { onExecuteAction(MotorAction.JARAK_PLUS) }
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text("+", color = skyAccent, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            if (uiState.settings.smartOfflineVoiceEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(tileCorner))
                        .background(tileBg)
                        .border(1.dp, tileBorder, RoundedCornerShape(tileCorner))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("card_smart_voice_strip"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(primaryAccent.copy(alpha = 0.18f))
                            .border(1.dp, primaryAccent.copy(alpha = 0.45f), CircleShape)
                            .clickable(onClick = onLaunchVoiceCommand)
                            .testTag("btn_voice_command"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "Ucapkan Perintah Suara",
                            tint = primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onLaunchVoiceCommand)
                    ) {
                        Text(
                            text = if (isCar) "Asisten Suara Mobil" else "Asisten Suara",
                            color = ink,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (uiState.settings.volumeVoiceShortcutEnabled) {
                                "Ketuk mikrofon atau tekan Volume 2x cepat"
                            } else {
                                "Ketuk mikrofon untuk perintah suara tanpa internet"
                            },
                            color = muted,
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0))
                            .clickable { showVoiceGuideDialog = true }
                            .testTag("btn_open_voice_guide"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "Daftar Perintah Suara",
                            tint = ink.copy(alpha = 0.85f),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }

    if (showVoiceGuideDialog) {
        VoiceCommandGuideDialog(
            isCarMode = isCar,
            hasSeatActuator = hasSeatActuator,
            onDismiss = { showVoiceGuideDialog = false }
        )
    }
}

@Composable
private fun ThemedUtilityTile(
    label: String,
    @androidx.annotation.DrawableRes iconRes: Int,
    active: Boolean,
    accent: Color,
    tileBg: Color,
    tileBorder: Color,
    ink: Color,
    muted: Color,
    corner: androidx.compose.ui.unit.Dp,
    showHudLed: Boolean,
    darkSurface: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (active) accent.copy(alpha = if (darkSurface) 0.20f else 0.13f) else tileBg
    val border = if (active) accent.copy(alpha = 0.78f) else tileBorder
    val iconTint = if (active) accent else if (darkSurface) Color.White.copy(alpha = 0.82f) else muted
    val textTint = if (active) accent else ink

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(bg)
            .border(if (active) 1.5.dp else 1.dp, border, RoundedCornerShape(corner))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (showHudLed) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (active) accent else if (darkSurface) Color(0xFF334155) else Color(0xFFCBD5E1))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (active) accent else Color.Transparent)
            )
        }
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            color = textTint,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

