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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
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
// CUSTOM REFERENCE GEOMETRY PATHS (100% IDENTICAL FRAME SILHOUETTES)
// ============================================================================

/**
 * Row 1 peaked-hood armored bevel card:
 * Top edge peaks cleanly in the center and slopes down to chamfered shoulders
 * so it tucks tightly under the curved silver wing rails.
 */
private fun buildPeakedHoodPath(w: Float, h: Float, inset: Float = 0f): Path {
    val l = inset
    val r = w - inset
    val t = inset
    val b = h - inset
    val bw = (r - l).coerceAtLeast(1f)
    val bh = (b - t).coerceAtLeast(1f)
    val shoulderY = t + bh * 0.23f
    val cornerCut = (bh * 0.22f).coerceAtMost(bw * 0.14f)
    return Path().apply {
        moveTo(l + bw * 0.36f, t)
        lineTo(l + bw * 0.64f, t)
        lineTo(r - cornerCut * 0.8f, shoulderY)
        lineTo(r, shoulderY + cornerCut * 0.65f)
        lineTo(r, b - cornerCut)
        lineTo(r - cornerCut, b)
        lineTo(l + cornerCut, b)
        lineTo(l, b - cornerCut)
        lineTo(l, shoulderY + cornerCut * 0.65f)
        lineTo(l + cornerCut * 0.8f, shoulderY)
        close()
    }
}

/**
 * Row 2 octagonal chamfered armored plate with symmetric 45-degree bevel corners.
 */
private fun buildOctagonalPlatePath(w: Float, h: Float, inset: Float = 0f): Path {
    val l = inset
    val r = w - inset
    val t = inset
    val b = h - inset
    val cut = ((b - t) * 0.23f).coerceAtMost((r - l) * 0.14f)
    return Path().apply {
        moveTo(l + cut, t)
        lineTo(r - cut, t)
        lineTo(r, t + cut)
        lineTo(r, b - cut)
        lineTo(r - cut, b)
        lineTo(l + cut, b)
        lineTo(l, b - cut)
        lineTo(l, t + cut)
        close()
    }
}

/**
 * Left butterfly wing hugging the central brushed-chrome dial.
 */
private fun buildLeftWingPath(w: Float, h: Float, inset: Float = 0f): Path {
    val l = inset
    val r = w - inset
    val t = inset
    val b = h - inset
    val bw = (r - l).coerceAtLeast(1f)
    val bh = (b - t).coerceAtLeast(1f)
    return Path().apply {
        moveTo(l + bw * 0.20f, t + bh * 0.03f)
        lineTo(r - bw * 0.04f, t + bh * 0.19f)
        quadraticTo(r - bw * 0.24f, t + bh * 0.50f, r - bw * 0.04f, b - bh * 0.19f)
        lineTo(l + bw * 0.20f, b - bh * 0.03f)
        quadraticTo(l - bw * 0.02f, t + bh * 0.50f, l + bw * 0.20f, t + bh * 0.03f)
        close()
    }
}

/**
 * Right butterfly wing (exact mirror of left wing).
 */
private fun buildRightWingPath(w: Float, h: Float, inset: Float = 0f): Path {
    val l = inset
    val r = w - inset
    val t = inset
    val b = h - inset
    val bw = (r - l).coerceAtLeast(1f)
    val bh = (b - t).coerceAtLeast(1f)
    return Path().apply {
        moveTo(l + bw * 0.04f, t + bh * 0.19f)
        lineTo(r - bw * 0.20f, t + bh * 0.03f)
        quadraticTo(r + bw * 0.02f, t + bh * 0.50f, r - bw * 0.20f, b - bh * 0.03f)
        lineTo(l + bw * 0.04f, b - bh * 0.19f)
        quadraticTo(l + bw * 0.24f, t + bh * 0.50f, l + bw * 0.04f, t + bh * 0.19f)
        close()
    }
}

private val PeakedHoodClipShape = GenericShape { size, _ ->
    addPath(buildPeakedHoodPath(size.width, size.height))
}

private val OctagonalPlateClipShape = GenericShape { size, _ ->
    addPath(buildOctagonalPlatePath(size.width, size.height))
}

private val LeftWingClipShape = GenericShape { size, _ ->
    addPath(buildLeftWingPath(size.width, size.height))
}

private val RightWingClipShape = GenericShape { size, _ ->
    addPath(buildRightWingPath(size.width, size.height))
}

/**
 * Kokpit Cyber-Dial Khusus Mode Motor (Profil "Bikora" & "Bikora Pro").
 *
 * Seluruh bingkai, panggung motor, sayap melengkung, dial krom metalik, dan
 * tombol bevel digambar presisi sesuai referensi visual dengan dukungan
 * otomatis Mode Gelap & Mode Terang serta 5 modul ikon vektor lokal.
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

    val shellTop = if (isDark) Color(0xFF07111F) else Color(0xFFEAF2FA)
    val shellMid = if (isDark) Color(0xFF0A1626) else Color(0xFFF3F8FD)
    val shellBottom = if (isDark) Color(0xFF050B14) else Color(0xFFDFEAF5)
    val cyanGlow = if (isDark) Color(0xFF00E5FF) else Color(0xFF007B96)
    val amberGlow = if (isDark) Color(0xFFFF9A2E) else Color(0xFFD97706)
    val crimsonGlow = if (isDark) Color(0xFFFF3B5C) else Color(0xFFDC2626)
    val emeraldGlow = if (isDark) Color(0xFF10B981) else Color(0xFF047857)
    val glassBg = if (isDark) Color(0xFF0E1B2B) else Color(0xFFFFFFFF)
    val glassRim = if (isDark) Color(0xFF334E6B) else Color(0xFFB5C9DD)
    val inkPrimary = if (isDark) Color(0xFFF1F7FD) else Color(0xFF0B1626)
    val inkMuted = if (isDark) Color(0xFF8EA7C2) else Color(0xFF4A627A)

    var holdToStopHintVisible by remember { mutableStateOf(false) }
    LaunchedEffect(holdToStopHintVisible) {
        if (holdToStopHintVisible) {
            delay(2500L)
            holdToStopHintVisible = false
        }
    }

    val controlsAlpha = if (state.isConnected) 1f else 0.74f
    val shellShape = RoundedCornerShape(22.dp)

    Surface(
        shape = shellShape,
        color = shellTop,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(
                    cyanGlow.copy(alpha = if (isDark) 0.36f else 0.28f),
                    glassRim.copy(alpha = if (isDark) 0.40f else 0.55f)
                )
            )
        ),
        shadowElevation = if (isDark) 12.dp else 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(shellTop, shellMid, shellBottom)))
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // ================================================================
            // 1. PANGGUNG MOTOR 3D + RADAR HUD CYAN + BADGE TELEMETRI (PRO)
            // ================================================================
            MotorCyberHeroStage(
                state = state,
                isDark = isDark,
                cyanGlow = cyanGlow,
                amberGlow = amberGlow,
                crimsonGlow = crimsonGlow,
                emeraldGlow = emeraldGlow,
                glassBg = glassBg,
                glassRim = glassRim,
                inkPrimary = inkPrimary,
                inkMuted = inkMuted
            )

            // ================================================================
            // 2. BINGKAI SAYAP KARBON-SILVER + DIAL KROM METALIK 3 TAHAP AMAN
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
            // 3. GRID 2x2 TOMBOL BEVEL BERLAPIS (BARIS 1 PEAKED, BARIS 2 OKTAGON)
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
                    ArmoredBevelCardButton(
                        title = "CARI MOTOR",
                        subtitle = "Bunyi & Sein",
                        iconRes = BikoraActionIcons.FindBike,
                        isPeakedTop = true,
                        active = false,
                        accentColor = cyanGlow,
                        isDark = isDark,
                        glassRim = glassRim,
                        inkPrimary = inkPrimary,
                        inkMuted = inkMuted,
                        onClick = callbacks.onFindMotor,
                        modifier = Modifier.weight(1f)
                    )
                    ArmoredBevelCardButton(
                        title = "BUKA JOK",
                        subtitle = if (state.hasSeatActuator) "Aktuator Jok" else "Perintah Jok",
                        iconRes = BikoraActionIcons.Seat,
                        isPeakedTop = true,
                        active = false,
                        accentColor = cyanGlow,
                        isDark = isDark,
                        glassRim = glassRim,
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
                    ArmoredBevelCardButton(
                        title = "SENSOR GETAR",
                        subtitle = if (state.vibrationSensorOn) "AKTIF" else "NONAKTIF",
                        iconRes = BikoraActionIcons.Shock,
                        isPeakedTop = false,
                        active = state.vibrationSensorOn,
                        accentColor = amberGlow,
                        isDark = isDark,
                        glassRim = glassRim,
                        inkPrimary = inkPrimary,
                        inkMuted = inkMuted,
                        onClick = callbacks.onToggleVibration,
                        modifier = Modifier.weight(1f)
                    )
                    ArmoredBevelCardButton(
                        title = "MODE SENYAP",
                        subtitle = if (state.silenceModeOn) "AKTIF" else "SUARA ON",
                        iconRes = BikoraActionIcons.Silent,
                        isPeakedTop = false,
                        active = state.silenceModeOn,
                        accentColor = crimsonGlow,
                        isDark = isDark,
                        glassRim = glassRim,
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
                // Kiri: Auto-Start glass strip
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = glassBg.copy(alpha = if (isDark) 0.92f else 0.96f),
                    border = BorderStroke(
                        1.dp,
                        if (state.keylessAutoStartOn && autoStartEditable) cyanGlow.copy(alpha = 0.65f) else glassRim
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 54.dp)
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
                                uncheckedTrackColor = glassRim.copy(alpha = 0.5f)
                            )
                        )
                    }
                }

                // Kanan: Hemat Aki glass strip dengan aksen grid diagonal halus
                Surface(
                    onClick = callbacks.onRequestPowerSave,
                    enabled = powerSaveAllowed,
                    shape = RoundedCornerShape(11.dp),
                    color = glassBg.copy(alpha = if (isDark) 0.92f else 0.96f),
                    border = BorderStroke(
                        1.dp,
                        if (powerSaveAllowed) glassRim else glassRim.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 54.dp)
                        .alpha(if (powerSaveAllowed) 1f else 0.55f)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Canvas(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(11.dp))
                        ) {
                            val gridTint = if (isDark) cyanGlow.copy(alpha = 0.08f) else cyanGlow.copy(alpha = 0.06f)
                            val startX = size.width * 0.58f
                            drawLine(gridTint, Offset(startX, 0f), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())
                            drawLine(gridTint, Offset(startX + 18.dp.toPx(), 0f), Offset(size.width, size.height * 0.65f), strokeWidth = 1.dp.toPx())
                            drawLine(gridTint, Offset(size.width * 0.72f, size.height), Offset(size.width, size.height * 0.25f), strokeWidth = 1.dp.toPx())
                        }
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
                    glassBg = glassBg,
                    glassRim = glassRim,
                    inkPrimary = inkPrimary,
                    onClick = callbacks.onOpenWarmUp,
                    modifier = Modifier.weight(1f)
                )
                SlimGlassPillButton(
                    label = "MODE STANG",
                    iconRes = BikoraQuickIcons.Handlebar,
                    accent = cyanGlow,
                    active = false,
                    glassBg = glassBg,
                    glassRim = glassRim,
                    inkPrimary = inkPrimary,
                    onClick = callbacks.onToggleGloveMode,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ============================================================================
// SUB-COMPONENT 1: HERO 3D SCOOTER STAGE + RADAR HUD ARCS + TELEMETRI PRO
// ============================================================================
@Composable
private fun MotorCyberHeroStage(
    state: MotorCockpitState,
    isDark: Boolean,
    cyanGlow: Color,
    amberGlow: Color,
    crimsonGlow: Color,
    emeraldGlow: Color,
    glassBg: Color,
    glassRim: Color,
    inkPrimary: Color,
    inkMuted: Color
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
        state.lockModeAman -> if (isDark) Color(0xFFEAF6FF) else amberGlow
        else -> emeraldGlow
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(214.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        // Deep Studio Ambient Glow + Ticked Side HUD Arcs + Concentric Cyan Platform Rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val baseCy = h * 0.84f

            // Ambient radial studio backdrop behind scooter
            drawRect(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF102A45), Color(0xFF091728), Color.Transparent)
                    } else {
                        listOf(Color(0xFFD0E7FA), Color(0xFFE8F3FC), Color.Transparent)
                    },
                    center = Offset(cx, h * 0.52f),
                    radius = w * 0.56f
                )
            )

            // Wide soft cyan floor underglow
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        cyanGlow.copy(alpha = if (isDark) 0.42f else 0.22f),
                        cyanGlow.copy(alpha = if (isDark) 0.14f else 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(cx, baseCy),
                    radius = w * 0.46f
                ),
                topLeft = Offset(cx - w * 0.46f, baseCy - h * 0.16f),
                size = Size(w * 0.92f, h * 0.32f)
            )

            // Concentric glowing cyan platform ellipses
            val rings = listOf(
                Triple(0.39f, 0.105f, 1.8.dp.toPx()),
                Triple(0.33f, 0.085f, 1.3.dp.toPx()),
                Triple(0.25f, 0.062f, 1.0.dp.toPx())
            )
            rings.forEachIndexed { idx, (rxFrac, ryFrac, strokeW) ->
                val rx = w * rxFrac
                val ry = h * ryFrac
                if (idx == 0) {
                    // Outer soft neon bloom
                    drawOval(
                        color = cyanGlow.copy(alpha = if (isDark) 0.22f else 0.14f),
                        topLeft = Offset(cx - rx, baseCy - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = 5.dp.toPx())
                    )
                }
                drawOval(
                    color = cyanGlow.copy(alpha = (0.78f - idx * 0.20f).coerceAtLeast(0.25f)),
                    topLeft = Offset(cx - rx, baseCy - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(
                        width = strokeW,
                        pathEffect = if (idx == 1) PathEffect.dashPathEffect(floatArrayOf(18f, 10f)) else null
                    )
                )
            }

            // 4 cardinal radar ticks on the floor ellipse
            val outerRx = w * 0.39f
            val outerRy = h * 0.105f
            val tickLen = 10.dp.toPx()
            val cardinalColor = cyanGlow.copy(alpha = 0.72f)
            drawLine(cardinalColor, Offset(cx - outerRx - tickLen, baseCy), Offset(cx - outerRx + 2.dp.toPx(), baseCy), strokeWidth = 1.4.dp.toPx())
            drawLine(cardinalColor, Offset(cx + outerRx - 2.dp.toPx(), baseCy), Offset(cx + outerRx + tickLen, baseCy), strokeWidth = 1.4.dp.toPx())
            drawLine(cardinalColor, Offset(cx, baseCy + outerRy - 1.dp.toPx()), Offset(cx, baseCy + outerRy + 6.dp.toPx()), strokeWidth = 1.4.dp.toPx())

            // Left & right curved vertical ticked HUD radar arcs
            val hudRadius = h * 0.44f
            val hudCenterY = h * 0.52f
            val leftCenter = Offset(w * 0.32f, hudCenterY)
            val rightCenter = Offset(w * 0.68f, hudCenterY)
            val arcColor = cyanGlow.copy(alpha = if (isDark) 0.55f else 0.36f)
            val tickColor = cyanGlow.copy(alpha = if (isDark) 0.40f else 0.26f)

            // Left arc (148°..212°) + fine radial ticks
            drawArc(
                color = arcColor,
                startAngle = 148f,
                sweepAngle = 64f,
                useCenter = false,
                topLeft = Offset(leftCenter.x - hudRadius, leftCenter.y - hudRadius),
                size = Size(hudRadius * 2f, hudRadius * 2f),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            )
            for (deg in 150..210 step 4) {
                val rad = Math.toRadians(deg.toDouble())
                val isMid = deg == 180
                val innerR = hudRadius - if (isMid) 10.dp.toPx() else 5.dp.toPx()
                val outerR = hudRadius + if (isMid) 6.dp.toPx() else 0f
                drawLine(
                    color = if (isMid) cyanGlow.copy(alpha = 0.8f) else tickColor,
                    start = Offset(leftCenter.x + (innerR * cos(rad)).toFloat(), leftCenter.y + (innerR * sin(rad)).toFloat()),
                    end = Offset(leftCenter.x + (outerR * cos(rad)).toFloat(), leftCenter.y + (outerR * sin(rad)).toFloat()),
                    strokeWidth = if (isMid) 1.6.dp.toPx() else 1.dp.toPx()
                )
            }

            // Right arc (-32°..32°) + fine radial ticks
            drawArc(
                color = arcColor,
                startAngle = -32f,
                sweepAngle = 64f,
                useCenter = false,
                topLeft = Offset(rightCenter.x - hudRadius, rightCenter.y - hudRadius),
                size = Size(hudRadius * 2f, hudRadius * 2f),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            )
            for (deg in -30..30 step 4) {
                val rad = Math.toRadians(deg.toDouble())
                val isMid = deg == 0
                val innerR = hudRadius - if (isMid) 10.dp.toPx() else 5.dp.toPx()
                val outerR = hudRadius + if (isMid) 6.dp.toPx() else 0f
                drawLine(
                    color = if (isMid) cyanGlow.copy(alpha = 0.8f) else tickColor,
                    start = Offset(rightCenter.x + (innerR * cos(rad)).toFloat(), rightCenter.y + (innerR * sin(rad)).toFloat()),
                    end = Offset(rightCenter.x + (outerR * cos(rad)).toFloat(), rightCenter.y + (outerR * sin(rad)).toFloat()),
                    strokeWidth = if (isMid) 1.6.dp.toPx() else 1.dp.toPx()
                )
            }

            // Subtle angled HUD callout leader line from top-right Status box toward scooter
            val leaderColor = cyanGlow.copy(alpha = if (isDark) 0.55f else 0.40f)
            val leaderPath = Path().apply {
                moveTo(w * 0.65f, h * 0.14f)
                lineTo(w * 0.61f, h * 0.14f)
                lineTo(w * 0.57f, h * 0.22f)
            }
            drawPath(leaderPath, leaderColor, style = Stroke(width = 1.1.dp.toPx()))
            drawCircle(cyanGlow, radius = 2.4.dp.toPx(), center = Offset(w * 0.57f, h * 0.22f))

            // Ground contact shadow right beneath scooter tires
            drawOval(
                color = Color.Black.copy(alpha = if (isDark) 0.55f else 0.18f),
                topLeft = Offset(cx - w * 0.24f, baseCy - h * 0.045f),
                size = Size(w * 0.48f, h * 0.09f)
            )
        }

        // Ilustrasi 3D Skutik Maxi (transparan presisi di atas cincin radar cyan)
        Image(
            painter = painterResource(
                id = if (isDark) R.drawable.hero_motor_dark else R.drawable.hero_motor_pearl
            ),
            contentDescription = "Motor",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 12.dp, bottom = 14.dp)
                .height(172.dp)
                .fillMaxWidth(0.74f)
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
                        glassBg = glassBg,
                        glassRim = glassRim,
                        inkPrimary = inkPrimary
                    )
                }
                when {
                    state.battLow -> HeroTelemetryBadge(
                        text = "Aki Lemah",
                        iconRes = BikoraProTelemetryIcons.VoltAlert,
                        accent = crimsonGlow,
                        glassBg = glassBg,
                        glassRim = glassRim,
                        inkPrimary = inkPrimary
                    )
                    state.battHigh -> HeroTelemetryBadge(
                        text = "Overcharge",
                        iconRes = BikoraProTelemetryIcons.VoltAlert,
                        accent = amberGlow,
                        glassBg = glassBg,
                        glassRim = glassRim,
                        inkPrimary = inkPrimary
                    )
                    state.tempC != null -> HeroTelemetryBadge(
                        text = String.format(Locale.US, "Suhu: %.1f°C", state.tempC),
                        iconRes = BikoraProTelemetryIcons.Temp,
                        accent = emeraldGlow,
                        glassBg = glassBg,
                        glassRim = glassRim,
                        inkPrimary = inkPrimary
                    )
                    state.crankMinV != null -> HeroTelemetryBadge(
                        text = String.format(Locale.US, "Crank: %.1fV", state.crankMinV),
                        iconRes = BikoraProTelemetryIcons.Crank,
                        accent = cyanGlow,
                        glassBg = glassBg,
                        glassRim = glassRim,
                        inkPrimary = inkPrimary
                    )
                }
                if (state.crankMinV != null && state.tempC != null && !state.battLow && !state.battHigh) {
                    HeroTelemetryBadge(
                        text = String.format(Locale.US, "Crank: %.1fV", state.crankMinV),
                        iconRes = BikoraProTelemetryIcons.Crank,
                        accent = cyanGlow,
                        glassBg = glassBg,
                        glassRim = glassRim,
                        inkPrimary = inkPrimary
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
                shape = RoundedCornerShape(8.dp),
                color = glassBg.copy(alpha = if (isDark) 0.84f else 0.94f),
                border = BorderStroke(1.dp, glassRim.copy(alpha = 0.85f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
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
                color = if (state.isBikoraPro) cyanGlow.copy(alpha = 0.16f) else glassBg.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, if (state.isBikoraPro) cyanGlow.copy(alpha = 0.52f) else glassRim)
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
    glassBg: Color,
    glassRim: Color,
    inkPrimary: Color
) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = glassBg.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, glassRim.copy(alpha = 0.85f))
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
// SUB-COMPONENT 2: HOURGLASS BRUSHED-SILVER WING FRAME + 3D CHROME DIAL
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
            starterLocked -> amberGlow.copy(alpha = 0.72f)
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
            .height(186.dp)
            .alpha(controlsAlpha),
        contentAlignment = Alignment.Center
    ) {
        // Hourglass Carbon-Fiber Recess + Thick Brushed-Aluminum Curved Rails
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp)
        ) {
            val w = size.width
            val h = size.height
            val curveDip = 36.dp.toPx()

            val wingPlatePath = Path().apply {
                moveTo(0f, 2.dp.toPx())
                quadraticTo(w * 0.5f, curveDip, w, 2.dp.toPx())
                lineTo(w, h - 2.dp.toPx())
                quadraticTo(w * 0.5f, h - curveDip, 0f, h - 2.dp.toPx())
                close()
            }

            // Carbon base fill
            drawPath(
                path = wingPlatePath,
                brush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF141E2D), Color(0xFF090F18), Color(0xFF141E2D))
                    } else {
                        listOf(Color(0xFFD2E0EE), Color(0xFFE6EFF8), Color(0xFFD2E0EE))
                    }
                )
            )

            // Diagonal carbon weave lines clipped inside hourglass plate
            val stripeColor = if (isDark) Color.White.copy(alpha = 0.055f) else Color.Black.copy(alpha = 0.045f)
            val step = 8.dp.toPx()
            var x = -h
            while (x < w + h) {
                drawLine(
                    color = stripeColor,
                    start = Offset(x, 0f),
                    end = Offset(x + h * 0.7f, h),
                    strokeWidth = 1.6.dp.toPx()
                )
                x += step
            }

            // Thick brushed-aluminum top & bottom curved metallic rails
            val railBrush = Brush.horizontalGradient(
                colors = if (isDark) {
                    listOf(
                        Color(0xFF55687C), Color(0xFFC5D5E4), Color(0xFFEAF3FC),
                        Color(0xFFC5D5E4), Color(0xFF55687C)
                    )
                } else {
                    listOf(
                        Color(0xFF7B90A6), Color(0xFFDCE7F2), Color(0xFFFFFFFF),
                        Color(0xFFDCE7F2), Color(0xFF7B90A6)
                    )
                }
            )
            val topRail = Path().apply {
                moveTo(0f, 3.dp.toPx())
                quadraticTo(w * 0.5f, curveDip, w, 3.dp.toPx())
            }
            val botRail = Path().apply {
                moveTo(0f, h - 3.dp.toPx())
                quadraticTo(w * 0.5f, h - curveDip, w, h - 3.dp.toPx())
            }
            drawPath(topRail, railBrush, style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round))
            drawPath(botRail, railBrush, style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round))
        }

        // Left & Right Curved Glowing Butterfly Wing Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CurvedGlowingWingButton(
                label = "MODE\nAMAN",
                iconRes = BikoraModeIcons.Safe,
                isLeft = true,
                active = state.lockModeAman,
                accentColor = amberGlow,
                isDark = isDark,
                inkPrimary = inkPrimary,
                onClick = onModeAman
            )

            CurvedGlowingWingButton(
                label = "MODE\nNORMAL",
                iconRes = BikoraModeIcons.Normal,
                isLeft = false,
                active = !state.lockModeAman,
                accentColor = cyanGlow,
                isDark = isDark,
                inkPrimary = inkPrimary,
                onClick = onModeNormal
            )
        }

        // 3D Brushed-Chrome Central Metallic Dial (172dp)
        Box(
            modifier = Modifier
                .size(172.dp)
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

                // Outer brushed-chrome metallic bezel
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = if (isDark) {
                            listOf(
                                Color(0xFFA7B9CB), Color(0xFF3A495A), Color(0xFFF0F7FE),
                                Color(0xFF283544), Color(0xFFC2D3E3), Color(0xFF475A6E), Color(0xFFA7B9CB)
                            )
                        } else {
                            listOf(
                                Color(0xFFD5E1ED), Color(0xFF8399AF), Color(0xFFFFFFFF),
                                Color(0xFF6E849A), Color(0xFFE7F0F8), Color(0xFF9DB1C4), Color(0xFFD5E1ED)
                            )
                        },
                        center = center
                    ),
                    radius = r
                )

                // Subtle specular rim highlight
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = r - 1.dp.toPx(),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Recessed dark gauge track
                drawCircle(
                    color = if (isDark) Color(0xFF08101C) else Color(0xFF172536),
                    radius = r * 0.87f
                )

                // 48 fine radial tick marks + 4 bright cardinal index bars (12/3/6/9)
                val tickOuter = r * 0.83f
                val tickInner = r * 0.74f
                for (i in 0 until 48) {
                    val deg = i * 7.5 - 90.0
                    val rad = Math.toRadians(deg)
                    val isCardinal = i % 12 == 0
                    val isMajor = i % 4 == 0
                    val tickColor = when {
                        engineRunning -> crimsonGlow.copy(alpha = if (isCardinal) 1f else if (isMajor) 0.85f else 0.42f)
                        i in 0..23 -> amberGlow.copy(alpha = if (isCardinal) 1f else if (isMajor) 0.88f else 0.42f)
                        else -> cyanGlow.copy(alpha = if (isCardinal) 1f else if (isMajor) 0.88f else 0.42f)
                    }
                    val startR = when {
                        isCardinal -> tickInner - 4.dp.toPx()
                        isMajor -> tickInner - 2.dp.toPx()
                        else -> tickInner
                    }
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
                        strokeWidth = when {
                            isCardinal -> 2.8.dp.toPx()
                            isMajor -> 1.8.dp.toPx()
                            else -> 1.0.dp.toPx()
                        },
                        cap = StrokeCap.Round
                    )
                }

                // Inner raised metallic collar ring
                drawCircle(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFDCE7F2), Color(0xFF47586A), Color(0xFF9FB2C6))
                    ),
                    radius = r * 0.67f,
                    style = Stroke(width = 4.5.dp.toPx())
                )

                // Soft neon radial glow inside core
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(dialAccent.copy(alpha = 0.50f), Color.Transparent),
                        center = center,
                        radius = r * 0.65f
                    ),
                    radius = r * 0.65f
                )

                // Dark brushed core surface
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF1A2536), Color(0xFF0C1420)),
                        center = center,
                        radius = r * 0.59f
                    ),
                    radius = r * 0.59f
                )

                // Glowing neon inner ring
                drawCircle(
                    color = dialAccent.copy(alpha = 0.32f),
                    radius = r * 0.59f,
                    style = Stroke(width = 6.dp.toPx())
                )
                drawCircle(
                    color = dialAccent,
                    radius = r * 0.59f,
                    style = Stroke(width = 2.6.dp.toPx())
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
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
                        fontSize = 11.5.sp,
                        lineHeight = 13.5.sp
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

@Composable
private fun CurvedGlowingWingButton(
    label: String,
    @DrawableRes iconRes: Int,
    isLeft: Boolean,
    active: Boolean,
    accentColor: Color,
    isDark: Boolean,
    inkPrimary: Color,
    onClick: () -> Unit
) {
    val clipShape = if (isLeft) LeftWingClipShape else RightWingClipShape
    Box(
        modifier = Modifier
            .width(104.dp)
            .height(136.dp)
            .clip(clipShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val outerPath = if (isLeft) {
                buildLeftWingPath(size.width, size.height, inset = 2.dp.toPx())
            } else {
                buildRightWingPath(size.width, size.height, inset = 2.dp.toPx())
            }
            val innerPath = if (isLeft) {
                buildLeftWingPath(size.width, size.height, inset = 5.5.dp.toPx())
            } else {
                buildRightWingPath(size.width, size.height, inset = 5.5.dp.toPx())
            }

            // Glass-dark fill with subtle active neon wash
            drawPath(
                path = outerPath,
                brush = Brush.verticalGradient(
                    colors = if (active) {
                        listOf(
                            accentColor.copy(alpha = if (isDark) 0.30f else 0.18f),
                            accentColor.copy(alpha = if (isDark) 0.10f else 0.08f)
                        )
                    } else {
                        listOf(
                            if (isDark) Color(0xFF121E2E) else Color(0xFFF6FAFE),
                            if (isDark) Color(0xFF0A1320) else Color(0xFFE7F0F8)
                        )
                    }
                )
            )

            // Outer neon bloom glow
            drawPath(
                path = outerPath,
                color = accentColor.copy(alpha = if (active) 0.34f else 0.16f),
                style = Stroke(width = 6.dp.toPx(), join = StrokeJoin.Round)
            )
            // Crisp primary neon outline
            drawPath(
                path = outerPath,
                color = accentColor.copy(alpha = if (active) 1f else 0.72f),
                style = Stroke(width = if (active) 2.2.dp.toPx() else 1.5.dp.toPx(), join = StrokeJoin.Round)
            )
            // Inner recessed tech hairline
            drawPath(
                path = innerPath,
                color = accentColor.copy(alpha = if (active) 0.42f else 0.22f),
                style = Stroke(width = 0.9.dp.toPx(), join = StrokeJoin.Round)
            )
        }

        Column(
            modifier = Modifier.padding(
                start = if (isLeft) 0.dp else 12.dp,
                end = if (isLeft) 12.dp else 0.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label.replace("\n", " "),
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (active) accentColor else inkPrimary,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

// ============================================================================
// SUB-COMPONENT 3: ARMORED DOUBLE-BEVEL ACTION CARDS (PEAKED ROW 1 & OCTAGON ROW 2)
// ============================================================================
@Composable
private fun ArmoredBevelCardButton(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    isPeakedTop: Boolean,
    active: Boolean,
    accentColor: Color,
    isDark: Boolean,
    glassRim: Color,
    inkPrimary: Color,
    inkMuted: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipShape = if (isPeakedTop) PeakedHoodClipShape else OctagonalPlateClipShape
    Box(
        modifier = modifier
            .heightIn(min = 78.dp)
            .clip(clipShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val outerPath = if (isPeakedTop) {
                buildPeakedHoodPath(w, h, inset = 1.5.dp.toPx())
            } else {
                buildOctagonalPlatePath(w, h, inset = 1.5.dp.toPx())
            }
            val innerPath = if (isPeakedTop) {
                buildPeakedHoodPath(w, h, inset = 5.5.dp.toPx())
            } else {
                buildOctagonalPlatePath(w, h, inset = 5.5.dp.toPx())
            }

            // Metallic recessed card gradient fill
            drawPath(
                path = outerPath,
                brush = if (active) {
                    Brush.verticalGradient(
                        listOf(
                            accentColor.copy(alpha = if (isDark) 0.34f else 0.18f),
                            if (isDark) Color(0xFF141824) else Color(0xFFFFFFFF),
                            accentColor.copy(alpha = if (isDark) 0.22f else 0.12f)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            if (isDark) Color(0xFF1C2C40) else Color(0xFFFFFFFF),
                            if (isDark) Color(0xFF0E1928) else Color(0xFFEAF1F9)
                        )
                    )
                }
            )

            // Active neon side-glow bars & outer bloom (matching reference crimson active plate)
            if (active) {
                drawPath(
                    path = outerPath,
                    color = accentColor.copy(alpha = 0.28f),
                    style = Stroke(width = 6.dp.toPx(), join = StrokeJoin.Round)
                )
                drawLine(
                    color = accentColor,
                    start = Offset(2.dp.toPx(), h * 0.30f),
                    end = Offset(2.dp.toPx(), h * 0.70f),
                    strokeWidth = 3.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = accentColor,
                    start = Offset(w - 2.dp.toPx(), h * 0.30f),
                    end = Offset(w - 2.dp.toPx(), h * 0.70f),
                    strokeWidth = 3.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Outer chamfered metallic bezel border
            drawPath(
                path = outerPath,
                color = if (active) accentColor else glassRim,
                style = Stroke(width = if (active) 1.8.dp.toPx() else 1.25.dp.toPx(), join = StrokeJoin.Round)
            )

            // Inner recessed hairline frame
            drawPath(
                path = innerPath,
                color = if (active) {
                    accentColor.copy(alpha = 0.45f)
                } else {
                    if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFF8AA4BE).copy(alpha = 0.45f)
                },
                style = Stroke(width = 0.9.dp.toPx(), join = StrokeJoin.Round)
            )
        }

        Column(
            modifier = Modifier.padding(
                start = 10.dp,
                end = 10.dp,
                top = if (isPeakedTop) 13.dp else 10.dp,
                bottom = 9.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = if (active) accentColor else inkPrimary.copy(alpha = 0.90f),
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
    glassBg: Color,
    glassRim: Color,
    inkPrimary: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (active) accent.copy(alpha = 0.18f) else glassBg,
        border = BorderStroke(1.dp, if (active) accent else glassRim),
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
                tint = if (active) accent else inkPrimary.copy(alpha = 0.82f),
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
    silenceModeOn = true,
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
    onRequestPowerSave = {}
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
            Box(modifier = Modifier.padding(8.dp)) {
                MotorReferenceCockpitSection(
                    motorTheme = MotorCockpitTheme.DEFAULT,
                    state = PreviewBikoraProState,
                    palette = MotorCockpitPalette(
                        isDark = true,
                        neonCyan = Color(0xFF00E5FF),
                        neonAmber = Color(0xFFFF9A2E),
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
            Box(modifier = Modifier.padding(8.dp)) {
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
                        neonCyan = Color(0xFF007B96),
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
