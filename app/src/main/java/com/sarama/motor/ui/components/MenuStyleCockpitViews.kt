package com.sarama.motor.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.sarama.motor.data.MenuLayoutStyle
import com.sarama.motor.network.DynamicFeatureItem
import com.sarama.motor.network.EspHandshakeConfig
import com.sarama.motor.network.HapticHelper
import com.sarama.motor.ui.theme.JetBrainsMonoFamily
import com.sarama.motor.ui.theme.StatusDanger
import com.sarama.motor.ui.theme.StatusDangerLight
import com.sarama.motor.ui.theme.StatusInfo
import com.sarama.motor.ui.theme.StatusInfoLight
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusOnlineLight
import com.sarama.motor.ui.theme.StatusWarning
import com.sarama.motor.ui.theme.StatusWarningLight
import com.sarama.motor.ui.theme.isCockpitDarkTheme

/**
 * Tampilan Baru #1 (Modern Ringkas):
 * 4 aksi harian utama tampil lega di baris atas, sementara kontrol teknis modul
 * dirapikan di dalam laci "Kontrol Modul" yang bisa dibuka-tutup agar kokpit bersih.
 */
@Composable
fun ModernCompactCockpitDock(
    wemosIcons: List<CompactDockIconItem>,
    utilityIcons: List<CompactDockIconItem>,
    espConfig: EspHandshakeConfig?,
    rssiThresholdDbm: Int,
    liveRssiDbm: Int?,
    autoStartEnabled: Boolean,
    isModuleConnected: Boolean,
    smartVoiceEnabled: Boolean,
    volumeVoiceShortcutEnabled: Boolean,
    onLaunchVoiceCommand: () -> Unit,
    onToggleDynamicSwitch: (DynamicFeatureItem, Boolean) -> Unit,
    onPreviewDynamicSlider: (String, Float) -> Unit,
    onCommitDynamicSlider: (DynamicFeatureItem, Float) -> Unit
) {
    val isDark = isCockpitDarkTheme()
    val context = LocalContext.current
    var showAdvancedDrawer by rememberSaveable { mutableStateOf(false) }

    val allById = remember(wemosIcons, utilityIcons) {
        (wemosIcons + utilityIcons).associateBy { it.id }
    }
    val dailyPrimary = remember(allById) {
        listOfNotNull(
            allById["seat"],
            allById["find_motor"],
            allById["warmup"],
            allById["quick_parking"]
        )
    }
    val secondaryModuleItems = remember(wemosIcons, utilityIcons) {
        val primaryIds = setOf("seat", "find_motor", "warmup", "quick_parking")
        (wemosIcons + utilityIcons).filterNot { it.id in primaryIds }
    }

    val cardColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.92f else 0.96f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.42f else 0.35f)

    Surface(
        color = cardColor,
        shape = RoundedCornerShape(26.dp),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .border(1.dp, borderColor, RoundedCornerShape(26.dp))
            .testTag("cockpit_dock_modern")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Aksi Cepat Harian",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.8f))
                        .clickable {
                            HapticHelper.vibrateTick(context, strong = false)
                            showAdvancedDrawer = !showAdvancedDrawer
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("btn_modern_toggle_drawer"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Kontrol Modul",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = if (showAdvancedDrawer) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            DockItemRowGrid(items = dailyPrimary, columns = 4)

            AnimatedVisibility(
                visible = showAdvancedDrawer,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    DynamicEspSection(
                        config = espConfig,
                        wemosSecondaryIcons = secondaryModuleItems,
                        appUtilityIcons = emptyList(),
                        rssiThresholdDbm = rssiThresholdDbm,
                        liveRssiDbm = liveRssiDbm,
                        autoStartEnabled = autoStartEnabled,
                        isModuleConnected = isModuleConnected,
                        onToggleSwitch = onToggleDynamicSwitch,
                        onPreviewSlider = onPreviewDynamicSlider,
                        onCommitSlider = onCommitDynamicSlider
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            SmartVoiceAssistantBanner(
                smartVoiceEnabled = smartVoiceEnabled,
                volumeVoiceShortcutEnabled = volumeVoiceShortcutEnabled,
                onLaunchMic = onLaunchVoiceCommand
            )
        }
    }
}

/**
 * Tampilan Baru #2 (Sport HUD):
 * Strip telemetri digital bergaya cluster motor sport (RSSI, Latensi, Status Mesin, Remote)
 * diikuti grid tombol taktis 2-kolom dengan chip status ON/OFF yang tegas.
 */
@Composable
fun SportHudCockpitDock(
    wemosIcons: List<CompactDockIconItem>,
    utilityIcons: List<CompactDockIconItem>,
    espConfig: EspHandshakeConfig?,
    rssiThresholdDbm: Int,
    liveRssiDbm: Int?,
    latencyMs: Long?,
    ignitionOn: Boolean,
    lockModeAman: Boolean,
    remoteFisikOn: Boolean,
    autoStartEnabled: Boolean,
    isModuleConnected: Boolean,
    smartVoiceEnabled: Boolean,
    volumeVoiceShortcutEnabled: Boolean,
    onLaunchVoiceCommand: () -> Unit,
    onToggleDynamicSwitch: (DynamicFeatureItem, Boolean) -> Unit,
    onPreviewDynamicSlider: (String, Float) -> Unit,
    onCommitDynamicSlider: (DynamicFeatureItem, Float) -> Unit
) {
    val isDark = isCockpitDarkTheme()
    val context = LocalContext.current
    var showModuleControls by rememberSaveable { mutableStateOf(false) }

    val onlineColor = if (isDark) StatusOnline else StatusOnlineLight
    val warnColor = if (isDark) StatusWarning else StatusWarningLight
    val dangerColor = if (isDark) StatusDanger else StatusDangerLight
    val infoColor = if (isDark) StatusInfo else StatusInfoLight

    val hudBg = if (isDark) Color(0xEC0C111A) else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.96f)
    val hudBorder = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.42f else 0.30f)

    val allById = remember(wemosIcons, utilityIcons) {
        (wemosIcons + utilityIcons).associateBy { it.id }
    }
    val tacticalPrimary = remember(allById) {
        listOfNotNull(
            allById["seat"],
            allById["find_motor"],
            allById["auto_start"],
            allById["warmup"],
            allById["quick_parking"],
            allById["floating"]
        )
    }
    val extraModule = remember(wemosIcons, utilityIcons) {
        val shown = setOf("seat", "find_motor", "auto_start", "warmup", "quick_parking", "floating")
        (wemosIcons + utilityIcons).filterNot { it.id in shown }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("cockpit_dock_sport_hud"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Live Digital Telemetry Cluster Strip
        Surface(
            color = hudBg,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, hudBorder, RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudMetricCell(
                    label = "SINYAL",
                    value = when {
                        !isModuleConnected || liveRssiDbm == null -> "OFF"
                        liveRssiDbm >= -62 -> "KUAT"
                        liveRssiDbm >= -76 -> "SEDANG"
                        else -> "LEMAH"
                    },
                    valueColor = if (isModuleConnected) onlineColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                HudMetricCell(
                    label = "PING",
                    value = if (isModuleConnected && latencyMs != null && latencyMs > 0L) "${latencyMs}ms" else "--",
                    valueColor = if (isModuleConnected) infoColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                HudMetricCell(
                    label = "STATUS",
                    value = when {
                        !isModuleConnected -> "OFFLINE"
                        lockModeAman -> "AMAN"
                        ignitionOn -> "ON"
                        else -> "SIAGA"
                    },
                    valueColor = when {
                        !isModuleConnected -> MaterialTheme.colorScheme.onSurfaceVariant
                        lockModeAman -> dangerColor
                        ignitionOn -> onlineColor
                        else -> warnColor
                    },
                    modifier = Modifier.weight(1f)
                )
                HudMetricCell(
                    label = "REMOTE",
                    value = when {
                        !isModuleConnected -> "--"
                        remoteFisikOn -> "AKTIF"
                        else -> "MATI"
                    },
                    valueColor = if (isModuleConnected && remoteFisikOn) onlineColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Tactical 2-column control deck
        Surface(
            color = hudBg,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tacticalPrimary.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { item ->
                            SportTacticalTile(
                                item = item,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f))
                        .clickable {
                            HapticHelper.vibrateTick(context, strong = false)
                            showModuleControls = !showModuleControls
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("btn_sport_toggle_more"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "KALIBRASI & SETELAN MODUL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            letterSpacing = 0.6.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = if (showModuleControls) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedVisibility(
                    visible = showModuleControls,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    DynamicEspSection(
                        config = espConfig,
                        wemosSecondaryIcons = extraModule,
                        appUtilityIcons = emptyList(),
                        rssiThresholdDbm = rssiThresholdDbm,
                        liveRssiDbm = liveRssiDbm,
                        autoStartEnabled = autoStartEnabled,
                        isModuleConnected = isModuleConnected,
                        onToggleSwitch = onToggleDynamicSwitch,
                        onPreviewSlider = onPreviewDynamicSlider,
                        onCommitSlider = onCommitDynamicSlider
                    )
                }

                SmartVoiceAssistantBanner(
                    smartVoiceEnabled = smartVoiceEnabled,
                    volumeVoiceShortcutEnabled = volumeVoiceShortcutEnabled,
                    onLaunchMic = onLaunchVoiceCommand
                )
            }
        }
    }
}

/**
 * Tampilan Baru #3 (Minimalis / Zen Satu Tangan):
 * 1 strip kapsul cepat ultra-bersih (4 tombol inti + suara) agar foto motor & konsol
 * utama tampil maksimal, dengan tombol "Semua Kontrol" jika ingin akses lengkap.
 */
@Composable
fun MinimalZenCockpitDock(
    wemosIcons: List<CompactDockIconItem>,
    utilityIcons: List<CompactDockIconItem>,
    espConfig: EspHandshakeConfig?,
    rssiThresholdDbm: Int,
    liveRssiDbm: Int?,
    autoStartEnabled: Boolean,
    isModuleConnected: Boolean,
    onLaunchVoiceCommand: () -> Unit,
    onToggleDynamicSwitch: (DynamicFeatureItem, Boolean) -> Unit,
    onPreviewDynamicSlider: (String, Float) -> Unit,
    onCommitDynamicSlider: (DynamicFeatureItem, Float) -> Unit
) {
    val isDark = isCockpitDarkTheme()
    val context = LocalContext.current
    var showAllControls by rememberSaveable { mutableStateOf(false) }

    val allById = remember(wemosIcons, utilityIcons) {
        (wemosIcons + utilityIcons).associateBy { it.id }
    }
    val voiceItem = remember(onLaunchVoiceCommand) {
        CompactDockIconItem(
            id = "voice_quick",
            label = "Suara",
            contentDescription = "Perintah Suara Offline",
            icon = Icons.Filled.Mic,
            isActive = false,
            isToggle = false,
            accentColor = StatusOnline,
            testTag = "btn_zen_voice",
            onClick = onLaunchVoiceCommand
        )
    }
    val zenStrip = remember(allById, voiceItem) {
        listOfNotNull(
            allById["seat"],
            allById["find_motor"],
            voiceItem,
            allById["floating"]
        )
    }

    val cardBg = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.90f else 0.96f)
    val cardBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.36f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("cockpit_dock_minimal_zen"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = cardBg,
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, cardBorder, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DockItemRowGrid(items = zenStrip, columns = 4)

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.75f))
                        .clickable {
                            HapticHelper.vibrateTick(context, strong = false)
                            showAllControls = !showAllControls
                        }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("btn_zen_toggle_all"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (showAllControls) "Tutup Kontrol Lainnya" else "Semua Kontrol",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = if (showAllControls) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }

                AnimatedVisibility(
                    visible = showAllControls,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.32f))
                        DynamicEspSection(
                            config = espConfig,
                            wemosSecondaryIcons = wemosIcons,
                            appUtilityIcons = utilityIcons,
                            rssiThresholdDbm = rssiThresholdDbm,
                            liveRssiDbm = liveRssiDbm,
                            autoStartEnabled = autoStartEnabled,
                            isModuleConnected = isModuleConnected,
                            onToggleSwitch = onToggleDynamicSwitch,
                            onPreviewSlider = onPreviewDynamicSlider,
                            onCommitSlider = onCommitDynamicSlider
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HudMetricCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                letterSpacing = 0.7.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontSize = 13.sp
            ),
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
private fun SportTacticalTile(
    item: CompactDockIconItem,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark = isCockpitDarkTheme()
    val isOffline = !item.isHardwareReady
    val showActive = item.isActive && !isOffline
    val latestOnClick by rememberUpdatedState(item.onClick)
    val latestRequireHold by rememberUpdatedState(item.requireHold)
    val latestOffline by rememberUpdatedState(isOffline)
    val interactionSource = remember { MutableInteractionSource() }
    var isHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }
    var showHoldHint by remember { mutableStateOf(false) }

    LaunchedEffect(showHoldHint) {
        if (showHoldHint) {
            delay(1300L)
            showHoldHint = false
        }
    }

    val activeBg = item.accentColor.copy(alpha = if (isDark) 0.22f else 0.14f)
    val idleBg = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.75f else 0.90f)
    val tileBg = when {
        showHoldHint -> MaterialTheme.colorScheme.error.copy(alpha = if (isDark) 0.26f else 0.18f)
        showActive || isHolding -> activeBg
        else -> idleBg
    }
    val borderColor = when {
        showHoldHint -> MaterialTheme.colorScheme.error.copy(alpha = 0.80f)
        showActive || isHolding -> item.accentColor.copy(alpha = 0.70f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    }
    val contentTint = when {
        showHoldHint -> MaterialTheme.colorScheme.error
        showActive || isHolding -> item.accentColor
        else -> MaterialTheme.colorScheme.onSurface
    }
    val effectiveRequireHold = item.requireHold && item.isHardwareReady && item.isEnabled
    val interactionModifier = if (effectiveRequireHold) {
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
                        HapticHelper.vibrateTick(context, strong = true)
                        latestOnClick()
                    }
                    val released = try {
                        tryAwaitRelease()
                    } finally {
                        holdJob.cancel()
                        isHolding = false
                        holdProgress = 0f
                    }
                    if (released && !confirmed) {
                        showHoldHint = true
                        HapticHelper.vibrateTick(context, strong = false)
                    }
                }
            )
        }
    } else {
        Modifier.clickable(
            enabled = item.isEnabled,
            interactionSource = interactionSource,
            indication = if (isOffline) null else ripple(),
            onClick = {
                if (!latestOffline) {
                    HapticHelper.vibrateTick(context, strong = false)
                }
                latestOnClick()
            }
        )
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer { alpha = if (item.isEnabled && !isOffline) 1f else 0.46f }
            .clip(RoundedCornerShape(14.dp))
            .background(tileBg)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .then(interactionModifier)
            .testTag(item.testTag)
    ) {
        if (effectiveRequireHold && holdProgress > 0f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(holdProgress.coerceIn(0f, 1f))
                        .background(item.accentColor.copy(alpha = 0.28f))
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (showActive || isHolding) item.accentColor.copy(alpha = 0.20f)
                        else MaterialTheme.colorScheme.surfaceContainerHighest
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (item.iconRes != null) {
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.contentDescription,
                        tint = contentTint,
                        modifier = Modifier.size(19.dp)
                    )
                } else {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.contentDescription,
                        tint = contentTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        isHolding -> "Tahan..."
                        showHoldHint -> "Tahan 1 dtk!"
                        else -> item.label
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (showHoldHint) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.isToggle) {
                    Text(
                        text = when {
                            isOffline -> "TERPUTUS"
                            item.isActive -> "AKTIF"
                            else -> "MATI"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 9.5.sp
                        ),
                        color = if (showActive) item.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DockItemRowGrid(
    items: List<CompactDockIconItem>,
    columns: Int
) {
    items.chunked(columns).forEach { rowItems ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rowItems.forEach { item ->
                DockGridTile(
                    item = item,
                    modifier = Modifier.weight(1f)
                )
            }
            repeat(columns - rowItems.size) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DockGridTile(
    item: CompactDockIconItem,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark = isCockpitDarkTheme()
    val isOffline = !item.isHardwareReady
    val showActive = item.isActive && !isOffline
    val latestOnClick by rememberUpdatedState(item.onClick)
    val latestRequireHold by rememberUpdatedState(item.requireHold)
    val latestOffline by rememberUpdatedState(isOffline)
    val interactionSource = remember { MutableInteractionSource() }
    var isHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }
    var showHoldHint by remember { mutableStateOf(false) }

    LaunchedEffect(showHoldHint) {
        if (showHoldHint) {
            delay(1300L)
            showHoldHint = false
        }
    }

    val activeTint = item.accentColor
    val bgColor = when {
        showHoldHint -> MaterialTheme.colorScheme.error.copy(alpha = if (isDark) 0.26f else 0.18f)
        showActive || isHolding -> activeTint.copy(alpha = if (isDark) 0.22f else 0.14f)
        else -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark) 0.72f else 0.85f)
    }
    val borderColor = when {
        showHoldHint -> MaterialTheme.colorScheme.error.copy(alpha = 0.75f)
        showActive || isHolding -> activeTint.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
    }
    val iconTint = when {
        showHoldHint -> MaterialTheme.colorScheme.error
        showActive || isHolding -> activeTint
        else -> MaterialTheme.colorScheme.onSurface
    }
    val effectiveRequireHold = item.requireHold && item.isHardwareReady && item.isEnabled
    val interactionModifier = if (effectiveRequireHold) {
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
                        HapticHelper.vibrateTick(context, strong = true)
                        latestOnClick()
                    }
                    val released = try {
                        tryAwaitRelease()
                    } finally {
                        holdJob.cancel()
                        isHolding = false
                        holdProgress = 0f
                    }
                    if (released && !confirmed) {
                        showHoldHint = true
                        HapticHelper.vibrateTick(context, strong = false)
                    }
                }
            )
        }
    } else {
        Modifier.clickable(
            enabled = item.isEnabled,
            interactionSource = interactionSource,
            indication = if (isOffline) null else ripple(),
            onClick = {
                if (!latestOffline) {
                    HapticHelper.vibrateTick(context, strong = false)
                }
                latestOnClick()
            }
        )
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer { alpha = if (item.isEnabled && !isOffline) 1f else 0.46f }
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(18.dp))
            .then(interactionModifier)
            .testTag(item.testTag)
    ) {
        if (effectiveRequireHold && holdProgress > 0f) {
            Box(
                modifier = Modifier.matchParentSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(holdProgress.coerceIn(0f, 1f))
                        .background(activeTint.copy(alpha = 0.28f))
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (item.iconRes != null) {
                Icon(
                    painter = painterResource(id = item.iconRes),
                    contentDescription = item.contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = when {
                    isHolding -> "Tahan..."
                    showHoldHint -> "Tahan!"
                    else -> item.label
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                fontWeight = if (showActive || isHolding || showHoldHint) FontWeight.Bold else FontWeight.Medium,
                color = if (showHoldHint) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Pemilih 4 Gaya Tampilan Menu (1 Klasik + 3 Tampilan Baru) untuk layar Setelan -> Tampilan.
 */
@Composable
fun MenuLayoutStyleSelectorBlock(
    selectedStyle: MenuLayoutStyle,
    onSelectStyle: (MenuLayoutStyle) -> Unit
) {
    val context = LocalContext.current
    val isDark = isCockpitDarkTheme()
    val accent = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = if (isDark) 0.18f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.DashboardCustomize,
                    contentDescription = "Gaya Tampilan Menu",
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Gaya Tampilan Menu",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = selectedStyle.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        MenuLayoutStyle.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { style ->
                    val isSelected = selectedStyle == style
                    val cardBg = if (isSelected) {
                        accent.copy(alpha = if (isDark) 0.18f else 0.12f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
                    }
                    val cardBorder = if (isSelected) {
                        accent.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardBg)
                            .border(if (isSelected) 1.5.dp else 1.dp, cardBorder, RoundedCornerShape(16.dp))
                            .clickable {
                                HapticHelper.vibrateTick(context, strong = false)
                                onSelectStyle(style)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("menu_style_${style.name.lowercase()}"),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = style.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Aktif",
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(
                                    text = style.badge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = when (style) {
                                MenuLayoutStyle.CLASSIC -> "5 tab lengkap & grid penuh"
                                MenuLayoutStyle.MODERN_COMPACT -> "4 tab melayang & laci modul"
                                MenuLayoutStyle.SPORT_HUD -> "Telemetri & tombol taktis"
                                MenuLayoutStyle.MINIMAL_ZEN -> "Kapsul ikon & satu tangan"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Kartu Ringkasan Status Cepat + tombol 1-ketuk Panduan & Tentang
 * di bagian atas layar Setelan saat menggunakan salah satu dari 3 tampilan baru (4-tab).
 */
@Composable
fun SettingsQuickStatusBanner(
    isModuleConnected: Boolean,
    isSerialConfigured: Boolean,
    hasSecurityLock: Boolean,
    menuLayoutStyle: MenuLayoutStyle,
    onOpenGuide: () -> Unit
) {
    val isDark = isCockpitDarkTheme()
    val onlineColor = if (isDark) StatusOnline else StatusOnlineLight
    val warnColor = if (isDark) StatusWarning else StatusWarningLight
    val bgColor = if (menuLayoutStyle == MenuLayoutStyle.SPORT_HUD && isDark) {
        Color(0xEB0D121B)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.92f else 0.96f)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("card_settings_quick_status")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusChipPill(
                icon = Icons.Filled.Radar,
                text = if (isModuleConnected) "Terhubung" else "Terputus",
                tint = if (isModuleConnected) onlineColor else warnColor
            )
            StatusChipPill(
                icon = Icons.Filled.Shield,
                text = if (hasSecurityLock) "Kunci ON" else "Tanpa Kunci",
                tint = if (hasSecurityLock) onlineColor else warnColor
            )
            StatusChipPill(
                icon = Icons.Filled.Speed,
                text = if (isSerialConfigured) "Kode Aktif" else "Kode Kosong",
                tint = if (isSerialConfigured) onlineColor else warnColor
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable(onClick = onOpenGuide)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("btn_settings_open_guide"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = "Buka Panduan",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Panduan",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun StatusChipPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
            fontWeight = FontWeight.SemiBold,
            color = tint,
            maxLines = 1
        )
    }
}
