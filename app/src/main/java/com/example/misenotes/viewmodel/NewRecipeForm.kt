package com.example.misenotes.viewmodel

import kotlinx.serialization.Serializable

/** Raw text of the new recipe form, as typed. Serializable so it survives process death. */
@Serializable
data class NewRecipeForm(
  val title: String = "",
  val category: String = "",
  val servings: String = "4",
  val prepTime: String = "",
  val cookingTime: String = "",
  val steps: List<StepField> = emptyList(),
  // Saved with the form so step keys stay stable after process death.
  val nextStepKey: Long = 0,
) {
  /** True when closing would lose something typed; servings has a default, so it doesn't count. */
  val hasUserInput: Boolean
    get() = title.isNotBlank() || category.isNotBlank() || prepTime.isNotBlank() || cookingTime.isNotBlank() ||
      steps.any { it.text.isNotBlank() || it.duration.isNotBlank() }
}

/** One step of the form. [key] identifies it while it is moved or removed; it is not a database id. */
@Serializable
data class StepField(val key: Long, val text: String = "", val duration: String = "")
