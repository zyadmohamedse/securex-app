package com.securex.feature.urlscanner
import androidx.compose.runtime.Composable
import com.securex.core.domain.url.UrlAnalysisProgress
import com.securex.core.domain.url.UrlAnalysisStage
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
import com.securex.core.model.RecommendedAction
import com.securex.core.model.RiskVerdict
import com.securex.core.model.Severity
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.UrlReputation
import com.securex.core.model.UrlReputationStatus
import com.securex.core.model.Verdict
import com.securex.feature.urlscanner.qr.QrScannerScreen
/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderUrlscannerAudit(
    name: String,
    qrPreview: @Composable () -> Unit = {},
    otherChecks: (@Composable () -> Unit)? = null
) {
    val host = if (name in
        setOf("url-no-risk-result", "url-offline")
    ) {
        "help.example"
    } else {
        "account.example"
    }
    val url = when (name) {
        "qr-decoded" -> "https://menu.example/today"

        "qr-decoded-long" ->
            "https://offers.menu.example/today/lunch%20menu?item=tea&item=coffee#dessert"

        "url-shared" -> "https://$host/verify?item=one&item=two#details"

        else -> "https://$host/verify"
    }
    val result =
        UrlAnalysisResult(
            analyzedUrl = url,
            verdict = RiskVerdict(
                verdict = when (name) {
                    "url-phishing-result" -> Verdict.PHISHING
                    "url-no-risk-result" -> Verdict.NO_SIGNIFICANT_RISK
                    else -> Verdict.UNCERTAIN
                },
                severity = Severity.MEDIUM,
                confidence = Confidence.LOW,
                evidence = if (name == "url-phishing-result") {
                    listOf(
                        Evidence(
                            EvidenceType.URL_REPUTATION_MATCH,
                            EvidenceSource.EXTERNAL_REPUTATION
                        )
                    )
                } else {
                    emptyList()
                },
                recommendedActions = when (name) {
                    "url-phishing-result" -> listOf(
                        RecommendedAction.DO_NOT_OPEN,
                        RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL
                    )

                    "url-no-risk-result" -> emptyList()

                    else -> listOf(RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL)
                },
                engine = EngineInfo(EngineKind.UNAVAILABLE, "ui-fixture"),
                policyVersion = "ui-fixture"
            ),
            host = host,
            reputation = when (name) {
                "url-phishing-result" -> UrlReputation(UrlReputationStatus.MATCH)
                "url-no-risk-result" -> UrlReputation(UrlReputationStatus.NO_MATCH)
                "url-offline" -> UrlReputation(UrlReputationStatus.UNAVAILABLE)
                else -> null
            }
        )
    when {
        name in setOf("qr-permission", "qr-denied", "qr-camera", "qr-error") -> QrScannerScreen(
            granted = name != "qr-permission" && name != "qr-denied",
            permissionRequested = name == "qr-denied",
            failed =
                name == "qr-error",
            onAllow = {
            },
            onSettings = {},
            onRetry = {},
            onBack = {},
            preview = qrPreview
        )

        else -> {
            val state = when (name) {
                "url-result", "url-phishing-result", "url-no-risk-result", "url-offline" -> {
                    UrlScannerUiState.Success(result)
                }

                "url-loading" -> UrlScannerUiState.Loading(
                    UrlAnalysisProgress(UrlAnalysisStage.LOCAL_ANALYSIS, host)
                )

                "qr-decoded" -> UrlScannerUiState.Decoded("menu.example", url)

                "qr-decoded-long" -> UrlScannerUiState.Decoded("offers.menu.example", url)

                "url-shared" -> UrlScannerUiState.Shared

                "qr-unsupported" -> UrlScannerUiState.Error(UrlScannerError.NON_URL_QR)

                "url-error" -> UrlScannerUiState.Error(UrlScannerError.ANALYSIS_FAILED)

                else -> UrlScannerUiState.Idle
            }
            UrlScannerScreen(
                state,
                if (name in setOf("url", "content")) "" else url,
                false,
                {},
                {},
                {},
                {},
                {},
                otherChecks = otherChecks,
                onlineConfigured = true,
                inputHost = host.takeIf { name in setOf("url-filled", "url-shared", "url-error") },
                animateScan = false
            )
        }
    }
}
