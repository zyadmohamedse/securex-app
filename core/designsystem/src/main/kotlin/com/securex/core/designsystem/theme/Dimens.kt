package com.securex.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Spacing scale from tokens.json: 4, 8, 12, 16, 22, 28, 36, 48 dp. */
object SecureXSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val page = 22.dp // horizontal page margin
    val lg = 28.dp
    val xl = 36.dp
    val xxl = 48.dp
}

/** Corner radii from tokens.json. */
object SecureXShapes {
    val small = RoundedCornerShape(8.dp)
    val control = RoundedCornerShape(11.dp)
    val card = RoundedCornerShape(17.dp)
    val hero = RoundedCornerShape(24.dp)
    val pill = RoundedCornerShape(99.dp)
}

/** Minimum touch target (accessibility). */
val MinTouchTarget = 48.dp
