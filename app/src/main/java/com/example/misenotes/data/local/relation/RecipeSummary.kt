package com.example.misenotes.data.local.relation

import androidx.room.Embedded
import com.example.misenotes.data.local.entity.Recipe

// Servings come from the recipe's original version.
data class RecipeSummary(
  @Embedded val recipe: Recipe,
  val servings: Int,
)
