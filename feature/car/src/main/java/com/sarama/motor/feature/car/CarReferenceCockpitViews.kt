package com.sarama.motor.feature.car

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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.sarama.motor.ui.theme.CarCockpitTheme
import com.sarama.motor.ui.theme.ChakraPetchFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ============================================================================
// 6 FLAGSHIP BIKORA CAR PRO COCKPIT THEMES (DARK + LIGHT MODE, PCB V4.3 X3)
// ============================================================================
// 1. EXECUTIVE_CHAMPAGNE -> Quadrant Executive (4-Kuadran + Dial Krom)
// 2. GT_GRAND_TOURER     -> Turbine GT Wing    (Sayap Kiri-Kanan + Hex Grid)
// 3. NORDIC_CABIN_MIST   -> Nordic Radial Hub  (6-Petal Radial Hub)
// 4. URBAN_EV_MINIMAL    -> EV Minimal Console (Konsol Dasbor 3-Pod)
// 5. MIDNIGHT_LOUNGE     -> Midnight Arc HUD   (Twin Top Arcs + Side Fins)
// 6. DAYLIGHT_CRYSTAL    -> Crystal Shield     (Perisai Neon Lega)
// ============================================================================

@Composable
fun CarReferenceCockpitSection(
    carTheme: CarCockpitTheme,
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks
) {
    var density by remember(state.density) { mutableStateOf(state.density) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        CarTelemetryAndStatusBar(
            state = state,
            density = density,
            onToggleDensity = {
                density = if (density == CarCockpitDensity.RINGKAS) {
                    CarCockpitDensity.STANDAR
                } else {
                    CarCockpitDensity.RINGKAS
                }
            }
        )

        when (carTheme) {
            CarCockpitTheme.EXECUTIVE_CHAMPAGNE -> CarQuadrantCockpit(state, palette, callbacks)
            CarCockpitTheme.GT_GRAND_TOURER -> CarTurbineWingCockpit(state, palette, callbacks)
            CarCockpitTheme.NORDIC_CABIN_MIST -> CarRadialHubCockpit(state, palette, callbacks)
            CarCockpitTheme.URBAN_EV_MINIMAL -> CarConsoleCockpit(state, palette, callbacks)
            CarCockpitTheme.MIDNIGHT_LOUNGE -> CarArcHudCockpit(state, palette, callbacks)
            CarCockpitTheme.DAYLIGHT_CRYSTAL -> CarShieldCockpit(state, palette, callbacks)
        }

        CarQuickUtilityRow(
            state = state,
            callbacks = callbacks
        )

        if (density == CarCockpitDensity.STANDAR) {
            CarAdditionalFeaturesPanel(
                state = state,
                callbacks = callbacks
            )
        }
    }
}

// ============================================================================
// CUSTOM AUTOMOTIVE SHAPES (CONCAVE CUTOUTS, WINGS, HEX, ARCS)
// ============================================================================

private enum class CarCutoutCorner { BOTTOM_END, BOTTOM_START, TOP_END, TOP_START }

private fun carQuadrantShape(corner: CarCutoutCorner, cutoutFraction: Float = 0.30f): Shape =
    GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        val r = minOf(w, h) * 0.20f
        val cutX = w * cutoutFraction.coerceAtMost(0.32f)
        val cutY = h * 0.42f
        when (corner) {
            CarCutoutCorner.BOTTOM_END -> {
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
            CarCutoutCorner.BOTTOM_START -> {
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
            CarCutoutCorner.TOP_END -> {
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
            CarCutoutCorner.TOP_START -> {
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

private fun carWingShape(isLeft: Boolean): Shape = GenericShape { size, _ ->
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

private fun carHexShape(chamferFraction: Float = 0.12f): Shape = GenericShape { size, _ ->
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

private fun carTopArcShape(isLeft: Boolean): Shape = GenericShape { size, _ ->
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
// SHARED METALLIC CAR STARTER DIAL (STARTER / MATIKAN + LONG PRESS KONTAK OFF)
// ============================================================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CarMetallicStarterDial(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks,
    dialSize: Dp = 140.dp,
    showTicks: Boolean = true,
    darkCenterOnLightMode: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val isDark = palette.isDark
    val goldAmber = Color(0xFFFF9800)
    val cyanGlow = Color(0xFF00E5FF)
    val redGlow = Color(0xFFF43F5E)

    val ringPrimary by animateColorAsState(
        targetValue = if (state.engineStartedInCycle) redGlow else goldAmber,
        animationSpec = tween(220),
        label = "car_dial_primary"
    )
    val ringSecondary by animateColorAsState(
        targetValue = if (state.engineStartedInCycle) goldAmber else cyanGlow,
        animationSpec = tween(220),
        label = "car_dial_secondary"
    )
    val useDarkFace = isDark || darkCenterOnLightMode

    val label = if (state.engineStartedInCycle) "MATIKAN" else "STARTER"
    val subtitle = when {
        state.engineStartedInCycle -> "Mesin Hidup"
        state.ignitionOn -> "Siap • Tahan OFF"
        else -> "Mati"
    }
    val iconRes = if (state.engineStartedInCycle) R.drawable.ic_hud_power_off else R.drawable.ic_car_start

    Box(
        modifier = Modifier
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
                    if (state.engineStartedInCycle) callbacks.onStopEngine() else callbacks.onStartEngine()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (state.ignitionOn && !state.engineStartedInCycle) {
                        callbacks.onKontakOff()
                    } else {
                        callbacks.onToggleKontakOn()
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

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

            val arcR = innerR * 0.88f
            val arcRect = Rect(
                left = center.x - arcR,
                top = center.y - arcR,
                right = center.x + arcR,
                bottom = center.y + arcR
            )
            drawArc(
                color = ringPrimary.copy(alpha = 0.30f),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = arcRect.topLeft,
                size = Size(arcRect.width, arcRect.height),
                style = Stroke(width = 11f, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringPrimary,
                startAngle = 145f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = arcRect.topLeft,
                size = Size(arcRect.width, arcRect.height),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )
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
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = if (state.engineStartedInCycle) redGlow else goldAmber,
                modifier = Modifier.size(if (dialSize >= 136.dp) 30.dp else 26.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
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
                text = subtitle,
                fontSize = 8.5.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (state.ignitionOn && !state.engineStartedInCycle) {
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
// SHARED CAR PRO CARDS (HAZARD, SIRINE, AUX1, AUX2, SENSOR DEKAT)
// ============================================================================

@Composable
private fun CarPanelTile(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accent: Color,
    isActive: Boolean,
    palette: CarCockpitPalette,
    shape: Shape = RoundedCornerShape(16.dp),
    onClick: () -> Unit,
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
        contentAlignment = Alignment.Center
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
private fun CarHorizontalPill(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accent: Color,
    isActive: Boolean,
    palette: CarCockpitPalette,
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
            horizontalArrangement = Arrangement.spacedBy(8.dp)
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

@Composable
private fun CarProLowerSection(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks,
    tileShape: Shape = RoundedCornerShape(14.dp)
) {
    // Row 1: HAZARD & SIRINE
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CarHorizontalPill(
            title = "HAZARD",
            subtitle = if (state.hazardOn) "Menyala" else "Lampu Sein",
            iconRes = R.drawable.ic_car_hazard,
            accent = palette.neonAmber,
            isActive = state.hazardOn,
            palette = palette,
            shape = tileShape,
            onClick = callbacks.onToggleHazard,
            modifier = Modifier.weight(1f)
        )
        CarHorizontalPill(
            title = "SIRINE",
            subtitle = "Bunyikan / Cari",
            iconRes = R.drawable.ic_car_siren,
            accent = palette.neonRed,
            isActive = false,
            palette = palette,
            shape = tileShape,
            onClick = callbacks.onSirenOn,
            modifier = Modifier.weight(1f)
        )
    }

    // Row 2: Programmable AUX 1 & AUX 2 (V4.3 X3)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CarHorizontalPill(
            title = state.aux1Config.label.uppercase(),
            subtitle = if (state.aux1On) "AUX 1 • AKTIF" else "AUX 1 • ${state.aux1Config.mode.shortLabel}",
            iconRes = R.drawable.ic_car_trunk,
            accent = palette.neonCyan,
            isActive = state.aux1On,
            palette = palette,
            shape = tileShape,
            onClick = callbacks.onTriggerAux1,
            modifier = Modifier.weight(1f)
        )
        CarHorizontalPill(
            title = state.aux2Config.label.uppercase(),
            subtitle = if (state.aux2On) "AUX 2 • AKTIF" else "AUX 2 • ${state.aux2Config.mode.shortLabel}",
            iconRes = R.drawable.ic_car_climate,
            accent = palette.neonGold,
            isActive = state.aux2On,
            palette = palette,
            shape = tileShape,
            onClick = callbacks.onTriggerAux2,
            modifier = Modifier.weight(1f)
        )
    }

    // Row 3: Mode Aman + Pemanasan + Atur AUX
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CarHorizontalPill(
            title = "Mode Aman",
            subtitle = if (state.lockModeAman) "Aktif" else "Normal",
            iconRes = R.drawable.ic_car_shield,
            accent = palette.neonGreen,
            isActive = state.lockModeAman,
            palette = palette,
            shape = tileShape,
            onClick = callbacks.onToggleModeAman,
            modifier = Modifier.weight(1f)
        )
        CarHorizontalPill(
            title = "Atur AUX",
            subtitle = "Preset V4.3",
            iconRes = R.drawable.ic_btn_palette_theme,
            accent = palette.neonCyan,
            isActive = false,
            palette = palette,
            shape = tileShape,
            onClick = callbacks.onOpenAuxConfig,
            modifier = Modifier.weight(1f)
        )
    }

    // Row 4: Keyless Sensor Dekat Toggle Bar (persis mockup BIKORA CAR PRO)
    val isDark = palette.isDark
    val accent = palette.neonCyan
    val toggleShape = RoundedCornerShape(14.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (state.keylessAutoStartOn) accent.copy(alpha = 0.55f) else if (isDark) Color(0xFF263549) else Color(0xFFD7E2EE),
                shape = toggleShape
            )
            .clip(toggleShape)
            .clickable(onClick = callbacks.onToggleKeyless),
        shape = toggleShape,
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
                    painter = painterResource(id = R.drawable.ic_car_siren),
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
                    text = if (state.keylessAutoStartOn) "Aktif • Otomatis saat mendekat" else "Nonaktif • Kontrol manual",
                    fontSize = 9.5.sp,
                    color = if (state.keylessAutoStartOn) accent else if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Switch(
                checked = state.keylessAutoStartOn,
                onCheckedChange = { callbacks.onToggleKeyless() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = accent
                )
            )
        }
    }
}

// ============================================================================
// 6 CAR PRO LAYOUTS
// ============================================================================

@Composable
private fun CarQuadrantCockpit(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CarPanelTile(
                        title = "KUNCI PINTU",
                        subtitle = if (state.doorsLocked) "Terkunci" else "Kunci",
                        iconRes = R.drawable.ic_car_lock,
                        accent = palette.neonCyan,
                        isActive = state.doorsLocked,
                        palette = palette,
                        shape = carQuadrantShape(CarCutoutCorner.BOTTOM_END),
                        onClick = callbacks.onLockDoors,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                    CarPanelTile(
                        title = "BUKA PINTU",
                        subtitle = if (!state.doorsLocked) "Terbuka" else "Buka",
                        iconRes = R.drawable.ic_car_unlock,
                        accent = palette.neonGreen,
                        isActive = !state.doorsLocked,
                        palette = palette,
                        shape = carQuadrantShape(CarCutoutCorner.BOTTOM_START),
                        onClick = callbacks.onUnlockDoors,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CarPanelTile(
                        title = "ACC",
                        subtitle = if (state.acOn) "Nyala" else "Mati",
                        iconRes = R.drawable.ic_car_climate,
                        accent = palette.neonAmber,
                        isActive = state.acOn,
                        palette = palette,
                        shape = carQuadrantShape(CarCutoutCorner.TOP_END),
                        onClick = callbacks.onToggleAcc,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                    CarPanelTile(
                        title = "KONTAK ON",
                        subtitle = if (state.ignitionOn) "Nyala" else "Mati",
                        iconRes = R.drawable.ic_car_ignition,
                        accent = palette.neonGold,
                        isActive = state.ignitionOn,
                        palette = palette,
                        shape = carQuadrantShape(CarCutoutCorner.TOP_START),
                        onClick = callbacks.onToggleKontakOn,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                }
            }

            CarMetallicStarterDial(
                state = state,
                palette = palette,
                callbacks = callbacks,
                dialSize = 138.dp,
                showTicks = true
            )
        }

        CarProLowerSection(state = state, palette = palette, callbacks = callbacks)
    }
}

@Composable
private fun CarTurbineWingCockpit(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks
) {
    val hexShape = carHexShape()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CarPanelTile(
                    title = "KUNCI\nPINTU",
                    subtitle = if (state.doorsLocked) "Aktif" else "",
                    iconRes = R.drawable.ic_car_lock,
                    accent = palette.neonAmber,
                    isActive = state.doorsLocked,
                    palette = palette,
                    shape = carWingShape(isLeft = true),
                    onClick = callbacks.onLockDoors,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
                Spacer(modifier = Modifier.width(126.dp))
                CarPanelTile(
                    title = "BUKA\nPINTU",
                    subtitle = if (!state.doorsLocked) "Terbuka" else "",
                    iconRes = R.drawable.ic_car_unlock,
                    accent = palette.neonCyan,
                    isActive = !state.doorsLocked,
                    palette = palette,
                    shape = carWingShape(isLeft = false),
                    onClick = callbacks.onUnlockDoors,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }
            CarMetallicStarterDial(
                state = state,
                palette = palette,
                callbacks = callbacks,
                dialSize = 148.dp,
                showTicks = true,
                darkCenterOnLightMode = true
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CarPanelTile(
                title = "ACC",
                subtitle = if (state.acOn) "Nyala" else "Mati",
                iconRes = R.drawable.ic_car_climate,
                accent = palette.neonAmber,
                isActive = state.acOn,
                palette = palette,
                shape = hexShape,
                onClick = callbacks.onToggleAcc,
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
            )
            CarPanelTile(
                title = "KONTAK ON",
                subtitle = if (state.ignitionOn) "Nyala" else "Mati",
                iconRes = R.drawable.ic_car_ignition,
                accent = palette.neonCyan,
                isActive = state.ignitionOn,
                palette = palette,
                shape = hexShape,
                onClick = callbacks.onToggleKontakOn,
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
            )
        }

        CarProLowerSection(state = state, palette = palette, callbacks = callbacks, tileShape = hexShape)
    }
}

@Composable
private fun CarRadialHubCockpit(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CarPanelTile(
                title = "KUNCI PINTU",
                subtitle = if (state.doorsLocked) "Terkunci" else "Kunci",
                iconRes = R.drawable.ic_car_lock,
                accent = palette.neonCyan,
                isActive = state.doorsLocked,
                palette = palette,
                shape = carTopArcShape(isLeft = true),
                onClick = callbacks.onLockDoors,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            CarPanelTile(
                title = "BUKA PINTU",
                subtitle = if (!state.doorsLocked) "Terbuka" else "Buka",
                iconRes = R.drawable.ic_car_unlock,
                accent = palette.neonGreen,
                isActive = !state.doorsLocked,
                palette = palette,
                shape = carTopArcShape(isLeft = false),
                onClick = callbacks.onUnlockDoors,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CarPanelTile(
                    title = "ACC",
                    subtitle = if (state.acOn) "Nyala" else "Mati",
                    iconRes = R.drawable.ic_car_climate,
                    accent = palette.neonAmber,
                    isActive = state.acOn,
                    palette = palette,
                    shape = carWingShape(isLeft = true),
                    onClick = callbacks.onToggleAcc,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
                Spacer(modifier = Modifier.width(126.dp))
                CarPanelTile(
                    title = "KONTAK\nON",
                    subtitle = if (state.ignitionOn) "Nyala" else "Mati",
                    iconRes = R.drawable.ic_car_ignition,
                    accent = palette.neonCyan,
                    isActive = state.ignitionOn,
                    palette = palette,
                    shape = carWingShape(isLeft = false),
                    onClick = callbacks.onToggleKontakOn,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }
            CarMetallicStarterDial(
                state = state,
                palette = palette,
                callbacks = callbacks,
                dialSize = 138.dp,
                showTicks = false
            )
        }

        CarProLowerSection(state = state, palette = palette, callbacks = callbacks)
    }
}

@Composable
private fun CarConsoleCockpit(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks
) {
    val isDark = palette.isDark
    val consoleShape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(consoleShape)
                    .background(if (isDark) Color(0xFF0E1621) else Color(0xFFEBF2FA))
                    .border(1.dp, if (isDark) Color(0xFF28384D) else Color(0xFFCBD8E6), consoleShape)
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CarPanelTile(
                    title = "KUNCI",
                    subtitle = if (state.doorsLocked) "Terkunci" else "Pintu",
                    iconRes = R.drawable.ic_car_lock,
                    accent = palette.neonCyan,
                    isActive = state.doorsLocked,
                    palette = palette,
                    shape = RoundedCornerShape(14.dp),
                    onClick = callbacks.onLockDoors,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
                Spacer(modifier = Modifier.width(126.dp))
                CarPanelTile(
                    title = "BUKA",
                    subtitle = if (!state.doorsLocked) "Terbuka" else "Pintu",
                    iconRes = R.drawable.ic_car_unlock,
                    accent = palette.neonGreen,
                    isActive = !state.doorsLocked,
                    palette = palette,
                    shape = RoundedCornerShape(14.dp),
                    onClick = callbacks.onUnlockDoors,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }
            CarMetallicStarterDial(
                state = state,
                palette = palette,
                callbacks = callbacks,
                dialSize = 142.dp,
                showTicks = true
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CarHorizontalPill(
                title = "ACC",
                subtitle = if (state.acOn) "Nyala" else "Mati",
                iconRes = R.drawable.ic_car_climate,
                accent = palette.neonAmber,
                isActive = state.acOn,
                palette = palette,
                onClick = callbacks.onToggleAcc,
                modifier = Modifier.weight(1f)
            )
            CarHorizontalPill(
                title = "Kontak ON",
                subtitle = if (state.ignitionOn) "Nyala" else "Mati",
                iconRes = R.drawable.ic_car_ignition,
                accent = palette.neonCyan,
                isActive = state.ignitionOn,
                palette = palette,
                onClick = callbacks.onToggleKontakOn,
                modifier = Modifier.weight(1f)
            )
        }

        CarProLowerSection(state = state, palette = palette, callbacks = callbacks)
    }
}

@Composable
private fun CarArcHudCockpit(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks
) {
    val isDark = palette.isDark
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CarPanelTile(
                title = "KUNCI PINTU",
                subtitle = if (state.doorsLocked) "Terkunci" else "Kunci",
                iconRes = R.drawable.ic_car_lock,
                accent = palette.neonCyan,
                isActive = state.doorsLocked,
                palette = palette,
                shape = carTopArcShape(isLeft = true),
                onClick = callbacks.onLockDoors,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            CarPanelTile(
                title = "BUKA PINTU",
                subtitle = if (!state.doorsLocked) "Terbuka" else "Buka",
                iconRes = R.drawable.ic_car_unlock,
                accent = palette.neonGreen,
                isActive = !state.doorsLocked,
                palette = palette,
                shape = carTopArcShape(isLeft = false),
                onClick = callbacks.onUnlockDoors,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val cy = size.height / 2f
                val cx = size.width / 2f
                val finColor = palette.neonAmber.copy(alpha = if (isDark) 0.55f else 0.40f)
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
            }
            CarMetallicStarterDial(
                state = state,
                palette = palette,
                callbacks = callbacks,
                dialSize = 150.dp,
                showTicks = true
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CarHorizontalPill(
                title = "ACC",
                subtitle = if (state.acOn) "Nyala" else "Mati",
                iconRes = R.drawable.ic_car_climate,
                accent = palette.neonAmber,
                isActive = state.acOn,
                palette = palette,
                onClick = callbacks.onToggleAcc,
                modifier = Modifier.weight(1f)
            )
            CarHorizontalPill(
                title = "Kontak ON",
                subtitle = if (state.ignitionOn) "Nyala" else "Mati",
                iconRes = R.drawable.ic_car_ignition,
                accent = palette.neonCyan,
                isActive = state.ignitionOn,
                palette = palette,
                onClick = callbacks.onToggleKontakOn,
                modifier = Modifier.weight(1f)
            )
        }

        CarProLowerSection(state = state, palette = palette, callbacks = callbacks)
    }
}

@Composable
private fun CarShieldCockpit(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.1f),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    CarPanelTile(
                        title = "KUNCI PINTU",
                        subtitle = if (state.doorsLocked) "TERKUNCI" else "Kunci",
                        iconRes = R.drawable.ic_car_lock,
                        accent = palette.neonRed,
                        isActive = state.doorsLocked,
                        palette = palette,
                        shape = carQuadrantShape(CarCutoutCorner.BOTTOM_END, cutoutFraction = 0.46f),
                        onClick = callbacks.onLockDoors,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                    CarPanelTile(
                        title = "BUKA PINTU",
                        subtitle = if (!state.doorsLocked) "TERBUKA" else "Buka",
                        iconRes = R.drawable.ic_car_unlock,
                        accent = palette.neonCyan,
                        isActive = !state.doorsLocked,
                        palette = palette,
                        shape = carQuadrantShape(CarCutoutCorner.BOTTOM_START, cutoutFraction = 0.46f),
                        onClick = callbacks.onUnlockDoors,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.95f),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    CarPanelTile(
                        title = "ACC",
                        subtitle = if (state.acOn) "Nyala" else "Mati",
                        iconRes = R.drawable.ic_car_climate,
                        accent = palette.neonAmber,
                        isActive = state.acOn,
                        palette = palette,
                        shape = carQuadrantShape(CarCutoutCorner.TOP_END, cutoutFraction = 0.46f),
                        onClick = callbacks.onToggleAcc,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                    CarPanelTile(
                        title = "KONTAK ON",
                        subtitle = if (state.ignitionOn) "Nyala" else "Mati",
                        iconRes = R.drawable.ic_car_ignition,
                        accent = palette.neonGreen,
                        isActive = state.ignitionOn,
                        palette = palette,
                        shape = carQuadrantShape(CarCutoutCorner.TOP_START, cutoutFraction = 0.46f),
                        onClick = callbacks.onToggleKontakOn,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                }
            }

            CarMetallicStarterDial(
                state = state,
                palette = palette,
                callbacks = callbacks,
                dialSize = 136.dp,
                showTicks = false
            )
        }

        CarProLowerSection(state = state, palette = palette, callbacks = callbacks)
    }
}
