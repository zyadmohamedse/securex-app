package com.securex.feature.wifianalyzer

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.domain.health.NetworkPrivacyAdvice
import com.securex.core.domain.health.networkPrivacyReview
import com.securex.core.ui.health.HealthUiState

/** Saved observations only. Opening a guide or Android settings never changes the reading. */
@Composable
internal fun NetworkPrivacyPanel(
    state: HealthUiState,
    onSettings: (() -> Unit)?,
    onPrivateDnsGuide: (() -> Unit)?
) {
    if (state.failed || state.loading || state.busy || state.snapshot == null) return
    val advice = networkPrivacyReview(state.networkChecks())
    if (advice.isEmpty()) return
    SecureXListGroup {
        advice.forEachIndexed { index, item ->
            if (index > 0) SecureXListDivider()
            when (item) {
                NetworkPrivacyAdvice.REVIEW_PROXY -> SecureXNavRow(
                    Art.drawable.sx_solar_server,
                    stringResource(R.string.privacy_proxy),
                    supporting = stringResource(R.string.network_proxy_advice),
                    tone = Tone.INFO,
                    onClick = onSettings,
                    endIcon = SecureXIcons.External
                )

                NetworkPrivacyAdvice.VPN_DNS_LIMIT -> SecureXNavRow(
                    Art.drawable.sx_solar_shield_network,
                    stringResource(R.string.privacy_vpn),
                    supporting = stringResource(R.string.privacy_vpn_help),
                    tone = Tone.INFO
                )

                NetworkPrivacyAdvice.PRIVATE_DNS_ACTIVE -> SecureXNavRow(
                    SecureXIcons.Lock,
                    stringResource(R.string.privacy_dns_active),
                    supporting = stringResource(R.string.privacy_dns_scope),
                    tone = Tone.INFO
                )

                NetworkPrivacyAdvice.PRIVATE_DNS_INACTIVE,
                NetworkPrivacyAdvice.EXPOSED_WIFI_DNS -> {
                    val combined = item == NetworkPrivacyAdvice.EXPOSED_WIFI_DNS
                    SecureXNavRow(
                        SecureXIcons.Lock,
                        stringResource(R.string.privacy_dns_inactive),
                        supporting = stringResource(
                            if (combined) R.string.privacy_weak_wifi else R.string.privacy_dns_help
                        ),
                        tone = if (combined) Tone.CAUTION else Tone.INFO,
                        onClick = onPrivateDnsGuide
                    )
                }
            }
        }
    }
}
