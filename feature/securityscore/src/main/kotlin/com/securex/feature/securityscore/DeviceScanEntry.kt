package com.securex.feature.securityscore

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXLeadAction
import com.securex.core.ui.R as HealthR
import com.securex.core.ui.health.HealthUiState
import com.securex.core.ui.health.failureMessageRes

@Composable
internal fun DeviceReading(state: HealthUiState, onRefresh: () -> Unit, onRetry: () -> Unit) {
    if (state.failed) {
        SecureXDevicePanel(
            stringResource(state.failureMessageRes),
            artwork = Art.drawable.sx_art_error
        ) {
            SecureXLeadAction(
                stringResource(HealthR.string.health_retry),
                onRetry,
                Modifier.fillMaxWidth(),
                Art.drawable.sx_solar_refresh
            )
        }
        return
    }
    SecureXDevicePanel(
        stringResource(R.string.device_scan_title),
        stringResource(R.string.device_assessment_scope),
        artwork = Art.drawable.sx_art_phone
    ) {
        SecureXLeadAction(
            stringResource(R.string.device_start_scan),
            onRefresh,
            Modifier.fillMaxWidth(),
            Art.drawable.sx_solar_device_selected
        )
    }
}
