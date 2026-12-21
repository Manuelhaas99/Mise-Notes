package com.example.misenotes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.misenotes.R
import com.example.misenotes.ui.theme.RowShape
import com.example.misenotes.viewmodel.IngredientField
import com.example.misenotes.viewmodel.NewRecipeErrors
import com.example.misenotes.viewmodel.parseQuantity

private val RowGap = 2.dp

/**
 * Ingredients of the new recipe form. A tap opens the editor and dragging a handle reorders them.
 *
 * @param editingKey ingredient open in the editor, which shows its own errors.
 * @param onDragMove called while dragging, once per place moved; [onDrop] follows if the row ended somewhere else.
 */
@Composable
fun IngredientList(
  ingredients: List<IngredientField>,
  errors: NewRecipeErrors,
  editingKey: Long?,
  onEdit: (key: Long) -> Unit,
  onMove: (key: Long, offset: Int) -> Unit,
  onDragMove: (key: Long, offset: Int) -> Unit,
  onDrop: (key: Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  var drag by remember { mutableStateOf<RowDrag?>(null) }
  val heights = remember { mutableMapOf<Long, Int>() }
  val haptics = LocalHapticFeedback.current
  val keys = ingredients.map { it.key }
  val currentKeys by rememberUpdatedState(keys)
  // An Undo or a removal during a drag would put the row somewhere the drag doesn't know about.
  LaunchedEffect(keys) { if (drag?.matches(keys) == false) drag = null }
  val currentOnDragMove by rememberUpdatedState(onDragMove)
  val currentOnDrop by rememberUpdatedState(onDrop)

  Column(modifier, verticalArrangement = Arrangement.spacedBy(RowGap)) {
    ingredients.forEachIndexed { index, ingredient ->
      val rowKey = ingredient.key
      key(rowKey) {
        val rowDrag = drag?.takeIf { it.key == rowKey }
        val isEditing = rowKey == editingKey
        IngredientRow(
          ingredient = ingredient,
          nameError = !isEditing && rowKey in errors.ingredientNames,
          quantityError = !isEditing && rowKey in errors.ingredientQuantities,
          onClick = { onEdit(rowKey) },
          onMoveUp = if (index > 0) ({ onMove(rowKey, -1) }) else null,
          onMoveDown = if (index < ingredients.lastIndex) ({ onMove(rowKey, 1) }) else null,
          dragHandle = { DragHandle(Modifier.pointerInput(Unit) {
            val endDrag = {
              if (drag?.hasMoved == true) currentOnDrop(rowKey)
              drag = null
            }
            detectDragGestures(
              onDragStart = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                drag = RowDrag(rowKey, currentKeys, RowGap.toPx())
              },
              onDragEnd = endDrag,
              onDragCancel = endDrag,
            ) { change, amount ->
              change.consume()
              drag?.dragBy(amount.y, heightOf = { heights[it] ?: 0 }) { currentOnDragMove(rowKey, it) }
            }
          }) },
          modifier = Modifier
            .onSizeChanged { heights[rowKey] = it.height }
            .then(
              if (rowDrag != null) {
                Modifier
                  .zIndex(1f)
                  .graphicsLayer { translationY = rowDrag.offset }
                  .shadow(4.dp, RowShape)
                  .background(MaterialTheme.colorScheme.surface, RowShape)
              } else Modifier
            ),
        )
      }
    }
  }
}

@Composable
private fun IngredientRow(
  ingredient: IngredientField,
  nameError: Boolean,
  quantityError: Boolean,
  onClick: () -> Unit,
  onMoveUp: (() -> Unit)?,
  onMoveDown: (() -> Unit)?,
  dragHandle: @Composable () -> Unit,
  modifier: Modifier = Modifier,
) {
  val moveActions = moveActions(
    stringResource(R.string.action_move_ingredient_up) to onMoveUp,
    stringResource(R.string.action_move_ingredient_down) to onMoveDown,
  )
  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .clip(RowShape)
      .clickable(onClickLabel = stringResource(R.string.action_edit_ingredient), onClick = onClick)
      .semantics { customActions = moveActions }
      .padding(end = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    dragHandle()
    Column(
      Modifier
        .weight(1f)
        .padding(vertical = 10.dp)
    ) {
      if (ingredient.isBlank) {
        Text(
          stringResource(R.string.ingredient_placeholder),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        Text(
          ingredientText(
            name = ingredient.name,
            quantity = parseQuantity(ingredient.quantity),
            unit = ingredient.unit,
            preparation = ingredient.preparation,
            typedQuantity = ingredient.quantity,
          ),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      if (nameError) RowError(stringResource(R.string.ingredient_name_missing))
      if (quantityError) RowError(stringResource(R.string.ingredient_quantity_invalid))
    }
    RowIcon(Icons.Rounded.Edit, Modifier.padding(start = 10.dp))
  }
}

/** Not announced: screen readers move the row with its custom actions instead. */
@Composable
private fun DragHandle(modifier: Modifier = Modifier) {
  // The whole box takes the gesture: the icon alone is too small a target.
  Box(
    modifier
      .size(width = 40.dp, height = 48.dp)
      .padding(start = 12.dp),
    contentAlignment = Alignment.CenterStart,
  ) {
    RowIcon(Icons.Rounded.DragIndicator)
  }
}

@Composable
private fun RowIcon(icon: ImageVector, modifier: Modifier = Modifier) {
  Icon(icon, contentDescription = null, modifier = modifier.size(18.dp), tint = MaterialTheme.colorScheme.outline)
}

@Composable
private fun RowError(text: String) {
  Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
}
