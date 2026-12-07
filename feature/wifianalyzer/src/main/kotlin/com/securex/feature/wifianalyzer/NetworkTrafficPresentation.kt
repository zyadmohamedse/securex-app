package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.TrafficBytes
import com.securex.core.domain.network.TrafficRate
import java.util.Locale

internal fun trafficRateLabel(rate: Double): String =
    "\u2066" + String.format(Locale.ROOT, "%.2f Mbps", rate) + "\u2069"

internal fun trafficBytesLabel(bytes: Long): String = when {
    bytes >= 1_000_000_000 -> byteUnits(bytes, 1_000_000_000, "GB")
    bytes >= 1_000_000 -> byteUnits(bytes, 1_000_000, "MB")
    bytes >= 1_000 -> byteUnits(bytes, 1_000, "KB")
    else -> "$bytes B"
}

private fun byteUnits(bytes: Long, unit: Long, label: String): String = if (bytes % unit == 0L) {
    "${bytes / unit} $label"
} else {
    String.format(Locale.ROOT, "%.1f %s", bytes.toDouble() / unit, label)
}

@Composable
internal fun TrafficByteTiles(bytes: TrafficBytes?) {
    val unavailable = stringResource(R.string.gallery_unavailable)
    TrafficTiles(
        bytes?.let { trafficBytesLabel(it.received) } ?: unavailable,
        bytes?.let { trafficBytesLabel(it.sent) } ?: unavailable
    )
}

@Composable
internal fun TrafficTiles(download: String, upload: String) = NetworkMetricPair(
    R.string.traffic_download_short,
    download,
    R.string.gallery_upload,
    upload
)

@Composable
internal fun NetworkMetricPair(
    firstLabel: Int,
    firstValue: String,
    secondLabel: Int,
    secondValue: String
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stacked = maxWidth < 234.dp || LocalDensity.current.fontScale > 1.3f
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TrafficTile(firstLabel, firstValue, Modifier.fillMaxWidth())
                TrafficTile(secondLabel, secondValue, Modifier.fillMaxWidth())
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TrafficTile(firstLabel, firstValue, Modifier.weight(1f))
                TrafficTile(secondLabel, secondValue, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TrafficTile(label: Int, value: String, modifier: Modifier) {
    val c = SecureXTheme.colors
    Column(
        modifier.background(
            c.line.copy(alpha = .40f),
            SecureXShapes.control
        ).padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val caption = stringResource(label)
        val directionalCaption = when (label) {
            R.string.traffic_download_short -> stringResource(R.string.traffic_down_value, caption)
            R.string.gallery_upload -> stringResource(R.string.traffic_up_value, caption)
            else -> caption
        }
        Text(
            directionalCaption,
            style = MaterialTheme.typography.labelLarge,
            color = c.ink,
            textAlign = TextAlign.Center
        )
        Text(
            value,
            style = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Content),
            color = c.ink,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun TrafficRateLine(rate: TrafficRate) {
    val c = SecureXTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for ((isDownload, value) in listOf(true to rate.downloadMbps, false to rate.uploadMbps)) {
            if (!isDownload) Box(Modifier.size(width = 1.dp, height = 12.dp).background(c.line))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(R.drawable.network_ic_direction),
                    stringResource(
                        if (isDownload) R.string.traffic_download_short else R.string.gallery_upload
                    ),
                    Modifier.size(14.dp).rotate(if (isDownload) 180f else 0f),
                    tint = if (isDownload) c.amberText else c.greenText
                )
                Text(
                    trafficRateLabel(value),
                    color = c.ink,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                )
            }
        }
    }
}
