package com.example.misenotes.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Outlined text field whose label always sits on the border, so the placeholder shows while it is empty.
 * `OutlinedTextField` can only do that with a `TextFieldState`; the form keeps its text as plain strings.
 *
 * @param errorMessage spoken by screen readers and, if [showErrorText], written under the field; null when valid.
 * @param suffix shown after the text, only while there is some.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  placeholder: String = "",
  suffix: String? = null,
  errorMessage: String? = null,
  showErrorText: Boolean = true,
  singleLine: Boolean = false,
  minLines: Int = 1,
  readOnly: Boolean = false,
  trailingIcon: @Composable (() -> Unit)? = null,
  horizontalPadding: Dp = 16.dp,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val colors = OutlinedTextFieldDefaults.colors()
  val colorScheme = MaterialTheme.colorScheme
  val textStyle = MaterialTheme.typography.bodyLarge
  val isError = errorMessage != null
  // Room for the upper half of the label, which is drawn over the border.
  val labelOverhang = with(LocalDensity.current) { MaterialTheme.typography.bodySmall.lineHeight.toDp() / 2 }

  CompositionLocalProvider(LocalTextSelectionColors provides colors.textSelectionColors) {
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      modifier = modifier
        .semantics(mergeDescendants = true) { errorMessage?.let { error(it) } }
        .padding(top = labelOverhang)
        .defaultMinSize(minHeight = OutlinedTextFieldDefaults.MinHeight),
      readOnly = readOnly,
      textStyle = textStyle.copy(color = colorScheme.onSurface),
      cursorBrush = SolidColor(if (isError) colorScheme.error else colorScheme.primary),
      keyboardOptions = keyboardOptions,
      keyboardActions = keyboardActions,
      interactionSource = interactionSource,
      singleLine = singleLine,
      minLines = minLines,
      decorationBox = { innerTextField ->
        OutlinedTextFieldDefaults.DecorationBox(
          // The decoration only lifts the label when there is text, so it never gets an empty one.
          value = value.ifEmpty { " " },
          innerTextField = {
            Box(propagateMinConstraints = true) {
              if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(
                  placeholder,
                  style = textStyle,
                  color = colorScheme.onSurfaceVariant,
                  maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              innerTextField()
            }
          },
          enabled = true,
          singleLine = singleLine,
          visualTransformation = VisualTransformation.None,
          interactionSource = interactionSource,
          isError = isError,
          label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
          suffix = if (suffix != null && value.isNotEmpty()) {
            { Text(suffix) }
          } else null,
          trailingIcon = trailingIcon,
          supportingText = if (errorMessage != null && showErrorText) {
            { Text(errorMessage) }
          } else null,
          colors = colors,
          contentPadding = OutlinedTextFieldDefaults.contentPadding(start = horizontalPadding, end = horizontalPadding),
        )
      },
    )
  }
}
