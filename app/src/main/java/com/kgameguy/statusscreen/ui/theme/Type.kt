package com.kgameguy.statusscreen.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.kgameguy.statusscreen.R

private val Headings = FontFamily(Font(R.font.jersey25_regular, FontWeight.Bold))
private val Body = FontFamily(
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

private fun TextStyle.headings() = copy(fontFamily = Headings, fontWeight = FontWeight.Bold)
private fun TextStyle.body() = copy(fontFamily = Body, fontWeight = FontWeight.SemiBold)

private val Base = Typography()

internal val StatusTypography = Typography(
    displaySmall   = Base.displaySmall.headings(),
    headlineLarge  = Base.headlineLarge.headings(),
    headlineMedium = Base.headlineMedium.headings(),
    headlineSmall  = Base.headlineSmall.headings(),
    titleLarge     = Base.titleLarge.headings(),
    titleMedium    = Base.titleMedium.body(),
    titleSmall     = Base.titleSmall.body(),
    bodyLarge      = Base.bodyLarge.body(),
    bodyMedium     = Base.bodyMedium.body(),
    bodySmall      = Base.bodySmall.body(),
    labelLarge     = Base.labelLarge.body().copy(fontWeight = FontWeight.ExtraBold),
    labelMedium    = Base.labelMedium.headings(),
    labelSmall     = Base.labelSmall.body(),
)
