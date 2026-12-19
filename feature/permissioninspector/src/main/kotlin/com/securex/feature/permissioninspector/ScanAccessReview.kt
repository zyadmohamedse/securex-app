package com.securex.feature.permissioninspector

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.AppInspection
import com.securex.core.model.PermissionCluster

/** A separate session view. Saved counts cannot identify an app or prove enabled access. */
@Composable
fun ScanAccessReview(onApps: () -> Unit, onReview: (AccessReviewDestination) -> Unit) {
    val viewModel: PermissionInspectorViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    AccessReviewContent(state.report, onApps, onReview)
}

internal fun AppInspection.grantCounts() = PermissionCluster.entries.mapNotNull { cluster ->
    val count = apps.count { cluster in it.grantedClusters }
    if (count == 0) null else cluster to count
}.sortedByDescending { it.second }

@Composable
internal fun AccessReviewContent(
    report: AppInspection?,
    onApps: () -> Unit,
    onReview: (AccessReviewDestination) -> Unit
) {
    val grants = remember(report) { report?.grantCounts().orEmpty() }
    val special = remember(report) {
        report?.apps.orEmpty().count { it.reportedEnabledSpecialAccess.isNotEmpty() }
    }
    val large = LocalDensity.current.fontScale > 1.3f
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SecureXSectionTitle(stringResource(R.string.scan_access_title))
        if (report != null) {
            SecureXScopeCaption(
                SecureXIcons.Info,
                stringResource(
                    if (report.incomplete) {
                        R.string.scan_access_partial
                    } else {
                        R.string.scan_access_scope
                    }
                )
            )
        }
        SecureXListGroup {
            if (special > 0) {
                SecureXNavRow(
                    Art.drawable.sx_solar_key,
                    stringResource(R.string.scan_access_enabled),
                    supporting = if (large) accessLabel(special) else null,
                    trailing = { if (!large) AccessCount(special) },
                    tone = Tone.INFO,
                    onClick = { onReview(AccessReviewDestination()) }
                )
                SecureXListDivider()
            }
            grants.take(if (expanded) grants.size else 2).forEach { (cluster, count) ->
                SecureXNavRow(
                    cluster.galleryIcon,
                    stringResource(cluster.titleRes),
                    supporting = if (large) accessLabel(count) else null,
                    trailing = { if (!large) AccessCount(count) },
                    onClick = { onReview(AccessReviewDestination(cluster.name)) },
                    compact = true
                )
                SecureXListDivider()
            }
            if (grants.size > 2) {
                TextButton(onClick = { expanded = !expanded }) {
                    Text(stringResource(if (expanded) R.string.scan_less else R.string.scan_more))
                }
                SecureXListDivider()
            }
            SecureXNavRow(
                Art.drawable.sx_solar_apps,
                stringResource(R.string.scan_access_all),
                supporting = stringResource(
                    if (report == null) {
                        R.string.scan_access_refresh
                    } else {
                        R.string.scan_access_reason
                    }
                ),
                onClick = onApps,
                tone = Tone.INFO
            )
        }
    }
}

@Composable
private fun accessLabel(count: Int) =
    stringResource(R.string.scan_access_count, secureXNumber(count))

@Composable
private fun AccessCount(count: Int) {
    val colors = SecureXTheme.colors
    val label = accessLabel(count)
    Text(
        secureXNumber(count),
        Modifier.background(colors.sky, SecureXShapes.control)
            .padding(horizontal = 11.dp, vertical = 5.dp)
            .clearAndSetSemantics { contentDescription = label },
        style = MaterialTheme.typography.labelLarge,
        color = colors.blueText
    )
}
