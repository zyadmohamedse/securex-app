package com.securex.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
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

/**
 * Setup step (design: setup.png). Explains which checks exist and that permissions are asked
 * only when a feature is used (least privilege, Phase 0). No permission is requested here.
 */
@Composable
internal fun SetupScreen(onContinue: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SecureXTheme.colors.canvas)
            .verticalScroll(rememberScrollState()),
    ) {
        SecureXMasthead(
            title = stringResource(R.string.setup_title),
            eyebrow = stringResource(R.string.setup_eyebrow),
            subtitle = stringResource(R.string.setup_subtitle),
            onBack = onBack,
        )
        Column(
            modifier = Modifier.padding(SecureXSpacing.page),
            verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm),
        ) {
            SecureXSectionTitle(stringResource(R.string.setup_checks))
            SecureXListGroup {
                SecureXNavRow(SecureXIcons.Shield, stringResource(R.string.setup_device), supporting = stringResource(R.string.setup_device_body), tone = Tone.POSITIVE)
                SecureXListDivider()
                SecureXNavRow(SecureXIcons.Wifi, stringResource(R.string.setup_network), supporting = stringResource(R.string.setup_network_body), tone = Tone.CAUTION)
                SecureXListDivider()
                SecureXNavRow(SecureXIcons.Qr, stringResource(R.string.setup_qr), supporting = stringResource(R.string.setup_qr_body), tone = Tone.BRAND)
            }
            SecureXNote(
                icon = SecureXIcons.Lock,
                title = stringResource(R.string.setup_no_account_title),
                body = stringResource(R.string.setup_no_account_body),
                tone = Tone.POSITIVE,
            )
            SecureXPrimaryButton(stringResource(R.string.setup_continue), onClick = onContinue)
        }
    }
}

@Preview(locale = "ar")
@Composable
private fun SetupScreenPreview() {
    SecureXTheme { SetupScreen({}, {}) }
}
