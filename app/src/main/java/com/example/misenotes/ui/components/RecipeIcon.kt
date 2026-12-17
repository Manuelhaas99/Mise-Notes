package com.example.misenotes.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DinnerDining
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.ui.graphics.vector.ImageVector

private val recipeIcons = listOf(Icons.Rounded.Restaurant, Icons.Rounded.DinnerDining, Icons.Rounded.SoupKitchen)

/** Stable decorative icon for a recipe, so the same recipe always gets the same one. */
fun recipeIcon(recipeId: Long): ImageVector = recipeIcons[recipeId.mod(recipeIcons.size)]
