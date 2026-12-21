package com.example.misenotes.viewmodel

import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor

/** Upper limit of an ingredient quantity. */
const val MAX_QUANTITY = 100_000.0

// Anything smaller would be displayed as "0".
private const val MIN_QUANTITY = 0.01

private val decimalPattern = Regex("""[0-9]+(?:\.[0-9]+)?|\.[0-9]+""")
private val fractionPattern = Regex("""([0-9]+)/([0-9]+)""")
private val mixedPattern = Regex("""([0-9]+)\s+([0-9]+)/([0-9]+)""")
private val groupedThousandsPattern = Regex("""[1-9][0-9]{0,2}(?:,[0-9]{3})+""")

/**
 * "2", "0.5", "0,5", "1/2", "1 1/2" (surrounding spaces ignored) → value in [0.01, [MAX_QUANTITY]];
 * blank or anything else → null. "1,000" is rejected too: it could mean 1 or 1000.
 */
fun parseQuantity(text: String): Double? {
  if (groupedThousandsPattern.matches(text.trim())) return null
  val trimmed = text.trim().replace(',', '.')
  val value = when {
    decimalPattern.matches(trimmed) -> trimmed.toDoubleOrNull()
    else -> {
      val mixed = mixedPattern.matchEntire(trimmed)
      val fraction = fractionPattern.matchEntire(trimmed)
      when {
        mixed != null -> {
          val (whole, numerator, denominator) = mixed.destructured
          divide(numerator, denominator)?.let { whole.toDouble() + it }
        }
        fraction != null -> {
          val (numerator, denominator) = fraction.destructured
          divide(numerator, denominator)
        }
        else -> null
      }
    }
  }
  return value?.takeIf { it in MIN_QUANTITY..MAX_QUANTITY }
}

private fun divide(numerator: String, denominator: String): Double? {
  val bottom = denominator.toDoubleOrNull()?.takeIf { it > 0.0 } ?: return null
  return numerator.toDoubleOrNull()?.div(bottom)
}

// Fractions cooks write; a value this close to one is shown as that fraction.
private val commonFractions = listOf(
  1.0 / 4 to "1/4",
  1.0 / 3 to "1/3",
  1.0 / 2 to "1/2",
  2.0 / 3 to "2/3",
  3.0 / 4 to "3/4",
)
private const val FRACTION_TOLERANCE = 0.005

/** Fractions offered as shortcuts: the decimal keyboard usually has no "/". */
val QUANTITY_FRACTIONS: List<String> = commonFractions.map { it.second }

// A whole number, optionally followed by a fraction that a new fraction replaces.
private val wholeNumberPattern = Regex("""(0*[1-9][0-9]*)(\s+[0-9]+/[0-9]+)?""")

/**
 * Adds [fraction] to a whole quantity ("1" → "1 1/2") or swaps the fraction of a mixed one
 * ("1 1/4" → "1 1/2"); any other text is replaced by it.
 */
fun withFraction(text: String, fraction: String): String {
  val whole = wholeNumberPattern.matchEntire(text.trim())?.groupValues?.get(1)
  return if (whole != null) "$whole $fraction" else fraction
}

/**
 * 2.0 → "2"; 0.5 → "1/2"; 1.5 → "1 1/2"; quarters and thirds as fractions;
 * anything else with up to 2 decimals and [locale]'s decimal separator.
 */
fun formatQuantity(value: Double, locale: Locale): String {
  val whole = floor(value)
  val rest = value - whole
  if (rest < FRACTION_TOLERANCE) return whole.toLong().toString()
  if (rest > 1 - FRACTION_TOLERANCE) return (whole.toLong() + 1).toString()
  val fraction = commonFractions.firstOrNull { abs(rest - it.first) < FRACTION_TOLERANCE }?.second
  if (fraction != null) return if (whole == 0.0) fraction else "${whole.toLong()} $fraction"
  val format = DecimalFormat("0.##", DecimalFormatSymbols.getInstance(locale))
  format.roundingMode = RoundingMode.HALF_UP
  return format.format(value)
}
