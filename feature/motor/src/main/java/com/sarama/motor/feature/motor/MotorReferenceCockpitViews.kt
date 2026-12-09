package com.sarama.motor.feature.motor

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.core.designsystem.R
import com.sarama.motor.ui.icons.BikoraActionIcons
import com.sarama.motor.ui.icons.BikoraDialIcons
import com.sarama.motor.ui.icons.BikoraModeIcons
import com.sarama.motor.ui.icons.BikoraProTelemetryIcons
import com.sarama.motor.ui.icons.BikoraQuickIcons
import com.sarama.motor.ui.theme.JetBrainsMonoFamily
import com.sarama.motor.ui.theme.MotorCockpitTheme
import com.sarama.motor.ui.theme.WifiMotorTheme
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

// ============================================================================
// CUSTOM SHAPES MATCHING REFERENCE COCKPIT (CHAMFERED BEVEL & CURVED WINGS)
// ============================================================================

private fun chamferedBevelShape(cutPx: Float = 26f): GenericShape = GenericShape { size, _ ->
    val c = cutPx.coerceAtMost(minOf(size.width, size.height) * 0.28f)
    moveTo(c, 0f)
    lineTo(size.width - c, 0f)
    lineTo(size.width, c)
    lineTo(size.width, size.height - c)
    lineTo(size.width - c, size.height)
    lineTo(c, size.height)
    lineTo(0f, size.height - c)
    lineTo(0f, c)
    close()
}

private fun leftCurvedWingShape(): GenericShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.14f, h * 0.04f)
    lineTo(w * 0.96f, h * 0.16f)
    quadraticTo(w * 0.72f, h * 0.50f, w * 0.96f, h * 0.84f)
    lineTo(w * 0.14f, h * 0.96f)
    quadraticTo(0f, h * 0.50f, w * 0.14f, h * 0.04f)
    close()
}

private fun rightCurvedWingShape(): GenericShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.04f, h * 0.16f)
    lineTo(w * 0.86f, h * 0.04f)
    quadraticTo(w, h * 0.50f, w * 0.86f, h * 0.96f)
    lineTo(w * 0.04f, h * 0.84f)
    quadraticTo(w * 0.28f, h * 0.50f, w * 0.04f, h * 0.16f)
    close()
}

private val BevelButtonShape = chamferedBevelShape(24f)
private val LeftWingShape = leftCurvedWingShape()
private val RightWingShape = rightCurvedWingShape()

/**
 * Kokpit Cyber-Dial Khusus Mode Motor (Profil "Bikora" & "Bikora Pro").
 *
 * Seluruh ikon memakai 5 modul vektor outline terpisah dari BikoraIconModules:
 * - BikoraDialIcons, BikoraModeIcons, BikoraActionIcons, BikoraQuickIcons, BikoraProTelemetryIcons.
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

    val shellTop = if (isDark) Color(0xFF0A1424) else Color(0xFFF1F6FB)
    val shellBottom = if (isDark) Color(0xFF060B14) else Color(0xFFE3ECF5)
    val cyanGlow = if (isDark) Color(0xFF00E5FF) else Color(0xFF007791)
    val amberGlow = if (isDark) Color(0xFFFF9800) else Color(0xFFD97706)
    val crimsonGlow = if (isDark) Color(0xFFFF3B5C) else Color(0xFFDC2626)
    val emeraldGlow = if (isDark) Color(0xFF10B981) else Color(0xFF047857)
    val cardBg = if (isDark) Color(0xFF101B2C) else Color(0xFFFFFFFF)
    val cardBorder = if (isDark) Color(0xFF28415C) else Color(0xFFBDD0E2)
    val inkPrimary = if (isDark) Color(0xFFF0F6FC) else Color(0xFF0B1626)
    val inkMuted = if (isDark) Color(0xFF8FA8C2) else Color(0xFF4A627A)

    var holdToStopHintVisible by remember { mutableStateOf(false) }
    LaunchedEffect(holdToStopHintVisible) {
        if (holdToStopHintVisible) {
            delay(2500L)
            holdToStopHintVisible = false
        }
    }

    val controlsAlpha = if (state.isConnected) 1f else 0.72f
    val shellShape = RoundedCornerShape(24.dp)

    Surface(
        shape = shellShape,
        color = shellTop,
        border = BorderStroke(1.dp, cyanGlow.copy(alpha = if (isDark) 0.28f else 0.25f)),
        shadowElevation = if (isDark) 10.dp else 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(shellTop, shellBottom)))
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ================================================================
            // 1. PANGGUNG MOTOR + RADAR CYAN + BADGE TELEMETRI (BIKORA PRO)
            // ================================================================
            MotorCyberHeroStage(
                state = state,
                isDark = isDark,
                cyanGlow = cyanGlow,
                amberGlow = amberGlow,
                crimsonGlow = crimsonGlow,
                emeraldGlow = emeraldGlow,
                cardBg = cardBg,
                cardBorder = cardBorder,
                inkPrimary = inkPrimary,
                inkMuted = inkMuted,
                onOpenBatteryHistory = callbacks.onOpenBatteryHistory
            )

            // ================================================================
            // 2. DIAL KROM TENGAH + 2 SAYAP MELENGKUNG (MODE AMAN / NORMAL)
            // ================================================================
            MotorChromeDialWingConsole(
                state = state,
                isDark = isDark,
                cyanGlow = cyanGlow,
                amberGlow = amberGlow,
                crimsonGlow = crimsonGlow,
                inkPrimary = inkPrimary,
                controlsAlpha = controlsAlpha,
                onModeAman = callbacks.onModeAman,
                onModeNormal = callbacks.onModeNormal,
                onDialClick = {
                    when {
                        state.engineStartedInCycle -> holdToStopHintVisible = true
                        state.ignitionOn -> callbacks.onDirectStart()
                        else -> callbacks.onToggleIgnition()
                    }
                },
                onDialLongClick = {
                    when {
                        state.engineStartedInCycle -> {
                            holdToStopHintVisible = false
                            callbacks.onIgnitionOff()
                        }
                        state.ignitionOn -> callbacks.onIgnitionOff()
                        else -> callbacks.onDirectStart()
                    }
                }
            )

            AnimatedVisibility(visible = holdToStopHintVisible && state.engineStartedInCycle) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = crimsonGlow.copy(alpha = if (isDark) 0.22f else 0.14f),
                    border = BorderStroke(1.dp, crimsonGlow.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Pengaman aktif: Tahan dial tengah 1 detik untuk mematikan mesin.",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) Color(0xFFFFD6DC) else crimsonGlow,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // ================================================================
            // 3. GRID 2x2 TOMBOL CHAMFERED BEVEL (MODUL AKSI)
            // ================================================================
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
                    CyberBevelActionButton(
                        title = "CARI MOTOR",
                        subtitle = "Bunyi & Sein",
                        iconRes = BikoraActionIcons.FindBike,
                        active = false,
                        accentColor = cyanGlow,
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        inkPrimary = inkPrimary,
                        inkMuted = inkMuted,
                        onClick = callbacks.onFindMotor,
                        modifier = Modifier.weight(1f)
                    )
                    CyberBevelActionButton(
                        title = "BUKA JOK",
                        subtitle = if (state.hasSeatActuator) "Aktuator Jok" else "Perintah Jok",
                        iconRes = BikoraActionIcons.Seat,
                        active = false,
                        accentColor = cyanGlow,
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        inkPrimary = inkPrimary,
                        inkMuted = inkMuted,
                        onClick = callbacks.onOpenSeat,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CyberBevelActionButton(
                        title = "SENSOR GETAR",
                        subtitle = if (state.vibrationSensorOn) "AKTIF" else "NONAKTIF",
                        iconRes = BikoraActionIcons.Shock,
                        active = state.vibrationSensorOn,
                        accentColor = amberGlow,
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        inkPrimary = inkPrimary,
                        inkMuted = inkMuted,
                        onClick = callbacks.onToggleVibration,
                        modifier = Modifier.weight(1f)
                    )
                    CyberBevelActionButton(
                        title = "MODE SENYAP",
                        subtitle = if (state.silenceModeOn) "AKTIF" else "SUARA ON",
                        iconRes = BikoraActionIcons.Silent,
                        active = state.silenceModeOn,
                        accentColor = crimsonGlow,
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        inkPrimary = inkPrimary,
                        inkMuted = inkMuted,
                        onClick = callbacks.onToggleSilence,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ================================================================
            // 4. BARIS BAWAH: AUTO-START & HEMAT AKI (NONAKTIF SAAT MESIN ON)
            // ================================================================
            val autoStartEditable = !state.engineStartedInCycle
            val powerSaveAllowed = !state.ignitionOn && !state.engineStartedInCycle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(controlsAlpha),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Kiri: Auto-Start (nonaktif saat mesin ON)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    border = BorderStroke(
                        1.dp,
                        if (state.keylessAutoStartOn && autoStartEditable) cyanGlow.copy(alpha = 0.65f) else cardBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .alpha(if (autoStartEditable) 1f else 0.55f)
                        .clickable(enabled = autoStartEditable) { callbacks.onToggleKeyless() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = BikoraActionIcons.AutoStart),
                            contentDescription = "Auto-Start",
                            tint = if (state.keylessAutoStartOn && autoStartEditable) cyanGlow else inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AUTO-START",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    !autoStartEditable -> "Mesin ON"
                                    state.keylessAutoStartOn -> "(AKTIF)"
                                    else -> "(NONAKTIF)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.keylessAutoStartOn && autoStartEditable) cyanGlow else inkMuted,
                                maxLines = 1
                            )
                        }
                        Switch(
                            checked = state.keylessAutoStartOn,
                            enabled = autoStartEditable,
                            onCheckedChange = { callbacks.onToggleKeyless() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = cyanGlow,
                                uncheckedThumbColor = inkMuted,
                                uncheckedTrackColor = cardBorder.copy(alpha = 0.5f)
                            )
                        )
                    }
                }

                // Kanan: Hemat Aki (nonaktif saat kontak/mesin ON)
                Surface(
                    onClick = callbacks.onRequestPowerSave,
                    enabled = powerSaveAllowed,
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    border = BorderStroke(
                        1.dp,
                        if (powerSaveAllowed) cardBorder else cardBorder.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .alpha(if (powerSaveAllowed) 1f else 0.55f)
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
                                text = "HEMAT AKI",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (powerSaveAllowed) "Tidurkan Modul" else "Matikan mesin dulu",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (powerSaveAllowed) inkMuted else amberGlow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            painter = painterResource(id = BikoraActionIcons.BatterySaver),
                            contentDescription = "Hemat Aki",
                            tint = if (powerSaveAllowed) crimsonGlow else inkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // ================================================================
            // 5. MODUL AKSES CEPAT: PEMANASAN & MODE STANG
            // ================================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(controlsAlpha),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SlimGlassPillButton(
                    label = if (state.warmUpRunning) "PEMANASAN • ${state.warmUpRemainingSeconds}d" else "PEMANASAN",
                    iconRes = BikoraQuickIcons.WarmUp,
                    accent = amberGlow,
                    active = state.warmUpRunning,
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    inkPrimary = inkPrimary,
                    onClick = callbacks.onOpenWarmUp,
                    modifier = Modifier.weight(1f)
                )
                SlimGlassPillButton(
                    label = "MODE STANG",
                    iconRes = BikoraQuickIcons.Handlebar,
                    accent = cyanGlow,
                    active = false,
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    inkPrimary = inkPrimary,
                    onClick = callbacks.onToggleGloveMode,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ============================================================================
// SUB-COMPONENT 1: HERO MOTOR STAGE + RADAR CYAN + TELEMETRI BIKORA PRO
// ============================================================================
@Composable
private fun MotorCyberHeroStage(
    state: MotorCockpitState,
    isDark: Boolean,
    cyanGlow: Color,
    amberGlow: Color,
    crimsonGlow: Color,
    emeraldGlow: Color,
    cardBg: Color,
    cardBorder: Color,
    inkPrimary: Color,
    inkMuted: Color,
    onOpenBatteryHistory: () -> Unit
) {
    val statusHeadline = when {
        !state.isConnected -> "Offline"
        state.engineStartedInCycle -> "Mesin Menyala"
        state.ignitionOn -> "Kontak ON • Siap"
        state.lockModeAman -> "Terkunci & Aman"
        else -> "Siaga • Normal"
    }
    val statusAccent = when {
        !state.isConnected -> crimsonGlow
        state.engineStartedInCycle -> emeraldGlow
        state.ignitionOn -> cyanGlow
        state.lockModeAman -> amberGlow
        else -> emeraldGlow
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(198.dp)
            .clip(RoundedCornerShape(18.dp))
    ) {
        // Radar Glow Rings & Side HUD Arcs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val baseCy = h * 0.80f

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        cyanGlow.copy(alpha = if (isDark) 0.32f else 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(cx, baseCy),
                    radius = w * 0.42f
                ),
                topLeft = Offset(cx - w * 0.42f, baseCy - h * 0.16f),
                size = Size(w * 0.84f, h * 0.32f)
            )

            val ringRadii = listOf(0.36f to 0.10f, 0.28f to 0.075f, 0.20f to 0.052f)
            ringRadii.forEachIndexed { idx, (rxFrac, ryFrac) ->
                val rx = w * rxFrac
                val ry = h * ryFrac
                drawOval(
                    color = cyanGlow.copy(alpha = (0.55f - idx * 0.14f).coerceAtLeast(0.18f)),
                    topLeft = Offset(cx - rx, baseCy - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = if (idx == 0) 1.6.dp.toPx() else 1.dp.toPx())
                )
            }

            val arcSize = Size(w * 0.66f, h * 0.72f)
            val arcTopLeft = Offset(cx - arcSize.width / 2f, h * 0.16f)
            drawArc(
                color = cyanGlow.copy(alpha = if (isDark) 0.42f else 0.30f),
                startAngle = 152f,
                sweepAngle = 56f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = cyanGlow.copy(alpha = if (isDark) 0.42f else 0.30f),
                startAngle = -28f,
                sweepAngle = 56f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Ilustrasi Motor Lokal
        Image(
            painter = painterResource(
                id = if (isDark) R.drawable.hero_motor_dark else R.drawable.hero_motor_pearl
            ),
            contentDescription = "Motor",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 18.dp, bottom = 10.dp)
                .height(148.dp)
                .fillMaxWidth(0.76f)
        )

        // Kiri Atas: Badge Telemetri Khusus Profil Bikora Pro (bersih di Bikora)
        if (state.isBikoraPro) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (state.battV != null) {
                    val isAlert = state.battLow || state.battHigh
                    val battColor = when {
                        state.battLow -> crimsonGlow
                        state.battHigh -> amberGlow
                        else -> cyanGlow
                    }
                    HeroTelemetryBadge(
                        text = String.format(Locale.US, "Aki: %.1fV", state.battV),
                        iconRes = if (isAlert) BikoraProTelemetryIcons.VoltAlert else BikoraProTelemetryIcons.Battery,
                        accent = battColor,
                        cardBg = cardBg,
                        inkPrimary = inkPrimary,
                        onClick = onOpenBatteryHistory
                    )
                }
                when {
                    state.battLow -> HeroTelemetryBadge(
                        text = "Aki Lemah",
                        iconRes = BikoraProTelemetryIcons.VoltAlert,
                        accent = crimsonGlow,
                        cardBg = cardBg,
                        inkPrimary = inkPrimary,
                        onClick = onOpenBatteryHistory
                    )
                    state.battHigh -> HeroTelemetryBadge(
                        text = "Overcharge",
                        iconRes = BikoraProTelemetryIcons.VoltAlert,
                        accent = amberGlow,
                        cardBg = cardBg,
                        inkPrimary = inkPrimary,
                        onClick = onOpenBatteryHistory
                    )
                    state.tempC != null -> HeroTelemetryBadge(
                        text = String.format(Locale.US, "%.1f°C", state.tempC),
                        iconRes = BikoraProTelemetryIcons.Temp,
                        accent = emeraldGlow,
                        cardBg = cardBg,
                        inkPrimary = inkPrimary,
                        onClick = null
                    )
                    state.crankMinV != null -> HeroTelemetryBadge(
                        text = String.format(Locale.US, "Crank: %.1fV", state.crankMinV),
                        iconRes = BikoraProTelemetryIcons.Crank,
                        accent = cyanGlow,
                        cardBg = cardBg,
                        inkPrimary = inkPrimary,
                        onClick = onOpenBatteryHistory
                    )
                }
                if (state.crankMinV != null && state.tempC != null && !state.battLow && !state.battHigh) {
                    HeroTelemetryBadge(
                        text = String.format(Locale.US, "Crank: %.1fV", state.crankMinV),
                        iconRes = BikoraProTelemetryIcons.Crank,
                        accent = cyanGlow,
                        cardBg = cardBg,
                        inkPrimary = inkPrimary,
                        onClick = onOpenBatteryHistory
                    )
                }
            }
        }

        // Kanan Atas: Status Card + Identitas Profil (Bikora Pro / Bikora)
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = cardBg.copy(alpha = if (isDark) 0.84f else 0.92f),
                border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Status:",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = inkMuted
                    )
                    Text(
                        text = statusHeadline,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusAccent,
                        maxLines = 1
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (state.isBikoraPro) cyanGlow.copy(alpha = 0.18f) else cardBg.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, if (state.isBikoraPro) cyanGlow.copy(alpha = 0.5f) else cardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (state.isBikoraPro && state.bleActive) {
                        Icon(
                            painter = painterResource(id = BikoraProTelemetryIcons.Ble),
                            contentDescription = "BLE",
                            tint = cyanGlow,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Text(
                        text = when {
                            state.isBikoraPro && state.bleActive -> "Bikora Pro • BLE"
                            state.isBikoraPro -> "Bikora Pro"
                            else -> "Bikora"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isBikoraPro) cyanGlow else inkMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroTelemetryBadge(
    text: String,
    @DrawableRes iconRes: Int,
    accent: Color,
    cardBg: Color,
    inkPrimary: Color,
    onClick: (() -> Unit)?
) {
    val mod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = cardBg.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.48f)),
        modifier = mod
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = text,
                tint = accent,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = inkPrimary,
                maxLines = 1
            )
        }
    }
}

// ============================================================================
// SUB-COMPONENT 2: CHROME METALLIC DIAL + CARBON WINGS (MODE AMAN / NORMAL)
// ============================================================================
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MotorChromeDialWingConsole(
    state: MotorCockpitState,
    isDark: Boolean,
    cyanGlow: Color,
    amberGlow: Color,
    crimsonGlow: Color,
    inkPrimary: Color,
    controlsAlpha: Float,
    onModeAman: () -> Unit,
    onModeNormal: () -> Unit,
    onDialClick: () -> Unit,
    onDialLongClick: () -> Unit
) {
    val engineRunning = state.engineStartedInCycle
    val starterLocked = !engineRunning && state.lockModeAman

    val dialAccent by animateColorAsState(
        targetValue = when {
            engineRunning -> crimsonGlow
            starterLocked -> amberGlow.copy(alpha = 0.65f)
            state.ignitionOn -> cyanGlow
            else -> amberGlow
        },
        animationSpec = tween(220),
        label = "chrome_dial_accent"
    )

    val dialTitle = when {
        engineRunning -> "MATIKAN\nMESIN"
        state.ignitionOn -> "STARTER"
        else -> "KONTAK"
    }
    val dialSub = when {
        engineRunning -> "Tahan 1 dtk"
        starterLocked -> "Mode Aman"
        state.ignitionOn -> "Ketuk: Start"
        else -> "Ketuk • Tahan"
    }
    val dialIconRes = when {
        engineRunning -> BikoraDialIcons.EngineStop
        state.ignitionOn -> BikoraDialIcons.Starter
        else -> BikoraDialIcons.Contact
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(178.dp)
            .alpha(controlsAlpha),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clip(RoundedCornerShape(18.dp))
        ) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF141E2D), Color(0xFF0A101A), Color(0xFF131D2B))
                    } else {
                        listOf(Color(0xFFD8E4F0), Color(0xFFE7EFF7), Color(0xFFD8E4F0))
                    }
                )
            )
            val stripeColor = if (isDark) Color.White.copy(alpha = 0.045f) else Color.Black.copy(alpha = 0.04f)
            val step = 12.dp.toPx()
            var x = -h
            while (x < w + h) {
                drawLine(
                    color = stripeColor,
                    start = Offset(x, 0f),
                    end = Offset(x + h, h),
                    strokeWidth = 2.dp.toPx()
                )
                x += step
            }
            val trimColor = if (isDark) Color(0xFF8AA2BA).copy(alpha = 0.55f) else Color(0xFF6B85A0).copy(alpha = 0.55f)
            val topArc = Path().apply {
                moveTo(0f, 4.dp.toPx())
                quadraticTo(w * 0.5f, 22.dp.toPx(), w, 4.dp.toPx())
            }
            val botArc = Path().apply {
                moveTo(0f, h - 4.dp.toPx())
                quadraticTo(w * 0.5f, h - 22.dp.toPx(), w, h - 4.dp.toPx())
            }
            drawPath(topArc, trimColor, style = Stroke(width = 2.dp.toPx()))
            drawPath(botArc, trimColor, style = Stroke(width = 2.dp.toPx()))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sayap Kiri: MODE AMAN (Amber)
            val amanActive = state.lockModeAman
            Box(
                modifier = Modifier
                    .width(106.dp)
                    .height(132.dp)
                    .clip(LeftWingShape)
                    .background(
                        Brush.verticalGradient(
                            colors = if (amanActive) {
                                listOf(amberGlow.copy(alpha = 0.30f), amberGlow.copy(alpha = 0.14f))
                            } else {
                                listOf(
                                    if (isDark) Color(0xFF151F2E) else Color(0xFFF6F9FC),
                                    if (isDark) Color(0xFF0E1622) else Color(0xFFEAF1F8)
                                )
                            }
                        )
                    )
                    .border(
                        width = if (amanActive) 2.dp else 1.25.dp,
                        color = if (amanActive) amberGlow else amberGlow.copy(alpha = 0.55f),
                        shape = LeftWingShape
                    )
                    .clickable(onClick = onModeAman)
                    .padding(end = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        painter = painterResource(id = BikoraModeIcons.Safe),
                        contentDescription = "Mode Aman",
                        tint = amberGlow,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "MODE\nAMAN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (amanActive) amberGlow else inkPrimary,
                        textAlign = TextAlign.Center,
                        lineHeight = 14.sp
                    )
                }
            }

            // Sayap Kanan: MODE NORMAL (Cyan)
            val normalActive = !state.lockModeAman
            Box(
                modifier = Modifier
                    .width(106.dp)
                    .height(132.dp)
                    .clip(RightWingShape)
                    .background(
                        Brush.verticalGradient(
                            colors = if (normalActive) {
                                listOf(cyanGlow.copy(alpha = 0.28f), cyanGlow.copy(alpha = 0.12f))
                            } else {
                                listOf(
                                    if (isDark) Color(0xFF151F2E) else Color(0xFFF6F9FC),
                                    if (isDark) Color(0xFF0E1622) else Color(0xFFEAF1F8)
                                )
                            }
                        )
                    )
                    .border(
                        width = if (normalActive) 2.dp else 1.25.dp,
                        color = if (normalActive) cyanGlow else cyanGlow.copy(alpha = 0.55f),
                        shape = RightWingShape
                    )
                    .clickable(onClick = onModeNormal)
                    .padding(start = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        painter = painterResource(id = BikoraModeIcons.Normal),
                        contentDescription = "Mode Normal",
                        tint = cyanGlow,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "MODE\nNORMAL",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (normalActive) cyanGlow else inkPrimary,
                        textAlign = TextAlign.Center,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        // Dial Krom Metalik Tengah
        Box(
            modifier = Modifier
                .size(164.dp)
                .clip(CircleShape)
                .combinedClickable(
                    onClick = onDialClick,
                    onLongClick = onDialLongClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                val center = Offset(r, r)

                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = if (isDark) {
                            listOf(
                                Color(0xFF94A7BA), Color(0xFF39495A), Color(0xFFE2ECF5),
                                Color(0xFF2B3846), Color(0xFFB5C7D8), Color(0xFF435567), Color(0xFF94A7BA)
                            )
                        } else {
                            listOf(
                                Color(0xFFCFDCE8), Color(0xFF8CA0B5), Color(0xFFFFFFFF),
                                Color(0xFF7B90A6), Color(0xFFE4EEF6), Color(0xFF9FB2C5), Color(0xFFCFDCE8)
                            )
                        },
                        center = center
                    ),
                    radius = r
                )

                drawCircle(
                    color = if (isDark) Color(0xFF0A121F) else Color(0xFF1A283A),
                    radius = r * 0.89f
                )

                val tickOuter = r * 0.84f
                val tickInner = r * 0.75f
                for (i in 0 until 36) {
                    val deg = i * 10.0 - 90.0
                    val rad = Math.toRadians(deg)
                    val isMajor = i % 3 == 0
                    val tickColor = if (engineRunning) {
                        crimsonGlow.copy(alpha = if (isMajor) 0.95f else 0.45f)
                    } else if (i in 0..17) {
                        amberGlow.copy(alpha = if (isMajor) 0.95f else 0.45f)
                    } else {
                        cyanGlow.copy(alpha = if (isMajor) 0.95f else 0.45f)
                    }
                    val startR = if (isMajor) tickInner - 3.dp.toPx() else tickInner
                    drawLine(
                        color = tickColor,
                        start = Offset(
                            center.x + (startR * cos(rad)).toFloat(),
                            center.y + (startR * sin(rad)).toFloat()
                        ),
                        end = Offset(
                            center.x + (tickOuter * cos(rad)).toFloat(),
                            center.y + (tickOuter * sin(rad)).toFloat()
                        ),
                        strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(dialAccent.copy(alpha = 0.45f), Color.Transparent),
                        center = center,
                        radius = r * 0.72f
                    ),
                    radius = r * 0.72f
                )
                drawCircle(
                    color = Color(0xFF111A29),
                    radius = r * 0.63f
                )
                drawCircle(
                    color = dialAccent,
                    radius = r * 0.63f,
                    style = Stroke(width = 3.2.dp.toPx())
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                Icon(
                    painter = painterResource(id = dialIconRes),
                    contentDescription = dialTitle,
                    tint = dialAccent,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = dialTitle,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        lineHeight = 14.sp
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = dialSub,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = Color(0xFFB5C7DA),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ============================================================================
// SUB-COMPONENT 3: CHAMFERED / CUT-CORNER BEVEL BUTTONS
// ============================================================================
@Composable
private fun CyberBevelActionButton(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    active: Boolean,
    accentColor: Color,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    inkPrimary: Color,
    inkMuted: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (active) {
        Brush.verticalGradient(
            listOf(
                accentColor.copy(alpha = if (isDark) 0.28f else 0.16f),
                cardBg
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                if (isDark) Color(0xFF162436) else Color(0xFFFFFFFF),
                if (isDark) Color(0xFF0D1726) else Color(0xFFEDF3F9)
            )
        )
    }

    Box(
        modifier = modifier
            .heightIn(min = 72.dp)
            .clip(BevelButtonShape)
            .background(bgBrush)
            .border(
                width = if (active) 1.8.dp else 1.1.dp,
                color = if (active) accentColor else cardBorder,
                shape = BevelButtonShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = if (active) accentColor else inkPrimary.copy(alpha = 0.88f),
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (active) accentColor else inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SlimGlassPillButton(
    label: String,
    @DrawableRes iconRes: Int,
    accent: Color,
    active: Boolean,
    cardBg: Color,
    cardBorder: Color,
    inkPrimary: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (active) accent.copy(alpha = 0.18f) else cardBg,
        border = BorderStroke(1.dp, if (active) accent else cardBorder),
        modifier = modifier.heightIn(min = 42.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = if (active) accent else inkPrimary.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (active) accent else inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ============================================================================
// PREVIEWS: MODE GELAP (BIKORA PRO) & MODE TERANG (BIKORA)
// ============================================================================
private val PreviewBikoraProState = MotorCockpitState(
    isConnected = true,
    isBikoraPro = true,
    hasSeatActuator = true,
    ignitionOn = false,
    engineStartedInCycle = false,
    lockModeAman = true,
    keylessAutoStartOn = true,
    vibrationSensorOn = true,
    silenceModeOn = false,
    battV = 12.8f,
    crankMinV = 10.6f,
    tempC = 34.2f,
    battLow = false,
    battHigh = false,
    bleActive = true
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
    name = "Bikora Pro Cockpit - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
private fun MotorCockpitDarkPreview() {
    WifiMotorTheme(darkTheme = true, isCarMode = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(10.dp)) {
                MotorReferenceCockpitSection(
                    motorTheme = MotorCockpitTheme.DEFAULT,
                    state = PreviewBikoraProState,
                    palette = MotorCockpitPalette(
                        isDark = true,
                        neonCyan = Color(0xFF00E5FF),
                        neonAmber = Color(0xFFFF9800),
                        neonGreen = Color(0xFF10B981),
                        neonRed = Color(0xFFFF3B5C),
                        neonGold = Color(0xFFFFB74D)
                    ),
                    callbacks = PreviewMotorCallbacks
                )
            }
        }
    }
}

@Preview(
    name = "Bikora Cockpit - Light",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true
)
@Composable
private fun MotorCockpitLightPreview() {
    WifiMotorTheme(darkTheme = false, isCarMode = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(10.dp)) {
                MotorReferenceCockpitSection(
                    motorTheme = MotorCockpitTheme.DEFAULT,
                    state = PreviewBikoraProState.copy(
                        isBikoraPro = false,
                        lockModeAman = false,
                        ignitionOn = true,
                        engineStartedInCycle = true
                    ),
                    palette = MotorCockpitPalette(
                        isDark = false,
                        neonCyan = Color(0xFF007791),
                        neonAmber = Color(0xFFD97706),
                        neonGreen = Color(0xFF047857),
                        neonRed = Color(0xFFDC2626),
                        neonGold = Color(0xFFB45309)
                    ),
                    callbacks = PreviewMotorCallbacks
                )
            }
        }
    }
}
