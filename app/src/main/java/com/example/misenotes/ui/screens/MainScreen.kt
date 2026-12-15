package com.example.misenotes.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.misenotes.R
import com.example.misenotes.viewmodel.RecipesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
  viewModel: RecipesViewModel,
  onNew: () -> Unit
) {
  val recipes by viewModel.recipes.collectAsStateWithLifecycle()

  Scaffold(
    topBar = { TopAppBar(title = { Text(stringResource(R.string.main_title)) }) },
    floatingActionButton = {
      FloatingActionButton(onClick = onNew) {
        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.main_new_recipe))
      }
    }
  ) { padding ->
    val list = recipes
    when {
      list == null -> Unit // loading: intentionally blank to avoid flashing the empty state
      list.isEmpty() -> {
        Box(
          Modifier.fillMaxSize().padding(padding),
          contentAlignment = Alignment.Center
        ) {
          Text(
            stringResource(R.string.main_empty),
            modifier = Modifier.padding(horizontal = 32.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
      else -> {
        LazyColumn(
          modifier = Modifier.padding(padding),
          // Extra bottom space so the FAB doesn't cover the last card's delete button.
          contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(list, key = { it.recipe.id }) { summary ->
            val recipe = summary.recipe
            Card(Modifier.fillMaxWidth()) {
              Row(
                Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(Modifier.weight(1f)) {
                  Text(
                    recipe.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    pluralStringResource(R.plurals.recipe_servings, summary.servings, summary.servings),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
                IconButton(onClick = { viewModel.delete(recipe) }) {
                  Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.action_delete_recipe, recipe.title)
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}