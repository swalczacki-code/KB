package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IndustrialDarkColorScheme = darkColorScheme(
    primary = WorkAmber,
    onPrimary = TextOnAccent,
    primaryContainer = WorkAmberContainer,
    onPrimaryContainer = WorkAmberBright,
    secondary = RestTeal,
    onSecondary = TextOnAccent,
    secondaryContainer = RestTealContainer,
    onSecondaryContainer = RestTeal,
    tertiary = CalisthenicsBlue,
    onTertiary = TextOnAccent,
    tertiaryContainer = CalisthenicsBlueContainer,
    onTertiaryContainer = CalisthenicsBlue,
    error = TransitionCrimson,
    onError = TextPrimary,
    errorContainer = TransitionCrimsonContainer,
    onErrorContainer = TransitionCrimsonBright,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = GraphiteCard,
    onSurface = TextPrimary,
    surfaceVariant = GraphiteElevated,
    onSurfaceVariant = TextSecondary,
    outline = GraphiteBorder,
    outlineVariant = GraphiteBorderBright
)

val HardStyleShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun HardStyleKBTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IndustrialDarkColorScheme,
        typography = HardStyleTypography,
        shapes = HardStyleShapes,
        content = content
    )
}
