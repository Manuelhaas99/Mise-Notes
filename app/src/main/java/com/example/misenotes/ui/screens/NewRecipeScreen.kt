package com.example.misenotes.ui.screens

import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.misenotes.R
import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.ui.components.AddPhotoBox
import com.example.misenotes.ui.components.AddStepCard
import com.example.misenotes.ui.components.BasedOnCard
import com.example.misenotes.ui.components.BottomActionBar
import com.example.misenotes.ui.components.FormTextField
import com.example.misenotes.ui.components.IngredientEditorSheet
import com.example.misenotes.ui.components.IngredientList
import com.example.misenotes.ui.components.StepEditorSheet
import com.example.misenotes.ui.components.StepPreviewCard
import com.example.misenotes.ui.theme.MiseNotesTheme
import com.example.misenotes.ui.theme.RowShape
import com.example.misenotes.viewmodel.EditTarget
import com.example.misenotes.viewmodel.FormMode
import com.example.misenotes.viewmodel.IngredientField
import com.example.misenotes.viewmodel.MAX_MINUTES
import com.example.misenotes.viewmodel.NewRecipeErrors
import com.example.misenotes.viewmodel.NewRecipeForm
import com.example.misenotes.viewmodel.NewRecipeViewModel
import com.example.misenotes.viewmodel.StepField
import com.example.misenotes.viewmodel.validateNewRecipe
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun NewRecipeScreen(
  viewModel: NewRecipeViewModel,
  onBack: () -> Unit,
  onSaved: () -> Unit
) {
  val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
  val currentOnSaved by rememberUpdatedState(onSaved)
  val form = viewModel.form
  val check = viewModel.check
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val resources = LocalResources.current
  val view = LocalView.current
  val undoLabel = stringResource(R.string.action_undo)
  var comingSoonJob by remember { mutableStateOf<Job?>(null) }

  LaunchedEffect(Unit) {
    viewModel.saved.collect { currentOnSaved() }
  }

  // Cancelling the job takes its message off the screen or out of the queue, so a visible "Undo" is never dismissed.
  val showComingSoon = { message: Int ->
    comingSoonJob?.cancel()
    comingSoonJob = scope.launch { snackbarHostState.showSnackbar(resources.getString(message)) }
  }
  val offerUndo = { message: String, undo: () -> Unit ->
    comingSoonJob?.cancel()
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      val result = snackbarHostState.showSnackbar(message, actionLabel = undoLabel, duration = SnackbarDuration.Long)
      if (result == SnackbarResult.ActionPerformed) undo()
    }
    Unit
  }

  val announceIngredient = { index: Int ->
    view.announce(resources.getString(R.string.ingredient_moved_announcement, index + 1, viewModel.form.ingredients.size))
  }
  val moveIngredient = { key: Long, offset: Int ->
    viewModel.moveIngredient(key, offset)?.let(announceIngredient) ?: Unit
  }
  val moveStep = { key: Long, offset: Int ->
    val newIndex = if (offset < 0) viewModel.moveStepUp(key) else viewModel.moveStepDown(key)
    if (newIndex != null) {
      view.announce(resources.getString(R.string.step_moved_announcement, newIndex + 1, viewModel.form.steps.size))
    }
  }
  // A second quick tap can arrive before the sheet covers the form, and a saving form must not change.
  val openEditor = { open: () -> Unit ->
    if (viewModel.form.editing == null && !viewModel.isSaving.value) open()
  }

  NewRecipeContent(
    form = form,
    errors = check.errors,
    canSave = check.draft != null && !isSaving,
    isSaving = isSaving,
    snackbarHostState = snackbarHostState,
    onModeChange = viewModel::onModeChange,
    onTitleChange = viewModel::onTitleChange,
    onDescriptionChange = viewModel::onDescriptionChange,
    onVersionNameChange = viewModel::onVersionNameChange,
    onVersionDescriptionChange = viewModel::onVersionDescriptionChange,
    onServingsChange = viewModel::onServingsChange,
    onPrepTimeChange = viewModel::onPrepTimeChange,
    onCookingTimeChange = viewModel::onCookingTimeChange,
    onAddIngredient = { openEditor { viewModel.addIngredient() } },
    onEditIngredient = { key -> openEditor { viewModel.editIngredient(key) } },
    onMoveIngredient = moveIngredient,
    onDragIngredient = { key, offset -> viewModel.moveIngredient(key, offset) },
    onDropIngredient = { key -> announceIngredient(viewModel.form.ingredients.indexOfFirst { it.key == key }) },
    onAddStep = { openEditor { viewModel.addStep() } },
    onEditStep = { key -> openEditor { viewModel.editStep(key) } },
    onMoveStep = moveStep,
    onComingSoon = showComingSoon,
    // A fast double tap can still land here twice before recomposition; the ViewModel ignores the second call.
    onSave = viewModel::save,
    onClose = onBack,
  )

  val target = form.editing
  // The sheet can report being closed more than once; only its own item may be affected.
  val closeEditor = { if (viewModel.form.editing == target) viewModel.closeEditor() }
  val targetExists = when (target?.kind) {
    EditTarget.Kind.INGREDIENT -> form.ingredients.any { it.key == target.key }
    EditTarget.Kind.STEP -> form.steps.any { it.key == target.key }
    null -> true
  }
  // An editor whose item is gone would otherwise keep the add buttons blocked.
  if (!targetExists) LaunchedEffect(target) { closeEditor() }
  when (target?.kind) {
    EditTarget.Kind.INGREDIENT -> key(target.key) {
      val index = form.ingredients.indexOfFirst { it.key == target.key }
      form.ingredients.getOrNull(index)?.let { ingredient ->
        IngredientEditorSheet(
          ingredient = ingredient,
          isFirst = index == 0,
          isLast = index == form.ingredients.lastIndex,
          onNameChange = { viewModel.onIngredientNameChange(target.key, it) },
          onQuantityChange = { viewModel.onIngredientQuantityChange(target.key, it) },
          onUnitChange = { viewModel.onIngredientUnitChange(target.key, it) },
          onPreparationChange = { viewModel.onIngredientPreparationChange(target.key, it) },
          onMove = { moveIngredient(target.key, it) },
          onRemove = {
            val removed = viewModel.removeIngredient(target.key)
            // A blank item is removed silently: there is nothing to undo.
            if (removed != null && !removed.field.isBlank) {
              offerUndo(resources.getString(R.string.ingredient_removed)) { viewModel.restoreIngredient(removed) }
            }
          },
          onClose = closeEditor,
        )
      }
    }
    EditTarget.Kind.STEP -> key(target.key) {
      val index = form.steps.indexOfFirst { it.key == target.key }
      form.steps.getOrNull(index)?.let { step ->
        StepEditorSheet(
          number = index + 1,
          step = step,
          isFirst = index == 0,
          isLast = index == form.steps.lastIndex,
          onTitleChange = { viewModel.onStepTitleChange(target.key, it) },
          onTextChange = { viewModel.onStepTextChange(target.key, it) },
          onDurationChange = { viewModel.onStepDurationChange(target.key, it) },
          onMove = { moveStep(target.key, it) },
          onRemove = {
            val removed = viewModel.removeStep(target.key)
            if (removed != null && !removed.field.isBlank) {
              offerUndo(resources.getString(R.string.step_removed, removed.index + 1)) { viewModel.restoreStep(removed) }
            }
          },
          onClose = closeEditor,
        )
      }
    }
    null -> Unit
  }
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
  onModeChange: (FormMode) -> Unit,
  onTitleChange: (String) -> Unit,
  onDescriptionChange: (String) -> Unit,
  onVersionNameChange: (String) -> Unit,
  onVersionDescriptionChange: (String) -> Unit,
  onServingsChange: (String) -> Unit,
  onPrepTimeChange: (String) -> Unit,
  onCookingTimeChange: (String) -> Unit,
  onAddIngredient: () -> Unit,
  onEditIngredient: (key: Long) -> Unit,
  onMoveIngredient: (key: Long, offset: Int) -> Unit,
  onDragIngredient: (key: Long, offset: Int) -> Unit,
  onDropIngredient: (key: Long) -> Unit,
  onAddStep: () -> Unit,
  onEditStep: (key: Long) -> Unit,
  onMoveStep: (key: Long, offset: Int) -> Unit,
  onComingSoon: (messageRes: Int) -> Unit,
  onSave: () -> Unit,
  onClose: () -> Unit,
) {
  var showDiscard by rememberSaveable { mutableStateOf(false) }

  val isVersion = form.mode == FormMode.VERSION
  val hasUserInput = form.hasUserInput
  val close = { if (hasUserInput) showDiscard = true else onClose() }
  val save = { if (canSave) onSave() }

  // While saving, back is consumed so the saved event can't pop the wrong screen.
  BackHandler(enabled = hasUserInput || isSaving) { if (!isSaving) showDiscard = true }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            stringResource(if (isVersion) R.string.new_version_title else R.string.new_recipe_title),
            modifier = Modifier.semantics { heading() },
          )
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
        OutlinedButton(
          onClick = { onComingSoon(R.string.draft_coming_soon) },
          contentPadding = PaddingValues(horizontal = 20.dp),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.heightIn(min = 48.dp),
        ) { Text(stringResource(R.string.action_draft)) }
        Button(
          onClick = save,
          enabled = canSave,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp),
        ) { Text(stringResource(if (isVersion) R.string.action_save_version else R.string.action_publish_recipe)) }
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
      val formWidth = maxWidth
      Column(
        Modifier
          .verticalScroll(rememberScrollState())
          .fillMaxWidth()
      ) {
        val section = Modifier.padding(horizontal = 16.dp)
        ModeSelector(form.mode, onModeChange, section)
        if (isVersion) {
          BasedOnCard(
            onChoose = { onComingSoon(R.string.versions_coming_soon) },
            modifier = section.padding(top = 12.dp),
          )
          NameAndDescription(
            name = form.versionName,
            onNameChange = onVersionNameChange,
            nameLabel = stringResource(R.string.field_version_name),
            namePlaceholder = stringResource(R.string.field_version_name_placeholder),
            description = form.versionDescription,
            onDescriptionChange = onVersionDescriptionChange,
            descriptionLabel = stringResource(R.string.field_version_description),
            descriptionPlaceholder = stringResource(R.string.field_version_description_placeholder),
            modifier = section.padding(top = 12.dp),
          )
          Text(
            stringResource(R.string.version_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = section
              .padding(top = 12.dp)
              .fillMaxWidth()
              .background(MaterialTheme.colorScheme.tertiaryContainer, RowShape)
              .padding(horizontal = 14.dp, vertical = 10.dp),
          )
          SectionHeader(
            title = stringResource(R.string.section_ingredients),
            detail = pluralStringResource(R.plurals.version_changes_count, 0, 0),
            modifier = section.padding(top = 24.dp, bottom = 8.dp),
          )
          AddIngredientButton(
            onClick = { onComingSoon(R.string.versions_coming_soon) },
            modifier = section.padding(top = 4.dp),
          )
          // Version mode has no steps yet, so there is nothing to edit or move.
          StepsSection(
            steps = emptyList(),
            errors = errors,
            editingKey = null,
            formWidth = formWidth,
            onAdd = { onComingSoon(R.string.versions_coming_soon) },
            onEdit = {},
            onMove = { _, _ -> },
          )
        } else {
          AddPhotoBox(
            onClick = { onComingSoon(R.string.photo_coming_soon) },
            modifier = section.padding(top = 12.dp),
          )
          NameAndDescription(
            name = form.title,
            onNameChange = onTitleChange,
            nameLabel = stringResource(R.string.field_recipe_name),
            namePlaceholder = stringResource(R.string.field_recipe_name_placeholder),
            description = form.description,
            onDescriptionChange = onDescriptionChange,
            descriptionLabel = stringResource(R.string.field_description),
            descriptionPlaceholder = stringResource(R.string.field_description_placeholder),
            modifier = section.padding(top = 12.dp),
          )
          TimesAndServings(
            form = form,
            errors = errors,
            onPrepTimeChange = onPrepTimeChange,
            onCookingTimeChange = onCookingTimeChange,
            onServingsChange = onServingsChange,
            modifier = section.padding(top = 8.dp),
          )
          val ingredientCount = form.ingredients.count { !it.isBlank }
          SectionHeader(
            title = stringResource(R.string.section_ingredients),
            detail = if (ingredientCount > 0) {
              pluralStringResource(R.plurals.ingredients_count_items, ingredientCount, ingredientCount)
            } else null,
            modifier = section.padding(top = 24.dp, bottom = 8.dp),
          )
          IngredientList(
            ingredients = form.ingredients,
            errors = errors,
            editingKey = form.editing?.takeIf { it.kind == EditTarget.Kind.INGREDIENT }?.key,
            onEdit = onEditIngredient,
            onMove = onMoveIngredient,
            onDragMove = onDragIngredient,
            onDrop = onDropIngredient,
            modifier = section,
          )
          AddIngredientButton(onClick = onAddIngredient, modifier = section.padding(top = 4.dp))
          StepsSection(
            steps = form.steps,
            errors = errors,
            editingKey = form.editing?.takeIf { it.kind == EditTarget.Kind.STEP }?.key,
            formWidth = formWidth,
            onAdd = onAddStep,
            onEdit = onEditStep,
            onMove = onMoveStep,
          )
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

@Composable
private fun ModeSelector(mode: FormMode, onModeChange: (FormMode) -> Unit, modifier: Modifier = Modifier) {
  val options = listOf(
    FormMode.NEW to R.string.mode_new_recipe,
    FormMode.VERSION to R.string.mode_version_of_another,
  )
  val colorScheme = MaterialTheme.colorScheme
  SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
    options.forEachIndexed { index, (option, label) ->
      SegmentedButton(
        selected = mode == option,
        onClick = { onModeChange(option) },
        shape = SegmentedButtonDefaults.itemShape(index, options.size),
        colors = SegmentedButtonDefaults.colors(
          activeContainerColor = colorScheme.primaryContainer,
          activeContentColor = colorScheme.onSurface,
          activeBorderColor = colorScheme.outline,
          inactiveContainerColor = Color.Transparent,
          inactiveContentColor = colorScheme.onSurface,
          inactiveBorderColor = colorScheme.outline,
        ),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
      ) {
        Text(
          stringResource(label),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun NameAndDescription(
  name: String,
  onNameChange: (String) -> Unit,
  nameLabel: String,
  namePlaceholder: String,
  description: String,
  onDescriptionChange: (String) -> Unit,
  descriptionLabel: String,
  descriptionPlaceholder: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
    FormTextField(
      value = name,
      onValueChange = onNameChange,
      label = nameLabel,
      placeholder = namePlaceholder,
      singleLine = true,
      keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
      modifier = Modifier.fillMaxWidth(),
    )
    FormTextField(
      value = description,
      onValueChange = onDescriptionChange,
      label = descriptionLabel,
      placeholder = descriptionPlaceholder,
      minLines = 3,
      keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

/** Prep, cook and servings in one row; with large fonts or little width, in two or three. */
@Composable
private fun TimesAndServings(
  form: NewRecipeForm,
  errors: NewRecipeErrors,
  onPrepTimeChange: (String) -> Unit,
  onCookingTimeChange: (String) -> Unit,
  onServingsChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val minutesError = stringResource(R.string.field_minutes_error, MAX_MINUTES)
  val servingsError = stringResource(R.string.field_servings_error)
  val prep = @Composable { fieldModifier: Modifier ->
    MinutesField(
      form.prepTime, onPrepTimeChange, stringResource(R.string.field_prep_time),
      minutesError.takeIf { errors.prepTime }, fieldModifier,
    )
  }
  val cook = @Composable { fieldModifier: Modifier ->
    MinutesField(
      form.cookingTime, onCookingTimeChange, stringResource(R.string.field_cooking_time),
      minutesError.takeIf { errors.cookingTime }, fieldModifier,
    )
  }
  val servings = @Composable { fieldModifier: Modifier ->
    FormTextField(
      value = form.servings,
      onValueChange = onServingsChange,
      label = stringResource(R.string.field_servings),
      errorMessage = servingsError.takeIf { errors.servings },
      showErrorText = false,
      singleLine = true,
      horizontalPadding = CompactFieldPadding,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
      modifier = fieldModifier,
    )
  }
  Column(modifier.fillMaxWidth()) {
    BoxWithConstraints {
      val scaledWidth = maxWidth / LocalDensity.current.fontScale
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (scaledWidth >= 200.dp) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            prep(Modifier.weight(1f))
            cook(Modifier.weight(1f))
            if (scaledWidth >= 270.dp) servings(Modifier.weight(1f))
          }
        } else {
          prep(Modifier.fillMaxWidth())
          cook(Modifier.fillMaxWidth())
        }
        if (scaledWidth < 270.dp) servings(Modifier.fillMaxWidth())
      }
    }
    // Under the row because the messages don't fit under one field.
    listOfNotNull(
      minutesError.takeIf { errors.prepTime || errors.cookingTime },
      servingsError.takeIf { errors.servings },
    ).forEach { message ->
      Text(
        message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(start = 16.dp, top = 4.dp),
      )
    }
  }
}

private val CompactFieldPadding = 12.dp

@Composable
private fun MinutesField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  errorMessage: String?,
  modifier: Modifier = Modifier,
) {
  FormTextField(
    value = value,
    onValueChange = onValueChange,
    label = label,
    placeholder = stringResource(R.string.field_minutes_suffix),
    suffix = stringResource(R.string.field_minutes_suffix),
    errorMessage = errorMessage,
    showErrorText = false,
    singleLine = true,
    horizontalPadding = CompactFieldPadding,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
    modifier = modifier,
  )
}

@Composable
private fun SectionHeader(
  title: String,
  detail: String?,
  modifier: Modifier = Modifier,
  detailModifier: Modifier = Modifier,
) {
  Row(modifier.fillMaxWidth()) {
    Text(
      title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier
        .weight(1f)
        .alignByBaseline()
        .semantics { heading() },
    )
    if (detail != null) {
      Text(
        detail,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = detailModifier.alignByBaseline(),
      )
    }
  }
}

@Composable
private fun AddIngredientButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
  TextButton(onClick = onClick, contentPadding = PaddingValues(start = 12.dp, end = 16.dp), modifier = modifier) {
    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
    Spacer(Modifier.width(8.dp))
    Text(stringResource(R.string.action_add_ingredient))
  }
}

/** Heading and the row of step cards, which reaches both edges of the screen. */
@Composable
private fun StepsSection(
  steps: List<StepField>,
  errors: NewRecipeErrors,
  editingKey: Long?,
  formWidth: Dp,
  onAdd: () -> Unit,
  onEdit: (key: Long) -> Unit,
  onMove: (key: Long, offset: Int) -> Unit,
) {
  val listState = rememberLazyListState()
  val keys = steps.map { it.key }
  var knownKeys by remember { mutableStateOf(keys) }
  LaunchedEffect(keys) {
    val addedIndex = keys.indexOfFirst { it !in knownKeys }
    knownKeys = keys
    if (addedIndex >= 0) listState.animateScrollToItem(addedIndex)
  }

  SectionHeader(
    title = stringResource(R.string.section_steps),
    detail = if (listState.canScrollForward || listState.canScrollBackward) {
      stringResource(R.string.steps_swipe_hint)
    } else null,
    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
    detailModifier = Modifier.clearAndSetSemantics {},
  )
  val cardScale = LocalDensity.current.fontScale.coerceIn(1f, 1.5f)
  // The rest of the width shows that another card follows.
  val cardWidth = minOf(260.dp * cardScale, formWidth - 56.dp)
  LazyRow(
    state = listState,
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top,
    flingBehavior = rememberSnapFlingBehavior(listState, SnapPosition.Start),
  ) {
    itemsIndexed(steps, key = { _, step -> step.key }) { index, step ->
      StepPreviewCard(
        number = index + 1,
        step = step,
        durationError = step.key in errors.stepDurations,
        onClick = { onEdit(step.key) },
        onMoveEarlier = if (index > 0) ({ onMove(step.key, -1) }) else null,
        onMoveLater = if (index < steps.lastIndex) ({ onMove(step.key, 1) }) else null,
        modifier = Modifier.width(cardWidth),
      )
    }
    item { AddStepCard(onAdd, Modifier.width(120.dp * cardScale)) }
  }
  // The step open in the editor doesn't count: it may still get its text.
  val unsavedSteps = steps.count { it.title.isBlank() && it.text.isBlank() && !it.isBlank && it.key != editingKey }
  if (unsavedSteps > 0) {
    Text(
      pluralStringResource(R.plurals.steps_blank_hint, unsavedSteps, unsavedSteps),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
    )
  }
  Spacer(Modifier.size(24.dp))
}

@Composable
private fun NewRecipeContentPreview(form: NewRecipeForm) {
  val check = validateNewRecipe(form)
  NewRecipeContent(
    form = form,
    errors = check.errors,
    canSave = check.draft != null,
    isSaving = false,
    snackbarHostState = remember { SnackbarHostState() },
    onModeChange = {},
    onTitleChange = {},
    onDescriptionChange = {},
    onVersionNameChange = {},
    onVersionDescriptionChange = {},
    onServingsChange = {},
    onPrepTimeChange = {},
    onCookingTimeChange = {},
    onAddIngredient = {},
    onEditIngredient = {},
    onMoveIngredient = { _, _ -> },
    onDragIngredient = { _, _ -> },
    onDropIngredient = {},
    onAddStep = {},
    onEditStep = {},
    onMoveStep = { _, _ -> },
    onComingSoon = {},
    onSave = {},
    onClose = {},
  )
}

private val previewFilledForm = NewRecipeForm(
  title = "Fresh pasta",
  description = "My grandmother's Sunday recipe.",
  prepTime = "30",
  cookingTime = "5",
  ingredients = listOf(
    IngredientField(key = 0, name = "flour", quantity = "200"),
    IngredientField(key = 1, name = "eggs", quantity = "2", unit = MeasurementUnit.PIECE),
  ),
  steps = listOf(
    StepField(key = 0, title = "Preparation", text = "Mix the flour with the eggs until they form a dough."),
    StepField(key = 1, text = "Rest the dough for half an hour."),
  ),
)

private val previewFormWithErrors = previewFilledForm.copy(
  prepTime = "2000",
  servings = "0",
  ingredients = listOf(IngredientField(key = 0, name = "flour", quantity = "a lot"), IngredientField(key = 1, quantity = "2")),
  steps = listOf(StepField(key = 0, title = "Preparation", duration = "2000"), StepField(key = 1, duration = "5")),
)

@Preview(name = "Empty", showBackground = true, widthDp = 360, heightDp = 1000)
@Composable
private fun NewRecipeEmptyPreview() {
  MiseNotesTheme(darkTheme = false) { NewRecipeContentPreview(NewRecipeForm()) }
}

@Preview(name = "Empty, dark", showBackground = true, widthDp = 360, heightDp = 1000)
@Composable
private fun NewRecipeEmptyDarkPreview() {
  MiseNotesTheme(darkTheme = true) { NewRecipeContentPreview(NewRecipeForm()) }
}

@Preview(name = "Filled", showBackground = true, widthDp = 360, heightDp = 1000)
@Composable
private fun NewRecipeFilledPreview() {
  MiseNotesTheme(darkTheme = false) { NewRecipeContentPreview(previewFilledForm) }
}

@Preview(name = "Filled, dark", showBackground = true, widthDp = 360, heightDp = 1000)
@Composable
private fun NewRecipeFilledDarkPreview() {
  MiseNotesTheme(darkTheme = true) { NewRecipeContentPreview(previewFilledForm) }
}

@Preview(name = "Errors", showBackground = true, widthDp = 360, heightDp = 1100)
@Composable
private fun NewRecipeErrorsPreview() {
  MiseNotesTheme(darkTheme = false) { NewRecipeContentPreview(previewFormWithErrors) }
}

@Preview(name = "Errors, dark, 200 % font", showBackground = true, widthDp = 360, heightDp = 1800, fontScale = 2f)
@Composable
private fun NewRecipeErrorsLargeFontPreview() {
  MiseNotesTheme(darkTheme = true) { NewRecipeContentPreview(previewFormWithErrors) }
}

@Preview(name = "Version", showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun NewRecipeVersionPreview() {
  MiseNotesTheme(darkTheme = false) { NewRecipeContentPreview(NewRecipeForm(mode = FormMode.VERSION)) }
}

@Preview(name = "Version, dark", showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun NewRecipeVersionDarkPreview() {
  MiseNotesTheme(darkTheme = true) { NewRecipeContentPreview(NewRecipeForm(mode = FormMode.VERSION)) }
}
