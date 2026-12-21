package com.example.misenotes.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RowDragTest {

  private val moves = mutableListOf<Int>()

  // Rows of 40 px, except key 3 which is 80 px tall; 2 px between them.
  private fun RowDrag.dragBy(delta: Float) = dragBy(delta, heightOf = { if (it == 3L) 80 else 40 }) { moves += it }

  @Test
  fun crossingTheMiddleOfTheNeighbour_movesOnePlaceAndKeepsTheRowUnderTheFinger() {
    val drag = RowDrag(key = 1, keys = listOf(1, 2, 3), gap = 2f)

    drag.dragBy(22f)
    assertEquals(emptyList<Int>(), moves)
    assertEquals(22f, drag.offset)

    drag.dragBy(1f)
    assertEquals(listOf(1), moves)
    assertEquals(23f - 42f, drag.offset)
    assertTrue(drag.hasMoved)
  }

  @Test
  fun oneBigDrag_crossesSeveralRowsOfDifferentHeight() {
    val drag = RowDrag(key = 1, keys = listOf(1, 2, 3, 4), gap = 2f)

    drag.dragBy(42f + 82f + 10f)

    assertEquals(listOf(1, 1), moves)
    assertEquals(10f, drag.offset)
  }

  @Test
  fun draggingBack_returnsToTheStartAndCountsAsNotMoved() {
    val drag = RowDrag(key = 2, keys = listOf(1, 2), gap = 2f)

    drag.dragBy(-42f)
    drag.dragBy(42f)

    assertEquals(listOf(-1, 1), moves)
    assertFalse(drag.hasMoved)
  }

  @Test
  fun atTheEdges_theRowStaysInsideTheList() {
    val first = RowDrag(key = 1, keys = listOf(1, 2), gap = 2f)
    first.dragBy(-100f)
    assertEquals(0f, first.offset)

    val last = RowDrag(key = 2, keys = listOf(1, 2), gap = 2f)
    last.dragBy(100f)
    assertEquals(0f, last.offset)

    assertTrue(moves.isEmpty())
  }

  @Test
  fun matches_followsItsOwnMoves_butNotOtherChanges() {
    val drag = RowDrag(key = 1, keys = listOf(1, 2, 3), gap = 2f)

    drag.dragBy(23f)

    assertTrue(drag.matches(listOf(2, 1, 3)))
    assertFalse(drag.matches(listOf(1, 2, 3)))
    assertFalse(drag.matches(listOf(2, 1, 3, 4)))
  }
}
