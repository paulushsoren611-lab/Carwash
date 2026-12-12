package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = CrispWhite,
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = AquaSecondary,
    onSecondary = CrispWhite,
    secondaryContainer = AquaContainer,
    onSecondaryContainer = OnAquaContainer,
    tertiary = WarmGold,
    onTertiary = CrispWhite,
    tertiaryContainer = WarmGoldContainer,
    onTertiaryContainer = OnWarmGoldContainer,
    background = SoftSurface,
    onBackground = SlateInk,
    surface = CrispWhite,
    onSurface = SlateInk,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = SlateMuted,
    outline = OutlineTeal,
    error = CrimsonError,
    onError = CrispWhite,
    errorContainer = CrimsonContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = OnTealPrimaryDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = OnTealContainerDark,
    secondary = TealBright,
    onSecondary = OnTealPrimaryDark,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = LightInkDark,
    tertiary = WarmGold,
    onTertiary = OnWarmGoldContainer,
    tertiaryContainer = OnWarmGoldContainer,
    onTertiaryContainer = WarmGoldContainer,
    background = DarkSurface,
    onBackground = LightInkDark,
    surface = DarkSurfaceContainer,
    onSurface = LightInkDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = MutedInkDark,
    outline = TealContainerDark,
    error = CrimsonError,
    onError = CrispWhite
)

val PmsShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PmsCarWashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PmsShapes,
        content = content
    )
}
