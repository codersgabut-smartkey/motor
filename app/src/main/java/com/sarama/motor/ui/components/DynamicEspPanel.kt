package com.sarama.motor.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.network.DynamicFeatureItem
import com.sarama.motor.network.EspHandshakeConfig
import com.sarama.motor.ui.theme.JetBrainsMonoFamily
import com.sarama.motor.ui.theme.StatusInfo
import com.sarama.motor.ui.theme.StatusInfoLight
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusOnlineLight
import com.sarama.motor.ui.theme.StatusWarning
import com.sarama.motor.ui.theme.StatusWarningLight
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import com.sarama.motor.viewmodel.WifiMotorViewModel

@Immutable
data class CompactDockIconItem(
    val id: String,
    val label: String,
    val contentDescription: String,
    val icon: ImageVector,
    val isActive: Boolean,
    val accentColor: Color,
    val testTag: String,
    val onClick: () -> Unit,
    val isEnabled: Boolean = true,
    val isToggle: Boolean = true,
    val statusBadge: String? = null,
    val pulseNonce: Long = 0L,
    val requireHold: Boolean = false,
    val isHardwareReady: Boolean = true,
    @DrawableRes val iconRes: Int? = null
)

@Composable
fun DynamicEspSection(
    config: EspHandshakeConfig?,
    wemosSecondaryIcons: List<CompactDockIconItem>,
    appUtilityIcons: List<CompactDockIconItem>,
    onToggleSwitch: (DynamicFeatureItem, Boolean) -> Unit,
    onPreviewSlider: (String, Float) -> Unit,
    onCommitSlider: (DynamicFeatureItem, Float) -> Unit,
    rssiThresholdDbm: Int? = null,
    liveRssiDbm: Int? = null,
    autoStartEnabled: Boolean = false,
    isModuleConnected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val gauges = config?.gauges.orEmpty()
    val sliders = config?.sliders.orEmpty()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Permanent 4-Column Compact Icon Grid (matching Sarama_SmartKey firmware functions)
        if (wemosSecondaryIcons.isNotEmpty()) {
            val isDark = isCockpitDarkTheme()
            val readyTint = if (isModuleConnected) {
                if (isDark) StatusOnline else StatusOnlineLight
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "KENDALI MOTOR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isModuleConnected) "● Terhubung" else "○ Menunggu Koneksi",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = readyTint
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                wemosSecondaryIcons.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowItems.forEach { item ->
                            CompactIconDockTile(
                                item = item,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(4 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Live Auto-Start Sensitivity & Signal Calibration Bar (only shown when Jarak +/- controls are present)
        val hasJarakControls = wemosSecondaryIcons.any { it.id == "jarak_plus" || it.id == "jarak_min" }
        if (hasJarakControls && rssiThresholdDbm != null) {
            RssiSensitivityStatusBar(
                thresholdDbm = rssiThresholdDbm,
                liveRssiDbm = liveRssiDbm,
                autoStartEnabled = autoStartEnabled,
                isModuleConnected = isModuleConnected
            )
        }

        // Compact 1-Row App Utility Strip (Pemanas, HUD Stang, Melayang)
        if (appUtilityIcons.isNotEmpty()) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                appUtilityIcons.forEach { item ->
                    CompactInlineUtilityPill(
                        item = item,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Optional Telemetry Gauges
        if (gauges.isNotEmpty()) {
            gauges.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { gauge ->
                        DynamicGaugeTile(
                            item = gauge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Optional Sliders
        sliders.forEach { sliderItem ->
            DynamicSliderTile(
                item = sliderItem,
                isHardwareReady = isModuleConnected,
                onValueChange = { nextVal -> onPreviewSlider(sliderItem.id, nextVal) },
                onValueChangeFinished = { finalVal -> onCommitSlider(sliderItem, finalVal) }
            )
        }
    }
}

@Composable
private fun RssiSensitivityStatusBar(
    thresholdDbm: Int,
    liveRssiDbm: Int?,
    autoStartEnabled: Boolean,
    isModuleConnected: Boolean
) {
    val isExtreme = WifiMotorViewModel.isRssiThresholdExtreme(thresholdDbm)
    val cutoffDbm = (thresholdDbm - WifiMotorViewModel.RSSI_HYSTERESIS_DBM).coerceAtLeast(-90)
    val validLiveRssi = if (isModuleConnected) liveRssiDbm?.takeIf { it in -100..-15 } else null
    val onMetersText = WifiMotorViewModel.formatMeterEstimate(WifiMotorViewModel.estimateMetersFromRssi(thresholdDbm))
    val offMetersText = WifiMotorViewModel.formatMeterEstimate(WifiMotorViewModel.estimateMetersFromRssi(cutoffDbm))
    val liveMetersText = validLiveRssi?.let {
        WifiMotorViewModel.formatMeterEstimate(WifiMotorViewModel.estimateMetersFromRssi(it))
    }

    val isDark = isCockpitDarkTheme()
    val onlineTint = if (isDark) StatusOnline else StatusOnlineLight
    val infoTint = if (isDark) StatusInfo else StatusInfoLight
    val warningTint = if (isDark) StatusWarning else StatusWarningLight

    val zoneLabel: String
    val accentColor: Color
    when {
        validLiveRssi == null -> {
            zoneLabel = WifiMotorViewModel.describeRssiThreshold(thresholdDbm)
            accentColor = if (isExtreme) warningTint else infoTint
        }
        validLiveRssi >= thresholdDbm -> {
            zoneLabel = if (autoStartEnabled) "Dekat • Siap Nyala Otomatis" else "Dekat • Dalam Jangkauan"
            accentColor = onlineTint
        }
        validLiveRssi >= cutoffDbm -> {
            zoneLabel = "Jarak Aman"
            accentColor = infoTint
        }
        else -> {
            zoneLabel = if (autoStartEnabled) "Jauh • Siap Mati Otomatis" else "Jauh • Di Luar Jangkauan"
            accentColor = warningTint
        }
    }

    // Scale signal meter left (-90 dBm = far/weak) -> right (-42 dBm = close/strong)
    val minScale = -90f
    val maxScale = -42f
    val scaleSpan = maxScale - minScale
    fun toFraction(dbm: Int): Float = ((dbm - minScale) / scaleSpan).coerceIn(0f, 1f)

    val offFrac = toFraction(cutoffDbm)
    val onFrac = toFraction(thresholdDbm)
    val targetLiveFrac = validLiveRssi?.let { toFraction(it) } ?: 0f
    val animatedLiveFrac by animateFloatAsState(
        targetValue = targetLiveFrac,
        animationSpec = tween(durationMillis = 320),
        label = "live_rssi_bar"
    )
    val trackBg = MaterialTheme.colorScheme.surfaceContainerHighest
    val onSurface = MaterialTheme.colorScheme.onSurface

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bar_rssi_sensitivity")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jarak Otomatis • $zoneLabel",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = if (validLiveRssi != null || isExtreme) accentColor else onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (validLiveRssi != null && liveMetersText != null) {
                        "Jarak $liveMetersText"
                    } else {
                        "Sinyal: —"
                    },
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    fontWeight = FontWeight.Bold,
                    color = if (validLiveRssi != null) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            ) {
                val trackHeight = 4.dp.toPx()
                val centerY = size.height / 2f
                val topY = centerY - trackHeight / 2f
                val corner = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f, trackHeight / 2f)

                // Base track
                drawRoundRect(
                    color = trackBg,
                    topLeft = Offset(0f, topY),
                    size = Size(size.width, trackHeight),
                    cornerRadius = corner
                )

                // Hysteresis hold band [offFrac .. onFrac]
                val offX = size.width * offFrac
                val onX = size.width * onFrac
                if (onX > offX) {
                    drawRect(
                        color = infoTint.copy(alpha = 0.24f),
                        topLeft = Offset(offX, topY),
                        size = Size(onX - offX, trackHeight)
                    )
                }

                // Auto-ON active zone [onFrac .. 1f]
                drawRoundRect(
                    color = onlineTint.copy(alpha = 0.28f),
                    topLeft = Offset(onX, topY),
                    size = Size((size.width - onX).coerceAtLeast(0f), trackHeight),
                    cornerRadius = corner
                )

                // Live RSSI fill + indicator dot
                if (validLiveRssi != null) {
                    val liveX = (size.width * animatedLiveFrac).coerceIn(0f, size.width)
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(0f, topY),
                        size = Size(liveX, trackHeight),
                        cornerRadius = corner
                    )
                    drawCircle(
                        color = accentColor,
                        radius = 4.2.dp.toPx(),
                        center = Offset(liveX, centerY)
                    )
                }

                // Threshold markers (OFF cutoff & ON target)
                drawLine(
                    color = warningTint.copy(alpha = 0.85f),
                    start = Offset(offX, centerY - 4.dp.toPx()),
                    end = Offset(offX, centerY + 4.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = onSurface.copy(alpha = 0.90f),
                    start = Offset(onX, centerY - 4.5.dp.toPx()),
                    end = Offset(onX, centerY + 4.5.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Aktif ≤ $onMetersText • Mati > $offMetersText",
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (autoStartEnabled) "Otomatis Aktif" else "Otomatis Mati",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = if (autoStartEnabled) onlineTint else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
