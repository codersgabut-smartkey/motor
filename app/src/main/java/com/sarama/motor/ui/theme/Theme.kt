package com.sarama.motor.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.sarama.motor.data.AccentTheme

private fun buildDarkColorScheme(accent: AccentTheme): ColorScheme {
    return when (accent) {
        AccentTheme.DYNAMIC -> darkColorScheme(
            primary = Color(0xFFD0BCFF),
            onPrimary = Color(0xFF381E72),
            primaryContainer = Color(0xFF4F378B),
            onPrimaryContainer = Color(0xFFEADDFF),
            secondary = Color(0xFFCCC2DC),
            onSecondary = Color(0xFF332D41),
            secondaryContainer = Color(0xFF4A4458),
            onSecondaryContainer = Color(0xFFE8DEF8),
            tertiary = Color(0xFF8CD9B2),
            onTertiary = Color(0xFF003824),
            tertiaryContainer = Color(0xFF0A5136),
            onTertiaryContainer = Color(0xFFA8F5CD),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF141218),
            onBackground = Color(0xFFE6E0E9),
            surface = Color(0xFF141218),
            onSurface = Color(0xFFE6E0E9),
            surfaceVariant = Color(0xFF49454F),
            onSurfaceVariant = Color(0xFFCAC4D0),
            surfaceContainerLowest = Color(0xFF0F0D13),
            surfaceContainerLow = Color(0xFF1D1B20),
            surfaceContainer = Color(0xFF211F26),
            surfaceContainerHigh = Color(0xFF2B2930),
            surfaceContainerHighest = Color(0xFF36343B),
            outline = Color(0xFF938F99),
            outlineVariant = Color(0xFF49454F)
        )
        AccentTheme.AMBER -> darkColorScheme(
            primary = Color(0xFFFFB786),
            onPrimary = Color(0xFF502400),
            primaryContainer = Color(0xFF723600),
            onPrimaryContainer = Color(0xFFFFDCC5),
            secondary = Color(0xFFE5BFA8),
            onSecondary = Color(0xFF432B1B),
            secondaryContainer = Color(0xFF5B4130),
            onSecondaryContainer = Color(0xFFFFDCC5),
            tertiary = Color(0xFF8CD9B2),
            onTertiary = Color(0xFF003824),
            tertiaryContainer = Color(0xFF0A5136),
            onTertiaryContainer = Color(0xFFA8F5CD),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF18120F),
            onBackground = Color(0xFFEDE0D9),
            surface = Color(0xFF18120F),
            onSurface = Color(0xFFEDE0D9),
            surfaceVariant = Color(0xFF52443C),
            onSurfaceVariant = Color(0xFFD7C2B7),
            surfaceContainerLowest = Color(0xFF120D0A),
            surfaceContainerLow = Color(0xFF201A16),
            surfaceContainer = Color(0xFF251E1A),
            surfaceContainerHigh = Color(0xFF302824),
            surfaceContainerHighest = Color(0xFF3B332F),
            outline = Color(0xFF9F8D83),
            outlineVariant = Color(0xFF52443C)
        )
        AccentTheme.RED -> darkColorScheme(
            primary = Color(0xFFFFB4AC),
            onPrimary = Color(0xFF68030A),
            primaryContainer = Color(0xFF911319),
            onPrimaryContainer = Color(0xFFFFDAD6),
            secondary = Color(0xFFE7BDB8),
            onSecondary = Color(0xFF442926),
            secondaryContainer = Color(0xFF5D3F3C),
            onSecondaryContainer = Color(0xFFFFDAD6),
            tertiary = Color(0xFF8CD9B2),
            onTertiary = Color(0xFF003824),
            tertiaryContainer = Color(0xFF0A5136),
            onTertiaryContainer = Color(0xFFA8F5CD),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF1A1111),
            onBackground = Color(0xFFF0DEDD),
            surface = Color(0xFF1A1111),
            onSurface = Color(0xFFF0DEDD),
            surfaceVariant = Color(0xFF534341),
            onSurfaceVariant = Color(0xFFD8C2BF),
            surfaceContainerLowest = Color(0xFF140C0C),
            surfaceContainerLow = Color(0xFF231919),
            surfaceContainer = Color(0xFF271D1D),
            surfaceContainerHigh = Color(0xFF322827),
            surfaceContainerHighest = Color(0xFF3D3232),
            outline = Color(0xFFA08C8A),
            outlineVariant = Color(0xFF534341)
        )
        AccentTheme.BLUE -> darkColorScheme(
            primary = Color(0xFFADC6FF),
            onPrimary = Color(0xFF002E69),
            primaryContainer = Color(0xFF004494),
            onPrimaryContainer = Color(0xFFD8E2FF),
            secondary = Color(0xFFBFC6DC),
            onSecondary = Color(0xFF293041),
            secondaryContainer = Color(0xFF3F4759),
            onSecondaryContainer = Color(0xFFDBE2F9),
            tertiary = Color(0xFF8CD9B2),
            onTertiary = Color(0xFF003824),
            tertiaryContainer = Color(0xFF0A5136),
            onTertiaryContainer = Color(0xFFA8F5CD),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF11131A),
            onBackground = Color(0xFFE2E2EB),
            surface = Color(0xFF11131A),
            onSurface = Color(0xFFE2E2EB),
            surfaceVariant = Color(0xFF44474F),
            onSurfaceVariant = Color(0xFFC4C6D0),
            surfaceContainerLowest = Color(0xFF0C0E14),
            surfaceContainerLow = Color(0xFF191B23),
            surfaceContainer = Color(0xFF1D2028),
            surfaceContainerHigh = Color(0xFF282A33),
            surfaceContainerHighest = Color(0xFF33353E),
            outline = Color(0xFF8E909A),
            outlineVariant = Color(0xFF44474F)
        )
        AccentTheme.GREEN -> darkColorScheme(
            primary = Color(0xFF7ADBA5),
            onPrimary = Color(0xFF003821),
            primaryContainer = Color(0xFF005232),
            onPrimaryContainer = Color(0xFF96F8C0),
            secondary = Color(0xFFB4CCB9),
            onSecondary = Color(0xFF203527),
            secondaryContainer = Color(0xFF364B3D),
            onSecondaryContainer = Color(0xFFD0E8D5),
            tertiary = Color(0xFFA2CEDD),
            onTertiary = Color(0xFF023642),
            tertiaryContainer = Color(0xFF204D59),
            onTertiaryContainer = Color(0xFFBEEAF9),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF101511),
            onBackground = Color(0xFFDFE4DD),
            surface = Color(0xFF101511),
            onSurface = Color(0xFFDFE4DD),
            surfaceVariant = Color(0xFF404942),
            onSurfaceVariant = Color(0xFFC0C9C0),
            surfaceContainerLowest = Color(0xFF0B0F0C),
            surfaceContainerLow = Color(0xFF181D19),
            surfaceContainer = Color(0xFF1C211D),
            surfaceContainerHigh = Color(0xFF262B27),
            surfaceContainerHighest = Color(0xFF313632),
            outline = Color(0xFF8A938B),
            outlineVariant = Color(0xFF404942)
        )
        AccentTheme.CYAN -> darkColorScheme(
            primary = Color(0xFF7DD3F5),
            onPrimary = Color(0xFF003546),
            primaryContainer = Color(0xFF004D64),
            onPrimaryContainer = Color(0xFFBBEBFF),
            secondary = Color(0xFFB3CAD4),
            onSecondary = Color(0xFF1E333B),
            secondaryContainer = Color(0xFF344A52),
            onSecondaryContainer = Color(0xFFCFE6F0),
            tertiary = Color(0xFF8CD9B2),
            onTertiary = Color(0xFF003824),
            tertiaryContainer = Color(0xFF0A5136),
            onTertiaryContainer = Color(0xFFA8F5CD),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF0F1417),
            onBackground = Color(0xFFDFE3E6),
            surface = Color(0xFF0F1417),
            onSurface = Color(0xFFDFE3E6),
            surfaceVariant = Color(0xFF40484C),
            onSurfaceVariant = Color(0xFFBFC8CD),
            surfaceContainerLowest = Color(0xFF0A0F12),
            surfaceContainerLow = Color(0xFF171C1F),
            surfaceContainer = Color(0xFF1B2023),
            surfaceContainerHigh = Color(0xFF252B2E),
            surfaceContainerHighest = Color(0xFF303639),
            outline = Color(0xFF899297),
            outlineVariant = Color(0xFF40484C)
        )
    }
}

private fun buildLightColorScheme(accent: AccentTheme): ColorScheme {
    return when (accent) {
        AccentTheme.DYNAMIC -> lightColorScheme(
            primary = Color(0xFF6750A4),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFEADDFF),
            onPrimaryContainer = Color(0xFF21005D),
            secondary = Color(0xFF625B71),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE8DEF8),
            onSecondaryContainer = Color(0xFF1D192B),
            tertiary = Color(0xFF006C47),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFA8F5CD),
            onTertiaryContainer = Color(0xFF002112),
            error = Color(0xFFB3261E),
            onError = Color.White,
            errorContainer = Color(0xFFF9DEDC),
            onErrorContainer = Color(0xFF410E0B),
            background = Color(0xFFFEF7FF),
            onBackground = Color(0xFF1D1B20),
            surface = Color(0xFFFEF7FF),
            onSurface = Color(0xFF1D1B20),
            surfaceVariant = Color(0xFFE7E0EC),
            onSurfaceVariant = Color(0xFF49454F),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF7F2FA),
            surfaceContainer = Color(0xFFF3EDF7),
            surfaceContainerHigh = Color(0xFFECE6F0),
            surfaceContainerHighest = Color(0xFFE6E0E9),
            outline = Color(0xFF79747E),
            outlineVariant = Color(0xFFCAC4D0)
        )
        AccentTheme.AMBER -> lightColorScheme(
            primary = Color(0xFF964900),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFDCC5),
            onPrimaryContainer = Color(0xFF311300),
            secondary = Color(0xFF755846),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFFFDCC5),
            onSecondaryContainer = Color(0xFF2B1709),
            tertiary = Color(0xFF006C47),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFA8F5CD),
            onTertiaryContainer = Color(0xFF002112),
            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = Color(0xFFFFF8F5),
            onBackground = Color(0xFF221A15),
            surface = Color(0xFFFFF8F5),
            onSurface = Color(0xFF221A15),
            surfaceVariant = Color(0xFFF4DED3),
            onSurfaceVariant = Color(0xFF52443C),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFF1EA),
            surfaceContainer = Color(0xFFF9EBE3),
            surfaceContainerHigh = Color(0xFFF3E5DD),
            surfaceContainerHighest = Color(0xFFEDE0D8),
            outline = Color(0xFF85736B),
            outlineVariant = Color(0xFFD7C2B7)
        )
        AccentTheme.RED -> lightColorScheme(
            primary = Color(0xFFB3261E),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFDAD6),
            onPrimaryContainer = Color(0xFF410002),
            secondary = Color(0xFF775653),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFFFDAD6),
            onSecondaryContainer = Color(0xFF2C1513),
            tertiary = Color(0xFF006C47),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFA8F5CD),
            onTertiaryContainer = Color(0xFF002112),
            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = Color(0xFFFFF8F7),
            onBackground = Color(0xFF231919),
            surface = Color(0xFFFFF8F7),
            onSurface = Color(0xFF231919),
            surfaceVariant = Color(0xFFF5DDDB),
            onSurfaceVariant = Color(0xFF534341),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFF0EF),
            surfaceContainer = Color(0xFFFCEAE9),
            surfaceContainerHigh = Color(0xFFF6E4E3),
            surfaceContainerHighest = Color(0xFFF0DEDD),
            outline = Color(0xFF857371),
            outlineVariant = Color(0xFFD8C2BF)
        )
        AccentTheme.BLUE -> lightColorScheme(
            primary = Color(0xFF1B5BB6),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD8E2FF),
            onPrimaryContainer = Color(0xFF001A41),
            secondary = Color(0xFF565E71),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFDBE2F9),
            onSecondaryContainer = Color(0xFF131B2C),
            tertiary = Color(0xFF006C47),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFA8F5CD),
            onTertiaryContainer = Color(0xFF002112),
            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = Color(0xFFFAF8FF),
            onBackground = Color(0xFF1A1B22),
            surface = Color(0xFFFAF8FF),
            onSurface = Color(0xFF1A1B22),
            surfaceVariant = Color(0xFFE1E2EC),
            onSurfaceVariant = Color(0xFF44474F),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF3F3FA),
            surfaceContainer = Color(0xFFEDEDF5),
            surfaceContainerHigh = Color(0xFFE7E7EF),
            surfaceContainerHighest = Color(0xFFE2E2EB),
            outline = Color(0xFF757780),
            outlineVariant = Color(0xFFC4C6D0)
        )
        AccentTheme.GREEN -> lightColorScheme(
            primary = Color(0xFF006D43),
            onPrimary = Color.White,
            primaryContainer = Color(0xFF96F8C0),
            onPrimaryContainer = Color(0xFF002111),
            secondary = Color(0xFF4E6354),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFD0E8D5),
            onSecondaryContainer = Color(0xFF0B1F14),
            tertiary = Color(0xFF006684),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFBEEAF9),
            onTertiaryContainer = Color(0xFF001F2A),
            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = Color(0xFFF6FBF4),
            onBackground = Color(0xFF181D19),
            surface = Color(0xFFF6FBF4),
            onSurface = Color(0xFF181D19),
            surfaceVariant = Color(0xFFDCE5DC),
            onSurfaceVariant = Color(0xFF404942),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF0F5EE),
            surfaceContainer = Color(0xFFEAEFE8),
            surfaceContainerHigh = Color(0xFFE5EAE3),
            surfaceContainerHighest = Color(0xFFDFE4DD),
            outline = Color(0xFF707971),
            outlineVariant = Color(0xFFC0C9C0)
        )
        AccentTheme.CYAN -> lightColorScheme(
            primary = Color(0xFF006684),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFBBEBFF),
            onPrimaryContainer = Color(0xFF001F2A),
            secondary = Color(0xFF4C626B),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFCFE6F0),
            onSecondaryContainer = Color(0xFF071E26),
            tertiary = Color(0xFF006C47),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFA8F5CD),
            onTertiaryContainer = Color(0xFF002112),
            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = Color(0xFFF5FAFD),
            onBackground = Color(0xFF171C1F),
            surface = Color(0xFFF5FAFD),
            onSurface = Color(0xFF171C1F),
            surfaceVariant = Color(0xFFDBE4E8),
            onSurfaceVariant = Color(0xFF40484C),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFEFF4F7),
            surfaceContainer = Color(0xFFEAEFF2),
            surfaceContainerHigh = Color(0xFFE4E9EC),
            surfaceContainerHighest = Color(0xFFDFE3E6),
            outline = Color(0xFF70787D),
            outlineVariant = Color(0xFFBFC8CD)
        )
    }
}

val WifiMotorShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WifiMotorTheme(
    darkTheme: Boolean = true,
    accentTheme: AccentTheme = AccentTheme.DYNAMIC,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val useDynamicWallpaper = accentTheme == AccentTheme.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = remember(darkTheme, accentTheme, useDynamicWallpaper) {
        when {
            useDynamicWallpaper && darkTheme -> dynamicDarkColorScheme(context)
            useDynamicWallpaper -> dynamicLightColorScheme(context)
            darkTheme -> buildDarkColorScheme(accentTheme)
            else -> buildLightColorScheme(accentTheme)
        }
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WifiMotorTypography,
        shapes = WifiMotorShapes,
        content = content
    )
}

@Composable
fun isCockpitDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f
