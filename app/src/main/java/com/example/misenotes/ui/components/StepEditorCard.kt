package com.example.misenotes.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.misenotes.R
import com.example.misenotes.viewmodel.MAX_MINUTES
import com.example.misenotes.viewmodel.StepField

/** Editable step of the new recipe form, with buttons to move it and remove it. */
@Composable
fun StepEditorCard(
  number: Int,
  isFirst: Boolean,
  isLast: Boolean,
  step: StepField,
  durationError: Boolean,
  twoColumns: Boolean,
  focusRequester: FocusRequester,
  onTextChange: (String) -> Unit,
  onDurationChange: (String) -> Unit,
  onMoveUp: () -> Unit,
  onMoveDown: () -> Unit,
  onRemove: () -> Unit,
  onTextFocusChanged: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
      .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        stringResource(R.string.step_number, number),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
          .weight(1f)
          .semantics { heading() },
      )
      val iconColors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
      IconButton(onClick = onMoveUp, enabled = !isFirst, colors = iconColors) {
        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = stringResource(R.string.action_move_step_up, number))
      }
      IconButton(onClick = onMoveDown, enabled = !isLast, colors = iconColors) {
        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = stringResource(R.string.action_move_step_down, number))
      }
      IconButton(onClick = onRemove, colors = iconColors) {
        Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.action_remove_step, number))
      }
    }
    OutlinedTextField(
      value = step.text,
      onValueChange = onTextChange,
      label = { Text(stringResource(R.string.field_step_text)) },
      placeholder = { Text(stringResource(R.string.field_step_text_placeholder)) },
      minLines = 2,
      keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
      modifier = Modifier
        .padding(end = 12.dp)
        .fillMaxWidth()
        .focusRequester(focusRequester)
        .onFocusChanged { onTextFocusChanged(it.isFocused) },
    )
    OutlinedTextField(
      value = step.duration,
      onValueChange = onDurationChange,
      label = { Text(stringResource(R.string.field_step_duration)) },
      suffix = { Text(stringResource(R.string.field_minutes_suffix)) },
      isError = durationError,
      supportingText = if (durationError) {
        { Text(stringResource(R.string.field_minutes_error, MAX_MINUTES)) }
      } else null,
      singleLine = true,
      keyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Number,
        imeAction = if (isLast) ImeAction.Done else ImeAction.Next,
      ),
      modifier = Modifier
        .padding(end = 12.dp)
        .then(if (twoColumns) Modifier.fillMaxWidth(0.5f) else Modifier.fillMaxWidth()),
    )
  }
}

