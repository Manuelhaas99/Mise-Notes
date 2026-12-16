package com.example.misenotes.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.misenotes.R
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.relation.RecipeSummary
import com.example.misenotes.ui.components.RecipeListItem
import com.example.misenotes.ui.components.RecipeToneBox
import com.example.misenotes.ui.theme.MiseNotesTheme
import com.example.misenotes.viewmodel.RecipesViewModel
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
  viewModel: RecipesViewModel,
  onNew: () -> Unit,
  onOpen: (Long) -> Unit,
) {
  val recipes by viewModel.recipes.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val deletedMessage = stringResource(R.string.recipe_deleted)
  val undoLabel = stringResource(R.string.action_undo)

  MainContent(
    recipes = recipes,
    snackbarHostState = snackbarHostState,
    onNew = onNew,
    onOpen = onOpen,
    onDelete = { recipe ->
      viewModel.requestDelete(recipe)
      scope.launch {
        var undone = false
        try {
          snackbarHostState.currentSnackbarData?.dismiss()
          undone = snackbarHostState.showSnackbar(
            message = deletedMessage,
            actionLabel = undoLabel,
            duration = SnackbarDuration.Long,
          ) == SnackbarResult.ActionPerformed
          if (undone) viewModel.undoDelete(recipe.id)
        } finally {
          // Also runs when the screen leaves composition, so a hidden recipe is never left undeleted.
          if (!undone) viewModel.commitDelete(recipe.id)
        }
      }
    },
  )
}

@Composable
private fun MainContent(
  recipes: List<RecipeSummary>?,
  snackbarHostState: SnackbarHostState,
  onNew: () -> Unit,
  onOpen: (Long) -> Unit,
  onDelete: (Recipe) -> Unit,
) {
  Scaffold(
    snackbarHost = { SnackbarHost(snackbarHostState) },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = onNew,
        icon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
        text = { Text(stringResource(R.string.main_new_recipe)) },
        shape = MaterialTheme.shapes.medium,
      )
    },
  ) { padding ->
    val layoutDirection = LocalLayoutDirection.current
    val horizontalPadding = Modifier.padding(
      start = padding.calculateStartPadding(layoutDirection),
      end = padding.calculateEndPadding(layoutDirection),
    )
    when {
      // Loading lasts milliseconds: show only the header instead of flashing the empty state.
      recipes == null -> Column(Modifier.padding(padding)) { MainHeadline() }
      recipes.isEmpty() -> Column(Modifier.fillMaxSize().padding(padding)) {
        MainHeadline()
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            RecipeToneBox(0L, Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text(
              stringResource(R.string.main_empty),
              modifier = Modifier.padding(horizontal = 32.dp),
              textAlign = TextAlign.Center,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      else -> LazyColumn(
        modifier = Modifier.fillMaxSize().then(horizontalPadding),
        // Extra bottom space so the FAB doesn't cover the last row's delete button.
        contentPadding = PaddingValues(
          top = padding.calculateTopPadding(),
          bottom = padding.calculateBottomPadding() + 88.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        item(key = "header") {
          Column {
            Spacer(Modifier.height(8.dp))
            MainHeadline()
          }
        }
        items(recipes, key = { it.recipe.id }) { summary ->
          RecipeListItem(
            summary = summary,
            onOpen = { onOpen(summary.recipe.id) },
            onDelete = { onDelete(summary.recipe) },
            modifier = Modifier.animateItem(),
          )
        }
      }
    }
  }
}

@Composable
private fun MainHeadline() {
  Text(
    stringResource(R.string.main_headline),
    modifier = Modifier
      .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp)
      .semantics { heading() },
    style = MaterialTheme.typography.headlineSmall,
    color = MaterialTheme.colorScheme.onSurface,
  )
}

private val previewRecipes = listOf(
  RecipeSummary(Recipe(id = 1, title = "Pasta carbonara", category = "Italian"), servings = 4),
  RecipeSummary(Recipe(id = 2, title = "Spanish omelette"), servings = 2),
  RecipeSummary(Recipe(id = 3, title = "Tomato soup", category = "Starters"), servings = 1),
)

@Preview(showBackground = true)
@Composable
private fun MainContentPreview() {
  MiseNotesTheme(darkTheme = false) {
    MainContent(previewRecipes, remember { SnackbarHostState() }, {}, {}, {})
  }
}

@Preview(showBackground = true)
@Composable
private fun MainContentDarkPreview() {
  MiseNotesTheme(darkTheme = true) {
    MainContent(previewRecipes, remember { SnackbarHostState() }, {}, {}, {})
  }
}

@Preview(showBackground = true)
@Composable
private fun MainContentEmptyPreview() {
  MiseNotesTheme(darkTheme = false) {
    MainContent(emptyList(), remember { SnackbarHostState() }, {}, {}, {})
  }
}
