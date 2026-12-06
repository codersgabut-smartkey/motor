package com.sarama.motor.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sarama.motor.R
import com.sarama.motor.data.MotorAction
import com.sarama.motor.data.MotorEntity
import com.sarama.motor.network.DynamicFeatureItem
import com.sarama.motor.ui.components.CompactDockIconItem
import com.sarama.motor.ui.components.DynamicEspSection
import com.sarama.motor.ui.components.GloveCockpitView
import com.sarama.motor.ui.components.LowBatterySafeguardBanner
import com.sarama.motor.ui.components.QuickMotorPickerSheet
import com.sarama.motor.ui.components.QuickParkingSheet
import com.sarama.motor.ui.components.SmartVoiceAssistantBanner
import com.sarama.motor.ui.components.WalkAwayAlertBanner
import com.sarama.motor.ui.components.WarmUpDurationSheet
import com.sarama.motor.ui.components.openAndroidHotspotSettings
import com.sarama.motor.ui.components.resolveWsSignalStatus
import com.sarama.motor.ui.theme.StatusInfo
import com.sarama.motor.ui.theme.StatusInfoLight
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusOnlineLight
import com.sarama.motor.ui.theme.StatusWarning
import com.sarama.motor.ui.theme.StatusWarningLight
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import com.sarama.motor.viewmodel.ConnectionBannerState
import com.sarama.motor.viewmodel.WifiMotorUiState

private val DashboardBannerShape = RoundedCornerShape(20.dp)
private val DashboardDockCardShape = RoundedCornerShape(28.dp)

@Composable
fun DashboardScreen(
    uiState: WifiMotorUiState,
    hasLocationPermission: Boolean,
    onSelectMotor: (MotorEntity) -> Unit,
    onToggleIgnition: () -> Unit,
    onStarterPressDown: () -> Unit,
    onStarterRelease: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    onDismissAlarmAlert: () -> Unit,
    onDismissWalkAwayAlert: () -> Unit,
    onCaptureParkingSpot: () -> Unit,
    onUpdateParkingNote: (String) -> Unit,
    onClearParkingSpot: () -> Unit,
    onQuickReconnect: () -> Unit,
    onStartWarmUp: (Int) -> Unit,
    onExtendWarmUp: () -> Unit,
    onStopWarmUpAndKill: () -> Unit,
    onCancelWarmUpKeepRunning: () -> Unit,
    onToggleAutoStart: () -> Unit,
    onToggleSilence: () -> Unit,
    onToggleRemoteFisik: () -> Unit,
    onToggleVibrationSensor: () -> Unit = {},
    onPromptOffline: () -> Unit = {},
    onLaunchVoiceCommand: () -> Unit,
    onRefreshNetwork: () -> Unit,
    onToggleFloating: () -> Unit,
    onToggleGloveMode: () -> Unit,
    onExitGloveMode: () -> Unit,
    onOpenNetworkScreen: () -> Unit,
    onOpenMotorsScreen: () -> Unit,
    onOpenSerialScreen: () -> Unit,
    onToggleDynamicSwitch: (DynamicFeatureItem, Boolean) -> Unit,
    onPreviewDynamicSlider: (String, Float) -> Unit,
    onCommitDynamicSlider: (DynamicFeatureItem, Float) -> Unit,
    onAutoScanAndSave: () -> Unit = {},
    onConfirmVoiceSleep: () -> Unit = {},
    onDismissVoiceSleep: () -> Unit = {},
    onConfirmVoiceShutdown: () -> Unit = {},
    onDismissVoiceShutdown: () -> Unit = {},
    onDismissLowBatteryAlert: () -> Unit = {},
    onUpdateVehicleMode: (com.sarama.motor.data.VehicleMode) -> Unit = {},
    modifier: Modifier = Modifier
) {
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            onStarterRelease()
        }
    }

    val context = LocalContext.current
    val activeMotor = uiState.selectedMotor
    var showSleepDialog by remember { mutableStateOf(false) }

    if (uiState.gloveModeActive) {
        Box(modifier = modifier.fillMaxSize()) {
            GloveCockpitView(
                uiState = uiState,
                onToggleIgnition = onToggleIgnition,
                onStarterPressDown = onStarterPressDown,
                onStarterRelease = onStarterRelease,
                onExecuteAction = onExecuteAction,
                onQuickReconnect = onQuickReconnect,
                onRefreshStatus = {
                    onRefreshNetwork()
                    onExecuteAction(MotorAction.STATUS)
                },
                onLaunchVoiceCommand = onLaunchVoiceCommand,
                onExitGloveMode = onExitGloveMode,
                modifier = Modifier.fillMaxSize()
            )
            if (uiState.lowBatteryAlertMessage != null ||
                uiState.walkAwayAlertMessage != null ||
                uiState.alarmVibrationAlert != null
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (uiState.alarmVibrationAlert != null) {
                        VibrationAlertBanner(
                            message = uiState.alarmVibrationAlert,
                            onLockAman = {
                                onDismissAlarmAlert()
                                onExecuteAction(MotorAction.MODE_AMAN)
                            },
                            onDismiss = onDismissAlarmAlert
                        )
                    }
                    if (uiState.walkAwayAlertMessage != null) {
                        WalkAwayAlertBanner(
                            message = uiState.walkAwayAlertMessage,
                            onDismiss = onDismissWalkAwayAlert
                        )
                    }
                    if (uiState.lowBatteryAlertMessage != null) {
                        LowBatterySafeguardBanner(
                            message = uiState.lowBatteryAlertMessage,
                            onOpenSeat = { onExecuteAction(MotorAction.SEAT) },
                            onDismiss = onDismissLowBatteryAlert,
                            hasSeat = activeMotor?.hasSeatActuator ?: true
                        )
                    }
                }
            }
        }
    } else {
    val targetIp = if (uiState.settings.autoIpMode) {
        uiState.settings.activeIp
    } else {
        activeMotor?.ipAddress ?: uiState.settings.activeIp
    }
    val targetPort = activeMotor?.port ?: uiState.settings.activePort
    val formattedIp = if (targetPort == 80) targetIp else "$targetIp:$targetPort"
    var showMotorPickerSheet by remember { mutableStateOf(false) }
    var showWarmUpSheet by remember { mutableStateOf(false) }
    var showParkingSheet by remember { mutableStateOf(false) }
    var lastDockUiTapAtMs by remember { mutableStateOf(0L) }
    fun acceptDockUiTap(): Boolean {
        val nowMs = System.currentTimeMillis()
        if (nowMs - lastDockUiTapAtMs < 250L) return false
        lastDockUiTapAtMs = nowMs
        return true
    }

    // Permanent hardware controls matching Sarama_SmartKey.ino firmware functions
    val showStarter = true
    val showIgnition = true
    val showModeAman = true
    val showSeat = activeMotor?.hasSeatActuator ?: true
    val showAutoStart = true
    val showSilence = true
    val showRemoteFisik = true
    val showJarakPlus = true
    val showJarakMin = true
    val showSleep = true
    val showFindMotor = true

    val latestLatencyMs = (uiState.connectionState as? ConnectionBannerState.Online)?.latencyMs
        ?: uiState.lastCommandLatencyMs
    val wsSignalStatus = remember(
        uiState.isWebSocketConnected,
        uiState.isModuleConnected,
        uiState.isQuickReconnecting,
        uiState.isAutoReconnecting,
        uiState.isWebSocketReconnecting,
        uiState.scanState.isScanning,
        uiState.moduleRssi,
        latestLatencyMs
    ) {
        resolveWsSignalStatus(
            isWebSocketConnected = uiState.isWebSocketConnected,
            isModuleConnected = uiState.isModuleConnected,
            isReconnecting = uiState.isQuickReconnecting || uiState.isAutoReconnecting || uiState.isWebSocketReconnecting,
            moduleRssi = uiState.moduleRssi,
            latencyMs = latestLatencyMs,
            isScanning = uiState.scanState.isScanning
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ZONE 0: Switcher Mode Kendaraan (Auto via Serial CAR / Manual Motor / Manual Mobil)
            item(key = "zone_0_vehicle_mode_switcher") {
                com.sarama.motor.ui.components.VehicleModeSwitcherBar(
                    selectedPreference = uiState.settings.vehicleMode,
                    effectiveMode = uiState.effectiveVehicleMode,
                    serialNumber = activeMotor?.serialNumber?.ifBlank { uiState.settings.deviceSerial }
                        ?: uiState.settings.deviceSerial,
                    onSelectMode = onUpdateVehicleMode,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            // ZONE 1: Kokpit Modular (Mobil atau Motor sesuai mode aktif)
            item(key = "zone_1_cockpit_console") {
                if (uiState.isCarMode) {
                    com.sarama.motor.ui.components.CarCockpitPanel(
                        uiState = uiState,
                        onExecuteAction = onExecuteAction,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                } else {
                SmartCockpitConsoleSurface(
                    targetIp = formattedIp,
                    isHotspotReady = uiState.localNetwork.isHotspotActive || uiState.localNetwork.isWifiConnected,
                    isHotspotActive = uiState.localNetwork.isHotspotActive,
                    isWebSocketConnected = uiState.isWebSocketConnected,
                    autoReconnectAttempt = uiState.autoReconnectAttempt,
                    wsSignalStatus = wsSignalStatus,
                    motorName = activeMotor?.name ?: "Bikora SmartKey",
                    brandModel = activeMotor?.brandModel ?: "Smart Keyless",
                    plateNumber = activeMotor?.plateNumber.orEmpty(),
                    motorPhotoPath = activeMotor?.photoPath.orEmpty(),
                    isModuleConnected = uiState.isModuleConnected,
                    isQuickReconnecting = uiState.isQuickReconnecting,
                    isAutoReconnecting = uiState.isAutoReconnecting,
                    isScanning = uiState.scanState.isScanning,
                    ignitionOn = uiState.ignitionOn,
                    lockModeAman = uiState.lockModeAman,
                    autoStartOn = uiState.settings.autoStartEnabled,
                    remoteFisikOn = uiState.remoteFisikOn,
                    showAutoStartIndicator = showAutoStart,
                    showRemoteIndicator = showRemoteFisik,
                    isStarterPressed = uiState.isStarterPressed,
                    engineStartedInCycle = uiState.engineStartedInCycle,
                    safeHoldEnabled = uiState.settings.safeHoldButtonsEnabled,
                    connectionState = uiState.connectionState,
                    showStarter = showStarter && !uiState.settings.fingerprintMotorControlEnabled,
                    showFingerprintStart = uiState.settings.fingerprintMotorControlEnabled,
                    showIgnition = showIgnition && (!uiState.settings.fingerprintMotorControlEnabled || uiState.ignitionOn),
                    showModeAman = showModeAman,
                    moduleBatteryVolts = uiState.moduleBatteryVolts,
                    isBleActive = uiState.isBleActive,
                    smartClickCount = uiState.smartClickCount,
                    isSmartProcessing = uiState.isSmartProcessing,
                    onConfigureIpClick = onOpenNetworkScreen,
                    onCopyIpLongClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Alamat Perangkat", targetIp))
                        Toast.makeText(context, "Alamat perangkat disalin", Toast.LENGTH_SHORT).show()
                    },
                    onRefreshClick = {
                        if (!acceptDockUiTap()) return@SmartCockpitConsoleSurface
                        if (uiState.isModuleConnected) {
                            onRefreshNetwork()
                            onExecuteAction(MotorAction.STATUS)
                        } else {
                            onQuickReconnect()
                        }
                    },
                    onQuickSwitchMotorClick = {
                        if (!acceptDockUiTap()) return@SmartCockpitConsoleSurface
                        showMotorPickerSheet = true
                    },
                    onToggleGloveMode = {
                        if (!acceptDockUiTap()) return@SmartCockpitConsoleSurface
                        onToggleGloveMode()
                    },
                    onOpenHotspotSettings = { openAndroidHotspotSettings(context) },
                    onAutoScan = onAutoScanAndSave,
                    onStarterPressDown = onStarterPressDown,
                    onStarterRelease = onStarterRelease,
                    onFingerprintStartClick = {
                        if (!uiState.isModuleConnected) {
                            onPromptOffline()
                            return@SmartCockpitConsoleSurface
                        }
                        if (!acceptDockUiTap()) return@SmartCockpitConsoleSurface
                        val motorCurrentlyOn = uiState.ignitionOn
                        com.sarama.motor.network.BiometricAuthHelper.authenticate(
                            context = context,
                            title = if (motorCurrentlyOn) "Matikan Motor via Sidik Jari" else "Hidupkan Motor via Sidik Jari",
                            subtitle = if (motorCurrentlyOn) {
                                "Tempelkan sidik jari untuk mematikan kontak dan mesin"
                            } else {
                                "Tempelkan sidik jari untuk langsung menghidupkan mesin"
                            },
                            mode = com.sarama.motor.network.BiometricPromptMode.FINGERPRINT,
                            negativeButtonText = "Batal",
                            onNegativeButton = {},
                            onSuccess = {
                                if (motorCurrentlyOn) {
                                    onExecuteAction(MotorAction.IGNITION_OFF)
                                } else {
                                    onExecuteAction(MotorAction.DIRECT_START)
                                }
                            },
                            onError = { errMsg ->
                                if (errMsg.isNotBlank()) {
                                    Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    },
                    onToggleIgnition = onToggleIgnition,
                    onModeAman = { onExecuteAction(MotorAction.MODE_AMAN) },
                    onModeNormal = { onExecuteAction(MotorAction.MODE_NORMAL) }
                )
                }
            }



            if (uiState.lowBatteryAlertMessage != null) {
                item(key = "low_battery_safeguard_banner") {
                    Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                        LowBatterySafeguardBanner(
                            message = uiState.lowBatteryAlertMessage,
                            onOpenSeat = { onExecuteAction(MotorAction.SEAT) },
                            onDismiss = onDismissLowBatteryAlert,
                            hasSeat = activeMotor?.hasSeatActuator ?: true
                        )
                    }
                }
            }

            if (uiState.walkAwayAlertMessage != null) {
                item(key = "walkaway_banner") {
                    Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                        WalkAwayAlertBanner(
                            message = uiState.walkAwayAlertMessage,
                            onDismiss = onDismissWalkAwayAlert
                        )
                    }
                }
            }

            if (uiState.alarmVibrationAlert != null) {
                item(key = "vibration_banner") {
                    Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                        VibrationAlertBanner(
                            message = uiState.alarmVibrationAlert,
                            onLockAman = {
                                onDismissAlarmAlert()
                                onExecuteAction(MotorAction.MODE_AMAN)
                            },
                            onDismiss = onDismissAlarmAlert
                        )
                    }
                }
            }

            if (!uiState.settings.isSerialConfigured) {
                item(key = "missing_serial_banner") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .minimumInteractiveComponentSize()
                            .clip(DashboardBannerShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable(onClick = onOpenSerialScreen)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("banner_missing_serial"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Key,
                            contentDescription = "Atur Kode Perangkat",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kode Perangkat Belum Diatur",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Ketuk untuk memasukkan Kode Perangkat motor",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (uiState.warmUpTimer.isRunning) {
                item(key = "active_warmup_card") {
                    Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                        ActiveWarmUpCard(
                            warmUpState = uiState.warmUpTimer,
                            onExtendWarmUp = onExtendWarmUp,
                            onStopAndKill = onStopWarmUpAndKill,
                            onCancelKeepRunning = onCancelWarmUpKeepRunning
                        )
                    }
                }
            }

            // ZONE 2: Permanent 4x2 Module Icon Grid + App Utilities + Offline Voice
            item(key = "zone_2_unified_dock") {
                val isDark = isCockpitDarkTheme()
                val primaryAccent = MaterialTheme.colorScheme.primary
                val secondaryAccent = MaterialTheme.colorScheme.secondary
                val emeraldAccent = if (isDark) StatusOnline else StatusOnlineLight
                val skyAccent = if (isDark) StatusInfo else StatusInfoLight

                val atMaxRange = uiState.rssiThresholdDbm <= com.sarama.motor.viewmodel.WifiMotorViewModel.MIN_RSSI_THRESHOLD_DBM
                val atMinRange = uiState.rssiThresholdDbm >= com.sarama.motor.viewmodel.WifiMotorViewModel.MAX_RSSI_THRESHOLD_DBM
                val hardwareReady = uiState.isModuleConnected
                val seatPulseNonce = if (uiState.lastTriggeredActionId == "seat") uiState.lastTriggeredActionNonce else 0L
                val jarakPlusPulseNonce = if (uiState.lastTriggeredActionId == "jarak_plus") uiState.lastTriggeredActionNonce else 0L
                val jarakMinPulseNonce = if (uiState.lastTriggeredActionId == "jarak_min") uiState.lastTriggeredActionNonce else 0L
                val findMotorPulseNonce = if (uiState.lastTriggeredActionId == "find_motor") uiState.lastTriggeredActionNonce else 0L
                val wemosPermanentIcons = remember(
                    showSeat,
                    atMaxRange,
                    atMinRange,
                    hardwareReady,
                    uiState.settings.autoStartEnabled,
                    uiState.settings.silenceMode,
                    uiState.settings.vibrationSensorEnabled,
                    uiState.remoteFisikOn,
                    seatPulseNonce,
                    jarakPlusPulseNonce,
                    jarakMinPulseNonce,
                    findMotorPulseNonce,
                    primaryAccent,
                    secondaryAccent,
                    skyAccent,
                    onExecuteAction,
                    onToggleAutoStart,
                    onToggleSilence,
                    onToggleRemoteFisik,
                    onToggleVibrationSensor,
                    onPromptOffline
                ) {
                    buildList {
                        if (showSeat) {
                            add(
                                CompactDockIconItem(
                                    id = "seat",
                                    label = "Buka Jok",
                                    contentDescription = "Buka Jok",
                                    icon = Icons.Filled.Key,
                                    iconRes = R.drawable.ic_motor_seat,
                                    isActive = false,
                                    isToggle = false,
                                    requireHold = false,
                                    isHardwareReady = hardwareReady,
                                    pulseNonce = if (uiState.lastTriggeredActionId == "seat") uiState.lastTriggeredActionNonce else 0L,
                                    accentColor = secondaryAccent,
                                    testTag = "btn_seat",
                                    onClick = { onExecuteAction(MotorAction.SEAT) }
                                )
                            )
                        }
                        if (showAutoStart) {
                            add(
                                CompactDockIconItem(
                                    id = "auto_start",
                                    label = "Auto Start",
                                    contentDescription = if (uiState.settings.autoStartEnabled) "Auto Start Aktif" else "Auto Start Mati",
                                    icon = Icons.Filled.AutoMode,
                                    isActive = uiState.settings.autoStartEnabled,
                                    isHardwareReady = hardwareReady,
                                    accentColor = primaryAccent,
                                    testTag = "btn_autostart",
                                    onClick = onToggleAutoStart
                                )
                            )
                        }
                        if (showSilence) {
                            add(
                                CompactDockIconItem(
                                    id = "silence",
                                    label = if (uiState.settings.silenceMode) "Senyap" else "Bunyi",
                                    contentDescription = if (uiState.settings.silenceMode) "Mode Senyap Aktif" else "Mode Bunyi Aktif",
                                    icon = if (uiState.settings.silenceMode) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                                    isActive = uiState.settings.silenceMode,
                                    isHardwareReady = hardwareReady,
                                    accentColor = secondaryAccent,
                                    testTag = "btn_silence",
                                    onClick = onToggleSilence
                                )
                            )
                        }
                        if (showRemoteFisik) {
                            add(
                                CompactDockIconItem(
                                    id = "remote_fisik",
                                    label = "Remote",
                                    contentDescription = if (uiState.remoteFisikOn) "Remote Fisik Aktif" else "Remote Fisik Mati",
                                    icon = Icons.Filled.SettingsRemote,
                                    isActive = uiState.remoteFisikOn,
                                    isHardwareReady = hardwareReady,
                                    accentColor = secondaryAccent,
                                    testTag = "btn_remote_fisik",
                                    onClick = onToggleRemoteFisik
                                )
                            )
                        }
                        add(
                            CompactDockIconItem(
                                id = "vibration_sensor",
                                label = "Getar",
                                contentDescription = if (uiState.settings.vibrationSensorEnabled) "Sensor Getar Aktif" else "Sensor Getar Mati",
                                icon = Icons.Filled.Vibration,
                                isActive = uiState.settings.vibrationSensorEnabled,
                                isHardwareReady = hardwareReady,
                                accentColor = primaryAccent,
                                testTag = "btn_vibration_sensor",
                                onClick = onToggleVibrationSensor
                            )
                        )
                        if (showJarakPlus) {
                            add(
                                CompactDockIconItem(
                                    id = "jarak_plus",
                                    label = "Jarak +",
                                    contentDescription = if (atMaxRange) "Jarak Deteksi Sudah Maksimal" else "Tambah Sensitivitas Jarak",
                                    icon = Icons.Filled.Radar,
                                    iconRes = R.drawable.ic_range_plus,
                                    isActive = false,
                                    isEnabled = true,
                                    isToggle = false,
                                    isHardwareReady = hardwareReady,
                                    statusBadge = if (atMaxRange) "MAX" else null,
                                    pulseNonce = if (uiState.lastTriggeredActionId == "jarak_plus") uiState.lastTriggeredActionNonce else 0L,
                                    accentColor = skyAccent,
                                    testTag = "btn_jarak_plus",
                                    onClick = { onExecuteAction(MotorAction.JARAK_PLUS) }
                                )
                            )
                        }
                        if (showJarakMin) {
                            add(
                                CompactDockIconItem(
                                    id = "jarak_min",
                                    label = "Jarak −",
                                    contentDescription = if (atMinRange) "Jarak Deteksi Sudah Minimal" else "Kurangi Sensitivitas Jarak",
                                    icon = Icons.Filled.Radar,
                                    iconRes = R.drawable.ic_range_minus,
                                    isActive = false,
                                    isEnabled = true,
                                    isToggle = false,
                                    isHardwareReady = hardwareReady,
                                    statusBadge = if (atMinRange) "MIN" else null,
                                    pulseNonce = if (uiState.lastTriggeredActionId == "jarak_min") uiState.lastTriggeredActionNonce else 0L,
                                    accentColor = skyAccent,
                                    testTag = "btn_jarak_min",
                                    onClick = { onExecuteAction(MotorAction.JARAK_MIN) }
                                )
                            )
                        }
                        if (showSleep) {
                            add(
                                CompactDockIconItem(
                                    id = "sleep",
                                    label = "Hemat",
                                    contentDescription = "Mode Hemat Daya Aki",
                                    icon = Icons.Filled.BatterySaver,
                                    isActive = false,
                                    isToggle = false,
                                    isHardwareReady = hardwareReady,
                                    accentColor = primaryAccent,
                                    testTag = "btn_sleep_mode",
                                    onClick = {
                                        if (!hardwareReady) {
                                            onPromptOffline()
                                            return@CompactDockIconItem
                                        }
                                        if (!acceptDockUiTap()) return@CompactDockIconItem
                                        showSleepDialog = true
                                    }
                                )
                            )
                        }
                        if (showFindMotor) {
                            add(
                                CompactDockIconItem(
                                    id = "find_motor",
                                    label = "Cari Motor",
                                    contentDescription = "Bunyikan Penanda Cari Motor",
                                    icon = Icons.Filled.NotificationsActive,
                                    iconRes = R.drawable.ic_find_motor,
                                    isActive = false,
                                    isToggle = false,
                                    isHardwareReady = hardwareReady,
                                    pulseNonce = if (uiState.lastTriggeredActionId == "find_motor") uiState.lastTriggeredActionNonce else 0L,
                                    accentColor = skyAccent,
                                    testTag = "btn_find_motor",
                                    onClick = { onExecuteAction(MotorAction.FIND_MOTOR) }
                                )
                            )
                        }
                    }
                }
                val warmUpIsRunning = uiState.warmUpTimer.isRunning
                val warmUpLabel = if (warmUpIsRunning) uiState.warmUpTimer.formattedRemaining else "Pemanas"
                val floatingRunning = uiState.settings.floatingServiceRunning
                val hasSavedParking = uiState.settings.lastParkingSpot != null
                val appUtilityIcons = remember(
                    hardwareReady,
                    warmUpIsRunning,
                    warmUpLabel,
                    floatingRunning,
                    hasSavedParking,
                    uiState.settings.fingerprintMotorControlEnabled,
                    primaryAccent,
                    skyAccent,
                    emeraldAccent,
                    onToggleFloating,
                    onPromptOffline
                ) {
                    (if (!uiState.settings.fingerprintMotorControlEnabled || warmUpIsRunning) {
                        listOf(
                            CompactDockIconItem(
                                id = "warmup",
                                label = warmUpLabel,
                                contentDescription = "Timer Pemanas Mesin",
                                icon = if (warmUpIsRunning) Icons.Filled.Timer else Icons.Filled.LocalFireDepartment,
                                isActive = warmUpIsRunning,
                                isHardwareReady = hardwareReady || warmUpIsRunning,
                                accentColor = primaryAccent,
                                testTag = "btn_open_warmup_sheet",
                                onClick = {
                                    if (!hardwareReady && !warmUpIsRunning) {
                                        onPromptOffline()
                                        return@CompactDockIconItem
                                    }
                                    if (!acceptDockUiTap()) return@CompactDockIconItem
                                    showWarmUpSheet = true
                                }
                            )
                        )
                    } else {
                        emptyList()
                    }) + listOf(
                        CompactDockIconItem(
                            id = "quick_parking",
                            label = if (hasSavedParking) "Parkir ✓" else "Parkir GPS",
                            contentDescription = "Simpan atau Cari Lokasi Parkir GPS",
                            icon = Icons.Filled.LocationOn,
                            isActive = hasSavedParking,
                            accentColor = skyAccent,
                            testTag = "btn_quick_parking_sheet",
                            onClick = {
                                if (!acceptDockUiTap()) return@CompactDockIconItem
                                showParkingSheet = true
                            }
                        ),
                        CompactDockIconItem(
                            id = "floating",
                            label = "Melayang",
                            contentDescription = "Tombol Melayang",
                            icon = Icons.Filled.PictureInPictureAlt,
                            isActive = floatingRunning,
                            accentColor = emeraldAccent,
                            testTag = "btn_floating_toggle",
                            onClick = {
                                if (!acceptDockUiTap()) return@CompactDockIconItem
                                onToggleFloating()
                            }
                        )
                    )
                }

                when (uiState.settings.menuLayoutStyle) {
                    com.sarama.motor.data.MenuLayoutStyle.CLASSIC -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = DashboardDockCardShape,
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 11.dp, vertical = 9.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                DynamicEspSection(
                                    config = uiState.espHandshakeConfig,
                                    wemosSecondaryIcons = wemosPermanentIcons,
                                    appUtilityIcons = appUtilityIcons,
                                    rssiThresholdDbm = uiState.rssiThresholdDbm,
                                    liveRssiDbm = uiState.moduleRssi,
                                    autoStartEnabled = uiState.settings.autoStartEnabled,
                                    isModuleConnected = uiState.isModuleConnected,
                                    onToggleSwitch = onToggleDynamicSwitch,
                                    onPreviewSlider = onPreviewDynamicSlider,
                                    onCommitSlider = onCommitDynamicSlider
                                )

                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f)
                                )

                                SmartVoiceAssistantBanner(
                                    smartVoiceEnabled = uiState.settings.smartOfflineVoiceEnabled,
                                    volumeVoiceShortcutEnabled = uiState.settings.volumeVoiceShortcutEnabled,
                                    onLaunchMic = onLaunchVoiceCommand
                                )
                            }
                        }
                    }

                    com.sarama.motor.data.MenuLayoutStyle.MODERN_COMPACT -> {
                        com.sarama.motor.ui.components.ModernCompactCockpitDock(
                            wemosIcons = wemosPermanentIcons,
                            utilityIcons = appUtilityIcons,
                            espConfig = uiState.espHandshakeConfig,
                            rssiThresholdDbm = uiState.rssiThresholdDbm,
                            liveRssiDbm = uiState.moduleRssi,
                            autoStartEnabled = uiState.settings.autoStartEnabled,
                            isModuleConnected = uiState.isModuleConnected,
                            smartVoiceEnabled = uiState.settings.smartOfflineVoiceEnabled,
                            volumeVoiceShortcutEnabled = uiState.settings.volumeVoiceShortcutEnabled,
                            onLaunchVoiceCommand = onLaunchVoiceCommand,
                            onToggleDynamicSwitch = onToggleDynamicSwitch,
                            onPreviewDynamicSlider = onPreviewDynamicSlider,
                            onCommitDynamicSlider = onCommitDynamicSlider
                        )
                    }

                    com.sarama.motor.data.MenuLayoutStyle.SPORT_HUD -> {
                        com.sarama.motor.ui.components.SportHudCockpitDock(
                            wemosIcons = wemosPermanentIcons,
                            utilityIcons = appUtilityIcons,
                            espConfig = uiState.espHandshakeConfig,
                            rssiThresholdDbm = uiState.rssiThresholdDbm,
                            liveRssiDbm = uiState.moduleRssi,
                            latencyMs = latestLatencyMs,
                            ignitionOn = uiState.ignitionOn,
                            lockModeAman = uiState.lockModeAman,
                            remoteFisikOn = uiState.remoteFisikOn,
                            autoStartEnabled = uiState.settings.autoStartEnabled,
                            isModuleConnected = uiState.isModuleConnected,
                            smartVoiceEnabled = uiState.settings.smartOfflineVoiceEnabled,
                            volumeVoiceShortcutEnabled = uiState.settings.volumeVoiceShortcutEnabled,
                            onLaunchVoiceCommand = onLaunchVoiceCommand,
                            onToggleDynamicSwitch = onToggleDynamicSwitch,
                            onPreviewDynamicSlider = onPreviewDynamicSlider,
                            onCommitDynamicSlider = onCommitDynamicSlider
                        )
                    }

                    com.sarama.motor.data.MenuLayoutStyle.MINIMAL_ZEN -> {
                        com.sarama.motor.ui.components.MinimalZenCockpitDock(
                            wemosIcons = wemosPermanentIcons,
                            utilityIcons = appUtilityIcons,
                            espConfig = uiState.espHandshakeConfig,
                            rssiThresholdDbm = uiState.rssiThresholdDbm,
                            liveRssiDbm = uiState.moduleRssi,
                            autoStartEnabled = uiState.settings.autoStartEnabled,
                            isModuleConnected = uiState.isModuleConnected,
                            onLaunchVoiceCommand = onLaunchVoiceCommand,
                            onToggleDynamicSwitch = onToggleDynamicSwitch,
                            onPreviewDynamicSlider = onPreviewDynamicSlider,
                            onCommitDynamicSlider = onCommitDynamicSlider
                        )
                    }
                }
            }
        }
    }

    if (showMotorPickerSheet) {
        QuickMotorPickerSheet(
            motors = uiState.motors,
            globalSerialFallback = uiState.settings.deviceSerial,
            onSelectMotor = onSelectMotor,
            onManageMotors = onOpenMotorsScreen,
            onDismiss = { showMotorPickerSheet = false }
        )
    }

    if (showWarmUpSheet) {
        WarmUpDurationSheet(
            motorName = activeMotor?.name ?: "Bikora SmartKey",
            onStartWarmUp = onStartWarmUp,
            onDismiss = { showWarmUpSheet = false }
        )
    }

    if (showParkingSheet) {
        QuickParkingSheet(
            parkingSpot = uiState.settings.lastParkingSpot,
            hasLocationPermission = hasLocationPermission,
            isCapturingParking = uiState.isCapturingParking,
            parkingCaptureStatus = uiState.parkingCaptureStatus,
            onCaptureParkingSpot = onCaptureParkingSpot,
            onUpdateParkingNote = onUpdateParkingNote,
            onClearParkingSpot = onClearParkingSpot,
            onDismiss = { showParkingSheet = false }
        )
    }
    }

    if (showSleepDialog || uiState.pendingVoiceSleepConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showSleepDialog = false
                onDismissVoiceSleep()
            },
            icon = {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = "Aktifkan Mode Hemat Daya?",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = "Perangkat otomatis mengunci Mode Aman, memberi 3x bunyi pendek, lalu mematikan koneksi WiFi untuk menghemat aki (juga aktif otomatis setelah 12 jam parkir atau dengan menahan Tombol 1 Remote Fisik selama 2–3 detik).\n\n" +
                        "• Tekan biasa Tombol 1 (Kunci), Tombol 2 (Buka), Tombol 3 (Cari Motor), Tombol 4 (Start/Stop), dan kunci kontak fisik tetap berfungsi normal.\n" +
                        "• Untuk menyalakan koneksi HP kembali: tahan Tombol 2 Remote Fisik selama 2–3 detik hingga terdengar 1x bunyi panjang.",
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val confirmFromVoice = uiState.pendingVoiceSleepConfirmation && !showSleepDialog
                        showSleepDialog = false
                        if (confirmFromVoice) {
                            onConfirmVoiceSleep()
                        } else {
                            onDismissVoiceSleep()
                            onExecuteAction(MotorAction.SLEEP)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_confirm_sleep")
                ) {
                    Text("Aktifkan Hemat Daya")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSleepDialog = false
                        onDismissVoiceSleep()
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Batal")
                }
            }
        )
    }

    val pendingShutdown = uiState.pendingVoiceShutdownConfirmation
    if (pendingShutdown != null) {
        val warningTint = if (isCockpitDarkTheme()) StatusWarning else StatusWarningLight
        AlertDialog(
            onDismissRequest = onDismissVoiceShutdown,
            icon = {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = "Peringatan matikan mesin lewat suara",
                    tint = warningTint
                )
            },
            title = {
                Text(
                    text = "Konfirmasi Matikan Mesin",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = "Kontak motor masih menyala.\n\nPerintah suara: \"${pendingShutdown.spokenText}\"\nAksi: ${pendingShutdown.label}\n\nYakin ingin mematikan mesin sekarang? Ketuk tombol atau ucapkan \"Ya\" / \"Batal\".",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmVoiceShutdown,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_confirm_voice_shutdown")
                ) {
                    Text("Ya, Matikan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissVoiceShutdown,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_cancel_voice_shutdown")
                ) {
                    Text("Batal")
                }
            }
        )
    }
}


