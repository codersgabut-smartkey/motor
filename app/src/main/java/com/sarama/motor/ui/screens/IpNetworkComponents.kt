package com.sarama.motor.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.sarama.motor.network.DiscoveredHost
import com.sarama.motor.ui.theme.JetBrainsMonoFamily
import com.sarama.motor.ui.theme.StatusDanger
import com.sarama.motor.ui.theme.StatusDangerLight
import com.sarama.motor.ui.theme.StatusInfo
import com.sarama.motor.ui.theme.StatusInfoLight
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusOnlineLight
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import com.sarama.motor.viewmodel.HotspotProvisionUiState

@Composable
internal fun DiscoveredHostRow(
    host: DiscoveredHost,
    isSelected: Boolean,
    isCarMode: Boolean = false,
    onCopyIp: () -> Unit,
    onUseHost: () -> Unit
) {
    val isDark = isCockpitDarkTheme()
    val vehicleLabel = if (isCarMode) "Perangkat Mobil" else "Perangkat Motor"
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = when {
            isSelected -> MaterialTheme.colorScheme.primaryContainer
            isDark -> MaterialTheme.colorScheme.surfaceContainer
            else -> MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.34f else 0.52f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = vehicleLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (host.isLastConnected) "Terakhir terhubung • Siap digunakan" else "Siap digunakan",
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        host.isLastConnected -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            IconButton(
                onClick = onCopyIp,
                modifier = Modifier.testTag("btn_copy_host_${host.ip}")
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Salin alamat perangkat",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            FilledTonalButton(
                onClick = onUseHost,
                modifier = Modifier.testTag("btn_use_host_${host.ip}")
            ) {
                if (isSelected) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Aktif")
                } else {
                    Text("Pakai")
                }
            }
        }
    }
}

@Composable
internal fun RadarPulseBadge(
    isScanning: Boolean,
    accent: Color
) {
    val isDark = isCockpitDarkTheme()
    val radarSecondary = if (isDark) StatusInfo else StatusInfoLight
    val sweepState: State<Float>?
    val pulseState: State<Float>?
    val colorState: State<Color>?
    if (isScanning) {
        val transition = rememberInfiniteTransition(label = "radar_scan")
        sweepState = transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "radar_sweep"
        )
        pulseState = transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "radar_pulse"
        )
        colorState = transition.animateColor(
            initialValue = accent,
            targetValue = radarSecondary,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "radar_color_shift"
        )
    } else {
        sweepState = null
        pulseState = null
        colorState = null
    }

    Box(
        modifier = Modifier
            .size(44.dp)
            .drawBehind {
                val activeColor = colorState?.value ?: accent
                drawRoundRect(
                    color = activeColor.copy(alpha = if (isScanning) 0.20f else 0.14f),
                    cornerRadius = CornerRadius(14.dp.toPx())
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(36.dp)) {
            val activeColor = colorState?.value ?: accent
            val radius = size.minDimension / 2f
            drawCircle(
                color = activeColor.copy(alpha = 0.24f),
                radius = radius * 0.92f,
                style = Stroke(width = 1.2.dp.toPx())
            )
            if (isScanning) {
                val pulseFraction = pulseState?.value ?: 0.35f
                val sweepAngle = sweepState?.value ?: 0f
                drawCircle(
                    color = activeColor.copy(alpha = (1f - pulseFraction) * 0.70f),
                    radius = radius * pulseFraction,
                    style = Stroke(width = 1.8.dp.toPx())
                )
                drawArc(
                    color = activeColor,
                    startAngle = sweepAngle,
                    sweepAngle = 95f,
                    useCenter = false,
                    topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                    size = Size(size.width - 4.dp.toPx(), size.height - 4.dp.toPx()),
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        RadarCenterIcon(
            colorState = colorState,
            fallbackColor = accent
        )
    }
}

@Composable
private fun RadarCenterIcon(
    colorState: State<Color>?,
    fallbackColor: Color
) {
    Icon(
        imageVector = Icons.Filled.Radar,
        contentDescription = "Pemindai jaringan otomatis",
        tint = colorState?.value ?: fallbackColor,
        modifier = Modifier.size(20.dp)
    )
}

@Composable
internal fun WifiProvisioningEntryCard(
    isModuleConnected: Boolean,
    isCarMode: Boolean = false,
    onOpenProvisionDialog: () -> Unit
) {
    val isDark = isCockpitDarkTheme()
    val vehicleLower = if (isCarMode) "mobil" else "motor"
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = if (isDark) 1.dp else 0.dp,
        shadowElevation = if (isDark) 0.dp else 1.5.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.34f else 0.52f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_wifi_provisioning_entry")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Router,
                        contentDescription = "Pasangkan Perangkat Baru",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pasangkan Perangkat Baru / Ganti HP",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isModuleConnected) {
                            "Perangkat sudah terhubung. Untuk ganti HP atau Hotspot, atur ulang koneksi lewat Tombol 4 Remote Fisik (3x cepat + tahan tombol ke-4)."
                        } else {
                            "Untuk unit baru atau ganti HP: hubungkan perangkat $vehicleLower ke nama dan sandi Hotspot HP Anda."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            FilledTonalButton(
                onClick = onOpenProvisionDialog,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_open_wifi_provisioning")
            ) {
                Icon(Icons.Filled.WifiTethering, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pasangkan Perangkat / Ganti HP")
            }
        }
    }
}

@Composable
internal fun WifiProvisioningDialog(
    initialSerial: String,
    provisionState: HotspotProvisionUiState,
    isCarMode: Boolean = false,
    onDismiss: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenHotspotSettings: () -> Unit,
    onDetectSetupAp: () -> Unit,
    onSubmitProvision: (serial: String, ssid: String, password: String) -> Unit
) {
    val isDark = isCockpitDarkTheme()
    val vehicleLabel = if (isCarMode) "Mobil" else "Motor"
    val vehicleLower = if (isCarMode) "mobil" else "motor"
    val okTint = if (isDark) StatusOnline else StatusOnlineLight
    val errTint = if (isDark) StatusDanger else StatusDangerLight

    var serialInput by remember(initialSerial) { mutableStateOf(initialSerial) }
    var ssidInput by remember { mutableStateOf("") }
    var passInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val detectedFullSerial = provisionState.detectedApInfo?.deviceSerial.orEmpty().trim()
    LaunchedEffect(detectedFullSerial) {
        if (detectedFullSerial.length >= 6) {
            serialInput = detectedFullSerial
        }
    }

    val busy = provisionState.isCheckingSetupAp || provisionState.isSubmitting

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = {
            Text(
                text = "Pasangkan Perangkat $vehicleLabel",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (provisionState.completedProvision) {
                    Surface(
                        color = okTint.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = okTint, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Hotspot Berhasil Disimpan!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = okTint
                                )
                            }
                            Text(
                                text = provisionState.statusMessage
                                    ?: "Nyalakan Hotspot HP Anda sekarang, lalu ketuk Cari & Sambungkan $vehicleLabel untuk mulai mengendalikan $vehicleLower.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FilledTonalButton(
                                onClick = onOpenHotspotSettings,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_provision_open_hotspot")
                            ) {
                                Text("Nyalakan Hotspot HP")
                            }
                        }
                    }
                } else {
                    Text(
                        text = "1. Sambungkan WiFi HP ke \"SmartKey_Setup_XXXX\" menggunakan sandi yang tertera pada stiker perangkat, lalu ketuk Cek Perangkat agar Kode Perangkat terisi otomatis. Mode Pengaturan Awal otomatis menutup jika tidak digunakan selama 10 menit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenWifiSettings,
                            enabled = !busy,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("btn_provision_open_wifi")
                        ) {
                            Text("Buka WiFi HP", style = MaterialTheme.typography.labelMedium)
                        }
                        FilledTonalButton(
                            onClick = onDetectSetupAp,
                            enabled = !busy,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .minimumInteractiveComponentSize()
                                .testTag("btn_detect_setup_ap")
                        ) {
                            if (provisionState.isCheckingSetupAp) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text("Cek Perangkat", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    provisionState.statusMessage?.let { msg ->
                        val tint = if (provisionState.isError) errTint else okTint
                        Surface(
                            color = tint.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("text_provision_status")
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelMedium,
                                color = tint,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Text(
                        text = "2. Kode Perangkat terisi otomatis setelah dicek (Anda bisa menggantinya sesuai keinginan), lalu isi Hotspot HP Anda:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = serialInput,
                        onValueChange = { raw ->
                            serialInput = raw.filter { it.isLetterOrDigit() }.take(20)
                        },
                        label = { Text("Kode Perangkat (Otomatis / Bisa Diubah)") },
                        placeholder = {
                            val hint = provisionState.detectedApInfo?.serialHint.orEmpty()
                            Text(if (hint.isNotBlank()) "Petunjuk: $hint" else "Ketuk Cek Perangkat atau isi 6-20 karakter")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_provision_serial")
                    )

                    OutlinedTextField(
                        value = ssidInput,
                        onValueChange = { ssidInput = it.take(32) },
                        label = { Text("Nama Hotspot HP") },
                        placeholder = { Text("Contoh: Hotspot_Saya") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_provision_ssid")
                    )

                    OutlinedTextField(
                        value = passInput,
                        onValueChange = { passInput = it.take(63) },
                        label = { Text("Sandi Hotspot HP") },
                        placeholder = { Text("Min. 8 karakter (kosongkan jika tanpa sandi)") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(
                                onClick = { showPassword = !showPassword },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showPassword) "Sembunyikan sandi" else "Lihat sandi"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_provision_pass")
                    )

                    Button(
                        onClick = { onSubmitProvision(serialInput, ssidInput, passInput) },
                        enabled = !busy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_submit_wifi_provision")
                    ) {
                        if (provisionState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Menyimpan ke Perangkat...")
                        } else {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Simpan ke Perangkat Motor")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Text(
                        text = "Cara Atur Ulang Koneksi (Ganti HP / Hotspot)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Atur ulang koneksi dilakukan lewat Tombol 4 Remote Fisik: pastikan motor di Mode Normal dan kontak mati, lalu tekan Tombol 4 sebanyak 3x cepat (tanpa bunyi) + tekan dan tahan tombol ke-4 (±2,5 detik) hingga terdengar 4x bunyi pendek. Setelah itu jaringan \"SmartKey_Setup_XXXX\" akan aktif kembali.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !busy,
                modifier = Modifier.testTag("btn_close_wifi_provision_dialog")
            ) {
                Text(if (provisionState.completedProvision) "Selesai" else "Tutup")
            }
        }
    )
}

@Composable
internal fun AdvancedManualConnectionCard(
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    ipInput: String,
    onIpChange: (String) -> Unit,
    portInput: String,
    onPortChange: (String) -> Unit,
    subnetInput: String,
    onSubnetChange: (String) -> Unit,
    isScanning: Boolean,
    onSaveManualConfig: () -> Unit,
    onStartCustomScan: () -> Unit
) {
    val isDark = isCockpitDarkTheme()
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = if (isDark) 1.dp else 0.dp,
        shadowElevation = if (isDark) 0.dp else 1.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.34f else 0.52f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_advanced_manual_connection")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggleExpanded)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("btn_toggle_advanced_manual"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "Opsi Lanjutan Koneksi",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Opsi Lanjutan (Manual)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (expanded) {
                            "Cadangan pengaturan alamat & pencarian khusus"
                        } else {
                            "Tidak perlu diubah • hanya untuk kebutuhan darurat atau teknisi"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Tutup Opsi Lanjutan" else "Buka Opsi Lanjutan",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    Text(
                        text = "Atur Alamat Koneksi Manual",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = ipInput,
                            onValueChange = onIpChange,
                            label = { Text("Alamat Koneksi") },
                            placeholder = { Text("192.168.43.100") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.45f)
                                .testTag("input_manual_ip")
                        )
                        OutlinedTextField(
                            value = portInput,
                            onValueChange = { raw -> onPortChange(raw.filter { it.isDigit() }.take(5)) },
                            label = { Text("Jalur") },
                            placeholder = { Text("80") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.65f)
                                .testTag("input_manual_port")
                        )
                    }
                    OutlinedButton(
                        onClick = onSaveManualConfig,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_save_manual_ip")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simpan Alamat Manual")
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    Text(
                        text = "Pencarian di Jaringan Tertentu",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = subnetInput,
                        onValueChange = onSubnetChange,
                        label = { Text("Kode Jaringan") },
                        placeholder = { Text("192.168.43") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_subnet_prefix")
                    )
                    FilledTonalButton(
                        onClick = onStartCustomScan,
                        enabled = !isScanning,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_start_scan")
                    ) {
                        Icon(Icons.Filled.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cari di Jaringan Ini")
                    }
                }
            }
        }
    }
}
