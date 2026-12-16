package com.example.misenotes.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Non-interactive chip that shows a fact about the recipe. */
@Composable
fun InfoChip(
  icon: ImageVector,
  text: String,
  modifier: Modifier = Modifier,
  contentDescription: String? = null,
) {
  Row(
    modifier = modifier
      .heightIn(min = 32.dp)
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small)
      .padding(horizontal = 12.dp)
      .semantics(mergeDescendants = true) {
        contentDescription?.let { this.contentDescription = it }
      },
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      icon,
      contentDescription = null,
      modifier = Modifier.size(18.dp),
      tint = MaterialTheme.colorScheme.primary,
    )
    Text(
      text,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
