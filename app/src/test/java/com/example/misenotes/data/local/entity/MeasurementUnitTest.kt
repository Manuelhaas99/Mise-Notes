package com.example.misenotes.data.local.entity

import org.junit.Assert.assertEquals
import org.junit.Test

class MeasurementUnitTest {

  // Room persists these names; this list must only grow, never rename or drop entries.
  private val persistedNames = listOf(
    "GRAM", "KILOGRAM", "OUNCE", "POUND",
    "MILLILITER", "CENTILITER", "LITER", "FLUID_OUNCE", "CUP", "TABLESPOON", "TEASPOON",
    "PINT", "QUART",
    "PIECE", "CLOVE", "SLICE", "CAN", "BUNCH", "HANDFUL", "DASH", "PINCH", "TO_TASTE"
  )

  @Test
  fun names_matchPersistedValues() {
    // Sorted so that reordering constants (which is safe) does not fail the test.
    assertEquals(persistedNames.sorted(), MeasurementUnit.entries.map { it.name }.sorted())
  }
}
