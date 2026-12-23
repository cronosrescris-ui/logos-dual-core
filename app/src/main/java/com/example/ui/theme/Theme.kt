package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LogosDarkScheme = darkColorScheme(
    primary = SymmetricCyan,
    onPrimary = VoidBackground,
    primaryContainer = SymmetricCyanDim,
    onPrimaryContainer = SymmetricCyan,
    secondary = SovereignGold,
    onSecondary = VoidBackground,
    secondaryContainer = SovereignGoldDim,
    onSecondaryContainer = SovereignGold,
    tertiary = AsymmetricMagenta,
    onTertiary = VoidBackground,
    tertiaryContainer = AsymmetricMagentaDim,
    onTertiaryContainer = AsymmetricMagenta,
    background = VoidBackground,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VoidBackground,
    surfaceContainerLow = SurfaceDeep,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = HairlineBorder,
    outline = HairlineBorder,
    outlineVariant = HairlineBright,
    error = BreachCrimson,
    onError = VoidBackground,
    errorContainer = BreachCrimsonDim,
    onErrorContainer = BreachCrimson
)

private val LogosShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun LogosDualTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LogosDarkScheme,
        typography = LogosTypography,
        shapes = LogosShapes,
        content = content
    )
}
