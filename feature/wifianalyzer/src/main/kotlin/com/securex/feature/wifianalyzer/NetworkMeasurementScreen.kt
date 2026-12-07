package com.securex.feature.wifianalyzer

import android.content.ClipData
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.network.DownloadSample
import com.securex.core.ui.R as UiR
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
internal fun NetworkMeasurementScreen(speed: Boolean, back: () -> Unit) {
    val model: DiagnosticsViewModel = hiltViewModel()
    val ui by model.state.collectAsStateWithLifecycle()
    val link = rememberNetworkLinkDetails(includeAddresses = !speed).value
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { model.clear() }
    DisposableEffect(model) { onDispose { model.clear() } }
    NetworkMeasurementContent(speed, ui, link, model.host, back, { model.run(speed) }, model::clear)
}

@Composable
internal fun NetworkMeasurementContent(
    speed: Boolean,
    ui: DiagnosticsUi,
    link: NetworkLinkDetails,
    host: String?,
    back: () -> Unit,
    onRun: () -> Unit,
    onCancel: () -> Unit
) {
    val c = SecureXTheme.colors
    val title = stringResource(if (speed) R.string.gallery_speed else R.string.gallery_ip)
    val action = stringResource(
        when {
            speed && ui.speed != null -> R.string.measure_repeat
            speed -> R.string.measure_start
            else -> R.string.measure_refresh
        }
    )
    var consent by remember { mutableStateOf(false) }
    var details by rememberSaveable(speed) { mutableStateOf(false) }
    val hasResult = ui.speed != null || ui.egress != null
    val hasLinkRate = link.wifiReceiveMbps != null || link.wifiTransmitMbps != null
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { consent = false }

    SecureXPage(title, onBack = back, itemSpacing = 10.dp, footer = {
        if (host != null) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                if (ui.busy) {
                    NetworkCancelButton(stringResource(R.string.resolver_cancel), onCancel)
                } else {
                    SecureXPrimaryButton(action, {
                        consent = true
                    }, containerColor = c.gold, contentColor = c.onGold)
                }
            }
        }
    }) {
        if (host != null && !ui.busy) MeasurementResult(speed, ui, link)
        when {
            ui.busy -> SecureXWorkIndicator(stringResource(R.string.measure_running))

            ui.failed -> SecureXNote(SecureXIcons.Info, stringResource(R.string.measure_failed))

            host == null -> SecureXNote(
                SecureXIcons.Info,
                stringResource(
                    if (speed) {
                        R.string.measure_speed_no_server
                    } else {
                        R.string.measure_egress_no_server
                    }
                )
            )

            ui.speed != null -> {
                val complete =
                    ui.speed.downloadMbps != null && ui.speed.uploadMbps != null &&
                        ui.speed.latencyMillis != null
                DiagnosticBanner(
                    stringResource(
                        if (complete) R.string.measure_speed_finished else R.string.measure_partial
                    ),
                    complete
                )
            }

            ui.egress != null -> DiagnosticBanner(stringResource(R.string.measure_egress_scope))
        }
        if (hasResult) {
            SecureXDisclosure(
                title = stringResource(R.string.traffic_connection_details),
                expanded = details,
                onToggle = {
                    details = !details
                },
                compact = true,
                insetSurface = true,
                stateLabel = stringResource(
                    if (details) {
                        UiR.string.redesign_expanded
                    } else {
                        UiR.string.redesign_collapsed
                    }
                )
            ) {
                if (speed) {
                    Text(stringResource(R.string.measure_speed_scope), color = c.muted)
                    if (hasLinkRate) WifiLinkRates(link)
                } else {
                    LocalAddresses(link.localAddresses)
                }
            }
        } else if (!ui.busy && (!speed || hasLinkRate)) {
            SecureXCard(contentPadding = 12.dp, itemSpacing = 7.dp) {
                if (speed) WifiLinkRates(link) else LocalAddresses(link.localAddresses)
            }
        }
    }
    if (consent && host != null) {
        AlertDialog(
            onDismissRequest = { consent = false },
            title = { Text(title) },
            text = {
                Text(
                    stringResource(
                        if (speed) R.string.measure_speed_consent else R.string.measure_ip_consent,
                        "\u2066$host\u2069"
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    consent = false
                    onRun()
                }) { Text(action) }
            },
            dismissButton = {
                TextButton(onClick = {
                    consent = false
                }) { Text(stringResource(R.string.resolver_cancel)) }
            }
        )
    }
}

@Composable
internal fun MeasurementResult(speed: Boolean, ui: DiagnosticsUi, link: NetworkLinkDetails) {
    val c = SecureXTheme.colors
    val unavailable = stringResource(R.string.gallery_unavailable)
    SecureXCard(contentPadding = 14.dp, itemSpacing = 8.dp) {
        if (speed) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(painterResource(SecureXIcons.Wifi), null, tint = c.ink)
                Text(link.name ?: stringResource(R.string.network_link_unavailable), color = c.ink)
            }
            val reading = ui.speed
            Column(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    stringResource(R.string.gallery_download),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.ink
                )
                Text(
                    reading?.downloadMbps?.let(::trafficRateLabel) ?: unavailable,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 34.sp),
                    textAlign = TextAlign.Center,
                    color = c.ink
                )
            }
            if (reading != null) DownloadTrace(reading.downloadSamples)
            NetworkMetricPair(
                R.string.gallery_upload,
                reading?.uploadMbps?.let(::trafficRateLabel) ?: unavailable,
                R.string.gallery_latency,
                reading?.latencyMillis?.let {
                    stringResource(R.string.measure_ms, it.toString())
                }
                    ?: unavailable
            )
        } else {
            val result = ui.egress
            Column(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(painterResource(SecureXIcons.Globe), null, Modifier.size(56.dp), tint = c.ink)
                Text(
                    stringResource(R.string.gallery_ip_value),
                    style = MaterialTheme.typography.titleMedium
                )
                AddressMetric(result?.address, copyLabel = R.string.measure_copy, headline = true)
            }
            val locale = LocalConfiguration.current.locales[0]
            val countryCode = result?.countryCode
            val region = countryCode?.let {
                Locale.Builder().setRegion(it).build().getDisplayCountry(locale)
            }
            val organization = result?.organization ?: result?.asn?.let { "AS$it" }
            SecureXListGroup {
                MeasurementFact(R.string.gallery_location, region ?: unavailable)
                SecureXListDivider()
                MeasurementFact(R.string.gallery_provider, organization ?: unavailable)
            }
            if (region != null && countryCode != null) CountryOutline(countryCode, region)
        }
    }
}

@Composable
private fun LocalAddresses(addresses: List<String>) {
    val c = SecureXTheme.colors
    Text(
        stringResource(R.string.measure_local_addresses),
        style = MaterialTheme.typography.titleMedium,
        color = c.ink
    )
    if (addresses.isEmpty()) Text(stringResource(R.string.gallery_unavailable), color = c.muted)
    addresses.forEach { address -> AddressMetric(address, copyLabel = R.string.measure_copy_local) }
    Text(
        stringResource(R.string.measure_local_scope),
        style = MaterialTheme.typography.bodySmall,
        color = c.muted
    )
}

@Composable
private fun WifiLinkRates(link: NetworkLinkDetails) {
    val unavailable = stringResource(R.string.gallery_unavailable)
    Text(stringResource(R.string.measure_wifi_link), style = MaterialTheme.typography.titleMedium)
    NetworkMetricPair(
        R.string.traffic_download_short,
        link.wifiReceiveMbps?.let { trafficRateLabel(it.toDouble()) } ?: unavailable,
        R.string.gallery_upload,
        link.wifiTransmitMbps?.let { trafficRateLabel(it.toDouble()) } ?: unavailable
    )
    Text(
        stringResource(R.string.measure_wifi_link_scope),
        style = MaterialTheme.typography.bodySmall,
        color = SecureXTheme.colors.muted
    )
}

@Composable
private fun MeasurementFact(label: Int, value: String) {
    val c = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            painterResource(
                if (label ==
                    R.string.gallery_location
                ) {
                    SecureXIcons.Location
                } else {
                    R.drawable.network_ic_activity
                }
            ),
            null,
            Modifier.size(20.dp),
            tint = c.ink
        )
        Text(
            stringResource(label),
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = c.muted
        )
        Text(
            value,
            Modifier.weight(1f),
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.titleSmall,
            color = c.ink
        )
    }
}

@Composable
private fun AddressMetric(address: String?, copyLabel: Int, headline: Boolean = false) {
    val c = SecureXTheme.colors
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val label = stringResource(copyLabel)
    val addressStyle = if (headline) {
        MaterialTheme.typography.headlineSmall
    } else {
        MaterialTheme.typography.titleSmall
    }
    Row(
        Modifier.fillMaxWidth().heightIn(
            min = 48.dp
        ).background(c.canvas, SecureXShapes.control).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            address?.let { "\u2066$it\u2069" } ?: stringResource(R.string.gallery_unavailable),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            color = c.ink,
            style = addressStyle.copy(
                fontFamily = FontFamily.Monospace
            )
        )
        if (address != null) {
            IconButton(onClick = {
                scope.launch {
                    clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(label, address)))
                }
            }) {
                Box(Modifier.background(c.paper, SecureXShapes.control).padding(8.dp)) {
                    Icon(
                        painterResource(R.drawable.network_ic_copy),
                        label,
                        Modifier.size(20.dp),
                        tint = c.ink
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadTrace(samples: List<DownloadSample>) {
    val elapsed = samples.lastOrNull()?.elapsedNanos?.takeIf { it > 0 } ?: return
    val c = SecureXTheme.colors
    val peak = samples.maxOf { it.mbps }
    val fontScale = LocalDensity.current.fontScale
    val levels = if (fontScale > 1.3f) 4 else 5
    val step = kotlin.math.ceil(peak.coerceAtLeast(1.0) / levels)
    val ceiling = step * levels
    val tickBand = 16.dp * fontScale
    val plotHeight = maxOf(132.dp, tickBand * levels)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val divisions = if (maxWidth < 290.dp || fontScale > 1.3f) 2 else 5
            Column {
                Text(
                    stringResource(R.string.measure_chart_mbps),
                    style = MaterialTheme.typography.labelSmall,
                    color = c.muted
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(
                        Modifier.height(plotHeight + tickBand),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (i in levels downTo 0) {
                            Box(
                                Modifier.height(tickBand),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    (step * i).toLong().toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.muted
                                )
                            }
                        }
                    }
                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Canvas(
                            Modifier.padding(top = tickBand / 2).fillMaxWidth().height(plotHeight)
                        ) {
                            for (i in 0..levels) {
                                val y = size.height * i / levels
                                drawLine(c.line, Offset(0f, y), Offset(size.width, y))
                            }
                            val points = samples.map { sample ->
                                Offset(
                                    (size.width * sample.elapsedNanos.toDouble() / elapsed)
                                        .toFloat(),
                                    (size.height * (1 - sample.mbps / ceiling)).toFloat()
                                )
                            }
                            drawMeasuredTrace(points, c.goldText, fillColor = c.gold)
                        }
                        val labels = List(divisions + 1) { i ->
                            val seconds = elapsed / 1_000_000_000.0 * i / divisions
                            String.format(Locale.ROOT, "%.2f", seconds).trimEnd('0').trimEnd('.')
                        }
                        ChartTimeline(labels)
                        Text(
                            stringResource(R.string.measure_chart_elapsed),
                            style = MaterialTheme.typography.labelSmall,
                            color = c.muted
                        )
                    }
                }
            }
        }
    }
}
