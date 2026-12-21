package com.example.misenotes.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.misenotes.R

/** Dashed area where the recipe photo goes. */
@Composable
fun AddPhotoBox(onClick: () -> Unit, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 140.dp)
      .clip(MaterialTheme.shapes.extraLarge)
      .dashedBorder(2.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.extraLarge)
      .clickable(role = Role.Button, onClick = onClick),
    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
      Icons.Rounded.AddAPhoto,
      contentDescription = null,
      modifier = Modifier.size(32.dp),
      tint = MaterialTheme.colorScheme.primary,
    )
    Text(
      stringResource(R.string.action_add_photo),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
