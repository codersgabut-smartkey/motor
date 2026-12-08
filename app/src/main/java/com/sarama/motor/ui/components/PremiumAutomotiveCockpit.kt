package com.sarama.motor.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarama.motor.R
import com.sarama.motor.data.MotorAction
import com.sarama.motor.data.VehicleMode
import com.sarama.motor.ui.theme.CarCockpitTheme
import com.sarama.motor.ui.theme.ChakraPetchFamily
import com.sarama.motor.ui.theme.LocalCockpitDesignTokens
import com.sarama.motor.ui.theme.MotorCockpitTheme
import com.sarama.motor.viewmodel.WifiMotorUiState
import java.util.Locale

private enum class GlowingCockpitLayout {
    CLASSIC_3_RING,
    WING_CENTER_START,
    RADAR_HUD_RING,
    APEX_TRIANGLE_3_RING,
    NEON_PILL_CONSOLE,
    UTILITY_TOP_CONSOLE,
    RADIAL_ORBITAL_6_POD
}

private fun resolveCockpitLayout(
    isCarMode: Boolean,
    motorTheme: MotorCockpitTheme,
    carTheme: CarCockpitTheme
): GlowingCockpitLayout = if (!isCarMode) {
    when (motorTheme) {
        MotorCockpitTheme.MOTOSPORT_CYAN -> GlowingCockpitLayout.CLASSIC_3_RING
        MotorCockpitTheme.BIKORA_RACING_AMBER -> GlowingCockpitLayout.WING_CENTER_START
        MotorCockpitTheme.NMAX_TOURING_SLATE -> GlowingCockpitLayout.RADAR_HUD_RING
        MotorCockpitTheme.STEALTH_NIGHT_OPS -> GlowingCockpitLayout.APEX_TRIANGLE_3_RING
        MotorCockpitTheme.GLOVE_TACTILE_HIGH_VIS -> GlowingCockpitLayout.NEON_PILL_CONSOLE
        MotorCockpitTheme.RETRO_STREET_VOLT -> GlowingCockpitLayout.UTILITY_TOP_CONSOLE
    }
} else {
    when (carTheme) {
        CarCockpitTheme.EXECUTIVE_CHAMPAGNE -> GlowingCockpitLayout.RADIAL_ORBITAL_6_POD
        CarCockpitTheme.GT_GRAND_TOURER -> GlowingCockpitLayout.WING_CENTER_START
        CarCockpitTheme.NORDIC_CABIN_MIST -> GlowingCockpitLayout.CLASSIC_3_RING
        CarCockpitTheme.URBAN_EV_MINIMAL -> GlowingCockpitLayout.NEON_PILL_CONSOLE
        CarCockpitTheme.MIDNIGHT_LOUNGE -> GlowingCockpitLayout.UTILITY_TOP_CONSOLE
        CarCockpitTheme.DAYLIGHT_CRYSTAL -> GlowingCockpitLayout.APEX_TRIANGLE_3_RING
    }
}

/**
 * Multi-Vehicle 6-Theme Glowing Automotive Cockpit:
 * - 6 distinct Motor cockpit layouts & palettes (Motor lexicon)
 * - 6 distinct Car cabin layouts & palettes (Car lexicon)
 * - Auto Light / Dark Mode synced to Android system + manual Settings override
 */
@Composable
fun PremiumAutomotiveCockpit(
    uiState: WifiMotorUiState,
    onSelectVehicleMode: (VehicleMode) -> Unit,
    onCycleThemeStyle: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    onToggleIgnition: () -> Unit,
    onToggleAutoStart: () -> Unit,
    onToggleSilence: () -> Unit,
    onToggleVibrationSensor: () -> Unit,
    onOpenWarmUpSheet: () -> Unit,
    onOpenVehiclePicker: () -> Unit,
    onRefreshConnection: () -> Unit,
    onToggleGloveMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tokens = LocalCockpitDesignTokens.current
    val palette = rememberGlowingCockpitPalette()
    val layout = resolveCockpitLayout(
        isCarMode = uiState.isCarMode,
        motorTheme = tokens.motorTheme,
        carTheme = tokens.carTheme
    )

    val shellShape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = palette.themeAccent.copy(alpha = if (palette.isDark) 0.28f else 0.22f),
                shape = shellShape
            ),
        shape = shellShape,
        color = palette.shellBgTop,
        shadowElevation = if (palette.isDark) 10.dp else 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(palette.shellBgTop, palette.shellBgBottom)))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CockpitHeroStageCard(
                uiState = uiState,
                palette = palette,
                showRadarRing = false,
                onSelectVehicleMode = onSelectVehicleMode,
                onCycleThemeStyle = onCycleThemeStyle,
                onOpenVehiclePicker = onOpenVehiclePicker,
                onRefreshConnection = onRefreshConnection,
                onToggleGloveMode = onToggleGloveMode
            )

            AnimatedContent(
                targetState = Triple(layout, uiState.isCarMode, palette.isDark),
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                label = "glowing_cockpit_layout"
            ) { (activeLayout, isCar, _) ->
                if (activeLayout == GlowingCockpitLayout.RADIAL_ORBITAL_6_POD) {
                    CarRadialOrbitalSection(
                        uiState = uiState,
                        palette = palette,
                        onExecuteAction = onExecuteAction,
                        onOpenWarmUpSheet = onOpenWarmUpSheet,
                        onToggleAutoStart = onToggleAutoStart,
                        onToggleSilence = onToggleSilence,
                        onToggleVibrationSensor = onToggleVibrationSensor
                    )
                } else {
                    val primaryControls = buildPrimaryControls(
                        uiState = uiState,
                        isCar = isCar,
                        palette = palette,
                        onExecuteAction = onExecuteAction,
                        onToggleIgnition = onToggleIgnition
                    )
                    val secondaryPills = buildSecondaryPills(
                        uiState = uiState,
                        isCar = isCar,
                        palette = palette,
                        onExecuteAction = onExecuteAction
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        if (activeLayout == GlowingCockpitLayout.UTILITY_TOP_CONSOLE) {
                            CockpitPrimaryUtilityGrid(
                                uiState = uiState,
                                isCar = isCar,
                                palette = palette,
                                onOpenWarmUpSheet = onOpenWarmUpSheet,
                                onToggleAutoStart = onToggleAutoStart,
                                onToggleSilence = onToggleSilence,
                                onToggleVibrationSensor = onToggleVibrationSensor,
                                onExecuteAction = onExecuteAction
                            )
                        }

                        when (activeLayout) {
                            GlowingCockpitLayout.CLASSIC_3_RING,
                            GlowingCockpitLayout.UTILITY_TOP_CONSOLE -> {
                                FramedThreeRingRow(
                                    controls = primaryControls,
                                    palette = palette,
                                    framed = activeLayout == GlowingCockpitLayout.UTILITY_TOP_CONSOLE
                                )
                            }

                            GlowingCockpitLayout.WING_CENTER_START -> {
                                WingCenterHeroThreeRing(
                                    controls = primaryControls,
                                    palette = palette
                                )
                            }

                            GlowingCockpitLayout.RADAR_HUD_RING -> {
                                RadarCurvedThreeRing(
                                    controls = primaryControls,
                                    palette = palette
                                )
                            }

                            GlowingCockpitLayout.APEX_TRIANGLE_3_RING -> {
                                ApexTriangleThreeRing(
                                    controls = primaryControls,
                                    palette = palette
                                )
                            }

                            GlowingCockpitLayout.NEON_PILL_CONSOLE -> {
                                NeonPillPrimaryConsole(
                                    controls = primaryControls,
                                    palette = palette
                                )
                            }

                            GlowingCockpitLayout.RADIAL_ORBITAL_6_POD -> Unit
                        }

                        // Secondary 3 colored neon pills (Buka Jok/AC, Cari Motor/Mobil, Sirine/Panik)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            secondaryPills.forEach { pill ->
                                GlowingNeonPillButton(
                                    label = pill.label,
                                    iconRes = pill.iconRes,
                                    glowColor = pill.glowColor,
                                    palette = palette,
                                    isActive = pill.isActive,
                                    onClick = pill.onClick,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (activeLayout != GlowingCockpitLayout.UTILITY_TOP_CONSOLE) {
                            CockpitPrimaryUtilityGrid(
                                uiState = uiState,
                                isCar = isCar,
                                palette = palette,
                                onOpenWarmUpSheet = onOpenWarmUpSheet,
                                onToggleAutoStart = onToggleAutoStart,
                                onToggleSilence = onToggleSilence,
                                onToggleVibrationSensor = onToggleVibrationSensor,
                                onExecuteAction = onExecuteAction
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class PrimaryControlSpec(
    val label: String,
    val subtitle: String?,
    @DrawableRes val iconRes: Int,
    val glowColor: Color,
    val isActive: Boolean,
    val onClick: () -> Unit,
    val onLongClick: (() -> Unit)? = null
)

private data class SecondaryPillSpec(
    val label: String,
    @DrawableRes val iconRes: Int,
    val glowColor: Color,
    val isActive: Boolean,
    val onClick: () -> Unit
)

private fun buildPrimaryControls(
    uiState: WifiMotorUiState,
    isCar: Boolean,
    palette: GlowingCockpitPalette,
    onExecuteAction: (MotorAction) -> Unit,
    onToggleIgnition: () -> Unit
): Triple<PrimaryControlSpec, PrimaryControlSpec, PrimaryControlSpec> {
    val engineOn = uiState.ignitionOn || uiState.engineStartedInCycle
    return if (!isCar) {
        Triple(
            PrimaryControlSpec(
                label = "Mode Aman",
                subtitle = if (uiState.lockModeAman) "AKTIF" else null,
                iconRes = R.drawable.ic_motor_antitheft,
                glowColor = palette.neonGreen,
                isActive = uiState.lockModeAman,
                onClick = { onExecuteAction(MotorAction.MODE_AMAN) }
            ),
            PrimaryControlSpec(
                label = "Mode Normal",
                subtitle = if (!uiState.lockModeAman) "SIAP" else null,
                iconRes = R.drawable.ic_motor_ignition,
                glowColor = palette.neonCyan,
                isActive = !uiState.lockModeAman,
                onClick = { onExecuteAction(MotorAction.MODE_NORMAL) }
            ),
            PrimaryControlSpec(
                label = if (engineOn) "Matikan" else "Kontak / Stater",
                subtitle = if (engineOn) "MESIN ON" else "Tahan 2 dtk",
                iconRes = R.drawable.ic_motor_start,
                glowColor = palette.neonRed,
                isActive = engineOn,
                onClick = onToggleIgnition,
                onLongClick = { onExecuteAction(MotorAction.DIRECT_START) }
            )
        )
    } else {
        Triple(
            PrimaryControlSpec(
                label = "Kunci Pintu",
                subtitle = if (uiState.carDoorsLocked) "TERKUNCI" else null,
                iconRes = R.drawable.ic_car_lock,
                glowColor = palette.neonGreen,
                isActive = uiState.carDoorsLocked,
                onClick = { onExecuteAction(MotorAction.CAR_LOCK) }
            ),
            PrimaryControlSpec(
                label = "Buka Pintu",
                subtitle = if (!uiState.carDoorsLocked) "TERBUKA" else null,
                iconRes = R.drawable.ic_car_unlock,
                glowColor = palette.neonCyan,
                isActive = !uiState.carDoorsLocked,
                onClick = { onExecuteAction(MotorAction.CAR_UNLOCK) }
            ),
            PrimaryControlSpec(
                label = if (engineOn) "Stop Mesin" else "Start Mesin",
                subtitle = if (engineOn) "MESIN ON" else "Push Start",
                iconRes = R.drawable.ic_car_start,
                glowColor = palette.neonRed,
                isActive = engineOn,
                onClick = {
                    onExecuteAction(
                        if (engineOn) MotorAction.CAR_ENGINE_STOP else MotorAction.CAR_ENGINE_START
                    )
                }
            )
        )
    }
}

private fun buildSecondaryPills(
    uiState: WifiMotorUiState,
    isCar: Boolean,
    palette: GlowingCockpitPalette,
    onExecuteAction: (MotorAction) -> Unit
): List<SecondaryPillSpec> = if (!isCar) {
    val hasSeat = uiState.selectedMotor?.hasSeatActuator ?: true
    val engineOn = uiState.ignitionOn || uiState.engineStartedInCycle
    buildList {
        if (hasSeat) {
            add(
                SecondaryPillSpec(
                    label = "Buka Jok",
                    iconRes = R.drawable.ic_motor_seat_open,
                    glowColor = palette.neonAmber,
                    isActive = false,
                    onClick = { onExecuteAction(MotorAction.SEAT) }
                )
            )
        }
        add(
            SecondaryPillSpec(
                label = "Cari Motor",
                iconRes = R.drawable.ic_motor_radar,
                glowColor = palette.neonGold,
                isActive = false,
                onClick = { onExecuteAction(MotorAction.FIND_MOTOR) }
            )
        )
        add(
            SecondaryPillSpec(
                label = if (engineOn) "Matikan Mesin" else "Starter Cepat",
                iconRes = R.drawable.ic_motor_start,
                glowColor = palette.neonRed,
                isActive = engineOn,
                onClick = {
                    onExecuteAction(
                        if (engineOn) MotorAction.IGNITION_OFF else MotorAction.DIRECT_START
                    )
                }
            )
        )
    }
} else {
    listOf(
        SecondaryPillSpec(
            label = if (uiState.carAcOn) "AC & Audio ON" else "AC & Audio",
            iconRes = R.drawable.ic_car_climate,
            glowColor = palette.neonAmber,
            isActive = uiState.carAcOn,
            onClick = {
                onExecuteAction(if (uiState.carAcOn) MotorAction.CAR_AC_OFF else MotorAction.CAR_AC_ON)
            }
        ),
        SecondaryPillSpec(
            label = if (uiState.carHazardOn) "Hazard ON" else "Lampu Hazard",
            iconRes = R.drawable.ic_car_hazard,
            glowColor = palette.neonGold,
            isActive = uiState.carHazardOn,
            onClick = { onExecuteAction(MotorAction.CAR_HAZARD_TOGGLE) }
        ),
        SecondaryPillSpec(
            label = "Sirine / Cari",
            iconRes = R.drawable.ic_car_siren,
            glowColor = palette.neonRed,
            isActive = false,
            onClick = { onExecuteAction(MotorAction.CAR_SIRINE_ON) }
        )
    )
}

@Composable
private fun FramedThreeRingRow(
    controls: Triple<PrimaryControlSpec, PrimaryControlSpec, PrimaryControlSpec>,
    palette: GlowingCockpitPalette,
    framed: Boolean
) {
    val containerMod = if (framed) {
        val shape = RoundedCornerShape(18.dp)
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.cardBg.copy(alpha = if (palette.isDark) 0.72f else 0.95f))
            .border(1.dp, palette.themeAccent.copy(alpha = 0.38f), shape)
            .padding(vertical = 8.dp, horizontal = 4.dp)
    } else {
        Modifier.fillMaxWidth()
    }

    Row(
        modifier = containerMod,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(controls.first, controls.second, controls.third).forEach { ctrl ->
            GlowingRingControl(
                label = ctrl.label,
                subtitle = ctrl.subtitle,
                iconRes = ctrl.iconRes,
                glowColor = ctrl.glowColor,
                isActive = ctrl.isActive,
                palette = palette,
                onClick = ctrl.onClick,
                onLongClick = ctrl.onLongClick,
                ringSize = 90.dp,
                iconSize = 26.dp
            )
        }
    }
}

@Composable
private fun WingCenterHeroThreeRing(
    controls: Triple<PrimaryControlSpec, PrimaryControlSpec, PrimaryControlSpec>,
    palette: GlowingCockpitPalette
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.cardBg.copy(alpha = if (palette.isDark) 0.65f else 0.95f))
            .border(1.dp, palette.neonRed.copy(alpha = 0.35f), shape)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlowingRingControl(
                label = controls.first.label,
                subtitle = controls.first.subtitle,
                iconRes = controls.first.iconRes,
                glowColor = controls.first.glowColor,
                isActive = controls.first.isActive,
                palette = palette,
                onClick = controls.first.onClick,
                ringSize = 80.dp,
                iconSize = 23.dp
            )
            GlowingRingControl(
                label = controls.third.label,
                subtitle = controls.third.subtitle,
                iconRes = controls.third.iconRes,
                glowColor = controls.third.glowColor,
                isActive = controls.third.isActive,
                palette = palette,
                onClick = controls.third.onClick,
                onLongClick = controls.third.onLongClick,
                ringSize = 108.dp,
                iconSize = 31.dp
            )
            GlowingRingControl(
                label = controls.second.label,
                subtitle = controls.second.subtitle,
                iconRes = controls.second.iconRes,
                glowColor = controls.second.glowColor,
                isActive = controls.second.isActive,
                palette = palette,
                onClick = controls.second.onClick,
                ringSize = 80.dp,
                iconSize = 23.dp
            )
        }
    }
}

@Composable
private fun RadarCurvedThreeRing(
    controls: Triple<PrimaryControlSpec, PrimaryControlSpec, PrimaryControlSpec>,
    palette: GlowingCockpitPalette
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Top
    ) {
        GlowingRingControl(
            label = controls.first.label,
            subtitle = controls.first.subtitle,
            iconRes = controls.first.iconRes,
            glowColor = controls.first.glowColor,
            isActive = controls.first.isActive,
            palette = palette,
            onClick = controls.first.onClick,
            ringSize = 86.dp,
            iconSize = 25.dp
        )
        Box(modifier = Modifier.padding(top = 18.dp)) {
            GlowingRingControl(
                label = controls.second.label,
                subtitle = controls.second.subtitle,
                iconRes = controls.second.iconRes,
                glowColor = controls.second.glowColor,
                isActive = controls.second.isActive,
                palette = palette,
                onClick = controls.second.onClick,
                ringSize = 90.dp,
                iconSize = 26.dp
            )
        }
        GlowingRingControl(
            label = controls.third.label,
            subtitle = controls.third.subtitle,
            iconRes = controls.third.iconRes,
            glowColor = controls.third.glowColor,
            isActive = controls.third.isActive,
            palette = palette,
            onClick = controls.third.onClick,
            onLongClick = controls.third.onLongClick,
            ringSize = 86.dp,
            iconSize = 25.dp
        )
    }
}

@Composable
private fun ApexTriangleThreeRing(
    controls: Triple<PrimaryControlSpec, PrimaryControlSpec, PrimaryControlSpec>,
    palette: GlowingCockpitPalette
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
        ) {
            val topCenter = Offset(size.width / 2f, 44.dp.toPx())
            val leftBottom = Offset(size.width * 0.27f, 134.dp.toPx())
            val rightBottom = Offset(size.width * 0.73f, 134.dp.toPx())
            val strokeColor = palette.themeAccent.copy(alpha = 0.28f)
            drawLine(strokeColor, topCenter, leftBottom, strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
            drawLine(strokeColor, topCenter, rightBottom, strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
            drawLine(strokeColor, leftBottom, rightBottom, strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            GlowingRingControl(
                label = controls.third.label,
                subtitle = controls.third.subtitle,
                iconRes = controls.third.iconRes,
                glowColor = controls.third.glowColor,
                isActive = controls.third.isActive,
                palette = palette,
                onClick = controls.third.onClick,
                onLongClick = controls.third.onLongClick,
                ringSize = 98.dp,
                iconSize = 29.dp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlowingRingControl(
                    label = controls.first.label,
                    subtitle = controls.first.subtitle,
                    iconRes = controls.first.iconRes,
                    glowColor = controls.first.glowColor,
                    isActive = controls.first.isActive,
                    palette = palette,
                    onClick = controls.first.onClick,
                    ringSize = 84.dp,
                    iconSize = 24.dp
                )
                GlowingRingControl(
                    label = controls.second.label,
                    subtitle = controls.second.subtitle,
                    iconRes = controls.second.iconRes,
                    glowColor = controls.second.glowColor,
                    isActive = controls.second.isActive,
                    palette = palette,
                    onClick = controls.second.onClick,
                    ringSize = 84.dp,
                    iconSize = 24.dp
                )
            }
        }
    }
}

@Composable
private fun NeonPillPrimaryConsole(
    controls: Triple<PrimaryControlSpec, PrimaryControlSpec, PrimaryControlSpec>,
    palette: GlowingCockpitPalette
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlowingNeonPillButton(
                label = controls.first.label,
                subtitle = controls.first.subtitle,
                iconRes = controls.first.iconRes,
                glowColor = controls.first.glowColor,
                palette = palette,
                isActive = controls.first.isActive,
                onClick = controls.first.onClick,
                height = 52.dp,
                modifier = Modifier.weight(1f)
            )
            GlowingNeonPillButton(
                label = controls.second.label,
                subtitle = controls.second.subtitle,
                iconRes = controls.second.iconRes,
                glowColor = controls.second.glowColor,
                palette = palette,
                isActive = controls.second.isActive,
                onClick = controls.second.onClick,
                height = 52.dp,
                modifier = Modifier.weight(1f)
            )
        }
        GlowingNeonPillButton(
            label = controls.third.label,
            subtitle = controls.third.subtitle,
            iconRes = controls.third.iconRes,
            glowColor = controls.third.glowColor,
            palette = palette,
            isActive = controls.third.isActive,
            onClick = controls.third.onClick,
            onLongClick = controls.third.onLongClick,
            height = 56.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CarRadialOrbitalSection(
    uiState: WifiMotorUiState,
    palette: GlowingCockpitPalette,
    onExecuteAction: (MotorAction) -> Unit,
    onOpenWarmUpSheet: () -> Unit,
    onToggleAutoStart: () -> Unit,
    onToggleSilence: () -> Unit,
    onToggleVibrationSensor: () -> Unit
) {
    val engineOn = uiState.ignitionOn || uiState.engineStartedInCycle
    val battLabel = uiState.moduleBatteryVolts?.let {
        String.format(Locale.US, "AKI %.1fV • %s", it, if (it >= 12.0f) "SEHAT" else "RENDAH")
    } ?: "KABIN MOBIL • SIAGA"
    val alarmLabel = if (uiState.lockModeAman) "MODE AMAN • TERKUNCI" else "MODE NORMAL • SIAP"

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RadialOrbitalSixPodCockpit(
            centerLabel = if (engineOn) "STOP" else "START",
            centerSubtitle = if (engineOn) "MESIN ON" else "PUSH START",
            centerIconRes = R.drawable.ic_car_start,
            centerActive = engineOn,
            topArcText = battLabel,
            bottomArcText = alarmLabel,
            onCenterClick = {
                onExecuteAction(if (engineOn) MotorAction.CAR_ENGINE_STOP else MotorAction.CAR_ENGINE_START)
            },
            onCenterLongClick = { onExecuteAction(MotorAction.CAR_KONTAK_ON) },
            leftPods = listOf(
                OrbitalPodSpec(
                    label = "Kunci Pintu",
                    iconRes = R.drawable.ic_car_lock,
                    glowColor = palette.neonGreen,
                    isActive = uiState.carDoorsLocked,
                    onClick = { onExecuteAction(MotorAction.CAR_LOCK) }
                ),
                OrbitalPodSpec(
                    label = "AC & Audio",
                    iconRes = R.drawable.ic_car_climate,
                    glowColor = palette.neonAmber,
                    isActive = uiState.carAcOn,
                    onClick = {
                        onExecuteAction(if (uiState.carAcOn) MotorAction.CAR_AC_OFF else MotorAction.CAR_AC_ON)
                    }
                ),
                OrbitalPodSpec(
                    label = "Sirine / Cari",
                    iconRes = R.drawable.ic_car_siren,
                    glowColor = palette.neonRed,
                    isActive = false,
                    onClick = { onExecuteAction(MotorAction.CAR_SIRINE_ON) }
                )
            ),
            rightPods = listOf(
                OrbitalPodSpec(
                    label = "Buka Pintu",
                    iconRes = R.drawable.ic_car_unlock,
                    glowColor = palette.neonCyan,
                    isActive = !uiState.carDoorsLocked,
                    onClick = { onExecuteAction(MotorAction.CAR_UNLOCK) }
                ),
                OrbitalPodSpec(
                    label = "Lampu Hazard",
                    iconRes = R.drawable.ic_car_hazard,
                    glowColor = palette.neonGold,
                    isActive = uiState.carHazardOn,
                    onClick = { onExecuteAction(MotorAction.CAR_HAZARD_TOGGLE) }
                ),
                OrbitalPodSpec(
                    label = "Mode Aman",
                    iconRes = R.drawable.ic_motor_antitheft,
                    glowColor = palette.neonGreen,
                    isActive = uiState.lockModeAman,
                    onClick = {
                        onExecuteAction(
                            if (uiState.lockModeAman) MotorAction.CAR_MODE_NORMAL else MotorAction.CAR_MODE_AMAN
                        )
                    }
                )
            ),
            palette = palette
        )

        CockpitPrimaryUtilityGrid(
            uiState = uiState,
            isCar = true,
            palette = palette,
            onOpenWarmUpSheet = onOpenWarmUpSheet,
            onToggleAutoStart = onToggleAutoStart,
            onToggleSilence = onToggleSilence,
            onToggleVibrationSensor = onToggleVibrationSensor,
            onExecuteAction = onExecuteAction,
            includeCarModeAmanCard = false
        )
    }
}

@Composable
private fun CockpitPrimaryUtilityGrid(
    uiState: WifiMotorUiState,
    isCar: Boolean,
    palette: GlowingCockpitPalette,
    onOpenWarmUpSheet: () -> Unit,
    onToggleAutoStart: () -> Unit,
    onToggleSilence: () -> Unit,
    onToggleVibrationSensor: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    includeCarModeAmanCard: Boolean = true
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            CockpitCompactUtilityCard(
                title = "Timer Pemanasan",
                subtitle = if (uiState.warmUpTimer.isRunning) {
                    "Aktif ${uiState.warmUpTimer.remainingSeconds} dtk"
                } else {
                    "Atur Timer"
                },
                iconRes = R.drawable.ic_cockpit_warmup,
                accent = palette.neonAmber,
                isActive = uiState.warmUpTimer.isRunning,
                palette = palette,
                onClick = onOpenWarmUpSheet,
                modifier = Modifier.weight(1f)
            )
            if (isCar) {
                CockpitCompactUtilityCard(
                    title = "Kontak / IGN",
                    subtitle = if (uiState.ignitionOn) "ON • Aktif" else "OFF • Siaga",
                    iconRes = R.drawable.ic_motor_ignition,
                    accent = palette.neonCyan,
                    isActive = uiState.ignitionOn,
                    palette = palette,
                    onClick = {
                        onExecuteAction(
                            if (uiState.ignitionOn) MotorAction.CAR_KONTAK_OFF else MotorAction.CAR_KONTAK_ON
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                CockpitCompactUtilityCard(
                    title = "Auto Proximity",
                    subtitle = if (uiState.settings.autoStartEnabled) "Aktif Otomatis" else "Manual",
                    iconRes = R.drawable.ic_motor_radar,
                    accent = palette.neonCyan,
                    isActive = uiState.settings.autoStartEnabled,
                    palette = palette,
                    onClick = onToggleAutoStart,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (!isCar) {
                CockpitCompactUtilityCard(
                    title = "Sensor Getar",
                    subtitle = if (uiState.settings.vibrationSensorEnabled) "Aktif • ON" else "Nonaktif",
                    iconRes = R.drawable.ic_motor_shake,
                    accent = palette.neonGold,
                    isActive = uiState.settings.vibrationSensorEnabled,
                    palette = palette,
                    onClick = onToggleVibrationSensor,
                    modifier = Modifier.weight(1f)
                )
                CockpitCompactUtilityCard(
                    title = "Mode Senyap",
                    subtitle = if (uiState.settings.silenceMode) "Senyap • ON" else "Bersuara",
                    iconRes = R.drawable.ic_car_siren,
                    accent = palette.neonGreen,
                    isActive = uiState.settings.silenceMode,
                    palette = palette,
                    onClick = onToggleSilence,
                    modifier = Modifier.weight(1f)
                )
            } else {
                CockpitCompactUtilityCard(
                    title = "Mode Senyap",
                    subtitle = if (uiState.settings.silenceMode) "Senyap • ON" else "Bersuara",
                    iconRes = R.drawable.ic_car_siren,
                    accent = palette.neonGold,
                    isActive = uiState.settings.silenceMode,
                    palette = palette,
                    onClick = onToggleSilence,
                    modifier = Modifier.weight(1f)
                )
                if (includeCarModeAmanCard) {
                    CockpitCompactUtilityCard(
                        title = "Mode Aman",
                        subtitle = if (uiState.lockModeAman) "Aktif • Terkunci" else "Normal",
                        iconRes = R.drawable.ic_motor_antitheft,
                        accent = palette.neonGreen,
                        isActive = uiState.lockModeAman,
                        palette = palette,
                        onClick = {
                            onExecuteAction(
                                if (uiState.lockModeAman) MotorAction.CAR_MODE_NORMAL else MotorAction.CAR_MODE_AMAN
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    CockpitCompactUtilityCard(
                        title = "Auto Proximity",
                        subtitle = if (uiState.settings.autoStartEnabled) "Aktif Otomatis" else "Manual",
                        iconRes = R.drawable.ic_motor_radar,
                        accent = palette.neonGreen,
                        isActive = uiState.settings.autoStartEnabled,
                        palette = palette,
                        onClick = onToggleAutoStart,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Fitur Jarang Dipakai Khusus Mobil V4.3 Box X3 (Tersembunyi Default -> Muncul Saat Diklik!)
        if (isCar) {
            var showCarExtras by remember { mutableStateOf(false) }
            val activeExtrasCount = listOf(
                uiState.carAutoLockRemOn,
                uiState.carAlarmBrake,
                includeCarModeAmanCard && uiState.settings.autoStartEnabled
            ).count { it }
            val drawerShape = RoundedCornerShape(12.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(drawerShape)
                    .background(
                        if (palette.isDark) Color(0xFF101822) else Color(0xFFF8FAFC)
                    )
                    .border(
                        width = 1.dp,
                        color = if (showCarExtras) palette.themeAccent.copy(alpha = 0.65f) else palette.cardBorder,
                        shape = drawerShape
                    )
                    .clickable { showCarExtras = !showCarExtras }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (activeExtrasCount > 0) {
                        "FITUR TAMBAHAN & AUX • $activeExtrasCount AKTIF"
                    } else {
                        "FITUR TAMBAHAN & AUX (Kaca, Bagasi, Rem)"
                    },
                    fontFamily = ChakraPetchFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (showCarExtras) palette.themeAccent else palette.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (showCarExtras) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (showCarExtras) "Sembunyikan fitur tambahan" else "Tampilkan fitur tambahan",
                    tint = if (showCarExtras) palette.themeAccent else palette.inkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(
                visible = showCarExtras,
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        CockpitCompactUtilityCard(
                            title = "Auto-Lock Rem",
                            subtitle = if (uiState.carAutoLockRemOn) "Aktif • Kunci Rem" else "Nonaktif",
                            iconRes = R.drawable.ic_car_lock,
                            accent = palette.neonGreen,
                            isActive = uiState.carAutoLockRemOn,
                            palette = palette,
                            onClick = {
                                onExecuteAction(
                                    if (uiState.carAutoLockRemOn) MotorAction.CAR_AUTOLOCK_OFF else MotorAction.CAR_AUTOLOCK_ON
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        CockpitCompactUtilityCard(
                            title = "Alarm Pedal Rem",
                            subtitle = if (uiState.carAlarmBrake) "Aktif • Siaga" else "Nonaktif",
                            iconRes = R.drawable.ic_car_hazard,
                            accent = palette.neonRed,
                            isActive = uiState.carAlarmBrake,
                            palette = palette,
                            onClick = {
                                onExecuteAction(
                                    if (uiState.carAlarmBrake) MotorAction.CAR_ALARM_REM_OFF else MotorAction.CAR_ALARM_REM_ON
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Pemilih Mode Pengkabelan 2-AUX Fisik (Anti-Dobel & Anti-Salah Picu!)
                    var auxWindowPairMode by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val pillShape = RoundedCornerShape(10.dp)
                        listOf(
                            false to "AUX: Bagasi & Welcome",
                            true to "AUX: Naik & Turun Kaca"
                        ).forEach { (isWinMode, modeLabel) ->
                            val selected = auxWindowPairMode == isWinMode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(pillShape)
                                    .background(
                                        if (selected) palette.themeAccent.copy(alpha = if (palette.isDark) 0.22f else 0.16f)
                                        else if (palette.isDark) Color(0xFF0E151E) else Color(0xFFF1F5F9)
                                    )
                                    .border(
                                        width = if (selected) 1.2.dp else 0.8.dp,
                                        color = if (selected) palette.themeAccent else palette.cardBorder,
                                        shape = pillShape
                                    )
                                    .clickable { auxWindowPairMode = isWinMode }
                                    .padding(vertical = 6.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = modeLabel,
                                    fontFamily = ChakraPetchFamily,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) palette.themeAccent else palette.inkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        if (auxWindowPairMode) {
                            CockpitCompactUtilityCard(
                                title = "Naik Kaca",
                                subtitle = "AUX1 • Trigger UP (-)",
                                iconRes = R.drawable.ic_car_lock,
                                accent = palette.neonCyan,
                                isActive = false,
                                palette = palette,
                                onClick = { onExecuteAction(MotorAction.CAR_WINDOW_UP) },
                                modifier = Modifier.weight(1f)
                            )
                            CockpitCompactUtilityCard(
                                title = "Turun Kaca",
                                subtitle = "AUX2 • Trigger DOWN (-)",
                                iconRes = R.drawable.ic_car_unlock,
                                accent = palette.neonCyan,
                                isActive = false,
                                palette = palette,
                                onClick = { onExecuteAction(MotorAction.CAR_WINDOW_DOWN) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            CockpitCompactUtilityCard(
                                title = "Buka Bagasi",
                                subtitle = "AUX1 • Pulsa 0,8 dtk (-)",
                                iconRes = R.drawable.ic_car_trunk,
                                accent = palette.neonAmber,
                                isActive = false,
                                palette = palette,
                                onClick = { onExecuteAction(MotorAction.CAR_TRUNK_OPEN) },
                                modifier = Modifier.weight(1f)
                            )
                            CockpitCompactUtilityCard(
                                title = "Welcome Light",
                                subtitle = "AUX2 • Nyala 15 dtk (-)",
                                iconRes = R.drawable.ic_car_climate,
                                accent = palette.neonGold,
                                isActive = false,
                                palette = palette,
                                onClick = { onExecuteAction(MotorAction.CAR_AUX_WELCOME) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (includeCarModeAmanCard) {
                        CockpitCompactUtilityCard(
                            title = "Auto Proximity",
                            subtitle = if (uiState.settings.autoStartEnabled) "Aktif Otomatis" else "Manual",
                            iconRes = R.drawable.ic_motor_radar,
                            accent = palette.neonCyan,
                            isActive = uiState.settings.autoStartEnabled,
                            palette = palette,
                            onClick = onToggleAutoStart,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact Glowing Utility Dock (Zone 2) synchronized with the active vehicle theme & Auto Light/Dark.
 */
@Composable
fun ThemedCockpitUtilityDock(
    uiState: WifiMotorUiState,
    onToggleRemoteFisik: () -> Unit,
    onOpenParkingSheet: () -> Unit,
    onRequestSleepMode: () -> Unit,
    onToggleFloating: () -> Unit,
    onExecuteAction: (MotorAction) -> Unit,
    onLaunchVoiceCommand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = rememberGlowingCockpitPalette()
    val hasSavedParking = uiState.settings.lastParkingSpot != null
    val floatingRunning = uiState.settings.floatingServiceRunning
    val shellShape = RoundedCornerShape(22.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = palette.themeAccent.copy(alpha = if (palette.isDark) 0.24f else 0.18f),
                shape = shellShape
            ),
        shape = shellShape,
        color = palette.shellBgTop,
        shadowElevation = if (palette.isDark) 6.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(palette.shellBgTop, palette.shellBgBottom)))
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            var showMoreUtilities by remember { mutableStateOf(false) }
            val dockDrawerShape = RoundedCornerShape(12.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(dockDrawerShape)
                    .background(if (palette.isDark) Color(0xFF101822) else Color(0xFFF8FAFC))
                    .border(
                        width = 1.dp,
                        color = if (showMoreUtilities) palette.themeAccent.copy(alpha = 0.65f) else palette.cardBorder,
                        shape = dockDrawerShape
                    )
                    .clickable { showMoreUtilities = !showMoreUtilities }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (uiState.isCarMode) {
                        "UTILITAS & REMOTE (Parkir, Widget, RF, Sirine)"
                    } else {
                        "UTILITAS & REMOTE (Parkir, Widget, RF, Hemat Aki)"
                    },
                    fontFamily = ChakraPetchFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (showMoreUtilities) palette.themeAccent else palette.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (showMoreUtilities) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (showMoreUtilities) "Sembunyikan utilitas" else "Tampilkan utilitas",
                    tint = if (showMoreUtilities) palette.themeAccent else palette.inkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(
                visible = showMoreUtilities,
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        CockpitCompactUtilityCard(
                            title = "Lokasi Parkir",
                            subtitle = if (hasSavedParking) "Tersimpan" else "Catat GPS",
                            iconRes = R.drawable.ic_btn_parking_pin,
                            accent = palette.neonCyan,
                            isActive = hasSavedParking,
                            palette = palette,
                            onClick = onOpenParkingSheet,
                            modifier = Modifier.weight(1f)
                        )
                        CockpitCompactUtilityCard(
                            title = "Widget Melayang",
                            subtitle = if (floatingRunning) "Aktif" else "Nonaktif",
                            iconRes = R.drawable.ic_btn_floating_widget,
                            accent = palette.neonGreen,
                            isActive = floatingRunning,
                            palette = palette,
                            onClick = onToggleFloating,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        CockpitCompactUtilityCard(
                            title = "Remote RF",
                            subtitle = if (uiState.remoteFisikOn) "Aktif" else "Terkunci",
                            iconRes = R.drawable.ic_btn_remote_rf,
                            accent = palette.neonAmber,
                            isActive = uiState.remoteFisikOn,
                            palette = palette,
                            onClick = onToggleRemoteFisik,
                            modifier = Modifier.weight(1f)
                        )
                        if (uiState.isCarMode) {
                            CockpitCompactUtilityCard(
                                title = "Matikan Sirine",
                                subtitle = "Stop Sirine & Alarm",
                                iconRes = R.drawable.ic_car_siren,
                                accent = palette.neonRed,
                                isActive = uiState.carAlarmDoor || uiState.carAlarmBrake,
                                palette = palette,
                                onClick = { onExecuteAction(MotorAction.CAR_SIRINE_OFF) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            CockpitCompactUtilityCard(
                                title = "Mode Hemat Aki",
                                subtitle = "Tidurkan WiFi Modul",
                                iconRes = R.drawable.ic_btn_battery_saver,
                                accent = palette.neonRed,
                                isActive = false,
                                palette = palette,
                                onClick = onRequestSleepMode,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Compact Glowing Voice Assistant Bar
            val voiceShape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(voiceShape)
                    .background(palette.themeAccent.copy(alpha = if (palette.isDark) 0.14f else 0.10f))
                    .border(1.dp, palette.themeAccent.copy(alpha = 0.55f), voiceShape)
                    .clickable(onClick = onLaunchVoiceCommand)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = "Perintah Suara",
                    tint = palette.themeAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (uiState.isCarMode) {
                        "SUARA OFFLINE • \"Nyalakan Mobil\" / \"Kunci Pintu\""
                    } else {
                        "SUARA OFFLINE • \"Nyalakan Motor\" / \"Mode Aman\""
                    },
                    fontFamily = ChakraPetchFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
