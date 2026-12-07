package com.sarama.motor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sarama.motor.data.MotorAction
import com.sarama.motor.data.VehicleMode
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusWarning
import com.sarama.motor.viewmodel.WifiMotorUiState

/**
 * Switcher mode kendaraan (Auto / Motor / Mobil) yang ringkas dan dapat diubah manual kapan saja.
 * Pada mode Auto, aplikasi otomatis mendeteksi Mobil bila serial diawali "CAR", kategori Mobil,
 * atau perangkat melaporkan vehicleType = "car".
 */
@Composable
fun VehicleModeSwitcherBar(
    selectedPreference: VehicleMode,
    effectiveMode: VehicleMode,
    serialNumber: String,
    onSelectMode: (VehicleMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLabel = if (effectiveMode == VehicleMode.CAR) "MOBIL" else "MOTOR"
    val autoReason = when {
        selectedPreference != VehicleMode.AUTO -> "Manual"
        VehicleMode.isCarSerial(serialNumber) -> "Auto · Serial CAR"
        effectiveMode == VehicleMode.CAR -> "Auto · Mobil"
        else -> "Auto · Motor"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MODUL $activeLabel",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (effectiveMode == VehicleMode.CAR) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = autoReason,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VehicleMode.entries.forEach { mode ->
                    val isSelected = selectedPreference == mode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            )
                            .clickable { onSelectMode(mode) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Kokpit khusus Modul Mobil (BIKORA CAR PRO V1.0 — 7 Relay: ACC, ON/IGN, START, UNLOCK, LOCK, BUZZER, SEIN).
 */
@Composable
fun CarCockpitPanel(
    uiState: WifiMotorUiState,
    onExecuteAction: (MotorAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val engineOn = uiState.engineStartedInCycle
    val kontakOn = uiState.ignitionOn
    val acOn = uiState.carAcOn
    val doorsLocked = uiState.carDoorsLocked
    val hazardOn = uiState.carHazardOn
    val modeAman = uiState.lockModeAman
    val battV = uiState.moduleBatteryVolts

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Telemetry Status Strip Mobil
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.selectedMotor?.name?.ifBlank { "Bikora Car Pro" } ?: "Bikora Car Pro",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val tempC = uiState.moduleTempC
                        if (tempC != null) {
                            val isHot = tempC >= 75f
                            val isWarm = tempC >= 60f
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    isHot -> MaterialTheme.colorScheme.errorContainer
                                    isWarm -> Color(0x33F59E0B)
                                    else -> MaterialTheme.colorScheme.secondaryContainer
                                }
                            ) {
                                Text(
                                    text = String.format(java.util.Locale.US, "%.0f°C", tempC),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        isHot -> MaterialTheme.colorScheme.onErrorContainer
                                        isWarm -> Color(0xFFD97706)
                                        else -> MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (battV != null && battV > 0f) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (battV < 11.6f) MaterialTheme.colorScheme.errorContainer
                                else MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = String.format("%.2f V", battV),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (battV < 11.6f) MaterialTheme.colorScheme.onErrorContainer
                                    else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CarStatusChip("PINTU", if (doorsLocked) "LOCK" else "OPEN", doorsLocked, Modifier.weight(1f))
                    CarStatusChip("ACC/AC", if (acOn) "ON" else "OFF", acOn, Modifier.weight(1f))
                    CarStatusChip("KONTAK", if (kontakOn) "ON" else "OFF", kontakOn, Modifier.weight(1f))
                    CarStatusChip("MESIN", if (engineOn) "HIDUP" else "MATI", engineOn, Modifier.weight(1f))
                }

                if (uiState.carAlarmDoor || uiState.carAlarmBrake) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (uiState.carAlarmDoor) "ALARM PINTU DIBUKA PAKSA!" else "ALARM PEDAL REM TERPICU!",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 2. Push Start / Stop Engine Utama (Seperti Tombol Start Mobil Keyless)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
            tonalElevation = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (engineOn || kontakOn) "MATIKAN MESIN" else "PUSH START ENGINE",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (engineOn || kontakOn) "Matikan kontak, ACC & mesin mobil"
                        else "Otomatis: Kontak ON -> Jeda ECU -> Starter Smart Cut-Off -> ACC ON",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(CircleShape)
                        .background(
                            if (engineOn || kontakOn) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary
                        )
                        .border(3.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                        .clickable {
                            onExecuteAction(
                                if (engineOn || kontakOn) MotorAction.CAR_ENGINE_STOP
                                else MotorAction.CAR_ENGINE_START
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.PowerSettingsNew,
                            contentDescription = "Hidup atau Mati Mesin",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = if (engineOn || kontakOn) "MATI" else "HIDUP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 3. Kunci Sentral (Kunci & Buka Pintu)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CarActionTile(
                title = "KUNCI PINTU",
                subtitle = "Kunci Sentral",
                icon = Icons.Filled.Lock,
                highlighted = doorsLocked,
                highlightColor = MaterialTheme.colorScheme.primary,
                onClick = { onExecuteAction(MotorAction.CAR_LOCK) },
                modifier = Modifier.weight(1f)
            )
            CarActionTile(
                title = "BUKA PINTU",
                subtitle = "Buka Sentral",
                icon = Icons.Filled.LockOpen,
                highlighted = !doorsLocked,
                highlightColor = StatusOnline,
                onClick = { onExecuteAction(MotorAction.CAR_UNLOCK) },
                modifier = Modifier.weight(1f)
            )
        }

        // 4. ACC/AC & Kontak ON
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CarActionTile(
                title = if (acOn) "ACC / AC OFF" else "ACC / AC ON",
                subtitle = "Audio & Blower",
                icon = Icons.Filled.PowerSettingsNew,
                highlighted = acOn,
                highlightColor = MaterialTheme.colorScheme.tertiary,
                onClick = { onExecuteAction(if (acOn) MotorAction.CAR_AC_OFF else MotorAction.CAR_AC_ON) },
                modifier = Modifier.weight(1f)
            )
            CarActionTile(
                title = if (kontakOn) "KONTAK OFF" else "KONTAK ON",
                subtitle = "IGN / ECU Mobil",
                icon = Icons.Filled.Key,
                highlighted = kontakOn,
                highlightColor = StatusOnline,
                onClick = { onExecuteAction(if (kontakOn) MotorAction.CAR_KONTAK_OFF else MotorAction.CAR_KONTAK_ON) },
                modifier = Modifier.weight(1f)
            )
        }

        // 5. Sein/Hazard, Sirine & Mode Aman
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CarActionTile(
                title = if (hazardOn) "SEIN MATI" else "HAZARD / SEIN",
                subtitle = "Kedip Sein K/Ka",
                icon = Icons.Filled.WarningAmber,
                highlighted = hazardOn,
                highlightColor = StatusWarning,
                onClick = { onExecuteAction(MotorAction.CAR_HAZARD_TOGGLE) },
                modifier = Modifier.weight(1f)
            )
            CarActionTile(
                title = "SIRINE / CARI",
                subtitle = "Buzzer + Sein",
                icon = Icons.Filled.NotificationsActive,
                highlighted = false,
                highlightColor = StatusWarning,
                onClick = { onExecuteAction(MotorAction.CAR_SIRINE_ON) },
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = {
                onExecuteAction(if (modeAman) MotorAction.CAR_MODE_NORMAL else MotorAction.CAR_MODE_AMAN)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (modeAman) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
            )
        ) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (modeAman) "MODE AMAN AKTIF — KETUK UNTUK NORMAL" else "AKTIFKAN MODE AMAN & KUNCI PINTU",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CarStatusChip(
    label: String,
    value: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (active) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CarActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    highlighted: Boolean,
    highlightColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (highlighted) highlightColor.copy(alpha = 0.18f)
        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (highlighted) 1.5.dp else 0.5.dp,
                    color = if (highlighted) highlightColor else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (highlighted) highlightColor else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
