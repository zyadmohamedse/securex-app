package com.securex.feature.permissioninspector

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXGalleryPage
import com.securex.core.designsystem.component.SecureXLazyGalleryPage
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXSegment
import com.securex.core.designsystem.component.SecureXSegments
import com.securex.core.designsystem.component.SecureXTextField
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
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
    assessment: HealthUiState?,
    onUpdateOverview: () -> Unit,
    onRetryOverview: () -> Unit
) {
    val report = state.report
    val enabledCount = state.appsWithReportedSpecialAccess().size
    val refreshEnabled = !state.busy && assessment?.busy != true
    SecureXLazyGalleryPage(
        stringResource(R.string.device_permissions_page),
        onBack,
        itemSpacing = 0.dp,
        footer = {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp)) {
                SecureXSecondaryButton(
                    stringResource(
                        if (report ==
                            null
                        ) {
                            R.string.inspector_refresh
                        } else {
                            R.string.device_permissions_refresh
                        }
                    ),
                    onRefresh,
                    enabled = refreshEnabled,
                    icon = SecureXIcons.Retry
                )
            }
        }
    ) {
        if (report != null) {
            item {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(vertical = 15.dp)) {
                    PermissionCount(
                        report.apps.size,
                        R.string.gallery_apps_visible,
                        Modifier.weight(1f)
                    )
                    VerticalDivider(
                        Modifier.fillMaxHeight().padding(vertical = 4.dp),
                        color = SecureXTheme.colors.line
                    )
                    PermissionCount(
                        enabledCount,
                        R.string.gallery_apps_special_enabled,
                        Modifier.weight(1f)
                    )
                }
                HorizontalDivider(color = SecureXTheme.colors.line)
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
                val search = stringResource(R.string.inspector_search)
                Column(
                    Modifier.padding(vertical = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    SecureXTextField(
                        state.query,
                        onSearch,
                        search,
                        placeholder = search,
                        showLabel = false,
                        leadingIcon = SecureXIcons.Search
                    )
                    SecureXSegments(
                        listOf(
                            SecureXSegment(stringResource(R.string.gallery_apps_all)),
                            SecureXSegment(stringResource(R.string.gallery_apps_special_enabled))
                        ),
                        selected = if (state.enabledSpecialAccessOnly) 1 else 0,
                        onSelect = { onFilter(it == 1) },
                        galleryStyle = true
                    )
                    Text(
                        stringResource(R.string.gallery_apps_access_explanation),
                        style = MaterialTheme.typography.bodySmall,
                        color = SecureXTheme.colors.muted
                    )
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
        item {
            Column(
                Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (report != null) {
                    if (report.incomplete) {
                        CompactPermissionScope()
                    } else {
                        SecureXScopeCaption(
                            SecureXIcons.Eye,
                            stringResource(R.string.gallery_visible_scope)
                        )
                    }
                }
                SecureXListGroup {
                    SecureXNavRow(
                        SecureXIcons.List,
                        stringResource(R.string.gallery_apps_groups),
                        compact = true,
                        plainIcon = true,
                        onClick = onGroups
                    )
                    SecureXListDivider()
                    SecureXNavRow(
                        SecureXIcons.Eye,
                        stringResource(R.string.gallery_special_title),
                        compact = true,
                        plainIcon = true,
                        onClick = onSpecial
                    )
                }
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
private fun PermissionCount(count: Int, label: Int, modifier: Modifier) {
    val colors = SecureXTheme.colors
    Column(modifier.padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            secureXNumber(count),
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 46.sp,
                lineHeight = 52.sp
            ),
            color = colors.ink
        )
        Text(
            stringResource(label),
            style = MaterialTheme.typography.labelMedium,
            color = colors.ink
        )
    }
}

@Composable
private fun PermissionAppListRow(app: InspectedApp, onClick: () -> Unit) {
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
            if (app.grantedClusters.isNotEmpty()) {
                Text(
                    app.grantedClusters.sortedBy {
                        it.ordinal
                    }.take(2).map { stringResource(it.titleRes) }
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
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
internal fun PermissionAppHeader(app: InspectedApp) {
    val colors = SecureXTheme.colors
    SecureXCard(contentPadding = 16.dp) {
        PermissionAppIdentity(app, centered = true)
        if (app.grantedClusters.isNotEmpty()) {
            val grants = app.grantedClusters.sortedBy { it.ordinal }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (grants.size == 2 && maxWidth >= 252.dp &&
                    LocalDensity.current.fontScale <= 1.3f
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        Canvas(Modifier.fillMaxWidth().height(35.dp)) {
                            val middle = size.width * .5f
                            val width = 1.5.dp.toPx()
                            drawLine(
                                colors.line,
                                Offset(middle, 0f),
                                Offset(middle, size.height / 2),
                                width
                            )
                            drawLine(
                                colors.line,
                                Offset(middle / 2, size.height / 2),
                                Offset(middle * 1.5f, size.height / 2),
                                width
                            )
                            listOf(middle / 2, middle * 1.5f).forEach { x ->
                                drawLine(
                                    colors.line,
                                    Offset(x, size.height / 2),
                                    Offset(x, size.height),
                                    width
                                )
                            }
                        }
                        Row {
                            grants.forEach { grant ->
                                PermissionGrantMark(grant, Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        grants.forEach { PermissionGrantMark(it) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionGrantMark(grant: PermissionCluster, modifier: Modifier = Modifier) {
    val colors = SecureXTheme.colors
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(painterResource(grant.galleryIcon), null, Modifier.size(22.dp), tint = colors.ink)
        Text(stringResource(grant.titleRes), style = MaterialTheme.typography.labelMedium)
        Text(
            stringResource(R.string.gallery_permission_granted),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted
        )
    }
}

@Composable
internal fun SpecialAccessGallery(
    settingsFailed: Boolean,
    onBack: () -> Unit,
    onSettings: (SpecialAccess) -> Unit
) {
    SecureXGalleryPage(
        stringResource(R.string.gallery_special_title),
        onBack,
        separateBackRow = true
    ) {
        Column(
            Modifier.padding(top = 15.dp, bottom = 9.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                stringResource(R.string.gallery_special_heading),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                stringResource(R.string.gallery_special_intro),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted
            )
        }
        SecureXListGroup(framed = false) {
            val options = listOf(
                SpecialAccess.ACCESSIBILITY to SecureXIcons.Eye,
                SpecialAccess.NOTIFICATION_LISTENER to SecureXIcons.Message,
                SpecialAccess.DEVICE_ADMIN to SecureXIcons.Shield,
                SpecialAccess.OVERLAY to SecureXIcons.Layers,
                SpecialAccess.INSTALL_UNKNOWN_APPS to SecureXIcons.Box
            )
            options.forEachIndexed { index, (access, icon) ->
                if (index > 0) SecureXListDivider()
                SecureXNavRow(
                    icon,
                    stringResource(
                        if (access ==
                            SpecialAccess.ACCESSIBILITY
                        ) {
                            R.string.gallery_accessibility
                        } else {
                            access.titleRes
                        }
                    ),
                    supporting = when (access) {
                        SpecialAccess.ACCESSIBILITY -> stringResource(access.titleRes)

                        SpecialAccess.NOTIFICATION_LISTENER -> stringResource(
                            R.string.gallery_notification_scope
                        )

                        SpecialAccess.DEVICE_ADMIN -> stringResource(R.string.gallery_admin_scope)

                        else -> null
                    },
                    onClick = { onSettings(access) },
                    compact = true,
                    plainIcon = true,
                    endIcon = SecureXIcons.External
                )
            }
        }
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.gallery_special_scope))
        if (settingsFailed) {
            SecureXNote(
                SecureXIcons.Alert,
                stringResource(UiR.string.health_settings_failed)
            )
        }
    }
}

@Composable
internal fun CompactPermissionScope() {
    SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.inspector_scope))
}

internal val PermissionCluster.galleryIcon: Int
    get() = when (this) {
        PermissionCluster.CAMERA -> SecureXIcons.Camera
        PermissionCluster.MICROPHONE -> SecureXIcons.Microphone
        PermissionCluster.LOCATION -> SecureXIcons.Location
        PermissionCluster.CONTACTS -> SecureXIcons.Contacts
        PermissionCluster.CALENDAR -> SecureXIcons.Calendar
        PermissionCluster.MESSAGES -> SecureXIcons.Message
        PermissionCluster.PHONE -> SecureXIcons.Phone
        PermissionCluster.MEDIA -> SecureXIcons.Media
    }
