package com.example.misenotes.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import com.example.misenotes.ui.theme.MiseNotesTheme
import com.example.misenotes.viewmodel.RecipesViewModel

@Composable
fun NewRecipeScreen(
  viewModel: RecipesViewModel,
  onBack: () -> Unit,
  onSaved: () -> Unit
) {
  var title by rememberSaveable { mutableStateOf("") }
  var category by rememberSaveable { mutableStateOf("") }
  var servings by rememberSaveable { mutableStateOf("4") }
  val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
  val currentOnSaved by rememberUpdatedState(onSaved)

  LaunchedEffect(Unit) {
    viewModel.saved.collect { currentOnSaved() }
  }

  NewRecipeContent(
    title = title,
    onTitleChange = { title = it },
    category = category,
    onCategoryChange = { category = it },
    servings = servings,
    onServingsChange = { servings = it },
    isSaving = isSaving,
    // A fast double tap can still land here twice before recomposition; the ViewModel ignores the second call.
    onSave = { servingsInt -> viewModel.create(title, category, servingsInt) },
    onClose = onBack,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewRecipeContent(
  title: String,
  onTitleChange: (String) -> Unit,
  category: String,
  onCategoryChange: (String) -> Unit,
  servings: String,
  onServingsChange: (String) -> Unit,
  isSaving: Boolean,
  onSave: (servings: Int) -> Unit,
  onClose: () -> Unit,
) {
  var showDiscard by rememberSaveable { mutableStateOf(false) }

  val isTitleValid = title.isNotBlank()
  val servingsInt = servings.toIntOrNull()
  val areServingsValid = servingsInt != null && servingsInt > 0
  val canSave = isTitleValid && areServingsValid && !isSaving
  val hasText = title.isNotBlank() || category.isNotBlank()
  val close = { if (hasText) showDiscard = true else onClose() }
  val save = { if (canSave) onSave(servingsInt!!) }

  // While saving, back is consumed so the saved event can't pop the wrong screen.
  BackHandler(enabled = hasText || isSaving) { if (!isSaving) showDiscard = true }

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
  ) { padding ->
    Column(
      Modifier
        .padding(padding)
        .consumeWindowInsets(padding)
        .verticalScroll(rememberScrollState())
        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
        .fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      OutlinedTextField(
        value = title,
        onValueChange = onTitleChange,
        label = { Text(stringResource(R.string.field_recipe_name)) },
        placeholder = { Text(stringResource(R.string.field_recipe_name_placeholder)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = category,
        onValueChange = onCategoryChange,
        label = { Text(stringResource(R.string.field_category_optional)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth(),
      )
      Row {
        OutlinedTextField(
          value = servings,
          onValueChange = onServingsChange,
          label = { Text(stringResource(R.string.field_servings)) },
          isError = !areServingsValid,
          supportingText = if (areServingsValid) null else {
            { Text(stringResource(R.string.field_servings_error)) }
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
          keyboardActions = KeyboardActions(onDone = { save() }),
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.weight(1f))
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

@Preview(showBackground = true)
@Composable
private fun NewRecipeContentPreview() {
  MiseNotesTheme(darkTheme = false) {
    NewRecipeContent("Tortilla", {}, "", {}, "4", {}, isSaving = false, onSave = {}, onClose = {})
  }
}

@Preview(showBackground = true)
@Composable
private fun NewRecipeContentDarkPreview() {
  MiseNotesTheme(darkTheme = true) {
    NewRecipeContent("", {}, "", {}, "0", {}, isSaving = false, onSave = {}, onClose = {})
  }
}
