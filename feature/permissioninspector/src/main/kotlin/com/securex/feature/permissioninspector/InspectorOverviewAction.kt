package com.securex.feature.permissioninspector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXScopeCaption
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.ui.health.HealthCoverageStrip
import com.securex.core.ui.health.HealthUiState

/** Explicit saved-assessment action, separate from the transient app inspection report. */
@Composable
internal fun InspectorOverviewAction(
    state: HealthUiState,
    inspectionBusy: Boolean,
    onUpdate: () -> Unit,
    onRetry: () -> Unit
) {
    var showFeedback by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SecureXScopeCaption(SecureXIcons.Info, stringResource(R.string.inspector_overview_scope))
        SecureXSecondaryButton(
            stringResource(
                when {
                    state.busy -> R.string.inspector_overview_working
                    state.failed -> R.string.inspector_overview_retry
                    else -> R.string.inspector_overview_update
                }
            ),
            {
                showFeedback = true
                if (state.failed) onRetry() else onUpdate()
            },
            enabled = !inspectionBusy && !state.busy && !state.loading
        )
        if (!state.busy && !state.failed && showFeedback) HealthCoverageStrip(state)
    }
}
