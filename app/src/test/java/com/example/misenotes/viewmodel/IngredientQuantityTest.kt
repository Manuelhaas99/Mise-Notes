package com.example.misenotes.viewmodel

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class IngredientQuantityTest {

  @Test
  fun parseQuantity_acceptsDecimalsFractionsAndMixedNumbers() {
    val valid = mapOf(
      "2" to 2.0, " 0.5 " to 0.5, "0,5" to 0.5, "1/2" to 0.5, "1 1/2" to 1.5, "3/4" to 0.75, "100000" to MAX_QUANTITY,
      "0,125" to 0.125, "1,25" to 1.25, "0.01" to 0.01,
    )
    for ((text, expected) in valid) assertEquals(text, expected, parseQuantity(text)!!, 0.0)
  }

  @Test
  fun parseQuantity_rejectsEverythingElse() {
    for (text in listOf("", "  ", "0", "0/2", "-1", "+1", "1/0", "1 1/0", "abc", "1//2", "1.2.3", "100001", "1e3") +
      listOf("1,000", "12,500", "1,000,000", "0.004", "1/300")) {
      assertNull(text, parseQuantity(text))
    }
  }

  @Test
  fun formatQuantity_showsWholeNumbersAndCommonFractions() {
    val expected = mapOf(
      2.0 to "2", 0.5 to "1/2", 1.5 to "1 1/2", 0.25 to "1/4", 2.75 to "2 3/4", 0.33 to "1/3", 2.0 / 3 to "2/3",
      1500.0 to "1500", 1.999 to "2",
    )
    for ((value, text) in expected) assertEquals(text, formatQuantity(value, Locale.US))
  }

  @Test
  fun formatQuantity_otherValues_useTwoDecimalsAndTheLocaleSeparator() {
    assertEquals("0.13", formatQuantity(0.125, Locale.US))
    assertEquals("0,13", formatQuantity(0.125, Locale.GERMANY))
    assertEquals("0.26", formatQuantity(0.26, Locale.US))
    assertEquals("1500.3", formatQuantity(1500.3, Locale.US))
  }

  @Test
  fun withFraction_addsItToAWholeNumber_swapsTheFractionOfAMixedOne_andReplacesAnythingElse() {
    assertEquals("1 1/2", withFraction("1", "1/2"))
    assertEquals("12 1/4", withFraction(" 12 ", "1/4"))
    assertEquals("1/2", withFraction("", "1/2"))
    assertEquals("1/2", withFraction("0", "1/2"))
    assertEquals("1/2", withFraction("1/4", "1/2"))
    assertEquals("1 1/2", withFraction("1 1/4", "1/2"))
    assertEquals("3 2/3", withFraction(" 3  1/3 ", "2/3"))
    assertEquals("1/2", withFraction("0 1/4", "1/2"))
    assertEquals("1/2", withFraction("1 1/4 cup", "1/2"))
    assertEquals("1/2", withFraction("0.5", "1/2"))
  }

  @Test
  fun quantityFractions_areAllValidQuantities() {
    assertEquals(listOf("1/4", "1/3", "1/2", "2/3", "3/4"), QUANTITY_FRACTIONS)
    QUANTITY_FRACTIONS.forEach { assertNotNull(parseQuantity(it)) }
  }
}
