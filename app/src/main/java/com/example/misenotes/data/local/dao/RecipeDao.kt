package com.example.misenotes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step
import com.example.misenotes.data.local.relation.RecipeSummary
import com.example.misenotes.data.local.relation.RecipeWithVersions
import kotlinx.coroutines.flow.Flow

@Dao
abstract class RecipeDao {

  @Insert
  abstract suspend fun insertRecipe(recipe: Recipe): Long

  @Insert
  abstract suspend fun insertVersion(recipeVersion: RecipeVersion): Long

  @Insert
  abstract suspend fun insertIngredients(ingredients: List<Ingredient>)

  @Insert
  abstract suspend fun insertSteps(steps: List<Step>)

  @Update
  abstract suspend fun updateRecipe(recipe: Recipe)

  @Delete
  abstract suspend fun deleteRecipe(recipe: Recipe)

  @Query(
    """
    SELECT recipes.*, recipe_versions.servings FROM recipes
    INNER JOIN recipe_versions
      ON recipe_versions.recipeId = recipes.id AND recipe_versions.isOriginal = 1
    ORDER BY recipes.createdAt DESC
    """
  )
  abstract fun observeRecipeSummaries(): Flow<List<RecipeSummary>>

  // Unordered: RecipeRepository sorts the versions and their children.
  @Transaction
  @Query("SELECT * FROM recipes WHERE id = :id")
  abstract fun observeRecipeWithVersions(id: Long): Flow<RecipeWithVersions?>

  /**
   * Saves a recipe with its original version and children atomically. Ignores the recipeId/versionId
   * and position of the arguments: list order becomes position 0..n-1.
   */
  @Transaction
  open suspend fun createRecipeWithOriginal(
    recipe: Recipe,
    original: RecipeVersion,
    ingredients: List<Ingredient>,
    steps: List<Step>,
  ): Long {
    val recipeId = insertRecipe(recipe)
    val versionId = insertVersion(original.copy(recipeId = recipeId, isOriginal = true))
    insertIngredients(ingredients.mapIndexed { i, it -> it.copy(versionId = versionId, position = i) })
    insertSteps(steps.mapIndexed { i, it -> it.copy(versionId = versionId, position = i) })
    return recipeId
  }
}
