package com.example.misenotes.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.misenotes.data.local.RecipesDatabase
import com.example.misenotes.data.local.relation.RecipeDetail
import com.example.misenotes.data.repository.RecipeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface RecipeDetailUiState {
  data object Loading : RecipeDetailUiState
  data object NotFound : RecipeDetailUiState
  data class Content(
    val title: String,
    val category: String,
    val servings: Int,
    val totalTimeMin: Int,
  ) : RecipeDetailUiState
}

class RecipeDetailViewModel(recipeId: Long, repo: RecipeRepository) : ViewModel() {

  val uiState: StateFlow<RecipeDetailUiState> = repo.observeRecipeDetail(recipeId)
    .map { detail -> detail?.toContent() ?: RecipeDetailUiState.NotFound }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeDetailUiState.Loading)

  class Factory(private val context: Context, private val recipeId: Long) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      val dao = RecipesDatabase.getInstance(context).recipeDao()
      return RecipeDetailViewModel(recipeId, RecipeRepository(dao)) as T
    }
  }
}

private fun RecipeDetail.toContent() = RecipeDetailUiState.Content(
  title = recipe.title,
  category = recipe.category,
  servings = servings,
  totalTimeMin = prepTimeMin + cookingTimeMin,
)
