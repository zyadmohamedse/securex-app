package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXRootMasthead
import com.securex.core.designsystem.component.SecureXSegment
import com.securex.core.designsystem.component.SecureXSegments
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme

internal enum class NetworkPanel {
    HUB,
    ACTIVITY,
    TOOLS,
    SCANS,
    APPS,
    ADDITIONAL,
    DEVICES,
    DNS,
    SPEED,
    PUBLIC_IP,
    APP_ACTIVITY
}

private val rootLabels = mapOf(
    NetworkPanel.HUB to R.string.gallery_overview,
    NetworkPanel.ACTIVITY to R.string.gallery_activity,
    NetworkPanel.TOOLS to R.string.gallery_tools
)

@Composable
internal fun NetworkChoicePair(
    first: Boolean,
    firstLabel: Int,
    secondLabel: Int,
    select: (Boolean) -> Unit
) {
    val c = SecureXTheme.colors
    Row(Modifier.fillMaxWidth().selectableGroup()) {
        listOf(true to firstLabel, false to secondLabel).forEach { (value, label) ->
            val selected = value == first
            Column(
                Modifier.weight(1f).selectable(selected, role = Role.Tab, onClick = {
                    select(value)
                })
            ) {
                Text(
                    stringResource(label),
                    Modifier.fillMaxWidth().padding(vertical = 14.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) c.ink else c.muted
                )
                HorizontalDivider(
                    thickness = if (selected) 3.dp else 1.dp,
                    color = if (selected) c.gold else c.line
                )
            }
        }
    }
}

internal val NetworkPanel.isRoot get() = this in rootLabels

@Composable
internal fun NetworkGalleryHeader(
    selected: NetworkPanel,
    select: (NetworkPanel) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val c = SecureXTheme.colors
    Column(Modifier.fillMaxWidth().background(c.canvas)) {
        val title = stringResource(R.string.network_scan_title)
        if (onBack == null) {
            SecureXRootMasthead(title)
        } else {
            SecureXMasthead(title, onBack = onBack)
        }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
            val panels = rootLabels.keys.toList()
            if (LocalDensity.current.fontScale <= 1.3f) {
                SecureXSegments(
                    options = rootLabels.values.map { SecureXSegment(stringResource(it)) },
                    selected = panels.indexOf(selected),
                    onSelect = { select(panels[it]) },
                    galleryStyle = true
                )
            } else {
                // Let whole words flow to the next line at large text sizes.
                FlowRow(
                    Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    panels.forEach { panel ->
                        val active = selected == panel
                        Row(
                            Modifier.background(
                                if (active) c.gold else c.canvas,
                                SecureXShapes.control
                            )
                                .selectable(active, role = Role.Tab, onClick = { select(panel) })
                                .heightIn(min = 48.dp).padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(rootLabels.getValue(panel)),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) c.onGold else c.ink
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun NetworkTools(
    go: (NetworkPanel) -> Unit,
    options: () -> Unit,
    guide: (Boolean) -> Unit,
    measurementAvailable: Boolean = true
) {
    val c = SecureXTheme.colors
    SecureXPage(stringResource(R.string.network_tools_title), itemSpacing = 12.dp) {
        Text(
            stringResource(R.string.network_tools_title),
            Modifier.padding(top = 6.dp, bottom = 2.dp),
            style = MaterialTheme.typography.titleLarge,
            color = c.ink
        )
        DiscoveryShortcut { go(NetworkPanel.DEVICES) }
        Text(
            stringResource(R.string.gallery_diagnostics),
            Modifier.padding(top = 9.dp),
            style = MaterialTheme.typography.titleMedium,
            color = c.ink
        )
        SecureXListGroup {
            GalleryToolRow(
                Art.drawable.sx_solar_clock,
                if (measurementAvailable) R.string.gallery_speed else R.string.measure_wifi_link,
                if (measurementAvailable) null else R.string.tools_link_scope
            ) {
                go(NetworkPanel.SPEED)
            }
            SecureXListDivider()
            GalleryToolRow(
                Art.drawable.sx_solar_globe,
                if (measurementAvailable) R.string.gallery_ip else R.string.measure_local_addresses,
                if (measurementAvailable) null else R.string.tools_local_scope
            ) {
                go(NetworkPanel.PUBLIC_IP)
            }
            SecureXListDivider()
            GalleryToolRow(
                Art.drawable.sx_solar_tuning,
                R.string.network_scan_options,
                onClick = options
            )
            SecureXListDivider()
            GalleryToolRow(Art.drawable.sx_solar_server, R.string.network_tools_dns) {
                go(NetworkPanel.DNS)
            }
        }
        Text(
            stringResource(R.string.network_additional_title),
            Modifier.padding(top = 9.dp),
            style = MaterialTheme.typography.titleMedium,
            color = c.ink
        )
        SecureXListGroup {
            GalleryToolRow(Art.drawable.sx_solar_guide, R.string.network_dns_setup, manual = true) {
                guide(true)
            }
            SecureXListDivider()
            GalleryToolRow(
                Art.drawable.sx_solar_network_selected,
                R.string.tools_router_settings,
                manual = true
            ) {
                guide(false)
            }
        }
    }
}
