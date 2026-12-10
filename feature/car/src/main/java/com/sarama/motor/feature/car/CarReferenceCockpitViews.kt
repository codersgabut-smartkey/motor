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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
    when (carTheme) {
        CarCockpitTheme.EXECUTIVE_CHAMPAGNE -> CarQuadrantCockpit(state, palette, callbacks)
        CarCockpitTheme.GT_GRAND_TOURER -> CarTurbineWingCockpit(state, palette, callbacks)
        CarCockpitTheme.NORDIC_CABIN_MIST -> CarRadialHubCockpit(state, palette, callbacks)
        CarCockpitTheme.URBAN_EV_MINIMAL -> CarConsoleCockpit(state, palette, callbacks)
        CarCockpitTheme.MIDNIGHT_LOUNGE -> CarArcHudCockpit(state, palette, callbacks)
        CarCockpitTheme.DAYLIGHT_CRYSTAL -> CarShieldCockpit(state, palette, callbacks)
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
        targetValue = when {
            state.isStarterPressed -> palette.neonGreen
            state.ignitionOn -> goldAmber
            else -> cyanGlow
        },
        animationSpec = tween(160),
        label = "car_dial_primary"
    )
    val ringSecondary by animateColorAsState(
        targetValue = when {
            state.isStarterPressed -> goldAmber
            state.ignitionOn -> cyanGlow
            else -> goldAmber.copy(alpha = 0.72f)
        },
        animationSpec = tween(160),
        label = "car_dial_secondary"
    )
    val useDarkFace = isDark || darkCenterOnLightMode
    val latestPressDown by rememberUpdatedState(callbacks.onStarterPressDown)
    val latestRelease by rememberUpdatedState(callbacks.onStarterRelease)
    DisposableEffect(Unit) {
        onDispose { latestRelease() }
    }

    val label = if (state.isStarterPressed) "CRANKING" else "STARTER"
    val subtitle = when {
        state.isStarterPressed -> "Lepas Berhenti"
        state.ignitionOn -> "Tahan Starter"
        else -> "Kontak OFF"
    }
    val iconRes = R.drawable.ic_car_start

    Box(
        modifier = Modifier
            .size(dialSize)
            .scale(if (state.isStarterPressed) 0.94f else 1f)
            .shadow(
                elevation = if (state.isStarterPressed) 20.dp else if (isDark) 16.dp else 10.dp,
                shape = CircleShape,
                ambientColor = ringPrimary.copy(alpha = if (state.isStarterPressed) 0.78f else 0.55f),
                spotColor = ringSecondary.copy(alpha = if (state.isStarterPressed) 0.78f else 0.55f)
            )
            .clip(CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    latestPressDown()
                    waitForUpOrCancellation()
                    latestRelease()
                }
            },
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
                tint = when {
                    state.isStarterPressed -> palette.neonGreen
                    state.ignitionOn -> goldAmber
                    else -> cyanGlow
                },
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
                color = when {
                    state.isStarterPressed -> palette.neonGreen
                    state.ignitionOn -> if (useDarkFace) Color(0xFFFDE68A) else Color(0xFFB45309)
                    else -> if (useDarkFace) Color(0xFF94A3B8) else Color(0xFF475569)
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

/**
 * Grid Aksi Harian Cepat Khusus Mobil (PCB V4.3 X3 — Opsi A, 0 duplikasi, tetap 1 layar):
 * Dial Tengah: STARTER / MATIKAN (khusus mesin)
 * Baris 1 (Saklar Kunci): ACC | KONTAK ON
 * Baris 2 (Aksi Cepat):   BAGASI | HAZARD | SIRINE
 * Baris 3 (Keamanan):     MODE AMAN | PEMANASAN | LAINNYA (Menu Tersembunyi)
 */
@Composable
private fun CarDailyActionGrid(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks,
    tileShape: Shape = RoundedCornerShape(13.dp)
) {
    var showMoreMenu by remember { mutableStateOf(false) }

    val activeHiddenCount = remember(
        state.silenceModeOn,
        state.valetModeOn,
        state.aux1On,
        state.aux2On
    ) {
        var count = 0
        if (state.silenceModeOn) count++
        if (state.valetModeOn) count++
        if (state.aux1On) count++
        if (state.aux2On) count++
        count
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Baris 1 (Saklar Kunci Mobil Familiar — 0 duplikat dengan Dial Starter Tengah): ACC | KONTAK ON
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CarPanelTile(
                title = if (state.acOn) "ACC ON" else "ACC",
                subtitle = "",
                iconRes = R.drawable.ic_car_climate,
                accent = palette.neonCyan,
                isActive = state.acOn,
                palette = palette,
                shape = tileShape,
                onClick = callbacks.onToggleAcc,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            )
            CarPanelTile(
                title = if (state.ignitionOn) "KONTAK ON" else "KONTAK",
                subtitle = "",
                iconRes = R.drawable.ic_dial_contact,
                accent = palette.neonAmber,
                isActive = state.ignitionOn,
                palette = palette,
                shape = tileShape,
                onClick = callbacks.onToggleKontakOn,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            )
        }

        // Baris 2 (Aksi Harian): BAGASI | HAZARD | SIRINE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CarPanelTile(
                title = "BAGASI",
                subtitle = "",
                iconRes = R.drawable.ic_car_trunk,
                accent = palette.neonCyan,
                isActive = false,
                palette = palette,
                shape = tileShape,
                onClick = callbacks.onOpenTrunk,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            )
            CarPanelTile(
                title = "HAZARD",
                subtitle = "",
                iconRes = R.drawable.ic_car_hazard,
                accent = palette.neonAmber,
                isActive = state.hazardOn,
                palette = palette,
                shape = tileShape,
                onClick = callbacks.onToggleHazard,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            )
            CarPanelTile(
                title = if (state.sirenActive) "STOP SIRINE" else "SIRINE",
                subtitle = "",
                iconRes = R.drawable.ic_car_siren,
                accent = palette.neonRed,
                isActive = state.sirenActive,
                palette = palette,
                shape = tileShape,
                onClick = { if (state.sirenActive) callbacks.onSirenOff() else callbacks.onSirenOn() },
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            )
        }

        // Baris 3 (Keamanan & Menu Tersembunyi): MODE AMAN | PEMANASAN | LAINNYA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CarPanelTile(
                title = if (state.lockModeAman) "MODE AMAN" else "MODE NORMAL",
                subtitle = "",
                iconRes = R.drawable.ic_car_shield,
                accent = palette.neonGreen,
                isActive = state.lockModeAman,
                palette = palette,
                shape = tileShape,
                onClick = callbacks.onToggleModeAman,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            )
            CarPanelTile(
                title = if (state.warmUpRunning) "PANAS ${state.warmUpRemainingSeconds}d" else "PEMANASAN",
                subtitle = "",
                iconRes = R.drawable.ic_quick_warmup,
                accent = palette.neonAmber,
                isActive = state.warmUpRunning,
                palette = palette,
                shape = tileShape,
                onClick = callbacks.onOpenWarmUp,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            )
            CarPanelTile(
                title = if (activeHiddenCount > 0) "LAINNYA ($activeHiddenCount)" else "LAINNYA",
                subtitle = "",
                iconRes = R.drawable.ic_car_more_menu,
                accent = if (activeHiddenCount > 0) palette.neonGold else palette.neonCyan,
                isActive = activeHiddenCount > 0,
                palette = palette,
                shape = tileShape,
                onClick = { showMoreMenu = true },
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            )
        }
    }

    if (showMoreMenu) {
        CarHiddenMenuDialog(
            state = state,
            palette = palette,
            callbacks = callbacks,
            tileShape = tileShape,
            onDismiss = { showMoreMenu = false }
        )
    }
}

@Composable
private fun CarHiddenMenuDialog(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks,
    tileShape: Shape,
    onDismiss: () -> Unit
) {
    val isDark = palette.isDark
    val dialogBg = if (isDark) Color(0xFF0E1622) else Color(0xFFF8FAFC)
    val borderCol = if (isDark) Color(0xFF28374D) else Color(0xFFCBD5E1)
    val titleCol = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val subCol = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(22.dp),
            color = dialogBg,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderCol, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Menu Tambahan Mobil",
                            fontFamily = ChakraPetchFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = titleCol
                        )
                        Text(
                            text = "Proteksi, Remote & Kontrol AUX",
                            fontSize = 11.sp,
                            color = subCol
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Tutup",
                            tint = subCol,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = "KEAMANAN & PROTEKSI",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = subCol
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CarPanelTile(
                        title = "MODE SENYAP",
                        subtitle = if (state.silenceModeOn) "Aktif" else "Nonaktif",
                        iconRes = R.drawable.ic_car_silent,
                        accent = palette.neonRed,
                        isActive = state.silenceModeOn,
                        palette = palette.copy(isGlassMode = false),
                        shape = tileShape,
                        onClick = callbacks.onToggleSilence,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )
                    CarPanelTile(
                        title = "ALARM REM",
                        subtitle = if (state.alarmBrakeOn) "Aktif" else "Nonaktif",
                        iconRes = R.drawable.ic_car_brake_alarm,
                        accent = palette.neonAmber,
                        isActive = state.alarmBrakeOn,
                        palette = palette.copy(isGlassMode = false),
                        shape = tileShape,
                        onClick = callbacks.onToggleAlarmBrake,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CarPanelTile(
                        title = "REMOTE RF",
                        subtitle = if (state.remoteRfOn) "Aktif" else "Nonaktif",
                        iconRes = R.drawable.ic_util_rf,
                        accent = palette.neonAmber,
                        isActive = state.remoteRfOn,
                        palette = palette.copy(isGlassMode = false),
                        shape = tileShape,
                        onClick = callbacks.onToggleRemoteRf,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )
                    CarPanelTile(
                        title = "MODE BENGKEL",
                        subtitle = if (state.valetModeOn) "Aktif" else "Nonaktif",
                        iconRes = R.drawable.ic_util_workshop,
                        accent = palette.neonGold,
                        isActive = state.valetModeOn,
                        palette = palette.copy(isGlassMode = false),
                        shape = tileShape,
                        onClick = callbacks.onToggleValetMode,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )
                }

                Text(
                    text = "KONTROL AUX (V4.3 X3)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = subCol
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CarPanelTile(
                        title = state.aux1Config.label.uppercase(),
                        subtitle = if (state.aux1On) "Aktif" else "Mati",
                        iconRes = R.drawable.ic_car_aux,
                        accent = palette.neonCyan,
                        isActive = state.aux1On,
                        palette = palette.copy(isGlassMode = false),
                        shape = tileShape,
                        onClick = callbacks.onTriggerAux1,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )
                    CarPanelTile(
                        title = state.aux2Config.label.uppercase(),
                        subtitle = if (state.aux2On) "Aktif" else "Mati",
                        iconRes = R.drawable.ic_car_aux,
                        accent = palette.neonGold,
                        isActive = state.aux2On,
                        palette = palette.copy(isGlassMode = false),
                        shape = tileShape,
                        onClick = callbacks.onTriggerAux2,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )
                    CarPanelTile(
                        title = "ATUR AUX",
                        subtitle = "Konfigurasi",
                        iconRes = R.drawable.ic_btn_palette_theme,
                        accent = palette.neonCyan,
                        isActive = false,
                        palette = palette.copy(isGlassMode = false),
                        shape = tileShape,
                        onClick = {
                            onDismiss()
                            callbacks.onOpenAuxConfig()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )
                }
            }
        }
    }
}

// ============================================================================
// 6 CAR PRO LAYOUTS (SEMUA UNIK, 0 DUPLIKASI, MUAT 1 LAYAR)
// ============================================================================

@Composable
private fun CarQuadrantCockpit(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks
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
                CarPanelTile(
                    title = "KUNCI PINTU",
                    subtitle = if (state.doorsLocked) "Terkunci" else "Sentral",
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
                Spacer(modifier = Modifier.width(108.dp))
                CarPanelTile(
                    title = "BUKA PINTU",
                    subtitle = if (!state.doorsLocked) "Terbuka" else "Sentral",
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

            CarMetallicStarterDial(
                state = state,
                palette = palette,
                callbacks = callbacks,
                dialSize = 138.dp,
                showTicks = true
            )
        }

        CarDailyActionGrid(
            state = state,
            palette = palette,
            callbacks = callbacks,
            tileShape = RoundedCornerShape(13.dp)
        )
    }
}

@Composable
private fun CarTurbineWingCockpit(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks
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
                    .height(110.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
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
                Spacer(modifier = Modifier.width(114.dp))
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
                dialSize = 132.dp,
                showTicks = true,
                darkCenterOnLightMode = true
            )
        }

        CarDailyActionGrid(
            state = state,
            palette = palette,
            callbacks = callbacks,
            tileShape = carHexShape(0.11f)
        )
    }
}

@Composable
private fun CarRadialHubCockpit(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks
) {
    val isDark = palette.isDark
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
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

                val hexPath = Path().apply {
                    for (i in 0 until 6) {
                        val angle = (i * 60.0 - 30.0) * PI / 180.0
                        val px = cx + (outerR * 1.18f * cos(angle)).toFloat()
                        val py = cy + (outerR * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(path = hexPath, color = ringColor, style = Stroke(width = 2.dp.toPx()))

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

            CarMetallicStarterDial(
                state = state,
                palette = palette,
                callbacks = callbacks,
                dialSize = 110.dp,
                showTicks = false
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CarPanelTile(
                title = "KUNCI PINTU",
                subtitle = if (state.doorsLocked) "Terkunci" else "Kunci",
                iconRes = R.drawable.ic_car_lock,
                accent = palette.neonCyan,
                isActive = state.doorsLocked,
                palette = palette,
                shape = carHexShape(0.14f),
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
                shape = carHexShape(0.14f),
                onClick = callbacks.onUnlockDoors,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }

        CarDailyActionGrid(
            state = state,
            palette = palette,
            callbacks = callbacks,
            tileShape = carHexShape(0.10f)
        )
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
                CarPanelTile(
                    title = "KUNCI PINTU",
                    subtitle = if (state.doorsLocked) "Aktif" else "Kunci",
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
                Spacer(modifier = Modifier.width(116.dp))
                CarPanelTile(
                    title = "BUKA PINTU",
                    subtitle = if (!state.doorsLocked) "Terbuka" else "Buka",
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
                dialSize = 132.dp,
                showTicks = true
            )
        }

        CarDailyActionGrid(
            state = state,
            palette = palette,
            callbacks = callbacks,
            tileShape = RoundedCornerShape(13.dp)
        )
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
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CarPanelTile(
                title = "KUNCI PINTU",
                subtitle = if (state.doorsLocked) "TERKUNCI" else "Kunci",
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
                subtitle = if (!state.doorsLocked) "TERBUKA" else "Buka",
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
                val finColor = palette.neonAmber.copy(alpha = if (isDark) 0.55f else 0.40f)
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
            }
            CarMetallicStarterDial(
                state = state,
                palette = palette,
                callbacks = callbacks,
                dialSize = 114.dp,
                showTicks = true
            )
        }

        CarDailyActionGrid(
            state = state,
            palette = palette,
            callbacks = callbacks,
            tileShape = RoundedCornerShape(13.dp)
        )
    }
}

@Composable
private fun CarShieldCockpit(
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks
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
                    drawLine(bracketColor, Offset(pad, pad + arm), Offset(pad, pad), stroke, StrokeCap.Round)
                    drawLine(bracketColor, Offset(pad, pad), Offset(pad + arm, pad), stroke, StrokeCap.Round)
                    drawLine(bracketColor, Offset(size.width - pad - arm, pad), Offset(size.width - pad, pad), stroke, StrokeCap.Round)
                    drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad, pad + arm), stroke, StrokeCap.Round)
                    drawLine(bracketColor, Offset(pad, size.height - pad - arm), Offset(pad, size.height - pad), stroke, StrokeCap.Round)
                    drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad + arm, size.height - pad), stroke, StrokeCap.Round)
                    drawLine(bracketColor, Offset(size.width - pad - arm, size.height - pad), Offset(size.width - pad, size.height - pad), stroke, StrokeCap.Round)
                    drawLine(bracketColor, Offset(size.width - pad, size.height - pad - arm), Offset(size.width - pad, size.height - pad), stroke, StrokeCap.Round)
                }

                CarMetallicStarterDial(
                    state = state,
                    palette = palette,
                    callbacks = callbacks,
                    dialSize = 138.dp,
                    showTicks = true
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CarPanelTile(
                    title = "KUNCI PINTU",
                    subtitle = if (state.doorsLocked) "TERKUNCI" else "Kunci Sentral",
                    iconRes = R.drawable.ic_car_lock,
                    accent = palette.neonRed,
                    isActive = state.doorsLocked,
                    palette = palette,
                    shape = carHexShape(0.14f),
                    onClick = callbacks.onLockDoors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                CarPanelTile(
                    title = "BUKA PINTU",
                    subtitle = if (!state.doorsLocked) "TERBUKA" else "Buka Sentral",
                    iconRes = R.drawable.ic_car_unlock,
                    accent = palette.neonCyan,
                    isActive = !state.doorsLocked,
                    palette = palette,
                    shape = carHexShape(0.14f),
                    onClick = callbacks.onUnlockDoors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }

        CarDailyActionGrid(
            state = state,
            palette = palette,
            callbacks = callbacks,
            tileShape = carHexShape(0.12f)
        )
    }
}
