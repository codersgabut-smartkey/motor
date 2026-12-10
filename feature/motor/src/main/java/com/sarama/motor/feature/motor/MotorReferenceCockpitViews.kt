package com.sarama.motor.feature.motor

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    val hasSeat: Boolean get() = state.hasSeatActuator
    val ignitionOn: Boolean get() = state.ignitionOn
    val engineStarted: Boolean get() = state.engineStartedInCycle
    val lockAman: Boolean get() = state.lockModeAman
    val keylessOn: Boolean get() = state.keylessAutoStartOn
    val vibOn: Boolean get() = state.vibrationSensorOn
    val silentOn: Boolean get() = state.silenceModeOn
    val warmUpRunning: Boolean get() = state.warmUpRunning
    val warmUpRemainingSeconds: Int get() = state.warmUpRemainingSeconds
    val onToggleAutoStart: () -> Unit get() = callbacks.onToggleKeyless
    val onToggleSilence: () -> Unit get() = callbacks.onToggleSilence
    val onToggleVibrationSensor: () -> Unit get() = callbacks.onToggleVibration
    val onOpenWarmUpSheet: () -> Unit get() = callbacks.onOpenWarmUp

    val centerLabel: String
        get() = when {
            engineStarted -> "MATIKAN"
            ignitionOn -> "STARTER"
            else -> "KONTAK"
        }

    val centerSubtitle: String
        get() = when {
            engineStarted -> "Mesin Hidup"
            ignitionOn -> "Tahan: Matikan"
            else -> "Tekan Nyala"
        }

    @get:DrawableRes
    val centerIconRes: Int
        get() = when {
            engineStarted -> R.drawable.ic_hud_power_off
            ignitionOn -> R.drawable.ic_motor_start
            else -> R.drawable.ic_motor_ignition
        }

    fun onCenterClick() {
        when {
            engineStarted -> callbacks.onIgnitionOff()
            ignitionOn -> callbacks.onDirectStart()
            else -> callbacks.onToggleIgnition()
        }
    }

    val centerLongClick: (() -> Unit)?
        get() = if (ignitionOn && !engineStarted) {
            { callbacks.onIgnitionOff() }
        } else {
            null
        }

    val secondaryRightTitle: String get() = if (hasSeat) "Buka Jok" else "Mode Stang"
    val secondaryRightSub: String get() = if (hasSeat) "Kunci Bagasi" else "Layar Lega"
    @get:DrawableRes
    val secondaryRightIcon: Int get() = if (hasSeat) R.drawable.ic_motor_seat_open else R.drawable.ic_motor_glove
    fun onSecondaryRightClick() {
        if (hasSeat) callbacks.onOpenSeat() else callbacks.onToggleGloveMode()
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
            else -> amberGlow
        },
        animationSpec = tween(220),
        label = "dial_ring_primary"
    )
    val ringSecondary by animateColorAsState(
        targetValue = when {
            actions.engineStarted -> amberGlow
            actions.ignitionOn -> cyanGlow
            else -> cyanGlow
        },
        animationSpec = tween(220),
        label = "dial_ring_secondary"
    )
    val useDarkFace = isDark || darkCenterOnLightMode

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
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    actions.onCenterClick()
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
                tint = if (actions.engineStarted) redGlow else amberGlow,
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
    val bgTop = when {
        isActive && isDark -> accent.copy(alpha = 0.22f)
        isActive && !isDark -> accent.copy(alpha = 0.14f)
        isDark -> Color(0xFF131D2B)
        else -> Color(0xFFFFFFFF)
    }
    val bgBottom = when {
        isActive && isDark -> Color(0xFF0E1723)
        isActive && !isDark -> accent.copy(alpha = 0.06f)
        isDark -> Color(0xFF0C131D)
        else -> Color(0xFFF5F8FC)
    }
    val borderColor = if (isActive) {
        accent.copy(alpha = if (isDark) 0.85f else 0.72f)
    } else {
        if (isDark) Color(0xFF263549) else Color(0xFFD7E2EE)
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (isActive) 8.dp else if (isDark) 3.dp else 2.dp,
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
            .padding(horizontal = 6.dp, vertical = 5.dp),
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
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontFamily = ChakraPetchFamily,
                fontSize = 10.5.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                maxLines = 2,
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
private fun ReferenceKeylessToggleCard(
    keylessOn: Boolean,
    palette: MotorCockpitPalette,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = palette.isDark
    val accent = palette.neonCyan
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (keylessOn) accent.copy(alpha = 0.55f) else if (isDark) Color(0xFF263549) else Color(0xFFD7E2EE),
                shape = shape
            )
            .clip(shape)
            .clickable(onClick = onToggle),
        shape = shape,
        color = if (isDark) Color(0xFF111A26) else Color(0xFFFFFFFF),
        shadowElevation = if (isDark) 3.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = if (isDark) 0.16f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_motor_radar),
                    contentDescription = "Sensor Dekat",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SENSOR DEKAT (OTOMATIS)",
                    fontFamily = ChakraPetchFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (keylessOn) "Aktif • Otomatis saat mendekat" else "Nonaktif • Kontrol manual",
                    fontSize = 9.5.sp,
                    color = if (keylessOn) accent else if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Switch(
                checked = keylessOn,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = accent
                )
            )
        }
    }
}

@Composable
private fun ReferenceFooterPairRow(
    actions: MotorCockpitBindings,
    palette: MotorCockpitPalette,
    shape: Shape = RoundedCornerShape(14.dp)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ReferenceHorizontalPill(
            title = "Pemanasan",
            subtitle = if (actions.warmUpRunning) "Aktif ${actions.warmUpRemainingSeconds} dtk" else "Timer Mesin",
            iconRes = R.drawable.ic_cockpit_warmup,
            accent = palette.neonAmber,
            isActive = actions.warmUpRunning,
            palette = palette,
            shape = shape,
            onClick = actions.onOpenWarmUpSheet,
            modifier = Modifier.weight(1f)
        )
        ReferenceHorizontalPill(
            title = "Sensor Getar",
            subtitle = if (actions.vibOn) "Aktif" else "Nonaktif",
            iconRes = R.drawable.ic_motor_shake,
            accent = if (actions.vibOn) palette.neonRed else palette.neonGold,
            isActive = actions.vibOn,
            palette = palette,
            shape = shape,
            onClick = actions.onToggleVibrationSensor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ReferenceHorizontalPill(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accent: Color,
    isActive: Boolean,
    palette: MotorCockpitPalette,
    shape: Shape = RoundedCornerShape(14.dp),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = palette.isDark
    Surface(
        modifier = modifier
            .border(
                width = if (isActive) 1.4.dp else 1.dp,
                color = if (isActive) accent.copy(alpha = 0.72f) else if (isDark) Color(0xFF263549) else Color(0xFFD7E2EE),
                shape = shape
            )
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = when {
            isActive && isDark -> accent.copy(alpha = 0.15f)
            isActive && !isDark -> accent.copy(alpha = 0.10f)
            isDark -> Color(0xFF111A26)
            else -> Color(0xFFFFFFFF)
        },
        shadowElevation = if (isDark) 2.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = if (isActive) accent else if (isDark) accent.copy(alpha = 0.85f) else Color(0xFF1E3A5F),
                modifier = Modifier.size(19.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = ChakraPetchFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 9.sp,
                    color = if (isActive) accent else if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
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
                .height(182.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReferencePanelTile(
                        title = "CARI MOTOR",
                        subtitle = "Bunyi & Radar",
                        iconRes = R.drawable.ic_motor_radar,
                        accent = palette.neonCyan,
                        isActive = false,
                        palette = palette,
                        shape = quadrantCutoutShape(CutoutCorner.TOP_END),
                        onClick = { actions.callbacks.onFindMotor() },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                    ReferencePanelTile(
                        title = actions.secondaryRightTitle.uppercase(),
                        subtitle = actions.secondaryRightSub,
                        iconRes = actions.secondaryRightIcon,
                        accent = palette.neonGreen,
                        isActive = false,
                        palette = palette,
                        shape = quadrantCutoutShape(CutoutCorner.TOP_START),
                        onClick = actions::onSecondaryRightClick,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                }
            }

            MetallicCenterStartDial(
                actions = actions,
                palette = palette,
                dialSize = 138.dp,
                showTicks = true
            )
        }

        ReferenceFooterPairRow(actions = actions, palette = palette)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ReferenceHorizontalPill(
                title = "Mode Senyap",
                subtitle = if (actions.silentOn) "Senyap" else "Bersuara",
                iconRes = R.drawable.ic_car_siren,
                accent = palette.neonGreen,
                isActive = actions.silentOn,
                palette = palette,
                onClick = actions.onToggleSilence,
                modifier = Modifier.weight(1f)
            )
            ReferenceHorizontalPill(
                title = "Sensor Dekat",
                subtitle = if (actions.keylessOn) "Aktif" else "Manual",
                iconRes = R.drawable.ic_motor_radar,
                accent = palette.neonCyan,
                isActive = actions.keylessOn,
                palette = palette,
                onClick = actions.onToggleAutoStart,
                modifier = Modifier.weight(1f)
            )
        }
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
                .height(134.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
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
                Spacer(modifier = Modifier.width(126.dp))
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
                dialSize = 148.dp,
                showTicks = true,
                darkCenterOnLightMode = true
            )
        }

        // 2x2 Chamfered Hexagonal Controls (like Mockup #7)
        val hexShape = chamferedHexShape()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ReferencePanelTile(
                title = "CARI MOTOR",
                subtitle = "Bunyi & Radar",
                iconRes = R.drawable.ic_motor_radar,
                accent = palette.neonCyan,
                isActive = false,
                palette = palette,
                shape = hexShape,
                onClick = { actions.callbacks.onFindMotor() },
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
            )
            ReferencePanelTile(
                title = actions.secondaryRightTitle.uppercase(),
                subtitle = actions.secondaryRightSub,
                iconRes = actions.secondaryRightIcon,
                accent = palette.neonAmber,
                isActive = false,
                palette = palette,
                shape = hexShape,
                onClick = actions::onSecondaryRightClick,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ReferencePanelTile(
                title = "PEMANASAN",
                subtitle = if (actions.warmUpRunning) "Aktif ${actions.warmUpRemainingSeconds} dtk" else "Timer Mesin",
                iconRes = R.drawable.ic_cockpit_warmup,
                accent = palette.neonGold,
                isActive = actions.warmUpRunning,
                palette = palette,
                shape = hexShape,
                onClick = actions.onOpenWarmUpSheet,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
            )
            ReferencePanelTile(
                title = "SENSOR GETAR",
                subtitle = if (actions.vibOn) "Alarm Aktif" else "Nonaktif",
                iconRes = R.drawable.ic_motor_shake,
                accent = palette.neonRed,
                isActive = actions.vibOn,
                palette = palette,
                shape = hexShape,
                onClick = actions.onToggleVibrationSensor,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
            )
        }

        ReferenceKeylessToggleCard(
            keylessOn = actions.keylessOn,
            palette = palette,
            onToggle = actions.onToggleAutoStart
        )
    }
}

// ============================================================================
// TEMA 3: HEXAGON ORBITAL (Mockup #5 Dark — 6-Petal Radial Hub)
// ============================================================================
@Composable
private fun HexagonOrbitalMotorCockpit(
    actions: MotorCockpitBindings,
    palette: MotorCockpitPalette
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Top 2 curved petals: Mode Aman & Mode Normal
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ReferencePanelTile(
                title = "MODE AMAN",
                subtitle = if (actions.lockAman) "Aktif" else "Kunci",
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
                subtitle = if (!actions.lockAman) "Siap" else "Buka",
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

        // Middle 2 side petals + Center Metallic Dial
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(98.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ReferencePanelTile(
                    title = "CARI\nMOTOR",
                    subtitle = "",
                    iconRes = R.drawable.ic_motor_radar,
                    accent = palette.neonCyan,
                    isActive = false,
                    palette = palette,
                    shape = curvedWingShape(isLeft = true),
                    onClick = { actions.callbacks.onFindMotor() },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
                Spacer(modifier = Modifier.width(126.dp))
                ReferencePanelTile(
                    title = if (actions.hasSeat) "BUKA\nJOK" else "MODE\nSTANG",
                    subtitle = "",
                    iconRes = actions.secondaryRightIcon,
                    accent = palette.neonAmber,
                    isActive = false,
                    palette = palette,
                    shape = curvedWingShape(isLeft = false),
                    onClick = actions::onSecondaryRightClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }

            MetallicCenterStartDial(
                actions = actions,
                palette = palette,
                dialSize = 138.dp,
                showTicks = false
            )
        }

        // Bottom 2 petals: Pemanasan & Sensor Getar
        ReferenceFooterPairRow(
            actions = actions,
            palette = palette,
            shape = chamferedHexShape(0.10f)
        )

        ReferenceKeylessToggleCard(
            keylessOn = actions.keylessOn,
            palette = palette,
            onToggle = actions.onToggleAutoStart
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
                .height(130.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp)
                    .clip(consoleShape)
                    .background(if (isDark) Color(0xFF0E1621) else Color(0xFFEBF2FA))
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
                Spacer(modifier = Modifier.width(126.dp))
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
                dialSize = 142.dp,
                showTicks = true
            )
        }

        // Framed 2x2 Console Box (like Mockup #9)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (isDark) Color(0xFF233245) else Color(0xFFD5E1EE),
                    RoundedCornerShape(18.dp)
                ),
            shape = RoundedCornerShape(18.dp),
            color = if (isDark) Color(0xFF0E1621) else Color(0xFFF6F9FD)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReferenceHorizontalPill(
                        title = "Cari Motor",
                        subtitle = "Bunyi & Radar",
                        iconRes = R.drawable.ic_motor_radar,
                        accent = palette.neonCyan,
                        isActive = false,
                        palette = palette,
                        onClick = { actions.callbacks.onFindMotor() },
                        modifier = Modifier.weight(1f)
                    )
                    ReferenceHorizontalPill(
                        title = actions.secondaryRightTitle,
                        subtitle = actions.secondaryRightSub,
                        iconRes = actions.secondaryRightIcon,
                        accent = palette.neonAmber,
                        isActive = false,
                        palette = palette,
                        onClick = actions::onSecondaryRightClick,
                        modifier = Modifier.weight(1f)
                    )
                }
                ReferenceFooterPairRow(actions = actions, palette = palette)
            }
        }

        // Signature Bottom Accent Pill (Mode Senyap + Sensor Dekat)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ReferenceHorizontalPill(
                title = "Mode Senyap",
                subtitle = if (actions.silentOn) "Senyap" else "Bersuara",
                iconRes = R.drawable.ic_car_siren,
                accent = palette.neonRed,
                isActive = actions.silentOn,
                palette = palette,
                onClick = actions.onToggleSilence,
                modifier = Modifier.weight(1f)
            )
            ReferenceHorizontalPill(
                title = "Sensor Dekat",
                subtitle = if (actions.keylessOn) "Aktif" else "Manual",
                iconRes = R.drawable.ic_motor_radar,
                accent = palette.neonCyan,
                isActive = actions.keylessOn,
                palette = palette,
                onClick = actions.onToggleAutoStart,
                modifier = Modifier.weight(1f)
            )
        }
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

        // Oversized Center Dial flanked by subtle glowing HUD side fins (Mockup #3)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(158.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val cy = size.height / 2f
                val cx = size.width / 2f
                val finColor = palette.neonCyan.copy(alpha = if (isDark) 0.55f else 0.40f)
                // Left & Right HUD horizontal rays
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, finColor)),
                    start = Offset(12f, cy),
                    end = Offset(cx - 120f, cy),
                    strokeWidth = 3f
                )
                drawLine(
                    brush = Brush.horizontalGradient(listOf(finColor, Color.Transparent)),
                    start = Offset(cx + 120f, cy),
                    end = Offset(size.width - 12f, cy),
                    strokeWidth = 3f
                )
                // Left & Right curved bracket arcs
                val arcSpan = 96f
                drawArc(
                    color = finColor,
                    startAngle = 140f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx - 210f, cy - arcSpan),
                    size = Size(arcSpan * 2f, arcSpan * 2f),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = finColor,
                    startAngle = -40f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx + 210f - arcSpan * 2f, cy - arcSpan),
                    size = Size(arcSpan * 2f, arcSpan * 2f),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
            }

            MetallicCenterStartDial(
                actions = actions,
                palette = palette,
                dialSize = 152.dp,
                showTicks = true
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ReferenceHorizontalPill(
                title = "Cari Motor",
                subtitle = "Bunyi & Radar",
                iconRes = R.drawable.ic_motor_radar,
                accent = palette.neonCyan,
                isActive = false,
                palette = palette,
                onClick = { actions.callbacks.onFindMotor() },
                modifier = Modifier.weight(1f)
            )
            ReferenceHorizontalPill(
                title = actions.secondaryRightTitle,
                subtitle = actions.secondaryRightSub,
                iconRes = actions.secondaryRightIcon,
                accent = palette.neonAmber,
                isActive = false,
                palette = palette,
                onClick = actions::onSecondaryRightClick,
                modifier = Modifier.weight(1f)
            )
        }

        ReferenceFooterPairRow(actions = actions, palette = palette)
        ReferenceKeylessToggleCard(
            keylessOn = actions.keylessOn,
            palette = palette,
            onToggle = actions.onToggleAutoStart
        )
    }
}

// ============================================================================
// TEMA 6: TACTICAL SHIELD (Mockup #11 & #8 Dark — Tall Neon Cutout Shields)
// ============================================================================
@Composable
private fun TacticalShieldMotorCockpit(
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
                .height(232.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.15f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReferencePanelTile(
                        title = "MODE AMAN",
                        subtitle = if (actions.lockAman) "TERKUNCI" else "Kunci",
                        iconRes = R.drawable.ic_motor_antitheft,
                        accent = palette.neonRed,
                        isActive = actions.lockAman,
                        palette = palette,
                        shape = quadrantCutoutShape(CutoutCorner.BOTTOM_END, cutoutFraction = 0.46f),
                        onClick = { actions.callbacks.onModeAman() },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                    ReferencePanelTile(
                        title = "MODE NORMAL",
                        subtitle = if (!actions.lockAman) "TERBUKA" else "Buka",
                        iconRes = R.drawable.ic_motor_ignition,
                        accent = palette.neonCyan,
                        isActive = !actions.lockAman,
                        palette = palette,
                        shape = quadrantCutoutShape(CutoutCorner.BOTTOM_START, cutoutFraction = 0.46f),
                        onClick = { actions.callbacks.onModeNormal() },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.95f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReferencePanelTile(
                        title = "CARI MOTOR",
                        subtitle = "Bunyi",
                        iconRes = R.drawable.ic_motor_radar,
                        accent = palette.neonGold,
                        isActive = false,
                        palette = palette,
                        shape = quadrantCutoutShape(CutoutCorner.TOP_END, cutoutFraction = 0.46f),
                        onClick = { actions.callbacks.onFindMotor() },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                    ReferencePanelTile(
                        title = actions.secondaryRightTitle.uppercase(),
                        subtitle = actions.secondaryRightSub,
                        iconRes = actions.secondaryRightIcon,
                        accent = palette.neonGreen,
                        isActive = false,
                        palette = palette,
                        shape = quadrantCutoutShape(CutoutCorner.TOP_START, cutoutFraction = 0.46f),
                        onClick = actions::onSecondaryRightClick,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                }
            }

            MetallicCenterStartDial(
                actions = actions,
                palette = palette,
                dialSize = 136.dp,
                showTicks = false
            )
        }

        ReferenceFooterPairRow(actions = actions, palette = palette)
        ReferenceKeylessToggleCard(
            keylessOn = actions.keylessOn,
            palette = palette,
            onToggle = actions.onToggleAutoStart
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
                state = MotorCockpitState(hasSeatActuator = true, ignitionOn = true, lockModeAman = false),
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
