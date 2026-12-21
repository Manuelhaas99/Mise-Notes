package com.example.misenotes.data.repository

import com.example.misenotes.data.local.dao.RecipeDao
import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step
import com.example.misenotes.data.local.relation.RecipeSummary
import com.example.misenotes.data.local.relation.RecipeWithVersions
import com.example.misenotes.data.local.relation.sortedForDisplay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecipeRepository(private val dao: RecipeDao) {
  fun observeRecipeSummaries(): Flow<List<RecipeSummary>> = dao.observeRecipeSummaries()

  fun observeRecipeWithVersions(id: Long): Flow<RecipeWithVersions?> =
    dao.observeRecipeWithVersions(id).map { it?.sortedForDisplay() }

  suspend fun createRecipe(draft: RecipeDraft): Long =
    dao.createRecipeWithOriginal(
      recipe = Recipe(title = draft.title.trim(), category = draft.category.trim()),
      original = RecipeVersion(
        recipeId = 0,
        description = draft.description.trim(),
        servings = draft.servings,
        prepTimeMin = draft.prepTimeMin,
        cookingTimeMin = draft.cookingTimeMin,
      ),
      ingredients = draft.ingredients.map {
        Ingredient(
          versionId = 0,
          name = it.name.trim(),
          quantity = it.quantity,
          unit = it.unit,
          preparation = it.preparation.trim(),
        )
      },
      steps = draft.steps.map {
        Step(versionId = 0, title = it.title.trim(), text = it.text.trim(), durationMin = it.durationMin)
      },
    )

  suspend fun deleteRecipe(recipe: Recipe) = dao.deleteRecipe(recipe)
}
