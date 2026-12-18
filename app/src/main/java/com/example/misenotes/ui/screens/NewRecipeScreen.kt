package com.example.misenotes.ui.screens

import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.misenotes.R
import com.example.misenotes.ui.components.BottomActionBar
import com.example.misenotes.ui.components.StepEditorCard
import com.example.misenotes.ui.theme.MiseNotesTheme
import com.example.misenotes.viewmodel.MAX_MINUTES
import com.example.misenotes.viewmodel.NewRecipeErrors
import com.example.misenotes.viewmodel.NewRecipeForm
import com.example.misenotes.viewmodel.NewRecipeViewModel
import com.example.misenotes.viewmodel.StepField
import com.example.misenotes.viewmodel.validateNewRecipe
import kotlinx.coroutines.launch

@Composable
fun NewRecipeScreen(
  viewModel: NewRecipeViewModel,
  onBack: () -> Unit,
  onSaved: () -> Unit
) {
  val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
  val currentOnSaved by rememberUpdatedState(onSaved)
  val check = viewModel.check
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val resources = LocalResources.current
  val view = LocalView.current
  val undoLabel = stringResource(R.string.action_undo)

  LaunchedEffect(Unit) {
    viewModel.saved.collect { currentOnSaved() }
  }

  val announceMove = { newIndex: Int? ->
    if (newIndex != null) {
      view.announce(resources.getString(R.string.step_moved_announcement, newIndex + 1, viewModel.form.steps.size))
    }
  }

  NewRecipeContent(
    form = viewModel.form,
    errors = check.errors,
    canSave = check.draft != null && !isSaving,
    isSaving = isSaving,
    snackbarHostState = snackbarHostState,
    onTitleChange = viewModel::onTitleChange,
    onCategoryChange = viewModel::onCategoryChange,
    onServingsChange = viewModel::onServingsChange,
    onPrepTimeChange = viewModel::onPrepTimeChange,
    onCookingTimeChange = viewModel::onCookingTimeChange,
    onAddStep = viewModel::addStep,
    onStepTextChange = viewModel::onStepTextChange,
    onStepDurationChange = viewModel::onStepDurationChange,
    onMoveStepUp = { announceMove(viewModel.moveStepUp(it)) },
    onMoveStepDown = { announceMove(viewModel.moveStepDown(it)) },
    onRemoveStep = { key ->
      val removed = viewModel.removeStep(key)
      // An untouched step is removed silently: there is nothing to undo.
      if (removed != null && (removed.field.text.isNotBlank() || removed.field.duration.isNotBlank())) {
        val message = resources.getString(R.string.step_removed, removed.index + 1)
        scope.launch {
          snackbarHostState.currentSnackbarData?.dismiss()
          val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = undoLabel,
            duration = SnackbarDuration.Long,
          )
          if (result == SnackbarResult.ActionPerformed) viewModel.restoreStep(removed)
        }
      }
    },
    // A fast double tap can still land here twice before recomposition; the ViewModel ignores the second call.
    onSave = viewModel::save,
    onClose = onBack,
  )
}

@Suppress("DEPRECATION") // announceForAccessibility deprecated in API 36; still works, no Compose equivalent
private fun View.announce(text: String) = announceForAccessibility(text)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NewRecipeContent(
  form: NewRecipeForm,
  errors: NewRecipeErrors,
  canSave: Boolean,
  isSaving: Boolean,
  snackbarHostState: SnackbarHostState,
  onTitleChange: (String) -> Unit,
  onCategoryChange: (String) -> Unit,
  onServingsChange: (String) -> Unit,
  onPrepTimeChange: (String) -> Unit,
  onCookingTimeChange: (String) -> Unit,
  onAddStep: () -> Long,
  onStepTextChange: (key: Long, value: String) -> Unit,
  onStepDurationChange: (key: Long, value: String) -> Unit,
  onMoveStepUp: (key: Long) -> Unit,
  onMoveStepDown: (key: Long) -> Unit,
  onRemoveStep: (key: Long) -> Unit,
  onSave: () -> Unit,
  onClose: () -> Unit,
) {
  var showDiscard by rememberSaveable { mutableStateOf(false) }
  // Local only: focusing a new step doesn't need to survive rotation.
  var pendingFocusKey by remember { mutableStateOf<Long?>(null) }
  var focusedStepKey by remember { mutableStateOf<Long?>(null) }

  val hasUserInput = form.hasUserInput
  val close = { if (hasUserInput) showDiscard = true else onClose() }
  val save = { if (canSave) onSave() }

  // While saving, back is consumed so the saved event can't pop the wrong screen.
  BackHandler(enabled = hasUserInput || isSaving) { if (!isSaving) showDiscard = true }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(stringResource(R.string.new_recipe_title), modifier = Modifier.semantics { heading() })
        },
        navigationIcon = {
          IconButton(onClick = close, enabled = !isSaving) {
            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close))
          }
        },
      )
    },
    bottomBar = {
      BottomActionBar {
        Button(
          onClick = save,
          enabled = canSave,
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) { Text(stringResource(R.string.action_save_recipe)) }
      }
    },
    snackbarHost = { SnackbarHost(snackbarHostState) },
  ) { padding ->
    BoxWithConstraints(
      Modifier
        .padding(padding)
        .consumeWindowInsets(padding)
        .fillMaxSize()
    ) {
      // Two fields side by side need about 280 dp at normal font size; with large fonts they stack.
      val twoColumns = (maxWidth - FormHorizontalPadding * 2) / LocalDensity.current.fontScale >= 280.dp
      Column(
        Modifier
          .verticalScroll(rememberScrollState())
          .padding(start = FormHorizontalPadding, end = FormHorizontalPadding, top = 8.dp, bottom = 16.dp)
          .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        OutlinedTextField(
          value = form.title,
          onValueChange = onTitleChange,
          label = { Text(stringResource(R.string.field_recipe_name)) },
          placeholder = { Text(stringResource(R.string.field_recipe_name_placeholder)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = form.category,
          onValueChange = onCategoryChange,
          label = { Text(stringResource(R.string.field_category_optional)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
          modifier = Modifier.fillMaxWidth(),
        )
        AdaptiveRow(twoColumns) { fieldModifier ->
          MinutesField(
            value = form.prepTime,
            onValueChange = onPrepTimeChange,
            label = stringResource(R.string.field_prep_time),
            isError = errors.prepTime,
            modifier = fieldModifier,
          )
          MinutesField(
            value = form.cookingTime,
            onValueChange = onCookingTimeChange,
            label = stringResource(R.string.field_cooking_time),
            isError = errors.cookingTime,
            modifier = fieldModifier,
          )
        }
        AdaptiveRow(twoColumns) { fieldModifier ->
          OutlinedTextField(
            value = form.servings,
            onValueChange = onServingsChange,
            label = { Text(stringResource(R.string.field_servings)) },
            isError = errors.servings,
            supportingText = if (errors.servings) {
              { Text(stringResource(R.string.field_servings_error)) }
            } else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            modifier = fieldModifier,
          )
          if (twoColumns) Spacer(fieldModifier)
        }
        Text(
          stringResource(R.string.section_steps),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier
            .padding(top = 8.dp)
            .semantics { heading() },
        )
        if (form.steps.isNotEmpty()) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            form.steps.forEachIndexed { index, step ->
              key(step.key) {
                val focusRequester = remember { FocusRequester() }
                if (step.key == pendingFocusKey) {
                  // pendingFocusKey is cleared when the field reports focus, so the blank-step
                  // note never counts the new step in the frames before it is focused.
                  LaunchedEffect(Unit) { focusRequester.requestFocus() }
                }
                StepEditorCard(
                  number = index + 1,
                  isFirst = index == 0,
                  isLast = index == form.steps.lastIndex,
                  step = step,
                  durationError = step.key in errors.stepDurations,
                  twoColumns = twoColumns,
                  focusRequester = focusRequester,
                  onTextChange = { onStepTextChange(step.key, it) },
                  onDurationChange = { onStepDurationChange(step.key, it) },
                  onMoveUp = { onMoveStepUp(step.key) },
                  onMoveDown = { onMoveStepDown(step.key) },
                  onRemove = {
                    // A removed field may not report losing focus; forget it so an undone step counts.
                    if (focusedStepKey == step.key) focusedStepKey = null
                    if (pendingFocusKey == step.key) pendingFocusKey = null
                    onRemoveStep(step.key)
                  },
                  onTextFocusChanged = { focused ->
                    if (focused) {
                      focusedStepKey = step.key
                      if (pendingFocusKey == step.key) pendingFocusKey = null
                    } else if (focusedStepKey == step.key) {
                      focusedStepKey = null
                    }
                  },
                )
              }
            }
          }
        }
        Column {
          TextButton(
            onClick = { pendingFocusKey = onAddStep() },
            contentPadding = ButtonDefaults.TextButtonWithIconContentPadding,
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(stringResource(R.string.action_add_step))
          }
          // The step being typed in (or about to get focus) doesn't count: it would flash the note on every new step.
          val blankSteps = form.steps.count {
            it.text.isBlank() && it.key != focusedStepKey && it.key != pendingFocusKey
          }
          if (blankSteps > 0) {
            Text(
              pluralStringResource(R.plurals.steps_blank_hint, blankSteps, blankSteps),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(start = 4.dp),
            )
          }
        }
      }
    }
  }

  if (showDiscard) {
    AlertDialog(
      onDismissRequest = { showDiscard = false },
      title = { Text(stringResource(R.string.discard_recipe_title)) },
      confirmButton = {
        TextButton(onClick = {
          showDiscard = false
          onClose()
        }) { Text(stringResource(R.string.action_discard)) }
      },
      dismissButton = {
        TextButton(onClick = { showDiscard = false }) { Text(stringResource(R.string.action_keep_editing)) }
      },
    )
  }
}

private val FormHorizontalPadding = 16.dp

/** Lays its fields out in one row when [twoColumns], otherwise stacked at full width. */
@Composable
private fun AdaptiveRow(
  twoColumns: Boolean,
  content: @Composable (fieldModifier: Modifier) -> Unit,
) {
  if (twoColumns) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      content(Modifier.weight(1f))
    }
  } else {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
      content(Modifier.fillMaxWidth())
    }
  }
}

@Composable
private fun MinutesField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  isError: Boolean,
  modifier: Modifier = Modifier,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    suffix = { Text(stringResource(R.string.field_minutes_suffix)) },
    isError = isError,
    supportingText = if (isError) {
      { Text(stringResource(R.string.field_minutes_error, MAX_MINUTES)) }
    } else null,
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
    modifier = modifier,
  )
}

@Composable
private fun NewRecipeContentPreview(form: NewRecipeForm) {
  NewRecipeContent(
    form = form,
    errors = validateNewRecipe(form).errors,
    canSave = validateNewRecipe(form).draft != null,
    isSaving = false,
    snackbarHostState = remember { SnackbarHostState() },
    onTitleChange = {},
    onCategoryChange = {},
    onServingsChange = {},
    onPrepTimeChange = {},
    onCookingTimeChange = {},
    onAddStep = { 0 },
    onStepTextChange = { _, _ -> },
    onStepDurationChange = { _, _ -> },
    onMoveStepUp = {},
    onMoveStepDown = {},
    onRemoveStep = {},
    onSave = {},
    onClose = {},
  )
}

private val previewFormWithSteps = NewRecipeForm(
  title = "Tortilla",
  prepTime = "10",
  cookingTime = "25",
  steps = listOf(
    StepField(key = 0, text = "Peel and slice the potatoes thinly", duration = "8"),
    StepField(key = 1, text = "Fry them gently in olive oil", duration = "2000"),
    StepField(key = 2),
  ),
  nextStepKey = 3,
)

@Preview(showBackground = true)
@Composable
private fun NewRecipeEmptyPreview() {
  MiseNotesTheme(darkTheme = false) { NewRecipeContentPreview(NewRecipeForm()) }
}

@Preview(showBackground = true)
@Composable
private fun NewRecipeEmptyDarkPreview() {
  MiseNotesTheme(darkTheme = true) { NewRecipeContentPreview(NewRecipeForm(servings = "0")) }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun NewRecipeStepsPreview() {
  MiseNotesTheme(darkTheme = false) { NewRecipeContentPreview(previewFormWithSteps) }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun NewRecipeStepsDarkPreview() {
  MiseNotesTheme(darkTheme = true) { NewRecipeContentPreview(previewFormWithSteps) }
}
