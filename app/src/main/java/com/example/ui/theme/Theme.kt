package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class KeyAiSemanticColors(
  val activeBadgeBg: Color,
  val activeBadgeFg: Color,
  val activeDot: Color,
  val warningBadgeBg: Color,
  val warningBadgeFg: Color,
  val warningDot: Color,
  val codeBlockBg: Color,
)

val LocalKeyAiColors = staticCompositionLocalOf {
  KeyAiSemanticColors(
    activeBadgeBg = EmeraldContainerLight,
    activeBadgeFg = OnEmeraldContainerLight,
    activeDot = EmeraldActiveLight,
    warningBadgeBg = AmberContainerLight,
    warningBadgeFg = OnAmberContainerLight,
    warningDot = AmberAccentLight,
    codeBlockBg = LightSurfaceVariant,
  )
}

private val LightColorScheme =
  lightColorScheme(
    primary = CobaltPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = OnCobaltContainerLight,
    secondary = AmberAccentLight,
    onSecondary = Color.White,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = OnAmberContainerLight,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = CobaltPrimaryDark,
    onPrimary = Color(0xFF081448),
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = OnCobaltContainerDark,
    secondary = AmberAccentDark,
    onSecondary = Color(0xFF2E1E00),
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = OnAmberContainerDark,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = ErrorDark,
    onError = Color(0xFF450A0A),
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
  )

private val KeyAiShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun KeyAiTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors =
    if (darkTheme) {
      KeyAiSemanticColors(
        activeBadgeBg = EmeraldContainerDark,
        activeBadgeFg = OnEmeraldContainerDark,
        activeDot = EmeraldActiveDark,
        warningBadgeBg = AmberContainerDark,
        warningBadgeFg = OnAmberContainerDark,
        warningDot = AmberAccentDark,
        codeBlockBg = Color(0xFF111621),
      )
    } else {
      KeyAiSemanticColors(
        activeBadgeBg = EmeraldContainerLight,
        activeBadgeFg = OnEmeraldContainerLight,
        activeDot = EmeraldActiveLight,
        warningBadgeBg = AmberContainerLight,
        warningBadgeFg = OnAmberContainerLight,
        warningDot = AmberAccentLight,
        codeBlockBg = Color(0xFFF4F2EC),
      )
    }

  CompositionLocalProvider(LocalKeyAiColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = KeyAiTypography,
      shapes = KeyAiShapes,
      content = content,
    )
  }
}
