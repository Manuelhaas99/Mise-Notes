package com.example.misenotes.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step

data class RecipeWithVersions(
  @Embedded val recipe: Recipe,
  @Relation(entity = RecipeVersion::class, parentColumn = "id", entityColumn = "recipeId")
  val versions: List<VersionWithDetails>,
)

// Room's @Relation has no ORDER BY: original version first, then by id (creation order); children by position.
fun RecipeWithVersions.sortedForDisplay(): RecipeWithVersions = copy(
  versions = versions
    .sortedWith(compareByDescending<VersionWithDetails> { it.version.isOriginal }.thenBy { it.version.id })
    .map { v ->
      v.copy(
        ingredients = v.ingredients.sortedWith(compareBy<Ingredient>({ it.position }, { it.id })),
        steps = v.steps.sortedWith(compareBy<Step>({ it.position }, { it.id })),
      )
    }
)
