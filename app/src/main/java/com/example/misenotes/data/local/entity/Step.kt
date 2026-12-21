package com.example.misenotes.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "steps",
  foreignKeys = [ForeignKey(
    entity = RecipeVersion::class,
    parentColumns = ["id"],
    childColumns = ["versionId"],
    onDelete = ForeignKey.CASCADE
  )],
  indices = [Index("versionId")]
)
data class Step(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val versionId: Long,
  val position: Int = 0,
  // SQL default too, so a later automatic migration can add the column to existing rows.
  @ColumnInfo(defaultValue = "") val title: String = "",
  val text: String,
  val durationMin: Int? = null,
)
