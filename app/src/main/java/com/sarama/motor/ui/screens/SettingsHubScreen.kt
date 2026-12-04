package com.sarama.motor.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import android.widget.Toast
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WarningAmber
import com.sarama.motor.network.BikoraBuiltinSoundPlayer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.sarama.motor.data.AccentTheme
import com.sarama.motor.data.AppLockMethod
import com.sarama.motor.data.AppThemeMode
import com.sarama.motor.data.AutoLockDelay
import com.sarama.motor.data.NavMenuPosition
import com.sarama.motor.data.ShakeSensitivity
import com.sarama.motor.data.rememberMotorPhotoBitmap
import com.sarama.motor.network.BiometricAuthHelper
import com.sarama.motor.network.BiometricAvailability
import com.sarama.motor.network.BiometricPromptMode
import com.sarama.motor.network.HapticHelper
import com.sarama.motor.network.NetworkValidator
import com.sarama.motor.service.DiscoveryPhase
import com.sarama.motor.ui.components.FaceEnrollmentDialog
import com.sarama.motor.ui.components.PatternGridIcon
import com.sarama.motor.ui.components.SaramaPageHeader
import com.sarama.motor.ui.theme.JetBrainsMonoFamily
import com.sarama.motor.ui.theme.StatusInfo
import com.sarama.motor.ui.theme.StatusInfoLight
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusOnlineLight
import com.sarama.motor.ui.theme.StatusWarning
import com.sarama.motor.ui.theme.StatusWarningLight
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import com.sarama.motor.viewmodel.WifiMotorUiState

private val SettingsBtnShape = RoundedCornerShape(14.dp)
private val SettingsPreviewBoxShape = RoundedCornerShape(12.dp)

private enum class SettingsCategory(val label: String) {
    CONNECTION("Koneksi"),
    SECURITY("Keamanan"),
    APPEARANCE("Tampilan"),
    VOICE_INFO("Suara")
}

private enum class ProtectedSettingsAction(
    val featureName: String,
    val promptSubtitle: String,
    val actionButtonLabel: String
) {
    RF_PAIRING(
        featureName = "Pendaftaran Remote Fisik",
        promptSubtitle = "Konfirmasi pemilik sebelum mengubah data remote fisik",
        actionButtonLabel = "Lanjutkan"
    ),
    OTA_UPDATE(
        featureName = "Pembaruan Perangkat",
        promptSubtitle = "Konfirmasi pemilik sebelum memperbarui sistem perangkat motor",
        actionButtonLabel = "Lanjutkan"
    ),
    DISABLE_APP_PIN_LOCK(
        featureName = "Kunci PIN Aplikasi",
        promptSubtitle = "Konfirmasi pemilik sebelum menonaktifkan kunci PIN saat aplikasi dibuka",
        actionButtonLabel = "Verifikasi & Nonaktifkan"
    ),
    MANAGE_FACE_DATA(
        featureName = "Data Wajah (Face ID)",
        promptSubtitle = "Konfirmasi pemilik sebelum mendaftarkan ulang atau menghapus data wajah",
        actionButtonLabel = "Lanjutkan"
    ),
    DISABLE_FACE_EYES_OPEN(
        featureName = "Proteksi Mata Terbuka",
        promptSubtitle = "Konfirmasi pemilik sebelum menonaktifkan proteksi mata terbuka Face ID",
        actionButtonLabel = "Verifikasi & Nonaktifkan"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsHubScreen(
    uiState: WifiMotorUiState,
    onToggleAutoReconnect: (Boolean) -> Unit,
    onToggleShakeToControl: (Boolean) -> Unit = {},
    onSelectShakeSensitivity: (ShakeSensitivity) -> Unit = {},
    onRequestAddQuickTile: () -> Unit,
    onToggleRequirePin: (Boolean) -> Unit,
    onToggleBiometricUnlock: (Boolean) -> Unit,
    onToggleFingerprintUnlock: (Boolean) -> Unit = {},
    onToggleFingerprintMotorControl: (Boolean) -> Unit = {},
    onToggleFaceUnlock: (Boolean) -> Unit = {},
    onSaveEnrolledFace: (String) -> Unit = {},
    onClearEnrolledFace: () -> Unit = {},
    onToggleHideFaceCameraPreview: (Boolean) -> Unit = {},
    onToggleFaceRequireEyesOpen: (Boolean) -> Unit = {},
    onSelectAutoLockDelay: (AutoLockDelay) -> Unit = {},
    onSelectPreferredLockMethod: (AppLockMethod) -> Unit = {},
    onLockAppNow: () -> Unit = {},
    onToggleSafeHoldButtons: (Boolean) -> Unit,
    onToggleAlarmNotification: (Boolean) -> Unit,
    onToggleWalkAwayAlert: (Boolean) -> Unit,
    onToggleVibrationSensor: (Boolean) -> Unit = {},

    onToggleSmartOfflineVoice: (Boolean) -> Unit = {},
    onToggleVolumeVoiceShortcut: (Boolean) -> Unit = {},
    onToggleVoiceShutdownConfirm: (Boolean) -> Unit = {},
    onSaveVoiceSettings: (String, String, String, String) -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit = {},
    onSelectThemeMode: (AppThemeMode) -> Unit = { mode -> onToggleDarkTheme(mode == AppThemeMode.DARK) },
    onSelectNavMenuPosition: (NavMenuPosition) -> Unit = {},
    onSelectMenuLayoutStyle: (com.sarama.motor.data.MenuLayoutStyle) -> Unit = {},
    onOpenGuideScreen: () -> Unit = {},
    onSelectAccentTheme: (AccentTheme) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onPickCustomBackground: () -> Unit = {},
    onResetCustomBackground: () -> Unit = {},
    onBackgroundDimChange: (Float) -> Unit = {},
    onOpenPasswordScreen: () -> Unit,
    onOpenPatternScreen: () -> Unit = onOpenPasswordScreen,
    onOpenSerialScreen: () -> Unit,
    onStartOtaUpdate: (ByteArray, String) -> Unit = { _, _ -> },
    onResetOtaState: () -> Unit = {},
    onRefreshRfPairingState: (Boolean) -> Unit = {},
    onStartRfLearnSlot: (Int) -> Unit = {},
    onCancelRfLearn: () -> Unit = {},
    onClearRfRemoteCodes: () -> Unit = {},
    onSaveStarterCalibration: (Int, Int) -> Unit = { _, _ -> },
    onClearStarterCalibrationStatus: () -> Unit = {},
    onToggleBackgroundDiscovery: (Boolean) -> Unit = {},
    onTriggerBackgroundScanNow: () -> Unit = {},
    onSuppressNextBackgroundLock: () -> Unit = {},
    onVerifyOwnerPin: ((String, (Boolean) -> Unit) -> Unit)? = null,
    onVerifyOwnerPattern: ((String, (Boolean) -> Unit) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDark = isCockpitDarkTheme()
    val settings = uiState.settings
    var bioCaps by remember { mutableStateOf(BiometricAuthHelper.getCapabilities(context)) }
    val biometricAvailability = bioCaps.availability
    var showVoiceDialog by remember { mutableStateOf(false) }
    var showOtaDialog by remember { mutableStateOf(false) }
    var showFaceEnrollDialog by remember { mutableStateOf(false) }
    var pendingAuthAction by remember { mutableStateOf<ProtectedSettingsAction?>(null) }
    var showRfPairingDialog by remember { mutableStateOf(false) }
    var showStarterCalDialog by remember { mutableStateOf(false) }
    var categoryHistoryRaw by rememberSaveable { mutableStateOf(SettingsCategory.CONNECTION.name) }
    val categoryHistory = remember(categoryHistoryRaw) {
        categoryHistoryRaw.split(',')
            .mapNotNull { name -> SettingsCategory.entries.firstOrNull { it.name == name } }
            .ifEmpty { listOf(SettingsCategory.CONNECTION) }
    }
    val selectedCategory = categoryHistory.last()

    fun selectSettingsCategory(category: SettingsCategory) {
        if (category == selectedCategory) return
        val next = if (category == SettingsCategory.CONNECTION) {
            listOf(SettingsCategory.CONNECTION)
        } else {
            categoryHistory.filterNot { it == category } + category
        }
        categoryHistoryRaw = next.joinToString(",") { it.name }
    }

    BackHandler(enabled = categoryHistory.size > 1) {
        val popped = categoryHistory.dropLast(1).ifEmpty { listOf(SettingsCategory.CONNECTION) }
        categoryHistoryRaw = popped.joinToString(",") { it.name }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                bioCaps = BiometricAuthHelper.getCapabilities(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun openProtectedAction(action: ProtectedSettingsAction) {
        when (action) {
            ProtectedSettingsAction.RF_PAIRING -> showRfPairingDialog = true
            ProtectedSettingsAction.OTA_UPDATE -> {
                onResetOtaState()
                showOtaDialog = true
            }
            ProtectedSettingsAction.DISABLE_APP_PIN_LOCK -> {
                onToggleRequirePin(false)
            }
            ProtectedSettingsAction.MANAGE_FACE_DATA -> {
                showFaceEnrollDialog = true
            }
            ProtectedSettingsAction.DISABLE_FACE_EYES_OPEN -> {
                onToggleFaceRequireEyesOpen(false)
            }
        }
    }

    fun requestProtectedAccess(action: ProtectedSettingsAction) {
        val hasAppLock = settings.hasAnyAppLockCredential
        val allowFingerprint = settings.fingerprintUnlockEnabled &&
            BiometricAuthHelper.isBiometricOrDeviceCredentialAvailable(context)
        when {
            hasAppLock && allowFingerprint -> {
                BiometricAuthHelper.authenticate(
                    context = context,
                    title = "Verifikasi ${action.featureName}",
                    subtitle = action.promptSubtitle,
                    mode = BiometricPromptMode.FINGERPRINT,
                    negativeButtonText = "Pakai Kunci Aplikasi",
                    onNegativeButton = { pendingAuthAction = action },
                    onSuccess = { openProtectedAction(action) },
                    onError = { pendingAuthAction = action }
                )
            }
            else -> {
                pendingAuthAction = action
            }
        }
    }

    val connectionTint = if (isDark) StatusInfo else StatusInfoLight
    val onlineTint = if (isDark) StatusOnline else StatusOnlineLight
    val warningTint = if (isDark) StatusWarning else StatusWarningLight
    val securityTint = onlineTint
    val appearanceTint = MaterialTheme.colorScheme.primary
    val voiceTint = onlineTint

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "settings_header") {
                SaramaPageHeader(
                    title = "Setelan",
                    subtitle = "Koneksi, keamanan PIN, tampilan kokpit, dan suara."
                )
            }

            if (settings.menuLayoutStyle.usesCompactFourTabs) {
                item(key = "settings_quick_status_banner") {
                    com.sarama.motor.ui.components.SettingsQuickStatusBanner(
                        isModuleConnected = uiState.isModuleConnected,
                        isSerialConfigured = settings.isSerialConfigured,
                        hasSecurityLock = settings.hasAnyAppLockCredential || settings.anyBiometricEnabled,
                        menuLayoutStyle = settings.menuLayoutStyle,
                        onOpenGuide = onOpenGuideScreen
                    )
                }
            }

            // Segmented Category Tabs (consistent with Jaringan screen, zero ambiguity vs multi-select filter chips)
            item(key = "settings_filter_chips") {
                val categories = SettingsCategory.entries
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    categories.forEachIndexed { index, category ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = categories.size),
                            selected = selectedCategory == category,
                            onClick = {
                                HapticHelper.vibrateTick(context, strong = false)
                                selectSettingsCategory(category)
                            },
                            icon = {},
                            modifier = Modifier.testTag("chip_settings_cat_${category.name.lowercase()}")
                        ) {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selectedCategory == category) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            when (selectedCategory) {
                SettingsCategory.CONNECTION -> {
                    item(key = "cat_connection") {
                        GroupedSettingsPanel {
                            SettingsNavRow(
                                title = "Kode Perangkat",
                                subtitle = if (settings.hasValidSerial) {
                                    "Kode aktif: ${NetworkValidator.maskSerialNumber(settings.deviceSerial)}"
                                } else {
                                    "Masukkan kode unik perangkat motor"
                                },
                                icon = Icons.Filled.Key,
                                iconTint = if (settings.isSerialConfigured) connectionTint else warningTint,
                                badgeText = if (settings.isSerialConfigured) "Aktif" else "Belum",
                                badgeColor = if (settings.isSerialConfigured) onlineTint else warningTint,
                                testTag = "tile_serial_settings",
                                onClick = onOpenSerialScreen
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            SettingsSwitchRow(
                                title = "Sambung Otomatis",
                                subtitle = "Otomatis menyambungkan motor saat Hotspot HP dinyalakan",
                                icon = Icons.Filled.Sync,
                                iconTint = connectionTint,
                                checked = settings.autoReconnectEnabled,
                                testTag = "switch_auto_reconnect",
                                onCheckedChange = onToggleAutoReconnect
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            val bgState = uiState.backgroundDiscoveryState
                            val bgStatusColor = when {
                                bgState.phase == DiscoveryPhase.CONNECTED -> onlineTint
                                bgState.isRunning -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            SettingsSwitchRow(
                                title = "Pencarian Otomatis Latar Belakang",
                                subtitle = if (settings.backgroundDiscoveryEnabled && bgState.isRunning) {
                                    bgState.statusText
                                } else {
                                    "Tetap mencari perangkat motor secara otomatis saat aplikasi aktif"
                                },
                                icon = Icons.Filled.Radar,
                                iconTint = if (settings.backgroundDiscoveryEnabled) bgStatusColor else connectionTint,
                                checked = settings.backgroundDiscoveryEnabled,
                                testTag = "switch_background_discovery",
                                onCheckedChange = onToggleBackgroundDiscovery
                            )
                            AnimatedVisibility(visible = settings.backgroundDiscoveryEnabled) {
                                val endpointLabel = if (bgState.lastDiscoveredIp != null) {
                                    "Perangkat Terdeteksi"
                                } else if (bgState.isRunning) {
                                    "Pencarian Aktif"
                                } else {
                                    "Menunggu koneksi..."
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp, bottom = 6.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .testTag("card_bg_discovery_status"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(bgStatusColor)
                                        )
                                        Text(
                                            text = endpointLabel,
                                            fontFamily = JetBrainsMonoFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = bgStatusColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            HapticHelper.vibrateTick(context, strong = false)
                                            onTriggerBackgroundScanNow()
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("btn_bg_discovery_scan_now")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = "Cari ulang perangkat sekarang",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Cari",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            SettingsSwitchRow(
                                title = "Goyang HP",
                                subtitle = "Goyang HP 2x cepat untuk menghidupkan motor saat mati, atau mematikan saat hidup (nonaktif saat Mode Stang)",
                                icon = Icons.Filled.Vibration,
                                iconTint = onlineTint,
                                checked = settings.shakeToControlEnabled,
                                testTag = "switch_shake_to_control",
                                onCheckedChange = onToggleShakeToControl
                            )
                            AnimatedVisibility(visible = settings.shakeToControlEnabled) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp, bottom = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Sensitivitas Goyang",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            color = onlineTint.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = settings.shakeSensitivity.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = onlineTint,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    val sensitivityLevels = ShakeSensitivity.entries
                                    SingleChoiceSegmentedButtonRow(
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        sensitivityLevels.forEachIndexed { index, level ->
                                            SegmentedButton(
                                                shape = SegmentedButtonDefaults.itemShape(
                                                    index = index,
                                                    count = sensitivityLevels.size
                                                ),
                                                selected = settings.shakeSensitivity == level,
                                                onClick = {
                                                    HapticHelper.vibrateTick(context, strong = false)
                                                    onSelectShakeSensitivity(level)
                                                },
                                                icon = {},
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("btn_shake_sensitivity_${level.name.lowercase()}")
                                            ) {
                                                Text(
                                                    text = level.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = settings.shakeSensitivity.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            SettingsNavRow(
                                title = "Tombol Pintas Panel Notifikasi",
                                subtitle = "Tambahkan pintasan kontrol motor di panel cepat HP",
                                icon = Icons.Filled.DashboardCustomize,
                                iconTint = connectionTint,
                                testTag = "tile_add_quick_settings",
                                onClick = onRequestAddQuickTile
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            val pumpSummary = if (settings.fuelPumpDelayMs == 0) {
                                "Karburator (Langsung)"
                            } else {
                                "Jeda Pompa ${formatSecondsShort(settings.fuelPumpDelayMs)}"
                            }
                            SettingsNavRow(
                                title = "Setelan Starter & Pompa",
                                subtitle = "Starter ${formatSecondsShort(settings.starterCrankMs)} • $pumpSummary",
                                icon = Icons.Filled.Tune,
                                iconTint = if (uiState.isModuleConnected) onlineTint else connectionTint,
                                badgeText = if (uiState.isModuleConnected) "Siap" else "Terputus",
                                badgeColor = if (uiState.isModuleConnected) onlineTint else MaterialTheme.colorScheme.onSurfaceVariant,
                                testTag = "tile_starter_calibration",
                                onClick = {
                                    onClearStarterCalibrationStatus()
                                    showStarterCalDialog = true
                                }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            SettingsNavRow(
                                title = "Daftarkan 4 Tombol Remote",
                                subtitle = if (uiState.isModuleConnected) {
                                    "Dilindungi Biometrik/PIN • Pastikan Mode Normal & Kontak mati"
                                } else {
                                    "Hubungkan motor dulu • Dilindungi Biometrik/PIN"
                                },
                                icon = Icons.Filled.SettingsRemote,
                                iconTint = if (uiState.isModuleConnected) onlineTint else connectionTint,
                                badgeText = if (uiState.isModuleConnected) "Siap" else "Terputus",
                                badgeColor = if (uiState.isModuleConnected) onlineTint else MaterialTheme.colorScheme.onSurfaceVariant,
                                testTag = "tile_rf_remote_pairing",
                                onClick = { requestProtectedAccess(ProtectedSettingsAction.RF_PAIRING) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            SettingsNavRow(
                                title = "Pembaruan Perangkat",
                                subtitle = if (uiState.isModuleConnected) {
                                    "Dilindungi Biometrik/PIN • Perbarui sistem perangkat lewat Hotspot HP"
                                } else {
                                    "Hubungkan motor dulu • Dilindungi Biometrik/PIN"
                                },
                                icon = Icons.Filled.SystemUpdate,
                                iconTint = if (uiState.isModuleConnected) onlineTint else connectionTint,
                                badgeText = if (uiState.isModuleConnected) "Siap" else "Terputus",
                                badgeColor = if (uiState.isModuleConnected) onlineTint else MaterialTheme.colorScheme.onSurfaceVariant,
                                testTag = "tile_ota_firmware_update",
                                onClick = { requestProtectedAccess(ProtectedSettingsAction.OTA_UPDATE) }
                            )
                        }
                    }
                }

                SettingsCategory.SECURITY -> {
                    item(key = "cat_security_status_banner") {
                        val isProtected = settings.requireAppPin && settings.hasAnyAppLockCredential
                        val activeMethodsSummary = buildList {
                            if (settings.faceUnlockEnabled && settings.hasEnrolledFace) add("Wajah")
                            if (settings.fingerprintUnlockEnabled) add("Sidik Jari")
                            if (settings.hasAppPin) add("PIN")
                            if (settings.hasAppPattern) add("Pola")
                        }.joinToString(" • ")
                        val bannerAccent = if (isProtected) onlineTint else warningTint

                        GroupedSettingsPanel {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                                    .testTag("card_security_status_banner"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(bannerAccent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isProtected) Icons.Filled.Security else Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = bannerAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isProtected) "Aplikasi Terlindungi" else "Kunci Aplikasi Belum Aktif",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isProtected) {
                                            "$activeMethodsSummary • Jeda ${settings.autoLockDelay.shortLabel}"
                                        } else {
                                            "Atur PIN, Pola, Sidik Jari, atau Wajah di bawah ini"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isProtected) {
                                    FilledTonalButton(
                                        onClick = {
                                            HapticHelper.vibrateTick(context, strong = false)
                                            onLockAppNow()
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("btn_quick_lock_banner")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Kunci sekarang",
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Kunci",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "cat_security_app_lock") {
                        val activeMethodsSummary = buildList {
                            if (settings.hasAppPin) add("PIN")
                            if (settings.hasAppPattern) add("Pola")
                            if (settings.requireAppPin && settings.fingerprintUnlockEnabled) add("Sidik Jari")
                            if (settings.requireAppPin && settings.faceUnlockEnabled) add("Wajah")
                        }.joinToString(" • ")

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "KUNCI APLIKASI",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            GroupedSettingsPanel {
                                SettingsSwitchRow(
                                    title = "Kunci Saat Aplikasi Dibuka",
                                    subtitle = when {
                                        settings.requireAppPin && activeMethodsSummary.isNotBlank() ->
                                            "Aktif: $activeMethodsSummary"
                                        settings.hasAnyAppLockCredential ->
                                            "Nonaktif • kunci tersimpan siap diaktifkan"
                                        else ->
                                            "Atur PIN atau Pola terlebih dahulu"
                                    },
                                    icon = Icons.Filled.Lock,
                                    iconTint = if (settings.requireAppPin) securityTint else connectionTint,
                                    checked = settings.requireAppPin && settings.hasAnyAppLockCredential,
                                    testTag = "switch_require_pin",
                                    onCheckedChange = { enabled ->
                                        when {
                                            enabled && !settings.hasAnyAppLockCredential -> {
                                                Toast.makeText(
                                                    context,
                                                    "Buat PIN 4 digit atau Pola 3×3 terlebih dahulu",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                onOpenPasswordScreen()
                                            }
                                            !enabled && settings.requireAppPin -> {
                                                requestProtectedAccess(ProtectedSettingsAction.DISABLE_APP_PIN_LOCK)
                                            }
                                            else -> onToggleRequirePin(enabled)
                                        }
                                    }
                                )

                                AnimatedVisibility(visible = settings.requireAppPin && settings.hasAnyAppLockCredential) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 2.dp, bottom = 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Jeda Kunci Otomatis",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = settings.autoLockDelay.shortLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = securityTint
                                            )
                                        }
                                        val delayOptions = AutoLockDelay.entries
                                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                            delayOptions.forEachIndexed { idx, delayOption ->
                                                SegmentedButton(
                                                    selected = settings.autoLockDelay == delayOption,
                                                    onClick = {
                                                        HapticHelper.vibrateTick(context, strong = false)
                                                        onSelectAutoLockDelay(delayOption)
                                                    },
                                                    shape = SegmentedButtonDefaults.itemShape(
                                                        index = idx,
                                                        count = delayOptions.size
                                                    ),
                                                    icon = {},
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("btn_auto_lock_${delayOption.name.lowercase()}")
                                                ) {
                                                    Text(
                                                        text = delayOption.shortLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${settings.autoLockDelay.description} • Batas salah 5x (jeda 30 dtk)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                SettingsNavRow(
                                    title = "PIN 4 Digit",
                                    subtitle = if (settings.hasAppPin) {
                                        if (settings.requireAppPin) "Siap digunakan saat membuka aplikasi" else "Tersimpan"
                                    } else {
                                        "Buat kode angka 4 digit"
                                    },
                                    icon = Icons.Filled.Password,
                                    iconTint = securityTint,
                                    badgeText = when {
                                        settings.hasAppPin && settings.requireAppPin -> "Aktif"
                                        settings.hasAppPin -> "Tersimpan"
                                        else -> "Atur"
                                    },
                                    badgeColor = when {
                                        settings.hasAppPin && settings.requireAppPin -> onlineTint
                                        settings.hasAppPin -> connectionTint
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    testTag = "tile_password_settings",
                                    onClick = onOpenPasswordScreen
                                )

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                SettingsNavRow(
                                    title = "Pola (3×3)",
                                    subtitle = if (settings.hasAppPattern) {
                                        if (settings.requireAppPin) "Pola gambar titik siap digunakan" else "Tersimpan"
                                    } else {
                                        "Gambar pola 3×3 minimal 4 titik"
                                    },
                                    icon = PatternGridIcon,
                                    iconTint = securityTint,
                                    badgeText = when {
                                        settings.hasAppPattern && settings.requireAppPin -> "Aktif"
                                        settings.hasAppPattern -> "Tersimpan"
                                        else -> "Atur"
                                    },
                                    badgeColor = when {
                                        settings.hasAppPattern && settings.requireAppPin -> onlineTint
                                        settings.hasAppPattern -> connectionTint
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    testTag = "tile_pattern_settings",
                                    onClick = onOpenPatternScreen
                                )

                                if (settings.hasAppPin && settings.hasAppPattern) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Layar Kunci Utama",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        SingleChoiceSegmentedButtonRow {
                                            AppLockMethod.entries.forEachIndexed { idx, method ->
                                                SegmentedButton(
                                                    selected = settings.effectivePrimaryLockMethod == method,
                                                    onClick = {
                                                        HapticHelper.vibrateTick(context, strong = false)
                                                        onSelectPreferredLockMethod(method)
                                                    },
                                                    shape = SegmentedButtonDefaults.itemShape(
                                                        index = idx,
                                                        count = AppLockMethod.entries.size
                                                    ),
                                                    icon = {},
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("btn_primary_lock_${method.name.lowercase()}")
                                                ) {
                                                    Text(
                                                        text = method.shortLabel,
                                                        style = MaterialTheme.typography.labelMedium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                val fingerprintSubtitle = when {
                                    !settings.hasAnyAppLockCredential -> "Aktifkan PIN atau Pola dulu"
                                    biometricAvailability == BiometricAvailability.READY ->
                                        "Buka cepat dengan sensor sidik jari HP"
                                    biometricAvailability == BiometricAvailability.DEVICE_CREDENTIAL_ONLY ->
                                        "Menggunakan kunci layar bawaan HP"
                                    biometricAvailability == BiometricAvailability.NOT_ENROLLED ->
                                        "Belum terdaftar di Pengaturan HP"
                                    else ->
                                        "Sensor sidik jari tidak terdeteksi"
                                }
                                SettingsSwitchRow(
                                    title = "Sidik Jari",
                                    subtitle = fingerprintSubtitle,
                                    icon = Icons.Filled.Fingerprint,
                                    iconTint = securityTint,
                                    checked = settings.fingerprintUnlockEnabled && settings.hasAnyAppLockCredential,
                                    testTag = "switch_fingerprint_unlock",
                                    onCheckedChange = { enabled ->
                                        bioCaps = BiometricAuthHelper.getCapabilities(context)
                                        if (enabled && !settings.hasAnyAppLockCredential) {
                                            Toast.makeText(
                                                context,
                                                "Buat PIN atau Pola dulu sebagai cadangan sebelum mengaktifkan Sidik Jari.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                            onOpenPasswordScreen()
                                            return@SettingsSwitchRow
                                        }
                                        if (enabled && bioCaps.availability == BiometricAvailability.NOT_ENROLLED) {
                                            Toast.makeText(
                                                context,
                                                "Daftarkan sidik jari di Pengaturan HP terlebih dahulu.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                        onToggleFingerprintUnlock(enabled)
                                    }
                                )

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                val faceSubtitle = when {
                                    !settings.hasAnyAppLockCredential -> "Atur PIN atau Pola dulu sebagai cadangan"
                                    settings.faceUnlockEnabled && settings.hasEnrolledFace ->
                                        "Aktif • scan wajah otomatis lewat kamera depan"
                                    settings.hasEnrolledFace ->
                                        "Wajah tersimpan (nonaktif)"
                                    else ->
                                        "Belum terdaftar — aktifkan untuk mendaftarkan wajah"
                                }
                                SettingsSwitchRow(
                                    title = "Pengenalan Wajah (Otomatis)",
                                    subtitle = faceSubtitle,
                                    icon = Icons.Filled.Face,
                                    iconTint = securityTint,
                                    checked = settings.faceUnlockEnabled && settings.hasEnrolledFace && settings.hasAnyAppLockCredential,
                                    testTag = "switch_face_unlock",
                                    onCheckedChange = { enabled ->
                                        if (enabled && !settings.hasAnyAppLockCredential) {
                                            Toast.makeText(
                                                context,
                                                "Buat PIN atau Pola dulu sebagai cadangan sebelum mengaktifkan Pengenalan Wajah.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                            onOpenPasswordScreen()
                                            return@SettingsSwitchRow
                                        }
                                        if (enabled && !settings.hasEnrolledFace) {
                                            requestProtectedAccess(ProtectedSettingsAction.MANAGE_FACE_DATA)
                                            return@SettingsSwitchRow
                                        }
                                        onToggleFaceUnlock(enabled)
                                    }
                                )

                                if (settings.hasEnrolledFace && settings.hasAnyAppLockCredential) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    SettingsSwitchRow(
                                        title = "Wajib Mata Terbuka",
                                        subtitle = "Mencegah buka kunci saat mata terpejam atau tertidur",
                                        icon = Icons.Filled.Face,
                                        iconTint = securityTint,
                                        checked = settings.faceRequireEyesOpen,
                                        testTag = "switch_face_require_eyes_open",
                                        onCheckedChange = { enabled ->
                                            if (!enabled && settings.faceRequireEyesOpen) {
                                                requestProtectedAccess(ProtectedSettingsAction.DISABLE_FACE_EYES_OPEN)
                                            } else {
                                                onToggleFaceRequireEyesOpen(enabled)
                                            }
                                        }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    SettingsSwitchRow(
                                        title = "Sembunyikan Pratinjau Kamera",
                                        subtitle = "Tetap pindai wajah otomatis hanya dengan ikon cincin animasi",
                                        icon = Icons.Filled.Shield,
                                        iconTint = connectionTint,
                                        checked = settings.hideFaceCameraPreview,
                                        testTag = "switch_hide_face_preview",
                                        onCheckedChange = onToggleHideFaceCameraPreview
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    SettingsNavRow(
                                        title = "Kelola Data Wajah",
                                        subtitle = "Dilindungi Biometrik/PIN • Pindai ulang atau hapus data wajah",
                                        icon = Icons.Filled.Face,
                                        iconTint = connectionTint,
                                        badgeText = "Terdaftar",
                                        badgeColor = onlineTint,
                                        testTag = "tile_manage_face_data",
                                        onClick = { requestProtectedAccess(ProtectedSettingsAction.MANAGE_FACE_DATA) }
                                    )
                                }

                                val showTestLockRow = (settings.requireAppPin && settings.hasAnyAppLockCredential) ||
                                    (settings.fingerprintUnlockEnabled && settings.hasAnyAppLockCredential)
                                AnimatedVisibility(visible = showTestLockRow) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (settings.requireAppPin && settings.hasAnyAppLockCredential) {
                                            FilledTonalButton(
                                                onClick = { onLockAppNow() },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("btn_test_lock_screen")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lock,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Uji Layar Kunci", style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                        if (settings.fingerprintUnlockEnabled && settings.hasAnyAppLockCredential) {
                                            if (bioCaps.canUseAnyBiometric) {
                                                OutlinedButton(
                                                    onClick = {
                                                        BiometricAuthHelper.authenticate(
                                                            context = context,
                                                            title = "Uji Sidik Jari Bikora SmartKey",
                                                            mode = BiometricPromptMode.FINGERPRINT,
                                                            negativeButtonText = "Tutup",
                                                            onSuccess = {
                                                                Toast.makeText(
                                                                    context,
                                                                    "Sidik jari berhasil diverifikasi!",
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            },
                                                            onAttemptFailed = { msg ->
                                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                            },
                                                            onError = { msg ->
                                                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                            }
                                                        )
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("btn_test_biometric")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Fingerprint,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Uji Sidik Jari", style = MaterialTheme.typography.labelMedium)
                                                }
                                            } else if (biometricAvailability == BiometricAvailability.NOT_ENROLLED) {
                                                OutlinedButton(
                                                    onClick = { BiometricAuthHelper.openBiometricEnrollSettings(context) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("btn_enroll_biometric")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Fingerprint,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Atur Sidik Jari HP", style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "cat_security_motor") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "KEAMANAN MOTOR",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            GroupedSettingsPanel {
                                val canUseFingerprintForMotor = BiometricAuthHelper.isStrongFingerprintAvailable(context)
                                SettingsSwitchRow(
                                    title = "Nyalakan Kendaraan via Sidik Jari",
                                    subtitle = when {
                                        canUseFingerprintForMotor ->
                                            "Hidupkan & matikan kendaraan dengan sidik jari • tombol Kontak ON, Starter, Langsung Hidup, & Pemanas Mesin otomatis disembunyikan saat mesin mati"
                                        settings.fingerprintMotorControlEnabled ->
                                            "Sensor sidik jari HP nonaktif — matikan saklar ini atau daftarkan ulang sidik jari di Pengaturan HP"
                                        else ->
                                            "Sensor sidik jari belum aktif di pengaturan keamanan HP Anda"
                                    },
                                    icon = Icons.Filled.Fingerprint,
                                    iconTint = securityTint,
                                    checked = settings.fingerprintMotorControlEnabled,
                                    testTag = "switch_fingerprint_motor_control",
                                    onCheckedChange = { enable ->
                                        if (enable) {
                                            if (!canUseFingerprintForMotor) {
                                                Toast.makeText(
                                                    context,
                                                    "Aktifkan sidik jari terlebih dahulu di pengaturan keamanan HP Anda.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                onToggleFingerprintMotorControl(true)
                                            }
                                        } else if (canUseFingerprintForMotor) {
                                            BiometricAuthHelper.authenticate(
                                                context = context,
                                                title = "Nonaktifkan Kontrol Sidik Jari",
                                                subtitle = "Tempelkan sidik jari pemilik untuk menonaktifkan fitur ini",
                                                mode = BiometricPromptMode.FINGERPRINT,
                                                negativeButtonText = "Batal",
                                                onNegativeButton = {},
                                                onSuccess = {
                                                    onToggleFingerprintMotorControl(false)
                                                },
                                                onError = { errMsg ->
                                                    if (errMsg.isNotBlank()) {
                                                        Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            )
                                        } else {
                                            onToggleFingerprintMotorControl(false)
                                        }
                                    }
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                SettingsSwitchRow(
                                    title = "Pengaman Tahan Tombol",
                                    subtitle = "Tahan 1 detik untuk mematikan Kontak agar tidak tertekan tidak sengaja",
                                    icon = Icons.Filled.Shield,
                                    iconTint = securityTint,
                                    checked = settings.safeHoldButtonsEnabled,
                                    testTag = "switch_safe_hold",
                                    onCheckedChange = onToggleSafeHoldButtons
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                SettingsSwitchRow(
                                    title = "Peringatan Anti-Lupa",
                                    subtitle = "Pengingat & getar saat koneksi putus dan Kontak masih ON",
                                    icon = Icons.Filled.WarningAmber,
                                    iconTint = warningTint,
                                    checked = settings.walkAwayAlertEnabled,
                                    testTag = "switch_walk_away_alert",
                                    onCheckedChange = onToggleWalkAwayAlert
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                SettingsSwitchRow(
                                    title = "Peringatan Mode Aman",
                                    subtitle = "Sirine bawaan saat kontak dipaksa ON di Mode Aman",
                                    icon = Icons.Filled.NotificationsActive,
                                    iconTint = warningTint,
                                    checked = settings.alarmNotificationEnabled,
                                    testTag = "switch_alarm_notification",
                                    onCheckedChange = onToggleAlarmNotification
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                SettingsSwitchRow(
                                    title = "Sensor Getar Motor",
                                    subtitle = when {
                                        !uiState.isModuleConnected ->
                                            "Sambungkan ke perangkat motor untuk mengubah pengaturan ini."
                                        settings.vibrationSensorEnabled ->
                                            "Aktif di Mode Aman — matikan sementara saat parkir di tempat ramai"
                                        else ->
                                            "Sensor getar dimatikan — alarm Mode Aman hanya aktif jika kunci dipaksa ON"
                                    },
                                    icon = Icons.Filled.Vibration,
                                    iconTint = when {
                                        !uiState.isModuleConnected -> MaterialTheme.colorScheme.onSurfaceVariant
                                        settings.vibrationSensorEnabled -> securityTint
                                        else -> warningTint
                                    },
                                    checked = settings.vibrationSensorEnabled,
                                    hardwareLocked = !uiState.isModuleConnected,
                                    testTag = "switch_vibration_sensor",
                                    onCheckedChange = onToggleVibrationSensor
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            BikoraBuiltinSoundPlayer.playAlarm(context)
                                            Toast.makeText(
                                                context,
                                                "Memutar sirine alarm bawaan",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("btn_test_alarm_sound")
                                    ) {
                                        Icon(
                                            Icons.Filled.NotificationsActive,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Uji Sirine", style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            BikoraBuiltinSoundPlayer.playReminder(context)
                                            Toast.makeText(
                                                context,
                                                "Memutar nada pengingat bawaan",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("btn_test_reminder_sound")
                                    ) {
                                        Icon(
                                            Icons.Filled.WarningAmber,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Uji Pengingat", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsCategory.APPEARANCE -> {
                    item(key = "cat_appearance") {
                        val customBgBitmap by rememberMotorPhotoBitmap(
                            photoPath = settings.customBackgroundPath,
                            maxDimension = 256
                        )
                        val hasCustomBg = settings.customBackgroundPath.isNotBlank() && customBgBitmap != null

                        GroupedSettingsPanel {
                            // Latar Belakang Aplikasi (Galeri + Default Lokal)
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
                                    SettingsIconBadge(
                                        icon = Icons.Filled.Wallpaper,
                                        contentDescription = "Latar Belakang Aplikasi",
                                        tint = appearanceTint
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Latar Belakang Aplikasi",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (hasCustomBg) "Foto galeri perangkat" else "Bawaan Bikora SmartKey",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(SettingsPreviewBoxShape)
                                    ) {
                                        if (hasCustomBg && customBgBitmap != null) {
                                            Image(
                                                bitmap = customBgBitmap!!,
                                                contentDescription = "Pratinjau latar belakang galeri",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.linearGradient(
                                                            listOf(
                                                                MaterialTheme.colorScheme.primaryContainer,
                                                                MaterialTheme.colorScheme.tertiaryContainer,
                                                                MaterialTheme.colorScheme.surfaceContainerHigh
                                                            )
                                                        )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Wallpaper,
                                                    contentDescription = "Pratinjau latar belakang bawaan",
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = onPickCustomBackground,
                                        shape = SettingsBtnShape,
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("btn_pick_custom_bg")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PhotoLibrary,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Pilih dari Galeri", style = MaterialTheme.typography.labelMedium)
                                    }
                                    if (settings.customBackgroundPath.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = onResetCustomBackground,
                                            shape = SettingsBtnShape,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("btn_reset_custom_bg")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.RestartAlt,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Bawaan", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }

                                // Kontras / Peredupan Latar Belakang (hanya muncul saat memakai foto galeri)
                                AnimatedVisibility(visible = hasCustomBg) {
                                    var dimDraft by remember(settings.backgroundDimLevel) {
                                        mutableFloatStateOf(settings.backgroundDimLevel)
                                    }
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Kontras Peredupan Latar",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${(dimDraft * 100f).roundToInt()}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Slider(
                                            value = dimDraft,
                                            onValueChange = { dimDraft = it },
                                            onValueChangeFinished = { onBackgroundDimChange(dimDraft) },
                                            valueRange = 0.15f..0.85f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = MaterialTheme.colorScheme.primary,
                                                activeTrackColor = MaterialTheme.colorScheme.primary
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("slider_background_dim")
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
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
                                    SettingsIconBadge(
                                        icon = if (isDark) Icons.Filled.DarkMode else Icons.Filled.BrightnessHigh,
                                        contentDescription = "Tema Tampilan",
                                        tint = appearanceTint
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Tema Tampilan",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = settings.themeMode.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                SingleChoiceSegmentedButtonRow(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    AppThemeMode.entries.forEachIndexed { index, mode ->
                                        SegmentedButton(
                                            shape = SegmentedButtonDefaults.itemShape(
                                                index = index,
                                                count = AppThemeMode.entries.size
                                            ),
                                            selected = settings.themeMode == mode,
                                            onClick = {
                                                HapticHelper.vibrateTick(context, strong = false)
                                                onSelectThemeMode(mode)
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("theme_mode_${mode.name.lowercase()}"),
                                            label = {
                                                Text(
                                                    text = mode.label,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            com.sarama.motor.ui.components.MenuLayoutStyleSelectorBlock(
                                selectedStyle = settings.menuLayoutStyle,
                                onSelectStyle = onSelectMenuLayoutStyle
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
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
                                    SettingsIconBadge(
                                        icon = Icons.Filled.DashboardCustomize,
                                        contentDescription = "Posisi Menu",
                                        tint = appearanceTint
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Posisi Menu",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = settings.navMenuPosition.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                SingleChoiceSegmentedButtonRow(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    NavMenuPosition.entries.forEachIndexed { index, position ->
                                        SegmentedButton(
                                            shape = SegmentedButtonDefaults.itemShape(
                                                index = index,
                                                count = NavMenuPosition.entries.size
                                            ),
                                            selected = settings.navMenuPosition == position,
                                            onClick = {
                                                HapticHelper.vibrateTick(context, strong = false)
                                                onSelectNavMenuPosition(position)
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("nav_pos_${position.name.lowercase()}"),
                                            label = {
                                                Text(
                                                    text = position.label,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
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
                                    SettingsIconBadge(
                                        icon = Icons.Filled.Palette,
                                        contentDescription = "Warna Aksen",
                                        tint = appearanceTint
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Warna Aksen",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = settings.accentTheme.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AccentTheme.entries.forEach { accent ->
                                        val isSelected = settings.accentTheme == accent
                                        val isDynamic = accent == AccentTheme.DYNAMIC
                                        val swatchColor = if (isDynamic) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            Color(accent.previewColorHex)
                                        }
                                        val dynamicBrush = Brush.linearGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.tertiary
                                            )
                                        )
                                        val onSelectSwatch = remember(onSelectAccentTheme, accent, context) {
                                            {
                                                HapticHelper.vibrateTick(context, strong = false)
                                                onSelectAccentTheme(accent)
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(CircleShape)
                                                .clickable(onClick = onSelectSwatch)
                                                .testTag("swatch_accent_${accent.name.lowercase()}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .then(
                                                        if (isDynamic) {
                                                            Modifier.background(dynamicBrush)
                                                        } else {
                                                            Modifier.background(swatchColor)
                                                        }
                                                    )
                                                    .border(
                                                        width = if (isSelected) 3.dp else 1.dp,
                                                        color = if (isSelected) {
                                                            MaterialTheme.colorScheme.onSurface
                                                        } else {
                                                            MaterialTheme.colorScheme.outlineVariant
                                                        },
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                val iconTint = if (swatchColor.luminance() > 0.44f) Color(0xFF0A0D12) else Color.White
                                                when {
                                                    isSelected -> {
                                                        Icon(
                                                            imageVector = Icons.Filled.Check,
                                                            contentDescription = "Tema ${accent.label} terpilih",
                                                            tint = iconTint,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    isDynamic -> {
                                                        Icon(
                                                            imageVector = Icons.Filled.Palette,
                                                            contentDescription = "Tema ${accent.label}",
                                                            tint = iconTint,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            SettingsSwitchRow(
                                title = "Layar Tetap Menyala",
                                subtitle = "Layar tidak redup saat ponsel terpasang di stang",
                                icon = Icons.Filled.BrightnessHigh,
                                iconTint = appearanceTint,
                                checked = settings.keepScreenOn,
                                testTag = "switch_keep_screen_on",
                                onCheckedChange = onToggleKeepScreenOn
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            SettingsSwitchRow(
                                title = "Getaran Sentuhan",
                                subtitle = "Getar ringan singkat saat tombol ditekan (bunyi penanda tetap dari motor)",
                                icon = Icons.Filled.Vibration,
                                iconTint = appearanceTint,
                                checked = settings.hapticEnabled,
                                testTag = "switch_haptic",
                                onCheckedChange = onToggleHaptic
                            )
                        }
                    }
                }

                SettingsCategory.VOICE_INFO -> {
                    item(key = "cat_voice_info") {
                        GroupedSettingsPanel {
                            SettingsSwitchRow(
                                title = "Asisten Suara",
                                subtitle = if (settings.smartOfflineVoiceEnabled) {
                                    "Aktif • Memahami kalimat santai tanpa internet"
                                } else {
                                    "Nonaktif • Hanya kalimat perintah baku"
                                },
                                icon = Icons.Filled.OfflineBolt,
                                iconTint = voiceTint,
                                checked = settings.smartOfflineVoiceEnabled,
                                testTag = "switch_smart_offline_voice",
                                onCheckedChange = onToggleSmartOfflineVoice
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            SettingsSwitchRow(
                                title = "Pintasan Suara Tombol Volume",
                                subtitle = if (settings.volumeVoiceShortcutEnabled) {
                                    "Aktif • Tekan tombol Volume 2x cepat untuk langsung bicara (hemat baterai)"
                                } else {
                                    "Tekan tombol Volume 2x cepat saat di kokpit tanpa menyentuh layar"
                                },
                                icon = Icons.Filled.RecordVoiceOver,
                                iconTint = voiceTint,
                                checked = settings.volumeVoiceShortcutEnabled,
                                testTag = "switch_volume_voice_shortcut",
                                onCheckedChange = onToggleVolumeVoiceShortcut
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            SettingsSwitchRow(
                                title = "Konfirmasi Suara Matikan Mesin",
                                subtitle = "Minta konfirmasi sebelum mematikan mesin atau mengaktifkan Mode Aman lewat perintah suara saat kontak menyala",
                                icon = Icons.Filled.Security,
                                iconTint = warningTint,
                                checked = settings.voiceShutdownConfirmEnabled,
                                testTag = "switch_voice_shutdown_confirm",
                                onCheckedChange = onToggleVoiceShutdownConfirm
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            SettingsNavRow(
                                title = "Kata Kunci & Balasan Suara",
                                subtitle = "\"${settings.voiceStartCommand}\" / \"${settings.voiceStopCommand}\"",
                                icon = Icons.Filled.RecordVoiceOver,
                                iconTint = appearanceTint,
                                testTag = "tile_voice_settings",
                                onClick = { showVoiceDialog = true }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showVoiceDialog) {
        VoiceSettingsDialog(
            initialStartCmd = settings.voiceStartCommand,
            initialStartReply = settings.voiceStartReply,
            initialStopCmd = settings.voiceStopCommand,
            initialStopReply = settings.voiceStopReply,
            onDismiss = { showVoiceDialog = false },
            onSave = { startCmd, stopCmd, startReply, stopReply ->
                onSaveVoiceSettings(startCmd, stopCmd, startReply, stopReply)
                showVoiceDialog = false
            }
        )
    }

    if (showOtaDialog) {
        if (uiState.otaState.succeeded) {
            androidx.compose.runtime.LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(1500L)
                onResetOtaState()
                showOtaDialog = false
            }
        }
        OtaFirmwareDialog(
            isModuleConnected = uiState.isModuleConnected,
            ignitionOn = uiState.ignitionOn,
            lockModeAman = uiState.lockModeAman,
            activeIp = uiState.selectedMotor?.ipAddress ?: settings.activeIp,
            otaState = uiState.otaState,
            onStartOtaUpdate = onStartOtaUpdate,
            onSuppressNextBackgroundLock = onSuppressNextBackgroundLock,
            onDismiss = {
                if (!uiState.otaState.isUploading) {
                    onResetOtaState()
                    showOtaDialog = false
                }
            }
        )
    }

    pendingAuthAction?.let { action ->
        OwnerSecurityAuthGateDialog(
            featureName = action.featureName,
            actionButtonLabel = action.actionButtonLabel,
            expectedPin = settings.appPin,
            expectedPattern = settings.appPattern,
            preferredLockMethod = settings.effectivePrimaryLockMethod,
            failedAttempts = uiState.lockFailedAttempts,
            lockoutUntilElapsedMs = uiState.lockoutUntilElapsedMs,
            onVerifyPin = onVerifyOwnerPin,
            onVerifyPattern = onVerifyOwnerPattern,
            onVerified = {
                pendingAuthAction = null
                openProtectedAction(action)
            },
            onOpenPinSettings = onOpenPasswordScreen,
            onDismiss = { pendingAuthAction = null }
        )
    }

    if (showRfPairingDialog) {
        RfRemotePairingDialog(
            isModuleConnected = uiState.isModuleConnected,
            lockModeAman = uiState.lockModeAman,
            ignitionOn = uiState.ignitionOn,
            activeIp = uiState.selectedMotor?.ipAddress ?: settings.activeIp,
            rfState = uiState.rfPairingState,
            onRefreshState = onRefreshRfPairingState,
            onStartLearnSlot = onStartRfLearnSlot,
            onCancelLearn = onCancelRfLearn,
            onClearAllCodes = onClearRfRemoteCodes,
            onDismiss = { showRfPairingDialog = false }
        )
    }

    if (showFaceEnrollDialog) {
        FaceEnrollmentDialog(
            hasExistingFace = settings.hasEnrolledFace,
            onEnrolled = { templateData ->
                onSaveEnrolledFace(templateData)
                Toast.makeText(
                    context,
                    "Pengenalan wajah aktif! Wajah akan otomatis dipindai saat membuka aplikasi.",
                    Toast.LENGTH_LONG
                ).show()
            },
            onDeleteFace = {
                onClearEnrolledFace()
                Toast.makeText(context, "Data wajah dihapus", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showFaceEnrollDialog = false }
        )
    }

    if (showStarterCalDialog) {
        StarterCalibrationDialog(
            isModuleConnected = uiState.isModuleConnected,
            initialCrankMs = settings.starterCrankMs,
            initialPumpDelayMs = settings.fuelPumpDelayMs,
            calibrationState = uiState.starterCalibrationState,
            onSave = onSaveStarterCalibration,
            onDismiss = {
                if (!uiState.starterCalibrationState.isSaving) {
                    onClearStarterCalibrationStatus()
                    showStarterCalDialog = false
                }
            }
        )
    }
}

