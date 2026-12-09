package com.securex.feature.wifianalyzer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.securex.core.designsystem.component.LocalSecureXCompactPage
import com.securex.core.designsystem.component.LocalSecureXWorkspaceHeader
import com.securex.core.designsystem.theme.SecureXNetworkTheme
import com.securex.core.domain.network.FirewallState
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
    if (name == "network-overview") {
        SecureXNetworkTheme {
            CompositionLocalProvider(
                LocalSecureXWorkspaceHeader provides { NetworkGalleryHeader(NetworkPanel.HUB, {}) },
                LocalSecureXCompactPage provides true
            ) {
                NetworkHubScreen(
                    state = state,
                    session = NetworkTestSession(),
                    firewall = FirewallState(),
                    onBack = null,
                    onApps = {},
                    onActivity = {},
                    onScan = {},
                    onAdditional = {},
                    onSettings = {},
                    onIssue = {},
                    link = NetworkLinkDetails()
                )
            }
        }
        return
    }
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
