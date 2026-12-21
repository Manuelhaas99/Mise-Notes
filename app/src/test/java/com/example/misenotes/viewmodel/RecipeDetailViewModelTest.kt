package com.example.misenotes.viewmodel

import com.example.misenotes.data.local.dao.RecipeDao
import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step
import com.example.misenotes.data.local.relation.RecipeSummary
import com.example.misenotes.data.local.relation.RecipeWithVersions
import com.example.misenotes.data.local.relation.VersionWithDetails
import com.example.misenotes.data.repository.RecipeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeDetailViewModelTest {

  // SharedFlow without replay, so nothing is emitted until the test says so (like Room before its first query).
  private val details = MutableSharedFlow<RecipeWithVersions?>()

  private val fakeDao = object : RecipeDao() {
    override fun observeRecipeWithVersions(id: Long): Flow<RecipeWithVersions?> = details
    override suspend fun insertRecipe(recipe: Recipe): Long = error("not used")
    override suspend fun insertVersion(recipeVersion: RecipeVersion): Long = error("not used")
    override suspend fun insertIngredients(ingredients: List<Ingredient>) = error("not used")
    override suspend fun insertSteps(steps: List<Step>) = error("not used")
    override suspend fun updateRecipe(recipe: Recipe) = error("not used")
    override suspend fun deleteRecipe(recipe: Recipe) = error("not used")
    override fun observeRecipeSummaries(): Flow<List<RecipeSummary>> = error("not used")
  }

  private val soupRecipe = Recipe(id = 1, title = "Soup", category = "Starters")

  private fun ingredients(versionId: Long, count: Int) =
    List(count) { Ingredient(versionId = versionId, name = "Ingredient $it", position = it) }

  private val original = VersionWithDetails(
    version = RecipeVersion(
      id = 7, recipeId = 1, isOriginal = true, servings = 3, prepTimeMin = 10, cookingTimeMin = 25,
      description = "Warm",
    ),
    ingredients = ingredients(versionId = 7, count = 2),
    steps = emptyList(),
  )

  // Lower id than the original and different values, so reading the wrong version fails.
  private val personal = VersionWithDetails(
    version = RecipeVersion(
      id = 3, recipeId = 1, name = "Mine", servings = 8, prepTimeMin = 99, cookingTimeMin = 99,
      description = "Other",
    ),
    ingredients = ingredients(versionId = 3, count = 5),
    steps = emptyList(),
  )

  private val soup = RecipeWithVersions(recipe = soupRecipe, versions = listOf(original))

  private val soupContent = RecipeDetailUiState.Content(
    title = "Soup", category = "Starters", servings = 3, totalTimeMin = 35, description = "Warm",
    ingredients = List(2) { DetailIngredient(0, "Ingredient $it", 0.0, MeasurementUnit.GRAM, "") },
    steps = emptyList(),
  )

  @Before
  fun setUp() {
    Dispatchers.setMain(UnconfinedTestDispatcher())
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private suspend fun TestScope.subscribedViewModel(): RecipeDetailViewModel {
    val vm = RecipeDetailViewModel(recipeId = 1, repo = RecipeRepository(fakeDao))
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    // The SharedFlow has no replay: wait until stateIn subscribes so no emission is dropped.
    details.subscriptionCount.first { it > 0 }
    return vm
  }

  @Test
  fun startsLoading_thenShowsContent() = runTest {
    val vm = subscribedViewModel()

    assertEquals(RecipeDetailUiState.Loading, vm.uiState.value)

    details.emit(soup)

    assertEquals(soupContent, vm.uiState.value)
  }

  @Test
  fun missingRecipe_showsNotFound() = runTest {
    val vm = subscribedViewModel()

    details.emit(null)

    assertEquals(RecipeDetailUiState.NotFound, vm.uiState.value)
  }

  @Test
  fun deletedRecipe_switchesToNotFound() = runTest {
    val vm = subscribedViewModel()

    details.emit(soup)
    assertEquals(soupContent, vm.uiState.value)

    details.emit(null)
    assertEquals(RecipeDetailUiState.NotFound, vm.uiState.value)
  }

  @Test
  fun personalVersionEmittedFirst_contentUsesOriginal() = runTest {
    val vm = subscribedViewModel()

    details.emit(RecipeWithVersions(recipe = soupRecipe, versions = listOf(personal, original)))

    assertEquals(soupContent, vm.uiState.value)
  }

  @Test
  fun recipeWithoutOriginalVersion_showsNotFound() = runTest {
    val vm = subscribedViewModel()

    details.emit(RecipeWithVersions(recipe = soupRecipe, versions = listOf(personal)))

    assertEquals(RecipeDetailUiState.NotFound, vm.uiState.value)
  }

  @Test
  fun originalSteps_shownInPositionOrderWithDuration() = runTest {
    val vm = subscribedViewModel()
    val withSteps = original.copy(
      steps = listOf(
        Step(id = 21, versionId = 7, position = 1, text = "Simmer", durationMin = 20),
        Step(id = 22, versionId = 7, position = 0, title = "Prep", text = "Chop"),
      )
    )

    details.emit(RecipeWithVersions(recipe = soupRecipe, versions = listOf(withSteps)))

    assertEquals(
      listOf(
        DetailStep(id = 22, title = "Prep", text = "Chop", durationMin = null),
        DetailStep(id = 21, title = "", text = "Simmer", durationMin = 20),
      ),
      (vm.uiState.value as RecipeDetailUiState.Content).steps,
    )
  }

  @Test
  fun originalIngredients_shownInPositionOrderWithAllTheirData() = runTest {
    val vm = subscribedViewModel()
    val withIngredients = original.copy(
      ingredients = listOf(
        Ingredient(id = 31, versionId = 7, name = "Salt", unit = MeasurementUnit.TO_TASTE, position = 1),
        Ingredient(
          id = 32, versionId = 7, name = "Onion", quantity = 2.0, unit = MeasurementUnit.PIECE,
          preparation = "chopped", position = 0,
        ),
      )
    )

    details.emit(RecipeWithVersions(recipe = soupRecipe, versions = listOf(withIngredients)))

    assertEquals(
      listOf(
        DetailIngredient(32, "Onion", 2.0, MeasurementUnit.PIECE, "chopped"),
        DetailIngredient(31, "Salt", 0.0, MeasurementUnit.TO_TASTE, ""),
      ),
      (vm.uiState.value as RecipeDetailUiState.Content).ingredients,
    )
  }
}
