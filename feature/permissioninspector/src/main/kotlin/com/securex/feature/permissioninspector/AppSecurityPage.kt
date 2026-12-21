package com.securex.feature.permissioninspector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXLazyPage
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.SecureXWorkIndicator
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.AppSecurityReview
import com.securex.core.domain.health.securityReviews
import com.securex.core.model.AppInspection
import com.securex.core.model.SpecialAccess
import com.securex.core.ui.InstalledAppIcon
import com.securex.core.ui.R as UiR
import java.text.DateFormat
import java.util.Date

@Composable
fun AppSecuritySummary(checkedAt: Long, onOpen: () -> Unit) {
    val viewModel: PermissionInspectorViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    AppSecurityLink(state.report, checkedAt, onOpen)
}

@Composable
internal fun AppSecurityLink(report: AppInspection?, checkedAt: Long, onOpen: () -> Unit) {
    // An earlier inspection cannot describe this assessment. Never reconstruct apps from counts.
    val current = report?.takeIf { (it.observedAtMillis ?: Long.MIN_VALUE) >= checkedAt }
    val reviews = remember(current) { current?.securityReviews() }
    SecureXNavRow(
        Art.drawable.sx_solar_apps,
        stringResource(R.string.security_apps),
        supporting = when {
            reviews == null -> stringResource(R.string.security_session_missing)
            reviews.isEmpty() -> stringResource(R.string.security_no_matches)
            else -> stringResource(R.string.security_count, secureXNumber(reviews.size))
        },
        tone = Tone.INFO,
        onClick = onOpen
    )
}

@Composable
internal fun AppSecurityPage(
    state: InspectorUiState,
    settingsFailed: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onApp: (String) -> Unit,
    onAccess: (SpecialAccess) -> Unit
) {
    val report = state.report
    val reviews = remember(report) { report?.securityReviews().orEmpty() }
    val list = rememberLazyListState()
    LaunchedEffect(state.failed, settingsFailed) {
        if (state.failed || settingsFailed) list.scrollToItem(0)
    }
    SecureXLazyPage(stringResource(R.string.security_apps), onBack, listState = list) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (state.busy) SecureXWorkIndicator(stringResource(R.string.inspector_busy))
                if (state.failed || settingsFailed) {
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
                if (report != null) {
                    val locale = LocalConfiguration.current.locales[0]
                    val time = report.observedAtMillis?.let {
                        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, locale)
                            .format(Date(it))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(
                                    R.string.security_checked,
                                    secureXNumber(report.apps.size)
                                ),
                                style = MaterialTheme.typography.labelLarge
                            )
                            if (time != null) {
                                Text(
                                    time,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecureXTheme.colors.muted
                                )
                            }
                        }
                        RefreshAppList(!state.busy, onRefresh)
                    }
                    if (report.incomplete) {
                        SecureXScopeCaption(
                            SecureXIcons.Info,
                            stringResource(R.string.scan_access_partial)
                        )
                    }
                }
                if (reviews.isNotEmpty() || report == null) {
                    SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.security_scope))
                }
                if (report == null) {
                    SecureXSecondaryButton(
                        stringResource(R.string.inspector_refresh),
                        onRefresh,
                        enabled = !state.busy
                    )
                } else if (reviews.isEmpty() && !state.busy && !state.failed) {
                    Text(stringResource(R.string.security_no_matches))
                }
            }
        }
        items(reviews) { review ->
            ReviewActions(review, !state.busy, onApp, onAccess)
        }
    }
}

@Composable
private fun ReviewActions(
    review: AppSecurityReview,
    enabled: Boolean,
    onApp: (String) -> Unit,
    onAccess: (SpecialAccess) -> Unit
) {
    val app = review.app
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InstalledAppIcon(app.packageName)
            Column(Modifier.weight(1f)) {
                Text(
                    app.displayName ?: app.packageName,
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleMedium
                )
                if (app.displayName != null) {
                    Text(
                        app.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = SecureXTheme.colors.muted
                    )
                }
            }
        }
        SecureXListGroup {
            review.access.forEachIndexed { index, access ->
                val (icon, advice) = when (access) {
                    SpecialAccess.ACCESSIBILITY ->
                        Art.drawable.sx_solar_eye to
                            R.string.security_accessibility

                    SpecialAccess.NOTIFICATION_LISTENER ->
                        Art.drawable.sx_solar_bell to
                            R.string.security_listener

                    SpecialAccess.DEVICE_ADMIN ->
                        Art.drawable.sx_solar_profile to
                            R.string.security_admin

                    else -> return@forEachIndexed
                }
                if (index > 0) SecureXListDivider()
                SecureXNavRow(
                    icon,
                    stringResource(access.titleRes),
                    supporting = stringResource(advice),
                    enabled = enabled,
                    endIcon = SecureXIcons.External,
                    onClick = { onAccess(access) }
                )
            }
            if (app.reportedDebuggableBuild) {
                if (review.access.isNotEmpty()) SecureXListDivider()
                SecureXNavRow(
                    Art.drawable.sx_solar_tuning,
                    stringResource(R.string.security_debug),
                    supporting = stringResource(R.string.security_debug_advice),
                    enabled = enabled,
                    endIcon = SecureXIcons.External,
                    onClick = { onApp(app.packageName) }
                )
            }
        }
    }
}
