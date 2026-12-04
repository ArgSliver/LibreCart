package com.librecart.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.librecart.app.data.prefs.AppThemeId

private val LightDefault = lightColorScheme(
    primary = Color(0xFF2D6A4F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB7E4C7),
    onPrimaryContainer = Color(0xFF081C15),
    secondary = Color(0xFF40916C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD8F3DC),
    onSecondaryContainer = Color(0xFF1B4332),
    tertiary = Color(0xFF1D6FA5),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF7FAF8),
    onBackground = Color(0xFF161D19),
    surface = Color(0xFFF7FAF8),
    onSurface = Color(0xFF161D19),
    surfaceVariant = Color(0xFFE2ECE6),
    onSurfaceVariant = Color(0xFF404943),
    outline = Color(0xFF707973)
)

private val DarkDefault = darkColorScheme(
    primary = Color(0xFF74C69D),
    onPrimary = Color(0xFF081C15),
    primaryContainer = Color(0xFF1B4332),
    onPrimaryContainer = Color(0xFFD8F3DC),
    secondary = Color(0xFF95D5B2),
    onSecondary = Color(0xFF0B291E),
    secondaryContainer = Color(0xFF244C3B),
    onSecondaryContainer = Color(0xFFD8F3DC),
    tertiary = Color(0xFF7CC4FA),
    onTertiary = Color(0xFF062C43),
    background = Color(0xFF101512),
    onBackground = Color(0xFFE1E8E3),
    surface = Color(0xFF101512),
    onSurface = Color(0xFFE1E8E3),
    surfaceVariant = Color(0xFF1D2621),
    onSurfaceVariant = Color(0xFFBEC9C2),
    outline = Color(0xFF88938C)
)

private val AmoledBlack = darkColorScheme(
    primary = Color(0xFF74C69D),
    onPrimary = Color(0xFF001A0F),
    primaryContainer = Color(0xFF133325),
    onPrimaryContainer = Color(0xFFD8F3DC),
    secondary = Color(0xFF95D5B2),
    onSecondary = Color(0xFF001F14),
    secondaryContainer = Color(0xFF14241C),
    onSecondaryContainer = Color(0xFFD8F3DC),
    tertiary = Color(0xFF7CC4FA),
    onTertiary = Color(0xFF001F33),
    background = Color(0xFF000000),
    onBackground = Color(0xFFECEFEF),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFECEFEF),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0A0D0B),
    surfaceContainer = Color(0xFF111513),
    surfaceContainerHigh = Color(0xFF181D1A),
    surfaceContainerHighest = Color(0xFF202622),
    surfaceVariant = Color(0xFF141916),
    onSurfaceVariant = Color(0xFFB8C4BC),
    outline = Color(0xFF606D65)
)

private val CatppuccinLatte = lightColorScheme(
    primary = Color(0xFF8839EF), // Mauve
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE5D4FC),
    onPrimaryContainer = Color(0xFF2D0B5A),
    secondary = Color(0xFF40A02B), // Green
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD3EECD),
    onSecondaryContainer = Color(0xFF13380C),
    tertiary = Color(0xFF1E66F5), // Blue
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFEFF1F5), // Base
    onBackground = Color(0xFF4C4F69), // Text
    surface = Color(0xFFEFF1F5),
    onSurface = Color(0xFF4C4F69),
    surfaceVariant = Color(0xFFE6E9EF), // Mantle
    onSurfaceVariant = Color(0xFF5C5F77),
    outline = Color(0xFF9CA0B0)
)

private val CatppuccinFrappe = darkColorScheme(
    primary = Color(0xFFCA9EE6), // Mauve
    onPrimary = Color(0xFF232634),
    primaryContainer = Color(0xFF48385E),
    onPrimaryContainer = Color(0xFFF0E0FA),
    secondary = Color(0xFFA6D189), // Green
    onSecondary = Color(0xFF1E2A1A),
    secondaryContainer = Color(0xFF394B37),
    onSecondaryContainer = Color(0xFFE1F3D6),
    tertiary = Color(0xFF8CAAEE), // Blue
    onTertiary = Color(0xFF1E2336),
    background = Color(0xFF303446), // Base
    onBackground = Color(0xFFC6D0F5), // Text
    surface = Color(0xFF303446),
    onSurface = Color(0xFFC6D0F5),
    surfaceVariant = Color(0xFF414559), // Surface0
    onSurfaceVariant = Color(0xFFB5BFE2),
    outline = Color(0xFF737994)
)

private val CatppuccinMacchiato = darkColorScheme(
    primary = Color(0xFFC6A0F6), // Mauve
    onPrimary = Color(0xFF1E2030),
    primaryContainer = Color(0xFF433362),
    onPrimaryContainer = Color(0xFFEDE0FC),
    secondary = Color(0xFFA6DA95), // Green
    onSecondary = Color(0xFF1A2918),
    secondaryContainer = Color(0xFF324832),
    onSecondaryContainer = Color(0xFFDDF5D5),
    tertiary = Color(0xFF8AADF4), // Blue
    onTertiary = Color(0xFF182038),
    background = Color(0xFF24273A), // Base
    onBackground = Color(0xFFCAD3F5), // Text
    surface = Color(0xFF24273A),
    onSurface = Color(0xFFCAD3F5),
    surfaceVariant = Color(0xFF363A4F), // Surface0
    onSurfaceVariant = Color(0xFFB8C0E0),
    outline = Color(0xFF6E738D)
)

private val CatppuccinMocha = darkColorScheme(
    primary = Color(0xFFCBA6F7), // Mauve
    onPrimary = Color(0xFF11111B),
    primaryContainer = Color(0xFF3B2E58),
    onPrimaryContainer = Color(0xFFF0E4FD),
    secondary = Color(0xFFA6E3A1), // Green
    onSecondary = Color(0xFF11111B),
    secondaryContainer = Color(0xFF2A4230),
    onSecondaryContainer = Color(0xFFDFF7DD),
    tertiary = Color(0xFF89B4FA), // Blue
    onTertiary = Color(0xFF11111B),
    background = Color(0xFF1E1E2E), // Base
    onBackground = Color(0xFFCDD6F4), // Text
    surface = Color(0xFF1E1E2E),
    onSurface = Color(0xFFCDD6F4),
    surfaceVariant = Color(0xFF313244), // Surface0
    onSurfaceVariant = Color(0xFFBAC2DE),
    outline = Color(0xFF6C7086)
)

private val NordTheme = darkColorScheme(
    primary = Color(0xFF88C0D0), // Frost
    onPrimary = Color(0xFF1C242B),
    primaryContainer = Color(0xFF2E4352),
    onPrimaryContainer = Color(0xFFD8F0F6),
    secondary = Color(0xFFA3BE8C), // Aurora Green
    onSecondary = Color(0xFF1F281A),
    secondaryContainer = Color(0xFF364533),
    onSecondaryContainer = Color(0xFFE0EED4),
    tertiary = Color(0xFF81A1C1),
    onTertiary = Color(0xFF1B232D),
    background = Color(0xFF2E3440),
    onBackground = Color(0xFFECEFF4),
    surface = Color(0xFF2E3440),
    onSurface = Color(0xFFECEFF4),
    surfaceVariant = Color(0xFF3B4252),
    onSurfaceVariant = Color(0xFFD8DEE9),
    outline = Color(0xFF616E88)
)

private val GruvboxDark = darkColorScheme(
    primary = Color(0xFFB8BB26), // Green
    onPrimary = Color(0xFF1D2021),
    primaryContainer = Color(0xFF474919),
    onPrimaryContainer = Color(0xFFEBEDB4),
    secondary = Color(0xFFFABD2F), // Yellow
    onSecondary = Color(0xFF282828),
    secondaryContainer = Color(0xFF574418),
    onSecondaryContainer = Color(0xFFFDE6A8),
    tertiary = Color(0xFF83A598), // Aqua
    onTertiary = Color(0xFF1D2021),
    background = Color(0xFF282828),
    onBackground = Color(0xFFEBDBB2),
    surface = Color(0xFF282828),
    onSurface = Color(0xFFEBDBB2),
    surfaceVariant = Color(0xFF3C3836),
    onSurfaceVariant = Color(0xFFD5C4A1),
    outline = Color(0xFF7C6F64)
)

private val DraculaTheme = darkColorScheme(
    primary = Color(0xFFBD93F9), // Purple
    onPrimary = Color(0xFF1E1F29),
    primaryContainer = Color(0xFF423462),
    onPrimaryContainer = Color(0xFFECE0FE),
    secondary = Color(0xFF50FA7B), // Green
    onSecondary = Color(0xFF12281A),
    secondaryContainer = Color(0xFF244A34),
    onSecondaryContainer = Color(0xFFC9FCD6),
    tertiary = Color(0xFF8BE9FD), // Cyan
    onTertiary = Color(0xFF12262B),
    background = Color(0xFF282A36),
    onBackground = Color(0xFFF8F8F2),
    surface = Color(0xFF282A36),
    onSurface = Color(0xFFF8F8F2),
    surfaceVariant = Color(0xFF383A4B),
    onSurfaceVariant = Color(0xFFD6D6E4),
    outline = Color(0xFF6272A4)
)

private val TokyoNightTheme = darkColorScheme(
    primary = Color(0xFF7AA2F7), // Blue
    onPrimary = Color(0xFF11131D),
    primaryContainer = Color(0xFF253459),
    onPrimaryContainer = Color(0xFFD8E4FE),
    secondary = Color(0xFF9ECE6A), // Green
    onSecondary = Color(0xFF131D0F),
    secondaryContainer = Color(0xFF2C3E22),
    onSecondaryContainer = Color(0xFFE0F1CC),
    tertiary = Color(0xFFBB9AF7), // Purple
    onTertiary = Color(0xFF171224),
    background = Color(0xFF1A1B26),
    onBackground = Color(0xFFC0CAF5),
    surface = Color(0xFF1A1B26),
    onSurface = Color(0xFFC0CAF5),
    surfaceVariant = Color(0xFF24283B),
    onSurfaceVariant = Color(0xFFA9B1D6),
    outline = Color(0xFF565F89)
)

fun applyCustomAccent(scheme: ColorScheme, accent: Color, isDark: Boolean): ColorScheme {
    val onAccent = if (accent.luminance() > 0.5f) Color(0xFF111111) else Color(0xFFFFFFFF)
    val container = if (isDark) {
        Color(
            red = accent.red * 0.30f + 0.06f,
            green = accent.green * 0.30f + 0.06f,
            blue = accent.blue * 0.30f + 0.06f,
            alpha = 1f
        )
    } else {
        Color(
            red = accent.red * 0.22f + 0.78f,
            green = accent.green * 0.22f + 0.78f,
            blue = accent.blue * 0.22f + 0.78f,
            alpha = 1f
        )
    }
    val onContainer = if (isDark) {
        Color(
            red = accent.red * 0.35f + 0.65f,
            green = accent.green * 0.35f + 0.65f,
            blue = accent.blue * 0.35f + 0.65f,
            alpha = 1f
        )
    } else {
        Color(
            red = accent.red * 0.35f,
            green = accent.green * 0.35f,
            blue = accent.blue * 0.35f,
            alpha = 1f
        )
    }
    return scheme.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = container,
        onPrimaryContainer = onContainer
    )
}

@Composable
fun LibreCartTheme(
    themeId: AppThemeId = AppThemeId.DEVICE,
    customAccentArgb: Long? = null,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val context = LocalContext.current

    val isDark = themeId.isDark ?: systemDark

    val baseScheme = when (themeId) {
        AppThemeId.DEVICE -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (systemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (systemDark) DarkDefault else LightDefault
            }
        }
        AppThemeId.LIGHT -> LightDefault
        AppThemeId.DARK -> DarkDefault
        AppThemeId.AMOLED -> AmoledBlack
        AppThemeId.CATPPUCCIN_LATTE -> CatppuccinLatte
        AppThemeId.CATPPUCCIN_FRAPPE -> CatppuccinFrappe
        AppThemeId.CATPPUCCIN_MACCHIATO -> CatppuccinMacchiato
        AppThemeId.CATPPUCCIN_MOCHA -> CatppuccinMocha
        AppThemeId.NORD -> NordTheme
        AppThemeId.GRUVBOX_DARK -> GruvboxDark
        AppThemeId.DRACULA -> DraculaTheme
        AppThemeId.TOKYO_NIGHT -> TokyoNightTheme
    }

    val colorScheme = if (customAccentArgb != null) {
        applyCustomAccent(baseScheme, Color(customAccentArgb.toInt()), isDark)
    } else {
        baseScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
