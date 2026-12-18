package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val KarthikShortsColorScheme = darkColorScheme(
    primary = ElectricCoral,
    onPrimary = CrispWhite,
    primaryContainer = Color(0xFF4A0E1B),
    onPrimaryContainer = Color(0xFFFFD6DF),
    secondary = SunsetAmber,
    onSecondary = AbyssBlack,
    secondaryContainer = Color(0xFF3E2410),
    onSecondaryContainer = Color(0xFFFFDFC4),
    tertiary = CyanPulse,
    onTertiary = AbyssBlack,
    tertiaryContainer = Color(0xFF0A323A),
    onTertiaryContainer = Color(0xFFC2F5FC),
    background = AbyssBlack,
    onBackground = CrispWhite,
    surface = ObsidianSurface,
    onSurface = CrispWhite,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = MutedZinc,
    surfaceContainerLowest = AbyssBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = GraphiteSurface,
    surfaceContainerHighest = Color(0xFF313140),
    outline = GlassBorder,
    outlineVariant = HairlineBorder,
    error = ErrorRose,
    onError = AbyssBlack,
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFFD6DE)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KarthikShortsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KarthikShortsColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
