package com.example.misenotes.ui.screens

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.misenotes.R
import com.example.misenotes.data.local.RecipesDatabase
import com.example.misenotes.data.repository.RecipeRepository
import com.example.misenotes.ui.theme.MiseNotesTheme
import com.example.misenotes.viewmodel.MAX_MINUTES
import com.example.misenotes.viewmodel.NewRecipeViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NewRecipeScreenTest {

  @get:Rule
  val composeRule = createComposeRule()

  private val context = InstrumentationRegistry.getInstrumentation().targetContext
  private val res = context.resources
  private lateinit var db: RecipesDatabase
  private lateinit var viewModel: NewRecipeViewModel
  private var savedCalls = 0

  @Before
  fun setUp() {
    db = Room.inMemoryDatabaseBuilder(context, RecipesDatabase::class.java).build()
    viewModel = NewRecipeViewModel(SavedStateHandle(), RecipeRepository(db.recipeDao()))
    composeRule.setContent {
      MiseNotesTheme { NewRecipeScreen(viewModel, onBack = {}, onSaved = { savedCalls++ }) }
    }
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun save_withMovedSteps_storesThemInTheNewOrder() {
    composeRule.onNodeWithText(res.getString(R.string.field_recipe_name)).performTextInput("Soup")
    composeRule.onNodeWithText(res.getString(R.string.field_prep_time)).performTextInput("10")
    val addStep = composeRule.onNodeWithText(res.getString(R.string.action_add_step))
    addStep.performScrollTo().performClick()
    addStep.performScrollTo().performClick()
    val stepFields = composeRule.onAllNodesWithText(res.getString(R.string.field_step_text))
    stepFields[0].performScrollTo().performTextInput("Chop")
    stepFields[1].performScrollTo().performTextInput("Boil")

    composeRule.onNodeWithContentDescription(res.getString(R.string.action_move_step_up, 2))
      .performScrollTo()
      .performClick()
    composeRule.onNodeWithText(res.getString(R.string.action_save_recipe)).performClick()

    composeRule.waitUntil(timeoutMillis = 5_000) { savedCalls == 1 }
    val version = runBlocking {
      val id = db.recipeDao().observeRecipeSummaries().first().single().recipe.id
      db.recipeDao().observeRecipeWithVersions(id).first()!!.versions.single()
    }
    assertEquals(listOf("Boil", "Chop"), version.steps.sortedBy { it.position }.map { it.text })
    assertEquals(10, version.version.prepTimeMin)
  }

  @Test
  fun cookingTimeOverOneDay_showsErrorAndDisablesSave() {
    composeRule.onNodeWithText(res.getString(R.string.field_recipe_name)).performTextInput("Soup")
    composeRule.onNodeWithText(res.getString(R.string.field_cooking_time)).performTextInput("2000")

    composeRule.onNodeWithText(res.getString(R.string.field_minutes_error, MAX_MINUTES), useUnmergedTree = true)
      .assertExists()
    composeRule.onNodeWithText(res.getString(R.string.action_save_recipe)).assertIsNotEnabled()
  }
}
