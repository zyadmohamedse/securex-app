package com.securex.feature.permissioninspector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXLazyPage
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXTextField
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.model.PermissionCluster
import com.securex.core.ui.R as UiR

@Composable
internal fun PermissionGroups(
    state: InspectorUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSearch: (String) -> Unit,
    onOpenGrant: (String, PermissionCluster) -> Unit,
    group: PermissionCluster,
    choose: (PermissionCluster) -> Unit,
    list: LazyListState,
    assessment: com.securex.core.ui.health.HealthUiState?,
    onUpdateOverview: () -> Unit,
    onRetryOverview: () -> Unit
) {
    val report = state.report
    val grants = report?.apps.orEmpty().filter { group in it.grantedClusters }
    val matching = grants.filter {
        it.displayName.orEmpty().contains(state.query, true) ||
            it.packageName.contains(state.query, true)
    }
    SecureXLazyPage(
        stringResource(R.string.gallery_apps_groups),
        onBack,
        itemSpacing = 10.dp,
        listState = list
    ) {
        item {
            SecureXDevicePanel(
                stringResource(R.string.gallery_permission_title, stringResource(group.titleRes)),
                when {
                    report == null -> stringResource(R.string.access_no_report)

                    grants.isEmpty() -> stringResource(R.string.access_no_grants)

                    else -> stringResource(
                        R.string.access_granted_count,
                        secureXNumber(grants.size)
                    )
                },
                symbol = group.galleryIcon
            )
        }
        if (state.busy) item { SecureXWorkIndicator(stringResource(R.string.inspector_busy)) }
        if (state.failed) {
            item {
                SecureXNote(SecureXIcons.Alert, stringResource(R.string.inspector_failed))
            }
        }
        item {
            SecureXSecondaryButton(
                stringResource(
                    if (report == null) {
                        R.string.inspector_refresh
                    } else {
                        R.string.device_permissions_refresh
                    }
                ),
                onRefresh,
                enabled = !state.busy && assessment?.busy != true,
                icon = Art.drawable.sx_solar_refresh
            )
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PermissionCluster.entries.forEach { cluster ->
                    val label = stringResource(cluster.titleRes)
                    val unassessed = stringResource(UiR.string.health_not_assessed)
                    FilterChip(
                        selected = group == cluster,
                        onClick = { choose(cluster) },
                        modifier = Modifier.heightIn(min = 48.dp).semantics {
                            if (report == null) stateDescription = unassessed
                        },
                        label = { Text(label) },
                        leadingIcon = {
                            Icon(painterResource(cluster.galleryIcon), null, Modifier.size(19.dp))
                        }
                    )
                }
            }
        }
        if (report != null) {
            item {
                val label = stringResource(R.string.inspector_search)
                SecureXTextField(
                    state.query,
                    onSearch,
                    label,
                    placeholder = label,
                    showLabel = false,
                    leadingIcon = SecureXIcons.Search
                )
                CompactPermissionScope()
            }
            if (report.apps.isEmpty()) {
                item { SecureXNote(SecureXIcons.Apps, stringResource(R.string.inspector_empty)) }
            } else if (matching.isEmpty() && grants.isNotEmpty()) {
                item {
                    SecureXScopeCaption(
                        SecureXIcons.Search,
                        stringResource(R.string.gallery_apps_no_match)
                    )
                    ClearAppSearch(onSearch)
                }
            }
            items(matching) { app ->
                PermissionAppListRow(app) { onOpenGrant(app.packageName, group) }
            }
        }
        if (assessment != null) {
            item {
                InspectorOverviewAction(assessment, state.busy, onUpdateOverview, onRetryOverview)
            }
        }
    }
}

@Composable
internal fun ClearAppSearch(onSearch: (String) -> Unit) {
    TextButton(onClick = { onSearch("") }) {
        Text(stringResource(R.string.permission_clear_search))
    }
}
