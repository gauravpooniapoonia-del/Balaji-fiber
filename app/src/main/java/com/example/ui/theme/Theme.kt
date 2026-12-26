package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class BalajiExtendedColors(
    val isDark: Boolean,
    val heroNavy: Color,
    val emeraldBg: Color,
    val emeraldText: Color,
    val emeraldBorder: Color,
    val amberBg: Color,
    val amberText: Color,
    val amberBorder: Color,
    val blueBg: Color,
    val blueText: Color,
    val blueBorder: Color,
    val roseBg: Color,
    val roseText: Color,
    val roseBorder: Color
)

private val LightExtendedColors = BalajiExtendedColors(
    isDark = false,
    heroNavy = NavyDeep,
    emeraldBg = EmeraldBgLight,
    emeraldText = EmeraldTextLight,
    emeraldBorder = EmeraldBorderLight,
    amberBg = AmberBgLight,
    amberText = AmberTextLight,
    amberBorder = AmberBorderLight,
    blueBg = BlueBgLight,
    blueText = BlueTextLight,
    blueBorder = BlueBorderLight,
    roseBg = RoseBgLight,
    roseText = RoseTextLight,
    roseBorder = RoseBorderLight
)

private val DarkExtendedColors = BalajiExtendedColors(
    isDark = true,
    heroNavy = Color(0xFF0A1733),
    emeraldBg = EmeraldBgDark,
    emeraldText = EmeraldTextDark,
    emeraldBorder = EmeraldBorderDark,
    amberBg = AmberBgDark,
    amberText = AmberTextDark,
    amberBorder = AmberBorderDark,
    blueBg = BlueBgDark,
    blueText = BlueTextDark,
    blueBorder = BlueBorderDark,
    roseBg = RoseBgDark,
    roseText = RoseTextDark,
    roseBorder = RoseBorderDark
)

val LocalBalajiColors = staticCompositionLocalOf { LightExtendedColors }

private val BalajiLightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = BlueBgLight,
    onPrimaryContainer = NavyDeep,
    secondary = NavyDeep,
    onSecondary = Color.White,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = NavyDeep,
    tertiary = SaffronAmber,
    onTertiary = Color(0xFF2E1A00),
    tertiaryContainer = AmberBgLight,
    onTertiaryContainer = AmberTextLight,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = Color(0xFFE2E9F5),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = StatusRose,
    onError = Color.White,
    errorContainer = RoseBgLight,
    onErrorContainer = RoseTextLight
)

private val BalajiDarkColorScheme = darkColorScheme(
    primary = CobaltBright,
    onPrimary = Color(0xFF061530),
    primaryContainer = BlueBgDark,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = CyanAccent,
    onSecondary = Color(0xFF02262E),
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkOnSurface,
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF2E1A00),
    tertiaryContainer = AmberBgDark,
    onTertiaryContainer = AmberTextDark,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF080E1A),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFFB7185),
    onError = Color(0xFF3B0B19),
    errorContainer = RoseBgDark,
    onErrorContainer = RoseTextDark
)

val BalajiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BalajiFiberTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BalajiDarkColorScheme else BalajiLightColorScheme
    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalBalajiColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BalajiTypography,
            shapes = BalajiShapes,
            content = content
        )
    }
}

object BalajiTheme {
    val extendedColors: BalajiExtendedColors
        @Composable get() = LocalBalajiColors.current
}
