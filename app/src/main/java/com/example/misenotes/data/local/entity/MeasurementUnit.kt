package com.example.misenotes.data.local.entity

/**
 * Units an ingredient quantity can be expressed in.
 *
 * Room stores each value by its [name], so renaming or removing a constant breaks
 * ingredients already saved with it. Adding new constants or reordering them is safe.
 */
enum class MeasurementUnit {
  // Mass
  GRAM,
  KILOGRAM,
  OUNCE,
  POUND,

  // Volume
  MILLILITER,
  CENTILITER,
  LITER,
  FLUID_OUNCE,
  CUP,
  TABLESPOON,
  TEASPOON,
  PINT,
  QUART,

  // Count and other
  PIECE,
  CLOVE,
  SLICE,
  CAN,
  BUNCH,
  HANDFUL,
  DASH,
  PINCH,
  TO_TASTE
}
