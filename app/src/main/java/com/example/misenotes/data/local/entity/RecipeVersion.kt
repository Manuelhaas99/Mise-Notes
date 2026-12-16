package com.example.misenotes.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "recipe_versions",
  foreignKeys = [ForeignKey(
    entity = Recipe::class,
    parentColumns = ["id"],
    childColumns = ["recipeId"],
    onDelete = ForeignKey.CASCADE
  )],
  indices = [Index("recipeId")]
)
data class RecipeVersion(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val recipeId: Long,
  val isOriginal: Boolean = false,
  // User-given name for personal versions. Empty for the original: the UI shows a
  // localized label instead (see RecipeVersion.displayName()), so no UI text lives in the database.
  val name: String = "",
  val servings: Int = 1,
  val prepTimeMin: Int = 0,
  val cookingTimeMin: Int = 0,
  val photoPath: String? = null,
  val notes: String = "",
  val rating: Int? = null,
)
