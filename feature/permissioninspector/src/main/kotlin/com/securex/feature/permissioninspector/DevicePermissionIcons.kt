package com.securex.feature.permissioninspector

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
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
        .take(3)
        .toList()
    if (LocalDensity.current.fontScale > 1.2f) return
    if (observedApps.isEmpty()) {
        PermissionExamples()
        return
    }
    FlowRow(
        maxItemsInEachRow = 4,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        observedApps.forEach {
            InstalledAppIcon(it.packageName, Modifier.size(28.dp), showFallback = false)
        }
    }
}

@Composable
fun PermissionExamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        listOf(
            Art.drawable.sx_solar_camera to Tone.INFO,
            Art.drawable.sx_solar_chat to Tone.POSITIVE,
            Art.drawable.sx_solar_letter to Tone.BRAND
        ).forEach { (icon, tone) ->
            val pair = tone.colors()
            Icon(
                painterResource(icon),
                null,
                Modifier.size(23.dp).background(pair.container, CircleShape).padding(4.dp),
                tint = pair.accent
            )
        }
    }
}
