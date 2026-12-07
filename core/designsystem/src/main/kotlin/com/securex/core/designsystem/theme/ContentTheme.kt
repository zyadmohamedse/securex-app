package com.securex.core.designsystem.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

// The November Content boards use warm neutral surfaces and distinct result tones.
val SecureXColors.contentSubtle: Color
    get() = gallerySubtle

val SecureXColors.contentHighlight: Color
    get() = galleryHighlight

val SecureXColors.gallerySubtle: Color
    get() = if (isDark) Color(0xFF2A2F2A) else Color(0xFFF0F0EB)

val SecureXColors.galleryHighlight: Color
    get() = if (isDark) Color(0xFF41371D) else Color(0xFFFFF0BC)

val SecureXColors.galleryGoldLine: Color
    get() = if (isDark) Color(0xFF79632F) else Color(0xFFE5C258)

/** The appearance illustration shows both swatches in either app theme. */
object SecureXAppearanceSwatchColors {
    val light: Color = Color(0xFFFAF9F6)
    val dark: Color = Color(0xFF222823)
    val border: Color = Color(0xFF353B36)
    val accent: Color = Color(0xFFF5DFA1)
    val detail: Color = Color(0xFF8C9387)
}

@Composable
fun SecureXContentTheme(content: @Composable () -> Unit) = SecureXGalleryTheme(content)

/** Color and type roles shared by the approved November gallery boards. */
@Composable
fun SecureXGalleryTheme(content: @Composable () -> Unit) {
    val base = SecureXTheme.colors
    val colors = if (base.isDark) {
        base.copy(
            canvas = Color(0xFF161917), paper = Color(0xFF222623), ink = Color(0xFFF0F1E9),
            muted = Color(0xFFB2B8AE), line = Color(0xFF3A403A), brand = Color(0xFFE6E9DF),
            onBrand = Color(0xFF1E241E), onGold = Color(0xFF1E241F),
            amberText = Color(0xFFF5C47D), amberSoft = Color(0xFF3D2E1C),
            coralText = Color(0xFFFFB3A6), coralSoft = Color(0xFF402825),
            blueText = Color(0xFFABD3DE), sky = Color(0xFF24343A),
            greenText = Color(0xFF9AD8AC), mint = Color(0xFF23382B)
        )
    } else {
        base.copy(
            canvas = Color(0xFFFAF9F6), paper = Color.White, ink = Color(0xFF202521),
            muted = Color(0xFF5C625C), line = Color(0xFFDEDFD9), brand = Color(0xFF252B26),
            onBrand = Color.White, onGold = Color(0xFF1E241F),
            amberText = Color(0xFF855517), amberSoft = Color(0xFFFFF0D9),
            coralText = Color(0xFFA03735), coralSoft = Color(0xFFFAE7E2),
            blueText = Color(0xFF365D69), sky = Color(0xFFE2EDEF),
            greenText = Color(0xFF246746), mint = Color(0xFFE2F0E4)
        )
    }
    val type = consumerTypography(LocalConfiguration.current.locales[0].language == "ar")
    CompositionLocalProvider(
        LocalSecureXColors provides colors,
        LocalContentColor provides colors.ink
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterial(),
            typography = type.copy(
                headlineLarge = type.headlineLarge.copy(
                    fontSize = 29.sp,
                    lineHeight = 1.36.em,
                    fontWeight = FontWeight.Bold
                ),
                headlineMedium = type.headlineSmall.copy(
                    fontSize = 25.sp,
                    lineHeight = 1.36.em,
                    fontWeight = FontWeight.Bold
                ),
                titleLarge = type.titleLarge.copy(
                    fontSize = 22.sp,
                    lineHeight = 1.36.em,
                    fontWeight = FontWeight.Bold
                ),
                titleMedium = type.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                titleSmall = type.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                labelLarge = type.labelLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                labelMedium = type.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold)
            ),
            content = content
        )
    }
}
