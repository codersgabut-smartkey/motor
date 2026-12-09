package com.sarama.motor.feature.motor

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.core.designsystem.R
import com.sarama.motor.ui.theme.CockpitDensity
import com.sarama.motor.ui.theme.JetBrainsMonoFamily
import com.sarama.motor.ui.theme.MotorCockpitTheme
import com.sarama.motor.ui.theme.StatusDanger
import com.sarama.motor.ui.theme.StatusDangerLight
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusOnlineLight
import com.sarama.motor.ui.theme.StatusWarning
import com.sarama.motor.ui.theme.StatusWarningLight
import com.sarama.motor.ui.theme.WifiMotorTheme
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Kokpit OEM khusus Mode Motor (mendukung firmware ESP32-C3 & Wemos D1 Mini / ESP8266).
 *
 * Pengaman UX Otomotif:
 * - Matikan Mesin saat mesin menyala wajib Tahan (Long Press) agar tidak mati mendadak saat tersenggol.
 * - Starter otomatis meredup & terkunci visual saat Mode Aman aktif.
 * - Hemat Aki dinonaktifkan saat Kontak/Mesin ON agar sinkron dengan proteksi firmware.
 * - Status Offline jelas terlihat dengan kontras visual yang meredup halus.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MotorReferenceCockpitSection(
    @Suppress("UNUSED_PARAMETER") motorTheme: MotorCockpitTheme,
    state: MotorCockpitState,
    @Suppress("UNUSED_PARAMETER") palette: MotorCockpitPalette,
    callbacks: MotorCockpitCallbacks
) {
    val isDark = isCockpitDarkTheme()
    val scheme = MaterialTheme.colorScheme
    val onlineColor = if (isDark) StatusOnline else StatusOnlineLight
    val warningColor = if (isDark) StatusWarning else StatusWarningLight
    val dangerColor = if (isDark) StatusDanger else StatusDangerLight

    var densityName by rememberSaveable(state.initialDensity) { mutableStateOf(state.initialDensity.name) }
    val density = CockpitDensity.entries.firstOrNull { it.name == densityName } ?: CockpitDensity.STANDARD
    val buttonMinHeight = if (density == CockpitDensity.FULL_TACTICAL) 60.dp else 52.dp

    var holdToStopHintVisible by remember { mutableStateOf(false) }
    LaunchedEffect(holdToStopHintVisible) {
        if (holdToStopHintVisible) {
            delay(2500L)
            holdToStopHintVisible = false
        }
    }

    val controlsAlpha = if (state.isConnected) 1f else 0.68f

    val statusText = when {
        !state.isConnected -> "Offline • Sambungkan BLE / Hotspot"
        state.engineStartedInCycle -> "Mesin Menyala"
        state.ignitionOn -> "Kontak ON • Siap Starter"
        state.lockModeAman -> "Terkunci • Mode Aman"
        else -> "Siaga • Mode Normal"
    }
    val statusColor = when {
        !state.isConnected -> dangerColor
        state.engineStartedInCycle -> onlineColor
        state.ignitionOn -> scheme.primary
        state.lockModeAman -> warningColor
        else -> scheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. STATUS BAR MOTOR + AUTO-DETEKSI MODUL + PEMILIH KEPADATAN TOMBOL
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = scheme.surfaceContainerLow,
            border = BorderStroke(
                width = 1.dp,
                color = if (!state.isConnected) {
                    dangerColor.copy(alpha = 0.45f)
                } else {
                    scheme.outlineVariant.copy(alpha = 0.7f)
                }
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (!state.isConnected) dangerColor else scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (state.isEsp32Motor) scheme.primaryContainer else scheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = when {
                                state.isEsp32Motor && state.bleActive -> "ESP32-C3 • BLE"
                                state.isEsp32Motor -> "ESP32-C3 • WiFi"
                                else -> "Wemos • WiFi"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isEsp32Motor) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Fitur Pintar ESP32-C3 (battV, crankMinV, tempC, battLow, battHigh) otomatis muncul
                // hanya saat modul ESP32-C3 Motor terdeteksi (bersih/tersembunyi pada Wemos D1 Mini).
                if (state.isEsp32Motor && density != CockpitDensity.ESSENTIAL) {
                    MotorTelemetryStrip(
                        state = state,
                        onlineColor = onlineColor,
                        warningColor = warningColor,
                        dangerColor = dangerColor,
                        onOpenBatteryHistory = callbacks.onOpenBatteryHistory
                    )
                }

                // Pemilih Kepadatan Kokpit Motor
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val densityItems = listOf(
                        CockpitDensity.ESSENTIAL to "Ringkas",
                        CockpitDensity.STANDARD to "Standar",
                        CockpitDensity.FULL_TACTICAL to "Lengkap"
                    )
                    densityItems.forEach { (item, shortLabel) ->
                        FilterChip(
                            selected = density == item,
                            onClick = { densityName = item.name },
                            label = {
                                Text(
                                    text = shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. KONTROL UTAMA: KONTAK (ON/OFF), STARTER, & MATIKAN MESIN (TAHAN)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = scheme.surfaceContainer,
            border = BorderStroke(
                width = 1.dp,
                color = if (state.engineStartedInCycle) {
                    dangerColor.copy(alpha = 0.45f)
                } else if (state.ignitionOn) {
                    scheme.primary.copy(alpha = 0.50f)
                } else {
                    scheme.outlineVariant.copy(alpha = 0.7f)
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .alpha(controlsAlpha)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val engineRunning = state.engineStartedInCycle
                    val kontakActive = state.ignitionOn || engineRunning
                    val leftBg by animateColorAsState(
                        targetValue = if (kontakActive) scheme.primaryContainer else scheme.surfaceContainerHigh,
                        animationSpec = tween(200),
                        label = "motor_left_primary_bg"
                    )
                    val leftFg = if (kontakActive) scheme.onPrimaryContainer else scheme.onSurface

                    // Kiri: Kontak (ON/OFF) saat mesin mati; Starter Ulang saat mesin menyala
                    Surface(
                        onClick = {
                            if (engineRunning) {
                                callbacks.onDirectStart()
                            } else {
                                callbacks.onToggleIgnition()
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = leftBg,
                        border = BorderStroke(
                            width = if (kontakActive) 1.5.dp else 1.dp,
                            color = if (kontakActive) scheme.primary else scheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(0.40f)
                            .heightIn(min = 78.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = if (engineRunning) R.drawable.ic_motor_start else R.drawable.ic_motor_ignition
                                ),
                                contentDescription = if (engineRunning) "Starter" else "Kontak",
                                tint = if (kontakActive) scheme.primary else scheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = when {
                                    engineRunning -> "Starter"
                                    state.ignitionOn -> "Kontak ON"
                                    else -> "Kontak OFF"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = leftFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    engineRunning -> "Starter ulang"
                                    state.ignitionOn -> "Ketuk: OFF"
                                    else -> "Ketuk: ON"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = leftFg.copy(alpha = 0.78f),
                                maxLines = 1
                            )
                        }
                    }

                    // Kanan: Starter (meredup saat Mode Aman) ↔ Matikan Mesin (wajib Tahan / Long Press)
                    val starterLocked = !engineRunning && state.lockModeAman
                    val engineBg by animateColorAsState(
                        targetValue = when {
                            engineRunning -> scheme.error
                            starterLocked -> scheme.surfaceContainerHighest
                            else -> scheme.primary
                        },
                        animationSpec = tween(200),
                        label = "motor_engine_bg"
                    )
                    val engineFg = when {
                        engineRunning -> scheme.onError
                        starterLocked -> scheme.onSurfaceVariant
                        else -> scheme.onPrimary
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = engineBg,
                        border = if (starterLocked) {
                            BorderStroke(1.dp, warningColor.copy(alpha = 0.55f))
                        } else {
                            null
                        },
                        modifier = Modifier
                            .weight(0.60f)
                            .heightIn(min = 78.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .combinedClickable(
                                onClick = {
                                    if (engineRunning) {
                                        holdToStopHintVisible = true
                                    } else {
                                        callbacks.onDirectStart()
                                    }
                                },
                                onLongClick = if (engineRunning) {
                                    {
                                        holdToStopHintVisible = false
                                        callbacks.onIgnitionOff()
                                    }
                                } else {
                                    null
                                }
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = when {
                                        engineRunning -> R.drawable.ic_hud_power_off
                                        starterLocked -> R.drawable.ic_motor_antitheft
                                        else -> R.drawable.ic_motor_start
                                    }
                                ),
                                contentDescription = if (engineRunning) "Matikan Mesin" else "Starter",
                                tint = if (starterLocked) warningColor else engineFg,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(verticalArrangement = Arrangement.Center) {
                                Text(
                                    text = if (engineRunning) "Matikan Mesin" else "Starter",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = engineFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when {
                                        engineRunning -> "Tahan untuk matikan"
                                        starterLocked -> "Terkunci • Mode Aman"
                                        else -> "Nyalakan mesin"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (starterLocked) warningColor else engineFg.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = holdToStopHintVisible && state.engineStartedInCycle) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = scheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Pengaman aktif: Tahan tombol Matikan Mesin 1 detik untuk mematikan motor.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // 3. TOMBOL UTAMA & AKSES CEPAT: MODE AMAN, MODE NORMAL, BUKA JOK, CARI MOTOR
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(controlsAlpha),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MotorActionTile(
                    label = "Mode Aman",
                    subtitle = if (state.lockModeAman) "Aktif" else "Kunci & Alarm",
                    iconRes = R.drawable.ic_motor_antitheft,
                    active = state.lockModeAman,
                    activeAccent = warningColor,
                    minHeight = buttonMinHeight,
                    onClick = callbacks.onModeAman,
                    modifier = Modifier.weight(1f)
                )
                MotorActionTile(
                    label = "Mode Normal",
                    subtitle = if (!state.lockModeAman) "Aktif" else "Siap Pakai",
                    iconRes = R.drawable.ic_motor_ignition,
                    active = !state.lockModeAman,
                    activeAccent = onlineColor,
                    minHeight = buttonMinHeight,
                    onClick = callbacks.onModeNormal,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MotorActionTile(
                    label = "Buka Jok",
                    subtitle = if (state.hasSeatActuator) "Aktuator Jok" else "Perintah Jok",
                    iconRes = R.drawable.ic_motor_seat_open,
                    active = false,
                    activeAccent = scheme.primary,
                    minHeight = buttonMinHeight,
                    onClick = callbacks.onOpenSeat,
                    modifier = Modifier.weight(1f)
                )
                MotorActionTile(
                    label = "Cari Motor",
                    subtitle = "Bunyi & Sein",
                    iconRes = R.drawable.ic_motor_radar,
                    active = false,
                    activeAccent = scheme.primary,
                    minHeight = buttonMinHeight,
                    onClick = callbacks.onFindMotor,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. PANEL FITUR TAMBAHAN (MUNCUL PADA MODE STANDAR & LENGKAP)
        if (density != CockpitDensity.ESSENTIAL) {
            val powerSaveAllowed = !state.ignitionOn && !state.engineStartedInCycle
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = scheme.surfaceContainerLow,
                border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(controlsAlpha)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "FITUR TAMBAHAN MOTOR",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.8.sp),
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurfaceVariant
                    )
                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.45f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MotorFeatureToggleTile(
                            label = "Mode Senyap",
                            statusText = if (state.silenceModeOn) "Aktif" else "Nonaktif",
                            iconRes = R.drawable.ic_motor_notif,
                            checked = state.silenceModeOn,
                            accent = scheme.primary,
                            minHeight = buttonMinHeight,
                            onClick = callbacks.onToggleSilence,
                            modifier = Modifier.weight(1f)
                        )
                        MotorFeatureToggleTile(
                            label = "Sensor Getar",
                            statusText = if (state.vibrationSensorOn) "Aktif" else "Nonaktif",
                            iconRes = R.drawable.ic_motor_shake,
                            checked = state.vibrationSensorOn,
                            accent = warningColor,
                            minHeight = buttonMinHeight,
                            onClick = callbacks.onToggleVibration,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MotorFeatureToggleTile(
                            label = "Auto-Start",
                            statusText = if (state.keylessAutoStartOn) "Aktif" else "Nonaktif",
                            iconRes = R.drawable.ic_motor_radar,
                            checked = state.keylessAutoStartOn,
                            accent = onlineColor,
                            minHeight = buttonMinHeight,
                            onClick = callbacks.onToggleKeyless,
                            modifier = Modifier.weight(1f)
                        )
                        MotorFeatureToggleTile(
                            label = "Hemat Aki",
                            statusText = if (powerSaveAllowed) "Tidurkan Modul" else "Matikan mesin dulu",
                            iconRes = R.drawable.ic_btn_battery_saver,
                            checked = false,
                            accent = dangerColor,
                            enabled = powerSaveAllowed,
                            minHeight = buttonMinHeight,
                            onClick = callbacks.onRequestPowerSave,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Mode Lengkap (Taktis): tambah Pemanasan & Mode Stang
                    if (density == CockpitDensity.FULL_TACTICAL) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MotorFeatureToggleTile(
                                label = "Pemanasan",
                                statusText = if (state.warmUpRunning) {
                                    "${state.warmUpRemainingSeconds} dtk"
                                } else {
                                    "Timer Mesin"
                                },
                                iconRes = R.drawable.ic_cockpit_warmup,
                                checked = state.warmUpRunning,
                                accent = warningColor,
                                minHeight = buttonMinHeight,
                                onClick = callbacks.onOpenWarmUp,
                                modifier = Modifier.weight(1f)
                            )
                            MotorFeatureToggleTile(
                                label = "Mode Stang",
                                statusText = "Tombol Besar",
                                iconRes = R.drawable.ic_motor_glove,
                                checked = false,
                                accent = scheme.primary,
                                minHeight = buttonMinHeight,
                                onClick = callbacks.onToggleGloveMode,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MotorTelemetryStrip(
    state: MotorCockpitState,
    onlineColor: Color,
    warningColor: Color,
    dangerColor: Color,
    onOpenBatteryHistory: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val hasAnyEsp32Metric = state.battV != null || state.crankMinV != null || state.tempC != null ||
        state.battLow || state.battHigh

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (state.battV != null) {
            val battColor = when {
                state.battLow -> dangerColor
                state.battHigh -> warningColor
                else -> onlineColor
            }
            TelemetryPill(
                text = String.format(Locale.US, "Aki %.1fV", state.battV),
                accent = battColor,
                onClick = onOpenBatteryHistory
            )
        }
        if (state.crankMinV != null) {
            val crankColor = if (state.crankMinV < 9.6f) warningColor else scheme.primary
            TelemetryPill(
                text = String.format(Locale.US, "Crank %.1fV", state.crankMinV),
                accent = crankColor,
                onClick = onOpenBatteryHistory
            )
        }
        if (state.tempC != null) {
            val tempColor = if (state.tempC >= 70f) dangerColor else scheme.onSurfaceVariant
            TelemetryPill(
                text = String.format(Locale.US, "%.1f°C", state.tempC),
                accent = tempColor,
                onClick = null
            )
        }
        if (state.battLow) {
            TelemetryPill(
                text = "Aki Lemah",
                accent = dangerColor,
                onClick = onOpenBatteryHistory
            )
        }
        if (state.battHigh) {
            TelemetryPill(
                text = "Overcharge",
                accent = warningColor,
                onClick = onOpenBatteryHistory
            )
        }
        if (!hasAnyEsp32Metric) {
            TelemetryPill(
                text = if (state.isConnected) "ESP32-C3 Siap" else "Menunggu Modul",
                accent = if (state.isConnected) onlineColor else scheme.onSurfaceVariant,
                onClick = null
            )
        }
    }
}

@Composable
private fun TelemetryPill(
    text: String,
    accent: Color,
    onClick: (() -> Unit)?
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(10.dp)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = accent.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = accent,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    } else {
        Surface(
            shape = shape,
            color = scheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                color = accent,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun MotorActionTile(
    label: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    active: Boolean,
    activeAccent: Color,
    minHeight: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val bgColor = if (active) activeAccent.copy(alpha = 0.16f) else scheme.surfaceContainerLow
    val borderColor = if (active) activeAccent else scheme.outlineVariant.copy(alpha = 0.7f)
    val iconTint = if (active) activeAccent else scheme.primary

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (active) 1.5.dp else 1.dp, borderColor),
        modifier = modifier.heightIn(min = minHeight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) activeAccent else scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MotorFeatureToggleTile(
    label: String,
    statusText: String,
    @DrawableRes iconRes: Int,
    checked: Boolean,
    accent: Color,
    minHeight: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = if (checked && enabled) accent.copy(alpha = 0.14f) else scheme.surfaceContainerHigh,
        border = BorderStroke(
            width = if (checked && enabled) 1.25.dp else 1.dp,
            color = if (checked && enabled) accent.copy(alpha = 0.75f) else scheme.outlineVariant.copy(alpha = 0.6f)
        ),
        modifier = modifier
            .heightIn(min = minHeight)
            .alpha(if (enabled) 1f else 0.52f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = if (checked && enabled) accent else scheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (checked && enabled) accent else scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private val PreviewMotorState = MotorCockpitState(
    isConnected = true,
    isEsp32Motor = true,
    hasSeatActuator = true,
    ignitionOn = true,
    engineStartedInCycle = false,
    lockModeAman = false,
    keylessAutoStartOn = true,
    vibrationSensorOn = true,
    silenceModeOn = false,
    battV = 12.6f,
    crankMinV = 10.5f,
    tempC = 34.2f,
    battLow = false,
    battHigh = false,
    bleActive = true,
    initialDensity = CockpitDensity.STANDARD
)

private val PreviewMotorCallbacks = MotorCockpitCallbacks(
    onModeAman = {},
    onModeNormal = {},
    onToggleIgnition = {},
    onDirectStart = {},
    onIgnitionOff = {},
    onFindMotor = {},
    onOpenSeat = {},
    onToggleGloveMode = {},
    onOpenWarmUp = {},
    onToggleVibration = {},
    onToggleSilence = {},
    onToggleKeyless = {},
    onRequestPowerSave = {},
    onOpenBatteryHistory = {}
)

@Preview(
    name = "Motor Cockpit - Mode Gelap (ESP32-C3)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
private fun MotorCockpitDarkPreview() {
    WifiMotorTheme(darkTheme = true, isCarMode = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(12.dp)) {
                MotorReferenceCockpitSection(
                    motorTheme = MotorCockpitTheme.DEFAULT,
                    state = PreviewMotorState,
                    palette = MotorCockpitPalette(
                        isDark = true,
                        neonCyan = MaterialTheme.colorScheme.primary,
                        neonAmber = MaterialTheme.colorScheme.secondary,
                        neonGreen = MaterialTheme.colorScheme.tertiary,
                        neonRed = MaterialTheme.colorScheme.error,
                        neonGold = MaterialTheme.colorScheme.secondary
                    ),
                    callbacks = PreviewMotorCallbacks
                )
            }
        }
    }
}

@Preview(
    name = "Motor Cockpit - Mode Terang (ESP32-C3)",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true
)
@Composable
private fun MotorCockpitLightPreview() {
    WifiMotorTheme(darkTheme = false, isCarMode = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(12.dp)) {
                MotorReferenceCockpitSection(
                    motorTheme = MotorCockpitTheme.DEFAULT,
                    state = PreviewMotorState.copy(engineStartedInCycle = true),
                    palette = MotorCockpitPalette(
                        isDark = false,
                        neonCyan = MaterialTheme.colorScheme.primary,
                        neonAmber = MaterialTheme.colorScheme.secondary,
                        neonGreen = MaterialTheme.colorScheme.tertiary,
                        neonRed = MaterialTheme.colorScheme.error,
                        neonGold = MaterialTheme.colorScheme.secondary
                    ),
                    callbacks = PreviewMotorCallbacks
                )
            }
        }
    }
}
