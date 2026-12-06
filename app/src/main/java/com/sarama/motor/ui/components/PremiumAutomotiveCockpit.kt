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
import androidx.compose.ui.res.painterResource
import com.sarama.motor.R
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
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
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

    AnimatedContent(
        targetState = style,
        transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
        label = "premium_cockpit_style",
        modifier = modifier.fillMaxWidth()
    ) { activeStyle ->
        when (activeStyle) {
            MenuLayoutStyle.SPORT_HUD -> {
                SportRacingHudCockpit(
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

            MenuLayoutStyle.MINIMAL_ZEN -> {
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
            }

            MenuLayoutStyle.CLASSIC,
            MenuLayoutStyle.MODERN_COMPACT -> {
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
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    label = "Tema",
                    accent = primaryAccent,
                    darkSurface = true,
                    onClick = onCycleThemeStyle
                )
            }

            // Hero Vehicle Silhouette + Animated Proximity Radar / Hazard Lights
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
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
                    uiState.lockModeAman -> "IMMOBILIZER AKTIF"
                    isRunning -> "MESIN / KONTAK ON"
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
                        title = "KUNCI",
                        subtitle = if (uiState.carDoorsLocked) "Terkunci" else "Central Lock",
                        icon = Icons.Default.Lock,
                        active = uiState.carDoorsLocked,
                        accent = HazardAmber,
                        darkSurface = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onExecuteAction(MotorAction.CAR_LOCK) }
                    )
                    GlassActionTile(
                        title = "BUKA",
                        subtitle = "Unlock Pintu",
                        icon = Icons.Default.LockOpen,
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
                        title = "ACC / AC",
                        subtitle = if (uiState.carAcOn) "ACC Aktif" else "Audio & AC",
                        icon = Icons.Default.AutoMode,
                        active = uiState.carAcOn,
                        accent = CarIceBlue,
                        darkSurface = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onExecuteAction(if (uiState.carAcOn) MotorAction.CAR_AC_OFF else MotorAction.CAR_AC_ON) }
                    )
                    GlassActionTile(
                        title = "HAZARD",
                        subtitle = if (uiState.carHazardOn) "Berkedip" else "Sein / Finder",
                        icon = Icons.Default.WarningAmber,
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
                        title = "KONTAK",
                        subtitle = if (uiState.ignitionOn) "ON Aktif" else "OFF",
                        icon = Icons.Default.Key,
                        active = uiState.ignitionOn,
                        accent = MotorEmerald,
                        darkSurface = true,
                        modifier = Modifier.weight(1f),
                        onClick = onToggleIgnition
                    )
                    GlassActionTile(
                        title = "BUKA JOK",
                        subtitle = "Selenoid 1 dtk",
                        icon = Icons.Default.LockOpen,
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
                        subtitle = "Beep 3x3",
                        icon = Icons.Default.Search,
                        active = false,
                        accent = CarIceBlue,
                        darkSurface = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onExecuteAction(MotorAction.FIND_MOTOR) }
                    )
                    GlassActionTile(
                        title = "MODE AMAN",
                        subtitle = if (uiState.lockModeAman) "Immobilizer ON" else "Normal",
                        icon = Icons.Default.Shield,
                        active = uiState.lockModeAman,
                        accent = AlertCrimson,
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
                    warmUpLabel = if (uiState.warmUpTimer.isRunning) uiState.warmUpTimer.formattedRemaining else "WARM-UP",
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
    val battText = uiState.moduleBatteryVolts?.let { "%.1fV".format(it) } ?: "--.-V"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, RacingAmber.copy(alpha = 0.28f), RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = RacingBgTop,
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(RacingBgTop, RacingBgBottom)))
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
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
                    darkSurface = true,
                    onSelect = onSelectVehicleMode
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (uiState.isBleActive) "BLE 5.0" else if (uiState.isModuleConnected) "WIFI" else "OFFLINE",
                        color = if (uiState.isModuleConnected) Color(0xFFE2E8F0) else Color(0xFF64748B),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onRefreshConnection)
                    )
                    Text(
                        text = battText,
                        color = RacingAmber,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Monospace
                    )
                    ThemeCycleChip(
                        label = "HUD",
                        accent = RacingAmber,
                        darkSurface = true,
                        onClick = onCycleThemeStyle
                    )
                }
            }

            // HUD Telemetry Arc + Vehicle Silhouette
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF0D0F14))
                    .border(1.dp, Color(0x22FF6B00), RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenVehiclePicker),
                contentAlignment = Alignment.Center
            ) {
                RacingHudArcCanvas(
                    isCar = isCar,
                    isRunning = isRunning,
                    isLocked = uiState.lockModeAman,
                    batteryVolts = uiState.moduleBatteryVolts ?: 12.6f,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Status Strip: KONTAK ON | SARAMA SMARTKEY | IMMOBILIZER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (uiState.ignitionOn) "KONTAK ON" else "KONTAK OFF",
                    color = if (uiState.ignitionOn) RacingAmber else Color(0xFF64748B),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SARAMA",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = if (isCar) "AUTORA PRO HUD" else "BIKORA PRO HUD",
                        color = RacingAmber,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
                Text(
                    text = if (uiState.lockModeAman) "IMMOBILIZER" else "READY",
                    color = if (uiState.lockModeAman) RacingRed else MotorEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic
                )
            }

            // Interactive Slide-to-Start / Stop Bar
            SlideToStartBar(
                isRunning = isRunning,
                isLocked = uiState.lockModeAman,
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
                    title = if (isCar) "KUNCI PINTU" else "MODE AMAN",
                    subtitle = if (isCar) (if (uiState.carDoorsLocked) "TERKUNCI" else "LOCK") else (if (uiState.lockModeAman) "AMAN AKTIF" else "NORMAL"),
                    ledActive = if (isCar) uiState.carDoorsLocked else uiState.lockModeAman,
                    ledColor = RacingRed,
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
                    subtitle = if (isCar) "UNLOCK" else "SELENOID",
                    ledActive = isCar && !uiState.carDoorsLocked,
                    ledColor = RacingAmber,
                    modifier = Modifier.weight(1f),
                    onClick = { onExecuteAction(if (isCar) MotorAction.CAR_UNLOCK else MotorAction.SEAT) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RacingLedSwitchTile(
                    title = if (isCar) "HAZARD" else "FINDER",
                    subtitle = if (isCar) "SEIN / SIRINE" else "CARI MOTOR",
                    ledActive = uiState.carHazardOn,
                    ledColor = RacingAmber,
                    modifier = Modifier.weight(1f),
                    onClick = { onExecuteAction(if (isCar) MotorAction.CAR_HAZARD_TOGGLE else MotorAction.FIND_MOTOR) }
                )
                RacingLedSwitchTile(
                    title = if (isCar) "ACC / AC" else "KONTAK",
                    subtitle = if (isCar) (if (uiState.carAcOn) "ACC ON" else "ACC OFF") else (if (uiState.ignitionOn) "IGN ON" else "IGN OFF"),
                    ledActive = if (isCar) uiState.carAcOn else uiState.ignitionOn,
                    ledColor = MotorEmerald,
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
                    title = "AUTOMATION DOCK · MOBIL",
                    proximityOn = uiState.settings.autoStartEnabled,
                    alarmRemOn = uiState.carAlarmBrake,
                    modeAmanOn = uiState.lockModeAman,
                    silentOn = uiState.settings.silenceMode,
                    accent = RacingAmber,
                    onToggleProximity = { onExecuteAction(if (uiState.settings.autoStartEnabled) MotorAction.CAR_PROXIMITY_OFF else MotorAction.CAR_PROXIMITY_ON) },
                    onToggleAlarmRem = { onExecuteAction(if (uiState.carAlarmBrake) MotorAction.CAR_ALARM_REM_OFF else MotorAction.CAR_ALARM_REM_ON) },
                    onToggleModeAman = { onExecuteAction(if (uiState.lockModeAman) MotorAction.CAR_MODE_NORMAL else MotorAction.CAR_MODE_AMAN) },
                    onToggleSilent = { onExecuteAction(if (uiState.settings.silenceMode) MotorAction.CAR_SILENT_OFF else MotorAction.CAR_SILENT_ON) }
                )
            } else {
                AutomationPillsRow(
                    title = "AUTOMATION DOCK · MOTOR",
                    proximityOn = uiState.settings.autoStartEnabled,
                    vibrationOn = uiState.settings.vibrationSensorEnabled,
                    warmUpRunning = uiState.warmUpTimer.isRunning,
                    warmUpLabel = if (uiState.warmUpTimer.isRunning) uiState.warmUpTimer.formattedRemaining else "WARM-UP",
                    silentOn = uiState.settings.silenceMode,
                    accent = RacingAmber,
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
    val battLabel = uiState.moduleBatteryVolts?.let { "%.1fV Aki".format(it) } ?: "12V Siaga"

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
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    label = "Pearl",
                    accent = PearlBlue,
                    darkSurface = false,
                    onClick = onCycleThemeStyle
                )
            }

            // Studio Pedestal Vehicle Hero Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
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
                            text = if (uiState.isBleActive) "BLE 5.0 · Terhubung" else if (uiState.isModuleConnected) "Wi-Fi · Aktif" else "Offline",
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

            // Centerpiece: Kunci | Circular START with Blue Ring | Buka
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PearlCard,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .border(1.dp, PearlBorder, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onExecuteAction(if (isCar) MotorAction.CAR_LOCK else MotorAction.MODE_AMAN)
                        }
                ) {
                    Text(
                        text = "Kunci",
                        color = PearlInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                    )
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
                    color = PearlCard,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .border(1.dp, PearlBorder, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onExecuteAction(if (isCar) MotorAction.CAR_UNLOCK else MotorAction.MODE_NORMAL)
                        }
                ) {
                    Text(
                        text = "Buka",
                        color = PearlInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                    )
                }
            }

            // 2x2 Minimalist White Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassActionTile(
                    title = if (isCar) "Kontak / ACC" else "Kontak",
                    subtitle = if (uiState.ignitionOn || uiState.carAcOn) "Aktif" else "Nonaktif",
                    icon = Icons.Default.Key,
                    active = uiState.ignitionOn || uiState.carAcOn,
                    accent = PearlBlue,
                    darkSurface = false,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (isCar) onExecuteAction(if (uiState.carAcOn) MotorAction.CAR_AC_OFF else MotorAction.CAR_AC_ON)
                        else onToggleIgnition()
                    }
                )
                GlassActionTile(
                    title = if (isCar) "Hazard / Sein" else "Buka Jok",
                    subtitle = if (isCar) (if (uiState.carHazardOn) "Berkedip" else "Siaga") else "Selenoid",
                    icon = if (isCar) Icons.Default.WarningAmber else Icons.Default.LockOpen,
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
                    title = "Cari Kendaraan",
                    subtitle = "Beep & Sein",
                    icon = Icons.Default.Search,
                    active = false,
                    accent = PearlBlue,
                    darkSurface = false,
                    modifier = Modifier.weight(1f),
                    onClick = { onExecuteAction(if (isCar) MotorAction.CAR_SIRINE_ON else MotorAction.FIND_MOTOR) }
                )
                GlassActionTile(
                    title = if (isCar) "Mode Aman" else "Pemanas Mesin",
                    subtitle = if (isCar) {
                        if (uiState.lockModeAman) "Immobilizer ON" else "Normal"
                    } else {
                        if (uiState.warmUpTimer.isRunning) uiState.warmUpTimer.formattedRemaining else "Warm-Up Timer"
                    },
                    icon = if (isCar) Icons.Default.Shield else Icons.Default.Timer,
                    active = if (isCar) uiState.lockModeAman else uiState.warmUpTimer.isRunning,
                    accent = MotorEmerald,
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
                            PearlSwitchItem("Proximity", uiState.settings.autoStartEnabled) {
                                onExecuteAction(if (uiState.settings.autoStartEnabled) MotorAction.CAR_PROXIMITY_OFF else MotorAction.CAR_PROXIMITY_ON)
                            }
                            PearlSwitchItem("Alarm Rem", uiState.carAlarmBrake) {
                                onExecuteAction(if (uiState.carAlarmBrake) MotorAction.CAR_ALARM_REM_OFF else MotorAction.CAR_ALARM_REM_ON)
                            }
                            PearlSwitchItem("Senyap", uiState.settings.silenceMode) {
                                onExecuteAction(if (uiState.settings.silenceMode) MotorAction.CAR_SILENT_OFF else MotorAction.CAR_SILENT_ON)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PearlSwitchItem("Proximity", uiState.settings.autoStartEnabled, onToggleAutoStart)
                            PearlSwitchItem("Getar", uiState.settings.vibrationSensorEnabled, onToggleVibrationSensor)
                            PearlSwitchItem("Senyap", uiState.settings.silenceMode, onToggleSilence)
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

    val outerSize = if (isLightMode) 114.dp else 134.dp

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
                text = if (isLightMode) "" else "ENGINE",
                color = if (isLightMode) PearlMuted else Color(0xFF94A3B8),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.6.sp
            )
            Text(
                text = when {
                    isLocked -> "TERKUNCI"
                    isRunning -> "STOP"
                    isLightMode -> "START"
                    else -> "START / STOP"
                },
                color = if (isLightMode) PearlInk else Color.White,
                fontSize = if (isLightMode) 16.sp else 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp
            )
            if (!isLightMode) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (isHolding) "MENYALAKAN..." else if (isRunning) "TAHAN UNTUK STOP" else "TAHAN UNTUK START",
                    color = ringColor.copy(alpha = 0.90f),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

@Composable
private fun SlideToStartBar(
    isRunning: Boolean,
    isLocked: Boolean,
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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.horizontalGradient(
                    if (isRunning) listOf(Color(0xFF1E293B), Color(0xFF7F1D1D))
                    else listOf(Color(0xFF5C0F14), Color(0xFF991B1B), Color(0xFFB45309))
                )
            )
            .border(1.5.dp, RacingAmber.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
            .padding(4.dp)
    ) {
        val thumbSizePx = with(density) { 46.dp.toPx() }
        val maxDragPx = (constraints.maxWidth - thumbSizePx).coerceAtLeast(1f)

        Text(
            text = when {
                isLocked -> "BUKA MODE AMAN DULU"
                isRunning -> "GESER UNTUK MATIKAN MESIN  >>>"
                else -> "GESER UNTUK START MESIN  >>>"
            },
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = 0.9.sp,
            modifier = Modifier.align(Alignment.Center)
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .size(46.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(RacingAmber, RacingRed)))
                .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape)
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
                imageVector = Icons.Default.PowerSettingsNew,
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

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            // Proximity radar rings
            if (radarActive) {
                for (i in 0..2) {
                    val frac = (pulse + i / 3f) % 1f
                    val r = (size.minDimension * 0.22f) + frac * (size.minDimension * 0.48f)
                    drawCircle(
                        color = accent.copy(alpha = (1f - frac) * (if (isLightMode) 0.22f else 0.38f)),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                }
            }

            // Ambient underglow when engine ON
            if (engineGlow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(MotorEmerald.copy(alpha = 0.34f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = size.minDimension * 0.44f
                    ),
                    radius = size.minDimension * 0.44f,
                    center = Offset(cx, cy)
                )
            }

            // Hazard amber glow points for Car mode
            if (isCar && hazardBlink) {
                val glowR = 12.dp.toPx()
                drawCircle(color = HazardAmber.copy(alpha = blink * 0.65f), radius = glowR, center = Offset(cx - 52.dp.toPx(), cy + 6.dp.toPx()))
                drawCircle(color = HazardAmber.copy(alpha = blink * 0.65f), radius = glowR, center = Offset(cx + 52.dp.toPx(), cy + 6.dp.toPx()))
            }
        }

        // Crisp local SVG Vector Drawable (from app/src/main/assets/svg/)
        Image(
            painter = painterResource(id = if (isCar) R.drawable.ic_vehicle_car_svg else R.drawable.ic_vehicle_motor_svg),
            contentDescription = if (isCar) "Mobil AUTORA PRO" else "Motor BIKORA PRO",
            colorFilter = ColorFilter.tint(
                if (isLightMode) PearlInk.copy(alpha = 0.88f)
                else if (engineGlow) MotorEmerald
                else Color.White.copy(alpha = 0.94f)
            ),
            modifier = Modifier.size(width = if (isCar) 142.dp else 108.dp, height = 98.dp)
        )
    }
}

@Composable
private fun RacingHudArcCanvas(
    isCar: Boolean,
    isRunning: Boolean,
    isLocked: Boolean,
    batteryVolts: Float,
    modifier: Modifier = Modifier
) {
    val accent = if (isLocked) RacingRed else RacingAmber
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.43f

            // Left & right HUD gauge arcs
            drawArc(
                color = accent.copy(alpha = 0.30f),
                startAngle = 140f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = Offset(cx - r * 1.55f, cy - r),
                size = Size(r * 3.1f, r * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = accent.copy(alpha = 0.30f),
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

        Image(
            painter = painterResource(id = if (isCar) R.drawable.ic_vehicle_car_svg else R.drawable.ic_vehicle_motor_svg),
            contentDescription = if (isCar) "Mobil AUTORA PRO HUD" else "Motor BIKORA PRO HUD",
            colorFilter = ColorFilter.tint(if (isRunning) RacingAmber else Color.White.copy(alpha = 0.92f)),
            modifier = Modifier.size(width = if (isCar) 136.dp else 104.dp, height = 94.dp)
        )
    }
}

private fun DrawScope.drawTopDownCar(
    cx: Float,
    cy: Float,
    length: Float,
    fillCol: Color,
    strokeCol: Color,
    accent: Color,
    turnSignalAlpha: Float
) {
    val w = length * 1.45f
    val h = length * 0.62f
    val left = cx - w / 2f
    val top = cy - h / 2f

    // Body silhouette (horizontal sleek sedan/SUV)
    drawRoundRect(
        color = fillCol,
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(h * 0.42f, h * 0.42f)
    )
    drawRoundRect(
        color = strokeCol,
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(h * 0.42f, h * 0.42f),
        style = Stroke(width = 1.6.dp.toPx())
    )
    // Cabin / windshield
    val cabW = w * 0.52f
    val cabH = h * 0.66f
    drawRoundRect(
        color = accent.copy(alpha = 0.14f),
        topLeft = Offset(cx - cabW * 0.45f, cy - cabH / 2f),
        size = Size(cabW, cabH),
        cornerRadius = CornerRadius(cabH * 0.30f, cabH * 0.30f)
    )
    drawRoundRect(
        color = strokeCol.copy(alpha = 0.55f),
        topLeft = Offset(cx - cabW * 0.45f, cy - cabH / 2f),
        size = Size(cabW, cabH),
        cornerRadius = CornerRadius(cabH * 0.30f, cabH * 0.30f),
        style = Stroke(width = 1.dp.toPx())
    )
    // 4 Corner Turn Signal / Hazard accents
    val sigR = 4.2.dp.toPx()
    val corners = listOf(
        Offset(left + 8.dp.toPx(), top + 6.dp.toPx()),
        Offset(left + 8.dp.toPx(), top + h - 6.dp.toPx()),
        Offset(left + w - 8.dp.toPx(), top + 6.dp.toPx()),
        Offset(left + w - 8.dp.toPx(), top + h - 6.dp.toPx())
    )
    corners.forEach { pt ->
        drawCircle(color = HazardAmber.copy(alpha = turnSignalAlpha), radius = sigR, center = pt)
    }
}

private fun DrawScope.drawTopDownMoto(
    cx: Float,
    cy: Float,
    height: Float,
    fillCol: Color,
    strokeCol: Color,
    accent: Color
) {
    val w = height * 0.36f
    val left = cx - w / 2f
    val top = cy - height / 2f

    // Handlebar
    drawLine(
        color = strokeCol,
        start = Offset(cx - w * 0.95f, top + height * 0.24f),
        end = Offset(cx + w * 0.95f, top + height * 0.24f),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round
    )
    // Main scooter/sport body
    drawRoundRect(
        color = fillCol,
        topLeft = Offset(left, top + height * 0.08f),
        size = Size(w, height * 0.84f),
        cornerRadius = CornerRadius(w * 0.48f, w * 0.48f)
    )
    drawRoundRect(
        color = strokeCol,
        topLeft = Offset(left, top + height * 0.08f),
        size = Size(w, height * 0.84f),
        cornerRadius = CornerRadius(w * 0.48f, w * 0.48f),
        style = Stroke(width = 1.6.dp.toPx())
    )
    // Front LED headlight accent
    drawCircle(
        color = accent,
        radius = 4.dp.toPx(),
        center = Offset(cx, top + height * 0.14f)
    )
    // Seat outline
    drawRoundRect(
        color = accent.copy(alpha = 0.22f),
        topLeft = Offset(cx - w * 0.32f, cy - height * 0.05f),
        size = Size(w * 0.64f, height * 0.36f),
        cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
    )
}

@Composable
private fun TelemetryStripRow(
    batteryVolts: Float?,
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Aki
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = battText,
                    color = ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
                Text(text = "AKI", color = PearlMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.10f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(((batteryVolts ?: 12.4f) - 10.5f).div(4.2f).coerceIn(0.15f, 1f))
                        .height(4.dp)
                        .background(battColor)
                )
            }
        }

        // BLE / Wi-Fi
        Text(
            text = if (isBle) "BLE 5.0" else if (isConnected) "WI-FI" else "OFFLINE",
            color = if (isConnected) accent else PearlMuted,
            fontSize = 13.sp,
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
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = statusText,
                color = ink,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun GlassActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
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
    val border = if (active) accent.copy(alpha = 0.65f) else if (darkSurface) ObsidianBorder else PearlBorder
    val titleColor = if (darkSurface) Color.White else PearlInk
    val subColor = if (active) accent else PearlMuted

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = if (active) 0.24f else 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active || !darkSurface) accent else Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = titleColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = subColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(RacingCard)
            .border(
                1.dp,
                if (ledActive) ledColor.copy(alpha = 0.65f) else Color(0x26FFFFFF),
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Top Glowing LED Strip
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (ledActive) ledColor else Color(0xFF334155))
        )
        Text(
            text = title,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            maxLines = 1
        )
        Text(
            text = subtitle,
            color = if (ledActive) ledColor else Color(0xFF94A3B8),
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
            color = Color(0xFF94A3B8),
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
            AutoPillChip("PROXIMITY", proximityOn, accent, Modifier.weight(1f), onToggleProximity)
            AutoPillChip("ALARM REM", alarmRemOn, HazardAmber, Modifier.weight(1f), onToggleAlarmRem)
            AutoPillChip("AMAN", modeAmanOn, AlertCrimson, Modifier.weight(1f), onToggleModeAman)
            AutoPillChip("SENYAP", silentOn, accent, Modifier.weight(1f), onToggleSilent)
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
            AutoPillChip("PROXIMITY", proximityOn, accent, Modifier.weight(1f), onToggleProximity)
            AutoPillChip("GETAR", vibrationOn, accent, Modifier.weight(1f), onToggleVibration)
            AutoPillChip(warmUpLabel, warmUpRunning, MotorEmerald, Modifier.weight(1f), onClickWarmUp)
            AutoPillChip("SENYAP", silentOn, HazardAmber, Modifier.weight(1f), onToggleSilent)
        }
    }
}

@Composable
private fun AutoPillChip(
    label: String,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) accent.copy(alpha = 0.18f) else Color(0xFF151A26))
            .border(1.dp, if (active) accent else Color(0x22FFFFFF), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (active) accent else Color(0xFF475569))
        )
        Text(
            text = label,
            color = if (active) Color.White else Color(0xFF94A3B8),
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
