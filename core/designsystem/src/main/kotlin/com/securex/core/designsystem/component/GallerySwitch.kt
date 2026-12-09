package com.securex.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.gallerySubtle

private val gallerySwitchOnBorder = Color(0xFFB38D24)
private val gallerySwitchOnThumb = Color(0xFF262A23)

/** The labeled row owns the toggle. The thumb stays physically left/off and right/on. */
@Composable
fun SecureXGallerySwitch(checked: Boolean, enabled: Boolean) {
    val palette = SecureXTheme.colors
    val track = if (checked) palette.gold else palette.gallerySubtle
    val outline = if (checked) gallerySwitchOnBorder else palette.muted
    val thumb = if (checked) gallerySwitchOnThumb else palette.muted
    val fade = if (enabled) 0f else .45f
    Canvas(Modifier.size(width = 39.dp, height = 23.dp)) {
        val border = 1.dp.toPx()
        val radius = CornerRadius(size.height / 2f)
        drawRoundRect(lerp(track, palette.canvas, fade), cornerRadius = radius)
        drawRoundRect(
            lerp(outline, palette.canvas, fade),
            topLeft = Offset(border / 2, border / 2),
            size = Size(size.width - border, size.height - border),
            cornerRadius = CornerRadius((size.height - border) / 2),
            style = Stroke(border)
        )
        val inset = 11.5.dp.toPx()
        drawCircle(
            lerp(thumb, palette.canvas, fade),
            radius = 7.5.dp.toPx(),
            center = Offset(if (checked) size.width - inset else inset, center.y)
        )
    }
}
