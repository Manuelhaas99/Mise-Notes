package com.example.misenotes.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.misenotes.R

private val fontProvider = GoogleFont.Provider(
  providerAuthority = "com.google.android.gms.fonts",
  providerPackage = "com.google.android.gms",
  certificates = R.array.com_google_android_gms_fonts_certs,
)

private val GoogleSansFlex = GoogleFont("Google Sans Flex")
private val RobotoFlex = GoogleFont("Roboto Flex")

// For each weight Compose tries the fonts in list order, so Roboto Flex loads only if Google Sans Flex fails.
val MiseFontFamily = FontFamily(
  Font(googleFont = GoogleSansFlex, fontProvider = fontProvider, weight = FontWeight.Normal),
  Font(googleFont = GoogleSansFlex, fontProvider = fontProvider, weight = FontWeight.Medium),
  Font(googleFont = GoogleSansFlex, fontProvider = fontProvider, weight = FontWeight.SemiBold),
  Font(googleFont = RobotoFlex, fontProvider = fontProvider, weight = FontWeight.Normal),
  Font(googleFont = RobotoFlex, fontProvider = fontProvider, weight = FontWeight.Medium),
  Font(googleFont = RobotoFlex, fontProvider = fontProvider, weight = FontWeight.SemiBold),
)

private val Default = Typography()

private fun TextStyle.mise(size: TextUnit, weight: FontWeight, lineHeight: TextUnit) = copy(
  fontFamily = MiseFontFamily,
  fontSize = size,
  fontWeight = weight,
  lineHeight = lineHeight,
)

val Typography = Typography(
  // Big step numbers
  displaySmall = Default.displaySmall.mise(44.sp, FontWeight.SemiBold, 44.sp),
  // Screen titles
  headlineSmall = Default.headlineSmall.mise(24.sp, FontWeight.SemiBold, 32.sp),
  // Top app bar
  titleLarge = Default.titleLarge.mise(20.sp, FontWeight.Medium, 28.sp),
  // Section headers
  titleMedium = Default.titleMedium.mise(18.sp, FontWeight.SemiBold, 24.sp),
  // Names in lists
  titleSmall = Default.titleSmall.mise(16.sp, FontWeight.SemiBold, 22.sp),
  bodyLarge = Default.bodyLarge.mise(16.sp, FontWeight.Normal, 24.sp),
  bodyMedium = Default.bodyMedium.mise(14.sp, FontWeight.Normal, 20.sp),
  bodySmall = Default.bodySmall.mise(13.sp, FontWeight.Normal, 18.sp),
  // Buttons
  labelLarge = Default.labelLarge.mise(14.sp, FontWeight.SemiBold, 20.sp),
  labelMedium = Default.labelMedium.mise(12.sp, FontWeight.Medium, 16.sp),
  labelSmall = Default.labelSmall.mise(11.sp, FontWeight.SemiBold, 16.sp),
  displayLarge = Default.displayLarge.copy(fontFamily = MiseFontFamily),
  displayMedium = Default.displayMedium.copy(fontFamily = MiseFontFamily),
  headlineLarge = Default.headlineLarge.copy(fontFamily = MiseFontFamily),
  headlineMedium = Default.headlineMedium.copy(fontFamily = MiseFontFamily),
)
