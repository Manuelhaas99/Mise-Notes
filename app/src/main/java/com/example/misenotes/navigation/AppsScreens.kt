package com.example.misenotes.navigation

import kotlinx.serialization.Serializable

object AppsScreens {

  @Serializable
  data object MainScreen

  @Serializable
  data object NewRecipeScreen

  @Serializable
  data class RecipeDetailScreen(val recipeId: Long)
}

