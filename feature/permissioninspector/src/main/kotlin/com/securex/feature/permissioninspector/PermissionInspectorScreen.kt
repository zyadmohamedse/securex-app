package com.securex.feature.permissioninspector

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXGalleryPage
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPageTransition
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.model.InspectedApp
import com.securex.core.model.PermissionCluster
import com.securex.core.model.SpecialAccess
import com.securex.core.ui.R as UiR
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
            onCluster = viewModel::focus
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
    onCluster: (PermissionCluster) -> Unit = {},
    assessment: com.securex.core.ui.health.HealthUiState? = null,
    onUpdateOverview: () -> Unit = {},
    onRetryOverview: () -> Unit = onUpdateOverview
) {
    var groups by rememberSaveable { mutableStateOf(false) }
    var special by rememberSaveable { mutableStateOf(false) }
    val selected = state.report?.apps?.firstOrNull { it.packageName == state.selectedPackage }
    val page = when {
        selected != null -> InspectorPage.App(
            selected,
            state.focusedCluster?.takeIf { it in selected.grantedClusters }
        )

        groups -> InspectorPage.Groups

        special -> InspectorPage.SpecialAccess

        else -> InspectorPage.Overview
    }
    BackHandler(enabled = selected == null && (groups || special)) {
        groups = false
        special = false
    }
    SecureXPageTransition(
        page,
        label = "permission-pages",
        depth = InspectorPage::depth,
        contentKey = { if (it is InspectorPage.App) it.app.packageName to it.cluster else it }
    ) { visible ->
        when (visible) {
            is InspectorPage.App -> {
                val cluster = visible.cluster
                if (cluster != null) {
                    InspectorPermissionDetail(
                        visible.app, cluster, state.busy, state.failed, settingsFailed, onBack,
                        { onAppSettings(visible.app.packageName) }, onRefresh,
                        incomplete = state.report?.incomplete == true
                    )
                } else {
                    InspectorAppPage(
                        visible.app,
                        state,
                        settingsFailed,
                        onBack,
                        onRefresh,
                        onAppSettings,
                        onCluster
                    )
                }
            }

            InspectorPage.Groups -> PermissionGroups(
                state, settingsFailed, { groups = false }, onRefresh, onSearch, onAppSettings,
                onSpecialSettings, assessment, onUpdateOverview, onRetryOverview
            )

            InspectorPage.SpecialAccess -> SpecialAccessGallery(
                settingsFailed,
                { special = false },
                onSpecialSettings
            )

            InspectorPage.Overview -> PermissionAppOverview(
                state, settingsFailed, onBack, onRefresh, onSearch, onFilter, onSelect,
                onGroups = { groups = true }, onSpecial = { special = true },
                assessment = assessment,
                onUpdateOverview = onUpdateOverview,
                onRetryOverview = onRetryOverview
            )
        }
    }
}

private sealed interface InspectorPage {
    data object Overview : InspectorPage
    data object Groups : InspectorPage
    data object SpecialAccess : InspectorPage
    data class App(val app: InspectedApp, val cluster: PermissionCluster?) : InspectorPage
}

private val InspectorPage.depth: Int
    get() = when (this) {
        InspectorPage.Overview -> 0
        is InspectorPage.App -> if (cluster == null) 1 else 2
        else -> 1
    }

@Composable
private fun InspectorAppPage(
    selected: InspectedApp,
    state: InspectorUiState,
    settingsFailed: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onAppSettings: (String) -> Unit,
    onCluster: (PermissionCluster) -> Unit
) {
    SecureXGalleryPage(
        title = stringResource(
            R.string.gallery_app_permissions,
            selected.displayName ?: selected.packageName
        ),
        onBack = onBack,
        separateBackRow = true,
        footer = {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 11.dp)) {
                SecureXPrimaryButton(
                    stringResource(
                        R.string.gallery_open_app_settings,
                        selected.displayName ?: stringResource(R.string.consumer_app)
                    ),
                    { onAppSettings(selected.packageName) },
                    enabled = !state.busy,
                    icon = SecureXIcons.External
                )
            }
        }
    ) {
        PermissionAppHeader(selected)
        if (state.busy) SecureXNote(SecureXIcons.Apps, stringResource(R.string.inspector_busy))
        if (state.failed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(R.string.inspector_failed)
            )
        }
        if (selected.grantedClusters.isNotEmpty()) {
            SecureXSectionTitle(
                stringResource(R.string.gallery_review_permission),
                Modifier.padding(top = 8.dp)
            )
            SecureXListGroup(framed = false) {
                selected.grantedClusters.sortedBy {
                    it.ordinal
                }.forEachIndexed { index, permission ->
                    if (index > 0) SecureXListDivider()
                    SecureXNavRow(
                        permission.galleryIcon,
                        stringResource(
                            R.string.gallery_permission_use,
                            stringResource(permission.titleRes)
                        ),
                        supporting = permission.shortPurposeRes?.let { stringResource(it) },
                        onClick = { onCluster(permission) },
                        compact = true,
                        plainIcon = true
                    )
                }
            }
        }
        if (settingsFailed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(UiR.string.health_settings_failed)
            )
        }
        var expanded by rememberSaveable { mutableStateOf(false) }
        val detailsState = stringResource(
            if (expanded) UiR.string.redesign_expanded else UiR.string.redesign_collapsed
        )
        SecureXSectionTitle(
            stringResource(R.string.gallery_app_information),
            Modifier.padding(top = 8.dp)
        )
        SecureXListGroup(framed = false) {
            SecureXNavRow(
                SecureXIcons.Eye,
                stringResource(R.string.gallery_special_title),
                supporting = selected.reportedEnabledSpecialAccess.sortedBy { it.ordinal }
                    .map {
                        stringResource(it.titleRes)
                    }.joinToString(" · ").takeIf(String::isNotEmpty),
                compact = true,
                plainIcon = true
            )
            SecureXListDivider()
            SecureXNavRow(
                SecureXIcons.Info,
                stringResource(R.string.gallery_install_source),
                modifier = Modifier.semantics { stateDescription = detailsState },
                supporting = stringResource(R.string.gallery_android_source),
                onClick = { expanded = !expanded },
                compact = true,
                plainIcon = true,
                endIcon = SecureXIcons.ChevronDown
            )
        }
        if (state.report?.incomplete == true) CompactPermissionScope()
        if (expanded) {
            InspectorAppDetails(selected, selected.packageName in state.newlyVisible)
            SecureXSecondaryButton(
                stringResource(R.string.inspector_refresh),
                onRefresh,
                enabled = !state.busy
            )
        }
    }
}
