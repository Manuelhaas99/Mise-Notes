package com.example.misenotes.viewmodel

import androidx.compose.runtime.Immutable
import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.data.repository.IngredientDraft
import com.example.misenotes.data.repository.RecipeDraft
import com.example.misenotes.data.repository.StepDraft

/** Upper limit of every minutes field: one day. */
const val MAX_MINUTES = 1440

/** Blank → 0; whole number 0..[MAX_MINUTES] (surrounding spaces ignored) → value; anything else → null. */
fun parseMinutes(text: String): Int? {
  val trimmed = text.trim()
  if (trimmed.isEmpty()) return 0
  // toIntOrNull accepts a leading sign, which a minutes field should not.
  if (!trimmed.all { it in '0'..'9' }) return null
  return trimmed.toIntOrNull()?.takeIf { it <= MAX_MINUTES }
}

/** Whole number greater than 0 → value; anything else → null. */
fun parseServings(text: String): Int? = text.toIntOrNull()?.takeIf { it > 0 }

// Sets are read-only here, so rows and cards can skip recomposition while the user types.
@Immutable
data class NewRecipeErrors(
  // Blank title disables Save without a message.
  val title: Boolean = false,
  val servings: Boolean = false,
  val prepTime: Boolean = false,
  val cookingTime: Boolean = false,
  /** [StepField.key] of every step with invalid minutes. */
  val stepDurations: Set<Long> = emptySet(),
  /** [IngredientField.key] of every ingredient with something typed but no name. */
  val ingredientNames: Set<Long> = emptySet(),
  /** [IngredientField.key] of every ingredient whose quantity is missing or invalid (except "to taste"). */
  val ingredientQuantities: Set<Long> = emptySet(),
) {
  val hasAny: Boolean
    get() = title || servings || prepTime || cookingTime || stepDurations.isNotEmpty() ||
      ingredientNames.isNotEmpty() || ingredientQuantities.isNotEmpty()
}

/** In [FormMode.NEW], [draft] is non-null exactly when [errors] has none. */
data class NewRecipeCheck(val errors: NewRecipeErrors, val draft: RecipeDraft?)

/**
 * Validates [form]. Blank ingredients and steps (no title and no text) are left out of the draft; a step with
 * 0 minutes gets no duration; a "to taste" ingredient gets quantity 0. Version mode can't be saved yet, so it
 * gives no draft and no errors.
 */
fun validateNewRecipe(form: NewRecipeForm): NewRecipeCheck {
  if (form.mode == FormMode.VERSION) return NewRecipeCheck(NewRecipeErrors(), draft = null)
  val servings = parseServings(form.servings)
  val prepTime = parseMinutes(form.prepTime)
  val cookingTime = parseMinutes(form.cookingTime)
  val stepMinutes = form.steps.associate { it.key to parseMinutes(it.duration) }
  val ingredients = form.ingredients.filterNot { it.isBlank }
  val quantities = ingredients.associate {
    it.key to if (it.unit == MeasurementUnit.TO_TASTE) 0.0 else parseQuantity(it.quantity)
  }
  val errors = NewRecipeErrors(
    title = form.title.isBlank(),
    servings = servings == null,
    prepTime = prepTime == null,
    cookingTime = cookingTime == null,
    stepDurations = stepMinutes.filterValues { it == null }.keys,
    ingredientNames = ingredients.filter { it.name.isBlank() }.map { it.key }.toSet(),
    ingredientQuantities = quantities.filterValues { it == null }.keys,
  )
  if (errors.hasAny) return NewRecipeCheck(errors, draft = null)
  val draft = RecipeDraft(
    title = form.title,
    description = form.description,
    servings = servings!!,
    prepTimeMin = prepTime!!,
    cookingTimeMin = cookingTime!!,
    ingredients = ingredients.map {
      IngredientDraft(name = it.name, quantity = quantities.getValue(it.key)!!, unit = it.unit, preparation = it.preparation)
    },
    steps = form.steps
      .filter { it.title.isNotBlank() || it.text.isNotBlank() }
      .map {
        StepDraft(title = it.title, text = it.text, durationMin = stepMinutes[it.key]?.takeIf { minutes -> minutes > 0 })
      },
  )
  return NewRecipeCheck(errors, draft)
}
