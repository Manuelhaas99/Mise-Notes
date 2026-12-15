package com.example.misenotes.ui.screens


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.misenotes.R
import com.example.misenotes.viewmodel.RecipesViewModel

@OptIn(ExperimentalMaterial3Api::class)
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

  val isTitleValid = title.isNotBlank()
  val servingsInt = servings.toIntOrNull()
  val areServingsValid = servingsInt != null && servingsInt > 0

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.new_recipe_title)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
          }
        }
      )
    }
  ) { padding ->
    Column(
      Modifier.padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text(stringResource(R.string.field_title)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth()
      )
      OutlinedTextField(
        value = category,
        onValueChange = { category = it },
        label = { Text(stringResource(R.string.field_category_optional)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth()
      )
      OutlinedTextField(
        value = servings,
        onValueChange = { servings = it },
        label = { Text(stringResource(R.string.field_servings)) },
        isError = !areServingsValid,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        modifier = Modifier.fillMaxWidth()
      )
      Button(
        // A fast double tap can still land here twice before recomposition; the ViewModel ignores the second call.
        onClick = { viewModel.create(title, category, servingsInt!!) },
        enabled = isTitleValid && areServingsValid && !isSaving,
        modifier = Modifier.fillMaxWidth()
      ) { Text(stringResource(R.string.action_save)) }
    }
  }
}