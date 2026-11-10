package com.securex.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.component.SecureXOverviewTile
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.secureXDateTime
import com.securex.core.model.health.SecurityDomain
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.NetworkCheckup
import com.securex.core.ui.health.networkCheckup

/** Freestanding hero: the complete control is clickable, rather than a button inside two cards. */
@Composable
internal fun DashboardScan(state: HealthUiState, onRefresh: () -> Unit) {
    val c = SecureXTheme.colors
    Surface(
        onClick = onRefresh,
        enabled = !state.loading && !state.busy,
        color = c.canvas,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 116.dp)
    ) {
        Row(
            Modifier.padding(vertical = 14.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Box(Modifier.size(84.dp).rotate(-5f)) {
                Box(
                    Modifier.matchParentSize().background(
                        c.deep,
                        RoundedCornerShape(44, 52, 38, 48)
                    ),
                    Alignment.Center
                ) {
                    if (state.busy) {
                        androidx.compose.material3.CircularProgressIndicator(
                            Modifier.size(62.dp),
                            color = c.gold,
                            strokeWidth = 2.dp
                        )
                    }
                    Icon(
                        painterResource(SecureXIcons.DevicePhone),
                        null,
                        Modifier.size(42.dp),
                        tint = c.gold
                    )
                }
                Box(
                    Modifier.matchParentSize().padding(0.dp).border(
                        1.dp,
                        c.line,
                        RoundedCornerShape(44, 52, 38, 48)
                    )
                )
                Box(
                    Modifier.align(
                        Alignment.TopEnd
                    ).size(5.dp).background(c.garnetText, RoundedCornerShape(50))
                )
                Box(
                    Modifier.align(Alignment.BottomEnd).size(30.dp)
                        .background(c.gold, RoundedCornerShape(10.dp)),
                    Alignment.Center
                ) {
                    Icon(
                        painterResource(SecureXIcons.Scan),
                        null,
                        Modifier.size(15.dp),
                        tint = c.onGold
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    stringResource(
                        if (state.busy) {
                            R.string.home_consumer_working
                        } else {
                            R.string.consumer_device_check
                        }
                    ),
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                    color = c.ink
                )
                Text(
                    stringResource(R.string.consumer_scan_scope),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = c.muted
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        stringResource(
                            if (state.busy) {
                                R.string.home_check_in_progress
                            } else {
                                R.string.consumer_start
                            }
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = c.garnetText
                    )
                    Icon(
                        painterResource(SecureXIcons.ChevronForward),
                        null,
                        Modifier.size(14.dp),
                        tint = c.garnetText
                    )
                }
            }
        }
    }
}

@Composable
internal fun DashboardAreas(
    state: HealthUiState,
    onDevice: () -> Unit,
    onPermissions: () -> Unit,
    onNetwork: () -> Unit,
    onContent: () -> Unit
) {
    val large = LocalDensity.current.fontScale > 1.3f
    val tiles = listOf<@Composable (Modifier) -> Unit>(
        { modifier ->
            DomainTile(
                state,
                SecurityDomain.DEVICE_PROTECTION,
                SecureXIcons.Lock,
                R.string.home_fidelity_device,
                onDevice,
                modifier
            )
        },
        { modifier ->
            DomainTile(
                state,
                SecurityDomain.PRIVACY,
                SecureXIcons.Camera,
                R.string.consumer_app_privacy,
                onPermissions,
                modifier
            )
        },
        { modifier ->
            DomainTile(
                state,
                SecurityDomain.NETWORK,
                SecureXIcons.Wifi,
                R.string.home_fidelity_connection,
                onNetwork,
                modifier
            )
        },
        { modifier ->
            SecureXOverviewTile(
                SecureXIcons.Message,
                stringResource(R.string.consumer_content),
                stringResource(R.string.consumer_on_demand),
                stringResource(R.string.consumer_content_scope),
                Tone.NEUTRAL,
                onContent,
                modifier
            )
        }
    )
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val compact = large || maxWidth < 320.dp
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            if (compact) {
                tiles.forEach { it(Modifier.fillMaxWidth()) }
            } else {
                tiles.chunked(2).forEach { pair ->
                    Row(
                        Modifier.height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        pair.forEach { it(Modifier.weight(1f).fillMaxHeight()) }
                    }
                }
            }
        }
    }
}

/** Formats existing coverage/retained findings; never creates a score or reclassifies a check. */
@Composable
private fun DomainTile(
    state: HealthUiState,
    domain: SecurityDomain,
    icon: Int,
    title: Int,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val projection = state.overview(domain)
    val checkup = if (domain == SecurityDomain.NETWORK) state.networkCheckup() else null
    val overview = when (checkup) {
        NetworkCheckup.OK -> OverviewStatus.COMPLETE_PASS
        NetworkCheckup.REVIEW -> OverviewStatus.REVIEW
        NetworkCheckup.INCOMPLETE -> OverviewStatus.PARTIAL
        NetworkCheckup.NOT_CHECKED -> OverviewStatus.UNASSESSED
        null -> projection.status
    }
    val tone = when (overview) {
        OverviewStatus.REVIEW -> Tone.REVIEW
        OverviewStatus.COMPLETE_PASS -> Tone.POSITIVE
        OverviewStatus.PARTIAL -> Tone.INFO
        OverviewStatus.UNASSESSED -> Tone.NEUTRAL
    }
    val status = when (overview) {
        OverviewStatus.REVIEW -> stringResource(R.string.home_visual_attention)

        OverviewStatus.COMPLETE_PASS -> stringResource(
            if (checkup ==
                NetworkCheckup.OK
            ) {
                com.securex.core.ui.R.string.network_checkup_ok
            } else {
                R.string.consumer_no_findings
            }
        )

        OverviewStatus.PARTIAL -> stringResource(
            if (checkup == NetworkCheckup.INCOMPLETE) {
                com.securex.core.ui.R.string.network_checkup_incomplete
            } else {
                R.string.home_visual_clear
            }
        )

        OverviewStatus.UNASSESSED -> stringResource(R.string.home_visual_not_checked)
    }
    SecureXOverviewTile(
        if (checkup == NetworkCheckup.OK) SecureXIcons.Check else icon,
        stringResource(title),
        status,
        if (checkup == NetworkCheckup.OK) {
            stringResource(com.securex.core.ui.R.string.network_checkup_basic_scope)
        } else if (overview == OverviewStatus.PARTIAL) {
            stringResource(R.string.home_visual_partial)
        } else {
            stringResource(
                if (domain ==
                    SecurityDomain.PRIVACY
                ) {
                    R.string.consumer_visible_only
                } else if (domain == SecurityDomain.NETWORK) {
                    R.string.home_fidelity_default_network
                } else if (overview == OverviewStatus.UNASSESSED) {
                    R.string.home_fidelity_start_device
                } else {
                    R.string.consumer_recorded_scope
                }
            )
        },
        tone,
        onClick,
        modifier,
        unassessed = overview == OverviewStatus.UNASSESSED,
        statusValue = if (projection.review > 0) {
            com.securex.core.designsystem.component.secureXNumber(projection.review)
        } else {
            null
        }
    )
}

@Composable
internal fun DashboardHeading(title: String, supporting: String? = null) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            title,
            Modifier.weight(1f),
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
            color = SecureXTheme.colors.ink
        )
        if (supporting != null) {
            Text(
                supporting,
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = SecureXTheme.colors.muted
            )
        }
    }
}

@Composable
internal fun DashboardStatus(state: HealthUiState) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(SecureXIcons.Clock),
            null,
            Modifier.size(16.dp),
            tint = SecureXTheme.colors.muted
        )
        Text(
            stringResource(
                if (state.snapshot ==
                    null
                ) {
                    R.string.home_fidelity_not_checked
                } else {
                    R.string.home_fidelity_recorded
                }
            ),
            Modifier.weight(1f),
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = SecureXTheme.colors.muted
        )
        Text(
            state.snapshot?.checkedAtMillis?.let {
                secureXDateTime(it)
            } ?: stringResource(R.string.home_fidelity_ready),
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
            color = SecureXTheme.colors.muted
        )
    }
}
