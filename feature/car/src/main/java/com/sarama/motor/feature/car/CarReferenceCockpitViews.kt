package com.sarama.motor.feature.car

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sarama.motor.ui.theme.CarCockpitTheme

/**
 * Clean-slate minimal Material 3 Car cockpit (semua 6 tampilan tema Mobil dihapus total,
 * siap dibangun ulang dari nol). Seluruh tombol tetap terhubung ke fungsi nyata modul Mobil V4.3 X3.
 */
@Composable
fun CarReferenceCockpitSection(
    carTheme: CarCockpitTheme,
    state: CarCockpitState,
    palette: CarCockpitPalette,
    callbacks: CarCockpitCallbacks
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 3 Tahap Kelistrikan OEM Mobil: ACC | Kontak ON | Starter/Matikan
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.acOn) {
                Button(onClick = callbacks.onToggleAcc, modifier = Modifier.weight(1f)) {
                    Text("ACC", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            } else {
                OutlinedButton(onClick = callbacks.onToggleAcc, modifier = Modifier.weight(1f)) {
                    Text("ACC", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            if (state.ignitionOn) {
                Button(onClick = callbacks.onToggleKontakOn, modifier = Modifier.weight(1f)) {
                    Text("Kontak ON", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            } else {
                OutlinedButton(onClick = callbacks.onToggleKontakOn, modifier = Modifier.weight(1f)) {
                    Text("Kontak ON", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Button(
                onClick = if (state.engineStartedInCycle) callbacks.onStopEngine else callbacks.onStartEngine,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (state.engineStartedInCycle) "Matikan" else "Starter",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Kunci Pintu & Buka Pintu
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(onClick = callbacks.onLockDoors, modifier = Modifier.weight(1f)) {
                Text("Kunci Pintu", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            FilledTonalButton(onClick = callbacks.onUnlockDoors, modifier = Modifier.weight(1f)) {
                Text("Buka Pintu", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        // Hazard, Sirine, Mode Aman
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = callbacks.onToggleHazard, modifier = Modifier.weight(1f)) {
                Text("Hazard", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(onClick = callbacks.onSirenOn, modifier = Modifier.weight(1f)) {
                Text("Sirine", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(onClick = callbacks.onToggleModeAman, modifier = Modifier.weight(1f)) {
                Text(
                    text = if (state.lockModeAman) "Aman ON" else "Normal",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // AUX 1, AUX 2, Atur AUX
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(onClick = callbacks.onTriggerAux1, modifier = Modifier.weight(1f)) {
                Text(state.aux1Config.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            FilledTonalButton(onClick = callbacks.onTriggerAux2, modifier = Modifier.weight(1f)) {
                Text(state.aux2Config.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(onClick = callbacks.onOpenAuxConfig, modifier = Modifier.weight(0.8f)) {
                Text("AUX", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        // Sensor Dekat
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sensor Dekat",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = state.keylessAutoStartOn,
                    onCheckedChange = { callbacks.onToggleKeyless() }
                )
            }
        }
    }
}
