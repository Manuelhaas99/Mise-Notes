package com.example.misenotes.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.misenotes.data.local.RecipesDatabase
import com.example.misenotes.data.local.dao.RecipeDao
import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step
import com.example.misenotes.data.local.relation.RecipeWithVersions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecipeRepositoryTest {

  private lateinit var db: RecipesDatabase
  private lateinit var dao: RecipeDao
  private lateinit var repo: RecipeRepository

  @Before
  fun setUp() {
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    db = Room.inMemoryDatabaseBuilder(context, RecipesDatabase::class.java).build()
    dao = db.recipeDao()
    repo = RecipeRepository(dao)
  }

  @After
  fun tearDown() {
    db.close()
  }

  // runBlocking, not runTest: Room emits from its own thread and virtual time would trip withTimeout.
  @Test
  fun orderedByPosition_notByInsertion() = runBlocking {
    val id = dao.insertRecipe(Recipe(title = "Bread"))
    val versionId = dao.insertVersion(RecipeVersion(recipeId = id, isOriginal = true))
    dao.insertIngredients(
      listOf(
        Ingredient(versionId = versionId, name = "Salt", position = 1),
        Ingredient(versionId = versionId, name = "Flour", position = 0),
      )
    )
    dao.insertSteps(
      listOf(
        Step(versionId = versionId, text = "Bake", position = 1),
        Step(versionId = versionId, text = "Mix", position = 0),
      )
    )

    val version = withTimeout(5_000) { repo.observeRecipeWithVersions(id).first() }!!.versions.single()

    assertEquals(listOf("Flour", "Salt"), version.ingredients.map { it.name })
    assertEquals(listOf("Mix", "Bake"), version.steps.map { it.text })
  }

  @Test
  fun originalVersionFirst() = runBlocking {
    val id = dao.insertRecipe(Recipe(title = "Bread"))
    // The personal version is inserted first, so it has the lower id.
    dao.insertVersion(RecipeVersion(recipeId = id, name = "Mine"))
    dao.insertVersion(RecipeVersion(recipeId = id, isOriginal = true))

    val result = withTimeout(5_000) { repo.observeRecipeWithVersions(id).first() }

    assertNotNull(result)
    assertEquals(2, result!!.versions.size)
    assertTrue(result.versions[0].version.isOriginal)
  }

  @Test
  fun unknownId_returnsNull() = runBlocking {
    repo.createRecipe(RecipeDraft(title = "Bread", servings = 2))

    assertNull(withTimeout(5_000) { repo.observeRecipeWithVersions(12_345).first() })
  }

  @Test
  fun emitsAgainWhenIngredientAdded() = runBlocking {
    val id = repo.createRecipe(RecipeDraft(title = "Bread", servings = 2))
    val emissions = Channel<RecipeWithVersions?>(Channel.UNLIMITED)
    val job = launch(Dispatchers.Default) { repo.observeRecipeWithVersions(id).collect { emissions.send(it) } }
    try {
      withTimeout(5_000) {
        val first = emissions.receive()!!.versions.single()
        assertEquals(0, first.ingredients.size)

        dao.insertIngredients(listOf(Ingredient(versionId = first.version.id, name = "Flour")))

        // Room may re-emit an unchanged value before the insert lands; skip until the ingredient shows up.
        var next = emissions.receive()!!.versions.single()
        while (next.ingredients.isEmpty()) next = emissions.receive()!!.versions.single()
        assertEquals(listOf("Flour"), next.ingredients.map { it.name })
      }
    } finally {
      job.cancel()
    }
  }

  @Test
  fun createRecipe_thenObserve_returnsStepsInOrder() = runBlocking {
    val id = repo.createRecipe(
      RecipeDraft(
        title = "Bread",
        servings = 2,
        prepTimeMin = 15,
        cookingTimeMin = 40,
        steps = listOf(StepDraft(text = "  Mix  "), StepDraft(text = "Knead", durationMin = 10), StepDraft(text = "Bake")),
      )
    )

    val version = withTimeout(5_000) { repo.observeRecipeWithVersions(id).first() }!!.versions.single()

    assertEquals(listOf("Mix", "Knead", "Bake"), version.steps.map { it.text })
    assertEquals(listOf(null, 10, null), version.steps.map { it.durationMin })
    assertEquals(15, version.version.prepTimeMin)
    assertEquals(40, version.version.cookingTimeMin)
  }

  @Test
  fun createRecipe_savesTrimmedDescriptionIngredientsAndStepTitles() = runBlocking {
    val id = repo.createRecipe(
      RecipeDraft(
        title = "Bread",
        description = "  Crusty  ",
        servings = 2,
        ingredients = listOf(
          IngredientDraft("  Flour ", 1.5, MeasurementUnit.CUP, " sifted "),
          IngredientDraft("Salt", 0.0, MeasurementUnit.TO_TASTE),
        ),
        steps = listOf(StepDraft(title = " Mix ", text = " Stir well ")),
      )
    )

    val version = withTimeout(5_000) { repo.observeRecipeWithVersions(id).first() }!!.versions.single()

    assertEquals("Crusty", version.version.description)
    assertEquals(listOf("Flour", "Salt"), version.ingredients.map { it.name })
    assertEquals(listOf(1.5, 0.0), version.ingredients.map { it.quantity })
    assertEquals(listOf(MeasurementUnit.CUP, MeasurementUnit.TO_TASTE), version.ingredients.map { it.unit })
    assertEquals(listOf("sifted", ""), version.ingredients.map { it.preparation })
    assertEquals("Mix", version.steps.single().title)
    assertEquals("Stir well", version.steps.single().text)
  }
}
