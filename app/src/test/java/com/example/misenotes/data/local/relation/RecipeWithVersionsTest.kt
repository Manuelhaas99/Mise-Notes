package com.example.misenotes.data.local.relation

import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step
import org.junit.Assert.assertEquals
import org.junit.Test

class RecipeWithVersionsTest {

  private val recipe = Recipe(id = 1, title = "Soup")

  private fun version(
    id: Long,
    isOriginal: Boolean = false,
    ingredients: List<Ingredient> = emptyList(),
    steps: List<Step> = emptyList(),
  ) = VersionWithDetails(
    version = RecipeVersion(id = id, recipeId = recipe.id, isOriginal = isOriginal),
    ingredients = ingredients,
    steps = steps,
  )

  @Test
  fun versions_originalFirst_thenPersonalById() {
    val sorted = RecipeWithVersions(
      recipe,
      listOf(version(id = 5), version(id = 7, isOriginal = true), version(id = 3)),
    ).sortedForDisplay()

    assertEquals(listOf(7L, 3L, 5L), sorted.versions.map { it.version.id })
  }

  @Test
  fun ingredients_sortedByPosition_tiesById() {
    val ingredients = listOf(
      Ingredient(id = 10, versionId = 7, name = "Salt", position = 2),
      Ingredient(id = 12, versionId = 7, name = "Pepper", position = 1),
      Ingredient(id = 11, versionId = 7, name = "Flour", position = 0),
      Ingredient(id = 9, versionId = 7, name = "Water", position = 1),
    )

    val sorted = RecipeWithVersions(recipe, listOf(version(id = 7, isOriginal = true, ingredients = ingredients)))
      .sortedForDisplay()

    assertEquals(listOf("Flour", "Water", "Pepper", "Salt"), sorted.versions.single().ingredients.map { it.name })
  }

  @Test
  fun steps_sortedByPosition_tiesById() {
    val steps = listOf(
      Step(id = 10, versionId = 7, position = 2, text = "Bake"),
      Step(id = 12, versionId = 7, position = 1, text = "Rest"),
      Step(id = 11, versionId = 7, position = 0, text = "Mix"),
      Step(id = 9, versionId = 7, position = 1, text = "Knead"),
    )

    val sorted = RecipeWithVersions(recipe, listOf(version(id = 7, isOriginal = true, steps = steps)))
      .sortedForDisplay()

    assertEquals(listOf("Mix", "Knead", "Rest", "Bake"), sorted.versions.single().steps.map { it.text })
  }

  @Test
  fun recipeWithoutVersions_staysEmpty() {
    val sorted = RecipeWithVersions(recipe, emptyList()).sortedForDisplay()

    assertEquals(recipe, sorted.recipe)
    assertEquals(emptyList<VersionWithDetails>(), sorted.versions)
  }
}
