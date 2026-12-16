package com.example.misenotes.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.misenotes.R
import com.example.misenotes.data.local.entity.RecipeVersion

/** Name to show for a version: a localized label for the original, the user's name otherwise. */
@Composable
fun RecipeVersion.displayName(): String =
  if (isOriginal) stringResource(R.string.version_original) else name
