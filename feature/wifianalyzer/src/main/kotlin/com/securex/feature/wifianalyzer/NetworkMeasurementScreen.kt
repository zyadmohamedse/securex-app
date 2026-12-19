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
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.domain.network.DownloadSample
import com.securex.core.ui.R as UiR
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
internal fun NetworkMeasurementScreen(speed: Boolean, back: () -> Unit) {
    val model: DiagnosticsViewModel = hiltViewModel()
    val ui by model.state.collectAsStateWithLifecycle()
    val link = rememberNetworkLinkDetails(
        includeAddresses = !speed,
        onConnectionChanged = model::clear
    ).value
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
    val title = stringResource(
        when {
            host == null && speed -> R.string.measure_wifi_link
            host == null -> R.string.measure_local_addresses
            speed -> R.string.gallery_speed
            else -> R.string.gallery_ip
        }
    )
    val action = stringResource(
        when {
            speed && ui.speed != null -> R.string.measure_repeat
            speed -> R.string.measure_start
            else -> R.string.measure_refresh
        }
    )
    var consent by remember { mutableStateOf(false) }
    var details by rememberSaveable(speed) { mutableStateOf(false) }
    val cloudflare = host == "speed.cloudflare.com"
    val hasResult = host != null && (ui.speed != null || ui.egress != null)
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
        when {
            host == null -> MeasurementPanel(speed) {
                if (speed && hasLinkRate) {
                    WifiLinkRates(link)
                } else if (speed) {
                    Text(stringResource(R.string.network_no_live_details))
                } else {
                    LocalAddresses(link.localAddresses)
                }
            }

            ui.busy -> SecureXWorkIndicator(
                stringResource(R.string.measure_running),
                Art.drawable.sx_solar_globe
            )

            ui.failed -> SecureXNote(
                Art.drawable.sx_solar_info,
                stringResource(
                    if (cloudflare) R.string.measure_wifi_retry else R.string.measure_failed
                )
            )

            ui.speed != null -> {
                val complete =
                    ui.speed.downloadMbps != null && ui.speed.uploadMbps != null &&
                        ui.speed.latencyMillis != null
                MeasurementResult(speed, ui, host)
                DiagnosticBanner(
                    stringResource(
                        if (complete) R.string.measure_speed_finished else R.string.measure_partial
                    ),
                    complete
                )
            }

            ui.egress != null -> {
                MeasurementResult(speed, ui, host)
                if (!cloudflare) DiagnosticBanner(stringResource(R.string.measure_egress_scope))
            }

            else -> MeasurementIntro(speed)
        }
        if (host == null) {
            DiagnosticBanner(
                stringResource(if (speed) R.string.tools_speed_off else R.string.tools_ip_off)
            )
        } else if (hasResult) {
            SecureXDisclosure(
                title = stringResource(R.string.traffic_connection_details),
                expanded = details,
                onToggle = {
                    details = !details
                },
                compact = true,
                icon = Art.drawable.sx_solar_network,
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
        NetworkPermissionPrompt(
            title = title,
            body = stringResource(
                when {
                    cloudflare && speed -> R.string.measure_public_speed_consent
                    cloudflare -> R.string.measure_public_ip_consent
                    speed -> R.string.measure_speed_consent
                    else -> R.string.measure_ip_consent
                },
                "\u2066$host\u2069"
            ),
            icon = if (speed) Art.drawable.sx_solar_clock else Art.drawable.sx_solar_globe,
            confirm = action,
            cancel = stringResource(R.string.resolver_cancel),
            onConfirm = {
                consent = false
                onRun()
            },
            onCancel = { consent = false }
        )
    }
}

@Composable
private fun MeasurementIntro(speed: Boolean) {
    val title = if (speed) R.string.tools_speed_ready else R.string.tools_ip_ready
    val detail = if (speed) R.string.measure_speed_scope else R.string.tools_ip_scope
    MeasurementPanel(speed) {
        Text(
            stringResource(title),
            style = MaterialTheme.typography.titleLarge,
            color = illustrationColors.title,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(detail),
            style = MaterialTheme.typography.bodyMedium,
            color = illustrationColors.supporting,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MeasurementPanel(speed: Boolean, content: @Composable () -> Unit) {
    val start = if (speed) ToolTint.MESSAGE.start else ToolTint.LINK.start
    Column(
        Modifier.fillMaxWidth().clip(SecureXShapes.card)
            .background(Brush.verticalGradient(listOf(start, illustrationColors.background)))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DiagnosticArt(speed)
        content()
    }
}

@Composable
internal fun MeasurementResult(speed: Boolean, ui: DiagnosticsUi, host: String) {
    val unavailable = stringResource(R.string.gallery_unavailable)
    if (speed) {
        val reading = ui.speed
        MeasurementPanel(speed = true) {
            Text(
                stringResource(R.string.gallery_download),
                style = MaterialTheme.typography.titleMedium,
                color = illustrationColors.supporting
            )
            Text(
                reading?.downloadMbps?.let(::trafficRateLabel) ?: unavailable,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 34.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                color = illustrationColors.highlight
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painterResource(Art.drawable.sx_solar_server),
                    null,
                    tint = illustrationColors.glyph
                )
                Text(
                    "\u2066$host\u2069",
                    color = illustrationColors.supporting
                )
            }
        }
        SecureXCard(contentPadding = 14.dp, itemSpacing = 8.dp) {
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
        }
    } else {
        val result = ui.egress
        MeasurementPanel(speed = false) {
            Text(
                stringResource(R.string.gallery_ip_value),
                style = MaterialTheme.typography.titleMedium,
                color = illustrationColors.title
            )
            AddressMetric(result?.address, copyLabel = R.string.measure_copy, headline = true)
        }
        SecureXCard(contentPadding = 14.dp, itemSpacing = 8.dp) {
            val locale = LocalConfiguration.current.locales[0]
            val countryCode = result?.countryCode
            val region = countryCode?.let {
                Locale.Builder().setRegion(it).build().getDisplayCountry(locale)
            }
            val organization = result?.organization ?: result?.asn?.let { "AS$it" }
            MeasurementFact(R.string.gallery_location, region ?: unavailable)
            if (organization != null) {
                SecureXListDivider()
                MeasurementFact(R.string.gallery_provider, organization)
            }
            if (region != null) CountryOutline(countryCode, region)
        }
    }
}

@Composable
private fun LocalAddresses(addresses: List<String>) {
    val c = SecureXTheme.colors
    Text(
        stringResource(R.string.local_ip_heading),
        style = MaterialTheme.typography.titleMedium,
        color = c.ink
    )
    if (addresses.isEmpty()) {
        Text(stringResource(R.string.gallery_unavailable), color = c.muted)
        return
    }
    val families = addresses.groupBy { ':' in it }
    for (ipv6 in listOf(false, true)) {
        val group = families[ipv6] ?: continue
        val family = stringResource(if (ipv6) R.string.local_ipv6 else R.string.local_ipv4)
        group.forEachIndexed { index, address ->
            val name = if (group.size == 1) {
                family
            } else {
                stringResource(R.string.address_number, family, secureXNumber(index + 1))
            }
            AddressMetric(address, copyLabel = R.string.measure_copy_local, name = name)
        }
    }
    Text(
        stringResource(R.string.tools_local_scope),
        style = MaterialTheme.typography.bodySmall,
        color = c.muted
    )
}

@Composable
private fun WifiLinkRates(link: NetworkLinkDetails) {
    val unavailable = stringResource(R.string.gallery_unavailable)
    Text(stringResource(R.string.link_heading), style = MaterialTheme.typography.titleMedium)
    NetworkMetricPair(
        R.string.traffic_download_short,
        link.wifiReceiveMbps?.let { trafficRateLabel(it.toDouble()) } ?: unavailable,
        R.string.gallery_upload,
        link.wifiTransmitMbps?.let { trafficRateLabel(it.toDouble()) } ?: unavailable
    )
    Text(
        stringResource(R.string.tools_link_scope),
        style = MaterialTheme.typography.bodySmall,
        color = SecureXTheme.colors.muted
    )
}

@Composable
private fun MeasurementFact(label: Int, value: String) {
    val c = SecureXTheme.colors
    val icon = if (label == R.string.gallery_location) {
        Art.drawable.sx_solar_location
    } else {
        Art.drawable.sx_solar_server
    }
    Column(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(painterResource(icon), null, Modifier.size(20.dp), tint = c.blueText)
            Text(
                stringResource(label),
                style = MaterialTheme.typography.bodyMedium,
                color = c.muted
            )
        }
        Text(value, style = MaterialTheme.typography.titleMedium, color = c.ink)
    }
}

@Composable
private fun AddressMetric(
    address: String?,
    copyLabel: Int,
    headline: Boolean = false,
    name: String? = null
) {
    val c = SecureXTheme.colors
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val label = stringResource(copyLabel)
    val actionLabel = name?.let { stringResource(R.string.copy_named_address, it) } ?: label
    val addressStyle = if (headline) {
        MaterialTheme.typography.headlineSmall
    } else {
        MaterialTheme.typography.titleMedium
    }
    Column(
        Modifier.fillMaxWidth().background(c.canvas, SecureXShapes.control).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (name != null) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(Art.drawable.sx_solar_device),
                    null,
                    Modifier.size(19.dp),
                    tint = c.blueText
                )
                Text(name, color = c.blueText, style = MaterialTheme.typography.titleSmall)
            }
        }
        Text(
            address ?: stringResource(R.string.gallery_unavailable),
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            textAlign = TextAlign.Center,
            color = c.ink,
            style = addressStyle.copy(
                fontFamily = FontFamily.Monospace,
                textDirection = if (address != null) TextDirection.Ltr else TextDirection.Content
            )
        )
        if (address != null) {
            TextButton(
                onClick = {
                    scope.launch {
                        clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(label, address)))
                    }
                },
                modifier = Modifier.heightIn(min = 48.dp).semantics {
                    contentDescription = actionLabel
                }
            ) {
                Text(label, color = c.blueText)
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
