package com.example.misenotes.ui.screens

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.misenotes.R
import com.example.misenotes.data.local.RecipesDatabase
import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.data.repository.RecipeRepository
import com.example.misenotes.ui.theme.MiseNotesTheme
import com.example.misenotes.viewmodel.MAX_MINUTES
import com.example.misenotes.viewmodel.NewRecipeForm
import com.example.misenotes.viewmodel.NewRecipeViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
  private val restorationTester = StateRestorationTester(composeRule)
  private lateinit var db: RecipesDatabase
  private lateinit var viewModel: NewRecipeViewModel
  private var imeBottom = 0
  private var savedCalls = 0

  @Before
  fun setUp() {
    db = Room.inMemoryDatabaseBuilder(context, RecipesDatabase::class.java).build()
    viewModel = NewRecipeViewModel(SavedStateHandle(), RecipeRepository(db.recipeDao()))
    restorationTester.setContent {
      imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
      MiseNotesTheme { NewRecipeScreen(viewModel, onBack = {}, onSaved = { savedCalls++ }) }
    }
  }

  @After
  fun tearDown() {
    db.close()
  }

  private fun text(id: Int, vararg args: Any): SemanticsNodeInteraction =
    composeRule.onNodeWithText(res.getString(id, *args))

  // Add taps are ignored while a sheet is still closing, and the closing keyboard moves the form under the tap.
  private fun waitForNoSheet() {
    composeRule.waitUntil(timeoutMillis = 5_000) { viewModel.form.editing == null }
    Espresso.closeSoftKeyboard()
    composeRule.waitUntil(timeoutMillis = 5_000) { imeBottom == 0 }
    composeRule.waitForIdle()
  }

  private fun addIngredient(name: String, quantity: String) {
    waitForNoSheet()
    text(R.string.action_add_ingredient).performScrollTo().performClick()
    text(R.string.field_ingredient_name).performTextInput(name)
    if (quantity.isNotEmpty()) text(R.string.field_quantity).performTextInput(quantity)
    text(R.string.action_done).performClick()
    text(R.string.action_done).assertDoesNotExist()
  }

  private fun addStep(title: String, instructions: String = "", minutes: String = "") {
    waitForNoSheet()
    text(R.string.action_add_step).performScrollTo().performClick()
    if (title.isNotEmpty()) text(R.string.field_step_title).performTextInput(title)
    if (instructions.isNotEmpty()) text(R.string.field_step_text).performTextInput(instructions)
    if (minutes.isNotEmpty()) text(R.string.field_step_duration).performTextInput(minutes)
    text(R.string.action_done).performClick()
    text(R.string.action_done).assertDoesNotExist()
  }

  // Item changes wait for the sheet to finish closing.
  private fun form(): NewRecipeForm {
    composeRule.waitForIdle()
    return viewModel.form
  }

  private fun ingredientNames() = form().ingredients.map { it.name }

  @Test
  fun publish_storesIngredientsAndStepsAsWritten() {
    text(R.string.field_recipe_name).performTextInput("Soup")
    text(R.string.field_description).performTextInput("Warm")
    text(R.string.field_prep_time).performScrollTo().performTextInput("10")

    waitForNoSheet()
    text(R.string.action_add_ingredient).performScrollTo().performClick()
    text(R.string.ingredient_editor_title_new).assertExists()
    text(R.string.field_ingredient_name).performTextInput("water")
    text(R.string.field_quantity).performTextInput("1")
    composeRule.onNodeWithText("1/2").performClick()
    text(R.string.field_unit).performClick()
    text(R.string.unit_name_cup).performScrollTo().performClick()
    text(R.string.field_preparation).performTextInput("hot")
    text(R.string.action_done).performClick()
    composeRule.onNodeWithText("1 1/2 cups water, hot").assertExists()

    waitForNoSheet()
    text(R.string.action_add_ingredient).performScrollTo().performClick()
    text(R.string.field_ingredient_name).performTextInput("Salt")
    text(R.string.field_unit).performClick()
    text(R.string.unit_name_to_taste).performScrollTo().performClick()
    text(R.string.field_quantity).assertDoesNotExist()
    text(R.string.action_done).performClick()
    composeRule.onNodeWithText("Salt, to taste").assertExists()
    composeRule.onNodeWithText(res.getQuantityString(R.plurals.ingredients_count_items, 2, 2)).assertExists()

    addStep(title = "Chop", instructions = "Cut the leeks", minutes = "5")
    addStep(title = "Boil")
    text(R.string.action_publish_recipe).performClick()

    composeRule.waitUntil(timeoutMillis = 5_000) { savedCalls == 1 }
    val version = runBlocking {
      val id = db.recipeDao().observeRecipeSummaries().first().single().recipe.id
      db.recipeDao().observeRecipeWithVersions(id).first()!!.versions.single()
    }
    assertEquals("Warm", version.version.description)
    assertEquals(10, version.version.prepTimeMin)
    val ingredients = version.ingredients.sortedBy { it.position }
    assertEquals(listOf("water", "Salt"), ingredients.map { it.name })
    assertEquals(listOf(1.5, 0.0), ingredients.map { it.quantity })
    assertEquals(listOf(MeasurementUnit.CUP, MeasurementUnit.TO_TASTE), ingredients.map { it.unit })
    val steps = version.steps.sortedBy { it.position }
    assertEquals(listOf("Chop" to "Cut the leeks", "Boil" to ""), steps.map { it.title to it.text })
    assertEquals(listOf(5, null), steps.map { it.durationMin })
  }

  @Test
  fun cookingTimeOverOneDay_showsErrorAndDisablesPublish() {
    text(R.string.field_recipe_name).performTextInput("Soup")
    text(R.string.action_publish_recipe).assertIsEnabled()
    text(R.string.field_cooking_time).performScrollTo().performTextInput("2000")

    val message = res.getString(R.string.field_minutes_error, MAX_MINUTES)
    text(R.string.field_minutes_error, MAX_MINUTES).assertExists()
    text(R.string.field_cooking_time).assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, message))
    text(R.string.action_publish_recipe).assertIsNotEnabled()
  }

  @Test
  fun removedIngredient_comesBackWithUndo_andComingSoonMessagesDoNotDismissIt() {
    addIngredient("flour", "200")
    addIngredient("milk", "")
    composeRule.onNodeWithText("200 g flour").performScrollTo().performClick()
    text(R.string.ingredient_editor_title_edit).assertExists()
    composeRule.onNodeWithContentDescription(res.getString(R.string.action_remove_ingredient)).performClick()
    text(R.string.ingredient_removed).assertExists()
    assertEquals(listOf("milk"), ingredientNames())

    text(R.string.action_draft).performClick()
    text(R.string.action_add_photo).performScrollTo().performClick()
    text(R.string.action_undo).performClick()

    composeRule.onNodeWithText("200 g flour").assertExists()
    assertEquals(listOf("flour", "milk"), ingredientNames())
    text(R.string.photo_coming_soon).assertExists()
    text(R.string.draft_coming_soon).assertDoesNotExist()
  }

  @Test
  fun removedStepWithOnlyATitle_offersUndo() {
    addStep(title = "Boil")
    composeRule.onNodeWithText("Boil").performClick()
    composeRule.onNodeWithContentDescription(res.getString(R.string.action_remove_step, 1)).performClick()
    assertTrue(form().steps.isEmpty())

    text(R.string.action_undo).performClick()

    assertEquals("Boil", form().steps.single().title)
  }

  @Test
  fun blankItem_isDroppedWithoutUndo() {
    waitForNoSheet()
    text(R.string.action_add_ingredient).performScrollTo().performClick()
    composeRule.onNodeWithContentDescription(res.getString(R.string.action_remove_ingredient)).performClick()
    text(R.string.action_undo).assertDoesNotExist()

    waitForNoSheet()
    text(R.string.action_add_step).performScrollTo().performClick()
    text(R.string.action_done).performClick()

    assertTrue(form().ingredients.isEmpty())
    assertTrue(form().steps.isEmpty())
  }

  @Test
  fun twoQuickTaps_addOnlyOneItem() {
    val addIngredient = text(R.string.action_add_ingredient).fetchSemanticsNode().config[SemanticsActions.OnClick].action!!
    val addStep = text(R.string.action_add_step).fetchSemanticsNode().config[SemanticsActions.OnClick].action!!

    composeRule.runOnUiThread {
      addIngredient()
      addIngredient()
      addStep()
    }

    assertEquals(1, form().ingredients.size)
    assertTrue(form().steps.isEmpty())
  }

  @Test
  fun invalidQuantityAndMinutes_showOnTheRowAndTheCard() {
    addIngredient("flour", "a lot")
    composeRule.onNodeWithText("a lot g flour").assertTextContains(res.getString(R.string.ingredient_quantity_invalid))

    addStep(title = "Boil", minutes = "2000")
    composeRule.onNodeWithText("Boil").assertTextContains(res.getString(R.string.step_time_invalid))
  }

  @Test
  fun requiredFields_reportBeingEmptyOnlyAfterLeavingThem() {
    waitForNoSheet()
    text(R.string.action_add_ingredient).performScrollTo().performClick()
    text(R.string.ingredient_name_missing).assertDoesNotExist()
    text(R.string.field_quantity).performClick()
    composeRule.onNode(hasText(res.getString(R.string.field_ingredient_name))).assertTextContains(
      res.getString(R.string.ingredient_name_missing)
    )
    text(R.string.field_quantity_error).assertDoesNotExist()
    text(R.string.field_preparation).performClick()
    text(R.string.field_quantity).assertTextContains(res.getString(R.string.field_quantity_error))
  }

  @Test
  fun stepWithOnlyMinutes_showsTheNoteThatItIsNotSaved() {
    val note = res.getQuantityString(R.plurals.steps_blank_hint, 1, 1)
    waitForNoSheet()
    text(R.string.action_add_step).performScrollTo().performClick()
    text(R.string.field_step_duration).performTextInput("5")
    composeRule.onNodeWithText(note).assertDoesNotExist()
    text(R.string.action_done).performClick()

    composeRule.onNodeWithText(note).assertExists()
  }

  @Test
  fun draggingTheHandle_reordersTheIngredients() {
    listOf("flour", "sugar", "salt").forEach { addIngredient(it, "1") }

    composeRule.onNodeWithText("1 g flour").performScrollTo().performTouchInput {
      down(Offset(20.dp.toPx(), centerY))
      repeat(10) { moveBy(Offset(0f, 11.dp.toPx())) }
      up()
    }

    assertEquals(listOf("sugar", "salt", "flour"), ingredientNames())
  }

  @Test
  fun tappingTheHandleWithoutDragging_opensTheEditor() {
    addIngredient("flour", "1")
    waitForNoSheet()

    composeRule.onNodeWithText("1 g flour").performScrollTo().performTouchInput {
      click(Offset(20.dp.toPx(), centerY))
    }

    text(R.string.ingredient_editor_title_edit).assertExists()
    assertEquals(listOf("flour"), ingredientNames())
  }

  @Test
  fun moveActions_reorderIngredientsAndSteps() {
    listOf("flour", "sugar").forEach { addIngredient(it, "1") }
    val row = composeRule.onNodeWithText("1 g sugar").fetchSemanticsNode()
    val action = row.config[SemanticsActions.CustomActions].single()
    assertEquals(res.getString(R.string.action_move_ingredient_up), action.label)
    composeRule.runOnUiThread { action.action() }
    assertEquals(listOf("sugar", "flour"), ingredientNames())

    addStep(title = "Boil")
    addStep(title = "Chop")
    composeRule.onNodeWithText("Chop").performClick()
    text(R.string.step_number, 2).assertExists()
    composeRule.onNodeWithContentDescription(res.getString(R.string.action_move_step_earlier)).performClick()
    text(R.string.step_number, 1).assertExists()
    assertEquals(listOf("Chop", "Boil"), form().steps.map { it.title })
  }

  @Test
  fun openEditor_keepsItsTitleAndTextAfterStateRestoration() {
    waitForNoSheet()
    text(R.string.action_add_ingredient).performScrollTo().performClick()
    text(R.string.field_ingredient_name).performTextInput("flo")

    restorationTester.emulateSavedInstanceStateRestore()

    text(R.string.ingredient_editor_title_new).assertExists()
    text(R.string.field_ingredient_name).performTextReplacement("flour")
    assertEquals(listOf("flour"), ingredientNames())
  }

  @Test
  fun versionMode_isVisualOnly_andKeepsBothTexts() {
    text(R.string.field_recipe_name).performTextInput("Soup")
    addIngredient("flour", "200")
    text(R.string.mode_version_of_another).performScrollTo().performClick()

    text(R.string.new_version_title).assertExists()
    text(R.string.version_hint).assertExists()
    composeRule.onNodeWithText("200 g flour").assertDoesNotExist()
    text(R.string.action_save_version).assertIsNotEnabled()
    text(R.string.field_version_name).performTextInput("Dairy-free")
    text(R.string.action_choose_base).performScrollTo().performClick()
    text(R.string.versions_coming_soon).assertExists()

    text(R.string.mode_new_recipe).performScrollTo().performClick()
    text(R.string.field_recipe_name).assertTextContains("Soup")
    composeRule.onNodeWithText("200 g flour").assertExists()
    assertEquals("Dairy-free", form().versionName)
  }
}
