package com.securex.feature.permissioninspector

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.component.SecureXLazyPage
import com.securex.core.designsystem.component.SecureXMetric
import com.securex.core.designsystem.component.SecureXMetrics
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXTextField
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.model.SpecialAccess
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthScaffold
import kotlinx.serialization.Serializable
/** Type-safe route of this feature. */
@Serializable
data object PermissionInspectorDestination

fun NavController.navigateToPermissionInspector() = navigate(PermissionInspectorDestination)

fun NavGraphBuilder.permissionInspectorScreen(
    onBack: () -> Unit,
    onAppSettings: (String) -> Boolean,
    onSpecialSettings: (SpecialAccess) -> Boolean
) {
    composable<PermissionInspectorDestination> {
        val viewModel: PermissionInspectorViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val assessment by viewModel.assessment.collectAsStateWithLifecycle()
        var settingsFailed by rememberSaveable { mutableStateOf(false) }
        val back: () -> Unit = {
            if (state.focusedCluster != null) {
                viewModel.focus(null)
            } else if (state.selectedPackage != null) {
                viewModel.select(null)
            } else {
                onBack()
            }
        }
        BackHandler(enabled = state.selectedPackage != null, onBack = back)
        PermissionInspectorScreen(
            state, settingsFailed,
            back, viewModel::refresh,
            { settingsFailed = !onAppSettings(it) }, { settingsFailed = !onSpecialSettings(it) },
            onSearch = viewModel::search,
            onFilter = viewModel::filter,
            onSelect = viewModel::select,
            onCluster = viewModel::focus,
            assessment = assessment,
            onUpdateOverview = viewModel::updateOverview,
            onRetryOverview = viewModel::retryOverview
        )
    }
}

@Composable
internal fun PermissionInspectorScreen(
    state: InspectorUiState,
    settingsFailed: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onAppSettings: (String) -> Unit,
    onSpecialSettings: (SpecialAccess) -> Unit,
    onSearch: (String) -> Unit = {},
    onFilter: (Boolean) -> Unit = {},
    onSelect: (String) -> Unit = onAppSettings,
    onCluster: (com.securex.core.model.PermissionCluster) -> Unit = {},
    assessment: com.securex.core.ui.health.HealthUiState? = null,
    onUpdateOverview: () -> Unit = {},
    onRetryOverview: () -> Unit = onUpdateOverview
) {
    val selected = state.report?.apps?.firstOrNull { it.packageName == state.selectedPackage }
    val cluster = state.focusedCluster
    if (selected != null && cluster != null && cluster in selected.grantedClusters) {
        InspectorPermissionDetail(
            selected,
            cluster,
            state.busy,
            state.failed,
            settingsFailed,
            onBack,
            { onAppSettings(selected.packageName) },
            onRefresh,
            incomplete = state.report.incomplete
        )
        return
    }
    if (selected != null) {
        HealthScaffold(title = selected.displayName ?: selected.packageName, onBack = onBack) {
            InspectorScope(state.report.incomplete)
            if (state.busy) SecureXNote(SecureXIcons.Apps, stringResource(R.string.inspector_busy))
            if (state.failed) {
                SecureXNote(
                    SecureXIcons.Alert,
                    stringResource(R.string.inspector_failed)
                )
            }
            InspectorAppRow(selected, selected.packageName in state.newlyVisible, !state.busy) {
                onAppSettings(selected.packageName)
            }
            SecureXNote(SecureXIcons.Info, stringResource(R.string.inspector_grant_note))
            selected.grantedClusters.sortedBy { it.ordinal }.forEach { permission ->
                SecureXNavRow(
                    SecureXIcons.Lock,
                    stringResource(permission.titleRes),
                    supporting = stringResource(R.string.inspector_review_app),
                    onClick = { onCluster(permission) }
                )
            }
            SecureXNote(SecureXIcons.Settings, stringResource(R.string.inspector_guidance))
            SecureXPrimaryButton(
                stringResource(R.string.inspector_app_action),
                { onAppSettings(selected.packageName) },
                enabled = !state.busy
            )
            if (settingsFailed) {
                SecureXNote(
                    SecureXIcons.Alert,
                    stringResource(UiR.string.health_settings_failed)
                )
            }
            var expanded by rememberSaveable { mutableStateOf(false) }
            SecureXDisclosure(
                stringResource(R.string.inspector_observation_details),
                expanded,
                { expanded = !expanded },
                stringResource(
                    if (expanded) {
                        UiR.string.redesign_expanded
                    } else {
                        UiR.string.redesign_collapsed
                    }
                )
            ) {
                InspectorAppDetails(selected, selected.packageName in state.newlyVisible)
            }
            SecureXPrimaryButton(
                stringResource(R.string.inspector_refresh),
                onRefresh,
                enabled = !state.busy
            )
        }
        return
    }
    PermissionGroups(
        state,
        settingsFailed,
        onBack,
        onRefresh,
        onSearch,
        onAppSettings,
        onSpecialSettings,
        assessment,
        onUpdateOverview,
        onRetryOverview
    )
}
