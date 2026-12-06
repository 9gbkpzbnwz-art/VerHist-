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

private val VerHistLightColorScheme =
  lightColorScheme(
    primary = VerHistNavy,
    onPrimary = Color.White,
    primaryContainer = VerHistNavyLight,
    onPrimaryContainer = Color.White,
    secondary = VerHistGold,
    onSecondary = VerHistNavy,
    secondaryContainer = VerHistGoldContainer,
    onSecondaryContainer = VerHistGoldDark,
    tertiary = VerHistGreen,
    onTertiary = Color.White,
    tertiaryContainer = VerHistGreenContainer,
    onTertiaryContainer = VerHistGreen,
    background = VerHistCream,
    onBackground = VerHistInk,
    surface = VerHistPaper,
    onSurface = VerHistInk,
    surfaceVariant = VerHistSurfaceVariant,
    onSurfaceVariant = VerHistMuted,
    outline = VerHistLine,
    outlineVariant = VerHistLine,
    error = VerHistRed,
    onError = Color.White,
    errorContainer = VerHistRedContainer,
    onErrorContainer = VerHistRed,
  )

private val VerHistDarkColorScheme =
  darkColorScheme(
    primary = VerHistGold,
    onPrimary = VerHistNavy,
    primaryContainer = VerHistNavySurface,
    onPrimaryContainer = VerHistDarkInk,
    secondary = VerHistGold,
    onSecondary = VerHistNavy,
    secondaryContainer = VerHistDarkGoldContainer,
    onSecondaryContainer = VerHistGold,
    tertiary = Color(0xFF74B495),
    onTertiary = VerHistNavy,
    tertiaryContainer = Color(0xFF1F3B2E),
    onTertiaryContainer = Color(0xFFAAD8C0),
    background = VerHistDarkBg,
    onBackground = VerHistDarkInk,
    surface = VerHistDarkSurface,
    onSurface = VerHistDarkInk,
    surfaceVariant = VerHistDarkSurfaceVariant,
    onSurfaceVariant = VerHistDarkMuted,
    outline = VerHistDarkLine,
    outlineVariant = VerHistDarkLine,
    error = Color(0xFFE07D73),
    onError = VerHistNavy,
    errorContainer = Color(0xFF4B2420),
    onErrorContainer = Color(0xFFF6BCB6),
  )

val VerHistShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun VerHistTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) VerHistDarkColorScheme else VerHistLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = VerHistTypography,
    shapes = VerHistShapes,
    content = content,
  )
}
