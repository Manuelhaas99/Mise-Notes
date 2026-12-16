package com.example.misenotes.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.misenotes.R
import com.example.misenotes.data.local.relation.RecipeSummary

/** Row of the recipe list: tone tile, title, category and servings, and a delete button. */
@Composable
fun RecipeListItem(
  summary: RecipeSummary,
  onOpen: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val recipe = summary.recipe
  val servingsText = pluralStringResource(R.plurals.recipe_servings, summary.servings, summary.servings)
  val meta: String
  val metaSpoken: String
  if (recipe.category.isBlank()) {
    meta = servingsText
    metaSpoken = servingsText
  } else {
    meta = stringResource(R.string.recipe_meta, recipe.category, servingsText)
    metaSpoken = stringResource(R.string.recipe_meta_spoken, recipe.category, servingsText)
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClickLabel = stringResource(R.string.action_open_recipe), onClick = onOpen)
      .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    RecipeToneBox(recipe.id, Modifier.size(64.dp))
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        recipe.title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        meta,
        // Spoken with a comma instead of the middle dot. Set as text, not contentDescription:
        // in the merged row a description would make TalkBack skip the title.
        modifier = Modifier.clearAndSetSemantics { text = AnnotatedString(metaSpoken) },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
    IconButton(onClick = onDelete) {
      Icon(
        Icons.Rounded.DeleteOutline,
        contentDescription = stringResource(R.string.action_delete_recipe, recipe.title),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
