package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXRootMasthead
import com.securex.core.designsystem.icon.SecureXIcons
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
        Row(
            Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 18.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            rootLabels.forEach { (panel, label) ->
                val active = selected == panel
                val weight = if (androidx.compose.ui.platform.LocalDensity.current.fontScale >
                    1.3f
                ) {
                    stringResource(label).length.toFloat().coerceAtLeast(5f)
                } else {
                    1f
                }
                Column(
                    Modifier.weight(weight).selectable(active, role = Role.Tab, onClick = {
                        select(panel)
                    })
                        .heightIn(min = 48.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        stringResource(label),
                        Modifier.fillMaxWidth().clip(SecureXShapes.control)
                            .background(
                                if (active &&
                                    panel != NetworkPanel.ACTIVITY
                                ) {
                                    c.navActive
                                } else {
                                    c.canvas
                                }
                            ).padding(vertical = 7.dp),
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        color = if (active &&
                            panel != NetworkPanel.ACTIVITY
                        ) {
                            c.onGold
                        } else if (active) {
                            c.ink
                        } else {
                            c.muted
                        }
                    )
                    if (active && panel == NetworkPanel.ACTIVITY) {
                        HorizontalDivider(
                            Modifier.padding(horizontal = 12.dp),
                            thickness = 3.dp,
                            color = c.gold
                        )
                    }
                }
            }
        }
        HorizontalDivider(Modifier.padding(horizontal = 18.dp), color = c.line)
    }
}

@Composable
internal fun NetworkTools(
    go: (NetworkPanel) -> Unit,
    options: () -> Unit,
    guide: (Boolean) -> Unit
) {
    val c = SecureXTheme.colors
    SecureXPage(stringResource(R.string.network_tools_title), itemSpacing = 12.dp) {
        Text(
            stringResource(R.string.network_tools_title),
            Modifier.padding(top = 6.dp, bottom = 2.dp),
            style = MaterialTheme.typography.titleLarge,
            color = c.ink
        )
        SecureXCard(containerColor = c.amberSoft, contentPadding = 6.dp) {
            GalleryToolRow(
                R.drawable.network_ic_laptop,
                R.string.discovery_title,
                R.string.tools_visible_devices
            ) {
                go(NetworkPanel.DEVICES)
            }
        }
        Text(
            stringResource(R.string.gallery_diagnostics),
            Modifier.padding(top = 9.dp),
            style = MaterialTheme.typography.titleMedium,
            color = c.ink
        )
        SecureXListGroup {
            GalleryToolRow(R.drawable.network_ic_speed, R.string.gallery_speed) {
                go(NetworkPanel.SPEED)
            }
            SecureXListDivider()
            GalleryToolRow(SecureXIcons.Globe, R.string.gallery_ip) { go(NetworkPanel.PUBLIC_IP) }
            SecureXListDivider()
            GalleryToolRow(SecureXIcons.Settings, R.string.network_scan_options, onClick = options)
            SecureXListDivider()
            GalleryToolRow(SecureXIcons.Wifi, R.string.network_tools_dns) { go(NetworkPanel.DNS) }
        }
        Text(
            stringResource(R.string.network_additional_title),
            Modifier.padding(top = 9.dp),
            style = MaterialTheme.typography.titleMedium,
            color = c.ink
        )
        SecureXListGroup {
            GalleryToolRow(SecureXIcons.Book, R.string.network_dns_setup, manual = true) {
                guide(true)
            }
            SecureXListDivider()
            GalleryToolRow(
                R.drawable.network_ic_router,
                R.string.tools_router_settings,
                manual = true
            ) {
                guide(false)
            }
        }
    }
}
