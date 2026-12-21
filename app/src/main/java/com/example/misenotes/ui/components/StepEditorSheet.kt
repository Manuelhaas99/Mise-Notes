package com.example.misenotes.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.example.misenotes.R
import com.example.misenotes.viewmodel.MAX_MINUTES
import com.example.misenotes.viewmodel.StepField
import com.example.misenotes.viewmodel.parseMinutes

/** Bottom sheet that edits one step of the new recipe form. */
@Composable
fun StepEditorSheet(
  number: Int,
  step: StepField,
  isFirst: Boolean,
  isLast: Boolean,
  onTitleChange: (String) -> Unit,
  onTextChange: (String) -> Unit,
  onDurationChange: (String) -> Unit,
  onMove: (offset: Int) -> Unit,
  onRemove: () -> Unit,
  onClose: () -> Unit,
) {
  EditorSheet(
    title = stringResource(R.string.step_number, number),
    moveBack = MoveAction(
      Icons.AutoMirrored.Rounded.KeyboardArrowLeft, stringResource(R.string.action_move_step_earlier), !isFirst
    ) { onMove(-1) },
    moveForward = MoveAction(
      Icons.AutoMirrored.Rounded.KeyboardArrowRight, stringResource(R.string.action_move_step_later), !isLast
    ) { onMove(1) },
    removeLabel = stringResource(R.string.action_remove_step, number),
    onRemove = onRemove,
    onClose = onClose,
  ) { close ->
    val focusRequester = remember { FocusRequester() }
    val focusOnOpen = remember { step.isBlank }
    LaunchedEffect(Unit) { if (focusOnOpen) focusRequester.requestFocus() }

    FormTextField(
      value = step.title,
      onValueChange = onTitleChange,
      label = stringResource(R.string.field_step_title),
      placeholder = stringResource(R.string.field_step_title_placeholder),
      singleLine = true,
      keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
      modifier = Modifier
        .fillMaxWidth()
        .focusRequester(focusRequester),
    )
    FormTextField(
      value = step.text,
      onValueChange = onTextChange,
      label = stringResource(R.string.field_step_text),
      placeholder = stringResource(R.string.field_step_text_placeholder),
      minLines = 3,
      keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
      modifier = Modifier.fillMaxWidth(),
    )
    FormTextField(
      value = step.duration,
      onValueChange = onDurationChange,
      label = stringResource(R.string.field_step_duration),
      placeholder = stringResource(R.string.field_minutes_suffix),
      suffix = stringResource(R.string.field_minutes_suffix),
      errorMessage = if (parseMinutes(step.duration) == null) {
        stringResource(R.string.field_minutes_error, MAX_MINUTES)
      } else null,
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
      keyboardActions = KeyboardActions(onDone = { close() }),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}
