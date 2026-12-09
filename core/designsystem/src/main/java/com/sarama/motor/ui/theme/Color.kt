package com.sarama.motor.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// ============================================================================
// 1. SEMANTIC STATUS TOKENS (MATERIAL 3 LIGHT & DARK)
// ============================================================================
val EmeraldContainer = Color(0xFF062C20)
val CrimsonContainer = Color(0xFF380C17)

val StatusOnline = Color(0xFF10B981)
val StatusOnlineBright = Color(0xFF34D399)
val StatusOnlineLight = Color(0xFF047857)
val StatusInfo = Color(0xFF38BDF8)
val StatusInfoLight = Color(0xFF0369A1)
val StatusWarning = Color(0xFFF59E0B)
val StatusWarningLight = Color(0xFFB45309)
val StatusWarningBright = Color(0xFFFDE68A)
val StatusWarningContainerDark = Color(0xFF2D1B04)
val StatusWarningContainerLight = Color(0xFFFEF3C7)
val StatusWarningOnLight = Color(0xFF78350F)
val StatusDanger = Color(0xFFF43F5E)
val StatusDangerSoft = Color(0xFFFDA4AF)
val StatusDangerLight = Color(0xFFDC2626)

// ============================================================================
// 2. CLEAN-SLATE THEME ENUMS (PLAIN MATERIAL 3 — READY FOR NEW THEMES)
// ============================================================================
enum class MotorCockpitTheme(
    val title: String,
    val subtitle: String,
    val previewHex: Long,
    val secondaryHex: Long,
    val defaultDensity: CockpitDensity
) {
    DEFAULT(
        title = "Standar Polos",
        subtitle = "Tampilan Material 3 standar",
        previewHex = 0xFF3B82F6,
        secondaryHex = 0xFF64748B,
        defaultDensity = CockpitDensity.STANDARD
    );

    companion object {
        fun fromStored(value: String?): MotorCockpitTheme =
            entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}

enum class CarCockpitTheme(
    val title: String,
    val subtitle: String,
    val previewHex: Long,
    val secondaryHex: Long,
    val defaultDensity: CockpitDensity
) {
    DEFAULT(
        title = "Standar Polos",
        subtitle = "Tampilan Material 3 standar",
        previewHex = 0xFF3B82F6,
        secondaryHex = 0xFF64748B,
        defaultDensity = CockpitDensity.STANDARD
    );

    companion object {
        fun fromStored(value: String?): CarCockpitTheme =
            entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}

enum class CockpitDensity(
    val label: String,
    val description: String
) {
    ESSENTIAL("Ringkas (Essential)", "Hanya tombol inti terpenting agar layar bersih & cepat"),
    STANDARD("Standar Kokpit", "Tombol utama + utilitas harian kendaraan"),
    FULL_TACTICAL("Lengkap / Taktis", "Seluruh kontrol aktif dengan target sentuh lega");
}

@Immutable
data class CockpitPalettePair(
    val dark: ColorScheme,
    val light: ColorScheme,
    val accentGlowDark: Color,
    val accentGlowLight: Color
)

// ============================================================================
// 3. CLEAN NEUTRAL MATERIAL 3 PALETTE (DARK & LIGHT)
// ============================================================================
private val CleanMaterialPalette = CockpitPalettePair(
    dark = darkColorScheme(
        primary = Color(0xFF93C5FD),
        onPrimary = Color(0xFF0B2545),
        primaryContainer = Color(0xFF1E3A5F),
        onPrimaryContainer = Color(0xFFDBEAFE),
        secondary = Color(0xFF94A3B8),
        onSecondary = Color(0xFF1E293B),
        secondaryContainer = Color(0xFF273449),
        onSecondaryContainer = Color(0xFFE2E8F0),
        tertiary = Color(0xFF34D399),
        onTertiary = Color(0xFF003824),
        tertiaryContainer = Color(0xFF064E3B),
        onTertiaryContainer = Color(0xFFA7F3D0),
        error = Color(0xFFF87171),
        onError = Color(0xFF5C0011),
        errorContainer = Color(0xFF7F1D1D),
        onErrorContainer = Color(0xFFFEE2E2),
        background = Color(0xFF111318),
        onBackground = Color(0xFFE5E7EB),
        surface = Color(0xFF111318),
        onSurface = Color(0xFFE5E7EB),
        surfaceVariant = Color(0xFF1F2430),
        onSurfaceVariant = Color(0xFF9CA3AF),
        surfaceContainerLowest = Color(0xFF0C0E12),
        surfaceContainerLow = Color(0xFF171A21),
        surfaceContainer = Color(0xFF1C2028),
        surfaceContainerHigh = Color(0xFF232833),
        surfaceContainerHighest = Color(0xFF2C3240),
        outline = Color(0xFF4B5563),
        outlineVariant = Color(0xFF2E3440)
    ),
    light = lightColorScheme(
        primary = Color(0xFF2563EB),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF1E3A8A),
        secondary = Color(0xFF475569),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE2E8F0),
        onSecondaryContainer = Color(0xFF0F172A),
        tertiary = Color(0xFF047857),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD1FAE5),
        onTertiaryContainer = Color(0xFF022C22),
        error = Color(0xFFDC2626),
        onError = Color.White,
        errorContainer = Color(0xFFFEE2E2),
        onErrorContainer = Color(0xFF450A0A),
        background = Color(0xFFF6F7F9),
        onBackground = Color(0xFF111827),
        surface = Color(0xFFF6F7F9),
        onSurface = Color(0xFF111827),
        surfaceVariant = Color(0xFFE5E7EB),
        onSurfaceVariant = Color(0xFF4B5563),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF9FAFB),
        surfaceContainer = Color(0xFFF3F4F6),
        surfaceContainerHigh = Color(0xFFE5E7EB),
        surfaceContainerHighest = Color(0xFFD1D5DB),
        outline = Color(0xFF6B7280),
        outlineVariant = Color(0xFFD1D5DB)
    ),
    accentGlowDark = Color(0xFF93C5FD),
    accentGlowLight = Color(0xFF2563EB)
)

private val MotorOemPalette = CockpitPalettePair(
    dark = darkColorScheme(
        primary = Color(0xFF00D4FF),
        onPrimary = Color(0xFF003544),
        primaryContainer = Color(0xFF004D61),
        onPrimaryContainer = Color(0xFFB8F1FF),
        secondary = Color(0xFFFFA726),
        onSecondary = Color(0xFF422200),
        secondaryContainer = Color(0xFF5F3300),
        onSecondaryContainer = Color(0xFFFFDDB5),
        tertiary = Color(0xFF10B981),
        onTertiary = Color(0xFF003824),
        tertiaryContainer = Color(0xFF064E3B),
        onTertiaryContainer = Color(0xFFA7F3D0),
        error = Color(0xFFFF6B7A),
        onError = Color(0xFF5C0011),
        errorContainer = Color(0xFF7F1D1D),
        onErrorContainer = Color(0xFFFFDAD6),
        background = Color(0xFF0B0F14),
        onBackground = Color(0xFFE6EEF5),
        surface = Color(0xFF0B0F14),
        onSurface = Color(0xFFE6EEF5),
        surfaceVariant = Color(0xFF1B2431),
        onSurfaceVariant = Color(0xFF9EB0C3),
        surfaceContainerLowest = Color(0xFF070A0E),
        surfaceContainerLow = Color(0xFF111720),
        surfaceContainer = Color(0xFF161E29),
        surfaceContainerHigh = Color(0xFF1E2836),
        surfaceContainerHighest = Color(0xFF273445),
        outline = Color(0xFF475B70),
        outlineVariant = Color(0xFF263344)
    ),
    light = lightColorScheme(
        primary = Color(0xFF006B82),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFC2F0FF),
        onPrimaryContainer = Color(0xFF002028),
        secondary = Color(0xFFB45309),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFEDD5),
        onSecondaryContainer = Color(0xFF431407),
        tertiary = Color(0xFF047857),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD1FAE5),
        onTertiaryContainer = Color(0xFF022C22),
        error = Color(0xFFDC2626),
        onError = Color.White,
        errorContainer = Color(0xFFFEE2E2),
        onErrorContainer = Color(0xFF450A0A),
        background = Color(0xFFF4F7FA),
        onBackground = Color(0xFF0C1520),
        surface = Color(0xFFF4F7FA),
        onSurface = Color(0xFF0C1520),
        surfaceVariant = Color(0xFFE1E9F0),
        onSurfaceVariant = Color(0xFF41556A),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF8FAFC),
        surfaceContainer = Color(0xFFEEF3F7),
        surfaceContainerHigh = Color(0xFFE4ECF2),
        surfaceContainerHighest = Color(0xFFD8E3EC),
        outline = Color(0xFF647A90),
        outlineVariant = Color(0xFFC6D4E0)
    ),
    accentGlowDark = Color(0xFF00D4FF),
    accentGlowLight = Color(0xFF006B82)
)

fun motorPaletteFor(@Suppress("UNUSED_PARAMETER") theme: MotorCockpitTheme): CockpitPalettePair =
    MotorOemPalette

fun carPaletteFor(@Suppress("UNUSED_PARAMETER") theme: CarCockpitTheme): CockpitPalettePair =
    CleanMaterialPalette
