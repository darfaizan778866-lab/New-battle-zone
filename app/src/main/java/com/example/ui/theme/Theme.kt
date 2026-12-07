package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BattlezoneDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = NeonCyanDark,
    onPrimaryContainer = NeonCyan,
    secondary = ElectricViolet,
    onSecondary = TextPrimary,
    secondaryContainer = ElectricVioletDark,
    onSecondaryContainer = ElectricViolet,
    tertiary = SolarAmber,
    onTertiary = ObsidianVoid,
    tertiaryContainer = SolarAmberDark,
    onTertiaryContainer = SolarAmber,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = CarbonSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = TextSecondary,
    outline = BorderSlate,
    outlineVariant = Color(0xFF1F2740),
    error = CrimsonPulse,
    onError = TextPrimary,
    errorContainer = CrimsonPulseDark,
    onErrorContainer = CrimsonPulse,
)

private val BattlezoneShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BattlezoneTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = BattlezoneDarkColorScheme,
        typography = BattlezoneTypography,
        shapes = BattlezoneShapes,
        content = content,
    )
}
