package com.example.misenotes.viewmodel

import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.data.repository.IngredientDraft
import com.example.misenotes.data.repository.RecipeDraft
import com.example.misenotes.data.repository.StepDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NewRecipeValidationTest {

  @Test
  fun parseMinutes_acceptsBlankAndWholeNumbersUpToOneDay() {
    assertEquals(0, parseMinutes(""))
    assertEquals(0, parseMinutes("  "))
    assertEquals(0, parseMinutes("0"))
    assertEquals(15, parseMinutes(" 15 "))
    assertEquals(1440, parseMinutes("1440"))
  }

  @Test
  fun parseMinutes_rejectsOutOfRangeSignsDecimalsAndText() {
    assertNull(parseMinutes("1441"))
    assertNull(parseMinutes("-1"))
    assertNull(parseMinutes("+5"))
    assertNull(parseMinutes("1.5"))
    assertNull(parseMinutes("abc"))
    assertNull(parseMinutes("99999999999"))
  }

  @Test
  fun parseServings_acceptsOnlyPositiveNumbers() {
    assertEquals(4, parseServings("4"))
    assertNull(parseServings("0"))
    assertNull(parseServings(""))
  }

  @Test
  fun blankTitle_isAnErrorAndGivesNoDraft() {
    val check = validateNewRecipe(NewRecipeForm(title = "   "))

    assertTrue(check.errors.title)
    assertNull(check.draft)
  }

  @Test
  fun prepTimeOverOneDay_isAnError() {
    val check = validateNewRecipe(NewRecipeForm(title = "Soup", prepTime = "2000"))

    assertTrue(check.errors.prepTime)
    assertFalse(check.errors.cookingTime)
    assertNull(check.draft)
  }

  @Test
  fun invalidStepMinutes_reportsThatStepKey() {
    val form = NewRecipeForm(
      title = "Soup",
      steps = listOf(StepField(key = 3, text = "Boil", duration = "5"), StepField(key = 7, text = "Stir", duration = "x")),
    )

    val check = validateNewRecipe(form)

    assertEquals(setOf(7L), check.errors.stepDurations)
    assertNull(check.draft)
  }

  @Test
  fun blankSteps_areDroppedAndTheRestKeepTheirOrder() {
    val form = NewRecipeForm(
      title = "Soup",
      steps = listOf(
        StepField(key = 0, text = "Chop"),
        StepField(key = 1, text = "  ", duration = "4"),
        StepField(key = 2, text = "Boil", duration = "0"),
        StepField(key = 3, text = "Serve", duration = "2"),
      ),
    )

    val draft = validateNewRecipe(form).draft

    assertEquals(
      listOf(
        StepDraft(text = "Chop"),
        StepDraft(text = "Boil", durationMin = null),
        StepDraft(text = "Serve", durationMin = 2),
      ),
      draft?.steps,
    )
  }

  @Test
  fun validForm_givesDraftWithUntrimmedTextAndNumericTimes() {
    val form = NewRecipeForm(title = " Soup ", category = " Starters ", servings = "3", prepTime = "10", cookingTime = "")

    val check = validateNewRecipe(form)

    assertFalse(check.errors.hasAny)
    assertEquals(
      RecipeDraft(title = " Soup ", category = " Starters ", servings = 3, prepTimeMin = 10, cookingTimeMin = 0),
      check.draft,
    )
  }

  @Test
  fun hasUserInput_ignoresServingsAndUntouchedSteps() {
    assertFalse(NewRecipeForm(servings = "8", steps = listOf(StepField(key = 0))).hasUserInput)
    assertTrue(NewRecipeForm(steps = listOf(StepField(key = 0, duration = "5"))).hasUserInput)
    assertTrue(NewRecipeForm(cookingTime = "5").hasUserInput)
  }

  @Test
  fun hasUserInput_countsIngredientsStepTitlesAndDescriptions() {
    assertFalse(NewRecipeForm(mode = FormMode.VERSION, ingredients = listOf(IngredientField(key = 0))).hasUserInput)
    assertTrue(NewRecipeForm(ingredients = listOf(IngredientField(key = 0, quantity = "2"))).hasUserInput)
    assertTrue(NewRecipeForm(steps = listOf(StepField(key = 0, title = "Mix"))).hasUserInput)
    assertTrue(NewRecipeForm(description = "Grandma's").hasUserInput)
    assertTrue(NewRecipeForm(versionName = "Dairy-free").hasUserInput)
    assertTrue(NewRecipeForm(versionDescription = "No milk").hasUserInput)
  }

  @Test
  fun ingredients_blankOnesAreDroppedAndToTasteNeedsNoQuantity() {
    val form = NewRecipeForm(
      title = "Soup",
      description = "Warm",
      ingredients = listOf(
        IngredientField(key = 0, name = "Flour", quantity = "1/2", unit = MeasurementUnit.CUP, preparation = "sifted"),
        IngredientField(key = 1, unit = MeasurementUnit.LITER),
        IngredientField(key = 2, name = "Salt", quantity = "junk", unit = MeasurementUnit.TO_TASTE),
      ),
    )

    val check = validateNewRecipe(form)

    assertFalse(check.errors.hasAny)
    assertEquals("Warm", check.draft?.description)
    assertEquals(
      listOf(
        IngredientDraft("Flour", 0.5, MeasurementUnit.CUP, "sifted"),
        IngredientDraft("Salt", 0.0, MeasurementUnit.TO_TASTE),
      ),
      check.draft?.ingredients,
    )
  }

  @Test
  fun ingredientWithoutName_reportsThatKey() {
    val form = NewRecipeForm(title = "Soup", ingredients = listOf(IngredientField(key = 4, quantity = "2")))

    val check = validateNewRecipe(form)

    assertEquals(NewRecipeErrors(ingredientNames = setOf(4)), check.errors)
    assertNull(check.draft)
  }

  @Test
  fun ingredientWithMissingOrInvalidQuantity_reportsThatKey() {
    val form = NewRecipeForm(
      title = "Soup",
      ingredients = listOf(
        IngredientField(key = 1, name = "Flour", quantity = "2"),
        IngredientField(key = 2, name = "Milk"),
        IngredientField(key = 3, name = "Eggs", quantity = "1/0", unit = MeasurementUnit.PIECE),
      ),
    )

    val check = validateNewRecipe(form)

    assertEquals(NewRecipeErrors(ingredientQuantities = setOf(2, 3)), check.errors)
    assertNull(check.draft)
  }

  @Test
  fun stepWithOnlyATitle_isKept() {
    val form = NewRecipeForm(title = "Soup", steps = listOf(StepField(key = 0, title = "Boil"), StepField(key = 1)))

    assertEquals(listOf(StepDraft(title = "Boil", text = "")), validateNewRecipe(form).draft?.steps)
  }

  @Test
  fun versionMode_givesNoDraftAndNoErrors() {
    val valid = NewRecipeForm(mode = FormMode.VERSION, title = "Soup")

    assertEquals(NewRecipeCheck(NewRecipeErrors(), draft = null), validateNewRecipe(valid))
    assertEquals(NewRecipeCheck(NewRecipeErrors(), draft = null), validateNewRecipe(valid.copy(title = "", servings = "x")))
  }
}
