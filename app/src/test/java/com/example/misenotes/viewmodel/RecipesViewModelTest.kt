package com.example.misenotes.viewmodel

import com.example.misenotes.data.local.dao.RecipeDao
import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step
import com.example.misenotes.data.local.relation.RecipeSummary
import com.example.misenotes.data.local.relation.RecipeWithVersions
import com.example.misenotes.data.repository.RecipeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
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
class RecipesViewModelTest {

  private val soup = RecipeSummary(Recipe(id = 1, title = "Soup"), servings = 2)
  private val cake = RecipeSummary(Recipe(id = 2, title = "Cake"), servings = 8)

  private val summaries = MutableStateFlow(listOf(soup, cake))
  private val deleted = mutableListOf<Recipe>()
  private var failDelete = false

  private val fakeDao = object : RecipeDao() {
    override fun observeRecipeSummaries(): Flow<List<RecipeSummary>> = summaries
    override suspend fun deleteRecipe(recipe: Recipe) {
      if (failDelete) throw IllegalStateException("disk full")
      deleted += recipe
      summaries.update { list -> list.filterNot { it.recipe.id == recipe.id } }
    }
    override suspend fun insertRecipe(recipe: Recipe): Long = error("not used")
    override suspend fun insertVersion(recipeVersion: RecipeVersion): Long = error("not used")
    override suspend fun updateRecipe(recipe: Recipe) = error("not used")
    override fun observeRecipeWithVersions(id: Long): Flow<RecipeWithVersions?> = error("not used")
    override suspend fun insertIngredients(ingredients: List<Ingredient>) = error("not used")
    override suspend fun insertSteps(steps: List<Step>) = error("not used")
    override fun observeRecipeById(id: Long): Flow<Recipe?> = error("not used")
  }

  @Before
  fun setUp() {
    Dispatchers.setMain(UnconfinedTestDispatcher())
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private fun TestScope.newViewModel(): RecipesViewModel {
    val vm = RecipesViewModel(RecipeRepository(fakeDao))
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.recipes.collect {} }
    return vm
  }

  @Test
  fun requestDelete_hidesRecipeWithoutDeletingIt() = runTest {
    val vm = newViewModel()

    vm.requestDelete(soup.recipe)

    assertEquals(listOf(cake), vm.recipes.value)
    assertEquals(emptyList<Recipe>(), deleted)
  }

  @Test
  fun undoDelete_restoresRecipeAndNeverDeletesIt() = runTest {
    val vm = newViewModel()

    vm.requestDelete(soup.recipe)
    vm.undoDelete(soup.recipe.id)
    vm.commitDelete(soup.recipe.id)

    assertEquals(listOf(soup, cake), vm.recipes.value)
    assertEquals(emptyList<Recipe>(), deleted)
  }

  @Test
  fun commitDelete_deletesOnce_evenWhenCalledTwice() = runTest {
    val vm = newViewModel()

    vm.requestDelete(soup.recipe)
    vm.commitDelete(soup.recipe.id)
    vm.commitDelete(soup.recipe.id)

    assertEquals(listOf(soup.recipe), deleted)
    assertEquals(listOf(cake), vm.recipes.value)
  }

  @Test
  fun commitDelete_ignoresRecipeThatIsNotPending() = runTest {
    val vm = newViewModel()

    vm.requestDelete(soup.recipe)
    vm.commitDelete(cake.recipe.id)

    assertEquals(emptyList<Recipe>(), deleted)
    assertEquals(listOf(cake), vm.recipes.value)
  }

  @Test
  fun requestDelete_commitsThePreviousPendingRecipe() = runTest {
    val vm = newViewModel()

    vm.requestDelete(soup.recipe)
    vm.requestDelete(cake.recipe)

    assertEquals(listOf(soup.recipe), deleted)
    assertEquals(emptyList<RecipeSummary>(), vm.recipes.value)

    vm.undoDelete(cake.recipe.id)
    assertEquals(listOf(cake), vm.recipes.value)
  }

  @Test
  fun commitDelete_whenDeleteFails_showsRecipeAgain() = runTest {
    val vm = newViewModel()
    failDelete = true

    vm.requestDelete(soup.recipe)
    vm.commitDelete(soup.recipe.id)

    assertEquals(emptyList<Recipe>(), deleted)
    assertEquals(listOf(soup, cake), vm.recipes.value)
  }
}
