package com.sarama.motor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusOnlineLight
import com.sarama.motor.ui.theme.isCockpitDarkTheme

@Composable
fun SmartVoiceAssistantBanner(
    smartVoiceEnabled: Boolean,
    volumeVoiceShortcutEnabled: Boolean = true,
    onLaunchMic: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showGuideDialog by remember { mutableStateOf(false) }
    val isDark = isCockpitDarkTheme()
    val onlineTint = if (isDark) StatusOnline else StatusOnlineLight
    val voiceAccent = if (smartVoiceEnabled) {
        onlineTint
    } else {
        MaterialTheme.colorScheme.primary
    }
    val stripShape = RoundedCornerShape(20.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(stripShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("card_smart_voice_strip"),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                FilledTonalIconButton(
                    onClick = onLaunchMic,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (smartVoiceEnabled) {
                            voiceAccent.copy(alpha = 0.18f)
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        contentColor = if (smartVoiceEnabled) {
                            voiceAccent
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_voice_command")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Ucapkan Perintah Suara",
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (smartVoiceEnabled) "Asisten Suara" else "Perintah Suara",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            volumeVoiceShortcutEnabled && smartVoiceEnabled ->
                                "Ketuk ikon mic atau tekan Volume 2x cepat"
                            volumeVoiceShortcutEnabled ->
                                "Tekan Volume 2x cepat • mode frasa baku"
                            smartVoiceEnabled ->
                                "Tanpa internet • paham kalimat santai"
                            else -> "Mode frasa baku aktif"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FilledTonalIconButton(
                    onClick = { showGuideDialog = true },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_open_voice_guide")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = "Daftar Perintah Suara",
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }

    if (showGuideDialog) {
        VoiceCommandGuideDialog(
            isCarMode = false,
            hasSeatActuator = true,
            onDismiss = { showGuideDialog = false }
        )
    }
}

@Composable
internal fun VoiceCommandGuideDialog(
    isCarMode: Boolean = false,
    hasSeatActuator: Boolean = true,
    onDismiss: () -> Unit
) {
    val sections = remember(isCarMode, hasSeatActuator) {
        if (isCarMode) {
            listOf(
                "Mesin, Kontak, Pintu & AC" to listOf(
                    "\"Hidupkan mobil\" / \"Matikan mobil\"",
                    "\"Hidupkan kontak\" / \"Matikan kontak\"",
                    "\"Kunci pintu\" / \"Buka pintu\"",
                    "\"Hidupkan AC\" / \"Matikan AC\"",
                    "\"Cek status\""
                ),
                "Keamanan & Fitur Mobil" to listOf(
                    "\"Hidupkan mode aman\" / \"Matikan mode aman\"",
                    "\"Nyalakan hazard\" / \"Matikan hazard\"",
                    "\"Nyalakan sirine\" / \"Matikan sirine\"",
                    "\"Hidupkan mode senyap\" / \"Matikan mode senyap\"",
                    "\"Hidupkan proximity\" / \"Matikan proximity\""
                ),
                "Aplikasi & Koneksi" to listOf(
                    "\"Hidupkan tombol melayang\" / \"Matikan melayang\"",
                    "\"Hidupkan layar tetap nyala\" / \"Matikan layar tetap\"",
                    "\"Mode gelap\" / \"Mode terang\"",
                    "\"Sambungkan ulang\" / \"Cari perangkat\" / \"Simpan lokasi parkir\""
                )
            )
        } else {
            val engineItems = buildList {
                add("\"Hidupkan motor\" / \"Matikan motor\"")
                add("\"Hidupkan kontak\" / \"Matikan kontak\"")
                add("\"Panaskan mesin 5 menit\" / \"Matikan pemanasan\"")
                if (hasSeatActuator) {
                    add("\"Buka jok\" / \"Cek status\"")
                } else {
                    add("\"Cek status\"")
                }
            }
            listOf(
                "Mesin, Kontak & Pemanasan" to engineItems,
                "Keamanan & Fitur Motor" to listOf(
                    "\"Hidupkan mode aman\" / \"Matikan mode aman\"",
                    "\"Hidupkan mode senyap\" / \"Matikan mode senyap\"",
                    "\"Hidupkan auto start\" / \"Matikan auto start\"",
                    "\"Hidupkan remote\" / \"Matikan remote\"",
                    "\"Hidupkan sensor getar\" / \"Matikan sensor getar\"",
                    "\"Cari motor\" / \"Bunyikan motor\"",
                    "\"Tambah jarak\" / \"Kurangi jarak\" / \"Mode hemat\""
                ),
                "Aplikasi & Koneksi" to listOf(
                    "\"Hidupkan tombol melayang\" / \"Matikan melayang\"",
                    "\"Hidupkan layar tetap nyala\" / \"Matikan layar tetap\"",
                    "\"Mode gelap\" / \"Mode terang\"",
                    "\"Sambungkan ulang\" / \"Cari perangkat\" / \"Simpan lokasi parkir\""
                )
            )
        }
    }

    val isDark = isCockpitDarkTheme()
    val guideAccent = if (isDark) StatusOnline else StatusOnlineLight

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                contentDescription = "Panduan Perintah Suara",
                tint = guideAccent
            )
        },
        title = {
            Text(
                text = if (isCarMode) "Perintah Suara Mobil" else "Perintah Suara Motor",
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
                Text(
                    text = "Ketuk ikon mikrofon atau tekan cepat tombol Volume 2x saat aplikasi terbuka. Mendukung perintah berantai dengan kata \"lalu\" atau \"dan\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                sections.forEach { (header, items) ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = header,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        items.forEach { line ->
                            Text(
                                text = "• $line",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_close_voice_guide")
            ) {
                Text("Mengerti")
            }
        }
    )
}
