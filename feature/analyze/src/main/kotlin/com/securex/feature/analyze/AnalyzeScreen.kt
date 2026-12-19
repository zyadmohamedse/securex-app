package com.securex.feature.analyze

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import kotlinx.serialization.Serializable
/** Top-level route of the Analyze tab. */
@Serializable
data object AnalyzeDestination

fun NavGraphBuilder.analyzeScreen(
    onOpenUrlScanner: () -> Unit,
    onOpenSmsScanner: () -> Unit,
    onOpenQrScanner: () -> Unit
) {
    composable<AnalyzeDestination> {
        AnalyzeScreen(onOpenUrlScanner, onOpenSmsScanner, onOpenQrScanner)
    }
}

/** The on-demand checks hub: "check one thing, get one clear answer". */
@Composable
internal fun AnalyzeScreen(
    onOpenUrlScanner: () -> Unit,
    onOpenSmsScanner: () -> Unit,
    onOpenQrScanner: () -> Unit
) {
    SecureXPage(stringResource(R.string.analyze_title)) {
        SecureXNavRow(
            SecureXIcons.Link,
            stringResource(R.string.analyze_link_title),
            supporting = stringResource(R.string.analyze_link_body),
            onClick = onOpenUrlScanner
        )
        SecureXNavRow(
            SecureXIcons.Qr,
            stringResource(R.string.analyze_qr_title),
            supporting = stringResource(R.string.analyze_qr_body),
            onClick = onOpenQrScanner
        )
        SecureXNavRow(
            SecureXIcons.Message,
            stringResource(R.string.analyze_sms_title),
            supporting = stringResource(R.string.analyze_sms_body),
            onClick = onOpenSmsScanner
        )
        SecureXNote(
            SecureXIcons.Lock,
            stringResource(R.string.analyze_privacy_title),
            body = stringResource(R.string.analyze_privacy_body),
            tone = Tone.INFO
        )
    }
}

@Preview(locale = "ar")
@Composable
private fun AnalyzeScreenPreview() {
    SecureXTheme { AnalyzeScreen({}, {}, {}) }
}
