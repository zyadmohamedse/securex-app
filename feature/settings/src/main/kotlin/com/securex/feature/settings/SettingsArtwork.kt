package com.securex.feature.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.securex.core.designsystem.theme.SecureXAppearanceSwatchColors
import com.securex.core.designsystem.theme.SecureXColors
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme

internal enum class SettingsScene { PANEL, PHONE, BOOK }

@Composable
internal fun SettingsFeature(
    title: String,
    caption: String,
    icon: Int,
    scene: SettingsScene = SettingsScene.PANEL
) {
    val colors = SecureXTheme.colors
    Column {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 126.dp).padding(vertical = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge.copy(lineHeight = 1.45.em),
                    color = colors.ink
                )
                Text(
                    caption,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 1.65.em),
                    color = colors.ink
                )
            }
            SettingsArt(icon, scene)
        }
        SettingsDivider()
    }
}

@Composable
private fun SettingsArt(icon: Int, scene: SettingsScene) {
    val colors = SecureXTheme.colors
    val book = if (scene == SettingsScene.BOOK) {
        remember {
            listOf(
                "M13 28q27-9 48 2 20-11 46-2v56q-29-7-46 1-22-9-48-1z",
                "M16 22q25-7 45 4 22-11 43-4v55q-23-6-43 4-21-9-45-4z",
                "M61 28v51m-35-43 24 2m-24 8 22 2m23-8 22-4m-22 14 18-4"
            ).map { PathParser().parsePathString(it).toPath() }
        }
    } else {
        emptyList()
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(Modifier.size(105.dp, 100.dp)) {
            Canvas(Modifier.matchParentSize()) {
                scale(size.width / 120f, pivot = Offset.Zero) {
                    drawCircle(colors.gold.copy(alpha = 0.30f), 45f, Offset(61f, 55f))
                    when (scene) {
                        SettingsScene.PANEL -> drawPanel(colors)
                        SettingsScene.PHONE -> drawPhone(colors)
                        SettingsScene.BOOK -> drawBook(colors, book)
                    }
                }
            }
            if (scene != SettingsScene.BOOK) {
                val phone = scene == SettingsScene.PHONE
                Icon(
                    painterResource(icon),
                    null,
                    Modifier.offset(
                        x = if (phone) 40.dp else 27.dp,
                        y = if (phone) 31.dp else 38.dp
                    )
                        .size(24.dp),
                    tint = colors.ink
                )
                Box(
                    Modifier.offset(
                        x = if (phone) 62.dp else 66.dp,
                        y = if (phone) 51.dp else 53.dp
                    )
                        .size(32.dp).background(colors.gold, SecureXShapes.small)
                        .border(2.dp, colors.onGold, SecureXShapes.small),
                    Alignment.Center
                ) {
                    Icon(painterResource(icon), null, Modifier.size(19.dp), tint = colors.onGold)
                }
            }
        }
    }
}

private fun DrawScope.drawPanel(colors: SecureXColors) {
    drawSheet(colors, Offset(19f, 22f), Size(80f, 62f), 7f)
    drawLine(colors.muted, Offset(20f, 36f), Offset(98f, 36f), 1.5f)
    listOf(28f, 35f, 42f).forEach { drawCircle(colors.muted, 1f, Offset(it, 29f)) }
}

private fun DrawScope.drawPhone(colors: SecureXColors) {
    drawSheet(colors, Offset(37f, 9f), Size(47f, 85f), 9f)
    drawLine(colors.muted, Offset(52f, 16f), Offset(68f, 16f), 1.5f, StrokeCap.Round)
    drawLine(colors.muted, Offset(57f, 86f), Offset(65f, 86f), 1.5f, StrokeCap.Round)
}

private fun DrawScope.drawSheet(colors: SecureXColors, at: Offset, extent: Size, radius: Float) {
    drawRoundRect(colors.paper, at, extent, CornerRadius(radius))
    drawRoundRect(colors.ink, at, extent, CornerRadius(radius), style = Stroke(2.5f))
}

private fun DrawScope.drawBook(colors: SecureXColors, paths: List<Path>) {
    val edge = Stroke(2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(paths[0], colors.gold)
    drawPath(paths[0], colors.onGold, style = edge)
    drawPath(paths[1], colors.paper)
    drawPath(paths[1], colors.ink, style = edge)
    drawPath(paths[2], colors.muted, style = Stroke(1.5f, cap = StrokeCap.Round))
}

@Composable
internal fun SettingsSwatches() {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
    ) {
        SettingsSwatch(SecureXAppearanceSwatchColors.light)
        SettingsSwatch(SecureXAppearanceSwatchColors.dark)
    }
}

@Composable
private fun SettingsSwatch(background: Color) {
    val colors = SecureXAppearanceSwatchColors
    Column(
        Modifier.size(76.dp, 107.dp).background(background, SecureXShapes.control)
            .border(2.dp, colors.border, SecureXShapes.control)
            .padding(9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
    ) {
        val shape = RoundedCornerShape(4.dp)
        Box(Modifier.fillMaxWidth().height(24.dp).background(colors.accent, shape))
        repeat(2) {
            Box(Modifier.fillMaxWidth(0.72f).height(6.dp).background(colors.detail, shape))
        }
    }
}
