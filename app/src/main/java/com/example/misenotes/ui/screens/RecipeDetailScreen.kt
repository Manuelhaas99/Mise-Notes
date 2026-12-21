package com.example.misenotes.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.misenotes.R
import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.ui.components.InfoChip
import com.example.misenotes.ui.components.RecipeHeroCard
import com.example.misenotes.ui.components.Stat
import com.example.misenotes.ui.components.StatsRow
import com.example.misenotes.ui.components.StepCard
import com.example.misenotes.ui.components.ingredientText
import com.example.misenotes.ui.theme.MiseNotesTheme
import com.example.misenotes.viewmodel.DetailIngredient
import com.example.misenotes.viewmodel.DetailStep
import com.example.misenotes.viewmodel.RecipeDetailUiState
import com.example.misenotes.viewmodel.RecipeDetailViewModel

@Composable
fun RecipeDetailScreen(
  viewModel: RecipeDetailViewModel,
  recipeId: Long,
  onBack: () -> Unit,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  RecipeDetailContent(state, recipeId, onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailContent(
  state: RecipeDetailUiState,
  recipeId: Long,
  onBack: () -> Unit,
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          if (state is RecipeDetailUiState.Content) {
            Text(
              state.title,
              modifier = Modifier.semantics { heading() },
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
          }
        },
      )
    },
  ) { padding ->
    when (state) {
      RecipeDetailUiState.Loading -> Unit
      RecipeDetailUiState.NotFound -> Box(
        Modifier.fillMaxSize().padding(padding),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            stringResource(R.string.detail_not_found),
            modifier = Modifier.padding(horizontal = 32.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(16.dp))
          Button(onClick = onBack) { Text(stringResource(R.string.detail_back_to_list)) }
        }
      }
      is RecipeDetailUiState.Content -> RecipeDetailBody(
        state = state,
        recipeId = recipeId,
        modifier = Modifier
          .padding(padding)
          .verticalScroll(rememberScrollState())
          .padding(bottom = 24.dp),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeDetailBody(
  state: RecipeDetailUiState.Content,
  recipeId: Long,
  modifier: Modifier = Modifier,
) {
  Column(modifier) {
    RecipeHeroCard(
      recipeId = recipeId,
      name = stringResource(R.string.version_original),
      modifier = Modifier.padding(horizontal = 16.dp),
    )
    Spacer(Modifier.height(16.dp))
    FlowRow(
      modifier = Modifier.padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      InfoChip(Icons.Rounded.Verified, stringResource(R.string.detail_original_recipe))
      if (state.category.isNotBlank()) {
        InfoChip(
          Icons.AutoMirrored.Rounded.Label,
          state.category,
          contentDescription = stringResource(R.string.detail_category, state.category),
        )
      }
    }
    if (state.description.isNotBlank()) {
      Text(
        state.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
      )
    }
    Spacer(Modifier.height(16.dp))
    val notSet = stringResource(R.string.stat_not_set)
    val time = if (state.totalTimeMin > 0) {
      Stat(
        value = state.totalTimeMin.toString(),
        label = pluralStringResource(R.plurals.stat_label_minutes, state.totalTimeMin),
        spokenText = pluralStringResource(R.plurals.recipe_minutes, state.totalTimeMin, state.totalTimeMin),
      )
    } else {
      Stat(
        value = notSet,
        label = pluralStringResource(R.plurals.stat_label_minutes, 0),
        spokenText = stringResource(R.string.stat_time_not_set),
      )
    }
    val servings = Stat(
      value = state.servings.toString(),
      label = pluralStringResource(R.plurals.stat_label_servings, state.servings),
      spokenText = pluralStringResource(R.plurals.recipe_servings, state.servings, state.servings),
    )
    val ingredientCount = state.ingredients.size
    val ingredients = if (ingredientCount > 0) {
      Stat(
        value = ingredientCount.toString(),
        label = pluralStringResource(R.plurals.stat_label_ingredients, ingredientCount),
        spokenText = pluralStringResource(R.plurals.recipe_ingredients, ingredientCount, ingredientCount),
      )
    } else {
      Stat(
        value = notSet,
        label = pluralStringResource(R.plurals.stat_label_ingredients, 0),
        spokenText = stringResource(R.string.stat_ingredients_not_set),
      )
    }
    StatsRow(listOf(time, servings, ingredients), Modifier.padding(horizontal = 16.dp))
    if (state.steps.isNotEmpty()) {
      SectionTitle(stringResource(R.string.section_steps), bottomPadding = 10.dp)
      Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        state.steps.forEachIndexed { index, step ->
          key(step.id) {
            StepCard(number = index + 1, title = step.title, text = step.text, durationMin = step.durationMin)
          }
        }
      }
    }
    if (state.ingredients.isNotEmpty()) {
      SectionTitle(stringResource(R.string.section_ingredients), bottomPadding = 8.dp)
      Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        state.ingredients.forEach { ingredient ->
          key(ingredient.id) {
            Text(
              ingredientText(ingredient.name, ingredient.quantity, ingredient.unit, ingredient.preparation),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SectionTitle(text: String, bottomPadding: Dp) {
  Text(
    text,
    style = MaterialTheme.typography.titleMedium,
    color = MaterialTheme.colorScheme.onSurface,
    modifier = Modifier
      .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = bottomPadding)
      .semantics { heading() },
  )
}

private val previewContent = RecipeDetailUiState.Content(
  title = "Pasta carbonara",
  category = "Italian",
  servings = 4,
  totalTimeMin = 35,
  description = "The Roman classic: no cream, just eggs, cheese and pepper.",
  ingredients = listOf(
    DetailIngredient(id = 1, name = "spaghetti", quantity = 400.0, unit = MeasurementUnit.GRAM, preparation = ""),
    DetailIngredient(id = 2, name = "eggs", quantity = 4.0, unit = MeasurementUnit.PIECE, preparation = "beaten"),
    DetailIngredient(id = 3, name = "Black pepper", quantity = 0.0, unit = MeasurementUnit.TO_TASTE, preparation = ""),
  ),
  steps = listOf(
    DetailStep(id = 1, title = "Cook the pasta", text = "Boil the pasta in salted water until al dente.", durationMin = 10),
    DetailStep(
      id = 2, title = "", text = "Whisk the eggs with the grated cheese and plenty of black pepper.", durationMin = null
    ),
    DetailStep(id = 3, title = "", text = "Fry the guanciale, then toss everything together off the heat.", durationMin = 8),
  ),
)

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun RecipeDetailContentPreview() {
  MiseNotesTheme(darkTheme = false) { RecipeDetailContent(previewContent, recipeId = 1, onBack = {}) }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun RecipeDetailContentDarkPreview() {
  MiseNotesTheme(darkTheme = true) { RecipeDetailContent(previewContent, recipeId = 1, onBack = {}) }
}

@Preview(showBackground = true)
@Composable
private fun RecipeDetailNotFoundPreview() {
  MiseNotesTheme(darkTheme = false) { RecipeDetailContent(RecipeDetailUiState.NotFound, recipeId = 1, onBack = {}) }
}
