package com.example.misenotes.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.misenotes.data.local.dao.RecipeDao
import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step
import com.example.misenotes.data.local.relation.RecipeSummary
import com.example.misenotes.data.local.relation.RecipeWithVersions
import com.example.misenotes.data.repository.RecipeRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewRecipeViewModelTest {

  private val recipes = mutableListOf<Recipe>()
  private val versions = mutableListOf<RecipeVersion>()
  private val ingredientCalls = mutableListOf<List<Ingredient>>()
  private val stepCalls = mutableListOf<List<Step>>()
  // When set, insertRecipe suspends until it completes, so a save stays in flight.
  private var insertGate: CompletableDeferred<Unit>? = null

  // Inherits the real createRecipeWithOriginal body and records what it inserts.
  private val fakeDao = object : RecipeDao() {
    override suspend fun insertRecipe(recipe: Recipe): Long {
      insertGate?.await()
      recipes += recipe
      return 1
    }
    override suspend fun insertVersion(recipeVersion: RecipeVersion): Long {
      versions += recipeVersion
      return 10
    }
    override suspend fun insertIngredients(ingredients: List<Ingredient>) {
      ingredientCalls += ingredients
    }
    override suspend fun insertSteps(steps: List<Step>) {
      stepCalls += steps
    }
    override suspend fun updateRecipe(recipe: Recipe) = error("not used")
    override suspend fun deleteRecipe(recipe: Recipe) = error("not used")
    override fun observeRecipeSummaries(): Flow<List<RecipeSummary>> = error("not used")
    override fun observeRecipeWithVersions(id: Long): Flow<RecipeWithVersions?> = error("not used")
  }

  @Before
  fun setUp() {
    Dispatchers.setMain(UnconfinedTestDispatcher())
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private fun newViewModel(handle: SavedStateHandle = SavedStateHandle()) =
    NewRecipeViewModel(handle, RecipeRepository(fakeDao))

  @Test
  fun addStep_givesDistinctGrowingKeys_removeStepKeepsOrder() {
    val vm = newViewModel()

    val keys = List(3) { vm.addStep() }
    vm.removeStep(keys[1])

    assertEquals(listOf(0L, 1L, 2L), keys)
    assertEquals(listOf(keys[0], keys[2]), vm.form.steps.map { it.key })
  }

  @Test
  fun moveStep_swapsNeighbours_andDoesNothingAtTheEdges() {
    val vm = newViewModel()
    val (a, b, c) = List(3) { vm.addStep() }

    assertEquals(0, vm.moveStepUp(b))
    assertEquals(listOf(b, a, c), vm.form.steps.map { it.key })

    assertNull(vm.moveStepUp(b))
    assertNull(vm.moveStepDown(c))
    assertNull(vm.moveStepUp(99))
    assertEquals(listOf(b, a, c), vm.form.steps.map { it.key })

    assertEquals(2, vm.moveStepDown(a))
    assertEquals(listOf(b, c, a), vm.form.steps.map { it.key })
  }

  @Test
  fun removeThenRestore_putsTheStepBackInPlaceWithItsKey() {
    val vm = newViewModel()
    val (a, b, c) = List(3) { vm.addStep() }
    vm.onStepTextChange(b, "Stir")

    val removed = vm.removeStep(b)!!
    vm.restoreStep(removed)
    vm.restoreStep(removed)

    assertEquals(RemovedStep(index = 1, field = StepField(key = b, text = "Stir")), removed)
    assertEquals(listOf(a, b, c), vm.form.steps.map { it.key })
    assertEquals("Stir", vm.form.steps[1].text)
    assertNull(vm.removeStep(99))
  }

  @Test
  fun restoreStep_afterTheListShrank_appendsAtTheEnd() {
    val vm = newViewModel()
    val (a, b, c) = List(3) { vm.addStep() }

    val removed = vm.removeStep(c)!!
    vm.removeStep(b)
    vm.restoreStep(removed)

    assertEquals(listOf(a, c), vm.form.steps.map { it.key })
  }

  @Test
  fun save_writesVersionAndNonBlankStepsInFormOrder() = runTest {
    val vm = newViewModel()
    val saved = mutableListOf<Unit>()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.saved.collect { saved += it } }
    vm.onTitleChange(" Soup ")
    vm.onPrepTimeChange("10")
    vm.onCookingTimeChange("25")
    val (a, blank, b) = List(3) { vm.addStep() }
    vm.onStepTextChange(a, " Chop ")
    vm.onStepTextChange(b, "Boil")
    vm.onStepDurationChange(b, "8")
    vm.moveStepUp(b)
    vm.moveStepUp(b)
    vm.onStepDurationChange(blank, "3")

    vm.save()

    assertEquals(listOf("Soup"), recipes.map { it.title })
    val version = versions.single()
    assertTrue(version.isOriginal)
    assertEquals(1L, version.recipeId)
    assertEquals(10, version.prepTimeMin)
    assertEquals(25, version.cookingTimeMin)
    assertEquals(listOf(emptyList<Ingredient>()), ingredientCalls)
    assertEquals(
      listOf(
        Step(versionId = 10, position = 0, text = "Boil", durationMin = 8),
        Step(versionId = 10, position = 1, text = "Chop"),
      ),
      stepCalls.single(),
    )
    assertEquals(1, saved.size)
  }

  @Test
  fun doubleSave_insertsOnce() = runTest {
    val vm = newViewModel()
    vm.onTitleChange("Soup")
    val gate = CompletableDeferred<Unit>()
    insertGate = gate

    vm.save()
    vm.save()
    gate.complete(Unit)

    assertEquals(1, recipes.size)
    assertEquals(false, vm.isSaving.value)
  }

  @Test
  fun save_withInvalidForm_insertsNothing() {
    val vm = newViewModel()
    vm.onTitleChange("Soup")
    vm.onCookingTimeChange("2000")

    vm.save()

    assertTrue(recipes.isEmpty())
    assertEquals(false, vm.isSaving.value)
  }

  @Test
  fun newViewModel_restoresFormFromSavedState() {
    val handle = SavedStateHandle()
    val vm = newViewModel(handle)
    vm.onTitleChange("Soup")
    vm.onCategoryChange("Starters")
    vm.onServingsChange("6")
    vm.onPrepTimeChange("5")
    val key = vm.addStep()
    vm.onStepTextChange(key, "Boil")
    vm.onStepDurationChange(key, "12")
    vm.addStep()

    val restored = newViewModel(SavedStateHandle(mapOf("new_recipe_form" to handle.get<String>("new_recipe_form"))))

    assertEquals(vm.form, restored.form)
    assertEquals(2L, restored.form.nextStepKey)
  }

  @Test
  fun corruptSavedState_startsWithEmptyForm() {
    val vm = newViewModel(SavedStateHandle(mapOf("new_recipe_form" to "{not json")))

    assertEquals(NewRecipeForm(), vm.form)
  }

  @Test
  fun restoredStepsWithHighKeys_addStepNeverReusesAKey() {
    val saved = """{"steps":[{"key":7},{"key":3}],"nextStepKey":2}"""
    val vm = newViewModel(SavedStateHandle(mapOf("new_recipe_form" to saved)))

    val key = vm.addStep()

    assertEquals(8L, key)
  }
}
