package com.example.misenotes.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
  tableName = "recipe_tag",
  primaryKeys = ["recipeId", "tagId"],
  foreignKeys = [
    ForeignKey(
      entity = Recipe::class,
      parentColumns = ["id"],
      childColumns = ["recipeId"],
      onDelete = ForeignKey.CASCADE
    ),
    ForeignKey(
      entity = Tag::class,
      parentColumns = ["id"],
      childColumns = ["tagId"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [Index("tagId")]
)
data class RecipeTagCrossRef(
  val recipeId: Long,
  val tagId: Long,
)
