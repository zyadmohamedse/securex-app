package com.securex.feature.permissioninspector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXLazyPage
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXTextField
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.PermissionCluster
import com.securex.core.model.SpecialAccess
import com.securex.core.ui.InstalledAppIcon
import com.securex.core.ui.R as UiR

/** Permission and app details expand in the same list. Only Android Settings leaves the page. */
@Composable
internal fun PermissionGroups(
    state: InspectorUiState,
    settingsFailed: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSearch: (String) -> Unit,
    onAppSettings: (String) -> Unit,
    onSpecialSettings: (SpecialAccess) -> Unit,
    assessment: com.securex.core.ui.health.HealthUiState? = null,
    onUpdateOverview: () -> Unit = {},
    onRetryOverview: () -> Unit = onUpdateOverview
) {
    var expanded by rememberSaveable { mutableStateOf(PermissionCluster.CAMERA.name) }
    var expandedApp by remember { mutableStateOf<String?>(null) }
    var limit by rememberSaveable { mutableStateOf(4) }
    var otherTypes by rememberSaveable { mutableStateOf(false) }
    SecureXLazyPage(
        stringResource(R.string.device_permissions_page),
        onBack,
        itemSpacing = 10.dp,
        quietBack = true
    ) {
        if (assessment != null && (assessment.busy || assessment.failed)) {
            item { com.securex.core.ui.health.HealthCoverageStrip(assessment) }
            if (assessment.failed && state.report == null) {
                item {
                    SecureXPrimaryButton(
                        stringResource(UiR.string.health_retry),
                        onRetryOverview,
                        enabled = !state.busy && !assessment.busy && !assessment.loading
                    )
                }
            }
        }
        if (state.busy) item { SecureXWorkIndicator(stringResource(R.string.inspector_busy)) }
        if (state.failed) {
            item {
                SecureXNote(SecureXIcons.Alert, stringResource(R.string.inspector_failed))
            }
        }
        if (settingsFailed) {
            item {
                SecureXNote(SecureXIcons.Alert, stringResource(UiR.string.health_settings_failed))
            }
        }
        item {
            Text(
                stringResource(R.string.device_permissions_heading),
                style = MaterialTheme.typography.titleLarge
            )
        }
        if (state.report != null && state.report.apps.isEmpty()) {
            item { SecureXNote(SecureXIcons.Apps, stringResource(R.string.inspector_empty)) }
        }
        if (state.report != null) {
            item {
                val label = stringResource(R.string.inspector_search)
                SecureXTextField(
                    state.query,
                    onSearch,
                    label,
                    placeholder = label,
                    showLabel = false
                )
            }
        }
        item {
            val colors = SecureXTheme.colors
            val notAssessed = stringResource(UiR.string.health_not_assessed)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                primaryPermissions.forEach { cluster ->
                    FilterChip(
                        selected = expanded == cluster.name,
                        onClick = {
                            expanded = cluster.name
                            expandedApp = null
                            limit = 4
                        },
                        label = {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(stringResource(cluster.titleRes))
                            }
                        },
                        modifier = Modifier.widthIn(min = 84.dp).weight(1f).semantics {
                            if (state.report == null) stateDescription = notAssessed
                        },
                        shape = SecureXShapes.control,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.gold,
                            selectedLabelColor = colors.onGold
                        )
                    )
                }
            }
        }
        PermissionCluster.entries.forEachIndexed { index, cluster ->
            val primary = cluster in primaryPermissions
            if (primary && expanded != cluster.name) return@forEachIndexed
            if (index == primaryPermissions.size) {
                item {
                    com.securex.core.designsystem.component.SecureXDisclosure(
                        stringResource(R.string.access_fidelity_other),
                        otherTypes,
                        {
                            otherTypes =
                                !otherTypes
                        },
                        stringResource(
                            if (otherTypes) {
                                UiR.string.redesign_expanded
                            } else {
                                UiR.string.redesign_collapsed
                            }
                        ),
                        icon = SecureXIcons.Apps,
                        compact = true
                    ) {}
                }
            }
            if (!primary && !otherTypes) return@forEachIndexed
            if (state.report == null && primary) return@forEachIndexed
            val apps = state.report?.apps.orEmpty().filter {
                cluster in it.grantedClusters &&
                    (state.query.isBlank() || it.displayName.orEmpty().contains(state.query, true))
            }
            item(key = cluster.name) {
                val total = state.report?.apps?.count { cluster in it.grantedClusters }
                val unassessed = stringResource(UiR.string.health_not_assessed)
                val open = expanded == cluster.name
                val label =
                    stringResource(
                        if (open) UiR.string.redesign_expanded else UiR.string.redesign_collapsed
                    )
                val description = if (total ==
                    null
                ) {
                    stringResource(R.string.consumer_category_state, label, unassessed)
                } else {
                    label
                }
                Surface(
                    onClick = {
                        expanded =
                            if (open && !primary) PermissionCluster.CAMERA.name else cluster.name
                        expandedApp = null
                        limit = 4
                    },
                    color = SecureXTheme.colors.paper,
                    shape = SecureXShapes.card,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        SecureXTheme.colors.line
                    ),
                    modifier = Modifier.fillMaxWidth().semantics { stateDescription = description }
                ) {
                    Column(
                        Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                painterResource(
                                    when (cluster) {
                                        PermissionCluster.CAMERA -> SecureXIcons.Camera
                                        PermissionCluster.MICROPHONE -> SecureXIcons.Microphone
                                        PermissionCluster.LOCATION -> SecureXIcons.Location
                                        PermissionCluster.CONTACTS -> SecureXIcons.Contacts
                                        PermissionCluster.CALENDAR -> SecureXIcons.Calendar
                                        PermissionCluster.MESSAGES -> SecureXIcons.Message
                                        PermissionCluster.PHONE -> SecureXIcons.Phone
                                        PermissionCluster.MEDIA -> SecureXIcons.Media
                                    }
                                ),
                                null,
                                tint = SecureXTheme.colors.blueText
                            )
                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    if (primary) {
                                        stringResource(
                                            R.string.device_permissions_with_grant,
                                            stringResource(cluster.titleRes)
                                        )
                                    } else {
                                        stringResource(cluster.titleRes)
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SecureXTheme.colors.ink
                                )
                                if (!open && apps.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        apps.take(3).forEach {
                                            InstalledAppIcon(it.packageName, Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                            Text(
                                total?.let { secureXNumber(it) }
                                    ?: stringResource(R.string.consumer_unassessed_count),
                                style = MaterialTheme.typography.titleSmall,
                                color = SecureXTheme.colors.ink
                            )
                            Icon(
                                painterResource(SecureXIcons.ChevronForward),
                                null,
                                Modifier.size(18.dp).rotate(if (open) 90f else 0f),
                                tint = SecureXTheme.colors.muted
                            )
                        }
                    }
                }
            }
            if (expanded == cluster.name) {
                if (apps.isEmpty()) {
                    item {
                        SecureXNote(
                            SecureXIcons.Info,
                            stringResource(
                                if (state.report ==
                                    null
                                ) {
                                    R.string.inspector_unassessed
                                } else if (state.query.isNotBlank()) {
                                    R.string.consumer_no_matches
                                } else {
                                    R.string.inspector_none_observed
                                }
                            )
                        )
                    }
                }
                items(apps.take(limit), key = { "${cluster.name}:${it.packageName}" }) { app ->
                    val appOpen = expandedApp == app.packageName
                    com.securex.core.designsystem.component.SecureXDisclosure(
                        title = app.displayName?.take(80) ?: stringResource(R.string.consumer_app),
                        expanded = appOpen,
                        onToggle = { expandedApp = if (appOpen) null else app.packageName },
                        stateLabel = stringResource(
                            if (appOpen) {
                                UiR.string.redesign_expanded
                            } else {
                                UiR.string.redesign_collapsed
                            }
                        ),
                        leading = { InstalledAppIcon(app.packageName, Modifier.size(32.dp)) },
                        compact = true
                    ) {
                        Text(
                            stringResource(R.string.inspector_grant_note),
                            color = SecureXTheme.colors.muted
                        )
                        SecureXSecondaryButton(
                            stringResource(R.string.inspector_app_action),
                            { onAppSettings(app.packageName) },
                            enabled = !state.busy
                        )
                    }
                }
                if (apps.size >
                    limit
                ) {
                    item {
                        SecureXPrimaryButton(stringResource(R.string.consumer_more), {
                            limit +=
                                12
                        })
                    }
                }
            }
        }
        item {
            val enabled = !state.busy && assessment?.busy != true
            when {
                state.report == null -> SecureXPrimaryButton(
                    stringResource(
                        if (state.failed) R.string.inspector_retry else R.string.inspector_refresh
                    ),
                    onRefresh,
                    enabled = enabled
                )

                else -> SecureXSecondaryButton(
                    stringResource(
                        if (state.failed) {
                            R.string.inspector_retry
                        } else {
                            R.string.device_permissions_refresh
                        }
                    ),
                    onRefresh,
                    enabled = enabled
                )
            }
        }
        item { InspectorScope(state.report?.incomplete == true) }
        if (state.report != null && assessment != null) {
            item {
                InspectorOverviewAction(assessment, state.busy, onUpdateOverview, onRetryOverview)
            }
        }
        item {
            var special by rememberSaveable { mutableStateOf(false) }
            com.securex.core.designsystem.component.SecureXDisclosure(
                stringResource(
                    R.string.inspector_special_section
                ),
                special,
                {
                    special =
                        !special
                },
                stringResource(
                    if (special) UiR.string.redesign_expanded else UiR.string.redesign_collapsed
                )
            ) {
                SecureXNote(SecureXIcons.Info, stringResource(R.string.inspector_special_limits))
                SpecialAccess.entries.forEach { access ->
                    SecureXNavRow(SecureXIcons.Eye, stringResource(access.titleRes), onClick = {
                        onSpecialSettings(access)
                    })
                }
            }
        }
        item {
            var limits by rememberSaveable { mutableStateOf(false) }
            com.securex.core.designsystem.component.SecureXDisclosure(
                stringResource(R.string.inspector_session_limits),
                limits,
                { limits = !limits },
                stringResource(
                    if (limits) UiR.string.redesign_expanded else UiR.string.redesign_collapsed
                )
            ) {
                Text(
                    stringResource(R.string.inspector_grant_note),
                    color = SecureXTheme.colors.muted
                )
                Text(stringResource(R.string.inspector_privacy), color = SecureXTheme.colors.muted)
            }
        }
    }
}

private val primaryPermissions = listOf(
    PermissionCluster.CAMERA,
    PermissionCluster.MICROPHONE,
    PermissionCluster.LOCATION
)
