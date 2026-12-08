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
import androidx.compose.runtime.LaunchedEffect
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
import com.sarama.motor.ui.components.BatteryHealthHistoryDialog
import com.sarama.motor.ui.components.CompactDockIconItem
import com.sarama.motor.ui.components.DynamicEspSection
import com.sarama.motor.ui.components.GloveCockpitView
import com.sarama.motor.ui.components.LowBatterySafeguardBanner
import com.sarama.motor.ui.components.QuickMotorPickerSheet
import com.sarama.motor.ui.components.QuickParkingSheet
import com.sarama.motor.ui.components.ServiceReminderDialog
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
    onCycleThemeStyle: () -> Unit = {},
    onSelectCarAuxWindowMode: (Boolean) -> Unit = {},
    onToggleCarAutoWindowOnLock: (Boolean) -> Unit = {},
    onToggleValetMode: () -> Unit = {},
    onSaveServiceReminder: (Int, String) -> Unit = { _, _ -> },
    onRecordBatterySample: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            onStarterRelease()
        }
    }

    LaunchedEffect(uiState.moduleBatteryVolts) {
        val volts = uiState.moduleBatteryVolts
        if (volts != null && volts > 5.0f) {
            onRecordBatterySample(volts)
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
    var showMotorPickerSheet by remember { mutableStateOf(false) }
    var showWarmUpSheet by remember { mutableStateOf(false) }
    var showParkingSheet by remember { mutableStateOf(false) }
    var showServiceDialog by remember { mutableStateOf(false) }
    var showBatteryHistoryDialog by remember { mutableStateOf(false) }
    var pendingManualStartLabel by remember { mutableStateOf<String?>(null) }
    var pendingManualStartAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var lastDockUiTapAtMs by remember { mutableStateOf(0L) }
    fun acceptDockUiTap(): Boolean {
        val nowMs = System.currentTimeMillis()
        if (nowMs - lastDockUiTapAtMs < 250L) return false
        lastDockUiTapAtMs = nowMs
        return true
    }

    val fingerprintStartRequired = uiState.settings.fingerprintMotorControlEnabled
    val isLiveConnected = uiState.isModuleConnected || uiState.isWebSocketConnected
    val vehicleWord = if (uiState.isCarMode) "Mobil" else "Motor"
    val isManualVehicle = activeMotor?.isManualTransmission == true

    fun runWithManualSafetyIfNeeded(
        actionLabel: String,
        onConfirmed: () -> Unit
    ) {
        if (isManualVehicle) {
            pendingManualStartLabel = actionLabel
            pendingManualStartAction = onConfirmed
        } else {
            onConfirmed()
        }
    }

    fun runWithFingerprintIfNeeded(
        actionLabel: String,
        onAuthorized: () -> Unit
    ) {
        if (!fingerprintStartRequired || !isLiveConnected) {
            onAuthorized()
            return
        }
        com.sarama.motor.network.BiometricAuthHelper.authenticate(
            context = context,
            title = "$actionLabel via Sidik Jari",
            subtitle = "Tempelkan sidik jari pemilik untuk melanjutkan pada $vehicleWord",
            mode = com.sarama.motor.network.BiometricPromptMode.FINGERPRINT,
            negativeButtonText = "Batal",
            onNegativeButton = {},
            onSuccess = onAuthorized,
            onError = { errMsg ->
                if (errMsg.isNotBlank()) {
                    Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    val guardedExecuteAction: (MotorAction) -> Unit = { action ->
        val requiresFingerprintStart = when (action) {
            MotorAction.IGNITION_ON,
            MotorAction.DIRECT_START,
            MotorAction.ENGINE_START,
            MotorAction.STARTER_PRESS,
            MotorAction.CAR_KONTAK_ON,
            MotorAction.CAR_ENGINE_START -> true
            else -> false
        }
        val requiresManualNeutralCheck = when (action) {
            MotorAction.DIRECT_START,
            MotorAction.ENGINE_START,
            MotorAction.STARTER_PRESS,
            MotorAction.CAR_ENGINE_START -> true
            else -> false
        }
        val executeFinal = {
            if (requiresFingerprintStart) {
                runWithFingerprintIfNeeded(action.label) { onExecuteAction(action) }
            } else {
                onExecuteAction(action)
                if (action == MotorAction.CAR_LOCK &&
                    uiState.isCarMode &&
                    uiState.settings.carAuxWindowMode &&
                    uiState.settings.carAutoWindowOnLock
                ) {
                    onExecuteAction(MotorAction.CAR_WINDOW_UP)
                }
            }
        }
        if (requiresManualNeutralCheck) {
            runWithManualSafetyIfNeeded(action.label, executeFinal)
        } else {
            executeFinal()
        }
    }

    val guardedToggleIgnition: () -> Unit = {
        if (!uiState.ignitionOn) {
            runWithFingerprintIfNeeded("Nyalakan Kontak $vehicleWord") { onToggleIgnition() }
        } else {
            onToggleIgnition()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // ZONE 1: Kokpit Otomotif Premium 5-Tema
            item(key = "zone_1_premium_automotive_cockpit") {
                com.sarama.motor.ui.components.PremiumAutomotiveCockpit(
                    uiState = uiState,
                    onSelectVehicleMode = onUpdateVehicleMode,
                    onCycleThemeStyle = onCycleThemeStyle,
                    onExecuteAction = guardedExecuteAction,
                    onToggleIgnition = guardedToggleIgnition,
                    onToggleAutoStart = onToggleAutoStart,
                    onToggleSilence = onToggleSilence,
                    onToggleVibrationSensor = onToggleVibrationSensor,
                    onToggleGloveMode = onToggleGloveMode,
                    onOpenWarmUpSheet = {
                        runWithManualSafetyIfNeeded("Panasin Mesin $vehicleWord") {
                            showWarmUpSheet = true
                        }
                    },
                    onOpenVehiclePicker = { showMotorPickerSheet = true },
                    onRefreshConnection = {
                        if (!acceptDockUiTap()) return@PremiumAutomotiveCockpit
                        if (uiState.isModuleConnected) {
                            onRefreshNetwork()
                            onExecuteAction(MotorAction.STATUS)
                        } else {
                            onQuickReconnect()
                        }
                    },
                    onSelectCarAuxWindowMode = onSelectCarAuxWindowMode,
                    onToggleCarAutoWindowOnLock = onToggleCarAutoWindowOnLock,
                    onOpenBatteryHistory = { showBatteryHistoryDialog = true },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }



            if (uiState.lowBatteryAlertMessage != null) {
                item(key = "low_battery_safeguard_banner") {
                    Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                        LowBatterySafeguardBanner(
                            message = uiState.lowBatteryAlertMessage,
                            onOpenSeat = { onExecuteAction(MotorAction.SEAT) },
                            onDismiss = onDismissLowBatteryAlert,
                            hasSeat = activeMotor?.hasSeatActuator ?: false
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
                                text = if (uiState.isCarMode) {
                                    "Ketuk untuk memasukkan Kode Perangkat mobil"
                                } else {
                                    "Ketuk untuk memasukkan Kode Perangkat motor"
                                },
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

            // ZONE 2: Dock Utilitas & Asisten Suara menyatu penuh dengan tema kokpit aktif (muat 1 layar)
            item(key = "zone_2_clean_utilities") {
                com.sarama.motor.ui.components.ThemedCockpitUtilityDock(
                    uiState = uiState,
                    onToggleRemoteFisik = {
                        if (!acceptDockUiTap()) return@ThemedCockpitUtilityDock
                        onToggleRemoteFisik()
                    },
                    onOpenParkingSheet = {
                        if (!acceptDockUiTap()) return@ThemedCockpitUtilityDock
                        showParkingSheet = true
                    },
                    onRequestSleepMode = {
                        if (!uiState.isModuleConnected) {
                            onPromptOffline()
                            return@ThemedCockpitUtilityDock
                        }
                        if (!acceptDockUiTap()) return@ThemedCockpitUtilityDock
                        showSleepDialog = true
                    },
                    onToggleFloating = {
                        if (!acceptDockUiTap()) return@ThemedCockpitUtilityDock
                        onToggleFloating()
                    },
                    onExecuteAction = { act ->
                        if (!acceptDockUiTap()) return@ThemedCockpitUtilityDock
                        onExecuteAction(act)
                    },
                    onLaunchVoiceCommand = onLaunchVoiceCommand,
                    onToggleValetMode = {
                        if (!acceptDockUiTap()) return@ThemedCockpitUtilityDock
                        onToggleValetMode()
                    },
                    onOpenServiceDialog = {
                        if (!acceptDockUiTap()) return@ThemedCockpitUtilityDock
                        showServiceDialog = true
                    },
                    onOpenBatteryHistory = {
                        if (!acceptDockUiTap()) return@ThemedCockpitUtilityDock
                        showBatteryHistoryDialog = true
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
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

    if (showServiceDialog) {
        ServiceReminderDialog(
            isCarMode = uiState.isCarMode,
            lastServiceMs = uiState.settings.serviceOilDateMs,
            currentIntervalDays = uiState.settings.serviceIntervalDays,
            currentNote = uiState.settings.serviceNote,
            onSave = { days, note ->
                onSaveServiceReminder(days, note)
                showServiceDialog = false
            },
            onDismiss = { showServiceDialog = false }
        )
    }

    if (showBatteryHistoryDialog) {
        BatteryHealthHistoryDialog(
            liveVolts = uiState.moduleBatteryVolts,
            crankMinVolts = uiState.moduleCrankMinVolts,
            historyCsv = uiState.settings.batteryHistoryCsv,
            onDismiss = { showBatteryHistoryDialog = false }
        )
    }

    val manualAction = pendingManualStartAction
    if (manualAction != null) {
        val warningTint = if (isCockpitDarkTheme()) StatusWarning else StatusWarningLight
        AlertDialog(
            onDismissRequest = {
                pendingManualStartAction = null
                pendingManualStartLabel = null
            },
            icon = {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = "Pengaman Transmisi Manual",
                    tint = warningTint
                )
            },
            title = {
                Text(
                    text = "Pengaman Transmisi Manual",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = if (uiState.isCarMode) {
                        "Anda akan menjalankan \"${pendingManualStartLabel ?: "Starter Mesin"}\" pada mobil transmisi Manual.\n\nPastikan posisi tuas gigi NETRAL (N) dan rem tangan aktif sebelum menghidupkan mesin!"
                    } else {
                        "Anda akan menjalankan \"${pendingManualStartLabel ?: "Starter Mesin"}\" pada motor transmisi Manual.\n\nPastikan posisi gigi NETRAL (N) sebelum menghidupkan mesin dari jarak jauh!"
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val actionToRun = manualAction
                        pendingManualStartAction = null
                        pendingManualStartLabel = null
                        actionToRun()
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_confirm_manual_neutral")
                ) {
                    Text("Ya, Gigi Netral")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingManualStartAction = null
                        pendingManualStartLabel = null
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Batal")
                }
            }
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
                        "• Tekan biasa Tombol 1 (Kunci), Tombol 2 (Buka), Tombol 3 (Cari Motor), Tombol 4 (Hidup/Mati Mesin), dan kunci kontak fisik tetap berfungsi normal.\n" +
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



@Composable
private fun CleanUtilityChip(
    label: String,
    @androidx.annotation.DrawableRes iconRes: Int,
    active: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (active) accent.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.surfaceContainerHigh
            )
            .border(
                1.dp,
                if (active) accent.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            painter = androidx.compose.ui.res.painterResource(id = iconRes),
            contentDescription = label,
            tint = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
