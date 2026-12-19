package com.securex.feature.wifianalyzer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.TrafficInterval
import com.securex.core.domain.network.TrafficPeriod
import com.securex.core.domain.network.TrafficWindow
import com.securex.core.ui.R as UiR
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

internal val TrafficPeriod.label: Int
    get() = when (this) {
        TrafficPeriod.FIVE_MINUTES -> R.string.traffic_five_minutes
        TrafficPeriod.HOUR -> R.string.traffic_hours_one
        TrafficPeriod.TODAY -> R.string.traffic_today
    }

private val clock = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
private val secondClock = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT)

internal fun trafficClock(millis: Long): String =
    clock.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

internal fun trafficWindowLabel(window: TrafficWindow): String {
    val format = if (window.endMillis - window.startMillis < 60_000) secondClock else clock
    fun time(value: Long) =
        format.format(Instant.ofEpochMilli(value).atZone(ZoneId.systemDefault()))

    return "\u2066${time(window.startMillis)}–${time(window.endMillis)}\u2069"
}

@Composable
internal fun TrafficPeriodChart(
    intervals: List<TrafficInterval>,
    selected: Int?,
    onSelect: (Int) -> Unit
) {
    val c = SecureXTheme.colors
    val peak =
        intervals.mapNotNull { it.bytes }.maxOfOrNull { maxOf(it.received, it.sent) }?.toDouble()
            ?: return
    val rawStep = (peak / 4).coerceAtLeast(1.0)
    val magnitude = 10.0.pow(floor(log10(rawStep)))
    val step = ceil(rawStep / magnitude) * magnitude
    val (unit, divisor) = when {
        peak >= 1_000_000_000 -> "GB" to 1_000_000_000.0
        peak >= 1_000_000 -> "MB" to 1_000_000.0
        peak >= 1_000 -> "KB" to 1_000.0
        else -> "B" to 1.0
    }
    val fontScale = LocalDensity.current.fontScale
    val axisLabelBand = 20.dp * fontScale
    val axisWidth = 60.dp * fontScale
    val axisGap = 8.dp
    val axisStyle = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)
    val uploadTrace = c.ink.copy(alpha = if (c.isDark) 0.92f else 0.82f)
    val downloadTrace = if (c.isDark) c.gold else lerp(c.gold, c.amber, 0.22f)
    val download = stringResource(R.string.traffic_download_short)
    val upload = stringResource(R.string.gallery_upload)
    val times = intervals.map { it.window.startMillis } + intervals.last().window.endMillis
    val showSeconds = times.zipWithNext().any { (a, b) -> trafficClock(a) == trafficClock(b) }
    val labels = if (showSeconds) {
        times.map { secondClock.format(Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault())) }
    } else {
        times.map(::trafficClock)
    }
    val endMargin = (if (showSeconds) 24.dp else 16.dp) * fontScale
    if (intervals.any { it.bytes == null }) {
        Text(stringResource(R.string.access_partial), color = c.muted)
    }
    if (fontScale > 1.3f) {
        IntervalReadings(intervals, selected, onSelect, initiallyExpanded = true)
        return
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val plotWidth = maxWidth - axisWidth - axisGap - endMargin
            val plotHeight = maxOf(plotWidth * 0.285f, axisLabelBand * 4)
            Row(
                Modifier.fillMaxWidth().padding(end = endMargin),
                horizontalArrangement = Arrangement.spacedBy(axisGap)
            ) {
                Column(
                    Modifier.width(axisWidth).height(plotHeight + axisLabelBand),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    for (i in 4 downTo 0) {
                        val amount = step * i / divisor
                        val tick = if (amount % 1.0 == 0.0) {
                            amount.toLong().toString()
                        } else {
                            String.format(Locale.ROOT, "%.2f", amount).trimEnd('0').trimEnd('.')
                        }
                        Box(
                            Modifier.fillMaxWidth().height(axisLabelBand),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text("$tick $unit", style = axisStyle, color = c.muted, maxLines = 1)
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    Box(
                        Modifier.fillMaxWidth().padding(top = axisLabelBand / 2).height(plotHeight)
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            val plotEnd = size.width
                            val intervalWidth = plotEnd / intervals.size
                            for (i in 0..4) {
                                val y = size.height * i / 4
                                drawLine(
                                    c.line.copy(alpha = if (i == 4) 1f else .68f),
                                    Offset(0f, y),
                                    Offset(size.width, y),
                                    1.dp.toPx()
                                )
                            }
                            drawLine(c.line, Offset.Zero, Offset(0f, size.height), 1.dp.toPx())
                            if (selected != null) {
                                val center = (selected + .5f) * intervalWidth
                                drawRect(
                                    c.gold.copy(alpha = .10f),
                                    topLeft = Offset(selected * intervalWidth, 0f),
                                    size = Size(intervalWidth, size.height)
                                )
                                drawLine(
                                    c.goldText.copy(alpha = .56f),
                                    Offset(center, 0f),
                                    Offset(center, size.height)
                                )
                            }
                            for ((isDownload, color) in listOf(
                                true to downloadTrace,
                                false to uploadTrace
                            )) {
                                val points = intervals.mapIndexed { index, interval ->
                                    interval.bytes?.let { bytes ->
                                        val value = if (isDownload) bytes.received else bytes.sent
                                        Offset(
                                            (index + .5f) * intervalWidth,
                                            (
                                                size.height *
                                                    (1 - value / (step * 4))
                                                ).toFloat()
                                        )
                                    }
                                }
                                // The first and last totals cover their full windows, including the chart edges.
                                val trace = buildList {
                                    add(points.first()?.copy(x = 0f))
                                    addAll(points)
                                    add(points.last()?.copy(x = plotEnd))
                                }
                                drawMeasuredTrace(
                                    trace,
                                    color,
                                    selected = selected?.plus(1),
                                    pointBackground = c.paper,
                                    strokeWidth = 2.7.dp,
                                    smooth = true
                                )
                            }
                        }
                        Row(Modifier.fillMaxSize().selectableGroup()) {
                            intervals.forEachIndexed { index, interval ->
                                val window = trafficWindowLabel(interval.window)
                                val label = interval.bytes?.let {
                                    stringResource(
                                        R.string.traffic_interval_desc,
                                        window,
                                        trafficBytesLabel(it.received),
                                        trafficBytesLabel(it.sent)
                                    )
                                } ?: stringResource(R.string.traffic_interval_missing, window)
                                Box(
                                    Modifier.weight(1f).fillMaxHeight()
                                        .selectable(selected == index, role = Role.Tab, onClick = {
                                            onSelect(index)
                                        })
                                        .semantics { contentDescription = label }
                                )
                            }
                        }
                    }
                    ChartTimeline(labels, showSeconds, centerOnEdges = true)
                }
            }
        }
    }
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
    ) {
        for ((label, color) in listOf(download to downloadTrace, upload to uploadTrace)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(Modifier.size(10.dp).background(color, CircleShape))
                Text(label, style = MaterialTheme.typography.labelMedium, color = c.ink)
            }
        }
    }
    IntervalReadings(intervals, selected, onSelect)
}

@Composable
private fun IntervalReadings(
    intervals: List<TrafficInterval>,
    selected: Int?,
    onSelect: (Int) -> Unit,
    initiallyExpanded: Boolean = false
) {
    val c = SecureXTheme.colors
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    SecureXDisclosure(
        title = stringResource(R.string.activity_history),
        icon = Art.drawable.sx_solar_history,
        compact = true,
        expanded = expanded,
        onToggle = { expanded = !expanded },
        stateLabel = stringResource(
            if (expanded) UiR.string.redesign_expanded else UiR.string.redesign_collapsed
        )
    ) {
        Text(stringResource(R.string.activity_history_scope), color = c.muted)
        Column(Modifier.fillMaxWidth().selectableGroup()) {
            intervals.forEachIndexed { index, interval ->
                val window = trafficWindowLabel(interval.window)
                val label = interval.bytes?.let {
                    stringResource(
                        R.string.traffic_interval_desc,
                        window,
                        "\u2066${trafficBytesLabel(it.received)}\u2069",
                        "\u2066${trafficBytesLabel(it.sent)}\u2069"
                    )
                } ?: stringResource(R.string.traffic_interval_missing, window)
                Text(
                    label,
                    Modifier.fillMaxWidth().selectable(
                        selected == index,
                        role = Role.Tab,
                        onClick = { onSelect(index) }
                    ).heightIn(min = 48.dp).padding(vertical = 10.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected == index) c.goldText else c.ink
                )
            }
        }
    }
}

/** Keep time labels attached to their interval boundaries, even when only some labels fit. */
@Composable
internal fun ChartTimeline(
    labels: List<String>,
    showSeconds: Boolean = false,
    centerOnEdges: Boolean = false
) {
    val colors = SecureXTheme.colors
    val fontScale = LocalDensity.current.fontScale
    val style = MaterialTheme.typography.labelSmall
    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = if (centerOnEdges) 8.dp else 6.dp)) {
        val labelWidth = (if (showSeconds) 57.dp else 39.dp) * fontScale
        val stride = (labels.lastIndex / (maxWidth / labelWidth).coerceAtLeast(1f)).let {
            ceil(it).toInt()
        }.coerceAtLeast(1)
        val indices =
            labels.indices.filter { it % stride == 0 && it <= labels.lastIndex - stride } +
                labels.lastIndex
        Layout(
            content = {
                indices.forEach { index ->
                    Text(
                        labels[index],
                        style = if (centerOnEdges) style.copy(fontSize = 11.sp) else style,
                        color = colors.muted,
                        maxLines = 1
                    )
                }
            }
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val children = measurables.map {
                it.measure(
                    constraints.copy(
                        minWidth = 0,
                        maxWidth =
                            width / 2
                    )
                )
            }
            layout(width, children.maxOf { it.height }) {
                children.forEachIndexed { i, item ->
                    val x = (width * indices[i].toFloat() / labels.lastIndex).roundToInt()
                    val left = x - item.width / 2
                    item.place(if (centerOnEdges) left else left.coerceIn(0, width - item.width), 0)
                }
            }
        }
    }
}
