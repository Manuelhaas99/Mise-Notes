package com.example.misenotes.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Design colors that have no Material 3 color role. */
@Immutable
data class MiseColors(
  /** Background tones for recipe tiles; pick one per recipe. */
  val recipeTones: List<Color>,
  /** Icon and text color on top of any [recipeTones] entry. */
  val onRecipeTone: Color,
  /** Large decorative icon on a [recipeTones] background, softer than [onRecipeTone]. */
  val recipeToneIconMuted: Color,
  val divider: Color,
  /** Fill of quiet cards such as the stats box and the "Based on" card. */
  val cardBackground: Color,
  /** Card background for a step or field that changed between versions. */
  val changedBackground: Color,
  val changedBorder: Color,
  /** Row highlight for a changed ingredient between versions. */
  val changedRowBackground: Color,
) {
  /** Stable tone for an item, so the same recipe always gets the same color. */
  fun recipeTone(key: Long): Color = recipeTones[key.mod(recipeTones.size.toLong()).toInt()]
}

val LightMiseColors = MiseColors(
  recipeTones = listOf(LightRecipeTone1, LightRecipeTone2, LightRecipeTone3, LightRecipeTone4),
  onRecipeTone = LightOnRecipeTone,
  recipeToneIconMuted = LightOnRecipeTone.copy(alpha = 0.35f),
  divider = LightDivider,
  cardBackground = LightSurfaceContainer,
  changedBackground = LightChangedBackground,
  changedBorder = LightChangedBorder,
  changedRowBackground = LightChangedRowBackground,
)

fun darkMiseColors(divider: Color, cardBackground: Color) = MiseColors(
  recipeTones = listOf(DarkRecipeTone1, DarkRecipeTone2, DarkRecipeTone3, DarkRecipeTone4),
  onRecipeTone = DarkOnRecipeTone,
  recipeToneIconMuted = DarkOnRecipeTone.copy(alpha = 0.45f),
  divider = divider,
  cardBackground = cardBackground,
  changedBackground = DarkChangedBackground,
  changedBorder = DarkChangedBorder,
  changedRowBackground = DarkChangedRowBackground,
)

val LocalMiseColors = staticCompositionLocalOf { LightMiseColors }

/** Extended design colors of the current [MiseNotesTheme]. */
val MaterialTheme.miseColors: MiseColors
  @Composable
  @ReadOnlyComposable
  get() = LocalMiseColors.current
