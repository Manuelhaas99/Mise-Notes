package com.example.misenotes.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue

/** One drag of the row [key] inside a vertical list whose rows are [gap] pixels apart. */
internal class RowDrag(val key: Long, keys: List<Long>, private val gap: Float) {
  // Own copy of the order: several pointer events can arrive before the list recomposes.
  private val order = keys.toMutableList()
  private val startIndex = order.indexOf(key)
  private var index = startIndex
  private var fingerOffset = 0f

  /** Vertical distance in pixels between the row and its current place in the list. */
  var offset by mutableFloatStateOf(0f)
    private set

  val hasMoved: Boolean get() = index != startIndex

  /** False once the list was changed by something other than this drag, which must then stop. */
  fun matches(keys: List<Long>): Boolean = order == keys

  /** Moves the row [delta] pixels; [onMove] gets +1 or -1 each time it crosses the middle of a neighbour. */
  fun dragBy(delta: Float, heightOf: (key: Long) -> Int, onMove: (Int) -> Unit) {
    fingerOffset += delta
    while (true) {
      val above = order.getOrNull(index - 1)?.let(heightOf)
      val below = order.getOrNull(index + 1)?.let(heightOf)
      if (below != null && fingerOffset > gap + below / 2f) {
        fingerOffset -= below + gap
        step(1, onMove)
      } else if (above != null && fingerOffset < -(gap + above / 2f)) {
        fingerOffset += above + gap
        step(-1, onMove)
      } else {
        break
      }
    }
    // The first and last rows don't leave the list, even if the finger does.
    offset = fingerOffset.coerceIn(
      minimumValue = if (index == 0) 0f else Float.NEGATIVE_INFINITY,
      maximumValue = if (index == order.lastIndex) 0f else Float.POSITIVE_INFINITY,
    )
  }

  private fun step(direction: Int, onMove: (Int) -> Unit) {
    order.removeAt(index)
    index += direction
    order.add(index, key)
    onMove(direction)
  }
}
