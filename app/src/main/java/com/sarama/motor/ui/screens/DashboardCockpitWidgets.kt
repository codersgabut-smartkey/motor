package com.sarama.motor.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.R
import com.sarama.motor.data.rememberBundledDrawableBitmap
import com.sarama.motor.data.rememberMotorPhotoBitmap
import com.sarama.motor.ui.components.AnimatedSaramaBrandTitle
import com.sarama.motor.ui.components.PulsingWifiSignalIcon
import com.sarama.motor.ui.components.SmartIgnitionConsoleCard
import com.sarama.motor.ui.components.WsSignalCompactBadge
import com.sarama.motor.ui.components.WsSignalStatus
import com.sarama.motor.ui.components.rememberWifiScanAccentColor
import com.sarama.motor.ui.theme.HeroOverlayTextMuted
import com.sarama.motor.ui.theme.HeroOverlayTextMutedLight
import com.sarama.motor.ui.theme.HeroScrimBottom
import com.sarama.motor.ui.theme.HeroScrimLightBottom
import com.sarama.motor.ui.theme.HeroScrimLightMid
import com.sarama.motor.ui.theme.HeroScrimLightTop
import com.sarama.motor.ui.theme.HeroScrimMid
import com.sarama.motor.ui.theme.HeroScrimTop
import com.sarama.motor.ui.theme.JetBrainsMonoFamily
import com.sarama.motor.ui.theme.LightBg
import com.sarama.motor.ui.theme.StatusDangerLight
import com.sarama.motor.ui.theme.StatusDangerSoft
import com.sarama.motor.ui.theme.StatusInfo
import com.sarama.motor.ui.theme.StatusInfoLight
import com.sarama.motor.ui.theme.StatusOnlineBright
import com.sarama.motor.ui.theme.StatusOnlineLight
import com.sarama.motor.ui.theme.StatusWarning
import com.sarama.motor.ui.theme.StatusWarningBright
import com.sarama.motor.ui.theme.StatusWarningLight
import com.sarama.motor.ui.theme.TextPrimaryLight
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import com.sarama.motor.viewmodel.ConnectionBannerState
import com.sarama.motor.viewmodel.WarmUpTimerState
import java.io.File

private val HeroDarkScrimBrush = Brush.verticalGradient(
    colors = listOf(HeroScrimTop, HeroScrimMid, HeroScrimBottom)
)
private val HeroLightScrimBrush = Brush.verticalGradient(
    colors = listOf(HeroScrimLightTop, HeroScrimLightMid, HeroScrimLightBottom)
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SmartCockpitConsoleSurface(
    targetIp: String,
    isHotspotReady: Boolean,
    isHotspotActive: Boolean,
    isWebSocketConnected: Boolean,
    autoReconnectAttempt: Int,
    wsSignalStatus: WsSignalStatus,
    motorName: String,
    brandModel: String,
    plateNumber: String,
    motorPhotoPath: String,
    isModuleConnected: Boolean,
    isQuickReconnecting: Boolean,
    isAutoReconnecting: Boolean,
    isScanning: Boolean = false,
    ignitionOn: Boolean,
    lockModeAman: Boolean,
    autoStartOn: Boolean,
    remoteFisikOn: Boolean,
    showAutoStartIndicator: Boolean,
    showRemoteIndicator: Boolean,
    isStarterPressed: Boolean,
    engineStartedInCycle: Boolean,
    safeHoldEnabled: Boolean,
    connectionState: ConnectionBannerState,
    showStarter: Boolean,
    showFingerprintStart: Boolean = false,
    showIgnition: Boolean,
    showModeAman: Boolean,
    moduleBatteryVolts: Float? = null,
    moduleTempC: Float? = null,
    isBleActive: Boolean = false,
    smartClickCount: Int = 0,
    isSmartProcessing: Boolean = false,
    onConfigureIpClick: () -> Unit,
    onCopyIpLongClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onQuickSwitchMotorClick: () -> Unit,
    onToggleGloveMode: () -> Unit = {},
    onOpenHotspotSettings: () -> Unit = {},
    onAutoScan: () -> Unit = {},
    onStarterPressDown: () -> Unit,
    onStarterRelease: () -> Unit,
    onFingerprintStartClick: () -> Unit = {},
    onToggleIgnition: () -> Unit,
    onModeAman: () -> Unit,
    onModeNormal: () -> Unit
) {
    val isDark = isCockpitDarkTheme()
    val customPhotoExists = remember(motorPhotoPath) {
        motorPhotoPath.isNotBlank() && File(motorPhotoPath).exists()
    }
    val customPhoto by rememberMotorPhotoBitmap(
        photoPath = motorPhotoPath,
        maxDimension = 1080,
        enabled = customPhotoExists
    )
    val cockpitTokens = com.sarama.motor.ui.theme.LocalCockpitDesignTokens.current
    val defaultHeroPhoto by rememberBundledDrawableBitmap(
        resId = cockpitTokens.heroDrawableRes,
        maxDimension = 1080,
        enabled = !customPhotoExists
    )
    val sendingMessage = (connectionState as? ConnectionBannerState.Sending)?.label
    val heroPrimaryText = if (isDark) Color.White else TextPrimaryLight
    val heroMutedText = if (isDark) HeroOverlayTextMuted else HeroOverlayTextMutedLight
    val heroChipBg = if (isDark) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.90f)
    }
    val heroInfoAccent = if (isDark) StatusInfo else StatusInfoLight
    val heroOnlineAccent = if (isDark) StatusOnlineBright else StatusOnlineLight
    val heroWarningAccent = if (isDark) StatusWarningBright else StatusWarningLight
    val heroDangerAccent = if (isDark) StatusDangerSoft else StatusDangerLight
    val heroScanAccent = rememberWifiScanAccentColor(
        isScanning = isScanning,
        primaryColor = heroInfoAccent,
        secondaryColor = heroWarningAccent
    )
    val headerStatusColor = when {
        isScanning -> heroScanAccent
        isAutoReconnecting -> heroWarningAccent
        isModuleConnected && isWebSocketConnected -> heroOnlineAccent
        isModuleConnected -> heroWarningAccent
        isHotspotReady -> heroInfoAccent
        else -> heroDangerAccent
    }
    val heroWarningSolid = if (isDark) StatusWarning else StatusWarningLight
    val surfaceShape = RoundedCornerShape(28.dp)

    Surface(
        shape = surfaceShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Motor Background Hero framed cleanly below system status bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDark) Color.Transparent else LightBg)
            ) {
                val heroBitmap = customPhoto ?: defaultHeroPhoto
                if (heroBitmap != null) {
                    Image(
                        bitmap = heroBitmap,
                        contentDescription = if (customPhoto != null) "Foto motor $motorName" else "Kendaraan Bikora SmartKey",
                        contentScale = ContentScale.Crop,
                        alpha = when {
                            isDark -> 1f
                            customPhoto != null -> 0.48f
                            else -> 0.30f
                        },
                        modifier = Modifier.matchParentSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(if (isDark) HeroDarkScrimBrush else HeroLightScrimBrush)
                )

                val rightStatusText = when {
                    isSmartProcessing -> "⚡ SmartKey: Memproses pola 3x cepat..."
                    smartClickCount > 0 -> "⚡ SmartKey: Klik $smartClickCount/3 dideteksi..."
                    isScanning -> "Mencari perangkat..."
                    isAutoReconnecting && autoReconnectAttempt > 0 ->
                        "Menyambung ulang (#$autoReconnectAttempt)..."
                    isAutoReconnecting -> "Mencari sinyal perangkat..."
                    isQuickReconnecting -> "Menghubungkan perangkat..."
                    sendingMessage != null -> sendingMessage
                    isModuleConnected && !isWebSocketConnected -> "Mode Cadangan"
                    isModuleConnected && lockModeAman -> "Mode Aman Aktif"
                    isModuleConnected && ignitionOn -> "Kontak Menyala"
                    isModuleConnected -> "Siap Dikendalikan"
                    isHotspotActive || isHotspotReady -> "Hotspot siap"
                    else -> "Hotspot mati"
                }
                val statusTextColor = if (smartClickCount > 0 || isSmartProcessing) {
                    MaterialTheme.colorScheme.primary
                } else {
                    headerStatusColor
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    // Integrated Compact Brand + HUD Shortcut + Signal Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            AnimatedSaramaBrandTitle(
                                text = "BIKORA SMARTKEY",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    letterSpacing = 1.4.sp
                                ),
                                signalStatus = wsSignalStatus,
                                baseColor = heroPrimaryText,
                                modifier = Modifier.testTag("brand_title_sarama")
                            )
                            Text(
                                text = "Sistem Kendali Motor Pintar",
                                style = MaterialTheme.typography.labelSmall,
                                color = heroMutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            onClick = onToggleGloveMode,
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_enter_glove_mode")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SportsMotorsports,
                                    contentDescription = "Mode Stang",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Stang",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        WsSignalCompactBadge(
                            signalStatus = wsSignalStatus,
                            onClick = onConfigureIpClick
                        )
                    }

                    // Compact device readiness status tucked cleanly right under the signal badge
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End)
                    ) {
                        if (isModuleConnected && isBleActive) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFF0EA5E9).copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "BLE 5.0",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF38BDF8),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        if (isModuleConnected && moduleBatteryVolts != null) {
                            val battColor = when {
                                moduleBatteryVolts >= 12.2f -> Color(0xFF10B981)
                                moduleBatteryVolts >= 11.5f -> Color(0xFFF59E0B)
                                else -> Color(0xFFEF4444)
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = battColor.copy(alpha = 0.20f)
                            ) {
                                Text(
                                    text = String.format(java.util.Locale.US, "AKI %.1fV", moduleBatteryVolts),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = battColor,
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                        .testTag("badge_esp32_battery_voltage")
                                )
                            }
                        }
                        if (isModuleConnected && moduleTempC != null) {
                            val tempColor = when {
                                moduleTempC >= 75f -> Color(0xFFEF4444)
                                moduleTempC >= 60f -> Color(0xFFF59E0B)
                                else -> Color(0xFF10B981)
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = tempColor.copy(alpha = 0.20f)
                            ) {
                                Text(
                                    text = String.format(java.util.Locale.US, "%.0f°C", moduleTempC),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = tempColor,
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                        .testTag("badge_esp32_temperature")
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(statusTextColor)
                        )
                        Text(
                            text = rightStatusText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = statusTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Motor Identity + Sync / Reconnect Pill flush at the bottom of the hero
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onQuickSwitchMotorClick)
                                .padding(top = 2.dp, bottom = 0.dp)
                                .testTag("hero_motor_identity"),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = motorName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = heroPrimaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = "Ganti profil motor",
                                    tint = heroMutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (brandModel.isNotBlank()) {
                                    Text(
                                        text = brandModel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = heroMutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (plateNumber.isNotBlank()) {
                                    Text(
                                        text = "• ${plateNumber.uppercase()}",
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = heroPrimaryText.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }

                        val pingShape = RoundedCornerShape(999.dp)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(pingShape)
                                .clickable(
                                    indication = ripple(),
                                    interactionSource = remember { MutableInteractionSource() },
                                    onClick = onRefreshClick
                                )
                                .testTag("btn_ping_module"),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(pingShape)
                                    .background(
                                        if (isModuleConnected) {
                                            heroChipBg
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    val labelTint = if (isModuleConnected) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onPrimary
                                    }
                                    val isSyncingStatus = isQuickReconnecting ||
                                        (connectionState as? ConnectionBannerState.Sending)?.label
                                            ?.contains("Status", ignoreCase = true) == true
                                    if (isSyncingStatus) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(13.dp),
                                            strokeWidth = 2.dp,
                                            color = labelTint
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = if (isModuleConnected) "Sinkron status" else "Sambung cepat",
                                            tint = labelTint,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isModuleConnected) "Sinkron" else "Sambung",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = labelTint
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isAutoReconnecting) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp),
                    color = heroWarningSolid,
                    trackColor = heroWarningSolid.copy(alpha = 0.22f)
                )
            } else {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            }

            // Compact inline Hotspot / Scan bar inside Zone 1 when offline (avoids pushing Zone 2 down)
            if (!isModuleConnected) {
                OfflineNetworkShortcutStrip(
                    isHotspotReady = isHotspotReady,
                    isScanning = isScanning,
                    onOpenHotspotSettings = onOpenHotspotSettings,
                    onAutoScan = onAutoScan,
                    modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 8.dp)
                )
            }

            // Push-Start Keyless Console nested cleanly inside Zone 1
            SmartIgnitionConsoleCard(
                ignitionOn = ignitionOn,
                lockModeAman = lockModeAman,
                isModuleConnected = isModuleConnected,
                isStarterPressed = isStarterPressed,
                safeHoldEnabled = safeHoldEnabled,
                onStarterPressDown = onStarterPressDown,
                onStarterRelease = onStarterRelease,
                onToggleIgnition = onToggleIgnition,
                onModeAman = onModeAman,
                onModeNormal = onModeNormal,
                showStarter = showStarter,
                showFingerprintStart = showFingerprintStart,
                showIgnition = showIgnition,
                showModeAman = showModeAman,
                onFingerprintStartClick = onFingerprintStartClick,
                smartClickCount = smartClickCount,
                isSmartProcessing = isSmartProcessing,
                modifier = Modifier.padding(10.dp)
            )
        }
    }
}

@Composable
internal fun OfflineNetworkShortcutStrip(
    isHotspotReady: Boolean,
    isScanning: Boolean = false,
    onOpenHotspotSettings: () -> Unit,
    onAutoScan: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = isCockpitDarkTheme()
    val infoTint = if (isDark) StatusInfo else StatusInfoLight
    val scanAccentColor = rememberWifiScanAccentColor(
        isScanning = isScanning,
        primaryColor = infoTint,
        secondaryColor = MaterialTheme.colorScheme.primary
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("bar_offline_network_shortcuts"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (isScanning) {
            PulsingWifiSignalIcon(
                isScanning = true,
                primaryColor = infoTint,
                secondaryColor = MaterialTheme.colorScheme.primary,
                iconSize = 18.dp,
                modifier = Modifier.testTag("offline_wifi_scanning_icon")
            )
        } else {
            Icon(
                imageVector = Icons.Filled.WifiTethering,
                contentDescription = "Status Hotspot HP",
                tint = if (isHotspotReady) infoTint else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = when {
                isScanning -> "Mencari perangkat motor..."
                isHotspotReady -> "Belum Terhubung • Hotspot Aktif"
                else -> "Hotspot HP belum aktif"
            },
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (isScanning) scanAccentColor else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        FilledTonalButton(
            onClick = onOpenHotspotSettings,
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("btn_open_hotspot_settings")
        ) {
            Text("Hotspot", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
        Button(
            onClick = onAutoScan,
            enabled = !isScanning,
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("btn_offline_auto_scan")
        ) {
            Icon(
                imageVector = Icons.Filled.Radar,
                contentDescription = "Cari Perangkat Motor",
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Cari Motor", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun VibrationAlertBanner(
    message: String,
    onLockAman: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("banner_alarm_vibration_alert")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = "Peringatan Mode Aman",
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "PERINGATAN MODE AMAN!",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onLockAman,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("btn_alert_silence_alarm")
                ) {
                    Text("Kunci Aman")
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_alert_dismiss")
                ) {
                    Text("Tutup")
                }
            }
        }
    }
}

@Composable
internal fun ActiveWarmUpCard(
    warmUpState: WarmUpTimerState,
    onExtendWarmUp: () -> Unit,
    onStopAndKill: () -> Unit,
    onCancelKeepRunning: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_warmup_timer")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Pemanasan Mesin Aktif",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = warmUpState.formattedRemaining,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("text_warmup_countdown")
            )
            Text(
                text = "Mesin mati otomatis saat waktu selesai",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            LinearProgressIndicator(
                progress = { warmUpState.progress },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onExtendWarmUp,
                    modifier = Modifier
                        .weight(0.8f)
                        .height(48.dp)
                        .testTag("btn_warmup_extend")
                ) {
                    Text("+1 Mnt")
                }
                Button(
                    onClick = onStopAndKill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("btn_warmup_stop_kill")
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Matikan Mesin")
                }
            }

            OutlinedButton(
                onClick = onCancelKeepRunning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_warmup_cancel_keep")
            ) {
                Text("Batal Timer (Biarkan Menyala)")
            }
        }
    }
}
