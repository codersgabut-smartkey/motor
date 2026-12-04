package com.sarama.motor.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.sarama.motor.network.HapticHelper
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusOnlineLight
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import kotlin.math.cos
import kotlin.math.sin

private val CONSOLE_TICK_TRIG: List<Pair<Float, Float>> = (0 until 360 step 30).map { deg ->
    val rad = Math.toRadians(deg.toDouble())
    cos(rad).toFloat() to sin(rad).toFloat()
}
private val STARTER_SHAPE = RoundedCornerShape(24.dp)
private val MODE_SHAPE = RoundedCornerShape(20.dp)
private val STATE_PILL_SHAPE = RoundedCornerShape(999.dp)

@Composable
fun SmartKeyClickProgressIndicator(
    clickCount: Int,
    isProcessing: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "smart_pill_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 320, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "smart_pill_pulse_alpha"
    )

    Surface(
        shape = STATE_PILL_SHAPE,
        color = accentColor.copy(alpha = if (isProcessing) 0.32f else 0.18f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(3.5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (step in 1..3) {
                val isLit = clickCount >= step
                val dotAlpha = when {
                    isProcessing -> pulseAlpha
                    isLit -> 1f
                    else -> 0.25f
                }
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = dotAlpha))
                )
            }
            Text(
                text = if (isProcessing) "MEMPROSES" else "$clickCount/3",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    lineHeight = 10.sp,
                    letterSpacing = 0.5.sp
                ),
                fontWeight = FontWeight.ExtraBold,
                color = accentColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Seamless Smart Keyless Push-Start Ignition Console.
 * Clean low-card automotive ergonomics: concentric push-start orb paired with
 * Kontak and Mode Aman / Mode Normal controls.
 */
@Composable
fun SmartIgnitionConsoleCard(
    ignitionOn: Boolean,
    lockModeAman: Boolean,
    isModuleConnected: Boolean = true,
    isStarterPressed: Boolean,
    safeHoldEnabled: Boolean,
    onStarterPressDown: () -> Unit,
    onStarterRelease: () -> Unit,
    onToggleIgnition: () -> Unit,
    onModeAman: () -> Unit,
    onModeNormal: () -> Unit,
    showStarter: Boolean = true,
    showFingerprintStart: Boolean = false,
    showIgnition: Boolean = true,
    showModeAman: Boolean = true,
    onFingerprintStartClick: () -> Unit = {},
    smartClickCount: Int = 0,
    isSmartProcessing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isSmartActive = smartClickCount > 0 || isSmartProcessing
    val smartAccentColor = if (!ignitionOn) Color(0xFF00E5FF) else Color(0xFFFF9100) // Electric Cyan vs Safety Amber
    val starterBlocked = !isModuleConnected || (lockModeAman && !isStarterPressed && !isSmartActive)
    val starterAccent by animateColorAsState(
        targetValue = when {
            !isModuleConnected -> MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)
            isSmartActive -> smartAccentColor
            isStarterPressed -> MaterialTheme.colorScheme.secondary
            starterBlocked -> MaterialTheme.colorScheme.error.copy(alpha = 0.78f)
            ignitionOn -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(140),
        label = "console_starter_accent"
    )
    val smartScaleBounce = remember { Animatable(1f) }
    LaunchedEffect(smartClickCount) {
        if (smartClickCount > 0) {
            smartScaleBounce.snapTo(0.91f)
            smartScaleBounce.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessHigh
                )
            )
        }
    }
    var isTouchingStarter by remember { mutableStateOf(false) }
    val starterScaleState = animateFloatAsState(
        targetValue = if (isModuleConnected && (isStarterPressed || (isTouchingStarter && !starterBlocked))) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "console_starter_scale"
    )
    val isDark = isCockpitDarkTheme()
    val onlineTint = if (isDark) StatusOnline else StatusOnlineLight
    val ignitionFillColor = onlineTint
    val ignitionOnContentColor = if (ignitionFillColor.luminance() > 0.44f) Color(0xFF061B0E) else Color.White
    val restingTileBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val ignitionBgColor by animateColorAsState(
        targetValue = when {
            !isModuleConnected -> restingTileBg
            ignitionOn -> ignitionFillColor
            lockModeAman -> MaterialTheme.colorScheme.errorContainer
            else -> restingTileBg
        },
        animationSpec = tween(240),
        label = "console_ignition_bg"
    )
    val ignitionBorderColor by animateColorAsState(
        targetValue = when {
            !isModuleConnected -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            ignitionOn -> onlineTint.copy(alpha = 0.55f)
            lockModeAman -> MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
            else -> Color.Transparent
        },
        animationSpec = tween(260),
        label = "console_ignition_border"
    )
    val lockFillColor = MaterialTheme.colorScheme.error
    val lockOnContentColor = if (lockFillColor.luminance() > 0.44f) Color(0xFF1A0608) else Color.White
    val lockBgColor by animateColorAsState(
        targetValue = if (isModuleConnected && lockModeAman) lockFillColor else restingTileBg,
        animationSpec = tween(110),
        label = "console_lock_bg"
    )
    val normalFillColor = onlineTint
    val normalOnContentColor = if (normalFillColor.luminance() > 0.44f) Color(0xFF061B0E) else Color.White
    val normalBgColor by animateColorAsState(
        targetValue = if (isModuleConnected && !lockModeAman) normalFillColor else restingTileBg,
        animationSpec = tween(110),
        label = "console_normal_bg"
    )
    val tickColor = if (isDark) {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.36f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.58f)
    }

    var showHoldTip by remember { mutableStateOf(false) }
    LaunchedEffect(showHoldTip) {
        if (showHoldTip) {
            delay(1600L)
            showHoldTip = false
        }
    }
    val latestModuleConnected by rememberUpdatedState(isModuleConnected)
    val latestStarterBlocked by rememberUpdatedState(starterBlocked)
    val latestStarterPressDown by rememberUpdatedState(onStarterPressDown)
    val latestStarterRelease by rememberUpdatedState(onStarterRelease)
    val offlineControlAlpha = if (isModuleConnected) 1f else 0.48f

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!isModuleConnected) {
            Text(
                text = "Perangkat Terputus — Sambungkan untuk Mengendalikan",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            )
        }
        if (showStarter || showFingerprintStart || showIgnition || showModeAman) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showStarter) {
                    val starterShape = STARTER_SHAPE
                    val starterBorderColor = when {
                        !isModuleConnected -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        isStarterPressed -> MaterialTheme.colorScheme.secondary
                        starterBlocked -> MaterialTheme.colorScheme.error.copy(alpha = 0.48f)
                        ignitionOn -> MaterialTheme.colorScheme.primary.copy(alpha = 0.80f)
                        else -> Color.Transparent
                    }
                    val starterBrush = remember(starterAccent, isModuleConnected, isStarterPressed, starterBlocked, ignitionOn, restingTileBg) {
                        Brush.radialGradient(
                            colors = listOf(
                                starterAccent.copy(
                                    alpha = when {
                                        !isModuleConnected -> 0.06f
                                        isStarterPressed -> 0.56f
                                        starterBlocked -> 0.14f
                                        ignitionOn -> 0.34f
                                        else -> 0.08f
                                    }
                                ),
                                if (isModuleConnected && isStarterPressed) {
                                    starterAccent.copy(alpha = 0.28f)
                                } else if (isModuleConnected && ignitionOn) {
                                    starterAccent.copy(alpha = 0.14f)
                                } else {
                                    restingTileBg
                                }
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.0f)
                            .height(126.dp)
                            .graphicsLayer {
                                val s = starterScaleState.value * smartScaleBounce.value
                                scaleX = s
                                scaleY = s
                                alpha = if (!isModuleConnected) 0.48f else if (starterBlocked) 0.56f else 1f
                            }
                            .clip(starterShape)
                            .background(starterBrush)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        if (!latestModuleConnected) {
                                            latestStarterPressDown()
                                            return@detectTapGestures
                                        }
                                        HapticHelper.vibrateTick(context, strong = !latestStarterBlocked)
                                        if (latestStarterBlocked) {
                                            latestStarterPressDown()
                                            return@detectTapGestures
                                        }
                                        isTouchingStarter = true
                                        latestStarterPressDown()
                                        try {
                                            tryAwaitRelease()
                                        } finally {
                                            isTouchingStarter = false
                                            latestStarterRelease()
                                        }
                                    }
                                )
                            }
                            .testTag("btn_starter"),
                        contentAlignment = Alignment.Center
                    ) {
                        StarterOrbCanvas(
                            ignitionOn = ignitionOn,
                            isStarterPressed = isStarterPressed,
                            starterAccent = starterAccent,
                            tickColor = tickColor,
                            smartClickCount = smartClickCount,
                            isSmartProcessing = isSmartProcessing
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            if (isSmartActive) {
                                SmartKeyClickProgressIndicator(
                                    clickCount = smartClickCount,
                                    isProcessing = isSmartProcessing,
                                    accentColor = smartAccentColor
                                )
                            } else {
                                StatePillChip(
                                    label = when {
                                        !isModuleConnected -> "TERPUTUS"
                                        isStarterPressed -> "AKTIF"
                                        starterBlocked -> "KUNCI"
                                        ignitionOn -> "SIAP"
                                        else -> "SIAGA"
                                    },
                                    active = isModuleConnected && (isStarterPressed || ignitionOn),
                                    activeColor = when {
                                        !isModuleConnected -> MaterialTheme.colorScheme.outline
                                        isStarterPressed -> MaterialTheme.colorScheme.secondary
                                        starterBlocked -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.primary
                                    }
                                )
                            }

                            val iconSpinAngle = if (isSmartProcessing) {
                                val spinTransition = rememberInfiniteTransition(label = "smart_icon_spin")
                                spinTransition.animateFloat(
                                    initialValue = 0f,
                                    targetValue = 360f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(650, easing = LinearEasing),
                                        repeatMode = RepeatMode.Restart
                                    ),
                                    label = "smart_spin_deg"
                                ).value
                            } else 0f

                            Icon(
                                imageVector = if (starterBlocked) Icons.Filled.Lock else Icons.Filled.Bolt,
                                contentDescription = when {
                                    !isModuleConnected -> "Perangkat terputus — sambungkan untuk starter"
                                    isSmartProcessing -> "Pola 3x cepat sedang diproses"
                                    smartClickCount > 0 -> "Pola 3x cepat: Klik $smartClickCount/3"
                                    starterBlocked -> "Starter terkunci Mode Aman"
                                    else -> "Tekan dan tahan untuk Starter"
                                },
                                tint = if (isSmartActive || ignitionOn || isStarterPressed || starterBlocked) {
                                    starterAccent
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f)
                                },
                                modifier = Modifier
                                    .padding(top = 3.dp)
                                    .size(if (isSmartActive) 29.dp else 27.dp)
                                    .graphicsLayer {
                                        rotationZ = iconSpinAngle
                                    }
                            )
                            Text(
                                text = when {
                                    isSmartProcessing -> "MEMPROSES..."
                                    smartClickCount > 0 -> "KLIK $smartClickCount/3"
                                    isStarterPressed -> "STARTER..."
                                    else -> "STARTER"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSmartActive) {
                                    smartAccentColor
                                } else if (ignitionOn || isStarterPressed) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
                                },
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (showFingerprintStart) {
                    val fpShape = STARTER_SHAPE
                    val fpAccent = when {
                        !isModuleConnected -> MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)
                        ignitionOn -> MaterialTheme.colorScheme.primary
                        else -> Color(0xFF10B981)
                    }
                    val fpBrush = remember(fpAccent, isModuleConnected, ignitionOn, restingTileBg) {
                        Brush.radialGradient(
                            colors = listOf(
                                fpAccent.copy(alpha = if (!isModuleConnected) 0.06f else if (ignitionOn) 0.34f else 0.24f),
                                if (isModuleConnected) fpAccent.copy(alpha = 0.12f) else restingTileBg
                            )
                        )
                    }
                    val fpInteraction = remember { MutableInteractionSource() }
                    val fpPressed by fpInteraction.collectIsPressedAsState()
                    val fpScale by animateFloatAsState(
                        targetValue = if (isModuleConnected && fpPressed) 0.95f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessHigh
                        ),
                        label = "console_fp_scale"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1.0f)
                            .height(126.dp)
                            .graphicsLayer {
                                scaleX = fpScale
                                scaleY = fpScale
                                alpha = if (!isModuleConnected) 0.48f else 1f
                            }
                            .clip(fpShape)
                            .background(fpBrush)
                            .border(
                                width = 1.dp,
                                color = if (isModuleConnected) fpAccent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                shape = fpShape
                            )
                            .clickable(
                                interactionSource = fpInteraction,
                                indication = ripple(),
                                onClick = {
                                    HapticHelper.vibrateTick(context, strong = isModuleConnected)
                                    onFingerprintStartClick()
                                }
                            )
                            .testTag("btn_fingerprint_motor_control"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isModuleConnected) fpAccent.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerHighest
                            ) {
                                Text(
                                    text = when {
                                        !isModuleConnected -> "TERPUTUS"
                                        ignitionOn -> "MATIKAN"
                                        else -> "HIDUPKAN"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isModuleConnected) fpAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.Fingerprint,
                                contentDescription = if (ignitionOn) "Matikan Motor via Sidik Jari" else "Hidupkan Motor via Sidik Jari",
                                tint = fpAccent,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "SIDIK JARI",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (showIgnition || showModeAman) {
                    Column(
                        modifier = Modifier
                            .weight(1.0f)
                            .height(126.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (showIgnition) {
                            val requireHoldToKill = isModuleConnected && ignitionOn && safeHoldEnabled
                            val showIgnitionOn = isModuleConnected && ignitionOn
                            HoldToConfirmCard(
                                requireHold = requireHoldToKill,
                                onConfirm = onToggleIgnition,
                                isHardwareReady = isModuleConnected,
                                onShortTapHint = { showHoldTip = true },
                                containerColor = if (showHoldTip) MaterialTheme.colorScheme.error else ignitionBgColor,
                                borderColor = if (showHoldTip) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    ignitionBorderColor
                                },
                                borderWidth = if (showIgnitionOn || showHoldTip || (isModuleConnected && lockModeAman)) 1.4.dp else 1.dp,
                                progressColor = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .graphicsLayer { alpha = offlineControlAlpha }
                                    .testTag("btn_ignition_toggle")
                            ) { isHolding, _ ->
                                val activeContent = when {
                                    showHoldTip -> Color.White
                                    isHolding -> Color.White
                                    showIgnitionOn -> ignitionOnContentColor
                                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.94f)
                                }
                                val barColor by animateColorAsState(
                                    targetValue = when {
                                        !isModuleConnected -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                        showIgnitionOn || isHolding || showHoldTip -> activeContent.copy(alpha = 0.88f)
                                        lockModeAman -> MaterialTheme.colorScheme.error
                                        else -> onlineTint
                                    },
                                    animationSpec = tween(260),
                                    label = "console_ignition_bar_color"
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.5.dp)
                                            .fillMaxHeight(0.72f)
                                            .clip(CircleShape)
                                            .background(barColor)
                                    )
                                    AnimatedIgnitionIconBadge(
                                        ignitionOn = showIgnitionOn,
                                        lockModeAman = isModuleConnected && lockModeAman,
                                        isHoldingOrTip = isHolding || showHoldTip,
                                        activeContentColor = activeContent,
                                        isDark = isDark,
                                        badgeSize = 32.dp,
                                        iconSize = 18.dp,
                                        cornerRadius = 10.dp
                                    )
                                    Text(
                                        text = when {
                                            isHolding -> "Matikan..."
                                            showHoldTip -> "Tahan 1 dtk!"
                                            else -> "Kontak"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = activeContent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!isHolding && !showHoldTip) {
                                        Surface(
                                            shape = STATE_PILL_SHAPE,
                                            color = if (showIgnitionOn) {
                                                activeContent.copy(alpha = 0.18f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHighest
                                            }
                                        ) {
                                            Text(
                                                text = if (!isModuleConnected) "--" else if (ignitionOn) "ON" else "OFF",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    letterSpacing = 0.5.sp
                                                ),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (showIgnitionOn) activeContent else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (showModeAman) {
                            val modeShape = MODE_SHAPE
                            val segmentShape = RoundedCornerShape(16.dp)
                            val amanInteraction = remember { MutableInteractionSource() }
                            val amanPressed by amanInteraction.collectIsPressedAsState()
                            val amanScaleState = animateFloatAsState(
                                targetValue = if (isModuleConnected && amanPressed) 0.96f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessHigh
                                ),
                                label = "mode_aman_scale"
                            )
                            val normalInteraction = remember { MutableInteractionSource() }
                            val normalPressed by normalInteraction.collectIsPressedAsState()
                            val normalScaleState = animateFloatAsState(
                                targetValue = if (isModuleConnected && normalPressed) 0.96f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessHigh
                                ),
                                label = "mode_normal_scale"
                            )
                            val latestModeAman by rememberUpdatedState(onModeAman)
                            val latestModeNormal by rememberUpdatedState(onModeNormal)
                            val showAmanActive = isModuleConnected && lockModeAman
                            val showNormalActive = isModuleConnected && !lockModeAman
                            val amanTitleColor = if (showAmanActive) lockOnContentColor else MaterialTheme.colorScheme.onSurfaceVariant
                            val normalTitleColor = if (showNormalActive) normalOnContentColor else MaterialTheme.colorScheme.onSurfaceVariant

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .graphicsLayer { alpha = offlineControlAlpha }
                                    .clip(modeShape)
                                    .background(restingTileBg)
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Segment 1: Aman (Kunci proteksi aktif)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .minimumInteractiveComponentSize()
                                        .graphicsLayer {
                                            val s = amanScaleState.value
                                            scaleX = s
                                            scaleY = s
                                        }
                                        .clip(segmentShape)
                                        .background(if (showAmanActive) lockBgColor else Color.Transparent)
                                        .clickable(
                                            interactionSource = amanInteraction,
                                            indication = if (isModuleConnected) ripple() else null,
                                            onClick = {
                                                if (latestModuleConnected) {
                                                    HapticHelper.vibrateTick(context, strong = false)
                                                }
                                                latestModeAman()
                                            }
                                        )
                                        .testTag("btn_mode_aman"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Aktifkan Mode Aman",
                                            tint = when {
                                                !isModuleConnected -> MaterialTheme.colorScheme.onSurfaceVariant
                                                showAmanActive -> lockOnContentColor
                                                else -> MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
                                            },
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Aman",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (showAmanActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            color = amanTitleColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Segment 2: Normal (Fungsi standar)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .minimumInteractiveComponentSize()
                                        .graphicsLayer {
                                            val s = normalScaleState.value
                                            scaleX = s
                                            scaleY = s
                                        }
                                        .clip(segmentShape)
                                        .background(if (showNormalActive) normalBgColor else Color.Transparent)
                                        .clickable(
                                            interactionSource = normalInteraction,
                                            indication = if (isModuleConnected) ripple() else null,
                                            onClick = {
                                                if (latestModuleConnected) {
                                                    HapticHelper.vibrateTick(context, strong = false)
                                                }
                                                latestModeNormal()
                                            }
                                        )
                                        .testTag("btn_mode_normal"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LockOpen,
                                            contentDescription = "Aktifkan Mode Normal",
                                            tint = when {
                                                !isModuleConnected -> MaterialTheme.colorScheme.onSurfaceVariant
                                                showNormalActive -> normalOnContentColor
                                                else -> onlineTint.copy(alpha = 0.9f)
                                            },
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Normal",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (showNormalActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            color = normalTitleColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class IgnitionIconVisualState {
    LOCKED,
    UNLOCKED_STANDBY,
    IGNITION_ON
}

@Composable
internal fun AnimatedIgnitionIconBadge(
    ignitionOn: Boolean,
    lockModeAman: Boolean,
    isHoldingOrTip: Boolean,
    activeContentColor: Color,
    isDark: Boolean,
    badgeSize: Dp = 32.dp,
    iconSize: Dp = 18.dp,
    cornerRadius: Dp = 10.dp,
    modifier: Modifier = Modifier
) {
    val visualState = when {
        ignitionOn -> IgnitionIconVisualState.IGNITION_ON
        lockModeAman -> IgnitionIconVisualState.LOCKED
        else -> IgnitionIconVisualState.UNLOCKED_STANDBY
    }

    val iconScale = remember { Animatable(1f) }
    val iconRotation = remember { Animatable(0f) }
    val haloProgress = remember { Animatable(1f) }
    var previousState by remember { mutableStateOf<IgnitionIconVisualState?>(null) }

    LaunchedEffect(visualState) {
        val prev = previousState
        previousState = visualState
        if (prev != null && prev != visualState) {
            launch {
                haloProgress.snapTo(0f)
                haloProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
                )
            }
            if (visualState == IgnitionIconVisualState.LOCKED) {
                launch {
                    iconScale.snapTo(0.84f)
                    iconScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                launch {
                    iconRotation.snapTo(-14f)
                    iconRotation.animateTo(10f, tween(75))
                    iconRotation.animateTo(-5f, tween(65))
                    iconRotation.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            } else {
                launch {
                    iconScale.snapTo(0.80f)
                    iconScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
                launch {
                    iconRotation.snapTo(-24f)
                    iconRotation.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            }
        }
    }

    val onlineTint = if (isDark) StatusOnline else StatusOnlineLight
    val badgeBg by animateColorAsState(
        targetValue = when {
            isHoldingOrTip -> activeContentColor.copy(alpha = 0.20f)
            visualState == IgnitionIconVisualState.IGNITION_ON -> activeContentColor.copy(alpha = 0.18f)
            visualState == IgnitionIconVisualState.LOCKED ->
                MaterialTheme.colorScheme.error.copy(alpha = if (isDark) 0.22f else 0.14f)
            else -> onlineTint.copy(alpha = if (isDark) 0.20f else 0.14f)
        },
        animationSpec = tween(260),
        label = "ignition_badge_bg"
    )
    val badgeBorder by animateColorAsState(
        targetValue = when {
            isHoldingOrTip -> activeContentColor.copy(alpha = 0.45f)
            visualState == IgnitionIconVisualState.IGNITION_ON -> activeContentColor.copy(alpha = 0.36f)
            visualState == IgnitionIconVisualState.LOCKED -> MaterialTheme.colorScheme.error.copy(alpha = 0.65f)
            else -> onlineTint.copy(alpha = 0.60f)
        },
        animationSpec = tween(260),
        label = "ignition_badge_border"
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            isHoldingOrTip -> activeContentColor
            visualState == IgnitionIconVisualState.IGNITION_ON -> activeContentColor
            visualState == IgnitionIconVisualState.LOCKED -> MaterialTheme.colorScheme.error
            else -> onlineTint
        },
        animationSpec = tween(240),
        label = "ignition_icon_tint"
    )
    val haloColor = when (visualState) {
        IgnitionIconVisualState.LOCKED -> MaterialTheme.colorScheme.error
        IgnitionIconVisualState.UNLOCKED_STANDBY -> onlineTint
        IgnitionIconVisualState.IGNITION_ON -> activeContentColor
    }
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .size(badgeSize)
            .clip(shape)
            .background(badgeBg),
        contentAlignment = Alignment.Center
    ) {
        if (haloProgress.value < 0.99f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = haloProgress.value
                val radius = (size.minDimension * 0.24f) + (size.minDimension * 0.46f * p)
                drawCircle(
                    color = haloColor.copy(alpha = (1f - p) * 0.55f),
                    radius = radius,
                    style = Stroke(width = (2.2f * (1f - p * 0.5f)).dp.toPx())
                )
            }
        }
        AnimatedContent(
            targetState = visualState,
            transitionSpec = {
                (scaleIn(
                    initialScale = 0.62f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ) + fadeIn(tween(180))) togetherWith (scaleOut(
                    targetScale = 0.62f,
                    animationSpec = tween(120)
                ) + fadeOut(tween(120)))
            },
            label = "ignition_icon_morph"
        ) { target ->
            Icon(
                imageVector = if (target == IgnitionIconVisualState.LOCKED) {
                    Icons.Filled.Lock
                } else {
                    Icons.Filled.PowerSettingsNew
                },
                contentDescription = when (target) {
                    IgnitionIconVisualState.LOCKED -> "Kontak terkunci Mode Aman"
                    IgnitionIconVisualState.IGNITION_ON -> "Matikan Kontak"
                    IgnitionIconVisualState.UNLOCKED_STANDBY -> "Nyalakan Kontak"
                },
                tint = iconTint,
                modifier = Modifier
                    .size(iconSize)
                    .graphicsLayer {
                        scaleX = iconScale.value
                        scaleY = iconScale.value
                        rotationZ = iconRotation.value
                    }
            )
        }
    }
}

@Composable
private fun StatePillChip(
    label: String,
    active: Boolean,
    activeColor: Color
) {
    val chipRestingBg = MaterialTheme.colorScheme.surfaceContainerHighest
    val bg by animateColorAsState(
        targetValue = if (active) activeColor else chipRestingBg,
        label = "state_pill_bg_$label"
    )
    val fg by animateColorAsState(
        targetValue = if (active) {
            if (activeColor.luminance() > 0.44f) Color(0xFF062111) else Color.White
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
        },
        label = "state_pill_fg_$label"
    )
    Box(
        modifier = Modifier
            .clip(STATE_PILL_SHAPE)
            .background(bg)
            .padding(horizontal = 5.dp, vertical = 1.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.5.sp,
                lineHeight = 10.sp,
                letterSpacing = 0.5.sp
            ),
            fontWeight = FontWeight.ExtraBold,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun StarterOrbCanvas(
    ignitionOn: Boolean,
    isStarterPressed: Boolean,
    starterAccent: Color,
    tickColor: Color,
    smartClickCount: Int = 0,
    isSmartProcessing: Boolean = false
) {
    val isSmartActive = smartClickCount > 0 || isSmartProcessing

    val smartPulse = if (isSmartActive) {
        val pulseTransition = rememberInfiniteTransition(label = "console_smart_pulse")
        val ringExpansion = pulseTransition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.22f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (isSmartProcessing) 350 else 520, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "smart_ring_expand"
        )
        val pulseAlpha = pulseTransition.animateFloat(
            initialValue = 0.22f,
            targetValue = 0.82f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (isSmartProcessing) 350 else 520, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "smart_pulse_alpha"
        )
        ringExpansion to pulseAlpha
    } else {
        null
    }

    val glowState = if (ignitionOn && !isStarterPressed && !isSmartActive) {
        val enginePulse = rememberInfiniteTransition(label = "console_starter_pulse")
        val glow = enginePulse.animateFloat(
            initialValue = 0.16f,
            targetValue = 0.42f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "console_glow_alpha"
        )
        val ring = enginePulse.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "console_ring_expansion"
        )
        glow to ring
    } else {
        null
    }

    val spinState = if (isStarterPressed || isSmartProcessing) {
        val crankTransition = rememberInfiniteTransition(label = "console_crank_pulse")
        crankTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (isSmartProcessing) 500 else 780, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "console_crank_spin"
        )
    } else {
        null
    }

    val sweepColors = remember(starterAccent, ignitionOn, isSmartActive) {
        listOf(
            starterAccent.copy(alpha = if (isSmartActive) 0.98f else if (ignitionOn) 0.92f else 0.52f),
            Color.White.copy(alpha = if (isSmartActive) 0.65f else if (ignitionOn) 0.34f else 0.16f),
            starterAccent.copy(alpha = if (isSmartActive) 0.85f else if (ignitionOn) 0.68f else 0.30f),
            starterAccent.copy(alpha = if (isSmartActive) 0.98f else if (ignitionOn) 0.92f else 0.52f)
        )
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val baseRadius = size.minDimension * 0.39f
        val pulseGlowAlpha = smartPulse?.second?.value ?: glowState?.first?.value ?: if (isStarterPressed) 0.48f else 0.12f
        val pulseRingExpansion = smartPulse?.first?.value ?: glowState?.second?.value ?: 1.0f
        val glowAlpha = when {
            isSmartActive -> pulseGlowAlpha * 0.85f
            isStarterPressed -> 0.52f
            ignitionOn -> pulseGlowAlpha
            else -> 0.14f
        }
        val outerRadius = if (isSmartActive) {
            baseRadius * 1.55f * pulseRingExpansion
        } else if (ignitionOn && !isStarterPressed) {
            baseRadius * 1.46f * pulseRingExpansion
        } else {
            baseRadius * 1.40f
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    starterAccent.copy(alpha = glowAlpha),
                    Color.Transparent
                ),
                center = center,
                radius = outerRadius
            ),
            center = center,
            radius = outerRadius
        )

        val tickOuter = baseRadius + 8.dp.toPx()
        val tickInner = baseRadius + 4.dp.toPx()
        val tickStroke = 1.3.dp.toPx()
        val activeTickColor = if (isSmartActive || ignitionOn || isStarterPressed) {
            starterAccent.copy(alpha = if (isSmartActive) 0.70f else 0.45f)
        } else {
            tickColor
        }
        for ((cosVal, sinVal) in CONSOLE_TICK_TRIG) {
            drawLine(
                color = activeTickColor,
                start = Offset(
                    center.x + tickInner * cosVal,
                    center.y + tickInner * sinVal
                ),
                end = Offset(
                    center.x + tickOuter * cosVal,
                    center.y + tickOuter * sinVal
                ),
                strokeWidth = tickStroke,
                cap = StrokeCap.Round
            )
        }

        if (smartPulse != null) {
            val (expansion, pAlpha) = smartPulse
            drawCircle(
                color = starterAccent.copy(alpha = pAlpha.value * 0.65f),
                radius = baseRadius * expansion.value,
                style = Stroke(width = 2.5.dp.toPx())
            )
        } else if (ignitionOn && !isStarterPressed) {
            drawCircle(
                color = starterAccent.copy(alpha = pulseGlowAlpha * 0.45f),
                radius = baseRadius * pulseRingExpansion,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        drawCircle(
            brush = Brush.sweepGradient(
                colors = sweepColors,
                center = center
            ),
            radius = baseRadius,
            style = Stroke(width = 3.dp.toPx())
        )

        drawCircle(
            color = starterAccent.copy(alpha = if (isSmartActive) 0.35f else if (ignitionOn) 0.24f else 0.12f),
            radius = baseRadius - 5.dp.toPx(),
            style = Stroke(width = 1.dp.toPx())
        )

        if (isStarterPressed || isSmartProcessing) {
            drawArc(
                color = starterAccent,
                startAngle = spinState?.value ?: 0f,
                sweepAngle = if (isSmartProcessing) 160f else 120f,
                useCenter = false,
                topLeft = Offset(center.x - baseRadius, center.y - baseRadius),
                size = Size(baseRadius * 2f, baseRadius * 2f),
                style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
