package com.example.misenotes.viewmodel

import com.example.misenotes.data.local.entity.MeasurementUnit
import kotlinx.serialization.Serializable

/** Whether the form creates a new recipe or a version of another one. */
@Serializable
enum class FormMode { NEW, VERSION }

/** The ingredient or step open in the editor; [key] is its [IngredientField.key] or [StepField.key]. */
@Serializable
data class EditTarget(val kind: Kind, val key: Long) {
  @Serializable
  enum class Kind { INGREDIENT, STEP }
}

/** Raw text of the new recipe form, as typed. Serializable so it survives process death. */
@Serializable
data class NewRecipeForm(
  val mode: FormMode = FormMode.NEW,
  val title: String = "",
  val description: String = "",
  val category: String = "",
  // Version mode only and never saved until versions exist; kept apart so switching modes mixes nothing.
  val versionName: String = "",
  val versionDescription: String = "",
  val servings: String = "4",
  val prepTime: String = "",
  val cookingTime: String = "",
  val ingredients: List<IngredientField> = emptyList(),
  val steps: List<StepField> = emptyList(),
  // Saved with the form so the editor reopens after rotation or process death.
  val editing: EditTarget? = null,
  // Saved with the form so keys stay stable after process death.
  val nextIngredientKey: Long = 0,
  val nextStepKey: Long = 0,
) {
  /** True when closing would lose something typed; servings and mode have defaults, so they don't count. */
  val hasUserInput: Boolean
    get() = listOf(title, description, category, versionName, versionDescription, prepTime, cookingTime)
      .any { it.isNotBlank() } ||
      ingredients.any { !it.isBlank } || steps.any { !it.isBlank }
}

/** One ingredient of the form. [key] identifies it while it is moved or removed; it is not a database id. */
@Serializable
data class IngredientField(
  val key: Long,
  val name: String = "",
  val quantity: String = "",
  val unit: MeasurementUnit = MeasurementUnit.GRAM,
  val preparation: String = "",
) {
  /** Nothing typed; the unit alone does not count. */
  val isBlank: Boolean get() = name.isBlank() && quantity.isBlank() && preparation.isBlank()
}

/** One step of the form. [key] identifies it while it is moved or removed; it is not a database id. */
@Serializable
data class StepField(val key: Long, val title: String = "", val text: String = "", val duration: String = "") {
  val isBlank: Boolean get() = title.isBlank() && text.isBlank() && duration.isBlank()
}
