package com.example.misenotes.ui.theme

import androidx.compose.ui.graphics.lerp
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** Neutral palette used by the dark theme; the accents are the same for every variant. */
enum class DarkVariant(internal val neutrals: DarkNeutrals) {
  GRAPHITE(GraphiteNeutrals),
  MIDNIGHT(MidnightNeutrals),
  OLED(OledNeutrals),
  STONE(StoneNeutrals),
  TERRACOTTA(TerracottaNeutrals),
}

private val LightColorScheme = lightColorScheme(
  primary = LightPrimary,
  onPrimary = LightOnPrimary,
  primaryContainer = LightPrimaryContainer,
  onPrimaryContainer = LightOnPrimaryContainer,
  inversePrimary = LightInversePrimary,
  secondary = LightSecondary,
  onSecondary = LightOnSecondary,
  secondaryContainer = LightSecondaryContainer,
  onSecondaryContainer = LightOnSecondaryContainer,
  tertiary = LightTertiary,
  onTertiary = LightOnTertiary,
  tertiaryContainer = LightTertiaryContainer,
  onTertiaryContainer = LightOnTertiaryContainer,
  background = LightBackground,
  onBackground = LightOnBackground,
  surface = LightBackground,
  onSurface = LightOnBackground,
  surfaceVariant = LightSurfaceContainerHighest,
  onSurfaceVariant = LightOnSurfaceVariant,
  inverseSurface = LightInverseSurface,
  inverseOnSurface = LightInverseOnSurface,
  outline = LightOutline,
  outlineVariant = LightOutlineVariant,
  surfaceBright = LightBackground,
  surfaceDim = LightSurfaceDim,
  surfaceContainerLowest = LightSurfaceContainerLowest,
  surfaceContainerLow = LightSurfaceContainerLow,
  surfaceContainer = LightSurfaceContainer,
  surfaceContainerHigh = LightSurfaceContainerHigh,
  surfaceContainerHighest = LightSurfaceContainerHighest,
)

private fun darkColorSchemeFor(variant: DarkVariant): ColorScheme {
  val n = variant.neutrals
  return darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    inversePrimary = DarkInversePrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = n.background,
    onBackground = n.onBackground,
    surface = n.background,
    onSurface = n.onBackground,
    // Not in the design: halfway between line and outlineVariant, so outlineVariant borders
    // and dividers stay visible on the highest containers.
    surfaceVariant = lerp(n.line, n.outlineVariant, 0.5f),
    onSurfaceVariant = n.onSurfaceVariant,
    inverseSurface = n.onBackground,
    inverseOnSurface = n.surface2,
    outline = n.outline,
    outlineVariant = n.outlineVariant,
    surfaceBright = n.line,
    surfaceDim = n.background,
    surfaceContainerLowest = n.background,
    surfaceContainerLow = n.surface1,
    surfaceContainer = n.surface2,
    surfaceContainerHigh = n.line,
    surfaceContainerHighest = lerp(n.line, n.outlineVariant, 0.5f),
  )
}

@Composable
fun MiseNotesTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  darkVariant: DarkVariant = DarkVariant.GRAPHITE,
  content: @Composable () -> Unit,
) {
  val colorScheme = remember(darkTheme, darkVariant) {
    if (darkTheme) darkColorSchemeFor(darkVariant) else LightColorScheme
  }
  val miseColors = remember(darkTheme, darkVariant) {
    if (darkTheme) {
      darkMiseColors(divider = darkVariant.neutrals.line, cardBackground = darkVariant.neutrals.surface1)
    } else {
      LightMiseColors
    }
  }

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      // enableEdgeToEdge follows the system night mode; this keeps icons readable when the app theme differs.
      val window = view.context.findActivity()?.window ?: return@SideEffect
      WindowCompat.getInsetsController(window, view).apply {
        isAppearanceLightStatusBars = !darkTheme
        isAppearanceLightNavigationBars = !darkTheme
      }
    }
  }

  CompositionLocalProvider(LocalMiseColors provides miseColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = Shapes,
      content = content,
    )
  }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}
