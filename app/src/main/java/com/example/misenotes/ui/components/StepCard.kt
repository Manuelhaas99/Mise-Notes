package com.example.misenotes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.misenotes.R

/** Read-only step of a recipe: big number, optional title, instructions and, if set, a chip with its minutes. */
@Composable
fun StepCard(
  number: Int,
  title: String,
  text: String,
  durationMin: Int?,
  modifier: Modifier = Modifier,
) {
  val stepLabel = stringResource(R.string.step_number, number)
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.large)
      .background(MaterialTheme.colorScheme.surface)
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
      .padding(16.dp)
      .semantics(mergeDescendants = true) {},
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      "$number",
      style = MaterialTheme.typography.displaySmall,
      color = MaterialTheme.colorScheme.primary,
      modifier = Modifier
        .widthIn(min = 28.dp)
        .semantics { contentDescription = stepLabel },
    )
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      if (title.isNotBlank()) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
      }
      if (text.isNotBlank()) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      if (durationMin != null) {
        val spokenMinutes = pluralStringResource(R.plurals.recipe_minutes, durationMin, durationMin)
        Text(
          pluralStringResource(R.plurals.step_duration_short, durationMin, durationMin),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.shapes.small)
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .semantics { contentDescription = spokenMinutes },
        )
      }
    }
  }
}
