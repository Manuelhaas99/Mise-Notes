package com.example.misenotes.viewmodel

import com.example.misenotes.data.local.dao.RecipeDao
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.relation.RecipeDetail
import com.example.misenotes.data.local.relation.RecipeSummary
import com.example.misenotes.data.repository.RecipeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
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
  private val details = MutableSharedFlow<RecipeDetail?>()

  private val fakeDao = object : RecipeDao() {
    override fun observeRecipeDetail(id: Long): Flow<RecipeDetail?> = details
    override suspend fun insertRecipe(recipe: Recipe): Long = error("not used")
    override suspend fun insertVersion(recipeVersion: RecipeVersion): Long = error("not used")
    override suspend fun updateRecipe(recipe: Recipe) = error("not used")
    override suspend fun deleteRecipe(recipe: Recipe) = error("not used")
    override fun observeRecipeSummaries(): Flow<List<RecipeSummary>> = error("not used")
    override fun observeRecipeById(id: Long): Flow<Recipe?> = error("not used")
  }

  private val soup = RecipeDetail(
    recipe = Recipe(id = 1, title = "Soup", category = "Starters"),
    servings = 3,
    prepTimeMin = 10,
    cookingTimeMin = 25,
  )

  @Before
  fun setUp() {
    Dispatchers.setMain(UnconfinedTestDispatcher())
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun startsLoading_thenShowsContent() = runTest {
    val vm = RecipeDetailViewModel(recipeId = 1, repo = RecipeRepository(fakeDao))
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    // The SharedFlow has no replay: wait until stateIn subscribes so no emission is dropped.
    details.subscriptionCount.first { it > 0 }

    assertEquals(RecipeDetailUiState.Loading, vm.uiState.value)

    details.emit(soup)

    assertEquals(
      RecipeDetailUiState.Content(title = "Soup", category = "Starters", servings = 3, totalTimeMin = 35),
      vm.uiState.value
    )
  }

  @Test
  fun missingRecipe_showsNotFound() = runTest {
    val vm = RecipeDetailViewModel(recipeId = 1, repo = RecipeRepository(fakeDao))
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    // The SharedFlow has no replay: wait until stateIn subscribes so no emission is dropped.
    details.subscriptionCount.first { it > 0 }

    details.emit(null)

    assertEquals(RecipeDetailUiState.NotFound, vm.uiState.value)
  }

  @Test
  fun deletedRecipe_switchesToNotFound() = runTest {
    val vm = RecipeDetailViewModel(recipeId = 1, repo = RecipeRepository(fakeDao))
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    // The SharedFlow has no replay: wait until stateIn subscribes so no emission is dropped.
    details.subscriptionCount.first { it > 0 }

    details.emit(soup)
    assertEquals(RecipeDetailUiState.Content("Soup", "Starters", 3, 35), vm.uiState.value)

    details.emit(null)
    assertEquals(RecipeDetailUiState.NotFound, vm.uiState.value)
  }
}
