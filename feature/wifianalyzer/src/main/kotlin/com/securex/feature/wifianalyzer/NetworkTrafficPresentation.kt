package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.domain.network.TrafficBytes
import com.securex.core.domain.network.TrafficRate
import java.math.BigDecimal
import java.math.RoundingMode

internal fun trafficRateLabel(rate: Double): String =
    "\u2066${metricNumber(BigDecimal.valueOf(rate))} Mbps\u2069"

internal fun trafficBytesLabel(bytes: Long): String = byteLabel(BigDecimal.valueOf(bytes))

internal fun liveTrafficRateLabel(megabitsPerSecond: Double): String {
    val bytes = BigDecimal.valueOf(megabitsPerSecond).multiply(BigDecimal.valueOf(125_000))
    return "${byteLabel(bytes)}/s"
}

private val byteUnits = listOf("B", "KB", "MB", "GB", "TB", "PB", "EB")
private val unitBoundary = BigDecimal("999.5")

private fun byteLabel(bytes: BigDecimal): String {
    var value = bytes
    var unit = 0
    // Carry a rounded 1000 into the next decimal unit, including at the KB/MB boundary.
    while (value >= unitBoundary && unit < byteUnits.lastIndex) {
        value = value.movePointLeft(3)
        unit++
    }
    return "${metricNumber(value, wholeBytes = unit == 0)} ${byteUnits[unit]}"
}

private fun metricNumber(value: BigDecimal, wholeBytes: Boolean = false): String {
    if (value.signum() > 0 && value < BigDecimal("0.01")) return "<0.01"
    val places = when {
        value < BigDecimal.ONE -> 2
        wholeBytes || value >= BigDecimal.TEN -> 0
        else -> 1
    }
    return value.setScale(places, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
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
internal fun TrafficTiles(
    download: String,
    upload: String,
    downloadSupporting: String? = null,
    uploadSupporting: String? = null
) = NetworkMetricPair(
    R.string.traffic_download_short,
    download,
    R.string.gallery_upload,
    upload,
    downloadSupporting,
    uploadSupporting
)

@Composable
internal fun NetworkMetricPair(
    firstLabel: Int,
    firstValue: String,
    secondLabel: Int,
    secondValue: String,
    firstSupporting: String? = null,
    secondSupporting: String? = null
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stacked = maxWidth < 234.dp || LocalDensity.current.fontScale > 1.3f
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TrafficTile(firstLabel, firstValue, Modifier.fillMaxWidth(), firstSupporting)
                TrafficTile(secondLabel, secondValue, Modifier.fillMaxWidth(), secondSupporting)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TrafficTile(firstLabel, firstValue, Modifier.weight(1f), firstSupporting)
                TrafficTile(secondLabel, secondValue, Modifier.weight(1f), secondSupporting)
            }
        }
    }
}

@Composable
private fun TrafficTile(label: Int, value: String, modifier: Modifier, supporting: String?) {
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
        if (supporting != null) {
            Text(
                supporting,
                style = MaterialTheme.typography.bodySmall,
                color = c.muted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
internal fun TrafficRateLine(rate: TrafficRate) {
    val c = SecureXTheme.colors
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        for ((isDownload, value) in listOf(true to rate.downloadMbps, false to rate.uploadMbps)) {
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
                    liveTrafficRateLabel(value),
                    color = c.ink,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textDirection = TextDirection.Ltr
                    )
                )
            }
        }
    }
}

@Composable
internal fun LiveTrafficCard(rate: TrafficRate?, unavailable: Boolean) {
    val scope = when {
        rate == null && unavailable -> R.string.traffic_empty_rates
        rate == null -> R.string.traffic_live_wait
        rate.defaultInterfaceOnly -> R.string.traffic_live_connection_scope
        else -> R.string.traffic_live_scope
    }
    SecureXDevicePanel(
        title = stringResource(R.string.traffic_live_title),
        description = stringResource(scope),
        artwork = Art.drawable.sx_art_phone
    ) {
        if (rate != null) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth < 252.dp || LocalDensity.current.fontScale > 1.3f) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiveReading(rate, download = true, modifier = Modifier.fillMaxWidth())
                        LiveReading(rate, download = false, modifier = Modifier.fillMaxWidth())
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LiveReading(rate, download = true, modifier = Modifier.weight(1f))
                        LiveReading(rate, download = false, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveReading(rate: TrafficRate, download: Boolean, modifier: Modifier) {
    val accent = if (download) illustrationColors.glyph else illustrationColors.highlight
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.network_ic_direction),
                null,
                Modifier.size(18.dp).rotate(if (download) 180f else 0f),
                tint = accent
            )
            Text(
                stringResource(
                    if (download) R.string.traffic_download_short else R.string.gallery_upload
                ),
                color = illustrationColors.supporting,
                style = MaterialTheme.typography.labelLarge
            )
        }
        Text(
            liveTrafficRateLabel(if (download) rate.downloadMbps else rate.uploadMbps),
            color = accent,
            style = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Ltr)
        )
        rate.sampledBytes?.let {
            val amount = trafficBytesLabel(if (download) it.received else it.sent)
            Text(
                stringResource(R.string.traffic_sample_bytes, "\u2066$amount\u2069"),
                style = MaterialTheme.typography.bodySmall,
                color = illustrationColors.metadata
            )
        }
    }
}
