package com.example.misenotes.data.local.dao

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.misenotes.data.local.RecipesDatabase
import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
    dao.createRecipeWithOriginal(Recipe(title = "Soup"), servings = 3)

    assertNull(dao.observeRecipeWithVersions(id = 12_345).first())
  }
}
