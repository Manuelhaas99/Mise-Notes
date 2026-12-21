package com.example.misenotes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.misenotes.R
import kotlinx.coroutines.launch

/** Icon button of [EditorSheet] that moves the edited item one place; disabled at the edge of the list. */
data class MoveAction(val icon: ImageVector, val label: String, val enabled: Boolean, val onClick: () -> Unit)

/**
 * Bottom sheet that edits one item of a form in place: there is nothing to confirm, so every way of closing it
 * keeps what was typed.
 *
 * @param content the fields; `close` closes the sheet as the "Done" button does.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorSheet(
  title: String,
  moveBack: MoveAction,
  moveForward: MoveAction,
  removeLabel: String,
  onRemove: () -> Unit,
  onClose: () -> Unit,
  content: @Composable ColumnScope.(close: () -> Unit) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val scope = rememberCoroutineScope()
  // The first of Done or Remove wins; later taps during the hide animation are ignored.
  var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
  var finished by remember { mutableStateOf(false) }

  fun finish(action: () -> Unit) {
    if (finished) return
    finished = true
    action()
  }

  // The form changes once the sheet is gone. A back press or a drag can cancel this hide, so the chosen
  // action also runs then (here or from onDismissRequest), never just a plain close.
  fun hideThen(action: () -> Unit) {
    if (pending != null) return
    pending = action
    scope.launch { sheetState.hide() }.invokeOnCompletion { finish(action) }
  }

  ModalBottomSheet(onDismissRequest = { finish(pending ?: onClose) }, sheetState = sheetState) {
    Column(
      Modifier
        .verticalScroll(rememberScrollState())
        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
          title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier
            .weight(1f)
            .semantics { heading() },
        )
        val iconColors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
        listOf(moveBack, moveForward).forEach { move ->
          IconButton(onClick = move.onClick, enabled = move.enabled, colors = iconColors) {
            Icon(move.icon, contentDescription = move.label)
          }
        }
        IconButton(onClick = { hideThen(onRemove) }, colors = iconColors) {
          Icon(Icons.Rounded.DeleteOutline, contentDescription = removeLabel)
        }
      }
      content { hideThen(onClose) }
      Button(
        onClick = { hideThen(onClose) },
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp),
      ) { Text(stringResource(R.string.action_done)) }
    }
  }
}
