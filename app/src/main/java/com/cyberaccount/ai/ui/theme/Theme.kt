package com.cyberaccount.ai.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TerminalColorPalette = darkColorScheme(
    primary = CyberColors.PrimaryNeonGreen,
    onPrimary = CyberColors.Background,
    secondary = CyberColors.SecondaryGreen,
    onSecondary = CyberColors.Background,
    tertiary = CyberColors.TerminalText,
    background = CyberColors.Background,
    onBackground = CyberColors.TerminalText,
    surface = CyberColors.PanelBackground,
    onSurface = CyberColors.TerminalText,
    surfaceVariant = CyberColors.ElevatedPanel,
    onSurfaceVariant = CyberColors.SecondaryGreen,
    outline = CyberColors.BorderGreen,
    outlineVariant = CyberColors.MutedGreen,
    error = CyberColors.ErrorRed,
    onError = CyberColors.Background
)

private val TerminalSharpShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(2.dp),
    extraLarge = RoundedCornerShape(2.dp)
)

@Composable
fun CyberAccountAiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TerminalColorPalette,
        typography = CyberTypography,
        shapes = TerminalSharpShapes,
        content = content
    )
}
