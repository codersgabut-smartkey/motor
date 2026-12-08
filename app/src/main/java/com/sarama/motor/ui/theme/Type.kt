package com.sarama.motor.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sarama.motor.R

val ChakraPetchFamily: FontFamily = FontFamily(
    Font(R.font.chakra_petch, FontWeight.Normal),
    Font(R.font.chakra_petch_semibold, FontWeight.Medium),
    Font(R.font.chakra_petch_semibold, FontWeight.SemiBold),
    Font(R.font.chakra_petch_bold, FontWeight.Bold),
    Font(R.font.chakra_petch_bold, FontWeight.ExtraBold)
)

val PlusJakartaSansFamily: FontFamily = FontFamily.Default

val JetBrainsMonoFamily: FontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

/**
 * Adaptive automotive typography:
 * - Cockpit Headlines & Rings: genuine local `Chakra Petch` (SemiBold/Bold) automotive HUD font.
 * - UI Body, Settings & Labels: crisp Android System Default (`FontFamily.Default`) for maximum legibility.
 * - Telemetry Readouts: `JetBrains Mono` for aligned voltage/timer numbers.
 */
fun buildCockpitTypography(
    isCarMode: Boolean,
    highVisBoost: Boolean = false
): Typography {
    val displayFamily = if (isCarMode) FontFamily.Default else ChakraPetchFamily
    val boost = if (highVisBoost) 1.08f else 1.0f
    return Typography(
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (30f * boost).sp,
            lineHeight = (36f * boost).sp,
            letterSpacing = if (isCarMode) (-0.3).sp else 0.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (24f * boost).sp,
            lineHeight = (30f * boost).sp,
            letterSpacing = if (isCarMode) (-0.2).sp else 0.2.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (20f * boost).sp,
            lineHeight = (26f * boost).sp
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18f * boost).sp,
            lineHeight = (24f * boost).sp,
            letterSpacing = 0.15.sp
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.SemiBold,
            fontSize = (15f * boost).sp,
            lineHeight = (22f * boost).sp,
            letterSpacing = 0.1.sp
        ),
        titleSmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = (13f * boost).sp,
            lineHeight = (18f * boost).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = (15f * boost).sp,
            lineHeight = (22f * boost).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = (13f * boost).sp,
            lineHeight = (19f * boost).sp
        ),
        bodySmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13f * boost).sp,
            lineHeight = (18f * boost).sp,
            letterSpacing = 0.2.sp
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.3.sp
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.2.sp
        )
    )
}

val WifiMotorTypography: Typography = buildCockpitTypography(isCarMode = false, highVisBoost = false)
