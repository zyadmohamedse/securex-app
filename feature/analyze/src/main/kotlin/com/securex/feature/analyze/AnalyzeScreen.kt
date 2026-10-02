package com.securex.feature.analyze

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXLeadCard
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import kotlinx.serialization.Serializable

/** Top-level route of the Analyze tab. */
@Serializable
data object AnalyzeDestination

fun NavGraphBuilder.analyzeScreen(
    onOpenUrlScanner: () -> Unit,
    onOpenSmsScanner: () -> Unit,
    onOpenNetwork: () -> Unit,
    onOpenPermissions: () -> Unit,
) {
    composable<AnalyzeDestination> {
        AnalyzeScreen(onOpenUrlScanner, onOpenSmsScanner, onOpenNetwork, onOpenPermissions)
    }
}

/** The on-demand checks hub: "check one thing, get one clear answer". */
@Composable
internal fun AnalyzeScreen(
    onOpenUrlScanner: () -> Unit,
    onOpenSmsScanner: () -> Unit,
    onOpenNetwork: () -> Unit,
    onOpenPermissions: () -> Unit,
) {
    val colors = SecureXTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
            .verticalScroll(rememberScrollState()),
    ) {
        SecureXMasthead(
            title = stringResource(R.string.analyze_title),
            eyebrow = stringResource(R.string.analyze_eyebrow),
            subtitle = stringResource(R.string.analyze_subtitle),
        )
        Column(
            modifier = Modifier.padding(SecureXSpacing.page),
            verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm),
        ) {
            SecureXLeadCard {
                Text(stringResource(R.string.analyze_link_title), style = MaterialTheme.typography.headlineSmall, color = colors.onGold)
                Text(stringResource(R.string.analyze_link_body), style = MaterialTheme.typography.bodyMedium, color = colors.onGold)
                SecureXPrimaryButton(stringResource(R.string.analyze_link_action), onClick = onOpenUrlScanner, containerColor = colors.deep, contentColor = colors.onDeep)
            }

            SecureXSectionTitle(stringResource(R.string.analyze_other_title))
            SecureXListGroup {
                SecureXNavRow(SecureXIcons.Qr, stringResource(R.string.analyze_qr_title), supporting = stringResource(R.string.analyze_qr_soon), tone = Tone.NEUTRAL)
                SecureXListDivider()
                SecureXNavRow(SecureXIcons.Message, stringResource(R.string.analyze_sms_title), supporting = stringResource(R.string.analyze_sms_body), tone = Tone.REVIEW, onClick = onOpenSmsScanner)
                SecureXListDivider()
                SecureXNavRow(SecureXIcons.Wifi, stringResource(R.string.analyze_wifi_title), supporting = stringResource(R.string.analyze_wifi_body), tone = Tone.INFO, onClick = onOpenNetwork)
                SecureXListDivider()
                SecureXNavRow(SecureXIcons.Apps, stringResource(R.string.analyze_apps_title), supporting = stringResource(R.string.analyze_apps_body), tone = Tone.POSITIVE, onClick = onOpenPermissions)
            }

            SecureXNote(
                icon = SecureXIcons.Lock,
                title = stringResource(R.string.analyze_privacy_title),
                body = stringResource(R.string.analyze_privacy_body),
                tone = Tone.CAUTION,
            )
        }
    }
}

@Preview(locale = "ar")
@Composable
private fun AnalyzeScreenPreview() {
    SecureXTheme { AnalyzeScreen({}, {}, {}, {}) }
}
