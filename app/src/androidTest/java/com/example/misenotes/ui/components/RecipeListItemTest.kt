package com.example.misenotes.ui.components

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.misenotes.R
import com.example.misenotes.data.local.entity.Recipe
import com.example.misenotes.data.local.relation.RecipeSummary
import com.example.misenotes.ui.theme.MiseNotesTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecipeListItemTest {

  @get:Rule
  val composeRule = createComposeRule()

  private val res = InstrumentationRegistry.getInstrumentation().targetContext.resources
  private val summary = RecipeSummary(Recipe(id = 1, title = "Pasta carbonara", category = "Italian"), servings = 4)

  private var openCalls = 0
  private var deleteCalls = 0

  private fun setItem() {
    composeRule.setContent {
      MiseNotesTheme {
        RecipeListItem(summary, onOpen = { openCalls++ }, onDelete = { deleteCalls++ })
      }
    }
  }

  @Test
  fun row_hasOpenRecipeClickLabel() {
    setItem()
    val openLabel = res.getString(R.string.action_open_recipe)

    composeRule.onNode(hasText("Pasta carbonara") and hasClickAction())
      .assert(
        SemanticsMatcher("OnClick label is $openLabel") {
          it.config.getOrNull(SemanticsActions.OnClick)?.label == openLabel
        }
      )
      .performClick()

    assertEquals(1, openCalls)
    assertEquals(0, deleteCalls)
  }

  @Test
  fun deleteButton_doesNotOpenRecipe() {
    setItem()

    composeRule.onNodeWithContentDescription(res.getString(R.string.action_delete_recipe, "Pasta carbonara"))
      .performClick()

    assertEquals(1, deleteCalls)
    assertEquals(0, openCalls)
  }
}
