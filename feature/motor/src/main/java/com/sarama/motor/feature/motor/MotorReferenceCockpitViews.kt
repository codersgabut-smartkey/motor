package com.sarama.motor.feature.motor

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.core.designsystem.R
import com.sarama.motor.ui.theme.ChakraPetchFamily
import com.sarama.motor.ui.theme.MotorCockpitTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ============================================================================
// 6 FLAGSHIP MOTOR COCKPIT THEMES (DARK + LIGHT MODE REFERENCE-FAITHFUL)
// ============================================================================
// 1. MOTOSPORT_CYAN        -> Sarama Quadrant   (4-Kuadran Cutout + Dial Tick)
// 2. BIKORA_RACING_AMBER   -> Turbine Wing      (Sayap Kiri-Kanan + Hex Grid)
// 3. NMAX_TOURING_SLATE    -> Hexagon Orbital   (6-Petal Radial Hub)
// 4. STEALTH_NIGHT_OPS     -> Chrono Console    (Konsol Dasbor Carbon 3-Pod)
// 5. GLOVE_TACTILE_HIGH_VIS-> Cyber Arc HUD     (Twin Top Arcs + Side Fins)
// 6. RETRO_STREET_VOLT     -> Tactical Shield   (Perisai Berlekuk Neon Besar)
// ============================================================================

@Composable
fun MotorReferenceCockpitSection(
    motorTheme: MotorCockpitTheme,
    state: MotorCockpitState,
    palette: MotorCockpitPalette,
    callbacks: MotorCockpitCallbacks
) {
    val actions = MotorCockpitBindings(
        state = state,
        callbacks = callbacks
    )

    when (motorTheme) {
        MotorCockpitTheme.MOTOSPORT_CYAN -> SaramaQuadrantMotorCockpit(actions, palette)
        MotorCockpitTheme.BIKORA_RACING_AMBER -> TurbineWingMotorCockpit(actions, palette)
        MotorCockpitTheme.NMAX_TOURING_SLATE -> HexagonOrbitalMotorCockpit(actions, palette)
        MotorCockpitTheme.STEALTH_NIGHT_OPS -> ChronoConsoleMotorCockpit(actions, palette)
        MotorCockpitTheme.GLOVE_TACTILE_HIGH_VIS -> CyberArcHudMotorCockpit(actions, palette)
        MotorCockpitTheme.RETRO_STREET_VOLT -> TacticalShieldMotorCockpit(actions, palette)
    }
}

private data class MotorCockpitBindings(
    val state: MotorCockpitState,
    val callbacks: MotorCockpitCallbacks
) {
    val ignitionOn: Boolean get() = state.ignitionOn
    val engineStarted: Boolean get() = state.engineStartedInCycle
    val lockAman: Boolean get() = state.lockModeAman
    val keylessOn: Boolean get() = state.keylessAutoStartOn
    val vibOn: Boolean get() = state.vibrationSensorOn
    val silentOn: Boolean get() = state.silenceModeOn
    val warmUpRunning: Boolean get() = state.warmUpRunning
    val warmUpRemainingSeconds: Int get() = state.warmUpRemainingSeconds
    val valetOn: Boolean get() = state.valetModeOn
    val remoteRfOn: Boolean get() = state.remoteRfOn
    val onToggleAutoStart: () -> Unit get() = callbacks.onToggleKeyless
    val onToggleSilence: () -> Unit get() = callbacks.onToggleSilence
    val onToggleVibrationSensor: () -> Unit get() = callbacks.onToggleVibration
    val onOpenWarmUpSheet: () -> Unit get() = callbacks.onOpenWarmUp
    val onRequestPowerSave: () -> Unit get() = callbacks.onRequestPowerSave
    val onToggleValetMode: () -> Unit get() = callbacks.onToggleValetMode
    val onToggleRemoteRf: () -> Unit get() = callbacks.onToggleRemoteRf

    val centerLabel: String
        get() = if (engineStarted) "MATIKAN" else "STARTER"

    val centerSubtitle: String
        get() = when {
            engineStarted -> "Mesin Hidup"
            ignitionOn -> "Siap • Tahan OFF"
            else -> "Nyalakan Mesin"
        }

    @get:DrawableRes
    val centerIconRes: Int
        get() = if (engineStarted) R.drawable.ic_hud_power_off else R.drawable.ic_motor_start

    fun onCenterClick() {
        if (engineStarted) {
            callbacks.onIgnitionOff()
        } else {
            callbacks.onDirectStart()
        }
    }

    val centerLongClick: (() -> Unit)?
        get() = {
            if (ignitionOn) {
                callbacks.onIgnitionOff()
            } else {
                callbacks.onToggleIgnition()
            }
        }
}

// ============================================================================
// CUSTOM AUTOMOTIVE SHAPES (CONCAVE CUTOUTS, WINGS, CHAMFERED HEX, ARCS)
// ============================================================================

private enum class CutoutCorner { BOTTOM_END, BOTTOM_START, TOP_END, TOP_START }

private fun quadrantCutoutShape(corner: CutoutCorner, cutoutFraction: Float = 0.30f): Shape =
    GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        val r = minOf(w, h) * 0.20f
        val cutX = w * cutoutFraction.coerceAtMost(0.32f)
        val cutY = h * 0.42f
        when (corner) {
            CutoutCorner.BOTTOM_END -> {
                moveTo(r, 0f)
                lineTo(w - r, 0f)
                quadraticTo(w, 0f, w, r)
                lineTo(w, h - cutY)
                cubicTo(w, h - cutY * 0.35f, w - cutX * 0.35f, h, w - cutX, h)
                lineTo(r, h)
                quadraticTo(0f, h, 0f, h - r)
                lineTo(0f, r)
                quadraticTo(0f, 0f, r, 0f)
            }
            CutoutCorner.BOTTOM_START -> {
                moveTo(r, 0f)
                lineTo(w - r, 0f)
                quadraticTo(w, 0f, w, r)
                lineTo(w, h - r)
                quadraticTo(w, h, w - r, h)
                lineTo(cutX, h)
                cubicTo(cutX * 0.35f, h, 0f, h - cutY * 0.35f, 0f, h - cutY)
                lineTo(0f, r)
                quadraticTo(0f, 0f, r, 0f)
            }
            CutoutCorner.TOP_END -> {
                moveTo(r, 0f)
                lineTo(w - cutX, 0f)
                cubicTo(w - cutX * 0.35f, 0f, w, cutY * 0.35f, w, cutY)
                lineTo(w, h - r)
                quadraticTo(w, h, w - r, h)
                lineTo(r, h)
                quadraticTo(0f, h, 0f, h - r)
                lineTo(0f, r)
                quadraticTo(0f, 0f, r, 0f)
            }
            CutoutCorner.TOP_START -> {
                moveTo(cutX, 0f)
                lineTo(w - r, 0f)
                quadraticTo(w, 0f, w, r)
                lineTo(w, h - r)
                quadraticTo(w, h, w - r, h)
                lineTo(r, h)
                quadraticTo(0f, h, 0f, h - r)
                lineTo(0f, cutY)
                cubicTo(0f, cutY * 0.35f, cutX * 0.35f, 0f, cutX, 0f)
            }
        }
        close()
    }

private fun curvedWingShape(isLeft: Boolean): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val r = minOf(w, h) * 0.18f
    if (isLeft) {
        moveTo(r, h * 0.04f)
        lineTo(w - r * 0.45f, h * 0.12f)
        quadraticTo(w, h * 0.14f, w - w * 0.04f, h * 0.24f)
        quadraticTo(w * 0.88f, h * 0.50f, w - w * 0.04f, h * 0.76f)
        quadraticTo(w, h * 0.86f, w - r * 0.45f, h * 0.88f)
        lineTo(r, h * 0.96f)
        quadraticTo(0f, h * 0.96f, 0f, h - r)
        lineTo(0f, r)
        quadraticTo(0f, h * 0.04f, r, h * 0.04f)
    } else {
        moveTo(r * 0.45f, h * 0.12f)
        lineTo(w - r, h * 0.04f)
        quadraticTo(w, h * 0.04f, w, r)
        lineTo(w, h - r)
        quadraticTo(w, h * 0.96f, w - r, h * 0.96f)
        lineTo(r * 0.45f, h * 0.88f)
        quadraticTo(0f, h * 0.86f, w * 0.04f, h * 0.76f)
        quadraticTo(w * 0.12f, h * 0.50f, w * 0.04f, h * 0.24f)
        quadraticTo(0f, h * 0.14f, r * 0.45f, h * 0.12f)
    }
    close()
}

private fun chamferedHexShape(chamferFraction: Float = 0.12f): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val c = minOf(w * chamferFraction, h * 0.24f)
    moveTo(c, 0f)
    lineTo(w - c, 0f)
    lineTo(w, c)
    lineTo(w, h - c)
    lineTo(w - c, h)
    lineTo(c, h)
    lineTo(0f, h - c)
    lineTo(0f, c)
    close()
}

private fun topArcPetalShape(isLeft: Boolean): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val r = minOf(w, h) * 0.22f
    if (isLeft) {
        moveTo(r * 1.15f, h * 0.16f)
        quadraticTo(w * 0.50f, 0f, w - r, 0f)
        quadraticTo(w, 0f, w, r)
        lineTo(w, h * 0.72f)
        cubicTo(w, h * 0.88f, w * 0.78f, h, w * 0.58f, h)
        lineTo(r, h)
        quadraticTo(0f, h, 0f, h - r)
        lineTo(0f, h * 0.34f)
        quadraticTo(0f, h * 0.20f, r * 1.15f, h * 0.16f)
    } else {
        moveTo(r, 0f)
        quadraticTo(w * 0.50f, 0f, w - r * 1.15f, h * 0.16f)
        quadraticTo(w, h * 0.20f, w, h * 0.34f)
        lineTo(w, h - r)
        quadraticTo(w, h, w - r, h)
        lineTo(w * 0.42f, h)
        cubicTo(w * 0.22f, h, 0f, h * 0.88f, 0f, h * 0.72f)
        lineTo(0f, r)
        quadraticTo(0f, 0f, r, 0f)
    }
    close()
}

// ============================================================================
// SHARED METALLIC CENTER START DIAL (1-BUTTON 3-STAGE MOTOR FLOW)
// ============================================================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MetallicCenterStartDial(
    actions: MotorCockpitBindings,
    palette: MotorCockpitPalette,
    dialSize: Dp = 140.dp,
    showTicks: Boolean = true,
    darkCenterOnLightMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val isDark = palette.isDark
    val amberGlow = Color(0xFFFF9800)
    val cyanGlow = Color(0xFF00E5FF)
    val redGlow = Color(0xFFF43F5E)

    val ringPrimary by animateColorAsState(
        targetValue = when {
            actions.engineStarted -> redGlow
            actions.ignitionOn -> amberGlow
            else -> cyanGlow
        },
        animationSpec = tween(220),
        label = "dial_ring_primary"
    )
    val ringSecondary by animateColorAsState(
        targetValue = when {
            actions.engineStarted -> amberGlow
            actions.ignitionOn -> cyanGlow
            else -> amberGlow.copy(alpha = 0.72f)
        },
        animationSpec = tween(220),
        label = "dial_ring_secondary"
    )
    val useDarkFace = isDark || darkCenterOnLightMode
    val lastDialTapAtMs = androidx.compose.runtime.remember { longArrayOf(0L) }

    Box(
        modifier = modifier
            .size(dialSize)
            .shadow(
                elevation = if (isDark) 16.dp else 10.dp,
                shape = CircleShape,
                ambientColor = ringPrimary.copy(alpha = 0.55f),
                spotColor = ringSecondary.copy(alpha = 0.55f)
            )
            .clip(CircleShape)
            .combinedClickable(
                onClick = {
                    val now = android.os.SystemClock.elapsedRealtime()
                    // Emergency stop (engineStarted) selalu instan; KONTAK -> STARTER dijaga 350ms anti-double-tap
                    if (actions.engineStarted || (now - lastDialTapAtMs[0]) >= 350L) {
                        lastDialTapAtMs[0] = now
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        actions.onCenterClick()
                    }
                },
                onLongClick = actions.centerLongClick?.let { lc ->
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        lc()
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // 1. Outer ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ringPrimary.copy(alpha = if (isDark) 0.34f else 0.22f),
                        ringSecondary.copy(alpha = if (isDark) 0.14f else 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // 2. Brushed metallic chrome bezel
            val bezelOuter = radius * 0.96f
            val bezelStroke = radius * 0.13f
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = if (isDark) {
                        listOf(
                            Color(0xFF94A3B8), Color(0xFF334155), Color(0xFFE2E8F0),
                            Color(0xFF475569), Color(0xFFCBD5E1), Color(0xFF1E293B), Color(0xFF94A3B8)
                        )
                    } else {
                        listOf(
                            Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFFFFFFFF),
                            Color(0xFFCBD5E1), Color(0xFF64748B), Color(0xFFF8FAFC), Color(0xFFE2E8F0)
                        )
                    },
                    center = center
                ),
                radius = bezelOuter - bezelStroke / 2f,
                center = center,
                style = Stroke(width = bezelStroke)
            )

            // 3. Radial instrument tick marks (like Mockup #2 & #7)
            if (showTicks) {
                val tickOuter = bezelOuter - bezelStroke * 0.15f
                val tickInner = bezelOuter - bezelStroke * 0.85f
                val tickCount = 36
                for (i in 0 until tickCount) {
                    val angleRad = (i * (360.0 / tickCount) - 90.0) * PI / 180.0
                    val isMajor = i % 3 == 0
                    val startR = if (isMajor) tickInner else (tickInner + tickOuter) * 0.52f
                    val p1 = Offset(
                        center.x + (cos(angleRad) * startR).toFloat(),
                        center.y + (sin(angleRad) * startR).toFloat()
                    )
                    val p2 = Offset(
                        center.x + (cos(angleRad) * tickOuter).toFloat(),
                        center.y + (sin(angleRad) * tickOuter).toFloat()
                    )
                    val tickColor = when {
                        i % 9 == 0 -> ringSecondary.copy(alpha = 0.9f)
                        isMajor -> ringPrimary.copy(alpha = 0.72f)
                        else -> Color(0xFF94A3B8).copy(alpha = 0.35f)
                    }
                    drawLine(
                        color = tickColor,
                        start = p1,
                        end = p2,
                        strokeWidth = if (isMajor) 2.2f else 1.2f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // 4. Recessed inner face
            val innerR = bezelOuter - bezelStroke
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (useDarkFace) {
                        listOf(Color(0xFF1C2736), Color(0xFF0E1520), Color(0xFF080D14))
                    } else {
                        listOf(Color(0xFFFFFFFF), Color(0xFFF1F5F9), Color(0xFFE2E8F0))
                    },
                    center = Offset(center.x, center.y - innerR * 0.25f),
                    radius = innerR * 1.25f
                ),
                radius = innerR,
                center = center
            )

            // 5. Dual neon glowing inner arc (amber + cyan)
            val arcR = innerR * 0.88f
            val arcRect = Rect(
                left = center.x - arcR,
                top = center.y - arcR,
                right = center.x + arcR,
                bottom = center.y + arcR
            )
            // Soft outer neon halo stroke
            drawArc(
                color = ringPrimary.copy(alpha = 0.30f),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = arcRect.topLeft,
                size = Size(arcRect.width, arcRect.height),
                style = Stroke(width = 11f, cap = StrokeCap.Round)
            )
            // Primary amber/red arc
            drawArc(
                color = ringPrimary,
                startAngle = 145f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = arcRect.topLeft,
                size = Size(arcRect.width, arcRect.height),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )
            // Counter cyan arc at bottom
            drawArc(
                color = ringSecondary,
                startAngle = 50f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = arcRect.topLeft,
                size = Size(arcRect.width, arcRect.height),
                style = Stroke(width = 3.8f, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Icon(
                painter = painterResource(id = actions.centerIconRes),
                contentDescription = actions.centerLabel,
                tint = when {
                    actions.engineStarted -> redGlow
                    actions.ignitionOn -> amberGlow
                    else -> cyanGlow
                },
                modifier = Modifier.size(if (dialSize >= 136.dp) 30.dp else 26.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = actions.centerLabel,
                fontFamily = ChakraPetchFamily,
                fontSize = if (dialSize >= 136.dp) 12.sp else 10.5.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (useDarkFace) Color(0xFFF8FAFC) else Color(0xFF0F172A),
                letterSpacing = 0.4.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = actions.centerSubtitle,
                fontSize = 8.5.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (actions.ignitionOn && !actions.engineStarted) {
                    if (useDarkFace) Color(0xFFFDE68A) else Color(0xFFB45309)
                } else {
                    if (useDarkFace) Color(0xFF94A3B8) else Color(0xFF475569)
                },
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ============================================================================
// SHARED REFERENCE CARDS (KEYLESS SWITCH BAR + COMPACT ACTION TILES)
// ============================================================================

@Composable
private fun ReferencePanelTile(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accent: Color,
    isActive: Boolean,
    palette: MotorCockpitPalette,
    shape: Shape = RoundedCornerShape(16.dp),
    onClick: () -> Unit,
    contentAlignment: Alignment = Alignment.Center,
    @Suppress("UNUSED_PARAMETER") contentPadding: Dp = 10.dp,
    modifier: Modifier = Modifier
) {
    val isDark = palette.isDark
    val isGlass = palette.isGlassMode
    val bgTop = when {
        isActive && isDark -> accent.copy(alpha = if (isGlass) 0.30f else 0.22f)
        isActive && !isDark -> accent.copy(alpha = if (isGlass) 0.24f else 0.14f)
        isDark -> if (isGlass) Color(0x800D1622) else Color(0xFF131D2B)
        else -> if (isGlass) Color(0xA6FFFFFF) else Color(0xFFFFFFFF)
    }
    val bgBottom = when {
        isActive && isDark -> if (isGlass) Color(0x8809101A) else Color(0xFF0E1723)
        isActive && !isDark -> accent.copy(alpha = if (isGlass) 0.14f else 0.06f)
        isDark -> if (isGlass) Color(0x78080E17) else Color(0xFF0C131D)
        else -> if (isGlass) Color(0x94F1F6FC) else Color(0xFFF5F8FC)
    }
    val borderColor = if (isActive) {
        accent.copy(alpha = if (isDark) 0.90f else 0.78f)
    } else {
        if (isDark) {
            if (isGlass) Color.White.copy(alpha = 0.20f) else Color(0xFF263549)
        } else {
            if (isGlass) Color(0xFF1E3A5F).copy(alpha = 0.20f) else Color(0xFFD7E2EE)
        }
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (isGlass) 0.dp else if (isActive) 8.dp else if (isDark) 3.dp else 2.dp,
                shape = shape,
                ambientColor = if (isActive) accent.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.25f),
                spotColor = if (isActive) accent.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp, vertical = 3.dp),
        contentAlignment = contentAlignment
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = if (isActive) accent else if (isDark) accent.copy(alpha = 0.85f) else Color(0xFF1E3A5F),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontFamily = ChakraPetchFamily,
                fontSize = 10.sp,
                lineHeight = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                maxLines = if (title.contains('\n')) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 8.5.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isActive) accent else if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MotorIgnitionSwitchBar(
    ignitionOn: Boolean,
    palette: MotorCockpitPalette,
    shape: Shape,
    onClick: () -> Unit
) {
    val isDark = palette.isDark
    val isGlass = palette.isGlassMode
    val accent = palette.neonAmber
    val bgTop = when {
        ignitionOn && isDark -> accent.copy(alpha = if (isGlass) 0.30f else 0.22f)
        ignitionOn && !isDark -> accent.copy(alpha = if (isGlass) 0.24f else 0.14f)
        isDark -> if (isGlass) Color(0x800D1622) else Color(0xFF131D2B)
        else -> if (isGlass) Color(0xA6FFFFFF) else Color(0xFFFFFFFF)
    }
    val bgBottom = when {
        ignitionOn && isDark -> if (isGlass) Color(0x8809101A) else Color(0xFF0E1723)
        ignitionOn && !isDark -> accent.copy(alpha = if (isGlass) 0.14f else 0.06f)
        isDark -> if (isGlass) Color(0x78080E17) else Color(0xFF0C131D)
        else -> if (isGlass) Color(0x94F1F6FC) else Color(0xFFF5F8FC)
    }
    val borderColor = if (ignitionOn) {
        accent.copy(alpha = if (isDark) 0.90f else 0.78f)
    } else if (isDark) {
        if (isGlass) Color.White.copy(alpha = 0.20f) else Color(0xFF263549)
    } else {
        if (isGlass) Color(0xFF1E3A5F).copy(alpha = 0.20f) else Color(0xFFD7E2EE)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .border(width = if (ignitionOn) 1.5.dp else 1.dp, color = borderColor, shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_dial_contact),
            contentDescription = "Kontak",
            tint = if (ignitionOn) accent else if (isDark) accent.copy(alpha = 0.85f) else Color(0xFF1E3A5F),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (ignitionOn) "KONTAK ON" else "KONTAK OFF",
            fontFamily = ChakraPetchFamily,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
            letterSpacing = 0.6.sp
        )
    }
}

/**
 * Grid 3x3 Aksi Harian Cepat Khusus Motor (Opsi A — 0 duplikat dengan Dial Starter Tengah):
 * Saklar Atas: KONTAK ON / OFF
 * Baris 1: CARI MOTOR | REMOTE RF | PEMANASAN
 * Baris 2: SENSOR GETAR | MODE SENYAP | MODE STANG
 * Baris 3: AUTO-START* | HEMAT DAYA* | MODE BENGKEL
 */
@Composable
private fun MotorDailyActionGrid3x3(
    actions: MotorCockpitBindings,
    palette: MotorCockpitPalette,
    tileShape: Shape = RoundedCornerShape(13.dp)
) {
    val autoStartEditable = !actions.engineStarted
    val autoStartLit = actions.keylessOn && autoStartEditable
    val powerSaveAllowed = !actions.ignitionOn && !actions.engineStarted

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Saklar Kunci Motor Khusus: KONTAK ON / OFF (0 duplikat dengan Dial Starter Tengah)
        MotorIgnitionSwitchBar(
            ignitionOn = actions.ignitionOn,
            palette = palette,
            shape = tileShape,
            onClick = { actions.callbacks.onToggleIgnition() }
        )

        // Baris 1: CARI MOTOR | REMOTE RF | PEMANASAN
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ReferencePanelTile(
                title = "CARI MOTOR",
                subtitle = "",
                iconRes = R.drawable.ic_act_find_bike,
                accent = palette.neonCyan,
                isActive = false,
                palette = palette,
                shape = tileShape,
                onClick = { actions.callbacks.onFindMotor() },
                modifier = Modifier
                    .weight(1f)
                    .height(39.dp)
            )
            ReferencePanelTile(
                title = "REMOTE RF",
                subtitle = "",
                iconRes = R.drawable.ic_util_rf,
                accent = palette.neonAmber,
                isActive = actions.remoteRfOn,
                palette = palette,
                shape = tileShape,
                onClick = actions.onToggleRemoteRf,
                modifier = Modifier
                    .weight(1f)
                    .height(39.dp)
            )
            ReferencePanelTile(
                title = if (actions.warmUpRunning) "PANAS ${actions.warmUpRemainingSeconds}d" else "PEMANASAN",
                subtitle = "",
                iconRes = R.drawable.ic_quick_warmup,
                accent = palette.neonAmber,
                isActive = actions.warmUpRunning,
                palette = palette,
                shape = tileShape,
                onClick = actions.onOpenWarmUpSheet,
                modifier = Modifier
                    .weight(1f)
                    .height(39.dp)
            )
        }

        // Baris 2: SENSOR GETAR | MODE SENYAP | MODE STANG
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ReferencePanelTile(
                title = "SENSOR GETAR",
                subtitle = "",
                iconRes = R.drawable.ic_act_shock,
                accent = palette.neonAmber,
                isActive = actions.vibOn,
                palette = palette,
                shape = tileShape,
                onClick = actions.onToggleVibrationSensor,
                modifier = Modifier
                    .weight(1f)
                    .height(39.dp)
            )
            ReferencePanelTile(
                title = "MODE SENYAP",
                subtitle = "",
                iconRes = R.drawable.ic_act_silent,
                accent = palette.neonRed,
                isActive = actions.silentOn,
                palette = palette,
                shape = tileShape,
                onClick = actions.onToggleSilence,
                modifier = Modifier
                    .weight(1f)
                    .height(39.dp)
            )
            ReferencePanelTile(
                title = "BUKA JOK",
                subtitle = "",
                iconRes = R.drawable.ic_act_seat,
                accent = palette.neonCyan,
                isActive = false,
                palette = palette,
                shape = tileShape,
                onClick = { actions.callbacks.onOpenSeat() },
                modifier = Modifier
                    .weight(1f)
                    .height(39.dp)
                    .alpha(if (actions.state.hasSeatActuator) 1f else 0.55f)
            )
        }

        // Baris 3: AUTO-START* | HEMAT DAYA* | MODE BENGKEL
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ReferencePanelTile(
                title = "AUTO-START",
                subtitle = "",
                iconRes = R.drawable.ic_act_autostart,
                accent = palette.neonCyan,
                isActive = autoStartLit,
                palette = palette,
                shape = tileShape,
                onClick = { if (autoStartEditable) actions.onToggleAutoStart() },
                modifier = Modifier
                    .weight(1f)
                    .height(39.dp)
                    .alpha(if (autoStartEditable) 1f else 0.45f)
            )
            ReferencePanelTile(
                title = "HEMAT DAYA",
                subtitle = "",
                iconRes = R.drawable.ic_act_batt_saver,
                accent = palette.neonRed,
                isActive = false,
                palette = palette,
                shape = tileShape,
                onClick = actions.onRequestPowerSave,
                modifier = Modifier
                    .weight(1f)
                    .height(39.dp)
                    .alpha(if (powerSaveAllowed) 1f else 0.45f)
            )
            ReferencePanelTile(
                title = "MODE BENGKEL",
                subtitle = "",
                iconRes = R.drawable.ic_util_workshop,
                accent = palette.neonGold,
                isActive = actions.valetOn,
                palette = palette,
                shape = tileShape,
                onClick = actions.onToggleValetMode,
                modifier = Modifier
                    .weight(1f)
                    .height(39.dp)
            )
        }
    }
}

// ============================================================================
// TEMA 1: SARAMA QUADRANT (Mockup #2 Dark + Light Mode #1)
// ============================================================================
@Composable
private fun SaramaQuadrantMotorCockpit(
    actions: MotorCockpitBindings,
    palette: MotorCockpitPalette
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(138.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ReferencePanelTile(
                    title = "MODE AMAN",
                    subtitle = if (actions.lockAman) "Proteksi Aktif" else "Kunci Alarm",
                    iconRes = R.drawable.ic_motor_antitheft,
                    accent = if (palette.isDark) palette.neonAmber else Color(0xFF06B6D4),
                    isActive = actions.lockAman,
                    palette = palette,
                    shape = quadrantCutoutShape(CutoutCorner.BOTTOM_END),
                    onClick = { actions.callbacks.onModeAman() },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
                Spacer(modifier = Modifier.width(108.dp))
                ReferencePanelTile(
                    title = "MODE NORMAL",
                    subtitle = if (!actions.lockAman) "Siap Jalan" else "Buka Kunci",
                    iconRes = R.drawable.ic_motor_ignition,
                    accent = palette.neonCyan,
                    isActive = !actions.lockAman,
                    palette = palette,
                    shape = quadrantCutoutShape(CutoutCorner.BOTTOM_START),
                    onClick = { actions.callbacks.onModeNormal() },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }

            MetallicCenterStartDial(
                actions = actions,
                palette = palette,
                dialSize = 138.dp,
                showTicks = true
            )
        }

        MotorDailyActionGrid3x3(
            actions = actions,
            palette = palette,
            tileShape = RoundedCornerShape(13.dp)
        )
    }
}

// ============================================================================
// TEMA 2: TURBINE WING (Mockup #7 Dark + Light Mode #3)
// ============================================================================
@Composable
private fun TurbineWingMotorCockpit(
    actions: MotorCockpitBindings,
    palette: MotorCockpitPalette
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ReferencePanelTile(
                    title = "MODE\nAMAN",
                    subtitle = if (actions.lockAman) "Aktif" else "",
                    iconRes = R.drawable.ic_motor_antitheft,
                    accent = palette.neonAmber,
                    isActive = actions.lockAman,
                    palette = palette,
                    shape = curvedWingShape(isLeft = true),
                    onClick = { actions.callbacks.onModeAman() },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
                Spacer(modifier = Modifier.width(114.dp))
                ReferencePanelTile(
                    title = "MODE\nNORMAL",
                    subtitle = if (!actions.lockAman) "Siap" else "",
                    iconRes = R.drawable.ic_motor_ignition,
                    accent = palette.neonCyan,
                    isActive = !actions.lockAman,
                    palette = palette,
                    shape = curvedWingShape(isLeft = false),
                    onClick = { actions.callbacks.onModeNormal() },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }

            MetallicCenterStartDial(
                actions = actions,
                palette = palette,
                dialSize = 132.dp,
                showTicks = true,
                darkCenterOnLightMode = true
            )
        }

        MotorDailyActionGrid3x3(
            actions = actions,
            palette = palette,
            tileShape = chamferedHexShape(0.11f)
        )
    }
}

// ============================================================================
// TEMA 3: HEXAGON ORBITAL (Cincin Radar Heksagon + Pod Keamanan Bawah Dial)
// ============================================================================
@Composable
private fun HexagonOrbitalMotorCockpit(
    actions: MotorCockpitBindings,
    palette: MotorCockpitPalette
) {
    val isDark = palette.isDark
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Glowing Hexagonal Orbital Ring framing the Center Metallic Dial
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outerR = size.minDimension * 0.48f
                val ringColor = palette.neonCyan.copy(alpha = if (isDark) 0.55f else 0.42f)
                val accentRing = palette.neonGreen.copy(alpha = if (isDark) 0.48f else 0.36f)

                // Outer hexagonal orbital frame
                val hexPath = Path().apply {
                    for (i in 0 until 6) {
                        val angle = (i * 60.0 - 30.0) * PI / 180.0
                        val px = cx + (outerR * 1.18f * cos(angle)).toFloat()
                        val py = cy + (outerR * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(
                    path = hexPath,
                    color = ringColor,
                    style = Stroke(width = 2.dp.toPx())
                )

                // Left & Right orbital radar arcs flanking the hexagon
                val arcR = outerR * 1.38f
                drawArc(
                    color = accentRing,
                    startAngle = 148f,
                    sweepAngle = 64f,
                    useCenter = false,
                    topLeft = Offset(cx - arcR, cy - arcR),
                    size = Size(arcR * 2f, arcR * 2f),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -32f,
                    sweepAngle = 64f,
                    useCenter = false,
                    topLeft = Offset(cx - arcR, cy - arcR),
                    size = Size(arcR * 2f, arcR * 2f),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            MetallicCenterStartDial(
                actions = actions,
                palette = palette,
                dialSize = 110.dp,
                showTicks = false
            )
        }

        // Twin chamfered hexagonal security pods directly below the orbital dial
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ReferencePanelTile(
                title = "MODE AMAN",
                subtitle = if (actions.lockAman) "Aktif" else "Kunci",
                iconRes = R.drawable.ic_motor_antitheft,
                accent = palette.neonCyan,
                isActive = actions.lockAman,
                palette = palette,
                shape = chamferedHexShape(0.14f),
                onClick = { actions.callbacks.onModeAman() },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            ReferencePanelTile(
                title = "MODE NORMAL",
                subtitle = if (!actions.lockAman) "Siap" else "Buka",
                iconRes = R.drawable.ic_motor_ignition,
                accent = palette.neonGreen,
                isActive = !actions.lockAman,
                palette = palette,
                shape = chamferedHexShape(0.14f),
                onClick = { actions.callbacks.onModeNormal() },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }

        MotorDailyActionGrid3x3(
            actions = actions,
            palette = palette,
            tileShape = chamferedHexShape(0.10f)
        )
    }
}

// ============================================================================
// TEMA 4: CHRONO CONSOLE (Mockup #9 Dark — Carbon Dashboard 3-Pod + Console)
// ============================================================================
@Composable
private fun ChronoConsoleMotorCockpit(
    actions: MotorCockpitBindings,
    palette: MotorCockpitPalette
) {
    val isDark = palette.isDark
    val consoleShape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Unified Dashboard Bar with Left/Right LED Wings + Center Dial
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp)
                    .clip(consoleShape)
                    .background(
                        when {
                            palette.isGlassMode && isDark -> Color(0x660E1621)
                            palette.isGlassMode -> Color(0x88EBF2FA)
                            isDark -> Color(0xFF0E1621)
                            else -> Color(0xFFEBF2FA)
                        }
                    )
                    .border(
                        1.dp,
                        if (isDark) Color(0xFF28384D) else Color(0xFFCBD8E6),
                        consoleShape
                    )
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ReferencePanelTile(
                    title = "MODE AMAN",
                    subtitle = if (actions.lockAman) "Aktif" else "Kunci",
                    iconRes = R.drawable.ic_motor_antitheft,
                    accent = palette.neonCyan,
                    isActive = actions.lockAman,
                    palette = palette,
                    shape = RoundedCornerShape(14.dp),
                    onClick = { actions.callbacks.onModeAman() },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
                Spacer(modifier = Modifier.width(116.dp))
                ReferencePanelTile(
                    title = "MODE NORMAL",
                    subtitle = if (!actions.lockAman) "Siap" else "Buka",
                    iconRes = R.drawable.ic_motor_ignition,
                    accent = palette.neonGreen,
                    isActive = !actions.lockAman,
                    palette = palette,
                    shape = RoundedCornerShape(14.dp),
                    onClick = { actions.callbacks.onModeNormal() },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }

            MetallicCenterStartDial(
                actions = actions,
                palette = palette,
                dialSize = 132.dp,
                showTicks = true
            )
        }

        MotorDailyActionGrid3x3(
            actions = actions,
            palette = palette,
            tileShape = RoundedCornerShape(13.dp)
        )
    }
}

// ============================================================================
// TEMA 5: CYBER ARC HUD (Mockup #1 & #3 Dark — Twin Top Arcs + Big Dial)
// ============================================================================
@Composable
private fun CyberArcHudMotorCockpit(
    actions: MotorCockpitBindings,
    palette: MotorCockpitPalette
) {
    val isDark = palette.isDark
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Twin Top Arcs directly above the oversized Start Dial
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ReferencePanelTile(
                title = "MODE AMAN",
                subtitle = if (actions.lockAman) "AKTIF" else "Kunci",
                iconRes = R.drawable.ic_motor_antitheft,
                accent = palette.neonCyan,
                isActive = actions.lockAman,
                palette = palette,
                shape = topArcPetalShape(isLeft = true),
                onClick = { actions.callbacks.onModeAman() },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            ReferencePanelTile(
                title = "MODE NORMAL",
                subtitle = if (!actions.lockAman) "SIAP" else "Buka",
                iconRes = R.drawable.ic_motor_ignition,
                accent = palette.neonGreen,
                isActive = !actions.lockAman,
                palette = palette,
                shape = topArcPetalShape(isLeft = false),
                onClick = { actions.callbacks.onModeNormal() },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }

        // Compact Center Dial flanked by subtle glowing HUD side fins (Mockup #3)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            ) {
                val cy = size.height / 2f
                val cx = size.width / 2f
                val finColor = palette.neonCyan.copy(alpha = if (isDark) 0.55f else 0.40f)
                // Left & Right HUD horizontal rays
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, finColor)),
                    start = Offset(12f, cy),
                    end = Offset(cx - 100f, cy),
                    strokeWidth = 3f
                )
                drawLine(
                    brush = Brush.horizontalGradient(listOf(finColor, Color.Transparent)),
                    start = Offset(cx + 100f, cy),
                    end = Offset(size.width - 12f, cy),
                    strokeWidth = 3f
                )
                // Left & Right curved bracket arcs
                val arcSpan = 76f
                drawArc(
                    color = finColor,
                    startAngle = 140f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx - 175f, cy - arcSpan),
                    size = Size(arcSpan * 2f, arcSpan * 2f),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = finColor,
                    startAngle = -40f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx + 175f - arcSpan * 2f, cy - arcSpan),
                    size = Size(arcSpan * 2f, arcSpan * 2f),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
            }

            MetallicCenterStartDial(
                actions = actions,
                palette = palette,
                dialSize = 114.dp,
                showTicks = true
            )
        }

        MotorDailyActionGrid3x3(
            actions = actions,
            palette = palette,
            tileShape = RoundedCornerShape(13.dp)
        )
    }
}

// ============================================================================
// TEMA 6: TACTICAL SHIELD (Split Asimetris: Dial Kiri + Keamanan Tumpuk Kanan)
// ============================================================================
@Composable
private fun TacticalShieldMotorCockpit(
    actions: MotorCockpitBindings,
    palette: MotorCockpitPalette
) {
    val isDark = palette.isDark
    val bracketColor = palette.neonCyan.copy(alpha = if (isDark) 0.55f else 0.42f)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Left: Oversized Dial framed by tactical corner reticle brackets
            Box(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pad = 4.dp.toPx()
                    val arm = 18.dp.toPx()
                    val stroke = 2.2.dp.toPx()
                    // Top-left bracket
                    drawLine(bracketColor, Offset(pad, pad + arm), Offset(pad, pad), stroke, StrokeCap.Round)
                    drawLine(bracketColor, Offset(pad, pad), Offset(pad + arm, pad), stroke, StrokeCap.Round)
                    // Top-right bracket
                    drawLine(bracketColor, Offset(size.width - pad - arm, pad), Offset(size.width - pad, pad), stroke, StrokeCap.Round)
                    drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad, pad + arm), stroke, StrokeCap.Round)
                    // Bottom-left bracket
                    drawLine(bracketColor, Offset(pad, size.height - pad - arm), Offset(pad, size.height - pad), stroke, StrokeCap.Round)
                    drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad + arm, size.height - pad), stroke, StrokeCap.Round)
                    // Bottom-right bracket
                    drawLine(bracketColor, Offset(size.width - pad - arm, size.height - pad), Offset(size.width - pad, size.height - pad), stroke, StrokeCap.Round)
                    drawLine(bracketColor, Offset(size.width - pad, size.height - pad - arm), Offset(size.width - pad, size.height - pad), stroke, StrokeCap.Round)
                }

                MetallicCenterStartDial(
                    actions = actions,
                    palette = palette,
                    dialSize = 138.dp,
                    showTicks = true
                )
            }

            // Right: Vertically stacked MODE AMAN & MODE NORMAL tactical shields
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ReferencePanelTile(
                    title = "MODE AMAN",
                    subtitle = if (actions.lockAman) "TERKUNCI" else "Kunci Alarm",
                    iconRes = R.drawable.ic_motor_antitheft,
                    accent = palette.neonRed,
                    isActive = actions.lockAman,
                    palette = palette,
                    shape = chamferedHexShape(0.14f),
                    onClick = { actions.callbacks.onModeAman() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                ReferencePanelTile(
                    title = "MODE NORMAL",
                    subtitle = if (!actions.lockAman) "SIAP JALAN" else "Buka Kunci",
                    iconRes = R.drawable.ic_motor_ignition,
                    accent = palette.neonCyan,
                    isActive = !actions.lockAman,
                    palette = palette,
                    shape = chamferedHexShape(0.14f),
                    onClick = { actions.callbacks.onModeNormal() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }

        MotorDailyActionGrid3x3(
            actions = actions,
            palette = palette,
            tileShape = chamferedHexShape(0.12f)
        )
    }
}


@androidx.compose.ui.tooling.preview.Preview(name = "Motor Quadrant - Dark", showBackground = true)
@Composable
private fun MotorQuadrantDarkPreview() {
    com.sarama.motor.ui.theme.WifiMotorTheme(
        darkTheme = true,
        isCarMode = false,
        motorTheme = MotorCockpitTheme.MOTOSPORT_CYAN
    ) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(12.dp)
        ) {
            MotorReferenceCockpitSection(
                motorTheme = MotorCockpitTheme.MOTOSPORT_CYAN,
                state = MotorCockpitState(hasSeatActuator = true, ignitionOn = false, lockModeAman = true),
                palette = MotorCockpitPalette(
                    isDark = true,
                    neonCyan = Color(0xFF00E5FF),
                    neonAmber = Color(0xFFFF9800),
                    neonGreen = Color(0xFF10B981),
                    neonRed = Color(0xFFF43F5E),
                    neonGold = Color(0xFFFACC15)
                ),
                callbacks = noopMotorCallbacks()
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Motor Quadrant - Light", showBackground = true)
@Composable
private fun MotorQuadrantLightPreview() {
    com.sarama.motor.ui.theme.WifiMotorTheme(
        darkTheme = false,
        isCarMode = false,
        motorTheme = MotorCockpitTheme.MOTOSPORT_CYAN
    ) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(12.dp)
        ) {
            MotorReferenceCockpitSection(
                motorTheme = MotorCockpitTheme.MOTOSPORT_CYAN,
                state = MotorCockpitState(ignitionOn = true, lockModeAman = false),
                palette = MotorCockpitPalette(
                    isDark = false,
                    neonCyan = Color(0xFF007791),
                    neonAmber = Color(0xFFB45309),
                    neonGreen = Color(0xFF047857),
                    neonRed = Color(0xFFDC2626),
                    neonGold = Color(0xFFA16207)
                ),
                callbacks = noopMotorCallbacks()
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Motor Tactical Split - Dark", showBackground = true)
@Composable
private fun MotorTacticalDarkPreview() {
    com.sarama.motor.ui.theme.WifiMotorTheme(
        darkTheme = true,
        isCarMode = false,
        motorTheme = MotorCockpitTheme.RETRO_STREET_VOLT
    ) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(12.dp)
        ) {
            MotorReferenceCockpitSection(
                motorTheme = MotorCockpitTheme.RETRO_STREET_VOLT,
                state = MotorCockpitState(ignitionOn = true, engineStartedInCycle = true, lockModeAman = false),
                palette = MotorCockpitPalette(
                    isDark = true,
                    neonCyan = Color(0xFF00E5FF),
                    neonAmber = Color(0xFFFF9800),
                    neonGreen = Color(0xFF10B981),
                    neonRed = Color(0xFFF43F5E),
                    neonGold = Color(0xFFFACC15)
                ),
                callbacks = noopMotorCallbacks()
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Motor Tactical Split - Light", showBackground = true)
@Composable
private fun MotorTacticalLightPreview() {
    com.sarama.motor.ui.theme.WifiMotorTheme(
        darkTheme = false,
        isCarMode = false,
        motorTheme = MotorCockpitTheme.RETRO_STREET_VOLT
    ) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(12.dp)
        ) {
            MotorReferenceCockpitSection(
                motorTheme = MotorCockpitTheme.RETRO_STREET_VOLT,
                state = MotorCockpitState(ignitionOn = false, lockModeAman = true),
                palette = MotorCockpitPalette(
                    isDark = false,
                    neonCyan = Color(0xFF007791),
                    neonAmber = Color(0xFFB45309),
                    neonGreen = Color(0xFF047857),
                    neonRed = Color(0xFFDC2626),
                    neonGold = Color(0xFFA16207)
                ),
                callbacks = noopMotorCallbacks()
            )
        }
    }
}

private fun noopMotorCallbacks() = MotorCockpitCallbacks(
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
    onToggleKeyless = {}
)
