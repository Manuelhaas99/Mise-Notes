package com.example.misenotes.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
private fun ThemeSample() {
  val colors = MaterialTheme.colorScheme
  val mise = MaterialTheme.miseColors
  val type = MaterialTheme.typography
  val shapes = MaterialTheme.shapes
  Surface(color = colors.background) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Swatch("bg", colors.background, colors.onBackground, shapes.medium, colors.outlineVariant)
        Swatch("s1", colors.surfaceContainerLow, colors.onSurface, shapes.medium)
        Swatch("s2", colors.surfaceContainer, colors.onSurface, shapes.medium)
        Swatch("pri", colors.primary, colors.onPrimary, shapes.medium)
        Swatch("priC", colors.primaryContainer, colors.onPrimaryContainer, shapes.medium)
        Swatch("terC", colors.tertiaryContainer, colors.onTertiaryContainer, shapes.medium)
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        mise.recipeTones.forEachIndexed { index, tone ->
          Swatch("tone${index + 1}", tone, mise.onRecipeTone, shapes.medium)
        }
        Swatch("chg", mise.changedBackground, colors.onSurface, shapes.medium, mise.changedBorder)
        Swatch("row", mise.changedRowBackground, colors.onSurface, shapes.medium)
      }
      HorizontalDivider(color = mise.divider)
      TypeSample("displaySmall 1", type.displaySmall)
      TypeSample("headlineSmall", type.headlineSmall)
      TypeSample("titleLarge", type.titleLarge)
      TypeSample("titleMedium", type.titleMedium)
      TypeSample("titleSmall", type.titleSmall)
      TypeSample("bodyLarge", type.bodyLarge)
      TypeSample("bodyMedium", type.bodyMedium)
      TypeSample("bodySmall", type.bodySmall, colors.onSurfaceVariant)
      TypeSample("labelLarge", type.labelLarge, colors.primary)
      TypeSample("labelMedium", type.labelMedium, colors.onSurfaceVariant)
      TypeSample("labelSmall", type.labelSmall, colors.onSurfaceVariant)
    }
  }
}

@Composable
private fun Swatch(label: String, color: Color, onColor: Color, shape: Shape, border: Color = color) {
  Box(
    modifier = Modifier
      .size(48.dp)
      .background(color, shape)
      .border(1.dp, border, shape),
    contentAlignment = Alignment.Center,
  ) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = onColor)
  }
}

@Composable
private fun TypeSample(name: String, style: TextStyle, color: Color = MaterialTheme.colorScheme.onSurface) {
  Text(name, style = style, color = color, modifier = Modifier.fillMaxWidth())
}

@Preview(name = "Light", widthDp = 420)
@Composable
private fun LightThemePreview() {
  MiseNotesTheme(darkTheme = false) { ThemeSample() }
}

@Preview(name = "Dark - Graphite", widthDp = 420)
@Composable
private fun GraphiteThemePreview() {
  MiseNotesTheme(darkTheme = true, darkVariant = DarkVariant.GRAPHITE) { ThemeSample() }
}

@Preview(name = "Dark - Midnight", widthDp = 420)
@Composable
private fun MidnightThemePreview() {
  MiseNotesTheme(darkTheme = true, darkVariant = DarkVariant.MIDNIGHT) { ThemeSample() }
}

@Preview(name = "Dark - OLED", widthDp = 420)
@Composable
private fun OledThemePreview() {
  MiseNotesTheme(darkTheme = true, darkVariant = DarkVariant.OLED) { ThemeSample() }
}

@Preview(name = "Dark - Stone", widthDp = 420)
@Composable
private fun StoneThemePreview() {
  MiseNotesTheme(darkTheme = true, darkVariant = DarkVariant.STONE) { ThemeSample() }
}

@Preview(name = "Dark - Terracotta", widthDp = 420)
@Composable
private fun TerracottaThemePreview() {
  MiseNotesTheme(darkTheme = true, darkVariant = DarkVariant.TERRACOTTA) { ThemeSample() }
}
