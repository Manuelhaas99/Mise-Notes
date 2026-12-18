package com.example.misenotes.data.repository

import com.example.misenotes.data.local.dao.RecipeDao
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.relation.RecipeSummary
import com.example.misenotes.data.local.relation.RecipeWithVersions
import com.example.misenotes.data.local.relation.sortedForDisplay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecipeRepository(private val dao: RecipeDao) {
  fun observeRecipeSummaries(): Flow<List<RecipeSummary>> = dao.observeRecipeSummaries()

  fun observeRecipeWithVersions(id: Long): Flow<RecipeWithVersions?> =
    dao.observeRecipeWithVersions(id).map { it?.sortedForDisplay() }

  suspend fun createRecipe(title: String, category: String, servings: Int): Long =
    dao.createRecipeWithOriginal(
      Recipe(
        title = title.trim(),
        category = category.trim()
      ),
      servings
    )

  suspend fun deleteRecipe(recipe: Recipe) = dao.deleteRecipe(recipe)
}
