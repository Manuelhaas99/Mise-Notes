package com.example.misenotes.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Dashed line along the inside of [shape]. */
fun Modifier.dashedBorder(width: Dp, color: Color, shape: Shape): Modifier = drawWithCache {
  val strokeWidth = width.toPx()
  // Inset by half the stroke so none of it falls outside the bounds.
  val outline = shape.createOutline(
    Size(size.width - strokeWidth, size.height - strokeWidth), layoutDirection, this
  )
  val stroke = Stroke(strokeWidth, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())))
  onDrawBehind {
    translate(strokeWidth / 2, strokeWidth / 2) { drawOutline(outline, color, style = stroke) }
  }
}
