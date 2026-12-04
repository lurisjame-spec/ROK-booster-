package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LuxuryAtelierColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBg,
    primaryContainer = ObsidianSurfaceHigh,
    onPrimaryContainer = ChampagneGold,
    secondary = BurnishedBronze,
    onSecondary = ObsidianBg,
    secondaryContainer = Color(0xFF231D15),
    onSecondaryContainer = ChampagneGold,
    tertiary = PlatinumIvory,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    outline = GlassBorderSoft,
    outlineVariant = GlassDivider,
    error = CrimsonAlert,
    onError = TextPrimary
)

val TacticalShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RoKBoosterTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LuxuryAtelierColorScheme,
        typography = AppTypography,
        shapes = TacticalShapes,
        content = content
    )
}
