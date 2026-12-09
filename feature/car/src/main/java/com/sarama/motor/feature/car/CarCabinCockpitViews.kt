package com.sarama.motor.feature.car

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.core.designsystem.R
import com.sarama.motor.ui.theme.CarCockpitTheme
import com.sarama.motor.ui.theme.ChakraPetchFamily
import com.sarama.motor.ui.theme.StatusDanger
import com.sarama.motor.ui.theme.StatusInfo
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusWarning
import com.sarama.motor.ui.theme.WifiMotorTheme

/**
 * Isolated OEM Car Cabin Cockpit Panel (ACC / Kontak ON / Starter + Central Lock + AUX1/AUX2).
 * Strictly separated from :feature:motor.
 */
@Composable
fun CarCabinControlStrip(
    state: CarCockpitState,
    callbacks: CarCockpitCallbacks,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Primary 3-Stage OEM Car Ignition Row: ACC | Kontak ON | Starter/Matikan
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CarStageTile(
                title = "ACC",
                subtitle = if (state.acOn) "Nyala" else "Mati",
                iconRes = R.drawable.ic_car_climate,
                accent = StatusWarning,
                isActive = state.acOn,
                onClick = callbacks.onToggleAcc,
                modifier = Modifier.weight(1f)
            )
            CarStageTile(
                title = "Kontak ON",
                subtitle = if (state.ignitionOn) "Nyala" else "Mati",
                iconRes = R.drawable.ic_motor_ignition,
                accent = StatusInfo,
                isActive = state.ignitionOn,
                onClick = callbacks.onToggleKontakOn,
                modifier = Modifier.weight(1f)
            )
            CarStageTile(
                title = if (state.engineStartedInCycle) "Matikan" else "Starter",
                subtitle = when {
                    state.engineStartedInCycle -> "Mesin Hidup"
                    state.ignitionOn -> "Siap"
                    else -> "Mati"
                },
                iconRes = if (state.engineStartedInCycle) R.drawable.ic_hud_power_off else R.drawable.ic_car_start,
                accent = if (state.engineStartedInCycle) StatusDanger else scheme.primary,
                isActive = state.engineStartedInCycle,
                onClick = if (state.engineStartedInCycle) callbacks.onStopEngine else callbacks.onStartEngine,
                modifier = Modifier.weight(1f)
            )
        }

        // Central Lock + Hazard + Sirine Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CarStageTile(
                title = "Kunci Pintu",
                subtitle = if (state.doorsLocked) "Terkunci" else "Terbuka",
                iconRes = R.drawable.ic_car_lock,
                accent = StatusOnline,
                isActive = state.doorsLocked,
                onClick = callbacks.onLockDoors,
                modifier = Modifier.weight(1f)
            )
            CarStageTile(
                title = "Buka Pintu",
                subtitle = if (!state.doorsLocked) "Terbuka" else "Kunci",
                iconRes = R.drawable.ic_car_unlock,
                accent = StatusInfo,
                isActive = !state.doorsLocked,
                onClick = callbacks.onUnlockDoors,
                modifier = Modifier.weight(1f)
            )
            CarStageTile(
                title = "Hazard",
                subtitle = if (state.hazardOn) "Aktif" else "Mati",
                iconRes = R.drawable.ic_car_hazard,
                accent = StatusWarning,
                isActive = state.hazardOn,
                onClick = callbacks.onToggleHazard,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CarStageTile(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accent: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (isActive) accent.copy(alpha = 0.16f) else scheme.surfaceContainerHigh,
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) accent.copy(alpha = 0.78f) else scheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = if (isActive) accent else scheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                fontFamily = ChakraPetchFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontSize = 9.5.sp,
                color = if (isActive) accent else scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(name = "Car Cabin - Dark (Executive Champagne)", showBackground = true)
@Composable
private fun CarCabinDarkPreview() {
    WifiMotorTheme(
        darkTheme = true,
        isCarMode = true,
        carTheme = CarCockpitTheme.EXECUTIVE_CHAMPAGNE
    ) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(12.dp)
        ) {
            CarCabinControlStrip(
                state = CarCockpitState(ignitionOn = true, acOn = true, doorsLocked = false),
                callbacks = noopCarCallbacks()
            )
        }
    }
}

@Preview(name = "Car Cabin - Light (Daylight Crystal)", showBackground = true)
@Composable
private fun CarCabinLightPreview() {
    WifiMotorTheme(
        darkTheme = false,
        isCarMode = true,
        carTheme = CarCockpitTheme.DAYLIGHT_CRYSTAL
    ) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(12.dp)
        ) {
            CarCabinControlStrip(
                state = CarCockpitState(ignitionOn = false, acOn = false, doorsLocked = true),
                callbacks = noopCarCallbacks()
            )
        }
    }
}

private fun noopCarCallbacks() = CarCockpitCallbacks(
    onLockDoors = {},
    onUnlockDoors = {},
    onToggleAcc = {},
    onToggleKontakOn = {},
    onKontakOff = {},
    onStartEngine = {},
    onStopEngine = {},
    onToggleHazard = {},
    onSirenOn = {},
    onToggleModeAman = {},
    onTriggerAux1 = {},
    onTriggerAux2 = {},
    onOpenAuxConfig = {},
    onOpenWarmUp = {},
    onToggleSilence = {},
    onToggleKeyless = {}
)
