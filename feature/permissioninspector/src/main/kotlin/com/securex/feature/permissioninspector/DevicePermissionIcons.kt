package com.securex.feature.permissioninspector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.domain.health.AppInspector
import com.securex.core.ui.InstalledAppIcon
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class DevicePermissionIconsViewModel @Inject constructor(inspector: AppInspector) :
    ViewModel() {
    val inspection = inspector.latest
}

/** Uses the existing in-process report. Composing the Device tab does not read inventory. */
@Composable
fun DevicePermissionIcons() {
    val viewModel: DevicePermissionIconsViewModel = hiltViewModel()
    val report by viewModel.inspection.collectAsStateWithLifecycle()
    val observedApps = report?.apps.orEmpty().asSequence()
        .filter { it.grantedClusters.isNotEmpty() }
        .take(4)
        .toList()
    if (observedApps.isEmpty()) return
    FlowRow(
        maxItemsInEachRow = 4,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        observedApps.forEach {
            InstalledAppIcon(it.packageName, Modifier.size(28.dp), showFallback = false)
        }
    }
}
