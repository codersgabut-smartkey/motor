package com.sarama.motor.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.data.MotorAction
import com.sarama.motor.data.VehicleMode
import com.sarama.motor.ui.theme.ChakraPetchFamily
import com.sarama.motor.ui.theme.LocalCockpitDesignTokens
import com.sarama.motor.viewmodel.WifiMotorUiState
import kotlinx.coroutines.delay

/**
 * Multi-Vehicle 6-Theme Glowing Automotive Cockpit:
 * - 6 distinct Motor cockpit layouts & palettes (Motor lexicon)
 * - 6 distinct Car cabin layouts & palettes (Car lexicon)
 * - Auto Light / Dark Mode synced to Android system + manual Settings override
 */
@Composable
fun PremiumAutomotiveCockpit(
    uiState: WifiMotorUiState,
    onSelectVehicleMode: (VehicleMode) -> Unit,
    onCycleThemeStyle: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    onToggleIgnition: () -> Unit,
    onStarterPressDown: () -> Unit = {},
    onStarterRelease: () -> Unit = {},
    onToggleAutoStart: () -> Unit,
    onToggleSilence: () -> Unit,
    onToggleVibrationSensor: () -> Unit,
    onOpenWarmUpSheet: () -> Unit,
    onOpenVehiclePicker: () -> Unit,
    onRefreshConnection: () -> Unit,
    onToggleGloveMode: () -> Unit = {},
    onRequestSleepMode: () -> Unit = {},
    onToggleValetMode: () -> Unit = {},
    onToggleRemoteFisik: () -> Unit = {},
    onSaveCarAuxConfig: (com.sarama.motor.data.AuxChannelConfig, com.sarama.motor.data.AuxChannelConfig) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var showAuxConfigDialog by remember { mutableStateOf(false) }
    var manualSirenActive by remember { mutableStateOf(false) }
    LaunchedEffect(manualSirenActive, uiState.isModuleConnected, uiState.isCarMode) {
        if (!uiState.isModuleConnected || !uiState.isCarMode) {
            manualSirenActive = false
        } else if (manualSirenActive) {
            delay(20_000L) // Sinkron dengan SIRINE_MANUAL_MAX_MS = 20000UL di firmware Mobil
            manualSirenActive = false
        }
    }
    val tokens = LocalCockpitDesignTokens.current
    val palette = rememberGlowingCockpitPalette()

    val shellShape = RoundedCornerShape(24.dp)
    val hasCustomBg = uiState.settings.customBackgroundPath.isNotBlank()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (hasCustomBg) {
                    Modifier
                } else {
                    Modifier.border(
                        width = 1.dp,
                        color = palette.themeAccent.copy(alpha = if (palette.isDark) 0.28f else 0.22f),
                        shape = shellShape
                    )
                }
            ),
        shape = shellShape,
        color = if (hasCustomBg) Color.Transparent else palette.shellBgTop,
        shadowElevation = if (hasCustomBg) 0.dp else if (palette.isDark) 10.dp else 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (hasCustomBg) {
                        Modifier.padding(horizontal = 2.dp, vertical = 4.dp)
                    } else {
                        Modifier
                            .background(Brush.verticalGradient(listOf(palette.shellBgTop, palette.shellBgBottom)))
                            .padding(horizontal = 9.dp, vertical = 8.dp)
                    }
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CockpitHeroStageCard(
                uiState = uiState,
                palette = palette,
                showRadarRing = false,
                onSelectVehicleMode = onSelectVehicleMode,
                onCycleThemeStyle = onCycleThemeStyle,
                onOpenVehiclePicker = onOpenVehiclePicker,
                onRefreshConnection = onRefreshConnection,
                onToggleGloveMode = onToggleGloveMode
            )

            val isHardwareMismatch = uiState.isVehicleModeHardwareMismatch
            if (isHardwareMismatch) {
                val hwIsCar = uiState.connectedHardwareIsCar == true
                val targetMode = if (hwIsCar) VehicleMode.CAR else VehicleMode.MOTOR
                val bannerShape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(bannerShape)
                        .background(palette.neonRed.copy(alpha = if (palette.isDark) 0.16f else 0.10f))
                        .border(1.dp, palette.neonRed.copy(alpha = 0.65f), bannerShape)
                        .clickable { onSelectVehicleMode(targetMode) }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (hwIsCar) {
                            "Modul Mobil terhubung • Tombol Motor diblokir"
                        } else {
                            "Modul Motor terhubung • Tombol Mobil diblokir"
                        },
                        fontFamily = ChakraPetchFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.neonRed,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.neonRed.copy(alpha = 0.22f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (hwIsCar) "KE MOBIL" else "KE MOTOR",
                            fontFamily = ChakraPetchFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.neonRed
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = Triple(
                    if (uiState.isCarMode) tokens.carTheme else tokens.motorTheme,
                    uiState.isCarMode,
                    palette.isDark
                ),
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                modifier = Modifier.alpha(if (isHardwareMismatch) 0.42f else 1f),
                label = "glowing_cockpit_layout"
            ) { (_, isCar, _) ->
                if (!isCar) {
                    com.sarama.motor.feature.motor.MotorReferenceCockpitSection(
                        motorTheme = tokens.motorTheme,
                        state = com.sarama.motor.feature.motor.MotorCockpitState(
                            hasSeatActuator = uiState.selectedMotor?.hasSeatActuator ?: false,
                            ignitionOn = uiState.ignitionOn,
                            engineStartedInCycle = uiState.engineStartedInCycle,
                            lockModeAman = uiState.lockModeAman,
                            keylessAutoStartOn = uiState.settings.autoStartEnabled,
                            vibrationSensorOn = uiState.settings.vibrationSensorEnabled,
                            silenceModeOn = uiState.settings.silenceMode,
                            warmUpRunning = uiState.warmUpTimer.isRunning,
                            warmUpRemainingSeconds = uiState.warmUpTimer.remainingSeconds,
                            valetModeOn = uiState.settings.valetModeEnabled,
                            remoteRfOn = uiState.remoteFisikOn,
                            isStarterPressed = uiState.isStarterPressed
                        ),
                        palette = com.sarama.motor.feature.motor.MotorCockpitPalette(
                            isDark = palette.isDark,
                            neonCyan = palette.neonCyan,
                            neonAmber = palette.neonAmber,
                            neonGreen = palette.neonGreen,
                            neonRed = palette.neonRed,
                            neonGold = palette.neonGold,
                            isGlassMode = hasCustomBg
                        ),
                        callbacks = com.sarama.motor.feature.motor.MotorCockpitCallbacks(
                            onModeAman = { onExecuteAction(MotorAction.MODE_AMAN) },
                            onModeNormal = { onExecuteAction(MotorAction.MODE_NORMAL) },
                            onToggleIgnition = onToggleIgnition,
                            onDirectStart = { onExecuteAction(MotorAction.DIRECT_START) },
                            onIgnitionOff = { onExecuteAction(MotorAction.IGNITION_OFF) },
                            onFindMotor = { onExecuteAction(MotorAction.FIND_MOTOR) },
                            onOpenSeat = { onExecuteAction(MotorAction.SEAT) },
                            onToggleGloveMode = onToggleGloveMode,
                            onOpenWarmUp = onOpenWarmUpSheet,
                            onToggleVibration = onToggleVibrationSensor,
                            onToggleSilence = onToggleSilence,
                            onToggleKeyless = onToggleAutoStart,
                            onRequestPowerSave = onRequestSleepMode,
                            onToggleValetMode = onToggleValetMode,
                            onToggleRemoteRf = onToggleRemoteFisik,
                            onStarterPressDown = onStarterPressDown,
                            onStarterRelease = onStarterRelease
                        )
                    )
                } else {
                    com.sarama.motor.feature.car.CarReferenceCockpitSection(
                        carTheme = tokens.carTheme,
                        state = com.sarama.motor.feature.car.CarCockpitState(
                            isConnected = uiState.isModuleConnected,
                            isWebSocketConnected = uiState.isWebSocketConnected,
                            isBleActive = uiState.isBleActive,
                            staConnected = uiState.isWebSocketConnected,
                            ignitionOn = uiState.ignitionOn,
                            engineStartedInCycle = uiState.engineStartedInCycle,
                            acOn = uiState.carAcOn,
                            doorsLocked = uiState.carDoorsLocked,
                            hazardOn = uiState.carHazardOn,
                            lockModeAman = uiState.lockModeAman,
                            handbrakeOn = uiState.carHandbrakeOn,
                            autoLockRemOn = uiState.carAutoLockRemOn,
                            alarmBrakeOn = uiState.carAlarmBrake,
                            sirenActive = uiState.carAlarmDoor || uiState.carAlarmBrake || manualSirenActive,
                            aux1On = uiState.carAux1On,
                            aux2On = uiState.carAux2On,
                            aux1Config = uiState.settings.aux1Config,
                            aux2Config = uiState.settings.aux2Config,
                            batteryVolts = uiState.moduleBatteryVolts,
                            crankMinVolts = uiState.moduleCrankMinVolts,
                            tempC = uiState.moduleTempC,
                            battLow = uiState.lowBatteryAlertMessage != null ||
                                (uiState.moduleBatteryVolts != null && uiState.moduleBatteryVolts < 11.8f),
                            battHigh = uiState.moduleBatteryVolts != null && uiState.moduleBatteryVolts >= 15.2f,
                            warmUpRunning = uiState.warmUpTimer.isRunning,
                            warmUpRemainingSeconds = uiState.warmUpTimer.remainingSeconds,
                            silenceModeOn = uiState.settings.silenceMode,
                            keylessAutoStartOn = uiState.settings.autoStartEnabled,
                            remoteRfOn = uiState.remoteFisikOn,
                            valetModeOn = uiState.settings.valetModeEnabled,
                            isStarterPressed = uiState.isStarterPressed
                        ),
                        palette = com.sarama.motor.feature.car.CarCockpitPalette(
                            isDark = palette.isDark,
                            neonCyan = palette.neonCyan,
                            neonAmber = palette.neonAmber,
                            neonGreen = palette.neonGreen,
                            neonRed = palette.neonRed,
                            neonGold = palette.neonGold,
                            isGlassMode = hasCustomBg
                        ),
                        callbacks = com.sarama.motor.feature.car.CarCockpitCallbacks(
                            onLockDoors = { onExecuteAction(MotorAction.CAR_LOCK) },
                            onUnlockDoors = { onExecuteAction(MotorAction.CAR_UNLOCK) },
                            onOpenTrunk = { onExecuteAction(MotorAction.CAR_TRUNK_OPEN) },
                            onToggleAcc = {
                                onExecuteAction(if (uiState.carAcOn) MotorAction.CAR_AC_OFF else MotorAction.CAR_AC_ON)
                            },
                            onToggleKontakOn = {
                                onExecuteAction(if (uiState.ignitionOn) MotorAction.CAR_KONTAK_OFF else MotorAction.CAR_KONTAK_ON)
                            },
                            onKontakOff = { onExecuteAction(MotorAction.CAR_KONTAK_OFF) },
                            onStartEngine = { onExecuteAction(MotorAction.CAR_ENGINE_START) },
                            onStopEngine = { onExecuteAction(MotorAction.CAR_ENGINE_STOP) },
                            onToggleHazard = { onExecuteAction(MotorAction.CAR_HAZARD_TOGGLE) },
                            onSirenOn = {
                                if (!uiState.isVehicleModeHardwareMismatch && (uiState.isModuleConnected || uiState.isWebSocketConnected)) {
                                    manualSirenActive = true
                                }
                                onExecuteAction(MotorAction.CAR_SIRINE_ON)
                            },
                            onSirenOff = {
                                manualSirenActive = false
                                onExecuteAction(MotorAction.CAR_SIRINE_OFF)
                            },
                            onToggleModeAman = {
                                onExecuteAction(if (uiState.lockModeAman) MotorAction.CAR_MODE_NORMAL else MotorAction.CAR_MODE_AMAN)
                            },
                            onTriggerAux1 = { onExecuteAction(MotorAction.CAR_AUX1_TRIGGER) },
                            onTriggerAux2 = { onExecuteAction(MotorAction.CAR_AUX2_TRIGGER) },
                            onOpenAuxConfig = { showAuxConfigDialog = true },
                            onOpenWarmUp = onOpenWarmUpSheet,
                            onToggleSilence = onToggleSilence,
                            onToggleAlarmBrake = {
                                onExecuteAction(if (uiState.carAlarmBrake) MotorAction.CAR_ALARM_REM_OFF else MotorAction.CAR_ALARM_REM_ON)
                            },
                            onToggleKeyless = onToggleAutoStart,
                            onToggleRemoteRf = onToggleRemoteFisik,
                            onToggleValetMode = onToggleValetMode,
                            onStarterPressDown = onStarterPressDown,
                            onStarterRelease = onStarterRelease
                        )
                    )
                }
            }
        }
    }

    if (showAuxConfigDialog) {
        ProgrammableAuxConfigDialog(
            initialAux1 = uiState.settings.aux1Config,
            initialAux2 = uiState.settings.aux2Config,
            isModuleConnected = uiState.isModuleConnected,
            onSave = { a1, a2 ->
                onSaveCarAuxConfig(a1, a2)
                showAuxConfigDialog = false
            },
            onDismiss = { showAuxConfigDialog = false }
        )
    }
}

@Composable
fun ThemedCockpitUtilityDock(
    uiState: WifiMotorUiState,
    @Suppress("UNUSED_PARAMETER") onToggleRemoteFisik: () -> Unit,
    onOpenParkingSheet: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onRequestSleepMode: () -> Unit,
    onToggleFloating: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onExecuteAction: (MotorAction) -> Unit,
    onLaunchVoiceCommand: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onToggleValetMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = rememberGlowingCockpitPalette()
    val hasSavedParking = uiState.settings.lastParkingSpot != null
    val floatingRunning = uiState.settings.floatingServiceRunning
    val shellShape = RoundedCornerShape(22.dp)
    val hasCustomBg = uiState.settings.customBackgroundPath.isNotBlank()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (hasCustomBg) {
                    Modifier
                } else {
                    Modifier.border(
                        width = 1.dp,
                        color = palette.themeAccent.copy(alpha = if (palette.isDark) 0.24f else 0.18f),
                        shape = shellShape
                    )
                }
            ),
        shape = shellShape,
        color = if (hasCustomBg) Color.Transparent else palette.shellBgTop,
        shadowElevation = if (hasCustomBg) 0.dp else if (palette.isDark) 6.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (hasCustomBg) {
                        Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                    } else {
                        Modifier
                            .background(Brush.verticalGradient(listOf(palette.shellBgTop, palette.shellBgBottom)))
                            .padding(horizontal = 8.dp, vertical = 7.dp)
                    }
                ),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Baris 1: Lokasi Parkir — Kiri 56% (peta), Kanan 44% (hari+tanggal lengkap, lat/long sejajar, pintasan navigasi)
            val savedSpot = uiState.settings.lastParkingSpot
            if (savedSpot != null) {
                val context = androidx.compose.ui.platform.LocalContext.current
                val mapCardShape = RoundedCornerShape(16.dp)
                val fullDayDateLabel = remember(savedSpot.savedAtMs) {
                    java.text.SimpleDateFormat("EEEE, dd MMM yyyy", java.util.Locale.forLanguageTag("id-ID"))
                        .format(java.util.Date(savedSpot.savedAtMs))
                }
                val timeOnlyLabel = remember(savedSpot.savedAtMs) {
                    java.text.SimpleDateFormat("HH:mm", java.util.Locale.forLanguageTag("id-ID"))
                        .format(java.util.Date(savedSpot.savedAtMs))
                }
                val pinLabel = remember(savedSpot.motorName, uiState.isCarMode) {
                    val trimmed = savedSpot.motorName.trim()
                    if (trimmed.isBlank() || trimmed.equals("Bikora SmartKey", ignoreCase = true)) {
                        if (uiState.isCarMode) "Autora" else "Bikora"
                    } else {
                        trimmed
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(106.dp)
                        .clip(mapCardShape)
                        .background(
                            when {
                                hasCustomBg && palette.isDark -> Color(0x7A0B121C)
                                hasCustomBg -> Color(0x9EFFFFFF)
                                else -> palette.shellBgTop.copy(alpha = 0.92f)
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = palette.neonCyan.copy(alpha = if (hasCustomBg) 0.55f else 0.40f),
                            shape = mapCardShape
                        )
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sisi Kiri 56%: Tampilan Peta Mini Langsung (titik Bikora/Autora di tengah)
                    ParkingInteractiveMapView(
                        latitude = savedSpot.latitude,
                        longitude = savedSpot.longitude,
                        accuracyMeters = savedSpot.accuracyMeters,
                        label = pinLabel,
                        interactive = false,
                        mapHeight = 96.dp,
                        onTapMap = onOpenParkingSheet,
                        modifier = Modifier.weight(0.56f)
                    )

                    // Sisi Kanan 44%: Hari & Tanggal Lengkap, Lat & Long Sejajar, Pintasan Navigasi Google Maps
                    Column(
                        modifier = Modifier
                            .weight(0.44f)
                            .fillMaxHeight()
                            .clickable(onClick = onOpenParkingSheet)
                            .padding(horizontal = 2.dp, vertical = 1.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = fullDayDateLabel,
                                fontFamily = ChakraPetchFamily,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Pukul $timeOnlyLabel",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.neonCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = String.format(
                                    java.util.Locale.US,
                                    "%.4f, %.4f",
                                    savedSpot.latitude,
                                    savedSpot.longitude
                                ),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.inkPrimary.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        val navShape = RoundedCornerShape(9.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(navShape)
                                .background(palette.neonCyan.copy(alpha = if (palette.isDark) 0.22f else 0.14f))
                                .border(1.dp, palette.neonCyan.copy(alpha = 0.65f), navShape)
                                .clickable {
                                    com.sarama.motor.network.ParkingLocationHelper.openWalkingNavigation(
                                        context = context,
                                        latitude = savedSpot.latitude,
                                        longitude = savedSpot.longitude,
                                        label = pinLabel
                                    )
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(
                                    id = com.sarama.motor.core.designsystem.R.drawable.ic_btn_parking_pin
                                ),
                                contentDescription = "Arahkan ke Google Maps",
                                tint = palette.neonCyan,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Navigasi",
                                fontFamily = ChakraPetchFamily,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.neonCyan,
                                maxLines = 1
                            )
                        }
                    }
                }
            } else {
                CockpitCompactUtilityCard(
                    title = "Lokasi Parkir",
                    subtitle = "Catat GPS",
                    iconRes = com.sarama.motor.core.designsystem.R.drawable.ic_btn_parking_pin,
                    accent = palette.neonCyan,
                    isActive = false,
                    palette = palette,
                    isGlassMode = hasCustomBg,
                    onClick = onOpenParkingSheet,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Baris 2: Tombol Melayang (tanpa teks Aktif/Nonaktif) berdampingan dengan Suara (tanpa contoh)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val floatingShape = RoundedCornerShape(14.dp)
                val floatingBorderColor = if (floatingRunning) {
                    palette.neonGreen.copy(alpha = if (hasCustomBg) 0.80f else 0.72f)
                } else {
                    palette.themeAccent.copy(alpha = if (hasCustomBg) 0.45f else 0.35f)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(floatingShape)
                        .background(
                            when {
                                hasCustomBg && palette.isDark -> Color(0x7A0B121C)
                                hasCustomBg -> Color(0x9EFFFFFF)
                                floatingRunning -> palette.neonGreen.copy(alpha = if (palette.isDark) 0.18f else 0.12f)
                                else -> palette.themeAccent.copy(alpha = if (palette.isDark) 0.10f else 0.08f)
                            }
                        )
                        .border(1.dp, floatingBorderColor, floatingShape)
                        .clickable(onClick = onToggleFloating)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(
                            id = com.sarama.motor.core.designsystem.R.drawable.ic_btn_floating_widget
                        ),
                        contentDescription = "Tombol Melayang",
                        tint = if (floatingRunning) palette.neonGreen else palette.inkPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Tombol Melayang",
                        fontFamily = ChakraPetchFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (floatingRunning) palette.neonGreen else palette.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val voiceShape = RoundedCornerShape(14.dp)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(voiceShape)
                        .background(
                            when {
                                hasCustomBg && palette.isDark -> Color(0x7A0B121C)
                                hasCustomBg -> Color(0x9EFFFFFF)
                                else -> palette.themeAccent.copy(alpha = if (palette.isDark) 0.14f else 0.10f)
                            }
                        )
                        .border(1.dp, palette.themeAccent.copy(alpha = if (hasCustomBg) 0.65f else 0.55f), voiceShape)
                        .clickable(onClick = onLaunchVoiceCommand)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Suara",
                        tint = palette.themeAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Suara",
                        fontFamily = ChakraPetchFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
