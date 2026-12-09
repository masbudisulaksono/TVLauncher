package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NurBoxDarkColorScheme = darkColorScheme(
    primary = WarmGold,
    onPrimary = DeepObsidian,
    primaryContainer = GoldContainer,
    onPrimaryContainer = SoftGold,
    secondary = MintEmerald,
    onSecondary = DeepObsidian,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = MintEmerald,
    tertiary = SkyTeal,
    onTertiary = DeepObsidian,
    background = DeepObsidian,
    onBackground = TextPrimary,
    surface = DeepEmeraldSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedEmerald,
    onSurfaceVariant = TextSecondary,
    outline = SubtleBorder,
    error = AlertCoral,
    onError = DeepObsidian
)

private val NurBoxShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NurBoxTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NurBoxDarkColorScheme,
        typography = NurBoxTypography,
        shapes = NurBoxShapes,
        content = content
    )
}
