package com.securex.feature.wifianalyzer
import androidx.compose.runtime.Composable
import com.securex.core.ui.health.HealthUiState
/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderWifianalyzerAudit(
    name: String,
    state: HealthUiState = HealthUiState(
        loading = name == "network-loading",
        readFailed =
            name == "network-error"
    )
) {
    WifiAnalyzerScreen(
        state,
        name == "network-settings-error",
        null,
        {},
        {},
        {},
        {}
    )
}
