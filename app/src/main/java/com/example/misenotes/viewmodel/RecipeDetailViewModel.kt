package com.example.misenotes.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.misenotes.data.local.RecipesDatabase
import com.example.misenotes.data.local.relation.RecipeWithVersions
import com.example.misenotes.data.repository.RecipeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** One step of the version shown in the detail, already in display order. */
data class DetailStep(val id: Long, val text: String, val durationMin: Int?)

sealed interface RecipeDetailUiState {
  data object Loading : RecipeDetailUiState
  data object NotFound : RecipeDetailUiState
  data class Content(
    val title: String,
    val category: String,
    val servings: Int,
    val totalTimeMin: Int,
    val ingredientCount: Int,
    val steps: List<DetailStep>,
  ) : RecipeDetailUiState
}

class RecipeDetailViewModel(recipeId: Long, repo: RecipeRepository) : ViewModel() {

  val uiState: StateFlow<RecipeDetailUiState> = repo.observeRecipeWithVersions(recipeId)
    .map { recipe -> recipe?.toContent() ?: RecipeDetailUiState.NotFound }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeDetailUiState.Loading)

  class Factory(private val context: Context, private val recipeId: Long) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      val dao = RecipesDatabase.getInstance(context).recipeDao()
      return RecipeDetailViewModel(recipeId, RecipeRepository(dao)) as T
    }
  }
}

// The detail shows the original version; a recipe without one is treated as not found.
private fun RecipeWithVersions.toContent(): RecipeDetailUiState.Content? {
  val original = versions.firstOrNull { it.version.isOriginal } ?: return null
  return RecipeDetailUiState.Content(
    title = recipe.title,
    category = recipe.category,
    servings = original.version.servings,
    totalTimeMin = original.version.prepTimeMin + original.version.cookingTimeMin,
    ingredientCount = original.ingredients.size,
    steps = original.steps.map { DetailStep(it.id, it.text, it.durationMin) },
  )
}
