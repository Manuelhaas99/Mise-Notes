package com.example.misenotes.data.repository

import com.example.misenotes.data.local.dao.RecipeDao
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.relation.RecipeDetail
import com.example.misenotes.data.local.relation.RecipeSummary
import kotlinx.coroutines.flow.Flow

class RecipeRepository(private val dao: RecipeDao) {
  fun observeRecipeSummaries(): Flow<List<RecipeSummary>> = dao.observeRecipeSummaries()

  fun observeRecipeDetail(id: Long): Flow<RecipeDetail?> = dao.observeRecipeDetail(id)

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
