package de.thm.mse.wise2627.skinsentry.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Nur helles Schema, Dynamic Color aus: Erscheinungsbild entspricht immer dem Mock.
val SkinSentryLightColorScheme = lightColorScheme(
    primary = Green,
    onPrimary = White,
    primaryContainer = GreenLight,
    onPrimaryContainer = GreenDark,
    secondary = GreenGrey,
    onSecondary = White,
    secondaryContainer = GreenLight,
    onSecondaryContainer = Green,
    tertiary = Blue,
    onTertiary = White,
    tertiaryContainer = BlueLight,
    onTertiaryContainer = Blue,
    background = Background,
    onBackground = GreenDark,
    surface = White,
    onSurface = GreenDark,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = GreenGrey,
    surfaceContainerLowest = White,
    surfaceContainerLow = White,
    surfaceContainer = White,
    surfaceContainerHigh = White,
    surfaceContainerHighest = White,
    outline = Outline,
    outlineVariant = OutlineVariant,
    error = Red,
    onError = White,
    errorContainer = RedLight,
    onErrorContainer = Red,
)

val SkinSentryShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

@Composable
fun SkinSentryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SkinSentryLightColorScheme,
        typography = SkinSentryTypography,
        shapes = SkinSentryShapes,
        content = content,
    )
}
