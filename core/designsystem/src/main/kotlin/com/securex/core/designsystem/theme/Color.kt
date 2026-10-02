package com.securex.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * SecureX color tokens: the "Black Gold + Garnet" palette from
 * "new designs/assets/tokens/tokens.json".
 *
 * Roles (BRAND-KIT.md):
 * - gold:   identity and the current-priority surface (lead card, eyebrow labels). Never a status.
 * - garnet: feature actions and selected accents (e.g. the link-check card). Never a risk verdict.
 * - green / amber / coral / blue: security status, always shown together with text.
 *
 * Accessibility addition (not in the palette file): each status color has a darker `…Text`
 * shade for text and icons on its soft background. The palette values fail WCAG contrast
 * there (amber 2.2:1, coral 2.6:1); the shades keep the hue and reach at least 4.5:1.
 * Use the bright palette value for fills, strokes and progress, and the `…Text` shade for words and icons.
 */
@Immutable
data class SecureXColors(
    // Surfaces and text
    val canvas: Color = Color(0xFFF5F4F1),
    val paper: Color = Color(0xFFFFFFFF),
    val ink: Color = Color(0xFF262A2E),
    val muted: Color = Color(0xFF646B70),
    val faint: Color = Color(0xFF676E73),
    val line: Color = Color(0xFFE0E4E2),

    // Identity
    val deep: Color = Color(0xFF17191C), // masthead
    val brand: Color = Color(0xFF2B3034), // primary buttons
    val brandSoft: Color = Color(0xFF34383B),
    val iconBackground: Color = Color(0xFF080A0D),
    val gold: Color = Color(0xFFFFC629),
    val goldText: Color = Color(0xFF94620A), // "action_text": gold-family text on light surfaces
    val navActive: Color = Color(0xFF9B680A),
    val garnet: Color = Color(0xFFA83C58),
    val garnetSoft: Color = Color(0xFFF5E3E9),

    // Status (fill value + accessible text/icon shade + soft background)
    val green: Color = Color(0xFF2D8D72),
    val greenText: Color = Color(0xFF23755E),
    val mint: Color = Color(0xFFE2F0E8),
    val amber: Color = Color(0xFFD69A29),
    val amberText: Color = Color(0xFF8A5E10),
    val amberSoft: Color = Color(0xFFFFF0D3),
    val coral: Color = Color(0xFFD97569),
    val coralText: Color = Color(0xFFA8463B),
    val coralSoft: Color = Color(0xFFFBE4DE),
    val blue: Color = Color(0xFF4C8290),
    val blueText: Color = Color(0xFF3A6672),
    val sky: Color = Color(0xFFDEECEE),
    val lilac: Color = Color(0xFFEAE7EE),
    val violet: Color = Color(0xFF786D89),

    // Text on the dark masthead
    val onDeep: Color = Color(0xFFFFFFFF),
    val onDeepMuted: Color = Color(0xFFA0A6AB),
)
