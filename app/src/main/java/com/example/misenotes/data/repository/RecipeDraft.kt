package com.example.misenotes.data.repository

/** Validated input for a new recipe; built by the form, saved by [RecipeRepository.createRecipe]. */
data class RecipeDraft(
  val title: String,
  val category: String = "",
  val servings: Int,
  val prepTimeMin: Int = 0,
  val cookingTimeMin: Int = 0,
  val steps: List<StepDraft> = emptyList(),
)

data class StepDraft(val text: String, val durationMin: Int? = null)
