package com.qazan.app.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

private val base = Typography()

/** Serif headlines, like in a printed cookbook. Body text stays sans-serif for easy reading. */
internal val QazanTypography = Typography(
    headlineMedium = base.headlineMedium.copy(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
    ),
    headlineSmall = base.headlineSmall.copy(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
    ),
    titleLarge = base.titleLarge.copy(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
)
