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

  // Buffered so the event waits for the screen to resume collecting (e.g. after rotation or backgrounding).
  private val _saved = Channel<Unit>(Channel.BUFFERED)
  val saved: Flow<Unit> = _saved.receiveAsFlow()

  fun onTitleChange(value: String) = update { it.copy(title = value) }
  fun onCategoryChange(value: String) = update { it.copy(category = value) }
  fun onServingsChange(value: String) = update { it.copy(servings = value) }
  fun onPrepTimeChange(value: String) = update { it.copy(prepTime = value) }
  fun onCookingTimeChange(value: String) = update { it.copy(cookingTime = value) }

  /** Adds an empty step at the end and returns its key. */
  fun addStep(): Long {
    val key = form.nextStepKey
    update { it.copy(steps = it.steps + StepField(key), nextStepKey = key + 1) }
    return key
  }

  /** Removes the step with [key]; returns what is needed to undo it, or null if there was no such step. */
  fun removeStep(key: Long): RemovedStep? {
    val index = form.steps.indexOfFirst { it.key == key }
    if (index < 0) return null
    val removed = RemovedStep(index, form.steps[index])
    update { it.copy(steps = it.steps.filterNot { step -> step.key == key }) }
    return removed
  }

  /** Puts [removed] back where it was (or at the end if the list is now shorter). */
  fun restoreStep(removed: RemovedStep) {
    if (form.steps.any { it.key == removed.field.key }) return
    update {
      val steps = it.steps.toMutableList()
      steps.add(minOf(removed.index, steps.size), removed.field)
      it.copy(steps = steps)
    }
  }

  /** Returns the new index of the step, or null if it didn't move. */
  fun moveStepUp(key: Long): Int? = moveStep(key, -1)

  /** Returns the new index of the step, or null if it didn't move. */
  fun moveStepDown(key: Long): Int? = moveStep(key, 1)

  fun onStepTextChange(key: Long, value: String) = updateStep(key) { it.copy(text = value) }
  fun onStepDurationChange(key: Long, value: String) = updateStep(key) { it.copy(duration = value) }

  /** Saves the form; ignored while a save is running or the form is invalid. */
  fun save() {
    // A fast double tap can call this twice before recomposition disables the Save button.
    if (_isSaving.value) return
    val draft = check.draft ?: return
    _isSaving.value = true
    viewModelScope.launch {
      try {
        repo.createRecipe(draft)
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
    val index = form.steps.indexOfFirst { it.key == key }
    val target = index + offset
    if (index < 0 || target !in form.steps.indices) return null
    update {
      val steps = it.steps.toMutableList()
      steps[index] = steps[target].also { steps[target] = steps[index] }
      it.copy(steps = steps)
    }
    return target
  }

  private fun updateStep(key: Long, transform: (StepField) -> StepField) = update {
    it.copy(steps = it.steps.map { step -> if (step.key == key) transform(step) else step })
  }

  private fun update(transform: (NewRecipeForm) -> NewRecipeForm) {
    form = transform(form)
    savedStateHandle[FORM_KEY] = Json.encodeToString(NewRecipeForm.serializer(), form)
  }

  private fun restore(): NewRecipeForm {
    val json = savedStateHandle.get<String>(FORM_KEY) ?: return NewRecipeForm()
    val restored = runCatching { Json.decodeFromString(NewRecipeForm.serializer(), json) }
      .getOrElse { return NewRecipeForm() }
    // Never hand out a key a restored step already uses: duplicate keys crash Compose's key().
    val minNextKey = (restored.steps.maxOfOrNull { it.key } ?: -1) + 1
    return restored.copy(nextStepKey = maxOf(restored.nextStepKey, minNextKey))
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
  }
}
