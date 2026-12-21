package com.example.misenotes.ui.components

import androidx.annotation.PluralsRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.example.misenotes.R
import com.example.misenotes.data.local.entity.MeasurementUnit
import com.example.misenotes.viewmodel.formatQuantity

/**
 * One line such as "200 g flour", "2 eggs", "Salt, to taste" or "2 cloves garlic, chopped".
 *
 * @param quantity null when it can't be read as a number; [typedQuantity] is then shown as is.
 */
@Composable
fun ingredientText(
  name: String,
  quantity: Double?,
  unit: MeasurementUnit,
  preparation: String,
  typedQuantity: String = "",
): String {
  val amount = quantity?.let { formatQuantity(it, LocalConfiguration.current.locales[0]) } ?: typedQuantity.trim()
  // The name can be missing while the recipe is being written; trim() drops the space left for it.
  val line = when {
    unit == MeasurementUnit.TO_TASTE ->
      if (name.isBlank()) unitName(unit) else stringResource(R.string.ingredient_line_to_taste, name.trim())
    amount.isEmpty() -> name.trim()
    unit == MeasurementUnit.PIECE -> stringResource(R.string.ingredient_line_no_unit, amount, name.trim()).trim()
    else -> stringResource(R.string.ingredient_line, amount, unitLabel(unit, quantity), name.trim()).trim()
  }
  return when {
    preparation.isBlank() -> line
    line.isEmpty() -> preparation.trim()
    else -> stringResource(R.string.ingredient_with_preparation, line, preparation.trim())
  }
}

/** Unit as written between the quantity and the name; "" for units that aren't written there. */
@Composable
private fun unitLabel(unit: MeasurementUnit, quantity: Double?): String = when (unit) {
  MeasurementUnit.GRAM -> stringResource(R.string.unit_gram)
  MeasurementUnit.KILOGRAM -> stringResource(R.string.unit_kilogram)
  MeasurementUnit.OUNCE -> stringResource(R.string.unit_ounce)
  MeasurementUnit.POUND -> stringResource(R.string.unit_pound)
  MeasurementUnit.MILLILITER -> stringResource(R.string.unit_milliliter)
  MeasurementUnit.CENTILITER -> stringResource(R.string.unit_centiliter)
  MeasurementUnit.LITER -> stringResource(R.string.unit_liter)
  MeasurementUnit.FLUID_OUNCE -> stringResource(R.string.unit_fluid_ounce)
  MeasurementUnit.CUP -> countedUnit(R.plurals.unit_cup, quantity)
  MeasurementUnit.TABLESPOON -> stringResource(R.string.unit_tablespoon)
  MeasurementUnit.TEASPOON -> stringResource(R.string.unit_teaspoon)
  MeasurementUnit.PINT -> countedUnit(R.plurals.unit_pint, quantity)
  MeasurementUnit.QUART -> countedUnit(R.plurals.unit_quart, quantity)
  MeasurementUnit.CLOVE -> countedUnit(R.plurals.unit_clove, quantity)
  MeasurementUnit.SLICE -> countedUnit(R.plurals.unit_slice, quantity)
  MeasurementUnit.CAN -> countedUnit(R.plurals.unit_can, quantity)
  MeasurementUnit.BUNCH -> countedUnit(R.plurals.unit_bunch, quantity)
  MeasurementUnit.HANDFUL -> countedUnit(R.plurals.unit_handful, quantity)
  MeasurementUnit.DASH -> countedUnit(R.plurals.unit_dash, quantity)
  MeasurementUnit.PINCH -> countedUnit(R.plurals.unit_pinch, quantity)
  MeasurementUnit.PIECE, MeasurementUnit.TO_TASTE -> ""
}

// English rule: up to one is singular ("1/2 cup", "1 1/2 cups"). Review it when adding languages.
@Composable
private fun countedUnit(@PluralsRes id: Int, quantity: Double?): String =
  pluralStringResource(id, if (quantity != null && quantity <= 1.0) 1 else 2)

/** Full name of the unit, as listed in the unit menu. */
@Composable
fun unitName(unit: MeasurementUnit): String = stringResource(
  when (unit) {
    MeasurementUnit.GRAM -> R.string.unit_name_gram
    MeasurementUnit.KILOGRAM -> R.string.unit_name_kilogram
    MeasurementUnit.OUNCE -> R.string.unit_name_ounce
    MeasurementUnit.POUND -> R.string.unit_name_pound
    MeasurementUnit.MILLILITER -> R.string.unit_name_milliliter
    MeasurementUnit.CENTILITER -> R.string.unit_name_centiliter
    MeasurementUnit.LITER -> R.string.unit_name_liter
    MeasurementUnit.FLUID_OUNCE -> R.string.unit_name_fluid_ounce
    MeasurementUnit.CUP -> R.string.unit_name_cup
    MeasurementUnit.TABLESPOON -> R.string.unit_name_tablespoon
    MeasurementUnit.TEASPOON -> R.string.unit_name_teaspoon
    MeasurementUnit.PINT -> R.string.unit_name_pint
    MeasurementUnit.QUART -> R.string.unit_name_quart
    MeasurementUnit.PIECE -> R.string.unit_name_piece
    MeasurementUnit.CLOVE -> R.string.unit_name_clove
    MeasurementUnit.SLICE -> R.string.unit_name_slice
    MeasurementUnit.CAN -> R.string.unit_name_can
    MeasurementUnit.BUNCH -> R.string.unit_name_bunch
    MeasurementUnit.HANDFUL -> R.string.unit_name_handful
    MeasurementUnit.DASH -> R.string.unit_name_dash
    MeasurementUnit.PINCH -> R.string.unit_name_pinch
    MeasurementUnit.TO_TASTE -> R.string.unit_name_to_taste
  }
)
