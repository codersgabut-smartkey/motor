package com.sarama.motor.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.sarama.motor.network.HapticHelper
import com.sarama.motor.ui.theme.StatusDanger
import com.sarama.motor.ui.theme.StatusDangerLight
import com.sarama.motor.ui.theme.StatusInfo
import com.sarama.motor.ui.theme.StatusInfoLight
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusOnlineLight
import com.sarama.motor.ui.theme.StatusWarning
import com.sarama.motor.ui.theme.StatusWarningLight
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import androidx.compose.runtime.mutableIntStateOf
import com.sarama.motor.data.AppLockMethod
import com.sarama.motor.data.AppSettings
import com.sarama.motor.ui.components.PatternLockPad
import com.sarama.motor.ui.components.PatternPadFeedback
import com.sarama.motor.viewmodel.OtaUpdateUiState
import com.sarama.motor.viewmodel.RfPairingUiState
import com.sarama.motor.viewmodel.StarterCalibrationUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
internal fun SettingsIconBadge(
    icon: ImageVector,
    contentDescription: String,
    tint: Color
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
internal fun GroupedSettingsPanel(content: @Composable () -> Unit) {
    val isDark = isCockpitDarkTheme()
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = if (isDark) 1.dp else 0.dp,
        shadowElevation = if (isDark) 0.dp else 1.5.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.34f else 0.52f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            content()
        }
    }
}

@Composable
internal fun SettingsNavRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    testTag: String,
    badgeText: String? = null,
    badgeColor: Color = iconTint,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(MaterialTheme.shapes.medium)
            .clickable(
                onClick = {
                    HapticHelper.vibrateTick(context, strong = false)
                    onClick()
                }
            )
            .padding(vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SettingsIconBadge(
            icon = icon,
            contentDescription = title,
            tint = iconTint
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!badgeText.isNullOrBlank()) {
            Surface(
                color = badgeColor.copy(alpha = 0.15f),
                shape = CircleShape
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Buka $title",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    checked: Boolean,
    testTag: String,
    hardwareLocked: Boolean = false,
    onCheckedChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val handleToggle: (Boolean) -> Unit = { nextChecked ->
        if (!hardwareLocked) {
            if (testTag == "switch_haptic") {
                HapticHelper.isHapticEnabled = nextChecked
                if (nextChecked) {
                    HapticHelper.vibrateTick(context, strong = true, force = true)
                }
            } else {
                HapticHelper.vibrateTick(context, strong = false)
            }
        }
        onCheckedChange(nextChecked)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (hardwareLocked) 0.56f else 1f)
            .clip(MaterialTheme.shapes.medium)
            .clickable(
                interactionSource = interactionSource,
                indication = if (hardwareLocked) null else ripple()
            ) { handleToggle(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SettingsIconBadge(
            icon = icon,
            contentDescription = title,
            tint = iconTint
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            enabled = !hardwareLocked,
            onCheckedChange = handleToggle,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        )
    }
}

@Composable
internal fun VoiceSettingsDialog(
    initialStartCmd: String,
    initialStartReply: String,
    initialStopCmd: String,
    initialStopReply: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var voiceStartCmd by remember { mutableStateOf(initialStartCmd) }
    var voiceStartReply by remember { mutableStateOf(initialStartReply) }
    var voiceStopCmd by remember { mutableStateOf(initialStopCmd) }
    var voiceStopReply by remember { mutableStateOf(initialStopReply) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val cleanStartCmd = voiceStartCmd.trim()
    val cleanStopCmd = voiceStopCmd.trim()
    val canSave = cleanStartCmd.isNotEmpty() && cleanStopCmd.isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Perintah & Balasan Suara") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = voiceStartCmd,
                    onValueChange = {
                        voiceStartCmd = it
                        validationError = null
                    },
                    label = { Text("Perintah Hidupkan Motor") },
                    placeholder = { Text("Contoh: hidupkan motor") },
                    isError = validationError != null && cleanStartCmd.isEmpty(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_voice_start_cmd")
                )
                OutlinedTextField(
                    value = voiceStartReply,
                    onValueChange = { voiceStartReply = it },
                    label = { Text("Balasan Saat Hidup") },
                    placeholder = { Text("Contoh: Siap, mesin dinyalakan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = voiceStopCmd,
                    onValueChange = {
                        voiceStopCmd = it
                        validationError = null
                    },
                    label = { Text("Perintah Matikan Motor") },
                    placeholder = { Text("Contoh: matikan motor") },
                    isError = validationError != null && cleanStopCmd.isEmpty(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_voice_stop_cmd")
                )
                OutlinedTextField(
                    value = voiceStopReply,
                    onValueChange = { voiceStopReply = it },
                    label = { Text("Balasan Saat Mati") },
                    placeholder = { Text("Contoh: Mesin dimatikan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!validationError.isNullOrBlank()) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!canSave) {
                        validationError = "Perintah hidupkan dan matikan motor tidak boleh kosong."
                        return@Button
                    }
                    onSave(
                        cleanStartCmd,
                        cleanStopCmd,
                        voiceStartReply.trim().ifBlank { initialStartReply },
                        voiceStopReply.trim().ifBlank { initialStopReply }
                    )
                },
                enabled = canSave,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_save_voice_settings")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Batal")
            }
        }
    )
}

@Composable
internal fun OtaFirmwareDialog(
    isModuleConnected: Boolean,
    ignitionOn: Boolean,
    lockModeAman: Boolean = false,
    activeIp: String,
    otaState: OtaUpdateUiState,
    connectedVariant: com.sarama.motor.network.FirmwareHardwareVariant? = null,
    currentFirmwareVersion: String? = null,
    onStartOtaUpdate: (ByteArray, String) -> Unit,
    onSuppressNextBackgroundLock: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isDark = isCockpitDarkTheme()
    val onlineTint = if (isDark) StatusOnline else StatusOnlineLight
    val dangerTint = if (isDark) StatusDanger else StatusDangerLight
    val infoTint = if (isDark) StatusInfo else StatusInfoLight
    val scope = rememberCoroutineScope()
    var pickedFileName by remember { mutableStateOf<String?>(null) }
    var pickedBytes by remember { mutableStateOf<ByteArray?>(null) }
    var validatedInfo by remember { mutableStateOf<com.sarama.motor.network.OtaFirmwareValidationResult.Valid?>(null) }
    var localReadError by remember { mutableStateOf<String?>(null) }

    val otaHistoryPrefs = remember(context) {
        context.getSharedPreferences("sarama_ota_history", android.content.Context.MODE_PRIVATE)
    }
    val variantPrefKey = connectedVariant?.let { "installed_release_tag_${it.name}" }
    var installedReleaseTag by remember(variantPrefKey) {
        mutableStateOf(
            if (variantPrefKey != null) otaHistoryPrefs.getString(variantPrefKey, null) else null
        )
    }

    // Safe Online Auto-Detect & Download state
    var isCheckingOnline by remember { mutableStateOf(false) }
    var isDownloadingOnline by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var onlineRelease by remember { mutableStateOf<com.sarama.motor.network.GitHubReleaseInfo?>(null) }
    var onlineStatusNote by remember { mutableStateOf<String?>(null) }
    var onlineStatusIsError by remember { mutableStateOf(false) }

    LaunchedEffect(otaState.succeeded) {
        if (otaState.succeeded && variantPrefKey != null) {
            val tagFromOnline = onlineRelease?.tagName
            val tagFromFile = pickedFileName?.let { name ->
                Regex("""v\d+\.\d+\.\d+""", RegexOption.IGNORE_CASE).find(name)?.value
            }
            val resolvedTag = tagFromOnline ?: tagFromFile
            if (!resolvedTag.isNullOrBlank()) {
                otaHistoryPrefs.edit().putString(variantPrefKey, resolvedTag).apply()
                installedReleaseTag = resolvedTag
                onlineRelease = null
                onlineStatusNote = "Firmware sudah versi terbaru ($resolvedTag)."
                onlineStatusIsError = false
            }
        }
    }

    fun applyValidatedFirmware(fileName: String, bytes: ByteArray) {
        when (val check = com.sarama.motor.network.OtaFirmwareValidator.validate(bytes)) {
            is com.sarama.motor.network.OtaFirmwareValidationResult.Valid -> {
                if (connectedVariant != null && check.targetVariant != null && check.targetVariant != connectedVariant) {
                    pickedFileName = fileName
                    pickedBytes = null
                    validatedInfo = null
                    localReadError = "Ditolak demi keamanan: file ini untuk ${check.targetVariant.displayLabel}, sedangkan perangkat terhubung adalah ${connectedVariant.displayLabel}."
                } else {
                    pickedFileName = fileName
                    pickedBytes = bytes
                    validatedInfo = check
                    localReadError = null
                }
            }
            is com.sarama.motor.network.OtaFirmwareValidationResult.Invalid -> {
                pickedFileName = fileName
                pickedBytes = null
                validatedInfo = null
                localReadError = check.reason
            }
        }
    }

    val binPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        localReadError = null
        validatedInfo = null
        scope.launch {
            val maxAllowedBytes = com.sarama.motor.network.OtaFirmwareValidator.MAX_FIRMWARE_BYTES
            val loaded = withContext(Dispatchers.IO) {
                try {
                    var resolvedName = "firmware.bin"
                    var declaredSize = -1L
                    context.contentResolver.query(
                        uri,
                        arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                        null,
                        null,
                        null
                    )?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            if (nameIdx >= 0) {
                                resolvedName = cursor.getString(nameIdx) ?: resolvedName
                            }
                            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                                declaredSize = cursor.getLong(sizeIdx)
                            }
                        }
                    }
                    if (declaredSize > maxAllowedBytes) {
                        return@withContext Triple(resolvedName, null, true)
                    }
                    val out = java.io.ByteArrayOutputStream()
                    val buf = ByteArray(8192)
                    var tooLarge = false
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            if (out.size() + read > maxAllowedBytes) {
                                tooLarge = true
                                break
                            }
                            out.write(buf, 0, read)
                        }
                    } ?: return@withContext null
                    Triple(resolvedName, if (tooLarge) null else out.toByteArray(), tooLarge)
                } catch (_: Exception) {
                    null
                }
            }
            if (loaded == null) {
                localReadError = "Gagal membuka file pembaruan dari penyimpanan HP."
            } else {
                val (name, bytes, tooLarge) = loaded
                when {
                    !name.endsWith(".bin", ignoreCase = true) -> {
                        localReadError = "Format file tidak sesuai. Gunakan file pembaruan resmi Sarama SmartKey."
                        pickedFileName = name
                        pickedBytes = null
                    }
                    tooLarge || bytes == null -> {
                        localReadError = "Ukuran file terlalu besar (maksimal 2 MB untuk perangkat SmartKey)."
                        pickedFileName = name
                        pickedBytes = null
                    }
                    else -> applyValidatedFirmware(name, bytes)
                }
            }
        }
    }

    val isBusy = otaState.isUploading || isDownloadingOnline || isCheckingOnline
    val variantMatched = connectedVariant == null ||
        validatedInfo?.targetVariant == null ||
        validatedInfo?.targetVariant == connectedVariant
    val safeToUpload = isModuleConnected && !ignitionOn && !lockModeAman &&
        pickedBytes != null && validatedInfo != null && variantMatched && !isBusy
    val vehicleLabel = if (connectedVariant?.isCar == true) "Mobil" else "Motor"

    AlertDialog(
        onDismissRequest = {
            if (!otaState.isUploading && !isDownloadingOnline) {
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !otaState.isUploading && !isDownloadingOnline,
            dismissOnClickOutside = !otaState.isUploading && !isDownloadingOnline
        ),
        icon = {
            Icon(
                imageVector = Icons.Filled.SystemUpdate,
                contentDescription = "Pembaruan Perangkat",
                tint = if (otaState.succeeded) onlineTint else MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Pembaruan Perangkat") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Perbarui firmware ${vehicleLabel.lowercase()} lewat Hotspot HP tanpa bongkar modul. Sistem otomatis mengunci varian chip agar tidak salah flash.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isModuleConnected) "• Koneksi Perangkat: Terhubung" else "• Koneksi Perangkat: Terputus (sambungkan dulu)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isModuleConnected) onlineTint else dangerTint
                        )
                        if (connectedVariant != null) {
                            val displayFw = com.sarama.motor.network.GitHubReleaseChecker.formatFirmwareDisplayVersion(
                                moduleFirmwareVersion = currentFirmwareVersion,
                                installedReleaseTag = installedReleaseTag
                            )
                            Text(
                                text = "• Perangkat Terdeteksi: ${connectedVariant.displayLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = infoTint
                            )
                            if (!displayFw.isNullOrBlank()) {
                                Text(
                                    text = "• Versi Terpasang: $displayFw",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = infoTint
                                )
                            }
                        }
                        Text(
                            text = if (!lockModeAman) "• Mode Keamanan: Mode Normal (Siap)" else "• Mode Keamanan: Mode Aman (Buka kunci ke Mode Normal dulu)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (!lockModeAman) onlineTint else dangerTint
                        )
                        Text(
                            text = if (!ignitionOn) "• Kontak $vehicleLabel: Mati (Siap)" else "• Kontak $vehicleLabel: Menyala (Matikan kontak dulu)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (!ignitionOn) onlineTint else dangerTint
                        )
                    }
                }

                // Auto-Detect & Download Official Firmware per Hardware Variant
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = infoTint.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, infoTint.copy(alpha = 0.30f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Periksa & Unduh Pembaruan Resmi Otomatis",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (connectedVariant == null) {
                            Text(
                                text = "Sambungkan perangkat terlebih dahulu agar aplikasi dapat mengenali seri modul (Bikora SmartKey / Bikora Pro / Autora Pro) secara otomatis.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            OutlinedButton(
                                onClick = {
                                    isCheckingOnline = true
                                    onlineStatusNote = null
                                    onlineStatusIsError = false
                                    scope.launch {
                                        val effectiveVer = com.sarama.motor.network.GitHubReleaseChecker
                                            .resolveEffectiveFirmwareReleaseVersion(
                                                moduleFirmwareVersion = currentFirmwareVersion,
                                                installedReleaseTag = installedReleaseTag
                                            )
                                        val refTag = effectiveVer ?: "0.0.0"
                                        when (val res = com.sarama.motor.network.GitHubReleaseChecker.checkLatestRelease(refTag)) {
                                            is com.sarama.motor.network.ReleaseCheckResult.UpdateAvailable -> {
                                                val asset = res.release.firmwareFor(connectedVariant)
                                                if (asset != null) {
                                                    onlineRelease = res.release
                                                    onlineStatusNote = if (effectiveVer != null) {
                                                        "Pembaruan tersedia: v$effectiveVer → ${res.release.tagName} untuk ${connectedVariant.displayLabel}."
                                                    } else {
                                                        "Pembaruan tersedia: ${res.release.tagName} untuk ${connectedVariant.displayLabel}."
                                                    }
                                                    onlineStatusIsError = false
                                                } else {
                                                    onlineRelease = null
                                                    onlineStatusNote = "Rilis ${res.release.tagName} belum menyertakan berkas pembaruan untuk ${connectedVariant.displayLabel}."
                                                    onlineStatusIsError = true
                                                }
                                            }
                                            is com.sarama.motor.network.ReleaseCheckResult.UpToDate -> {
                                                onlineRelease = null
                                                onlineStatusNote = "Perangkat sudah menggunakan versi terbaru (${res.release.tagName}). Tidak perlu diunduh ulang."
                                                onlineStatusIsError = false
                                            }
                                            is com.sarama.motor.network.ReleaseCheckResult.Error -> {
                                                onlineRelease = null
                                                onlineStatusNote = res.message
                                                onlineStatusIsError = true
                                            }
                                        }
                                        isCheckingOnline = false
                                    }
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_check_online_ota_bin")
                            ) {
                                Text(if (isCheckingOnline) "Memeriksa rilis resmi..." else "Periksa Pembaruan (${connectedVariant.productSeries})")
                            }

                            val matchedAsset = onlineRelease?.firmwareFor(connectedVariant)
                            if (matchedAsset != null) {
                                val (assetName, assetUrl) = matchedAsset
                                FilledTonalButton(
                                    onClick = {
                                        isDownloadingOnline = true
                                        downloadProgress = 0f
                                        localReadError = null
                                        validatedInfo = null
                                        scope.launch {
                                            val dl = com.sarama.motor.network.GitHubReleaseChecker.downloadFirmwareBinary(
                                                downloadUrl = assetUrl,
                                                onProgress = { pct -> downloadProgress = pct }
                                            )
                                            isDownloadingOnline = false
                                            dl.onSuccess { bytes ->
                                                applyValidatedFirmware(assetName, bytes)
                                                if (localReadError == null) {
                                                    onlineStatusNote = "Unduhan selesai dan terverifikasi. Tekan Kirim Pembaruan untuk memulai pemasangan."
                                                    onlineStatusIsError = false
                                                }
                                            }.onFailure { err ->
                                                onlineStatusNote = err.message ?: "Gagal mengunduh berkas pembaruan."
                                                onlineStatusIsError = true
                                            }
                                        }
                                    },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("btn_download_online_ota_bin")
                                ) {
                                    Text(
                                        text = if (isDownloadingOnline) {
                                            "Mengunduh (${(downloadProgress * 100).toInt()}%)..."
                                        } else {
                                            "Unduh Pembaruan ${onlineRelease?.tagName.orEmpty()}"
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (isDownloadingOnline) {
                                LinearProgressIndicator(
                                    progress = { downloadProgress.coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            onlineStatusNote?.let { note ->
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (onlineStatusIsError) dangerTint else onlineTint
                                )
                            }
                        }
                    }
                }

                FilledTonalButton(
                    onClick = {
                        onSuppressNextBackgroundLock()
                        binPickerLauncher.launch(arrayOf("application/octet-stream", "*/*"))
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("btn_pick_ota_bin")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudUpload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = pickedFileName?.let {
                            val kb = (pickedBytes?.size ?: 0) / 1024
                            if (kb > 0) "$it ($kb KB)" else it
                        } ?: "Atau Pilih File .bin dari HP"
                    )
                }

                validatedInfo?.let { info ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = onlineTint.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, onlineTint.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_ota_verified_info")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = onlineTint,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "File Resmi Sarama Terverifikasi",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = onlineTint
                                )
                            }
                            info.targetVariant?.let { v ->
                                Text(
                                    text = "Target: ${v.displayLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (!info.detectedVersion.isNullOrBlank()) {
                                Text(
                                    text = "Versi: ${info.detectedVersion}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "MD5: ${info.md5Hex.take(12)}… • SHA256: ${info.sha256Hex.take(12)}… (${info.sizeBytes / 1024} KB)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (otaState.isUploading) {
                    LinearProgressIndicator(
                        progress = { otaState.progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val feedbackMsg = localReadError ?: otaState.statusMessage
                if (!feedbackMsg.isNullOrBlank()) {
                    val isErr = localReadError != null || otaState.isError
                    Text(
                        text = feedbackMsg,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = when {
                            isErr -> dangerTint
                            otaState.succeeded -> onlineTint
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val bytes = pickedBytes
                    val name = pickedFileName ?: "firmware.bin"
                    if (bytes != null) {
                        onStartOtaUpdate(bytes, name)
                    }
                },
                enabled = safeToUpload,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_upload_ota_bin")
            ) {
                Text(if (otaState.isUploading) "Mengirim..." else "Kirim Pembaruan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !otaState.isUploading && !isDownloadingOnline,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(if (otaState.succeeded) "Tutup" else "Batal")
            }
        }
    )
}

@Composable
internal fun OwnerSecurityAuthGateDialog(
    featureName: String,
    actionButtonLabel: String,
    expectedPin: String,
    expectedPattern: String = "",
    preferredLockMethod: AppLockMethod = AppLockMethod.PIN,
    failedAttempts: Int = 0,
    lockoutUntilElapsedMs: Long = 0L,
    maxAttempts: Int = 5,
    onVerifyPin: ((String, (Boolean) -> Unit) -> Unit)? = null,
    onVerifyPattern: ((String, (Boolean) -> Unit) -> Unit)? = null,
    onVerified: () -> Unit,
    onOpenPinSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = isCockpitDarkTheme()
    val dangerTint = if (isDark) StatusDanger else StatusDangerLight
    val scope = rememberCoroutineScope()
    val hasAppPin = com.sarama.motor.data.LocalCryptoHelper.isValidStoredPin(expectedPin)
    val hasAppPattern = com.sarama.motor.data.LocalCryptoHelper.isValidStoredPattern(expectedPattern)
    val hasAnyCredential = hasAppPin || hasAppPattern
    var verifyMethod by remember(hasAppPin, hasAppPattern, preferredLockMethod) {
        mutableStateOf(
            when {
                preferredLockMethod == AppLockMethod.PATTERN && hasAppPattern -> AppLockMethod.PATTERN
                preferredLockMethod == AppLockMethod.PIN && hasAppPin -> AppLockMethod.PIN
                hasAppPattern -> AppLockMethod.PATTERN
                else -> AppLockMethod.PIN
            }
        )
    }
    var enteredPin by remember { mutableStateOf("") }
    var showPin by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var isVerifying by remember { mutableStateOf(false) }
    var patternFeedback by remember { mutableStateOf(PatternPadFeedback.NORMAL) }
    var patternResetNonce by remember { mutableIntStateOf(0) }
    var localFailedAttempts by remember { mutableIntStateOf(0) }
    var localLockoutUntilMs by remember { mutableStateOf(0L) }
    val effectiveLockoutUntilMs = maxOf(lockoutUntilElapsedMs, localLockoutUntilMs)
    val effectiveFailedAttempts = if (onVerifyPin != null || onVerifyPattern != null) failedAttempts else localFailedAttempts
    var lockoutRemainingSec by remember { mutableIntStateOf(0) }
    val isLockedOut = lockoutRemainingSec > 0 ||
        (effectiveLockoutUntilMs > 0L && android.os.SystemClock.elapsedRealtime() < effectiveLockoutUntilMs)

    LaunchedEffect(effectiveLockoutUntilMs) {
        if (effectiveLockoutUntilMs <= 0L) {
            lockoutRemainingSec = 0
            return@LaunchedEffect
        }
        while (true) {
            val remainingMs = effectiveLockoutUntilMs - android.os.SystemClock.elapsedRealtime()
            if (remainingMs <= 0L) {
                lockoutRemainingSec = 0
                localLockoutUntilMs = 0L
                authError = null
                break
            }
            lockoutRemainingSec = ((remainingMs + 999L) / 1000L).toInt()
            delay(250L)
        }
    }

    fun recordLocalFailureIfNeeded() {
        if (onVerifyPin == null && onVerifyPattern == null) {
            val next = localFailedAttempts + 1
            if (next >= maxAttempts) {
                localFailedAttempts = 0
                localLockoutUntilMs = android.os.SystemClock.elapsedRealtime() + 30_000L
            } else {
                localFailedAttempts = next
            }
        }
    }

    fun submitPinAttempt(digits: String) {
        if (isLockedOut || isVerifying || digits.length != 4) return
        isVerifying = true
        authError = null
        val finish: (Boolean) -> Unit = { valid ->
            isVerifying = false
            if (valid) {
                localFailedAttempts = 0
                localLockoutUntilMs = 0L
                onVerified()
            } else {
                recordLocalFailureIfNeeded()
                val remaining = (maxAttempts - (effectiveFailedAttempts + 1)).coerceAtLeast(0)
                authError = if (remaining > 0) {
                    "PIN 4 digit salah (sisa $remaining percobaan)."
                } else {
                    "Terlalu banyak percobaan salah. Tunggu 30 detik."
                }
                enteredPin = ""
            }
        }
        if (onVerifyPin != null) {
            onVerifyPin(digits, finish)
        } else {
            scope.launch {
                val valid = withContext(Dispatchers.Default) {
                    com.sarama.motor.data.LocalCryptoHelper.verifySecret(digits, expectedPin)
                }
                finish(valid)
            }
        }
    }

    fun submitPatternAttempt(drawn: String) {
        if (isLockedOut || isVerifying) return
        isVerifying = true
        authError = null
        val finish: (Boolean) -> Unit = { valid ->
            isVerifying = false
            if (valid) {
                localFailedAttempts = 0
                localLockoutUntilMs = 0L
                patternFeedback = PatternPadFeedback.SUCCESS
                onVerified()
            } else {
                recordLocalFailureIfNeeded()
                val remaining = (maxAttempts - (effectiveFailedAttempts + 1)).coerceAtLeast(0)
                authError = if (remaining > 0) {
                    "Pola salah (sisa $remaining percobaan)."
                } else {
                    "Terlalu banyak percobaan salah. Tunggu 30 detik."
                }
                patternFeedback = PatternPadFeedback.ERROR
                patternResetNonce++
            }
        }
        if (onVerifyPattern != null) {
            onVerifyPattern(drawn, finish)
        } else {
            scope.launch {
                val valid = withContext(Dispatchers.Default) {
                    com.sarama.motor.data.LocalCryptoHelper.verifySecret(drawn, expectedPattern)
                }
                finish(valid)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Verifikasi keamanan $featureName",
                tint = if (isLockedOut) dangerTint else MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                when {
                    !hasAnyCredential -> "Proteksi $featureName"
                    verifyMethod == AppLockMethod.PATTERN -> "Verifikasi Pola Pemilik"
                    else -> "Verifikasi PIN Pemilik"
                }
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (hasAnyCredential) {
                    if (hasAppPin && hasAppPattern) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                        ) {
                            AppLockMethod.entries.forEach { method ->
                                val selected = verifyMethod == method
                                TextButton(
                                    onClick = {
                                        verifyMethod = method
                                        authError = null
                                        enteredPin = ""
                                        patternFeedback = PatternPadFeedback.NORMAL
                                        patternResetNonce++
                                    },
                                    enabled = !isVerifying,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = method.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (isLockedOut) {
                        Text(
                            text = "Terlalu banyak percobaan salah. Coba lagi dalam $lockoutRemainingSec detik.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = dangerTint,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (verifyMethod == AppLockMethod.PATTERN && hasAppPattern) {
                        Text(
                            text = "Gambar pola keamanan untuk membuka $featureName.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                        PatternLockPad(
                            onPatternCompleted = { drawn -> submitPatternAttempt(drawn) },
                            feedbackState = patternFeedback,
                            resetNonce = patternResetNonce,
                            enabled = !isLockedOut && !isVerifying,
                            modifier = Modifier
                                .size(210.dp)
                                .alpha(if (isLockedOut) 0.45f else 1f),
                            testTagName = "gate_pattern_pad"
                        )
                    } else {
                        Text(
                            text = "Masukkan PIN aplikasi 4 digit untuk membuka setelan $featureName.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = enteredPin,
                            onValueChange = { raw ->
                                if (isLockedOut || isVerifying) return@OutlinedTextField
                                val digits = raw.filter { it.isDigit() }.take(4)
                                enteredPin = digits
                                authError = null
                                if (digits.length == 4) {
                                    submitPinAttempt(digits)
                                }
                            },
                            enabled = !isLockedOut && !isVerifying,
                            label = { Text("PIN 4 Digit") },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(
                                    onClick = { showPin = !showPin },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("btn_rf_gate_toggle_pin")
                                ) {
                                    Icon(
                                        imageVector = if (showPin) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showPin) "Sembunyikan PIN" else "Tampilkan PIN"
                                    )
                                }
                            },
                            visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            isError = authError != null || isLockedOut,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_rf_pairing_pin")
                        )
                    }
                    if (!isLockedOut && !authError.isNullOrBlank()) {
                        Text(
                            text = authError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = dangerTint,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Text(
                        text = "Perangkat ini belum mengaktifkan kunci biometrik, PIN, maupun pola aplikasi. Demi keamanan maksimal, buat kunci aplikasi terlebih dahulu di menu Keamanan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenPinSettings()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("btn_rf_gate_setup_pin")
                    ) {
                        Text("Atur Kunci Aplikasi Sekarang")
                    }
                }
            }
        },
        confirmButton = {
            when {
                hasAnyCredential && verifyMethod == AppLockMethod.PIN && hasAppPin -> {
                    Button(
                        onClick = { submitPinAttempt(enteredPin) },
                        enabled = enteredPin.length == 4 && !isLockedOut && !isVerifying,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_rf_gate_verify_pin")
                    ) {
                        Text(if (isVerifying) "Memeriksa..." else actionButtonLabel)
                    }
                }
                !hasAnyCredential -> {
                    Button(
                        onClick = onVerified,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_rf_gate_continue")
                    ) {
                        Text("Lanjut Buka")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Batal")
            }
        }
    )
}

@Composable
internal fun RfRemotePairingDialog(
    isModuleConnected: Boolean,
    lockModeAman: Boolean,
    ignitionOn: Boolean,
    activeIp: String,
    rfState: RfPairingUiState,
    onRefreshState: (Boolean) -> Unit,
    onStartLearnSlot: (Int) -> Unit,
    onCancelLearn: () -> Unit,
    onClearAllCodes: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = isCockpitDarkTheme()
    val onlineTint = if (isDark) StatusOnline else StatusOnlineLight
    val dangerTint = if (isDark) StatusDanger else StatusDangerLight
    val warningTint = if (isDark) StatusWarning else StatusWarningLight
    val infoTint = if (isDark) StatusInfo else StatusInfoLight

    var confirmClearAll by remember { mutableStateOf(false) }
    val snap = rfState.snapshot
    val effectiveModeAman = lockModeAman || snap.modeAman
    val effectiveKontakOn = ignitionOn || snap.kontakOn
    val canModifyRf = isModuleConnected && !effectiveModeAman && !effectiveKontakOn

    LaunchedEffect(isModuleConnected) {
        if (!isModuleConnected) return@LaunchedEffect
        onRefreshState(false)
        while (true) {
            delay(850L)
            onRefreshState(true)
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (snap.learningSlot in 1..4) {
                onCancelLearn()
            }
            onDismiss()
        },
        icon = {
            Icon(
                imageVector = Icons.Filled.SettingsRemote,
                contentDescription = "Daftarkan Remote Fisik",
                tint = if (snap.learningSlot in 1..4) warningTint else MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Daftarkan 4 Tombol Remote") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Daftarkan 4 tombol remote fisik langsung ke perangkat motor. Pendaftaran otomatis berhenti dalam 15 detik demi keamanan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (snap.learningSlot in 1..4) {
                        warningTint.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val slotTitle = when (snap.learningSlot) {
                            1 -> "1. Kunci (Mode Aman)"
                            2 -> "2. Buka (Mode Normal)"
                            3 -> "3. Cari Motor"
                            4 -> "4. Hidup / Matikan Mesin"
                            else -> null
                        }
                        if (slotTitle != null) {
                            val secLeft = snap.learnRemainingSec.coerceIn(0, 15)
                            Text(
                                text = "MENUNGGU (${if (secLeft > 0) "$secLeft dtk" else "..."}): Tekan tombol \"$slotTitle\" pada remote fisik sekarang...",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = warningTint
                            )
                            LinearProgressIndicator(
                                progress = { (secLeft / 15f).coerceIn(0f, 1f) },
                                color = warningTint,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                text = if (isModuleConnected) "• Koneksi Perangkat: Terhubung" else "• Koneksi Perangkat: Terputus (aktifkan Hotspot HP dulu)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isModuleConnected) onlineTint else dangerTint
                            )
                            Text(
                                text = if (!effectiveModeAman) "• Status Keamanan: Mode Normal (Siap)" else "• Status Keamanan: Mode Aman aktif (Buka ke Mode Normal dulu)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (!effectiveModeAman) onlineTint else dangerTint
                            )
                            Text(
                                text = if (!effectiveKontakOn) "• Kontak Motor: Mati (Siap)" else "• Kontak Motor: Menyala (Matikan mesin/kontak dulu)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (!effectiveKontakOn) onlineTint else dangerTint
                            )
                            if (isModuleConnected) {
                                Text(
                                    text = if (snap.remoteOn) "• Remote Fisik: Aktif" else "• Remote Fisik: Nonaktif (aktifkan di Beranda)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (snap.remoteOn) onlineTint else warningTint
                                )
                            }
                        }
                    }
                }

                // 4 Slot Rows matching physical remote buttons 1..4
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RfLearnSlotRow(
                            slotNumber = 1,
                            title = "1. Kunci (Mode Aman)",
                            subtitle = "Tekan 1x = Kunci Mode Aman • Tahan 2–3 dtk = Hemat Aki",
                            isRecorded = snap.codeLockAman > 0L,
                            isLearningThis = snap.learningSlot == 1,
                            enabled = canModifyRf,
                            recordedTint = infoTint,
                            onLearnClick = { onStartLearnSlot(1) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        RfLearnSlotRow(
                            slotNumber = 2,
                            title = "2. Buka (Mode Normal)",
                            subtitle = "Tekan 1x = Mode Normal • Tahan 2–3 dtk = Aktifkan Koneksi HP",
                            isRecorded = snap.codeUnlockNormal > 0L,
                            isLearningThis = snap.learningSlot == 2,
                            enabled = canModifyRf,
                            recordedTint = infoTint,
                            onLearnClick = { onStartLearnSlot(2) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        RfLearnSlotRow(
                            slotNumber = 3,
                            title = "3. Cari Motor",
                            subtitle = "Bunyikan suara penanda untuk mencari posisi motor di parkiran",
                            isRecorded = snap.codeFinderBeep > 0L,
                            isLearningThis = snap.learningSlot == 3,
                            enabled = canModifyRf,
                            recordedTint = infoTint,
                            onLearnClick = { onStartLearnSlot(3) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        RfLearnSlotRow(
                            slotNumber = 4,
                            title = "4. Hidup / Matikan Mesin",
                            subtitle = "Tahan 2–3 dtk = Hidup/Mati • 3x cepat + 1x tahan = Ganti HP",
                            isRecorded = snap.codeStartStop > 0L,
                            isLearningThis = snap.learningSlot == 4,
                            enabled = canModifyRf,
                            recordedTint = infoTint,
                            onLearnClick = { onStartLearnSlot(4) }
                        )
                    }
                }

                if (snap.learningSlot in 1..4) {
                    OutlinedButton(
                        onClick = onCancelLearn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("btn_rf_cancel_learn")
                    ) {
                        Text("Batal Rekam")
                    }
                } else if (canModifyRf) {
                    if (!confirmClearAll) {
                        OutlinedButton(
                            onClick = { confirmClearAll = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("btn_rf_clear_prompt")
                        ) {
                            Text("Hapus Semua Kode Remote", color = MaterialTheme.colorScheme.error)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    confirmClearAll = false
                                    onClearAllCodes()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_rf_clear_confirm")
                            ) {
                                Text("Ya, Hapus Semua")
                            }
                            OutlinedButton(
                                onClick = { confirmClearAll = false },
                                modifier = Modifier
                                    .weight(0.8f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text("Batal")
                            }
                        }
                    }
                }

                if (!rfState.statusMessage.isNullOrBlank()) {
                    Text(
                        text = rfState.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = if (rfState.isError) dangerTint else onlineTint
                    )
                }

                Text(
                    text = "Data remote tersimpan permanen di perangkat motor meskipun aki dilepas.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (snap.learningSlot in 1..4) {
                        onCancelLearn()
                    }
                    onDismiss()
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_close_rf_dialog")
            ) {
                Text("Tutup")
            }
        }
    )
}

@Composable
private fun RfLearnSlotRow(
    slotNumber: Int,
    title: String,
    subtitle: String,
    isRecorded: Boolean,
    isLearningThis: Boolean,
    enabled: Boolean,
    recordedTint: Color,
    onLearnClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (isRecorded) "Status: Tersimpan (Terkunci)" else "Status: Belum direkam",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isRecorded) recordedTint else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        FilledTonalButton(
            onClick = onLearnClick,
            enabled = enabled && !isLearningThis,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("btn_rf_learn_slot_$slotNumber")
        ) {
            Text(
                text = if (isLearningThis) "Menunggu..." else "Rekam",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private data class StarterBrandPreset(
    val id: String,
    val label: String,
    val caption: String,
    val crankMs: Int,
    val pumpDelayMs: Int
)

private val StarterBrandPresets = listOf(
    StarterBrandPreset(
        id = "yamaha_smg",
        label = "Yamaha SMG",
        caption = "0,5 dtk • Pompa 3,5 dtk",
        crankMs = 500,
        pumpDelayMs = 3500
    ),
    StarterBrandPreset(
        id = "honda_acg",
        label = "Honda ACG",
        caption = "0,7 dtk • Pompa 2,5 dtk",
        crankMs = 700,
        pumpDelayMs = 2500
    ),
    StarterBrandPreset(
        id = "yamaha",
        label = "Injeksi Umum",
        caption = "1,0 dtk • Pompa 2,5 dtk",
        crankMs = 1000,
        pumpDelayMs = 2500
    ),
    StarterBrandPreset(
        id = "karbu",
        label = "Karburator",
        caption = "1,3 dtk • Tanpa Jeda",
        crankMs = 1300,
        pumpDelayMs = 0
    )
)

internal fun formatSecondsShort(ms: Int): String {
    val tenths = (ms / 100f).roundToInt()
    return "${tenths / 10},${tenths % 10} dtk"
}

@Composable
internal fun StarterCalibrationDialog(
    isModuleConnected: Boolean,
    initialCrankMs: Int,
    initialPumpDelayMs: Int,
    calibrationState: StarterCalibrationUiState,
    onSave: (crankMs: Int, pumpDelayMs: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isDark = isCockpitDarkTheme()
    val onlineTint = if (isDark) StatusOnline else StatusOnlineLight
    val dangerTint = if (isDark) StatusDanger else StatusDangerLight

    var crankMs by remember(initialCrankMs) {
        mutableIntStateOf(
            ((initialCrankMs.coerceIn(AppSettings.MIN_STARTER_CRANK_MS, AppSettings.MAX_STARTER_CRANK_MS) + 50) / 100) * 100
        )
    }
    var pumpDelayMs by remember(initialPumpDelayMs) {
        mutableIntStateOf(
            ((initialPumpDelayMs.coerceIn(AppSettings.MIN_FUEL_PUMP_DELAY_MS, AppSettings.MAX_FUEL_PUMP_DELAY_MS) + 250) / 500) * 500
        )
    }

    AlertDialog(
        onDismissRequest = {
            if (!calibrationState.isSaving) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !calibrationState.isSaving,
            dismissOnClickOutside = !calibrationState.isSaving
        ),
        icon = {
            Icon(
                imageVector = Icons.Filled.Tune,
                contentDescription = "Setelan Starter & Pompa Bensin",
                tint = if (calibrationState.savedSuccess) onlineTint else MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Setelan Starter & Pompa") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        width = 1.dp,
                        color = (if (isModuleConnected) onlineTint else dangerTint).copy(alpha = 0.30f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isModuleConnected) {
                            "• Motor Terhubung — siap menyimpan setelan ke perangkat"
                        } else {
                            "• Belum Terhubung — nyalakan Hotspot HP terlebih dahulu"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isModuleConnected) onlineTint else dangerTint,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }

                // Quick motor presets (modern 2x2 card grid)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pilih Cepat Sesuai Jenis Motor",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    StarterBrandPresets.chunked(2).forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPresets.forEach { preset ->
                                val isSelected = crankMs == preset.crankMs && pumpDelayMs == preset.pumpDelayMs
                                val cardShape = RoundedCornerShape(14.dp)
                                Surface(
                                    shape = cardShape,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.35f else 0.85f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                        }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(cardShape)
                                        .clickable(enabled = !calibrationState.isSaving) {
                                            HapticHelper.vibrateTick(context, strong = false)
                                            crankMs = preset.crankMs
                                            pumpDelayMs = preset.pumpDelayMs
                                        }
                                        .testTag("btn_preset_${preset.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = preset.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Terpilih",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = preset.caption,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Slider 1: Durasi Starter (0.4 - 2.5 dtk, step 0.1 dtk)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lama Tekan Starter",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = formatSecondsShort(crankMs),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Slider(
                        value = crankMs.toFloat(),
                        onValueChange = { raw ->
                            val snapped = ((raw / 100f).roundToInt() * 100)
                                .coerceIn(AppSettings.MIN_STARTER_CRANK_MS, AppSettings.MAX_STARTER_CRANK_MS)
                            if (snapped != crankMs) {
                                crankMs = snapped
                            }
                        },
                        valueRange = AppSettings.MIN_STARTER_CRANK_MS.toFloat()..AppSettings.MAX_STARTER_CRANK_MS.toFloat(),
                        steps = 20,
                        enabled = !calibrationState.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("slider_starter_crank_ms")
                    )
                    Text(
                        text = "Atur lama starter otomatis saat menghidupkan mesin lewat Aplikasi, Widget, atau Remote Fisik.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Slider 2: Jeda Pompa Bensin (0.0 - 4.0 dtk, step 0.5 dtk)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Jeda Pompa Bensin",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (pumpDelayMs == 0) "Langsung (Karburator)" else formatSecondsShort(pumpDelayMs),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Slider(
                        value = pumpDelayMs.toFloat(),
                        onValueChange = { raw ->
                            val snapped = ((raw / 500f).roundToInt() * 500)
                                .coerceIn(AppSettings.MIN_FUEL_PUMP_DELAY_MS, AppSettings.MAX_FUEL_PUMP_DELAY_MS)
                            if (snapped != pumpDelayMs) {
                                pumpDelayMs = snapped
                            }
                        },
                        valueRange = AppSettings.MIN_FUEL_PUMP_DELAY_MS.toFloat()..AppSettings.MAX_FUEL_PUMP_DELAY_MS.toFloat(),
                        steps = 7,
                        enabled = !calibrationState.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("slider_fuel_pump_delay_ms")
                    )
                    Text(
                        text = "Geser ke 0 detik untuk motor karburator agar langsung starter tanpa jeda.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (calibrationState.isSaving) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                if (!calibrationState.statusMessage.isNullOrBlank()) {
                    Text(
                        text = calibrationState.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = when {
                            calibrationState.isError -> dangerTint
                            calibrationState.savedSuccess -> onlineTint
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                }

                Text(
                    text = "Tombol starter di setang menyesuaikan otomatis dengan motor Anda. Setelan ini berlaku sama untuk Aplikasi, Widget, dan Remote Fisik.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    HapticHelper.vibrateTick(context, strong = true)
                    onSave(crankMs, pumpDelayMs)
                },
                enabled = isModuleConnected && !calibrationState.isSaving,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_save_starter_calibration")
            ) {
                Text(if (calibrationState.isSaving) "Menyimpan..." else "Simpan Setelan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !calibrationState.isSaving,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_close_starter_calibration")
            ) {
                Text("Tutup")
            }
        }
    )
}
