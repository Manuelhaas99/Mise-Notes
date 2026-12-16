package com.example.misenotes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.misenotes.ui.theme.miseColors

/** Large card with the recipe's tone, icon and the name of the version shown. */
@Composable
fun RecipeHeroCard(
  recipeId: Long,
  name: String,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(184.dp)
      .clip(MaterialTheme.shapes.extraLarge)
      .background(MaterialTheme.miseColors.recipeTone(recipeId)),
  ) {
    Icon(
      recipeIcon(recipeId),
      contentDescription = null,
      modifier = Modifier
        .align(Alignment.Center)
        .offset(y = (-5).dp)
        .size(48.dp),
      tint = MaterialTheme.miseColors.recipeToneIconMuted,
    )
    Text(
      name,
      modifier = Modifier
        .align(Alignment.BottomStart)
        .padding(14.dp),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
