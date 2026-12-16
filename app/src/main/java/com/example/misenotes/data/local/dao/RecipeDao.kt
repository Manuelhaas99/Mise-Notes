package com.example.misenotes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.relation.RecipeDetail
import com.example.misenotes.data.local.relation.RecipeSummary
import kotlinx.coroutines.flow.Flow

@Dao
abstract class RecipeDao {

  @Insert
  abstract suspend fun insertRecipe(recipe: Recipe): Long

  @Insert
  abstract suspend fun insertVersion(recipeVersion: RecipeVersion): Long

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

  @Query(
    """
    SELECT recipes.*, recipe_versions.servings, recipe_versions.prepTimeMin,
      recipe_versions.cookingTimeMin
    FROM recipes
    INNER JOIN recipe_versions
      ON recipe_versions.recipeId = recipes.id AND recipe_versions.isOriginal = 1
    WHERE recipes.id = :id
    """
  )
  abstract fun observeRecipeDetail(id: Long): Flow<RecipeDetail?>

  @Query("SELECT * FROM recipes WHERE id = :id")
  abstract fun observeRecipeById(id: Long): Flow<Recipe?>

  @Transaction
  open suspend fun createRecipeWithOriginal(recipe: Recipe, servings: Int): Long {
    val recipeId = insertRecipe(recipe)
    insertVersion(
      RecipeVersion(recipeId = recipeId, isOriginal = true, servings = servings)
    )
    return recipeId
  }
}
