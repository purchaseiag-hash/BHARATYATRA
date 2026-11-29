package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = DarkSaffronPrimary,
    onPrimary = DarkSaffronOnPrimary,
    primaryContainer = DarkSaffronContainer,
    onPrimaryContainer = DarkSaffronOnContainer,
    secondary = DarkPeacock,
    onSecondary = DarkPeacockOnSecondary,
    secondaryContainer = DarkPeacockContainer,
    onSecondaryContainer = DarkPeacockOnContainer,
    tertiary = DarkMarigold,
    tertiaryContainer = DarkMarigoldContainer,
    background = DarkSurface,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = DarkOnSurface,
    onSurface = DarkOnSurface
)

private val LightColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = SaffronOnPrimary,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = SaffronOnContainer,
    secondary = PeacockTeal,
    onSecondary = PeacockOnSecondary,
    secondaryContainer = PeacockContainer,
    onSecondaryContainer = PeacockOnContainer,
    tertiary = MarigoldTertiary,
    onTertiary = MarigoldOnTertiary,
    tertiaryContainer = MarigoldContainer,
    onTertiaryContainer = MarigoldOnContainer,
    background = WarmSandBackground,
    surface = WarmSandSurface,
    surfaceVariant = WarmSandSurfaceVariant,
    onBackground = EspressoInk,
    onSurface = EspressoInk,
    onSurfaceVariant = MutedStone,
    outline = SubtleBorder,
    error = RubyAlert,
    errorContainer = RubyContainer
)

private val BharatYatraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BharatYatraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = BharatYatraShapes,
        content = content
    )
}
