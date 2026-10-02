package com.securex.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * SecureX color tokens, copied from "new designs/assets/tokens/tokens.json".
 *
 * Status meaning is carried by green / amber / coral / blue *with text and icons*, never by
 * color alone. Lime is reserved for brand highlights, not for status (BRAND-KIT.md).
 */
@Immutable
data class SecureXColors(
    val canvas: Color = Color(0xFFF5F7F3),
    val paper: Color = Color(0xFFFFFFFF),
    val ink: Color = Color(0xFF112F36),
    val deep: Color = Color(0xFF0F3038),
    val brand: Color = Color(0xFF145A47),
    val brandSoft: Color = Color(0xFF205B54),
    val lime: Color = Color(0xFFD4FA67),
    val mint: Color = Color(0xFFD9F4E8),
    val green: Color = Color(0xFF1EA580),
    val cobalt: Color = Color(0xFF4166DD),
    val cobaltSoft: Color = Color(0xFFE5EBFF),
    val amber: Color = Color(0xFFF3B64E),
    val amberSoft: Color = Color(0xFFFFF0D0),
    val coral: Color = Color(0xFFF47762),
    val coralSoft: Color = Color(0xFFFFE4DC),
    val lilac: Color = Color(0xFFE9E4FA),
    val violet: Color = Color(0xFF7564BD),
    val sky: Color = Color(0xFFDCF1F7),
    val blue: Color = Color(0xFF388EAE),
    val muted: Color = Color(0xFF6C8388),
    val faint: Color = Color(0xFF91A6A8),
    val line: Color = Color(0xFFE0E8E5),
    /** Text on the dark masthead. */
    val onDeep: Color = Color(0xFFFFFFFF),
    val onDeepMuted: Color = Color(0xFFA9C0C1),
)
