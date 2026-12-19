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
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold)
)

val Almarai = FontFamily(
    Font(R.font.almarai_regular, FontWeight.Normal),
    Font(R.font.almarai_bold, FontWeight.SemiBold),
    Font(R.font.almarai_bold, FontWeight.Bold),
    Font(R.font.almarai_extrabold, FontWeight.ExtraBold)
)

private val Cairo = FontFamily(
    Font(R.font.cairo_500, FontWeight.Medium),
    Font(R.font.cairo_600, FontWeight.SemiBold),
    Font(R.font.cairo_700, FontWeight.Bold),
    Font(R.font.cairo_800, FontWeight.ExtraBold)
)

private val Manrope = FontFamily(
    Font(R.font.manrope_500, FontWeight.Medium),
    Font(R.font.manrope_600, FontWeight.SemiBold),
    Font(R.font.manrope_700, FontWeight.Bold),
    Font(R.font.manrope_800, FontWeight.ExtraBold)
)

fun consumerTypography(arabic: Boolean): Typography {
    if (!arabic) return SecureXTypography
    fun TextStyle.arabic() = copy(fontFamily = Cairo)
    return SecureXTypography.run {
        copy(
            headlineLarge = headlineLarge.arabic(),
            headlineSmall = headlineSmall.arabic(),
            titleLarge = titleLarge.arabic(),
            titleMedium = titleMedium.arabic(),
            titleSmall = titleSmall.arabic(),
            bodyLarge = bodyLarge.arabic(),
            bodyMedium = bodyMedium.arabic(),
            bodySmall = bodySmall.arabic(),
            labelLarge = labelLarge.arabic(),
            labelMedium = labelMedium.arabic(),
            labelSmall = labelSmall.arabic()
        )
    }
}

private fun style(size: TextUnit, weight: FontWeight, lineHeight: Float) = TextStyle(
    fontFamily = Manrope,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight.em
)

private const val HEADING_LINE = 1.4f
private const val BODY_LINE = 1.55f

/**
 * V3 type scale: page title 20, section 17, body/row 15, supporting 13 and navigation 12.
 * Sizes are in sp and follow the user font scale. Hosts use the larger headline role.
 */
val SecureXTypography = Typography(
    headlineLarge = style(20.sp, FontWeight.ExtraBold, HEADING_LINE), // page heading
    headlineSmall = style(24.sp, FontWeight.SemiBold, HEADING_LINE), // canonical destination
    titleLarge = style(20.sp, FontWeight.ExtraBold, HEADING_LINE),
    titleMedium = style(17.sp, FontWeight.ExtraBold, HEADING_LINE), // section
    titleSmall = style(15.sp, FontWeight.Bold, BODY_LINE), // row title
    bodyLarge = style(15.sp, FontWeight.Medium, BODY_LINE), // text fields
    bodyMedium = style(15.sp, FontWeight.Medium, BODY_LINE), // body
    bodySmall = style(13.sp, FontWeight.Medium, BODY_LINE), // supporting
    labelLarge = style(15.sp, FontWeight.Bold, HEADING_LINE), // buttons
    labelMedium = style(12.sp, FontWeight.Bold, HEADING_LINE),
    labelSmall = style(10.sp, FontWeight.SemiBold, HEADING_LINE) // eyebrow labels
)
