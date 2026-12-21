package com.example.misenotes.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.misenotes.R
import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.ui.theme.MiseNotesTheme
import com.example.misenotes.viewmodel.DetailIngredient
import com.example.misenotes.viewmodel.DetailStep
import com.example.misenotes.viewmodel.RecipeDetailUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecipeDetailContentTest {

  @get:Rule
  val composeRule = createComposeRule()

  private val res = InstrumentationRegistry.getInstrumentation().targetContext.resources

  @Test
  fun content_showsTitleChipsAndStats() {
    val state = RecipeDetailUiState.Content(
      title = "Pasta carbonara", category = "Italian", servings = 4, totalTimeMin = 35,
      description = "", ingredients = emptyList(),
      steps = emptyList(),
    )
    composeRule.setContent {
      MiseNotesTheme { RecipeDetailContent(state, recipeId = 1, onBack = {}) }
    }

    composeRule.onNodeWithText("Pasta carbonara").assertIsDisplayed()
    composeRule.onNodeWithText(res.getString(R.string.detail_original_recipe)).assertIsDisplayed()
    composeRule.onNodeWithContentDescription(res.getString(R.string.detail_category, "Italian")).assertIsDisplayed()
    composeRule.onNodeWithContentDescription(res.getQuantityString(R.plurals.recipe_minutes, 35, 35)).assertIsDisplayed()
    composeRule.onNodeWithContentDescription(res.getQuantityString(R.plurals.recipe_servings, 4, 4)).assertIsDisplayed()
    composeRule.onNodeWithContentDescription(res.getString(R.string.stat_ingredients_not_set)).assertIsDisplayed()
  }

  @Test
  fun content_withoutTimeOrCategory_showsPlaceholders() {
    val state = RecipeDetailUiState.Content(
      title = "Toast", category = "", servings = 1, totalTimeMin = 0,
      description = "", ingredients = emptyList(), steps = emptyList(),
    )
    composeRule.setContent {
      MiseNotesTheme { RecipeDetailContent(state, recipeId = 2, onBack = {}) }
    }

    composeRule.onNodeWithContentDescription(res.getString(R.string.stat_time_not_set)).assertIsDisplayed()
    composeRule.onNodeWithContentDescription(res.getString(R.string.detail_category, ""), substring = true)
      .assertDoesNotExist()
  }

  @Test
  fun notFound_showsBackButton() {
    var backCalls = 0
    composeRule.setContent {
      MiseNotesTheme { RecipeDetailContent(RecipeDetailUiState.NotFound, recipeId = 1, onBack = { backCalls++ }) }
    }

    composeRule.onNodeWithText(res.getString(R.string.detail_not_found)).assertIsDisplayed()
    composeRule.onNodeWithText(res.getString(R.string.detail_back_to_list)).performClick()

    assertEquals(1, backCalls)
  }

  @Test
  fun content_withSteps_showsStepsSection() {
    val state = RecipeDetailUiState.Content(
      title = "Soup", category = "", servings = 2, totalTimeMin = 0, description = "", ingredients = emptyList(),
      steps = listOf(
        DetailStep(id = 1, title = "", text = "Chop the onion", durationMin = 8),
        DetailStep(id = 2, title = "", text = "Boil", durationMin = null),
      ),
    )
    composeRule.setContent {
      MiseNotesTheme { RecipeDetailContent(state, recipeId = 1, onBack = {}) }
    }

    composeRule.onNodeWithText(res.getString(R.string.section_steps)).assertExists()
    composeRule.onNodeWithText("Chop the onion", useUnmergedTree = true).assertExists()
    composeRule.onNodeWithText("Boil", useUnmergedTree = true).assertExists()
    composeRule.onNodeWithContentDescription(res.getQuantityString(R.plurals.recipe_minutes, 8, 8), useUnmergedTree = true)
      .assertExists()
  }

  @Test
  fun content_withoutSteps_hidesStepsSection() {
    val state = RecipeDetailUiState.Content(
      title = "Soup", category = "", servings = 2, totalTimeMin = 0,
      description = "", ingredients = emptyList(), steps = emptyList(),
    )
    composeRule.setContent {
      MiseNotesTheme { RecipeDetailContent(state, recipeId = 1, onBack = {}) }
    }

    composeRule.onNodeWithText(res.getString(R.string.section_steps)).assertDoesNotExist()
  }

  @Test
  fun content_showsDescriptionIngredientsAndStepTitles() {
    val state = RecipeDetailUiState.Content(
      title = "Soup", category = "", servings = 2, totalTimeMin = 0, description = "Warm and simple",
      ingredients = listOf(
        DetailIngredient(id = 1, name = "leeks", quantity = 2.0, unit = MeasurementUnit.PIECE, preparation = "sliced"),
        DetailIngredient(id = 2, name = "milk", quantity = 0.5, unit = MeasurementUnit.CUP, preparation = ""),
        DetailIngredient(id = 3, name = "Salt", quantity = 0.0, unit = MeasurementUnit.TO_TASTE, preparation = ""),
      ),
      steps = listOf(DetailStep(id = 1, title = "Boil everything", text = "", durationMin = null)),
    )
    composeRule.setContent {
      MiseNotesTheme { RecipeDetailContent(state, recipeId = 1, onBack = {}) }
    }

    composeRule.onNodeWithText("Warm and simple").assertExists()
    composeRule.onNodeWithContentDescription(res.getQuantityString(R.plurals.recipe_ingredients, 3, 3)).assertExists()
    composeRule.onNodeWithText(res.getString(R.string.section_ingredients)).assertExists()
    composeRule.onNodeWithText("2 leeks, sliced").assertExists()
    composeRule.onNodeWithText("1/2 cup milk").assertExists()
    composeRule.onNodeWithText("Salt, to taste").assertExists()
    composeRule.onNodeWithText("Boil everything", useUnmergedTree = true).assertExists()
  }

  @Test
  fun content_withoutIngredients_hidesTheirSection() {
    val state = RecipeDetailUiState.Content(
      title = "Soup", category = "", servings = 2, totalTimeMin = 0,
      description = "", ingredients = emptyList(), steps = emptyList(),
    )
    composeRule.setContent {
      MiseNotesTheme { RecipeDetailContent(state, recipeId = 1, onBack = {}) }
    }

    composeRule.onNodeWithText(res.getString(R.string.section_ingredients)).assertDoesNotExist()
  }
}
