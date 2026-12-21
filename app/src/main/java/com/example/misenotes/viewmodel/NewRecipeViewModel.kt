package com.example.misenotes.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.misenotes.data.local.RecipesDatabase
import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.data.repository.RecipeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

/** A step taken out of the form, with the place it had, so it can be put back. */
data class RemovedStep(val index: Int, val field: StepField)

/** An ingredient taken out of the form, with the place it had, so it can be put back. */
data class RemovedIngredient(val index: Int, val field: IngredientField)

class NewRecipeViewModel(
  private val savedStateHandle: SavedStateHandle,
  private val repo: RecipeRepository,
) : ViewModel() {

  // Snapshot state, not StateFlow: text fields read it synchronously, so the cursor never jumps.
  var form: NewRecipeForm by mutableStateOf(restore())
    private set

  /** Cheap to compute; read it during composition. */
  val check: NewRecipeCheck get() = validateNewRecipe(form)

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  // The screen stays visible while it closes after a save; a late tap must not insert the recipe again.
  private var saveCompleted = false

  // Buffered so the event waits for the screen to resume collecting (e.g. after rotation or backgrounding).
  private val _saved = Channel<Unit>(Channel.BUFFERED)
  val saved: Flow<Unit> = _saved.receiveAsFlow()

  fun onModeChange(mode: FormMode) = update { it.copy(mode = mode) }
  fun onTitleChange(value: String) = update { it.copy(title = value) }
  fun onDescriptionChange(value: String) = update { it.copy(description = value) }
  fun onVersionNameChange(value: String) = update { it.copy(versionName = value) }
  fun onVersionDescriptionChange(value: String) = update { it.copy(versionDescription = value) }
  fun onServingsChange(value: String) = update { it.copy(servings = value) }
  fun onPrepTimeChange(value: String) = update { it.copy(prepTime = value) }
  fun onCookingTimeChange(value: String) = update { it.copy(cookingTime = value) }

  /**
   * Adds an empty ingredient at the end, opens it in the editor and returns its key; returns null and does nothing
   * while another item is open, so a second quick tap cannot add a second item.
   */
  fun addIngredient(): Long? {
    if (form.editing != null) return null
    val key = form.nextIngredientKey
    update {
      it.copy(
        ingredients = it.ingredients + IngredientField(key),
        nextIngredientKey = key + 1,
        editing = EditTarget(EditTarget.Kind.INGREDIENT, key),
      )
    }
    return key
  }

  /** Opens the ingredient with [key] in the editor; ignored if there is no such ingredient. */
  fun editIngredient(key: Long) {
    if (form.ingredients.none { it.key == key }) return
    update { it.copy(editing = EditTarget(EditTarget.Kind.INGREDIENT, key)) }
  }

  fun onIngredientNameChange(key: Long, value: String) = updateIngredient(key) { it.copy(name = value) }
  fun onIngredientQuantityChange(key: Long, value: String) = updateIngredient(key) { it.copy(quantity = value) }
  fun onIngredientUnitChange(key: Long, unit: MeasurementUnit) = updateIngredient(key) { it.copy(unit = unit) }
  fun onIngredientPreparationChange(key: Long, value: String) =
    updateIngredient(key) { it.copy(preparation = value) }

  /** Removes the ingredient with [key] (closing its editor); returns what is needed to undo it, or null. */
  fun removeIngredient(key: Long): RemovedIngredient? {
    val index = form.ingredients.indexOfFirst { it.key == key }
    if (index < 0) return null
    val removed = RemovedIngredient(index, form.ingredients[index])
    update {
      it.copy(
        ingredients = it.ingredients.filterNot { ingredient -> ingredient.key == key },
        editing = it.editing.takeUnless { target -> target == EditTarget(EditTarget.Kind.INGREDIENT, key) },
      )
    }
    return removed
  }

  /** Puts [removed] back where it was (or at the end if the list is now shorter). */
  fun restoreIngredient(removed: RemovedIngredient) {
    if (form.ingredients.any { it.key == removed.field.key }) return
    update { it.copy(ingredients = it.ingredients.insertedAt(removed.index, removed.field)) }
  }

  /** Moves the ingredient [offset] places (negative = up); returns its new index, or null if it didn't move. */
  fun moveIngredient(key: Long, offset: Int): Int? {
    val target = targetIndex(form.ingredients.indexOfFirst { it.key == key }, offset, form.ingredients.size)
      ?: return null
    update { it.copy(ingredients = it.ingredients.moved(key, target) { ingredient -> ingredient.key }) }
    return target
  }

  /**
   * Adds an empty step at the end, opens it in the editor and returns its key; returns null and does nothing
   * while another item is open, so a second quick tap cannot add a second item.
   */
  fun addStep(): Long? {
    if (form.editing != null) return null
    val key = form.nextStepKey
    update {
      it.copy(
        steps = it.steps + StepField(key),
        nextStepKey = key + 1,
        editing = EditTarget(EditTarget.Kind.STEP, key),
      )
    }
    return key
  }

  /** Opens the step with [key] in the editor; ignored if there is no such step. */
  fun editStep(key: Long) {
    if (form.steps.none { it.key == key }) return
    update { it.copy(editing = EditTarget(EditTarget.Kind.STEP, key)) }
  }

  /** Removes the step with [key] (closing its editor); returns what is needed to undo it, or null. */
  fun removeStep(key: Long): RemovedStep? {
    val index = form.steps.indexOfFirst { it.key == key }
    if (index < 0) return null
    val removed = RemovedStep(index, form.steps[index])
    update {
      it.copy(
        steps = it.steps.filterNot { step -> step.key == key },
        editing = it.editing.takeUnless { target -> target == EditTarget(EditTarget.Kind.STEP, key) },
      )
    }
    return removed
  }

  /** Puts [removed] back where it was (or at the end if the list is now shorter). */
  fun restoreStep(removed: RemovedStep) {
    if (form.steps.any { it.key == removed.field.key }) return
    update { it.copy(steps = it.steps.insertedAt(removed.index, removed.field)) }
  }

  /** Returns the new index of the step, or null if it didn't move. */
  fun moveStepUp(key: Long): Int? = moveStep(key, -1)

  /** Returns the new index of the step, or null if it didn't move. */
  fun moveStepDown(key: Long): Int? = moveStep(key, 1)

  fun onStepTitleChange(key: Long, value: String) = updateStep(key) { it.copy(title = value) }
  fun onStepTextChange(key: Long, value: String) = updateStep(key) { it.copy(text = value) }
  fun onStepDurationChange(key: Long, value: String) = updateStep(key) { it.copy(duration = value) }

  /** Closes the editor; the edited ingredient or step is dropped if nothing was typed in it. */
  fun closeEditor() {
    val target = form.editing ?: return
    update {
      when (target.kind) {
        EditTarget.Kind.INGREDIENT ->
          it.copy(ingredients = it.ingredients.filterNot { field -> field.key == target.key && field.isBlank })
        EditTarget.Kind.STEP ->
          it.copy(steps = it.steps.filterNot { field -> field.key == target.key && field.isBlank })
      }.copy(editing = null)
    }
  }

  /** Saves the form; ignored while a save is running or once one succeeded, when the form is invalid or in version mode. */
  fun save() {
    // A fast double tap can call this twice before recomposition disables the Save button.
    if (_isSaving.value || saveCompleted) return
    val draft = check.draft ?: return
    _isSaving.value = true
    viewModelScope.launch {
      try {
        repo.createRecipe(draft)
        saveCompleted = true
        _saved.send(Unit)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        // TODO: show the save error to the user.
        Log.e("NewRecipeViewModel", "Failed to create recipe", e)
      } finally {
        _isSaving.value = false
      }
    }
  }

  private fun moveStep(key: Long, offset: Int): Int? {
    val target = targetIndex(form.steps.indexOfFirst { it.key == key }, offset, form.steps.size) ?: return null
    update { it.copy(steps = it.steps.moved(key, target) { step -> step.key }) }
    return target
  }

  private fun updateIngredient(key: Long, transform: (IngredientField) -> IngredientField) = update {
    it.copy(ingredients = it.ingredients.map { field -> if (field.key == key) transform(field) else field })
  }

  private fun updateStep(key: Long, transform: (StepField) -> StepField) = update {
    it.copy(steps = it.steps.map { step -> if (step.key == key) transform(step) else step })
  }

  private fun update(transform: (NewRecipeForm) -> NewRecipeForm) {
    form = transform(form)
    savedStateHandle[FORM_KEY] = json.encodeToString(NewRecipeForm.serializer(), form)
  }

  private fun restore(): NewRecipeForm {
    val saved = savedStateHandle.get<String>(FORM_KEY) ?: return NewRecipeForm()
    val restored = runCatching { json.decodeFromString(NewRecipeForm.serializer(), saved) }
      .getOrElse { return NewRecipeForm() }
    // Never hand out a key a restored item already uses: duplicate keys crash Compose's key().
    val minNextStepKey = (restored.steps.maxOfOrNull { it.key } ?: -1) + 1
    val minNextIngredientKey = (restored.ingredients.maxOfOrNull { it.key } ?: -1) + 1
    val editing = restored.editing?.takeIf { target ->
      when (target.kind) {
        EditTarget.Kind.INGREDIENT -> restored.ingredients.any { it.key == target.key }
        EditTarget.Kind.STEP -> restored.steps.any { it.key == target.key }
      }
    }
    return restored.copy(
      nextStepKey = maxOf(restored.nextStepKey, minNextStepKey),
      nextIngredientKey = maxOf(restored.nextIngredientKey, minNextIngredientKey),
      editing = editing,
    )
  }

  class Factory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
      val dao = RecipesDatabase.getInstance(context).recipeDao()
      return NewRecipeViewModel(extras.createSavedStateHandle(), RecipeRepository(dao)) as T
    }
  }

  private companion object {
    const val FORM_KEY = "new_recipe_form"

    // Tolerates fields and enum values an older app version saved, so an update keeps a form in progress.
    val json = Json {
      ignoreUnknownKeys = true
      coerceInputValues = true
    }
  }
}

/** Index [offset] places away from [index], or null if [index] is missing, [offset] is 0 or it falls outside. */
private fun targetIndex(index: Int, offset: Int, size: Int): Int? {
  val target = index + offset
  return if (index < 0 || offset == 0 || target !in 0 until size) null else target
}

private fun <T> List<T>.insertedAt(index: Int, item: T): List<T> =
  toMutableList().apply { add(minOf(index, size), item) }

private fun <T> List<T>.moved(key: Long, target: Int, keyOf: (T) -> Long): List<T> {
  val items = toMutableList()
  val item = items.removeAt(items.indexOfFirst { keyOf(it) == key })
  items.add(target, item)
  return items
}
