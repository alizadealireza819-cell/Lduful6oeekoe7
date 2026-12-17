package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CosmicDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = SpaceVoid,
    primaryContainer = HullSurfaceElevated,
    onPrimaryContainer = NeonCyanSoft,
    secondary = NeonMagenta,
    onSecondary = StarlightWhite,
    secondaryContainer = ColorTokens.MagentaContainer,
    onSecondaryContainer = StarlightWhite,
    tertiary = SolarGold,
    onTertiary = SpaceVoid,
    background = SpaceVoid,
    onBackground = StarlightWhite,
    surface = NebulaDeep,
    onSurface = StarlightWhite,
    surfaceVariant = HullSurface,
    onSurfaceVariant = MistGray,
    outline = OutlineCosmic,
    error = CrimsonAlert,
    onError = StarlightWhite,
)

private object ColorTokens {
    val MagentaContainer = androidx.compose.ui.graphics.Color(0xFF4B1237)
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun NeonOrbitTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CosmicDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
