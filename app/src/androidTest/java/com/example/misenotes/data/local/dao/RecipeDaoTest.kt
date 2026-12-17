package com.example.misenotes.data.local.dao

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.misenotes.data.local.RecipesDatabase
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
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
  fun observeRecipeDetail_returnsOriginalVersionData() = runTest {
    val id = dao.insertRecipe(Recipe(title = "Soup", category = "Starters"))
    // Distinct prep and cooking times, so a query that swaps or misreads them fails.
    dao.insertVersion(
      RecipeVersion(recipeId = id, isOriginal = true, servings = 3, prepTimeMin = 10, cookingTimeMin = 25)
    )
    // A personal version with other values must not leak into the detail.
    dao.insertVersion(
      RecipeVersion(recipeId = id, name = "Mine", servings = 8, prepTimeMin = 99, cookingTimeMin = 99)
    )

    val detail = dao.observeRecipeDetail(id).first()

    assertNotNull(detail)
    assertEquals(id, detail!!.recipe.id)
    assertEquals("Soup", detail.recipe.title)
    assertEquals("Starters", detail.recipe.category)
    assertEquals(3, detail.servings)
    assertEquals(10, detail.prepTimeMin)
    assertEquals(25, detail.cookingTimeMin)
  }

  @Test
  fun observeRecipeDetail_unknownId_returnsNull() = runTest {
    dao.createRecipeWithOriginal(Recipe(title = "Soup"), servings = 3)

    assertNull(dao.observeRecipeDetail(id = 12_345).first())
  }
}
