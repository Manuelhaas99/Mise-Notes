package com.example.misenotes.data.local.relation

import androidx.room.Embedded
import com.example.misenotes.data.local.entity.Recipe

// Servings and times come from the recipe's original version.
data class RecipeDetail(
  @Embedded val recipe: Recipe,
  val servings: Int,
  val prepTimeMin: Int,
  val cookingTimeMin: Int,
)
