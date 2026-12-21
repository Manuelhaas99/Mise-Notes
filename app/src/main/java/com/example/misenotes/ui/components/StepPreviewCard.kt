package com.example.misenotes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.misenotes.R
import com.example.misenotes.viewmodel.StepField

private val MinCardHeight = 150.dp

/**
 * Step of the new recipe form as a card that opens its editor. The caller sets its width; a null move action
 * means there is no step on that side.
 */
@Composable
fun StepPreviewCard(
  number: Int,
  step: StepField,
  durationError: Boolean,
  onClick: () -> Unit,
  onMoveEarlier: (() -> Unit)?,
  onMoveLater: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  val stepLabel = stringResource(R.string.step_number, number)
  val moveActions = moveActions(
    stringResource(R.string.action_move_step_earlier) to onMoveEarlier,
    stringResource(R.string.action_move_step_later) to onMoveLater,
  )
  Row(
    modifier = modifier
      .heightIn(min = MinCardHeight)
      .clip(MaterialTheme.shapes.large)
      .background(MaterialTheme.colorScheme.surface)
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
      .clickable(onClickLabel = stringResource(R.string.action_edit_step), onClick = onClick)
      .semantics { customActions = moveActions }
      .padding(16.dp),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text(
      "$number",
      style = MaterialTheme.typography.displaySmall,
      color = MaterialTheme.colorScheme.primary,
      modifier = Modifier
        .widthIn(min = 28.dp)
        // Without a title the text next to it already says "Step N".
        .clearAndSetSemantics { if (step.title.isNotBlank()) contentDescription = stepLabel },
    )
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        step.title.ifBlank { stepLabel },
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        step.text.ifBlank { stringResource(R.string.step_text_placeholder) },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 4,
        overflow = TextOverflow.Ellipsis,
      )
      if (durationError) {
        Text(
          stringResource(R.string.step_time_invalid),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

/** Dashed card after the last step that adds a new one. The caller sets its width. */
@Composable
fun AddStepCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier
      .heightIn(min = MinCardHeight)
      .clip(MaterialTheme.shapes.large)
      .dashedBorder(2.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
      .clickable(role = Role.Button, onClick = onClick),
    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
      Icons.Rounded.Add,
      contentDescription = null,
      modifier = Modifier.size(28.dp),
      tint = MaterialTheme.colorScheme.primary,
    )
    Text(
      stringResource(R.string.action_add_step),
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
    )
  }
}
