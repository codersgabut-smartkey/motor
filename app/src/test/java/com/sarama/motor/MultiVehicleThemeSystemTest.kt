package com.sarama.motor

import androidx.compose.ui.graphics.luminance
import com.sarama.motor.ui.theme.CarCockpitTheme
import com.sarama.motor.ui.theme.CockpitControlId
import com.sarama.motor.ui.theme.CockpitDensity
import com.sarama.motor.ui.theme.MotorCockpitTheme
import com.sarama.motor.ui.theme.buildCockpitDesignTokens
import com.sarama.motor.ui.theme.carPaletteFor
import com.sarama.motor.ui.theme.motorPaletteFor
import com.sarama.motor.ui.theme.resolveCockpitControls
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiVehicleThemeSystemTest {

    @Test
    fun allSixMotorAndSixCarThemesHaveDistinctDarkAndLightLuminance() {
        assertEquals(6, MotorCockpitTheme.entries.size)
        assertEquals(6, CarCockpitTheme.entries.size)

        MotorCockpitTheme.entries.forEach { theme ->
            val p = motorPaletteFor(theme)
            assertTrue("Motor ${theme.name} dark bg must be dark", p.dark.background.luminance() < 0.20f)
            assertTrue("Motor ${theme.name} light bg must be light", p.light.background.luminance() > 0.75f)
        }
        CarCockpitTheme.entries.forEach { theme ->
            val p = carPaletteFor(theme)
            assertTrue("Car ${theme.name} dark bg must be dark", p.dark.background.luminance() < 0.20f)
            assertTrue("Car ${theme.name} light bg must be light", p.light.background.luminance() > 0.75f)
        }
    }

    @Test
    fun motorAndCarControlsEnforceStrictFeatureSeparationAndAdaptiveCounts() {
        val motorEssential = resolveCockpitControls(isCarMode = false, density = CockpitDensity.ESSENTIAL)
        val motorStandard = resolveCockpitControls(isCarMode = false, density = CockpitDensity.STANDARD)
        val motorFull = resolveCockpitControls(isCarMode = false, density = CockpitDensity.FULL_TACTICAL)
        assertEquals(4, motorEssential.size)
        assertEquals(8, motorStandard.size)
        assertEquals(12, motorFull.size)

        val motorIds = motorFull.map { it.id }.toSet()
        assertTrue(CockpitControlId.MOTOR_SEAT_OPEN in motorIds)
        assertTrue(CockpitControlId.MOTOR_GLOVE_MODE in motorIds)
        assertTrue(CockpitControlId.MOTOR_SHAKE_CONTROL in motorIds)
        assertFalse(CockpitControlId.CAR_CENTRAL_LOCK in motorIds)
        assertFalse(CockpitControlId.CAR_CLIMATE_AC in motorIds)
        assertFalse(CockpitControlId.CAR_TRUNK_OPEN in motorIds)

        val carEssential = resolveCockpitControls(isCarMode = true, density = CockpitDensity.ESSENTIAL)
        val carStandard = resolveCockpitControls(isCarMode = true, density = CockpitDensity.STANDARD)
        val carFull = resolveCockpitControls(isCarMode = true, density = CockpitDensity.FULL_TACTICAL)
        assertEquals(4, carEssential.size)
        assertEquals(8, carStandard.size)
        assertEquals(12, carFull.size)

        val carIds = carFull.map { it.id }.toSet()
        assertTrue(CockpitControlId.CAR_CENTRAL_LOCK in carIds)
        assertTrue(CockpitControlId.CAR_CLIMATE_AC in carIds)
        assertTrue(CockpitControlId.CAR_TRUNK_OPEN in carIds)
        assertFalse(CockpitControlId.MOTOR_SEAT_OPEN in carIds)
        assertFalse(CockpitControlId.MOTOR_GLOVE_MODE in carIds)
        assertFalse(CockpitControlId.MOTOR_SHAKE_CONTROL in carIds)

        assertEquals(motorFull.size, motorFull.map { it.label }.toSet().size)
        assertEquals(carFull.size, carFull.map { it.label }.toSet().size)
        assertEquals(
            "Buka Bagasi",
            carFull.first { it.id == CockpitControlId.CAR_TRUNK_OPEN }.label
        )
    }

    @Test
    fun heroDrawablesAndLexiconAdaptToVehicleAndLightDarkMode() {
        val motorDark = buildCockpitDesignTokens(false, true, MotorCockpitTheme.MOTOSPORT_CYAN, CarCockpitTheme.EXECUTIVE_CHAMPAGNE)
        val motorLight = buildCockpitDesignTokens(false, false, MotorCockpitTheme.MOTOSPORT_CYAN, CarCockpitTheme.EXECUTIVE_CHAMPAGNE)
        val carDark = buildCockpitDesignTokens(true, true, MotorCockpitTheme.MOTOSPORT_CYAN, CarCockpitTheme.EXECUTIVE_CHAMPAGNE)
        val carLight = buildCockpitDesignTokens(true, false, MotorCockpitTheme.MOTOSPORT_CYAN, CarCockpitTheme.EXECUTIVE_CHAMPAGNE)

        assertEquals(com.sarama.motor.core.designsystem.R.drawable.hero_motor_dark, motorDark.heroDrawableRes)
        assertEquals(com.sarama.motor.core.designsystem.R.drawable.hero_motor_pearl, motorLight.heroDrawableRes)
        assertEquals(com.sarama.motor.core.designsystem.R.drawable.hero_car_dark, carDark.heroDrawableRes)
        assertEquals(com.sarama.motor.core.designsystem.R.drawable.hero_car_pearl, carLight.heroDrawableRes)
        assertEquals("Buka Jok", motorDark.lexicon.secondaryUtilityLabel)
        assertEquals("Mode Aman", motorDark.lexicon.securityLockLabel)
        assertEquals("AC & Audio", carDark.lexicon.secondaryUtilityLabel)
    }
}
