package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RoadSafeDarkColorScheme = darkColorScheme(
    primary = EmergencyRed,
    onPrimary = PureWhite,
    primaryContainer = EmergencyRedContainer,
    onPrimaryContainer = EmergencyRedSoft,
    secondary = TelemetryCyan,
    onSecondary = NavyDeep,
    secondaryContainer = TelemetryCyanContainer,
    onSecondaryContainer = CrispOffWhite,
    tertiary = SafeEmerald,
    onTertiary = NavyDeep,
    tertiaryContainer = SafeEmeraldContainer,
    onTertiaryContainer = SafeEmerald,
    background = NavyPrimary,
    onBackground = CrispOffWhite,
    surface = NavySurface,
    onSurface = CrispOffWhite,
    surfaceVariant = NavySurfaceVariant,
    onSurfaceVariant = SlateLight,
    surfaceContainerLowest = NavyDeep,
    surfaceContainerLow = NavyPrimary,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavySurfaceVariant,
    surfaceContainerHighest = Color(0xFF21375F),
    outline = NavyOutline,
    outlineVariant = NavyOutlineSubtle,
    error = SevereCrimson,
    onError = PureWhite,
    errorContainer = SevereCrimsonContainer,
    onErrorContainer = EmergencyRedSoft
)

private val RoadSafeLightColorScheme = lightColorScheme(
    primary = EmergencyRedDark,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = EmergencyRedDark,
    secondary = NavyPrimary,
    onSecondary = PureWhite,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = NavyPrimary,
    tertiary = SafeEmerald,
    onTertiary = PureWhite,
    background = LightBackground,
    onBackground = NavyPrimary,
    surface = LightSurface,
    onSurface = NavyPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = NavySurfaceVariant,
    outline = LightOutline,
    error = EmergencyRed,
    onError = PureWhite
)

private val RoadSafeShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RoadSafeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RoadSafeDarkColorScheme else RoadSafeLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = RoadSafeShapes,
        content = content
    )
}
