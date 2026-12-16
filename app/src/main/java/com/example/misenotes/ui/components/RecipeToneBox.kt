package com.example.misenotes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.misenotes.ui.theme.miseColors

/** Decorative tile with the recipe's tone and icon. The caller sets its size. */
@Composable
fun RecipeToneBox(
  recipeId: Long,
  modifier: Modifier = Modifier,
  iconSize: Dp = 28.dp,
) {
  Box(
    modifier = modifier
      .clip(MaterialTheme.shapes.medium)
      .background(MaterialTheme.miseColors.recipeTone(recipeId)),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      recipeIcon(recipeId),
      contentDescription = null,
      modifier = Modifier.size(iconSize),
      tint = MaterialTheme.miseColors.onRecipeTone,
    )
  }
}
