package com.example.misenotes.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.misenotes.R
import com.example.misenotes.ui.theme.MiseNotesTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EditorSheetTest {

  @get:Rule
  val composeRule = createComposeRule()

  private val res = InstrumentationRegistry.getInstrumentation().targetContext.resources
  private var removes = 0
  private var closes = 0

  @Before
  fun setUp() {
    composeRule.setContent {
      MiseNotesTheme {
        var open by remember { mutableStateOf(true) }
        if (open) {
          EditorSheet(
            title = "Edit",
            moveBack = MoveAction(Icons.Rounded.KeyboardArrowUp, "Up", enabled = false) {},
            moveForward = MoveAction(Icons.Rounded.KeyboardArrowDown, "Down", enabled = false) {},
            removeLabel = REMOVE,
            onRemove = {
              removes++
              open = false
            },
            onClose = {
              closes++
              open = false
            },
          ) {}
        }
      }
    }
    composeRule.waitForIdle()
  }

  private fun done() = composeRule.onNodeWithText(res.getString(R.string.action_done))

  @Test
  fun doneTappedTwice_thenRemove_closesOnce() {
    composeRule.mainClock.autoAdvance = false

    done().performClick()
    done().performClick()
    composeRule.onNodeWithContentDescription(REMOVE).performClick()
    composeRule.mainClock.autoAdvance = true
    composeRule.waitForIdle()

    assertEquals(1, closes)
    assertEquals(0, removes)
  }

  @Test
  fun backDuringTheRemoveAnimation_stillRemovesOnce() {
    composeRule.mainClock.autoAdvance = false

    composeRule.onNodeWithContentDescription(REMOVE).performClick()
    repeat(3) { composeRule.mainClock.advanceTimeByFrame() }
    Espresso.pressBack()
    composeRule.mainClock.autoAdvance = true
    composeRule.waitForIdle()

    assertEquals(1, removes)
    assertEquals(0, closes)
  }

  private companion object {
    const val REMOVE = "Remove"
  }
}
