package com.example.misenotes.ui.theme

import androidx.compose.ui.graphics.Color

// Light scheme
val LightPrimary = Color(0xFF9A4428)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFFFDBD0)
val LightOnPrimaryContainer = Color(0xFF3A0B00)
// Secondary is not in the design; Material tonal values for the terracotta seed keep chips and nav indicators on palette.
val LightSecondary = Color(0xFF77574D)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFFDBD0)
val LightOnSecondaryContainer = Color(0xFF2C150E)
val LightTertiary = Color(0xFF6C5D2F)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFF6E1A6)
val LightOnTertiaryContainer = Color(0xFF231B00)
val LightBackground = Color(0xFFFFF8F6)
val LightOnBackground = Color(0xFF231917)
val LightOnSurfaceVariant = Color(0xFF53433F)
val LightSurfaceDim = Color(0xFFE8D6D2)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFFEF1ED)
val LightSurfaceContainer = Color(0xFFFCEAE5)
val LightSurfaceContainerHigh = Color(0xFFF7E4DF)
val LightSurfaceContainerHighest = Color(0xFFF1DFDA)
val LightOutline = Color(0xFF85736E)
val LightOutlineVariant = Color(0xFFD8C2BC)
val LightInverseSurface = Color(0xFF392E2B)
val LightInverseOnSurface = Color(0xFFFCEAE5)
val LightInversePrimary = Color(0xFFFFB59E)

// Dark scheme accents, shared by every dark variant
val DarkPrimary = Color(0xFFFFB59E)
val DarkOnPrimary = Color(0xFF5E1703)
val DarkPrimaryContainer = Color(0xFF7B2E14)
val DarkOnPrimaryContainer = Color(0xFFFFDBD0)
val DarkSecondary = Color(0xFFE7BDB1)
val DarkOnSecondary = Color(0xFF442A22)
val DarkSecondaryContainer = Color(0xFF5D4037)
val DarkOnSecondaryContainer = Color(0xFFFFDBD0)
// Tone 80 of the tertiary palette; the container already uses #F6E1A6 as its content color.
val DarkTertiary = Color(0xFFD9C58D)
val DarkOnTertiary = Color(0xFF3B2F05)
val DarkTertiaryContainer = Color(0xFF534619)
val DarkOnTertiaryContainer = Color(0xFFF6E1A6)
val DarkInversePrimary = Color(0xFF9A4428)

// Recipe tile tones and change highlights
val LightRecipeTone1 = Color(0xFFFFB59E)
val LightRecipeTone2 = Color(0xFFF6E1A6)
val LightRecipeTone3 = Color(0xFFFFDBD0)
val LightRecipeTone4 = Color(0xFFD5E8CF)
val LightOnRecipeTone = Color(0xFF3A0B00)
val LightDivider = Color(0xFFF1DFDA)
val LightChangedBackground = Color(0xFFFFF4D9)
val LightChangedBorder = Color(0xFFF6E1A6)
val LightChangedRowBackground = Color(0xFFF6E1A6)

val DarkRecipeTone1 = Color(0xFF7B2E14)
val DarkRecipeTone2 = Color(0xFF534619)
val DarkRecipeTone3 = Color(0xFF5C3F37)
val DarkRecipeTone4 = Color(0xFF3A4A36)
val DarkOnRecipeTone = Color(0xFFFFDBD0)
val DarkChangedBackground = Color(0xFF2E2716)
val DarkChangedBorder = Color(0xFF7A6A3A)
val DarkChangedRowBackground = Color(0xFF534619)

/** Neutral surfaces of one dark variant, named as in the design. */
data class DarkNeutrals(
  val background: Color,
  val surface1: Color,
  val surface2: Color,
  val line: Color,
  val outlineVariant: Color,
  val outline: Color,
  val onBackground: Color,
  val onSurfaceVariant: Color,
)

val GraphiteNeutrals = DarkNeutrals(
  background = Color(0xFF1B1B1F),
  surface1 = Color(0xFF26252A),
  surface2 = Color(0xFF302F35),
  line = Color(0xFF3A393F),
  outlineVariant = Color(0xFF48464C),
  outline = Color(0xFF938F96),
  onBackground = Color(0xFFE6E1E5),
  onSurfaceVariant = Color(0xFFCAC4CF),
)

val MidnightNeutrals = DarkNeutrals(
  background = Color(0xFF111620),
  surface1 = Color(0xFF1A202B),
  surface2 = Color(0xFF232A36),
  line = Color(0xFF2C3441),
  outlineVariant = Color(0xFF3E4757),
  outline = Color(0xFF8C95A6),
  onBackground = Color(0xFFE0E4EC),
  onSurfaceVariant = Color(0xFFBFC6D4),
)

val OledNeutrals = DarkNeutrals(
  background = Color(0xFF000000),
  surface1 = Color(0xFF121212),
  surface2 = Color(0xFF1C1C1C),
  line = Color(0xFF262626),
  outlineVariant = Color(0xFF383838),
  outline = Color(0xFF8E8E8E),
  onBackground = Color(0xFFEDEDED),
  onSurfaceVariant = Color(0xFFC4C4C4),
)

val StoneNeutrals = DarkNeutrals(
  background = Color(0xFF1C1A17),
  surface1 = Color(0xFF272420),
  surface2 = Color(0xFF312D28),
  line = Color(0xFF3A3530),
  outlineVariant = Color(0xFF4D4740),
  outline = Color(0xFF9C948A),
  onBackground = Color(0xFFEDE6DE),
  onSurfaceVariant = Color(0xFFD1C8BD),
)

val TerracottaNeutrals = DarkNeutrals(
  background = Color(0xFF1A1110),
  surface1 = Color(0xFF271D1B),
  // Not defined in the design; interpolated between surface1 and line.
  surface2 = Color(0xFF322826),
  line = Color(0xFF3B2F2D),
  outlineVariant = Color(0xFF53433F),
  outline = Color(0xFFA08C87),
  onBackground = Color(0xFFF1DFDA),
  onSurfaceVariant = Color(0xFFD8C2BC),
)
