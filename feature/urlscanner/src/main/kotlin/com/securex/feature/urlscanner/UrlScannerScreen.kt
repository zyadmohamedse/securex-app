package com.securex.feature.urlscanner

import androidx.compose.runtime.Composable
import com.securex.core.designsystem.component.SecureXPageTransition
import com.securex.core.model.UrlLookupQuota
import com.securex.feature.urlscanner.qr.DecodedQrPage
import com.securex.feature.urlscanner.qr.UnsupportedQrPage

/** Complete URLs live only in transient draft state. */
@Composable
internal fun UrlScannerScreen(
    uiState: UrlScannerUiState,
    input: String,
    clipboardEmpty: Boolean,
    onAnalyze: () -> Unit,
    onInputChanged: (String) -> Unit,
    onPaste: () -> Unit,
    onScanQr: () -> Unit,
    onBack: () -> Unit,
    otherChecks: (@Composable () -> Unit)? = null,
    onlineConfigured: Boolean = false,
    quota: UrlLookupQuota? = null,
    inputHost: String? = null,
    animateScan: Boolean = true
) {
    SecureXPageTransition(
        uiState,
        label = "link-check-pages",
        depth = UrlScannerUiState::pageDepth,
        contentKey = { if (it.pageDepth == 0) 0 else it::class }
    ) { visibleState ->
        when (visibleState) {
            is UrlScannerUiState.Loading -> LinkProgressPage(
                visibleState,
                onBack,
                animateScan
            )

            is UrlScannerUiState.Success -> LinkResultPage(
                state = visibleState,
                quota = quota,
                onlineConfigured = onlineConfigured,
                onRetry = onAnalyze,
                onAnother = { onInputChanged("") },
                onBack = onBack
            )

            is UrlScannerUiState.Decoded -> DecodedQrPage(
                visibleState,
                input,
                onlineConfigured,
                quota,
                onAnalyze,
                onScanQr,
                onBack
            )

            UrlScannerUiState.Error(UrlScannerError.NON_URL_QR) -> UnsupportedQrPage(onScanQr, {
                onInputChanged("")
            }, onBack)

            else -> LinkInputPage(
                input = input,
                host = inputHost,
                error = (visibleState as? UrlScannerUiState.Error)?.reason,
                clipboardEmpty = clipboardEmpty,
                onAnalyze = onAnalyze,
                onInputChanged = onInputChanged,
                onPaste = onPaste,
                shared = visibleState is UrlScannerUiState.Shared,
                onBack = onBack,
                onlineConfigured = onlineConfigured,
                quota = quota,
                otherChecks = otherChecks
            )
        }
    }
}

private val UrlScannerUiState.pageDepth: Int
    get() = when (this) {
        is UrlScannerUiState.Success -> 2

        is UrlScannerUiState.Loading, is UrlScannerUiState.Decoded,
        UrlScannerUiState.Error(UrlScannerError.NON_URL_QR) -> 1

        else -> 0
    }
