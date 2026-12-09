package com.securex.feature.securityscore

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.galleryGoldLine

private val scanScopes = listOf(
    SecureXIcons.DevicePhone to R.string.gallery_device_settings,
    SecureXIcons.Wifi to R.string.gallery_device_connection,
    SecureXIcons.Apps to R.string.gallery_device_apps
)

@Composable
internal fun DeviceScanEntryArtwork() {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stack = maxWidth < 284.dp || LocalDensity.current.fontScale > 1.3f
        if (stack) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                ScanEntryPhone(connect = false)
                ScanEntryScope(Modifier.fillMaxWidth(), connected = false)
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                ScanEntryScope(Modifier.weight(1f), connected = true)
                ScanEntryConnector()
                ScanEntryPhone(connect = true)
            }
        }
    }
}

@Composable
private fun ScanEntryScope(modifier: Modifier, connected: Boolean) {
    val colors = SecureXTheme.colors
    Column(modifier) {
        for ((icon, title) in scanScopes) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 33.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!connected) {
                    Icon(
                        painterResource(icon),
                        null,
                        Modifier.size(17.dp),
                        tint = colors.ink
                    )
                }
                Text(
                    stringResource(title),
                    Modifier.weight(1f),
                    color = colors.ink,
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = if (connected) TextAlign.End else TextAlign.Start
                )
                if (connected) {
                    Icon(
                        painterResource(icon),
                        null,
                        Modifier.size(17.dp),
                        tint = colors.ink
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanEntryPhone(connect: Boolean) {
    val colors = SecureXTheme.colors
    val glyph = painterResource(SecureXIcons.SettingsGear)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(Modifier.size(117.dp, 98.dp)) {
        val factor = size.width / 180f
        scale(factor, factor, pivot = Offset.Zero) {
            drawHandset(colors, glyph, sweep = 0f)
            if (connect) {
                val end = if (rtl) 180f else 0f
                val start = if (rtl) 132f else 38f
                drawLine(colors.galleryGoldLine, Offset(start, 75f), Offset(end, 75f), 2f)
            }
        }
    }
}

@Composable
private fun ScanEntryConnector() {
    val line = SecureXTheme.colors.galleryGoldLine
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(Modifier.size(34.dp, 88.dp)) {
        val path = Path().apply {
            moveTo(0f, 45f)
            lineTo(17f, 45f)
            quadraticTo(25f, 45f, 25f, 37f)
            lineTo(25f, 17f)
            quadraticTo(25f, 9f, 34f, 9f)
            lineTo(54f, 9f)
            moveTo(17f, 45f)
            lineTo(54f, 45f)
            moveTo(17f, 45f)
            quadraticTo(25f, 45f, 25f, 53f)
            lineTo(25f, 73f)
            quadraticTo(25f, 81f, 34f, 81f)
            lineTo(54f, 81f)
        }
        scale(if (rtl) 1f else -1f, 1f, pivot = center) {
            scale(size.width / 54f, size.height / 90f, pivot = Offset.Zero) {
                drawPath(path, line, style = Stroke(2f))
            }
        }
    }
}
