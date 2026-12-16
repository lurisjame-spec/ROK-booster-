package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ControlCenterColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color(0xFF030712),
    primaryContainer = Color(0xFF132240),
    onPrimaryContainer = CobaltBright,
    secondary = ElectricPurple,
    onSecondary = Color(0xFF090514),
    secondaryContainer = Color(0xFF1F1638),
    onSecondaryContainer = VioletPulse,
    tertiary = CyberCyan,
    onTertiary = Color(0xFF031117),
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
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RoKBoosterTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ControlCenterColorScheme,
        typography = AppTypography,
        shapes = TacticalShapes,
        content = content
    )
}
