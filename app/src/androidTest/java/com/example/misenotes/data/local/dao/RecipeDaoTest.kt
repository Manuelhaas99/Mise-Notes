package com.example.misenotes.data.local.dao

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.misenotes.data.local.RecipesDatabase
import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecipeDaoTest {

  private lateinit var db: RecipesDatabase
  private lateinit var dao: RecipeDao

  @Before
  fun setUp() {
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    db = Room.inMemoryDatabaseBuilder(context, RecipesDatabase::class.java).build()
    dao = db.recipeDao()
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun observeRecipeWithVersions_attachesChildrenToTheirVersion() = runTest {
    val id = dao.insertRecipe(Recipe(title = "Soup", category = "Starters"))
    val originalId = dao.insertVersion(RecipeVersion(recipeId = id, isOriginal = true, servings = 3))
    val personalId = dao.insertVersion(RecipeVersion(recipeId = id, name = "Mine", servings = 8))
    dao.insertIngredients(
      listOf(
        Ingredient(versionId = originalId, name = "Carrot"),
        Ingredient(versionId = originalId, name = "Onion"),
        Ingredient(versionId = personalId, name = "Leek"),
      )
    )
    dao.insertSteps(
      listOf(
        Step(versionId = originalId, text = "Boil"),
        Step(versionId = personalId, text = "Chop"),
        Step(versionId = personalId, text = "Simmer"),
      )
    )

    val result = dao.observeRecipeWithVersions(id).first()

    assertNotNull(result)
    assertEquals("Soup", result!!.recipe.title)
    // The DAO does not sort, so compare as sets.
    val byId = result.versions.associateBy { it.version.id }
    assertEquals(setOf(originalId, personalId), byId.keys)
    val original = byId.getValue(originalId)
    val personal = byId.getValue(personalId)
    assertEquals(setOf("Carrot", "Onion"), original.ingredients.map { it.name }.toSet())
    assertEquals(setOf("Boil"), original.steps.map { it.text }.toSet())
    assertEquals(setOf("Leek"), personal.ingredients.map { it.name }.toSet())
    assertEquals(setOf("Chop", "Simmer"), personal.steps.map { it.text }.toSet())
  }

  @Test
  fun observeRecipeWithVersions_unknownId_returnsNull() = runTest {
    dao.createRecipeWithOriginal(
      recipe = Recipe(title = "Soup"),
      original = RecipeVersion(recipeId = 0, servings = 3),
      ingredients = emptyList(),
      steps = emptyList(),
    )

    assertNull(dao.observeRecipeWithVersions(id = 12_345).first())
  }

  @Test
  fun createRecipeWithOriginal_failureMidway_rollsBackEverything() {
    // Two steps with the same explicit id: the second insert fails after the recipe and version are in.
    assertThrows(SQLiteConstraintException::class.java) {
      runBlocking {
        dao.createRecipeWithOriginal(
          recipe = Recipe(title = "Soup"),
          original = RecipeVersion(recipeId = 0, servings = 2),
          ingredients = listOf(Ingredient(versionId = 0, name = "Carrot")),
          steps = listOf(Step(id = 1, versionId = 0, text = "Chop"), Step(id = 1, versionId = 0, text = "Boil")),
        )
      }
    }

    for (table in listOf("recipes", "recipe_versions", "ingredients", "steps")) {
      assertEquals("rows in $table", 0, countRows(table))
    }
  }

  @Test
  fun createRecipeWithOriginal_assignsVersionAndPositions() = runTest {
    val id = dao.createRecipeWithOriginal(
      recipe = Recipe(title = "Soup"),
      original = RecipeVersion(recipeId = 999, servings = 2, prepTimeMin = 10, cookingTimeMin = 25),
      ingredients = emptyList(),
      // Positions and version ids are junk on purpose: the DAO replaces them.
      steps = listOf(
        Step(versionId = 555, position = 7, text = "Chop"),
        Step(versionId = 555, position = 7, text = "Boil", durationMin = 8),
        Step(versionId = 555, position = -3, text = "Serve"),
      ),
    )

    val version = dao.observeRecipeWithVersions(id).first()!!.versions.single()

    assertTrue(version.version.isOriginal)
    assertEquals(id, version.version.recipeId)
    assertEquals(10, version.version.prepTimeMin)
    assertEquals(25, version.version.cookingTimeMin)
    val steps = version.steps.sortedBy { it.position }
    assertEquals(listOf(0, 1, 2), steps.map { it.position })
    assertEquals(listOf("Chop", "Boil", "Serve"), steps.map { it.text })
    assertEquals(listOf(null, 8, null), steps.map { it.durationMin })
    assertTrue(steps.all { it.versionId == version.version.id })
  }

  @Test
  fun createRecipeWithOriginal_keepsDescriptionTitlesAndIngredientsInOrder() = runTest {
    val id = dao.createRecipeWithOriginal(
      recipe = Recipe(title = "Soup"),
      original = RecipeVersion(recipeId = 0, description = "Warm"),
      ingredients = listOf(
        Ingredient(versionId = 555, name = "Onion", quantity = 0.5, unit = MeasurementUnit.PIECE, position = 9),
        Ingredient(versionId = 555, name = "Milk", quantity = 2.0, unit = MeasurementUnit.CUP, preparation = "cold"),
      ),
      steps = listOf(Step(versionId = 555, title = "Prep", text = "Chop")),
    )

    val version = dao.observeRecipeWithVersions(id).first()!!.versions.single()

    assertEquals("Warm", version.version.description)
    assertEquals("Prep", version.steps.single().title)
    val ingredients = version.ingredients.sortedBy { it.position }
    assertEquals(listOf(0, 1), ingredients.map { it.position })
    assertEquals(listOf("Onion", "Milk"), ingredients.map { it.name })
    assertEquals(listOf(0.5, 2.0), ingredients.map { it.quantity })
    assertEquals(listOf(MeasurementUnit.PIECE, MeasurementUnit.CUP), ingredients.map { it.unit })
    assertEquals(listOf("", "cold"), ingredients.map { it.preparation })
    assertTrue(ingredients.all { it.versionId == version.version.id })
  }

  private fun countRows(table: String): Int =
    db.openHelper.readableDatabase.query("SELECT COUNT(*) FROM $table").use { cursor ->
      cursor.moveToFirst()
      cursor.getInt(0)
    }
}
