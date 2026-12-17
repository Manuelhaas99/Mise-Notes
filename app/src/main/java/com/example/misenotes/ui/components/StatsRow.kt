package com.example.misenotes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.misenotes.ui.theme.miseColors

/** One column of [StatsRow]: a big value, a label under it and the text screen readers say. */
data class Stat(val value: String, val label: String, val spokenText: String)

@Composable
fun StatsRow(
  stats: List<Stat>,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.large)
      .background(MaterialTheme.colorScheme.surfaceContainer)
      .height(IntrinsicSize.Min)
      .padding(vertical = 12.dp, horizontal = 4.dp),
  ) {
    stats.forEachIndexed { index, stat ->
      if (index > 0) {
        VerticalDivider(thickness = 1.dp, color = MaterialTheme.miseColors.divider)
      }
      Column(
        modifier = Modifier
          .weight(1f)
          .semantics(mergeDescendants = true) { contentDescription = stat.spokenText },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          stat.value,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          stat.label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}
