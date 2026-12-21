package com.securex.feature.permissioninspector

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPageTransition
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.model.InspectedApp
import com.securex.core.model.PermissionCluster
import com.securex.core.model.SpecialAccess
import com.securex.core.ui.R as UiR
import kotlinx.serialization.Serializable
/** Type-safe route of this feature. */
@Serializable
data object PermissionInspectorDestination

@Serializable
data object AppSecurityDestination

@Serializable
data object SpecialAccessDestination

/** Only a permission category crosses navigation. Null opens reported enabled access. */
@Serializable
data class AccessReviewDestination(val cluster: String? = null)

fun NavController.navigateToPermissionInspector() = navigate(PermissionInspectorDestination)

fun NavGraphBuilder.permissionInspectorScreen(
    onBack: () -> Unit,
    onAppSettings: (String) -> Boolean,
    onSpecialSettings: (SpecialAccess) -> Boolean
) {
    composable<AppSecurityDestination> {
        InspectorRoute(onBack, onAppSettings, onSpecialSettings, securityReview = true)
    }
    composable<SpecialAccessDestination> {
        var failed by rememberSaveable { mutableStateOf(false) }
        SpecialAccessGallery(failed, onBack) { failed = !onSpecialSettings(it) }
    }
    composable<PermissionInspectorDestination> {
        InspectorRoute(onBack, onAppSettings, onSpecialSettings)
    }
    composable<AccessReviewDestination> { entry ->
        val review = entry.toRoute<AccessReviewDestination>()
        InspectorRoute(onBack, onAppSettings, onSpecialSettings, review)
    }
}

@Composable
private fun InspectorRoute(
    onBack: () -> Unit,
    onAppSettings: (String) -> Boolean,
    onSpecialSettings: (SpecialAccess) -> Boolean,
    review: AccessReviewDestination? = null,
    securityReview: Boolean = false
) {
    val initial = PermissionCluster.entries.firstOrNull { it.name == review?.cluster }
    var specialOnly by rememberSaveable {
        mutableStateOf(review != null && review.cluster == null)
    }
    val viewModel: PermissionInspectorViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var settingsFailed by rememberSaveable { mutableStateOf(false) }
    var returningFromSettings by rememberSaveable { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (returningFromSettings) {
            returningFromSettings = false
            viewModel.refresh()
        }
    }
    val openApp: (String) -> Unit = {
        returningFromSettings = onAppSettings(it)
        settingsFailed = !returningFromSettings
    }
    val openAccess: (SpecialAccess) -> Unit = {
        returningFromSettings = onSpecialSettings(it)
        settingsFailed = !returningFromSettings
    }
    if (securityReview) {
        AppSecurityPage(state, settingsFailed, onBack, viewModel::refresh, openApp, openAccess)
        return
    }
    val back: () -> Unit = {
        settingsFailed = false
        if (state.fromGroup) {
            viewModel.select(null)
        } else if (state.focusedCluster != null) {
            viewModel.focus(null)
        } else if (state.selectedPackage != null) {
            viewModel.select(null)
        } else {
            onBack()
        }
    }
    BackHandler(enabled = state.selectedPackage != null, onBack = back)
    PermissionInspectorScreen(
        state.copy(enabledSpecialAccessOnly = specialOnly || state.enabledSpecialAccessOnly),
        settingsFailed,
        back, viewModel::refresh,
        openApp,
        openAccess,
        onSearch = viewModel::search,
        onFilter = {
            specialOnly = false
            viewModel.filter(it)
        },
        initialCluster = initial,
        onSelect = viewModel::select,
        onCluster = {
            settingsFailed = false
            viewModel.focus(it)
        },
        onOpenGrant = viewModel::openGrant,
        clearFailure = { settingsFailed = false }
    )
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
    onRetryOverview: () -> Unit = onUpdateOverview,
    onOpenGrant: (String, PermissionCluster) -> Unit = { name, cluster ->
        onSelect(name)
        onCluster(cluster)
    },
    initialCluster: PermissionCluster? = null,
    clearFailure: () -> Unit = {}
) {
    var groups by rememberSaveable { mutableStateOf(initialCluster != null) }
    var special by rememberSaveable { mutableStateOf(false) }
    val list = rememberLazyListState()
    val groupsList = rememberLazyListState()
    var group by rememberSaveable { mutableStateOf(initialCluster ?: PermissionCluster.CAMERA) }
    val selected = state.report?.apps?.firstOrNull { it.packageName == state.selectedPackage }
    val page = when {
        selected != null -> InspectorPage.App(
            selected,
            state.focusedCluster?.takeIf { it in selected.observedClusters }
        )

        groups -> InspectorPage.Groups

        special -> InspectorPage.SpecialAccess

        else -> InspectorPage.Overview
    }
    val closeGroups: () -> Unit = {
        if (initialCluster != null) onBack() else groups = false
    }
    BackHandler(enabled = selected == null && (groups || special)) {
        clearFailure()
        if (groups) closeGroups() else special = false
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
                state, closeGroups, onRefresh, onSearch, onOpenGrant,
                group, { group = it }, groupsList, assessment, onUpdateOverview, onRetryOverview
            )

            InspectorPage.SpecialAccess -> SpecialAccessGallery(
                settingsFailed,
                {
                    clearFailure()
                    special = false
                },
                onSpecialSettings
            )

            InspectorPage.Overview -> PermissionAppOverview(
                state, settingsFailed, onBack, onRefresh, onSearch, onFilter, onSelect,
                list = list, onGroups = { groups = true }, onSpecial = { special = true },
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
    SecureXPage(stringResource(R.string.device_permissions_page), onBack) {
        PermissionAppIdentity(selected)
        if (state.busy) SecureXWorkIndicator(stringResource(R.string.inspector_busy))
        if (state.failed) SecureXNote(SecureXIcons.Alert, stringResource(R.string.inspector_failed))
        val grants = selected.grantedClusters.sortedBy { it.ordinal }
        SecureXSectionTitle(stringResource(R.string.grants_only))
        if (grants.isEmpty()) {
            SecureXScopeCaption(Art.drawable.sx_solar_info, stringResource(R.string.grants_empty))
        } else {
            SecureXListGroup {
                grants.forEachIndexed { index, permission ->
                    if (index > 0) SecureXListDivider()
                    SecureXNavRow(
                        permission.galleryIcon,
                        stringResource(permission.titleRes),
                        onClick = { onCluster(permission) },
                        tone = Tone.INFO,
                        compact = true
                    )
                }
            }
        }
        val unknown = selected.unknownGrantClusters - selected.grantedClusters
        if (unknown.isNotEmpty()) {
            val names = unknown.sortedBy { it.ordinal }.map { stringResource(it.titleRes) }
            SecureXScopeCaption(
                Art.drawable.sx_solar_question,
                stringResource(R.string.grants_unknown, names.joinToString(" · "))
            )
        }
        SecureXPrimaryButton(
            stringResource(
                R.string.gallery_open_app_settings,
                selected.displayName ?: stringResource(R.string.consumer_app)
            ),
            { onAppSettings(selected.packageName) },
            enabled = !state.busy,
            icon = SecureXIcons.External
        )
        if (settingsFailed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(UiR.string.health_settings_failed)
            )
        }
        SecureXSectionTitle(stringResource(R.string.gallery_app_information))
        AppAccessDetails(selected, selected.packageName in state.newlyVisible)
        if (state.report?.incomplete == true) CompactPermissionScope()
        SecureXSecondaryButton(
            stringResource(R.string.inspector_refresh),
            onRefresh,
            enabled = !state.busy,
            icon = Art.drawable.sx_solar_refresh
        )
    }
}

internal val InspectedApp.observedClusters: Set<PermissionCluster>
    get() = grantedClusters + requestedClusters + unknownGrantClusters

internal fun InspectedApp.status(cluster: PermissionCluster): Int = when {
    cluster in grantedClusters -> R.string.gallery_permission_granted
    cluster in unknownGrantClusters -> R.string.access_unknown
    cluster in requestedClusters -> R.string.access_requested
    else -> R.string.access_unknown
}
