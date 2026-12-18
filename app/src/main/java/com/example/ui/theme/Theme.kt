package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = CrimsonOnContainer,
    secondary = SlateSecondary,
    onSecondary = Color.White,
    secondaryContainer = OutlineSubtleLight,
    onSecondaryContainer = TextMainLight,
    tertiary = WhatsAppGreen,
    onTertiary = Color.White,
    background = AppBackgroundLight,
    onBackground = TextMainLight,
    surface = SurfaceCardLight,
    onSurface = TextMainLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = SlateMuted,
    outline = OutlineLight,
    outlineVariant = OutlineSubtleLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CrimsonPrimaryDark,
    onPrimary = CrimsonOnContainer,
    primaryContainer = CrimsonContainerDark,
    onPrimaryContainer = CrimsonContainer,
    secondary = SlateMuted,
    onSecondary = TextMainDark,
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = TextMainDark,
    tertiary = WhatsAppGreen,
    onTertiary = Color.White,
    background = AppBackgroundDark,
    onBackground = TextMainDark,
    surface = SurfaceCardDark,
    onSurface = TextMainDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextMutedDark,
    outline = OutlineDark,
    outlineVariant = SlateSecondary
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun CoverPageTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
