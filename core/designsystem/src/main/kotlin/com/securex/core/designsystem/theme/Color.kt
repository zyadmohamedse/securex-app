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
 * Accessibility addition (not in the palette file): each status color has a `…Text` shade for
 * text and icons on its soft background, reaching WCAG 4.5:1. Fill values are for strokes and
 * progress. Every `on…` token is the text color to use ON that surface.
 */
@Immutable
data class SecureXColors(
    val isDark: Boolean,
    // Surfaces and text
    val canvas: Color,
    val paper: Color,
    val ink: Color,
    val muted: Color,
    val faint: Color,
    val line: Color,
    // Identity
    val deep: Color, // masthead
    val iconTile: Color, // black app-icon tile
    val onDeep: Color,
    val onDeepMuted: Color,
    val brand: Color, // primary buttons
    val onBrand: Color,
    val gold: Color,
    val onGold: Color,
    val goldText: Color, // gold-family text on canvas/paper
    val navActive: Color,
    val garnet: Color,
    val onGarnet: Color,
    val garnetSoft: Color,
    val garnetText: Color,
    // Status: fill + accessible text/icon shade + soft background
    val green: Color,
    val greenText: Color,
    val mint: Color,
    val amber: Color,
    val amberText: Color,
    val amberSoft: Color,
    val coral: Color,
    val coralText: Color,
    val coralSoft: Color,
    val blue: Color,
    val blueText: Color,
    val sky: Color,
)

/** Light palette: exactly the approved tokens, plus the accessible text shades. */
val LightSecureXColors = SecureXColors(
    isDark = false,
    canvas = Color(0xFFF5F4F1),
    paper = Color(0xFFFFFFFF),
    ink = Color(0xFF262A2E),
    muted = Color(0xFF646B70),
    faint = Color(0xFF676E73),
    line = Color(0xFFE0E4E2),
    deep = Color(0xFF17191C),
    iconTile = Color(0xFF080A0D),
    onDeep = Color(0xFFFFFFFF),
    onDeepMuted = Color(0xFFA0A6AB),
    brand = Color(0xFF2B3034),
    onBrand = Color(0xFFFFFFFF),
    gold = Color(0xFFFFC629),
    onGold = Color(0xFF262A2E),
    goldText = Color(0xFF94620A),
    navActive = Color(0xFF9B680A),
    garnet = Color(0xFFA83C58),
    onGarnet = Color(0xFFFFFFFF),
    garnetSoft = Color(0xFFF5E3E9),
    garnetText = Color(0xFFA83C58),
    green = Color(0xFF2D8D72),
    greenText = Color(0xFF23755E),
    mint = Color(0xFFE2F0E8),
    amber = Color(0xFFD69A29),
    amberText = Color(0xFF8A5E10),
    amberSoft = Color(0xFFFFF0D3),
    coral = Color(0xFFD97569),
    coralText = Color(0xFFA8463B),
    coralSoft = Color(0xFFFBE4DE),
    blue = Color(0xFF4C8290),
    blueText = Color(0xFF3A6672),
    sky = Color(0xFFDEECEE),
)

/**
 * Dark palette, derived from Black Gold (the brand kit defines none yet).
 * Same roles; surfaces become near-black, and the primary button becomes gold, as on the
 * brand kit's dark welcome screen. Every text pair was checked for WCAG 4.5:1.
 */
val DarkSecureXColors = SecureXColors(
    isDark = true,
    canvas = Color(0xFF111315),
    paper = Color(0xFF1B1E21),
    ink = Color(0xFFECEDEE),
    muted = Color(0xFFA3A9AE),
    faint = Color(0xFFA3A9AE),
    line = Color(0xFF2C3135),
    deep = Color(0xFF08090B),
    iconTile = Color(0xFF080A0D),
    onDeep = Color(0xFFFFFFFF),
    onDeepMuted = Color(0xFFA0A6AB),
    brand = Color(0xFFFFC629),
    onBrand = Color(0xFF17191C),
    gold = Color(0xFFFFC629),
    onGold = Color(0xFF17191C),
    goldText = Color(0xFFFFC629),
    navActive = Color(0xFFFFC629),
    garnet = Color(0xFFA83C58),
    onGarnet = Color(0xFFFFFFFF),
    garnetSoft = Color(0xFF3A1E28),
    garnetText = Color(0xFFEE9DB3),
    green = Color(0xFF3BAA8A),
    greenText = Color(0xFF6FCFAE),
    mint = Color(0xFF16302A),
    amber = Color(0xFFE0A93F),
    amberText = Color(0xFFF0C266),
    amberSoft = Color(0xFF3A2C12),
    coral = Color(0xFFE08A7F),
    coralText = Color(0xFFF2A096),
    coralSoft = Color(0xFF3D2421),
    blue = Color(0xFF5E9AA8),
    blueText = Color(0xFF91C6D2),
    sky = Color(0xFF182D33),
)
