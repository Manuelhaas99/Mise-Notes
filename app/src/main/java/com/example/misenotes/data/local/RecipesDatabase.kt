package com.example.misenotes.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.misenotes.data.local.dao.RecipeDao
import com.example.misenotes.data.local.entity.Ingredient
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.entity.RecipeTagCrossRef
import com.example.misenotes.data.local.entity.RecipeVersion
import com.example.misenotes.data.local.entity.Step
import com.example.misenotes.data.local.entity.Tag

@Database(
  entities = [
    Recipe::class,
    RecipeVersion::class,
    Ingredient::class,
    Step::class,
    Tag::class,
    RecipeTagCrossRef::class
  ],
  version = 2,
  exportSchema = false
)
abstract class RecipesDatabase : RoomDatabase() {

  abstract fun recipeDao(): RecipeDao

  companion object {
    @Volatile
    private var instance: RecipesDatabase? = null

    fun getInstance(context: Context): RecipesDatabase =
      instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          RecipesDatabase::class.java,
          "recipes.db"
        )
          .fallbackToDestructiveMigration(dropAllTables = true) // development only
          .build()
          .also { instance = it }
      }
  }
}
