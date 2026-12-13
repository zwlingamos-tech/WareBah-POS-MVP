package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val WareBahLightColorScheme = lightColorScheme(
    primary = WareBahNavy,
    onPrimary = Color.White,
    primaryContainer = WareBahSkyContainer,
    onPrimaryContainer = WareBahOnSkyContainer,
    secondary = WareBahOrange,
    onSecondary = Color.White,
    secondaryContainer = WareBahOrangeContainer,
    onSecondaryContainer = WareBahOnOrangeContainer,
    tertiary = WareBahOceanBlue,
    onTertiary = Color.White,
    tertiaryContainer = WareBahSkyContainer,
    onTertiaryContainer = WareBahNavy,
    background = IosGroupedBackground,
    onBackground = DeepSlateInk,
    surface = IosGroupedBackground,
    onSurface = DeepSlateInk,
    surfaceVariant = IosSearchFill,
    onSurfaceVariant = IosSecondaryGray,
    surfaceContainerLowest = PureWhiteCard,
    surfaceContainerLow = Color(0xFFF9F9FB),
    surfaceContainer = IosSearchFill,
    outline = IosBarHairline,
    outlineVariant = IosHairlineBorder,
    error = CrimsonAlert,
    onError = Color.White,
    errorContainer = CrimsonAlertContainer,
    onErrorContainer = CrimsonAlert
)

val WareBahShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun WareBahTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WareBahLightColorScheme,
        typography = WareBahTypography,
        shapes = WareBahShapes,
        content = content
    )
}
