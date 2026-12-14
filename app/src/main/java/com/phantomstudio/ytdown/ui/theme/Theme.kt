package com.phantomstudio.ytdown.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phantomstudio.ytdown.R

/*
 * YT Downloader design language
 * -----------------------------
 * AMOLED black canvas with a warm coral accent and a vinyl / waveform motif.
 * A light "paper" palette mirrors the same tokens when the user picks it.
 */

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

// Palette tokens ------------------------------------------------------------
private data class AppPalette(
    val ink: Color,
    val carbon: Color,
    val graphite: Color,
    val slate: Color,
    val smoke: Color,
    val mist: Color,
    val paper: Color,
    val coral: Color,
    val coralSoft: Color,
    val crimson: Color,
    val brandRed: Color,
    val rose: Color,
    val peach: Color,
    val flame: Color,
    val plum: Color,
    val hairline: Color
)

private val DarkPalette = AppPalette(
    ink = Color(0xFF08080A),
    carbon = Color(0xFF121215),
    graphite = Color(0xFF1A1A1F),
    slate = Color(0xFF232329),
    smoke = Color(0xFF2E2E35),
    mist = Color(0xFF9C99A1),
    paper = Color(0xFFF5F3F2),
    coral = Color(0xFFFF5263),
    coralSoft = Color(0xFFFF8B95),
    crimson = Color(0xFFD91E40),
    brandRed = Color(0xFFF1283E),
    rose = Color(0xFF351017),
    peach = Color(0xFFFFB48E),
    flame = Color(0xFFFF5F5F),
    plum = Color(0xFFD91E44),
    hairline = Color(0x0FFFFFFF)
)

private val LightPalette = AppPalette(
    ink = Color(0xFFF5F2EF),
    carbon = Color(0xFFFFFFFF),
    graphite = Color(0xFFEFEAE5),
    slate = Color(0xFFE4DCD5),
    smoke = Color(0xFFD6CDC4),
    mist = Color(0xFF6F6874),
    paper = Color(0xFF17151A),
    coral = Color(0xFFDD1F44),
    coralSoft = Color(0xFFB0122F),
    crimson = Color(0xFFC2173A),
    brandRed = Color(0xFFF1283E),
    rose = Color(0xFFFBE3E7),
    peach = Color(0xFFE8825B),
    flame = Color(0xFFE44A3A),
    plum = Color(0xFFB3123C),
    hairline = Color(0x14000000)
)

// Reading these in composition tracks the active palette, so switching the
// theme recomposes every screen that uses them.
private var activePalette by mutableStateOf(DarkPalette)

// Core palette -------------------------------------------------------------
val Ink: Color get() = activePalette.ink
val Carbon: Color get() = activePalette.carbon
val Graphite: Color get() = activePalette.graphite
val Slate: Color get() = activePalette.slate
val Smoke: Color get() = activePalette.smoke
val Mist: Color get() = activePalette.mist
val Paper: Color get() = activePalette.paper
val Coral: Color get() = activePalette.coral
val CoralSoft: Color get() = activePalette.coralSoft
val Crimson: Color get() = activePalette.crimson
val BrandRed: Color get() = activePalette.brandRed
val Rose: Color get() = activePalette.rose
val Peach: Color get() = activePalette.peach
val Flame: Color get() = activePalette.flame
val Plum: Color get() = activePalette.plum
val Hairline: Color get() = activePalette.hairline

/** True while the dark palette is active (used by artwork-heavy screens). */
val IsDarkTheme: Boolean get() = activePalette === DarkPalette

val HeroGradient: List<Color> get() = listOf(Peach, Flame, Plum)
val ActionGradient: List<Color> get() = listOf(Color(0xFFE11D48), Coral)

// Typography ---------------------------------------------------------------
val SpaceGrotesk = FontFamily(
    Font(R.font.space_grotesk_400, FontWeight.Normal),
    Font(R.font.space_grotesk_500, FontWeight.Medium),
    Font(R.font.space_grotesk_600, FontWeight.SemiBold),
    Font(R.font.space_grotesk_700, FontWeight.Bold)
)

val Manrope = FontFamily(
    Font(R.font.manrope_400, FontWeight.Normal),
    Font(R.font.manrope_500, FontWeight.Medium),
    Font(R.font.manrope_600, FontWeight.SemiBold),
    Font(R.font.manrope_700, FontWeight.Bold),
    Font(R.font.manrope_800, FontWeight.ExtraBold)
)

private val BaseTypography = Typography()

private val AppTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, letterSpacing = (-2).sp),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, letterSpacing = (-1.5).sp),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp),
    headlineMedium = BaseTypography.headlineMedium.copy(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    headlineSmall = BaseTypography.headlineSmall.copy(fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.4).sp),
    titleMedium = BaseTypography.titleMedium.copy(fontFamily = Manrope, fontWeight = FontWeight.SemiBold),
    titleSmall = BaseTypography.titleSmall.copy(fontFamily = Manrope, fontWeight = FontWeight.SemiBold),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = Manrope),
    bodyMedium = BaseTypography.bodyMedium.copy(fontFamily = Manrope),
    bodySmall = BaseTypography.bodySmall.copy(fontFamily = Manrope),
    labelLarge = BaseTypography.labelLarge.copy(fontFamily = Manrope, fontWeight = FontWeight.Bold),
    labelMedium = BaseTypography.labelMedium.copy(fontFamily = Manrope, fontWeight = FontWeight.SemiBold),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = Manrope, fontWeight = FontWeight.Medium)
)

// Color schemes -------------------------------------------------------------
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF5263),
    onPrimary = Color(0xFF1E0709),
    primaryContainer = Color(0xFF351017),
    onPrimaryContainer = Color(0xFFFF8B95),
    inversePrimary = Color(0xFFD91E40),
    secondary = Color(0xFFFFB48E),
    onSecondary = Color(0xFF2A1408),
    secondaryContainer = Color(0xFF2C1A13),
    onSecondaryContainer = Color(0xFFFFD7C3),
    tertiary = Color(0xFFE9C46A),
    onTertiary = Color(0xFF241A00),
    background = Color(0xFF08080A),
    onBackground = Color(0xFFF5F3F2),
    surface = Color(0xFF121215),
    onSurface = Color(0xFFF5F3F2),
    surfaceVariant = Color(0xFF1A1A1F),
    onSurfaceVariant = Color(0xFF9C99A1),
    surfaceTint = Color(0xFFFF5263),
    inverseSurface = Color(0xFFF5F3F2),
    inverseOnSurface = Color(0xFF08080A),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF2B0505),
    errorContainer = Color(0xFF3B0B0B),
    onErrorContainer = Color(0xFFFFB4AB),
    outline = Color(0xFF2E2E35),
    outlineVariant = Color(0xFF1F1F24),
    scrim = Color.Black,
    surfaceBright = Color(0xFF2C2C33),
    surfaceDim = Color(0xFF08080A),
    surfaceContainerLowest = Color(0xFF050506),
    surfaceContainerLow = Color(0xFF0E0E11),
    surfaceContainer = Color(0xFF121215),
    surfaceContainerHigh = Color(0xFF1A1A1F),
    surfaceContainerHighest = Color(0xFF232329)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFDD1F44),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFBE3E7),
    onPrimaryContainer = Color(0xFF8A0F26),
    inversePrimary = Color(0xFFC2173A),
    secondary = Color(0xFFE8825B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE9DD),
    onSecondaryContainer = Color(0xFF5A2A12),
    tertiary = Color(0xFF8A6115),
    onTertiary = Color.White,
    background = Color(0xFFF5F2EF),
    onBackground = Color(0xFF17151A),
    surface = Color.White,
    onSurface = Color(0xFF17151A),
    surfaceVariant = Color(0xFFEFEAE5),
    onSurfaceVariant = Color(0xFF6F6874),
    surfaceTint = Color(0xFFDD1F44),
    inverseSurface = Color(0xFF17151A),
    inverseOnSurface = Color(0xFFF5F2EF),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF8C1D18),
    outline = Color(0xFFD6CDC4),
    outlineVariant = Color(0xFFE7E1DB),
    scrim = Color.Black,
    surfaceBright = Color.White,
    surfaceDim = Color(0xFFE9E3DE),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAF7F4),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF3EEE9),
    surfaceContainerHighest = Color(0xFFE9E3DD)
)

/**
 * Applies the selected theme mode. [ThemeMode.SYSTEM] follows the device.
 */
@Composable
fun YTDownloaderTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val palette = if (dark) DarkPalette else LightPalette
    if (activePalette !== palette) {
        activePalette = palette
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColorScheme else LightColorScheme,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(30.dp)
        ),
        typography = AppTypography,
        content = content
    )
}
