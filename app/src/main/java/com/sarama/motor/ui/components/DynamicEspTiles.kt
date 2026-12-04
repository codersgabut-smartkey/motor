package com.sarama.motor.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.network.DynamicControlType
import com.sarama.motor.network.DynamicFeatureItem
import com.sarama.motor.network.HapticHelper
import com.sarama.motor.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val DockTileShape = RoundedCornerShape(18.dp)
private val DockPillShape = CircleShape

@Composable
internal fun CompactIconDockTile(
    item: CompactDockIconItem,
    modifier: Modifier = Modifier
) {
    val shape = DockTileShape
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isFlashing by remember { mutableStateOf(false) }
    var isHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableStateOf(0f) }
    var showHoldHint by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latestOnClick by rememberUpdatedState(item.onClick)
    val latestRequireHold by rememberUpdatedState(item.requireHold)

    LaunchedEffect(item.pulseNonce) {
        if (item.pulseNonce > 0L) {
            isFlashing = true
            delay(700L)
            isFlashing = false
        }
    }

    LaunchedEffect(showHoldHint) {
        if (showHoldHint) {
            delay(1300L)
            showHoldHint = false
        }
    }

    val isHardwareOffline = !item.isHardwareReady
    val isHighlighted = !isHardwareOffline && (item.isActive || isFlashing || isHolding)
    val onFillColor = if (item.accentColor.luminance() > 0.44f) Color(0xFF07130D) else Color.White
    val errorFill = MaterialTheme.colorScheme.error
    val onErrorFill = if (errorFill.luminance() > 0.44f) Color(0xFF1A0608) else Color.White
    val tileScaleState = animateFloatAsState(
        targetValue = when {
            isHardwareOffline -> 1f
            isPressed || isHolding -> 0.94f
            isFlashing -> 1.03f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "dock_scale_${item.id}"
    )
    val isHardwareMuted = isHardwareOffline && !showHoldHint
    val restingTileBg = if (isHardwareMuted) {
        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val disabledTileBg = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.60f)
    val bgColor by animateColorAsState(
        targetValue = when {
            !item.isEnabled -> disabledTileBg
            showHoldHint -> errorFill
            isHighlighted -> item.accentColor
            else -> restingTileBg
        },
        animationSpec = tween(110),
        label = "dock_bg_${item.id}"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            showHoldHint -> onErrorFill.copy(alpha = 0.55f)
            isHighlighted -> Color.White.copy(alpha = 0.35f)
            else -> Color.Transparent
        },
        animationSpec = tween(110),
        label = "dock_border_${item.id}"
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            !item.isEnabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            showHoldHint -> onErrorFill
            isHighlighted -> onFillColor
            isHardwareMuted -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f)
        },
        animationSpec = tween(100),
        label = "dock_icon_${item.id}"
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            !item.isEnabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.48f)
            showHoldHint -> onErrorFill
            isHighlighted -> onFillColor
            isHardwareMuted -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.68f)
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
        },
        animationSpec = tween(100),
        label = "dock_label_${item.id}"
    )

    val badgeText = if (isHardwareOffline) {
        null
    } else {
        item.statusBadge ?: when {
            showHoldHint -> "1 dtk"
            isFlashing -> "OK"
            else -> null
        }
    }
    val displayLabel = when {
        isHolding -> "Tahan..."
        showHoldHint -> "Tahan!"
        else -> item.label
    }

    val effectiveRequireHold = item.requireHold && item.isHardwareReady
    val gestureModifier = if (effectiveRequireHold && item.isEnabled) {
        Modifier.pointerInput(item.id, item.isEnabled, item.isHardwareReady) {
            detectTapGestures(
                onPress = {
                    if (!latestRequireHold) {
                        latestOnClick()
                        return@detectTapGestures
                    }
                    isHolding = true
                    holdProgress = 0f
                    HapticHelper.vibrateTick(context, strong = false)
                    var confirmed = false
                    val holdJob: Job = scope.launch {
                        val durationMs = 900L
                        val steps = 30
                        val stepDelay = durationMs / steps
                        for (i in 1..steps) {
                            delay(stepDelay)
                            holdProgress = i / steps.toFloat()
                        }
                        confirmed = true
                        isHolding = false
                        holdProgress = 0f
                        HapticHelper.vibrateTick(context, strong = true)
                        latestOnClick()
                    }
                    var released = false
                    try {
                        released = tryAwaitRelease()
                    } finally {
                        if (!confirmed) {
                            holdJob.cancel()
                            isHolding = false
                            holdProgress = 0f
                            if (released) {
                                showHoldHint = true
                                HapticHelper.vibrateTick(context, strong = false)
                            }
                        }
                    }
                }
            )
        }
    } else {
        Modifier.clickable(
            enabled = item.isEnabled,
            interactionSource = interactionSource,
            indication = if (isHardwareOffline) null else ripple(),
            onClick = {
                if (!isHardwareOffline) {
                    HapticHelper.vibrateTick(context, strong = false)
                }
                latestOnClick()
            }
        )
    }

    Box(
        modifier = modifier
            .height(54.dp)
            .graphicsLayer {
                val s = tileScaleState.value
                scaleX = s
                scaleY = s
                alpha = when {
                    !item.isEnabled -> 0.48f
                    isHardwareOffline -> 0.46f
                    else -> 1f
                }
            }
            .clip(shape)
            .background(bgColor)
            .then(gestureModifier)
            .testTag(item.testTag)
    ) {
        if (isHolding && holdProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(item.accentColor.copy(alpha = 0.24f * holdProgress))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(holdProgress)
                    .height(3.dp)
                    .background(item.accentColor)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            if (badgeText != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(
                            when {
                                showHoldHint -> onErrorFill.copy(alpha = 0.22f)
                                isHighlighted -> onFillColor.copy(alpha = 0.20f)
                                else -> MaterialTheme.colorScheme.surfaceContainerHighest
                            }
                        )
                        .padding(horizontal = 4.dp, vertical = 0.5.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 7.5.sp,
                            lineHeight = 9.sp
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            showHoldHint -> onErrorFill
                            isHighlighted -> onFillColor
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            } else if (item.requireHold) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = "Pengaman tahan aktif",
                    tint = if (isHighlighted) onFillColor.copy(alpha = 0.80f) else item.accentColor.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(10.dp)
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (isHighlighted) onFillColor.copy(alpha = 0.16f) else Color.Transparent
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.iconRes != null) {
                        Icon(
                            painter = painterResource(id = item.iconRes),
                            contentDescription = item.contentDescription,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.contentDescription,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = displayLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = if (isHighlighted || showHoldHint) FontWeight.Bold else FontWeight.Medium,
                    color = labelColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun CompactInlineUtilityPill(
    item: CompactDockIconItem,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shape = DockPillShape
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHardwareOffline = !item.isHardwareReady
    val pillScaleState = animateFloatAsState(
        targetValue = if (!isHardwareOffline && isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "util_press_${item.id}"
    )
    val onFillColor = if (item.accentColor.luminance() > 0.44f) Color(0xFF07130D) else Color.White
    val restingPillBg = if (isHardwareOffline) {
        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val showActive = !isHardwareOffline && item.isActive
    val bgColor by animateColorAsState(
        targetValue = if (showActive) {
            item.accentColor
        } else {
            restingPillBg
        },
        animationSpec = tween(durationMillis = 110),
        label = "util_bg_${item.id}"
    )
    val borderColor by animateColorAsState(
        targetValue = if (showActive) {
            Color.White.copy(alpha = 0.35f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = 110),
        label = "util_border_${item.id}"
    )
    val contentTint by animateColorAsState(
        targetValue = when {
            showActive -> onFillColor
            isHardwareOffline -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f)
        },
        animationSpec = tween(durationMillis = 100),
        label = "util_icon_${item.id}"
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            showActive -> onFillColor
            isHardwareOffline -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.68f)
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
        },
        animationSpec = tween(durationMillis = 100),
        label = "util_label_${item.id}"
    )
    val iconScaleState = animateFloatAsState(
        targetValue = if (showActive) 1.10f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "util_scale_${item.id}"
    )

    val latestUtilClick by rememberUpdatedState(item.onClick)
    val latestHardwareReady by rememberUpdatedState(item.isHardwareReady)

    Box(
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                val s = pillScaleState.value
                scaleX = s
                scaleY = s
                alpha = if (isHardwareOffline) 0.46f else 1f
            }
            .clip(shape)
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = if (isHardwareOffline) null else ripple(),
                onClick = {
                    if (latestHardwareReady) {
                        HapticHelper.vibrateTick(context, strong = false)
                    }
                    latestUtilClick()
                }
            )
            .testTag(item.testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
        ) {
            if (item.iconRes != null) {
                Icon(
                    painter = painterResource(id = item.iconRes),
                    contentDescription = item.contentDescription,
                    tint = contentTint,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer {
                            val s = iconScaleState.value
                            scaleX = s
                            scaleY = s
                        }
                )
            } else {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.contentDescription,
                    tint = contentTint,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer {
                            val s = iconScaleState.value
                            scaleX = s
                            scaleY = s
                        }
                )
            }
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (item.isActive) FontWeight.Bold else FontWeight.Medium,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun DynamicGaugeTile(
    item: DynamicFeatureItem,
    modifier: Modifier = Modifier
) {
    val isWarn = item.isWarningActive
    val animatedFraction by animateFloatAsState(
        targetValue = item.normalizedFraction,
        animationSpec = tween(durationMillis = 320),
        label = "gauge_sweep_${item.id}"
    )
    val gaugeColor by animateColorAsState(
        targetValue = if (isWarn) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "gauge_color_${item.id}"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Surface(
        color = if (isWarn) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.42f) else MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 1.dp,
        modifier = modifier
            .height(132.dp)
            .testTag("dynamic_gauge_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = resolveFeatureIcon(item.iconKey, DynamicControlType.GAUGE),
                    contentDescription = item.label,
                    tint = gaugeColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier.size(66.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 7.dp.toPx()
                    val pad = strokePx / 2f
                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                    val topLeft = Offset(pad, pad)

                    drawArc(
                        color = trackColor,
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = gaugeColor,
                        startAngle = 140f,
                        sweepAngle = 260f * animatedFraction,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }

                Text(
                    text = item.formatValueDisplay(),
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isWarn) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }

            Text(
                text = if (isWarn) "Peringatan ambang batas" else "${item.minValue.toInt()} – ${item.maxValue.toInt()} ${item.unit}".trim(),
                style = MaterialTheme.typography.labelSmall,
                color = if (isWarn) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun DynamicSliderTile(
    item: DynamicFeatureItem,
    isHardwareReady: Boolean = true,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (Float) -> Unit
) {
    var localValue by remember(item.id, item.currentValue) {
        mutableStateOf(item.currentValue.coerceIn(item.minValue, item.maxValue))
    }
    val stepsCount = remember(item.minValue, item.maxValue, item.step) {
        val span = item.maxValue - item.minValue
        if (item.step > 0f && span > item.step) {
            val count = (span / item.step).roundToInt() - 1
            count.coerceIn(0, 50)
        } else {
            0
        }
    }
    val offlineInteraction = remember { MutableInteractionSource() }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (isHardwareReady) 1f else 0.48f }
            .then(
                if (!isHardwareReady) {
                    Modifier.clickable(
                        interactionSource = offlineInteraction,
                        indication = null,
                        onClick = { onValueChangeFinished(localValue) }
                    )
                } else {
                    Modifier
                }
            )
            .testTag("dynamic_slider_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = resolveFeatureIcon(item.iconKey, DynamicControlType.SLIDER),
                    contentDescription = item.label,
                    tint = if (isHardwareReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isHardwareReady) item.copy(currentValue = localValue).formatValueDisplay() else "--",
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isHardwareReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Slider(
                value = localValue,
                enabled = isHardwareReady,
                onValueChange = { next ->
                    if (!isHardwareReady) return@Slider
                    localValue = next
                    onValueChange(next)
                },
                onValueChangeFinished = {
                    if (!isHardwareReady) return@Slider
                    onValueChangeFinished(localValue)
                },
                valueRange = item.minValue..item.maxValue,
                steps = stepsCount,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("slider_dynamic_${item.id}")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${item.minValue.toInt()} ${item.unit}".trim(),
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${item.maxValue.toInt()} ${item.unit}".trim(),
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun resolveFeatureIcon(iconKey: String, type: DynamicControlType): ImageVector {
    val key = iconKey.lowercase()
    return when {
        key.contains("volt") || key.contains("batt") || key.contains("aki") || key.contains("power") -> Icons.Filled.Bolt
        key.contains("temp") || key.contains("suhu") || key.contains("heat") -> Icons.Filled.Thermostat
        key.contains("speed") || key.contains("rpm") -> Icons.Filled.Speed
        key.contains("light") || key.contains("led") || key.contains("lamp") -> Icons.Filled.Lightbulb
        key.contains("beam") || key.contains("flash") -> Icons.Filled.FlashlightOn
        key.contains("alarm") || key.contains("hazard") || key.contains("sirine") -> Icons.Filled.NotificationsActive
        key.contains("lock") || key.contains("aman") -> Icons.Filled.Lock
        key.contains("fuel") || key.contains("bbm") -> Icons.Filled.WaterDrop
        key.contains("sensor") -> Icons.Filled.Sensors
        key.contains("chip") || key.contains("esp") || key.contains("mcu") -> Icons.Filled.Memory
        type == DynamicControlType.GAUGE -> Icons.Filled.ElectricMeter
        type == DynamicControlType.SLIDER -> Icons.Filled.Tune
        type == DynamicControlType.SWITCH -> Icons.Filled.ToggleOn
        else -> Icons.Filled.PowerSettingsNew
    }
}
