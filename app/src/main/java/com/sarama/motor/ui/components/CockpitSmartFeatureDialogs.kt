package com.sarama.motor.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.ui.theme.JetBrainsMonoFamily
import java.util.Locale
import kotlin.math.max

/**
 * Menghitung sisa hari menuju jadwal servis / ganti oli berikutnya.
 * Return null bila pengguna belum pernah mencatat jadwal servis.
 */
fun computeServiceDaysRemaining(lastServiceMs: Long, intervalDays: Int): Int? {
    if (lastServiceMs <= 0L) return null
    val elapsedDays = ((System.currentTimeMillis() - lastServiceMs) / 86_400_000L).toInt()
    return intervalDays - elapsedDays
}

@Composable
fun ServiceReminderDialog(
    isCarMode: Boolean,
    lastServiceMs: Long,
    currentIntervalDays: Int,
    currentNote: String,
    onSave: (intervalDays: Int, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedDays by remember(currentIntervalDays) { mutableIntStateOf(currentIntervalDays) }
    var noteText by remember(currentNote) {
        mutableStateOf(
            currentNote.ifBlank {
                if (isCarMode) "Ganti Oli Mesin & Cek Aki" else "Ganti Oli Mesin & Gardan"
            }
        )
    }
    val remaining = computeServiceDaysRemaining(lastServiceMs, selectedDays)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Perawatan Berkala",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val statusText = when {
                    remaining == null -> "Belum ada catatan servis. Tekan Simpan untuk mulai menghitung jadwal ganti oli."
                    remaining < 0 -> "Terlambat ${-remaining} hari — segera jadwalkan servis!"
                    remaining == 0 -> "Jadwal servis jatuh hari ini."
                    else -> "Jadwal servis berikutnya dalam $remaining hari."
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (remaining != null && remaining <= 3) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )

                Text(
                    text = "Interval Servis",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(30, 60, 90).forEach { days ->
                        val active = selectedDays == days
                        val shape = RoundedCornerShape(10.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(shape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = shape
                                )
                                .clickable { selectedDays = days }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$days Hari",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 60) noteText = it },
                    label = { Text("Catatan Servis") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(selectedDays, noteText)
                    onDismiss()
                }
            ) {
                Text("Catat Servis Hari Ini")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
fun BatteryHealthHistoryDialog(
    liveVolts: Float?,
    crankMinVolts: Float?,
    historyCsv: String,
    onDismiss: () -> Unit
) {
    val samples = remember(historyCsv, liveVolts) {
        val parsed = historyCsv.split(',').mapNotNull { it.trim().toFloatOrNull() }.toMutableList()
        if (liveVolts != null && liveVolts > 5f && parsed.isEmpty()) {
            parsed.add(liveVolts)
        }
        parsed.takeLast(12)
    }

    val healthLabel = when {
        liveVolts == null -> "Menunggu pembacaan modul..."
        liveVolts >= 14.8f -> "Pengisian Terlalu Tinggi (Cek Kiprok/Alternator)"
        liveVolts >= 12.3f -> "Aki Sehat & Normal"
        liveVolts >= 11.7f -> "Aki Mulai Menurun — Segera Cas"
        else -> "Aki Lemah / Tekor — Segera Periksa!"
    }
    val healthColor = when {
        liveVolts == null -> MaterialTheme.colorScheme.onSurfaceVariant
        liveVolts >= 14.8f || liveVolts < 11.7f -> Color(0xFFEF4444)
        liveVolts < 12.3f -> Color(0xFFF59E0B)
        else -> Color(0xFF10B981)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Riwayat Kesehatan Aki",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Tegangan Saat Ini",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = liveVolts?.let { String.format(Locale.US, "%.2f V", it) } ?: "--.- V",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = healthColor
                        )
                    }
                    if (crankMinVolts != null && crankMinVolts > 4f) {
                        val dropColor = when {
                            crankMinVolts < 9.4f -> Color(0xFFEF4444)
                            crankMinVolts < 10.2f -> Color(0xFFF59E0B)
                            else -> Color(0xFF10B981)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Drop Saat Stater",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(Locale.US, "%.2f V", crankMinVolts),
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = dropColor
                            )
                        }
                    }
                }

                Text(
                    text = healthLabel,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = healthColor
                )

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Tren ${samples.size} Pembacaan Terakhir",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (samples.isEmpty()) {
                    Text(
                        text = "Riwayat tegangan aki akan tercatat otomatis saat modul tersambung.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val barBg = MaterialTheme.colorScheme.surfaceContainerHigh
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(86.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(barBg)
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxWidth().height(66.dp)) {
                            val count = max(samples.size, 1)
                            val gap = 6.dp.toPx()
                            val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(6.dp.toPx())
                            samples.forEachIndexed { idx, v ->
                                val norm = ((v - 10.0f) / 4.8f).coerceIn(0.12f, 1.0f)
                                val barH = size.height * norm
                                val barColor = when {
                                    v >= 14.8f || v < 11.7f -> Color(0xFFEF4444)
                                    v < 12.3f -> Color(0xFFF59E0B)
                                    else -> Color(0xFF10B981)
                                }
                                drawRoundRect(
                                    color = barColor,
                                    topLeft = Offset(idx * (barWidth + gap), size.height - barH),
                                    size = Size(barWidth, barH),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Min: ${String.format(Locale.US, "%.1fV", samples.min())}",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Maks: ${String.format(Locale.US, "%.1fV", samples.max())}",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}
