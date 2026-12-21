package com.securex.feature.permissioninspector

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXLazyPage
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXTextField
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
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
    val refreshEnabled = !state.busy && assessment?.busy != true
    val counts = remember(report) {
        report?.apps?.flatMap { it.grantedClusters }?.groupingBy { it }?.eachCount()
    }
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                PermissionSelector(
                    group,
                    counts,
                    choose,
                    Modifier.weight(1f)
                )
                if (report != null) RefreshAppList(refreshEnabled, onRefresh)
            }
        }
        if (state.busy) item { SecureXWorkIndicator(stringResource(R.string.inspector_busy)) }
        if (state.failed) {
            item {
                SecureXNote(SecureXIcons.Alert, stringResource(R.string.inspector_failed))
            }
        }
        if (group == PermissionCluster.NOTIFICATIONS) {
            item { SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.post_scope)) }
        }
        if (report == null) {
            item {
                SecureXPrimaryButton(
                    stringResource(R.string.inspector_refresh),
                    onRefresh,
                    enabled = refreshEnabled,
                    icon = Art.drawable.sx_solar_refresh
                )
            }
        } else {
            item { AppSearchField(state.query, onSearch) }
            item { InspectorScope(report.incomplete) }
            if (report.apps.isEmpty()) {
                item { SecureXNote(SecureXIcons.Apps, stringResource(R.string.inspector_empty)) }
            } else if (matching.isEmpty() && grants.isNotEmpty()) {
                item {
                    SecureXScopeCaption(
                        SecureXIcons.Search,
                        stringResource(R.string.gallery_apps_no_match)
                    )
                }
            }
            items(matching) { app ->
                PermissionAppListRow(app, group) { onOpenGrant(app.packageName, group) }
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
private fun PermissionSelector(
    group: PermissionCluster,
    counts: Map<PermissionCluster, Int>?,
    choose: (PermissionCluster) -> Unit,
    modifier: Modifier
) {
    var open by remember { mutableStateOf(false) }
    val grantCount = counts?.getOrDefault(group, 0)
    val colors = SecureXTheme.colors
    val status = stringResource(
        if (open) UiR.string.redesign_expanded else UiR.string.redesign_collapsed
    )
    val description = if (grantCount == null) {
        stringResource(UiR.string.health_not_assessed) +
            stringResource(R.string.inspector_separator) +
            status
    } else {
        status
    }
    BoxWithConstraints(modifier) {
        SecureXNavRow(
            group.galleryIcon,
            stringResource(group.titleRes),
            modifier = Modifier.semantics { stateDescription = description },
            supporting = when {
                grantCount == null -> stringResource(R.string.access_no_report)

                group == PermissionCluster.NOTIFICATIONS && Build.VERSION.SDK_INT < 33 ->
                    stringResource(R.string.post_unsupported)

                grantCount == 0 -> stringResource(R.string.access_no_grants)

                else -> stringResource(R.string.access_granted_count, secureXNumber(grantCount))
            },
            compact = true,
            tone = Tone.INFO,
            endIcon = SecureXIcons.ChevronDown,
            onClick = { open = true }
        )
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.width(maxWidth).selectableGroup(),
            shape = SecureXShapes.card,
            containerColor = colors.paper
        ) {
            val categories = PermissionCluster.entries.sortedBy {
                when (it) {
                    PermissionCluster.CAMERA -> 0
                    PermissionCluster.MICROPHONE -> 1
                    PermissionCluster.LOCATION -> 2
                    PermissionCluster.NOTIFICATIONS -> 3
                    else -> 4
                }
            }
            categories.forEach { cluster ->
                val active = group == cluster
                val ink = if (active) colors.blueText else colors.ink
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .background(if (active) colors.sky else colors.paper)
                        .selectable(active, role = Role.RadioButton) {
                            open = false
                            choose(cluster)
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painterResource(cluster.galleryIcon),
                        null,
                        Modifier.size(20.dp),
                        tint = ink
                    )
                    Text(
                        stringResource(cluster.titleRes),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        color = ink
                    )
                    counts?.get(cluster)?.let { count ->
                        Text(
                            secureXNumber(count),
                            style = MaterialTheme.typography.labelLarge,
                            color = ink
                        )
                    }
                    if (active) {
                        Icon(
                            painterResource(SecureXIcons.Check),
                            null,
                            Modifier.size(20.dp),
                            tint = ink
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun RefreshAppList(enabled: Boolean, onRefresh: () -> Unit) {
    IconButton(onClick = onRefresh, enabled = enabled) {
        Icon(
            painterResource(Art.drawable.sx_solar_refresh),
            stringResource(R.string.device_permissions_refresh),
            Modifier.size(22.dp)
        )
    }
}

@Composable
internal fun AppSearchField(query: String, onSearch: (String) -> Unit) {
    val label = stringResource(R.string.inspector_search)
    SecureXTextField(
        query,
        onSearch,
        label,
        placeholder = label,
        showLabel = false,
        leadingIcon = SecureXIcons.Search
    )
    if (query.isNotEmpty()) {
        TextButton(onClick = { onSearch("") }) {
            Text(stringResource(R.string.permission_clear_search))
        }
    }
}
