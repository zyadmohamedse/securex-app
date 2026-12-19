package com.securex.feature.urlscanner.qr

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXLeadAction
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.model.UrlLookupQuota
import com.securex.core.ui.verdict.ContentDestination
import com.securex.feature.urlscanner.LinkSubmission
import com.securex.feature.urlscanner.R
import com.securex.feature.urlscanner.UrlScannerUiState

@Composable
internal fun DecodedQrPage(
    decoded: UrlScannerUiState.Decoded,
    input: String,
    onlineConfigured: Boolean,
    quota: UrlLookupQuota?,
    onAnalyze: () -> Unit,
    onScanAgain: () -> Unit,
    onBack: () -> Unit
) {
    SecureXPage(
        title = stringResource(R.string.content_qr_decoded_title),
        onBack = onBack
    ) {
        SecureXDevicePanel(
            title = stringResource(R.string.content_qr_closed),
            artwork = Art.drawable.sx_art_qr,
            tint = ToolTint.QR
        ) {
            ContentDestination(decoded.host, announce = true)
            // Keep the original spelling, path, query and fragment beside the canonical host.
            Text(
                input,
                Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                color = illustrationColors.title,
                textAlign = TextAlign.Left
            )
            LinkSubmission(onlineConfigured, quota, onAnalyze)
        }
        SecureXSecondaryButton(
            stringResource(R.string.content_qr_another),
            onScanAgain,
            icon = Art.drawable.sx_solar_camera
        )
    }
}

@Composable
internal fun UnsupportedQrPage(onScanAgain: () -> Unit, onManual: () -> Unit, onBack: () -> Unit) {
    SecureXPage(title = stringResource(R.string.qr_title), onBack = onBack) {
        SecureXDevicePanel(
            title = stringResource(R.string.content_qr_unsupported_title),
            description = stringResource(R.string.content_qr_unsupported_body),
            artwork = Art.drawable.sx_art_unknown,
            tint = ToolTint.INCONCLUSIVE
        ) {
            SecureXLeadAction(
                stringResource(R.string.content_qr_another),
                onScanAgain,
                Modifier.fillMaxWidth(),
                icon = Art.drawable.sx_solar_refresh
            )
        }
        ManualEntryButton(onManual)
    }
}

@Composable
internal fun ManualEntryButton(onManual: () -> Unit) {
    SecureXSecondaryButton(
        stringResource(R.string.content_qr_manually),
        onManual,
        icon = Art.drawable.sx_solar_content
    )
}
