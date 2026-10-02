package com.securex.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.R

/** IBM Plex Sans Arabic (OFL licensed, bundled offline). Covers both Arabic and Latin text. */
val PlexSansArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
)

private fun style(size: TextUnit, weight: FontWeight, lineHeight: Float) = TextStyle(
    fontFamily = PlexSansArabic,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight.em,
)

private const val HEADING_LINE = 1.25f
private const val BODY_LINE = 1.55f

/**
 * Type scale from tokens.json (hero 27, page title 22, section 17, body 13, supporting 11,
 * label 10), mapped onto Material 3 roles. Sizes are in sp, so they follow the user's font size.
 */
val SecureXTypography = Typography(
    headlineLarge = style(27.sp, FontWeight.SemiBold, HEADING_LINE), // hero
    headlineSmall = style(22.sp, FontWeight.SemiBold, HEADING_LINE), // page title
    titleLarge = style(22.sp, FontWeight.SemiBold, HEADING_LINE),
    titleMedium = style(17.sp, FontWeight.SemiBold, HEADING_LINE), // section
    titleSmall = style(13.sp, FontWeight.SemiBold, BODY_LINE), // row title
    bodyLarge = style(15.sp, FontWeight.Normal, BODY_LINE), // text fields
    bodyMedium = style(13.sp, FontWeight.Normal, BODY_LINE), // body
    bodySmall = style(11.sp, FontWeight.Normal, BODY_LINE), // supporting
    labelLarge = style(13.sp, FontWeight.SemiBold, HEADING_LINE), // buttons
    labelMedium = style(11.sp, FontWeight.SemiBold, HEADING_LINE),
    labelSmall = style(10.sp, FontWeight.SemiBold, HEADING_LINE), // eyebrow labels
)
