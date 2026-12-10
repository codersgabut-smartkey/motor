package com.sarama.motor.feature.car

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.core.designsystem.R
import com.sarama.motor.ui.theme.CarCockpitTheme
import com.sarama.motor.ui.theme.ChakraPetchFamily
import com.sarama.motor.ui.theme.JetBrainsMonoFamily
import com.sarama.motor.ui.theme.StatusDanger
import com.sarama.motor.ui.theme.StatusInfo
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusWarning
import com.sarama.motor.ui.theme.WifiMotorTheme
import java.util.Locale

/**
 * Header Telemetri & Status Kabin Khusus Mode Mobil (PCB V4.3 X3).
 * Menampilkan koneksi (Wi-Fi / WS / BLE / STA / RSSI), Mode Aman/Normal,
 * telemetri (Aki, Crank, Suhu, Rem Tangan, Alert Aki), status kabin sekilas
 * (Kontak, Mesin, Pintu, AC), serta pemilih kepadatan Ringkas / Lengkap.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CarTelemetryAndStatusBar(
    state: CarCockpitState,
    density: CarCockpitDensity,
    onToggleDensity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val cardShape = RoundedCornerShape(14.dp)

    val connectionLabel = when {
        !state.isConnected -> "Offline"
        state.isBleActive && state.isWebSocketConnected -> "BLE + Wi-Fi"
        state.isBleActive -> "BLE 5.0"
        state.isWebSocketConnected -> "Wi-Fi WS"
        else -> "Wi-Fi"
    }
    val connectionColor = if (state.isConnected) StatusOnline else scheme.error

    Surface(
        shape = cardShape,
        color = scheme.surfaceContainerLow,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Baris 1: Status Koneksi, Mode Keamanan & Toggle Kepadatan (Ringkas / Lengkap)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    CarMiniStatusChip(
                        text = buildString {
                            append(connectionLabel)
                            if (state.staConnected) append(" • STA")
                            state.rssiDbm?.let { append(" ${it}dBm") }
                        },
                        accent = connectionColor
                    )
                    CarMiniStatusChip(
                        text = if (state.lockModeAman) "Mode Aman" else "Mode Normal",
                        accent = if (state.lockModeAman) StatusWarning else StatusOnline
                    )
                }
                Surface(
                    onClick = onToggleDensity,
                    shape = RoundedCornerShape(999.dp),
                    color = scheme.primaryContainer,
                    border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = if (density == CarCockpitDensity.RINGKAS) "Ringkas" else "Lengkap",
                        fontFamily = ChakraPetchFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Baris 2: Status Kabin Sekilas (Kontak | Mesin | Pintu | AC)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                CarCabinGlancePill(
                    label = "Kontak",
                    value = if (state.ignitionOn) "ON" else "OFF",
                    active = state.ignitionOn,
                    accent = StatusInfo,
                    modifier = Modifier.weight(1f)
                )
                CarCabinGlancePill(
                    label = "Mesin",
                    value = if (state.engineStartedInCycle) "HIDUP" else "MATI",
                    active = state.engineStartedInCycle,
                    accent = StatusOnline,
                    modifier = Modifier.weight(1f)
                )
                CarCabinGlancePill(
                    label = "Pintu",
                    value = if (state.doorsLocked) "KUNCI" else "BUKA",
                    active = state.doorsLocked,
                    accent = if (state.doorsLocked) StatusOnline else StatusWarning,
                    modifier = Modifier.weight(1f)
                )
                CarCabinGlancePill(
                    label = "AC",
                    value = if (state.acOn) "ON" else "OFF",
                    active = state.acOn,
                    accent = scheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Baris 3: Telemetri Aktif (Aki, Crank, Suhu, Rem Tangan, Alert Tegangan)
            val hasTelemetry = state.batteryVolts != null || state.crankMinVolts != null ||
                state.tempC != null || state.handbrakeOn || state.battLow || state.battHigh
            if (hasTelemetry) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    state.batteryVolts?.let { v ->
                        val alert = state.battLow || state.battHigh
                        CarMiniStatusChip(
                            text = String.format(Locale.US, "Aki %.1fV", v),
                            accent = when {
                                state.battLow -> StatusDanger
                                state.battHigh -> StatusWarning
                                else -> StatusOnline
                            },
                            iconRes = if (alert) R.drawable.ic_tel_volt_alert else R.drawable.ic_tel_battery
                        )
                    }
                    state.crankMinVolts?.takeIf { it > 4f }?.let { cv ->
                        CarMiniStatusChip(
                            text = String.format(Locale.US, "Crank %.1fV", cv),
                            accent = StatusInfo,
                            iconRes = R.drawable.ic_tel_crank
                        )
                    }
                    state.tempC?.let { t ->
                        CarMiniStatusChip(
                            text = String.format(Locale.US, "%.1f°C", t),
                            accent = scheme.secondary,
                            iconRes = R.drawable.ic_tel_temp
                        )
                    }
                    if (state.handbrakeOn) {
                        CarMiniStatusChip(
                            text = "Rem Tangan",
                            accent = StatusWarning,
                            iconRes = R.drawable.ic_car_brake_alarm
                        )
                    }
                    if (state.battLow) {
                        CarMiniStatusChip(
                            text = "Aki Lemah",
                            accent = StatusDanger,
                            iconRes = R.drawable.ic_tel_volt_alert
                        )
                    } else if (state.battHigh) {
                        CarMiniStatusChip(
                            text = "Overcharge",
                            accent = StatusWarning,
                            iconRes = R.drawable.ic_tel_volt_alert
                        )
                    }
                }
            }
        }
    }
}

/**
 * Baris Akses Cepat Harian Mobil: Buka Bagasi (bagasi/buka) & Sirine (ON / OFF).
 */
@Composable
fun CarQuickUtilityRow(
    state: CarCockpitState,
    callbacks: CarCockpitCallbacks,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CarCompactActionChip(
            title = "Buka Bagasi",
            iconRes = R.drawable.ic_car_trunk,
            accent = scheme.primary,
            isActive = false,
            onClick = callbacks.onOpenTrunk,
            modifier = Modifier.weight(1f)
        )
        CarCompactActionChip(
            title = if (state.sirenActive) "Matikan Sirine" else "Sirine",
            iconRes = R.drawable.ic_car_siren,
            accent = StatusDanger,
            isActive = state.sirenActive,
            onClick = if (state.sirenActive) callbacks.onSirenOff else callbacks.onSirenOn,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Panel Fitur Tambahan Mobil (tampil pada kepadatan Standar / Lengkap):
 * Kontak ON/OFF, AUX 1 / AUX 2 (bila aktif), Mode Senyap, dan Alarm Rem.
 */
@Composable
fun CarAdditionalFeaturesPanel(
    state: CarCockpitState,
    callbacks: CarCockpitCallbacks,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CarCompactActionChip(
                title = if (state.ignitionOn) "Kontak OFF" else "Kontak ON",
                iconRes = R.drawable.ic_car_ignition,
                accent = StatusInfo,
                isActive = state.ignitionOn,
                onClick = callbacks.onToggleKontakOn,
                modifier = Modifier.weight(1f)
            )
            CarCompactActionChip(
                title = if (state.silenceModeOn) "Senyap: ON" else "Mode Senyap",
                iconRes = R.drawable.ic_car_silent,
                accent = scheme.secondary,
                isActive = state.silenceModeOn,
                onClick = callbacks.onToggleSilence,
                modifier = Modifier.weight(1f)
            )
            CarCompactActionChip(
                title = if (state.alarmBrakeOn) "Alarm Rem: ON" else "Alarm Rem",
                iconRes = R.drawable.ic_car_brake_alarm,
                accent = StatusWarning,
                isActive = state.alarmBrakeOn,
                onClick = callbacks.onToggleAlarmBrake,
                modifier = Modifier.weight(1f)
            )
        }

        val showAux1 = state.aux1Config.isEnabled
        val showAux2 = state.aux2Config.isEnabled
        if (showAux1 || showAux2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (showAux1) {
                    CarCompactActionChip(
                        title = state.aux1Config.label.ifBlank { "AUX 1" },
                        iconRes = R.drawable.ic_car_aux,
                        accent = scheme.primary,
                        isActive = state.aux1On,
                        onClick = callbacks.onTriggerAux1,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (showAux2) {
                    CarCompactActionChip(
                        title = state.aux2Config.label.ifBlank { "AUX 2" },
                        iconRes = R.drawable.ic_car_aux,
                        accent = scheme.tertiary,
                        isActive = state.aux2On,
                        onClick = callbacks.onTriggerAux2,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CarMiniStatusChip(
    text: String,
    accent: Color,
    @DrawableRes iconRes: Int? = null
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.48f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(11.dp)
                )
            }
            Text(
                text = text,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CarCabinGlancePill(
    label: String,
    value: String,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (active) accent.copy(alpha = 0.14f) else scheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, if (active) accent.copy(alpha = 0.55f) else scheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 8.5.sp,
                color = scheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                fontFamily = ChakraPetchFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (active) accent else scheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CarCompactActionChip(
    title: String,
    @DrawableRes iconRes: Int,
    accent: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(11.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (isActive) accent.copy(alpha = 0.16f) else scheme.surfaceContainerHigh,
        border = BorderStroke(
            width = if (isActive) 1.4.dp else 1.dp,
            color = if (isActive) accent.copy(alpha = 0.78f) else scheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 7.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = if (isActive) accent else scheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = title,
                fontFamily = ChakraPetchFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) accent else scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Isolated OEM Car Cabin Cockpit Panel (ACC / Kontak ON / Starter + Central Lock + Hazard).
 * Strictly separated from :feature:motor.
 */
@Composable
fun CarCabinControlStrip(
    state: CarCockpitState,
    callbacks: CarCockpitCallbacks,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CarStageTile(
                title = "AC Kabin",
                subtitle = if (state.acOn) "Nyala" else "Mati",
                iconRes = R.drawable.ic_car_climate,
                accent = StatusWarning,
                isActive = state.acOn,
                onClick = callbacks.onToggleAcc,
                modifier = Modifier.weight(1f)
            )
            CarStageTile(
                title = "Kontak ON",
                subtitle = if (state.ignitionOn) "Nyala" else "Mati",
                iconRes = R.drawable.ic_car_ignition,
                accent = StatusInfo,
                isActive = state.ignitionOn,
                onClick = callbacks.onToggleKontakOn,
                modifier = Modifier.weight(1f)
            )
            CarStageTile(
                title = if (state.engineStartedInCycle) "Matikan" else "Start Mesin",
                subtitle = when {
                    state.engineStartedInCycle -> "Mesin Hidup"
                    state.ignitionOn -> "Siap"
                    else -> "Mati"
                },
                iconRes = if (state.engineStartedInCycle) R.drawable.ic_hud_power_off else R.drawable.ic_car_start,
                accent = if (state.engineStartedInCycle) StatusDanger else scheme.primary,
                isActive = state.engineStartedInCycle,
                onClick = if (state.engineStartedInCycle) callbacks.onStopEngine else callbacks.onStartEngine,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CarStageTile(
                title = "Kunci Pintu",
                subtitle = if (state.doorsLocked) "Terkunci" else "Terbuka",
                iconRes = R.drawable.ic_car_lock,
                accent = StatusOnline,
                isActive = state.doorsLocked,
                onClick = callbacks.onLockDoors,
                modifier = Modifier.weight(1f)
            )
            CarStageTile(
                title = "Buka Pintu",
                subtitle = if (!state.doorsLocked) "Terbuka" else "Kunci",
                iconRes = R.drawable.ic_car_unlock,
                accent = StatusInfo,
                isActive = !state.doorsLocked,
                onClick = callbacks.onUnlockDoors,
                modifier = Modifier.weight(1f)
            )
            CarStageTile(
                title = "Hazard",
                subtitle = if (state.hazardOn) "Aktif" else "Mati",
                iconRes = R.drawable.ic_car_hazard,
                accent = StatusWarning,
                isActive = state.hazardOn,
                onClick = callbacks.onToggleHazard,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CarStageTile(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accent: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (isActive) accent.copy(alpha = 0.16f) else scheme.surfaceContainerHigh,
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) accent.copy(alpha = 0.78f) else scheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = if (isActive) accent else scheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = title,
                fontFamily = ChakraPetchFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = if (isActive) accent else scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private val PreviewCarState = CarCockpitState(
    isConnected = true,
    isWebSocketConnected = true,
    isBleActive = true,
    staConnected = true,
    rssiDbm = -58,
    ignitionOn = true,
    engineStartedInCycle = false,
    acOn = true,
    doorsLocked = true,
    hazardOn = false,
    lockModeAman = true,
    handbrakeOn = true,
    alarmBrakeOn = true,
    sirenActive = false,
    batteryVolts = 12.8f,
    crankMinVolts = 10.5f,
    tempC = 33.4f
)

private fun noopCarCallbacks() = CarCockpitCallbacks(
    onLockDoors = {},
    onUnlockDoors = {},
    onOpenTrunk = {},
    onToggleAcc = {},
    onToggleKontakOn = {},
    onKontakOff = {},
    onStartEngine = {},
    onStopEngine = {},
    onToggleHazard = {},
    onSirenOn = {},
    onSirenOff = {},
    onToggleModeAman = {},
    onTriggerAux1 = {},
    onTriggerAux2 = {},
    onOpenAuxConfig = {},
    onOpenWarmUp = {},
    onToggleSilence = {},
    onToggleAlarmBrake = {},
    onToggleKeyless = {}
)

@Preview(
    name = "Kokpit Mobil - Mode Gelap (Executive Champagne)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
private fun CarCockpitDarkPreview() {
    WifiMotorTheme(
        darkTheme = true,
        isCarMode = true,
        carTheme = CarCockpitTheme.EXECUTIVE_CHAMPAGNE
    ) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(10.dp)) {
                CarReferenceCockpitSection(
                    carTheme = CarCockpitTheme.EXECUTIVE_CHAMPAGNE,
                    state = PreviewCarState,
                    palette = CarCockpitPalette(
                        isDark = true,
                        neonCyan = Color(0xFF00E5FF),
                        neonAmber = Color(0xFFFFB74D),
                        neonGreen = Color(0xFF10B981),
                        neonRed = Color(0xFFFF3B5C),
                        neonGold = Color(0xFFD4AF37)
                    ),
                    callbacks = noopCarCallbacks()
                )
            }
        }
    }
}

@Preview(
    name = "Kokpit Mobil - Mode Terang (Daylight Crystal)",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true
)
@Composable
private fun CarCockpitLightPreview() {
    WifiMotorTheme(
        darkTheme = false,
        isCarMode = true,
        carTheme = CarCockpitTheme.DAYLIGHT_CRYSTAL
    ) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(10.dp)) {
                CarReferenceCockpitSection(
                    carTheme = CarCockpitTheme.DAYLIGHT_CRYSTAL,
                    state = PreviewCarState.copy(
                        doorsLocked = false,
                        engineStartedInCycle = true,
                        lockModeAman = false
                    ),
                    palette = CarCockpitPalette(
                        isDark = false,
                        neonCyan = Color(0xFF007791),
                        neonAmber = Color(0xFFD97706),
                        neonGreen = Color(0xFF047857),
                        neonRed = Color(0xFFDC2626),
                        neonGold = Color(0xFFB45309)
                    ),
                    callbacks = noopCarCallbacks()
                )
            }
        }
    }
}
