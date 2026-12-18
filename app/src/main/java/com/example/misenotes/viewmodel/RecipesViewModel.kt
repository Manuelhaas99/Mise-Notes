package com.example.misenotes.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.misenotes.data.local.RecipesDatabase
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.relation.RecipeSummary
import com.example.misenotes.data.repository.RecipeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecipesViewModel(private val repo: RecipeRepository) : ViewModel() {

  // Recipes waiting for undo or already deleted. Ids stay here after a delete so the row never
  // flashes back before Room updates; ids are never reused (AUTOINCREMENT), so this is harmless.
  private val hiddenIds = MutableStateFlow<Set<Long>>(emptySet())
  private var pendingDelete: Recipe? = null

  val recipes: StateFlow<List<RecipeSummary>?> =
    combine(repo.observeRecipeSummaries(), hiddenIds) { list, hidden ->
      list.filterNot { it.recipe.id in hidden }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

  /** Hides [recipe] from the list until [undoDelete] or [commitDelete] is called with its id. */
  fun requestDelete(recipe: Recipe) {
    // Only one delete can wait for undo; a new one makes the previous final.
    pendingDelete?.let { commitDelete(it.id) }
    pendingDelete = recipe
    hiddenIds.update { it + recipe.id }
  }

  fun undoDelete(recipeId: Long) {
    if (pendingDelete?.id != recipeId) return
    pendingDelete = null
    hiddenIds.update { it - recipeId }
  }

  /** Deletes the pending recipe; does nothing if [recipeId] is no longer pending, so it is safe to call twice. */
  fun commitDelete(recipeId: Long) {
    val recipe = pendingDelete?.takeIf { it.id == recipeId } ?: return
    pendingDelete = null
    viewModelScope.launch {
      try {
        repo.deleteRecipe(recipe)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e("RecipesViewModel", "Failed to delete recipe", e)
        hiddenIds.update { it - recipeId }
      }
    }
  }

  class Factory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      val dao = RecipesDatabase.getInstance(context).recipeDao()
      return RecipesViewModel(RecipeRepository(dao)) as T
    }
  }
}
