package com.example.misenotes.data.repository

import com.example.misenotes.data.local.entity.MeasurementUnit

/** Validated input for a new recipe; built by the form, saved by [RecipeRepository.createRecipe]. */
data class RecipeDraft(
  val title: String,
  val description: String = "",
  val category: String = "",
  val servings: Int,
  val prepTimeMin: Int = 0,
  val cookingTimeMin: Int = 0,
  val ingredients: List<IngredientDraft> = emptyList(),
  val steps: List<StepDraft> = emptyList(),
)

data class IngredientDraft(
  val name: String,
  val quantity: Double,
  val unit: MeasurementUnit,
  val preparation: String = "",
)

data class StepDraft(val title: String = "", val text: String, val durationMin: Int? = null)
