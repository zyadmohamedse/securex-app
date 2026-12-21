package com.securex.feature.permissioninspector

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXLazyPage
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSegment
import com.securex.core.designsystem.component.SecureXSegments
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.model.InspectedApp
import com.securex.core.model.PermissionCluster
import com.securex.core.model.SpecialAccess
import com.securex.core.ui.InstalledAppIcon
import com.securex.core.ui.R as UiR
import com.securex.core.ui.health.HealthUiState

@Composable
internal fun PermissionAppOverview(
    state: InspectorUiState,
    settingsFailed: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSearch: (String) -> Unit,
    onFilter: (Boolean) -> Unit,
    onSelect: (String) -> Unit,
    onGroups: () -> Unit,
    onSpecial: () -> Unit,
    list: LazyListState,
    assessment: HealthUiState?,
    onUpdateOverview: () -> Unit,
    onRetryOverview: () -> Unit
) {
    val report = state.report
    val enabledCount = state.appsWithReportedSpecialAccess().size
    val refreshEnabled = !state.busy && assessment?.busy != true
    SecureXLazyPage(
        stringResource(R.string.device_permissions_page),
        onBack,
        itemSpacing = 8.dp,
        listState = list
    ) {
        if (report == null) {
            item {
                SecureXDevicePanel(
                    stringResource(R.string.access_by_app),
                    stringResource(R.string.gallery_visible_scope),
                    symbol = Art.drawable.sx_solar_apps
                ) {
                    SecureXPrimaryButton(
                        stringResource(R.string.inspector_refresh),
                        onRefresh,
                        enabled = refreshEnabled,
                        icon = Art.drawable.sx_solar_refresh,
                        containerColor = SecureXTheme.colors.gold,
                        contentColor = SecureXTheme.colors.onGold
                    )
                }
            }
        } else {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.inspector_count, report.apps.size),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        color = SecureXTheme.colors.ink
                    )
                    RefreshAppList(refreshEnabled, onRefresh)
                }
            }
        }
        item {
            SecureXListGroup {
                SecureXNavRow(
                    Art.drawable.sx_solar_camera,
                    stringResource(R.string.gallery_apps_groups),
                    compact = true,
                    onClick = onGroups,
                    tone = Tone.INFO
                )
                SecureXListDivider()
                SecureXNavRow(
                    Art.drawable.sx_solar_profile,
                    stringResource(R.string.gallery_special_title),
                    compact = true,
                    onClick = onSpecial,
                    tone = Tone.BRAND
                )
            }
        }
        if (state.busy) {
            item {
                SecureXScopeCaption(SecureXIcons.Apps, stringResource(R.string.inspector_busy))
            }
        }
        if (state.failed || settingsFailed) {
            item {
                SecureXNote(
                    SecureXIcons.Alert,
                    stringResource(
                        if (state.failed) {
                            R.string.inspector_failed
                        } else {
                            UiR.string.health_settings_failed
                        }
                    )
                )
            }
        }
        if (report != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppSearchField(state.query, onSearch)
                    SecureXSegments(
                        listOf(
                            SecureXSegment(stringResource(R.string.gallery_apps_all)),
                            SecureXSegment(stringResource(R.string.gallery_apps_special_enabled))
                        ),
                        selected = if (state.enabledSpecialAccessOnly) 1 else 0,
                        onSelect = { onFilter(it == 1) },
                        galleryStyle = false
                    )
                    InspectorScope(report.incomplete)
                }
            }
            val apps = state.visibleApps()
            if (apps.isEmpty()) {
                item {
                    SecureXScopeCaption(
                        SecureXIcons.Apps,
                        stringResource(
                            when {
                                report.apps.isEmpty() -> R.string.inspector_empty

                                state.enabledSpecialAccessOnly && enabledCount == 0 -> {
                                    R.string.gallery_apps_special_empty
                                }

                                else -> R.string.gallery_apps_no_match
                            }
                        )
                    )
                }
            }
            items(apps) { app ->
                PermissionAppListRow(app) { onSelect(app.packageName) }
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
internal fun PermissionAppListRow(
    app: InspectedApp,
    group: PermissionCluster? = null,
    onClick: () -> Unit
) {
    val colors = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().heightIn(min = 54.dp)
            .clickable(
                role = Role.Button,
                onClick = onClick
            ).padding(horizontal = 2.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        InstalledAppIcon(app.packageName, Modifier.size(32.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(app.displayName ?: app.packageName, style = MaterialTheme.typography.titleSmall)
            if (app.reportedEnabledSpecialAccess.isNotEmpty()) {
                val labels = app.reportedEnabledSpecialAccess.sortedBy { it.ordinal }
                    .map { stringResource(it.titleRes) }.joinToString(" · ")
                Text(
                    stringResource(R.string.gallery_app_reported_access, labels),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink
                )
            }
            if (group != null) {
                Text(
                    stringResource(
                        R.string.gallery_permission_title,
                        stringResource(group.titleRes)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            } else {
                val grants = app.grantedClusters.sortedBy { it.ordinal }
                val summary = grants.take(2).map { stringResource(it.titleRes) }.joinToString(" · ")
                val label = when {
                    grants.isEmpty() -> stringResource(R.string.grants_empty)

                    grants.size <= 2 -> stringResource(R.string.grants_summary, summary)

                    else -> stringResource(
                        R.string.grants_more,
                        stringResource(R.string.grants_summary, summary),
                        com.securex.core.designsystem.component.secureXNumber(grants.size - 2)
                    )
                }
                Text(label, style = MaterialTheme.typography.bodySmall, color = colors.muted)
            }
        }
        Icon(
            painterResource(SecureXIcons.ChevronForward),
            null,
            Modifier.size(15.dp),
            tint = colors.muted
        )
    }
    HorizontalDivider(color = colors.line)
}

@Composable
internal fun PermissionAppIdentity(app: InspectedApp, centered: Boolean = false) {
    val colors = SecureXTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(vertical = if (centered) 0.dp else 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            12.dp,
            if (centered) Alignment.CenterHorizontally else Alignment.Start
        )
    ) {
        InstalledAppIcon(
            app.packageName,
            Modifier.size(58.dp).background(colors.mint, SecureXShapes.card)
        )
        Text(app.displayName ?: app.packageName, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
internal fun SpecialAccessGallery(
    settingsFailed: Boolean,
    onBack: () -> Unit,
    onSettings: (SpecialAccess) -> Unit
) {
    SecureXPage(stringResource(R.string.gallery_special_title), onBack) {
        SecureXDevicePanel(
            stringResource(R.string.gallery_special_heading),
            stringResource(R.string.gallery_special_intro),
            symbol = Art.drawable.sx_solar_profile,
            tint = ToolTint.MESSAGE
        )
        if (settingsFailed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(UiR.string.health_settings_failed)
            )
        }
        SecureXListGroup {
            val options = listOf(
                Triple(
                    SpecialAccess.ACCESSIBILITY,
                    Art.drawable.sx_solar_eye,
                    R.string.gallery_accessibility
                ),
                Triple(
                    SpecialAccess.NOTIFICATION_LISTENER,
                    Art.drawable.sx_solar_bell,
                    R.string.gallery_notification_scope
                ),
                Triple(
                    SpecialAccess.DEVICE_ADMIN,
                    Art.drawable.sx_solar_profile,
                    R.string.access_admin
                ),
                Triple(
                    SpecialAccess.OVERLAY,
                    Art.drawable.sx_solar_layers,
                    R.string.access_overlay
                ),
                Triple(
                    SpecialAccess.INSTALL_UNKNOWN_APPS,
                    Art.drawable.sx_solar_box,
                    R.string.access_unknown_apps
                )
            )
            options.forEachIndexed { index, (access, icon, purpose) ->
                if (index > 0) SecureXListDivider()
                SecureXNavRow(
                    icon,
                    stringResource(access.titleRes),
                    supporting = stringResource(purpose),
                    tone = listOf(
                        Tone.INFO,
                        Tone.CAUTION,
                        Tone.BRAND,
                        Tone.POSITIVE,
                        Tone.INFO
                    )[index],
                    onClick = {
                        onSettings(access)
                    },
                    compact = true,
                    endIcon = SecureXIcons.External
                )
            }
        }
        SecureXScopeCaption(
            Art.drawable.sx_solar_info,
            stringResource(R.string.gallery_special_scope)
        )
    }
}

@Composable
internal fun CompactPermissionScope() {
    SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.inspector_scope))
}

internal val PermissionCluster.galleryIcon: Int
    get() = when (this) {
        PermissionCluster.CAMERA -> Art.drawable.sx_solar_camera
        PermissionCluster.MICROPHONE -> Art.drawable.sx_solar_mic
        PermissionCluster.LOCATION -> Art.drawable.sx_solar_location
        PermissionCluster.CONTACTS -> Art.drawable.sx_solar_contacts
        PermissionCluster.CALENDAR -> Art.drawable.sx_solar_calendar
        PermissionCluster.MESSAGES -> Art.drawable.sx_solar_chat
        PermissionCluster.PHONE -> Art.drawable.sx_solar_phone
        PermissionCluster.MEDIA -> Art.drawable.sx_solar_media
        PermissionCluster.NOTIFICATIONS -> Art.drawable.sx_solar_bell
        PermissionCluster.NEARBY -> Art.drawable.sx_solar_network
        PermissionCluster.CALL_LOG -> Art.drawable.sx_solar_phone
        PermissionCluster.ACTIVITY -> Art.drawable.sx_solar_profile
        PermissionCluster.SENSORS -> Art.drawable.sx_solar_tuning
        PermissionCluster.PHOTOS -> Art.drawable.sx_solar_media
        PermissionCluster.AUDIO -> Art.drawable.sx_solar_mic
    }
