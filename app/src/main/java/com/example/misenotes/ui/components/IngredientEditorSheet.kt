package com.example.misenotes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.misenotes.R
import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.viewmodel.IngredientField
import com.example.misenotes.viewmodel.QUANTITY_FRACTIONS
import com.example.misenotes.viewmodel.parseQuantity
import com.example.misenotes.viewmodel.withFraction

/** Bottom sheet that edits one ingredient of the new recipe form. */
@Composable
fun IngredientEditorSheet(
  ingredient: IngredientField,
  isFirst: Boolean,
  isLast: Boolean,
  onNameChange: (String) -> Unit,
  onQuantityChange: (String) -> Unit,
  onUnitChange: (MeasurementUnit) -> Unit,
  onPreparationChange: (String) -> Unit,
  onMove: (offset: Int) -> Unit,
  onRemove: () -> Unit,
  onClose: () -> Unit,
) {
  // Decided when the sheet opens, so the title stays the same while typing and after rotation.
  val isNew = rememberSaveable { ingredient.isBlank }
  // A required field complains about being empty only once it was left, or if it was already missing on opening.
  var showNameMissing by rememberSaveable { mutableStateOf(!isNew && ingredient.name.isBlank()) }
  var showQuantityMissing by rememberSaveable { mutableStateOf(!isNew && ingredient.quantity.isBlank()) }

  EditorSheet(
    title = stringResource(if (isNew) R.string.ingredient_editor_title_new else R.string.ingredient_editor_title_edit),
    moveBack = MoveAction(
      Icons.Rounded.KeyboardArrowUp, stringResource(R.string.action_move_ingredient_up), !isFirst
    ) { onMove(-1) },
    moveForward = MoveAction(
      Icons.Rounded.KeyboardArrowDown, stringResource(R.string.action_move_ingredient_down), !isLast
    ) { onMove(1) },
    removeLabel = stringResource(R.string.action_remove_ingredient),
    onRemove = onRemove,
    onClose = onClose,
  ) { close ->
    val focusRequester = remember { FocusRequester() }
    val focusOnOpen = remember { ingredient.isBlank }
    LaunchedEffect(Unit) { if (focusOnOpen) focusRequester.requestFocus() }

    FormTextField(
      value = ingredient.name,
      onValueChange = onNameChange,
      label = stringResource(R.string.field_ingredient_name),
      placeholder = stringResource(R.string.field_ingredient_name_placeholder),
      errorMessage = if (showNameMissing && ingredient.name.isBlank()) {
        stringResource(R.string.ingredient_name_missing)
      } else null,
      singleLine = true,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
      modifier = Modifier
        .fillMaxWidth()
        .focusRequester(focusRequester)
        .onFocusLost { showNameMissing = true },
    )

    val toTaste = ingredient.unit == MeasurementUnit.TO_TASTE
    val quantityField = @Composable { modifier: Modifier ->
      val showError = parseQuantity(ingredient.quantity) == null &&
        (showQuantityMissing || ingredient.quantity.isNotBlank())
      FormTextField(
        value = ingredient.quantity,
        onValueChange = onQuantityChange,
        label = stringResource(R.string.field_quantity),
        errorMessage = if (showError) stringResource(R.string.field_quantity_error) else null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        modifier = modifier.onFocusLost { showQuantityMissing = true },
      )
    }
    BoxWithConstraints {
      val sideBySide = maxWidth / LocalDensity.current.fontScale >= 270.dp
      when {
        toTaste -> UnitField(ingredient.unit, onUnitChange, Modifier.fillMaxWidth())
        sideBySide -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          quantityField(Modifier.weight(1f))
          UnitField(ingredient.unit, onUnitChange, Modifier.weight(1.4f))
        }
        else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          quantityField(Modifier.fillMaxWidth())
          UnitField(ingredient.unit, onUnitChange, Modifier.fillMaxWidth())
        }
      }
    }
    if (!toTaste) {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QUANTITY_FRACTIONS.forEach { fraction ->
          SuggestionChip(
            onClick = { onQuantityChange(withFraction(ingredient.quantity, fraction)) },
            label = { Text(fraction) },
          )
        }
      }
    }
    FormTextField(
      value = ingredient.preparation,
      onValueChange = onPreparationChange,
      label = stringResource(R.string.field_preparation),
      placeholder = stringResource(R.string.field_preparation_placeholder),
      singleLine = true,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
      keyboardActions = KeyboardActions(onDone = { close() }),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitField(unit: MeasurementUnit, onUnitChange: (MeasurementUnit) -> Unit, modifier: Modifier = Modifier) {
  var expanded by remember { mutableStateOf(false) }
  ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
    FormTextField(
      value = unitName(unit),
      onValueChange = {},
      label = stringResource(R.string.field_unit),
      readOnly = true,
      singleLine = true,
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
      modifier = Modifier
        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        .fillMaxWidth(),
    )
    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      MeasurementUnit.entries.forEach { option ->
        DropdownMenuItem(
          text = { Text(unitName(option)) },
          onClick = {
            onUnitChange(option)
            expanded = false
          },
          contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
        )
      }
    }
  }
}

/** Calls [onLost] when the field loses the focus it had, not when it first appears without it. */
@Composable
private fun Modifier.onFocusLost(onLost: () -> Unit): Modifier {
  var hadFocus by remember { mutableStateOf(false) }
  return onFocusChanged {
    if (hadFocus && !it.isFocused) onLost()
    hadFocus = it.isFocused
  }
}
