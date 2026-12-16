package com.example.misenotes.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "ingredients",
  foreignKeys = [ForeignKey(
    entity = RecipeVersion::class,
    parentColumns = ["id"],
    childColumns = ["versionId"],
    onDelete = ForeignKey.CASCADE
  )],
  indices = [Index("versionId")]
)
data class Ingredient(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val versionId: Long,
  val name: String,
  val quantity: Double = 0.0,
  val unit: MeasurementUnit = MeasurementUnit.GRAM,
  val preparation: String = "",
  val position: Int = 0,
)
