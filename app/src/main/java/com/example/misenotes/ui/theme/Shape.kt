package com.example.misenotes.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
  // Text fields
  extraSmall = RoundedCornerShape(4.dp),
  // Chips
  small = RoundedCornerShape(8.dp),
  // Recipe tiles and list rows
  medium = RoundedCornerShape(16.dp),
  // Step cards
  large = RoundedCornerShape(24.dp),
  // Large cards and hero
  extraLarge = RoundedCornerShape(28.dp),
)

/** Ingredient rows and the version hint; a size of the design that Material's scale has no slot for. */
val RowShape = RoundedCornerShape(12.dp)
