package com.securex.feature.wifianalyzer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXBottomBar
import com.securex.core.designsystem.component.SecureXBottomBarItem
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXScanOrb
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.health.SecureConnectionResult
import com.securex.core.ui.health.HealthScaffold
import com.securex.core.ui.health.HealthUiState

internal enum class CodeNetworkPage { READY, WORKING, RESULT, DETAILS, ADDITIONAL }

/**
 * Executable presentation proposal, Debug only and deliberately absent from the live nav graph.
 * The caller supplies existing health/session evidence and callbacks. No fake security engine,
 * VPN, firewall, permission toggle or network request is implemented by this preview.
 */
@Composable
internal fun NetworkCodePreview(
    page: CodeNetworkPage,
    state: HealthUiState,
    session: NetworkTestSession,
    onScan: () -> Unit,
    onSettings: () -> Unit,
    onCancel: () -> Unit,
    onAdditional: () -> Unit,
    onDetails: () -> Unit,
    onBack: () -> Unit
) {
    val focused = page == CodeNetworkPage.ADDITIONAL || page == CodeNetworkPage.DETAILS
    Column(Modifier.fillMaxSize().background(SecureXTheme.colors.canvas)) {
        Box(Modifier.weight(1f)) {
            HealthScaffold(
                title = stringResource(
                    when (page) {
                        CodeNetworkPage.ADDITIONAL -> R.string.code_network_additional
                        CodeNetworkPage.DETAILS -> R.string.network_action_tests
                        else -> R.string.network_scan_title
                    }
                ),
                onBack = if (focused) onBack else null
            ) {
                when (page) {
                    CodeNetworkPage.READY -> {
                        CodeNetworkTitle(R.string.code_network_ready)
                        SecureXScanOrb(
                            label = stringResource(R.string.network_scan_start),
                            icon = SecureXIcons.Wifi,
                            enabled = true,
                            busy = false,
                            onClick = onScan
                        )
                        CodeNetworkText(R.string.code_network_scope)
                        SecureXNavRow(
                            SecureXIcons.Scan,
                            stringResource(R.string.code_network_options),
                            supporting = stringResource(R.string.code_network_consent),
                            onClick = onDetails
                        )
                        AdditionalEntry(onAdditional)
                    }

                    CodeNetworkPage.WORKING -> {
                        CodeNetworkTitle(R.string.network_action_working)
                        SecureXScanOrb(
                            label = stringResource(R.string.code_network_real_work),
                            icon = SecureXIcons.Wifi,
                            enabled = false,
                            busy = true,
                            onClick = onScan
                        )
                        NetworkActionProgress(state, session)
                        SecureXSecondaryButton(
                            stringResource(R.string.network_action_cancel),
                            onCancel
                        )
                    }

                    CodeNetworkPage.RESULT -> {
                        CodeNetworkResult(state, session, onSettings, onScan)
                        SecureXNavRow(
                            SecureXIcons.Info,
                            stringResource(R.string.network_action_tests),
                            onClick = onDetails
                        )
                        AdditionalEntry(onAdditional)
                    }

                    CodeNetworkPage.DETAILS -> {
                        NetworkTestDetails(state, session)
                        NetworkScanDetails(state)
                    }

                    CodeNetworkPage.ADDITIONAL -> NetworkCodeAdditional()
                }
            }
        }
        if (!focused) CodeNetworkNavigation()
    }
}

@Composable
private fun CodeNetworkResult(
    state: HealthUiState,
    session: NetworkTestSession,
    onSettings: () -> Unit,
    onScan: () -> Unit
) {
    val wifi = networkTestRows(state, session).first()
    val status = wifi.status
    val tone = status.tone.colors()
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(104.dp).background(tone.container, CircleShape), Alignment.Center) {
            Icon(
                painterResource(
                    if (status ==
                        TestStatus.REVIEW
                    ) {
                        SecureXIcons.Alert
                    } else {
                        SecureXIcons.Wifi
                    }
                ),
                null,
                Modifier.size(48.dp),
                tint = tone.accent
            )
        }
        CodeNetworkTitle(codeNetworkResultTitle(wifi))
        CodeNetworkText(
            if (wifi.detail == R.string.network_action_open) {
                R.string.code_network_open_action
            } else {
                wifi.detail
            }
        )
        if (status == TestStatus.REVIEW) {
            SecureXPrimaryButton(stringResource(R.string.code_network_choose), onSettings)
        }
    }
    if (session.result == SecureConnectionResult.VERIFIED) {
        SecureXCard {
            Text(
                stringResource(R.string.code_network_https),
                style = MaterialTheme.typography.titleSmall,
                color = SecureXTheme.colors.greenText
            )
            CodeNetworkText(R.string.code_network_https_scope)
        }
    }
    // Other current review items stay actionable; never imply Wi-Fi is the whole assessment.
    if (networkTestRows(state, session).drop(1).any { it.status == TestStatus.REVIEW }) {
        NetworkDirectActions(state, session, onSettings)
    }
    SecureXSecondaryButton(stringResource(R.string.network_scan_again), onScan)
}

private fun codeNetworkResultTitle(wifi: NetworkTestRow): Int = when (wifi.detail) {
    R.string.network_action_open -> R.string.code_network_open_title

    R.string.network_action_wep -> R.string.code_network_wep_title

    R.string.network_action_wpa3, R.string.network_action_owe -> {
        R.string.code_network_encrypted_title
    }

    else -> R.string.code_network_limited_title
}

@Composable
private fun AdditionalEntry(onClick: () -> Unit) {
    SecureXNavRow(
        SecureXIcons.Shield,
        stringResource(R.string.code_network_additional),
        supporting = stringResource(R.string.code_network_manual),
        tone = Tone.NEUTRAL,
        onClick = onClick
    )
}

@Composable
internal fun CodeNetworkTitle(text: Int) {
    Text(
        stringResource(text),
        Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.headlineSmall,
        color = SecureXTheme.colors.ink,
        textAlign = TextAlign.Center
    )
}

@Composable
internal fun CodeNetworkText(text: Int) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.bodyMedium,
        color = SecureXTheme.colors.muted
    )
}

@Composable
private fun CodeNetworkNavigation() {
    val labels =
        listOf(
            R.string.code_network_home,
            R.string.code_network_device,
            R.string.network_scan_title,
            R.string.code_network_content,
            R.string.code_network_settings
        )
    val icons =
        listOf(
            SecureXIcons.Home,
            SecureXIcons.DevicePhone,
            SecureXIcons.Wifi,
            SecureXIcons.Scan,
            SecureXIcons.Settings
        )
    SecureXBottomBar {
        labels.forEachIndexed { index, label ->
            SecureXBottomBarItem(index == 2, {}, icons[index], stringResource(label))
        }
    }
}
