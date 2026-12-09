package com.sarama.motor.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sarama.motor.data.MotorAction
import com.sarama.motor.data.VehicleMode
import com.sarama.motor.ui.theme.LocalCockpitDesignTokens
import com.sarama.motor.viewmodel.WifiMotorUiState
import java.util.Locale

/**
 * Plain Material 3 cockpit host (clean slate — zero custom visual themes).
 */
@Composable
fun PremiumAutomotiveCockpit(
    uiState: WifiMotorUiState,
    onSelectVehicleMode: (VehicleMode) -> Unit,
    @Suppress("UNUSED_PARAMETER") onCycleThemeStyle: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    onToggleIgnition: () -> Unit,
    onToggleAutoStart: () -> Unit,
    onToggleSilence: () -> Unit,
    onToggleVibrationSensor: () -> Unit,
    onOpenWarmUpSheet: () -> Unit,
    onOpenVehiclePicker: () -> Unit,
    onRefreshConnection: () -> Unit,
    onToggleGloveMode: () -> Unit = {},
    onRequestSleepMode: () -> Unit = {},
    onSaveCarAuxConfig: (com.sarama.motor.data.AuxChannelConfig, com.sarama.motor.data.AuxChannelConfig) -> Unit = { _, _ -> },
    onOpenBatteryHistory: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showAuxConfigDialog by remember { mutableStateOf(false) }
    val tokens = LocalCockpitDesignTokens.current
    val vehicleName = uiState.selectedMotor?.name?.ifBlank { null }
        ?: if (uiState.isCarMode) "Mobil" else "Motor"

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Compact Header Bar (Vehicle Mode + Picker + Refresh)
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !uiState.isCarMode,
                        onClick = { onSelectVehicleMode(VehicleMode.MOTOR) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        label = { Text("Motor") }
                    )
                    SegmentedButton(
                        selected = uiState.isCarMode,
                        onClick = { onSelectVehicleMode(VehicleMode.CAR) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        label = { Text("Mobil") }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = vehicleName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (uiState.isCarMode) {
                            Text(
                                text = if (uiState.isModuleConnected) "Terhubung" else "Offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (uiState.isModuleConnected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onOpenVehiclePicker) {
                            Text("Ganti")
                        }
                        IconButton(onClick = onRefreshConnection) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Segarkan koneksi"
                            )
                        }
                    }
                }

                val batteryVolts = uiState.moduleBatteryVolts
                if (uiState.isCarMode && batteryVolts != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = onOpenBatteryHistory,
                            label = {
                                Text(String.format(Locale.US, "Aki %.1fV", batteryVolts))
                            }
                        )
                    }
                }
            }
        }

        // Motor Cockpit (:feature:motor) vs Car Cockpit (:feature:car — untouched)
        if (!uiState.isCarMode) {
            val battV = uiState.moduleBatteryVolts
            val isBikoraPro = uiState.resolvedConnectedOtaVariant == com.sarama.motor.network.FirmwareHardwareVariant.ESP32C3_MOTOR ||
                uiState.isBleActive || battV != null || uiState.moduleTempC != null
            com.sarama.motor.feature.motor.MotorReferenceCockpitSection(
                motorTheme = tokens.motorTheme,
                state = com.sarama.motor.feature.motor.MotorCockpitState(
                    isConnected = uiState.isModuleConnected,
                    isBikoraPro = isBikoraPro,
                    hasSeatActuator = uiState.selectedMotor?.hasSeatActuator ?: false,
                    ignitionOn = uiState.ignitionOn,
                    engineStartedInCycle = uiState.engineStartedInCycle,
                    lockModeAman = uiState.lockModeAman,
                    keylessAutoStartOn = uiState.settings.autoStartEnabled,
                    vibrationSensorOn = uiState.settings.vibrationSensorEnabled,
                    silenceModeOn = uiState.settings.silenceMode,
                    warmUpRunning = uiState.warmUpTimer.isRunning,
                    warmUpRemainingSeconds = uiState.warmUpTimer.remainingSeconds,
                    battV = battV,
                    crankMinV = uiState.moduleCrankMinVolts,
                    tempC = uiState.moduleTempC,
                    battLow = uiState.lowBatteryAlertMessage != null || (battV != null && battV < 11.8f),
                    battHigh = battV != null && battV >= 15.2f,
                    bleActive = uiState.isBleActive
                ),
                palette = com.sarama.motor.feature.motor.MotorCockpitPalette(
                    isDark = tokens.isDark,
                    neonCyan = MaterialTheme.colorScheme.primary,
                    neonAmber = MaterialTheme.colorScheme.secondary,
                    neonGreen = MaterialTheme.colorScheme.tertiary,
                    neonRed = MaterialTheme.colorScheme.error,
                    neonGold = MaterialTheme.colorScheme.secondary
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
                    onOpenBatteryHistory = onOpenBatteryHistory
                )
            )
        } else {
            com.sarama.motor.feature.car.CarReferenceCockpitSection(
                carTheme = tokens.carTheme,
                state = com.sarama.motor.feature.car.CarCockpitState(
                    ignitionOn = uiState.ignitionOn,
                    engineStartedInCycle = uiState.engineStartedInCycle,
                    acOn = uiState.carAcOn,
                    doorsLocked = uiState.carDoorsLocked,
                    hazardOn = uiState.carHazardOn,
                    lockModeAman = uiState.lockModeAman,
                    handbrakeOn = uiState.carHandbrakeOn,
                    autoLockRemOn = uiState.carAutoLockRemOn,
                    alarmBrakeOn = uiState.carAlarmBrake,
                    aux1On = uiState.carAux1On,
                    aux2On = uiState.carAux2On,
                    aux1Config = uiState.settings.aux1Config,
                    aux2Config = uiState.settings.aux2Config,
                    batteryVolts = uiState.moduleBatteryVolts,
                    warmUpRunning = uiState.warmUpTimer.isRunning,
                    warmUpRemainingSeconds = uiState.warmUpTimer.remainingSeconds,
                    silenceModeOn = uiState.settings.silenceMode,
                    keylessAutoStartOn = uiState.settings.autoStartEnabled
                ),
                palette = com.sarama.motor.feature.car.CarCockpitPalette(
                    isDark = tokens.isDark,
                    neonCyan = MaterialTheme.colorScheme.primary,
                    neonAmber = MaterialTheme.colorScheme.secondary,
                    neonGreen = MaterialTheme.colorScheme.tertiary,
                    neonRed = MaterialTheme.colorScheme.error,
                    neonGold = MaterialTheme.colorScheme.secondary
                ),
                callbacks = com.sarama.motor.feature.car.CarCockpitCallbacks(
                    onLockDoors = { onExecuteAction(MotorAction.CAR_LOCK) },
                    onUnlockDoors = { onExecuteAction(MotorAction.CAR_UNLOCK) },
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
                    onSirenOn = { onExecuteAction(MotorAction.CAR_SIRINE_ON) },
                    onToggleModeAman = {
                        onExecuteAction(if (uiState.lockModeAman) MotorAction.CAR_MODE_NORMAL else MotorAction.CAR_MODE_AMAN)
                    },
                    onTriggerAux1 = { onExecuteAction(MotorAction.CAR_AUX1_TRIGGER) },
                    onTriggerAux2 = { onExecuteAction(MotorAction.CAR_AUX2_TRIGGER) },
                    onOpenAuxConfig = { showAuxConfigDialog = true },
                    onOpenWarmUp = onOpenWarmUpSheet,
                    onToggleSilence = onToggleSilence,
                    onToggleKeyless = onToggleAutoStart
                )
            )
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

/**
 * Plain Material 3 Utility Dock (Zone 2).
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
    onToggleValetMode: () -> Unit = {},
    onOpenServiceDialog: () -> Unit = {},
    onOpenBatteryHistory: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val hasSavedParking = uiState.settings.lastParkingSpot != null
    val floatingRunning = uiState.settings.floatingServiceRunning
    val valetOn = uiState.settings.valetModeEnabled
    val serviceDays = computeServiceDaysRemaining(
        lastServiceMs = uiState.settings.serviceOilDateMs,
        intervalDays = uiState.settings.serviceIntervalDays
    )
    val serviceDueSoon = serviceDays != null && serviceDays <= 5
    var showMoreUtilities by remember { mutableStateOf(false) }

    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(
                onClick = { showMoreUtilities = !showMoreUtilities },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = when {
                        valetOn -> "Utilitas & Perawatan (Mode Bengkel Aktif)"
                        serviceDueSoon -> "Utilitas & Perawatan (Waktunya Servis)"
                        else -> "Utilitas & Perawatan"
                    },
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = if (showMoreUtilities) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null
                )
            }

            AnimatedVisibility(visible = showMoreUtilities) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenParkingSheet,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(id = com.sarama.motor.ui.icons.BikoraUtilityIcons.Parking),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (hasSavedParking) "Parkir: Ada" else "Lokasi Parkir", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onToggleFloating,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(id = com.sarama.motor.ui.icons.BikoraUtilityIcons.Floating),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (floatingRunning) "Melayang: ON" else "Tombol Melayang", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onToggleRemoteFisik,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(id = com.sarama.motor.ui.icons.BikoraUtilityIcons.Rf),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (uiState.remoteFisikOn) "Remote RF: ON" else "Remote RF: OFF", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (uiState.isCarMode) {
                            OutlinedButton(
                                onClick = { onExecuteAction(MotorAction.CAR_SIRINE_OFF) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Matikan Sirine", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        } else {
                            OutlinedButton(
                                onClick = onOpenBatteryHistory,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    painter = androidx.compose.ui.res.painterResource(id = com.sarama.motor.ui.icons.BikoraProTelemetryIcons.Battery),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Riwayat Aki", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onToggleValetMode,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(id = com.sarama.motor.ui.icons.BikoraUtilityIcons.Workshop),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (valetOn) "Bengkel: ON" else "Mode Bengkel", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onOpenServiceDialog,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(id = com.sarama.motor.ui.icons.BikoraUtilityIcons.Oil),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    serviceDays == null -> "Jadwal Oli"
                                    serviceDays <= 0 -> "Servis Sekarang"
                                    else -> "Oli: ${serviceDays}h"
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (uiState.isCarMode && uiState.moduleBatteryVolts == null) {
                        OutlinedButton(
                            onClick = onOpenBatteryHistory,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Riwayat Kesehatan Aki")
                        }
                    }
                }
            }

            FilledTonalButton(
                onClick = onLaunchVoiceCommand,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(id = com.sarama.motor.ui.icons.BikoraUtilityIcons.Sound),
                    contentDescription = "Perintah Suara",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (uiState.isCarMode) "Perintah Suara Mobil" else "Perintah Suara Motor",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
