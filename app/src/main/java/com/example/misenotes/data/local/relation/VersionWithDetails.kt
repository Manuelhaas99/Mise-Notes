package com.example.misenotes.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step

data class VersionWithDetails(
  @Embedded val version: RecipeVersion,
  @Relation(parentColumn = "id", entityColumn = "versionId")
  val ingredients: List<Ingredient>,
  @Relation(parentColumn = "id", entityColumn = "versionId")
  val steps: List<Step>,
)
