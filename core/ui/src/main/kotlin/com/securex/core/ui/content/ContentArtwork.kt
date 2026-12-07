package com.securex.core.ui.content

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import com.securex.core.designsystem.theme.SecureXColors
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.contentSubtle

enum class ContentArt { LINK, QR, MESSAGE, APK }

/** Geometric artwork transcribed from the owner-approved gallery's two vector families. */
@Composable
fun ContentIllustration(art: ContentArt, modifier: Modifier) {
    val colors = SecureXTheme.colors
    Canvas(modifier) {
        val factor = minOf(size.width / 120f, size.height / 106f)
        translate((size.width - 120f * factor) / 2f, (size.height - 106f * factor) / 2f) {
            scale(factor, factor, pivot = Offset.Zero) { drawIllustration(art, colors) }
        }
    }
}

private fun DrawScope.drawIllustration(art: ContentArt, colors: SecureXColors) {
    val detail = colors.muted.copy(alpha = .68f)
    drawCircle(colors.gold.copy(alpha = .3f), 45f, Offset(61f, 55f))
    when (art) {
        ContentArt.LINK, ContentArt.QR -> {
            plate(19f, 22f, 80f, 62f, 7f, colors.paper, colors.ink)
            drawPath(browserDetails, detail, style = fineStroke)
            val primary = if (art == ContentArt.LINK) linkGlyph else qrGlyph
            val badge = if (art == ContentArt.LINK) searchGlyph else qrGlyph
            drawGlyph(primary, 31f, 43f, 28f, colors.ink)
            drawBadge(badge, 75f, 60f, colors)
        }

        ContentArt.MESSAGE -> {
            plate(34f, 36f, 63f, 41f, 10f, colors.gold, colors.onGold)
            drawPath(messageBubble, colors.paper)
            drawPath(messageBubble, colors.ink, style = outlineStroke)
            drawPath(messageDetails, detail, style = fineStroke)
            drawBadge(linkGlyph, 74f, 57f, colors)
        }

        ContentArt.APK -> {
            drawPath(apkSheet, colors.paper)
            drawPath(apkSheet, colors.ink, style = outlineStroke)
            drawPath(apkFold, colors.ink, style = outlineStroke)
            drawPath(apkLines, detail, style = fineStroke)
            drawBadge(boxGlyph, 66f, 61f, colors)
        }
    }
}

internal fun DrawScope.drawCheckArtwork(art: ContentArt, colors: SecureXColors, phase: Float) {
    drawCircle(colors.contentSubtle, 53f, Offset(70f, 70f))
    when (art) {
        ContentArt.LINK, ContentArt.QR -> {
            plate(22f, 34f, 96f, 67f, 9f, colors.paper, colors.ink)
            drawPath(checkBrowserDetails, colors.muted, style = fineStroke)
            rotate(-33f, Offset(71f, 75f)) {
                plate(40f, 65f, 36f, 20f, 10f, colors.gold, colors.onGold)
                plate(66f, 65f, 36f, 20f, 10f, colors.paper, colors.ink)
                drawLine(colors.ink, Offset(58f, 75f), Offset(85f, 75f), 4f, cap = StrokeCap.Round)
                val tracer = Offset(58f + 27f * phase, 75f)
                drawCircle(colors.ink, 5f, tracer)
                drawCircle(colors.gold, 2.8f, tracer)
            }
        }

        ContentArt.MESSAGE -> {
            drawPath(checkMessage, colors.paper)
            drawPath(checkMessage, colors.ink, style = outlineStroke)
            drawRoundRect(
                colors.gold.copy(alpha = .82f + phase * .18f),
                Offset(38f, 64f),
                Size(64f, 11f),
                CornerRadius(3f)
            )
            drawPath(checkMessageLines, colors.muted, style = fineStroke)
        }

        ContentArt.APK -> {
            drawLayer(apkLower, colors.paper, colors.ink)
            drawLayer(apkMiddle, colors.gold, colors.onGold)
            translate(top = -2.5f * phase) {
                drawLayer(apkUpper, colors.paper, colors.ink)
                drawPath(apkLayerInset, colors.muted, style = fineStroke)
                drawPath(apkLayerGold, colors.gold)
            }
            drawPath(apkReadLines, colors.muted, style = fineStroke)
        }
    }
}

private fun DrawScope.drawLayer(path: Path, fill: Color, ink: Color) {
    drawPath(path, fill)
    drawPath(path, ink, style = outlineStroke)
}

private fun DrawScope.plate(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    r: Float,
    fill: Color,
    ink: Color
) {
    drawRoundRect(fill, Offset(x, y), Size(w, h), CornerRadius(r))
    drawRoundRect(ink, Offset(x, y), Size(w, h), CornerRadius(r), style = outlineStroke)
}

private fun DrawScope.drawBadge(glyph: Path, x: Float, y: Float, colors: SecureXColors) {
    plate(x, y, 36f, 36f, 10f, colors.gold, colors.onGold)
    drawGlyph(glyph, x + 7f, y + 7f, 22f, colors.onGold)
}

private fun DrawScope.drawGlyph(glyph: Path, x: Float, y: Float, size: Float, ink: Color) {
    translate(x, y) {
        scale(size / 24f, size / 24f, pivot = Offset.Zero) {
            drawPath(
                glyph,
                ink,
                style = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()
private val outlineStroke = Stroke(2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val fineStroke = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val linkGlyph = path("m9 15 6-6M10 7l1-1a5 5 0 0 1 7 7l-2 2M8 9l-2 2a5 5 0 0 0 7 7l1-1")
private val qrGlyph = path("M3 3h7v7H3zM14 3h7v7h-7zM3 14h7v7H3zM14 14h3m4 0v3m-7 4h7m-4-4v4")
private val searchGlyph = path("M16 10a6 6 0 1 1-12 0 6 6 0 0 1 12 0zm-2 5 7 7")
private val boxGlyph = path("m12 2 9 5v10l-9 5-9-5V7zm0 10v10M3 7l9 5 9-5M7 5l9 5")
private val browserDetails = path("M20 36h78M28 29h1m6 0h1m6 0h1")
private val messageBubble = path("M16 23h64q6 0 6 7v26q0 7-7 7H47L30 75V63H20q-7 0-7-7V30q0-7 7-7z")
private val messageDetails = path("M24 36h48m-48 9h32")
private val apkSheet = path("M34 10h39l16 17v65H34z")
private val apkFold = path("M73 10v18h16")
private val apkLines = path("M43 43h33m-33 9h22")
private val checkBrowserDetails = path("M23 48h94M31 41h2m5 0h2m5 0h2")
private val checkMessage =
    path("M31 38h74a8 8 0 0 1 8 8v43a8 8 0 0 1-8 8H56l-18 13V97h-7a8 8 0 0 1-8-8V46a8 8 0 0 1 8-8z")
private val checkMessageLines = path("M38 54h49m-49 16h62m-62 15h41")
private val apkLower = path("m25 77 45-19 45 19-45 22z")
private val apkMiddle = path("m25 68 45-19 45 19-45 22z")
private val apkUpper = path("m25 56 45-19 45 19-45 22z")
private val apkLayerInset = path("m47 56 22-9 23 9-23 10z")
private val apkLayerGold = path("m57 56 12-5 12 5-12 5z")
private val apkReadLines = path("M37 93v7m7-4v8m7-5v8m7-5v6")
