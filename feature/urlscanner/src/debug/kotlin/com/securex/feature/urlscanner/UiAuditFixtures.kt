package com.securex.feature.urlscanner
import androidx.compose.runtime.Composable
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.RecommendedAction
import com.securex.core.model.RiskVerdict
import com.securex.core.model.Severity
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.Verdict
/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderUrlscannerAudit(name: String) {
    val result =
        UrlAnalysisResult(
            analyzedUrl = "https://example.com/ui-audit",
            verdict = RiskVerdict(
                verdict = when (name) {
                    "url-phishing-result" -> Verdict.PHISHING
                    "url-no-risk-result" -> Verdict.NO_SIGNIFICANT_RISK
                    else -> Verdict.UNCERTAIN
                },
                severity = Severity.MEDIUM,
                confidence = Confidence.LOW,
                evidence = emptyList(),
                recommendedActions = listOf(RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL),
                engine = EngineInfo(EngineKind.UNAVAILABLE, "ui-fixture"),
                policyVersion = "ui-fixture"
            ),
            host = "example.com"
        )
    when {
        name.startsWith("qr") -> QrScannerScreen(
            granted = name != "qr-permission",
            failed =
                name == "qr-error",
            onAllow = {
            },
            onSettings = {},
            onRetry = {},
            onBack = {},
            preview = {}
        )

        else -> {
            val state = when (name) {
                "url-result", "url-phishing-result", "url-no-risk-result" -> {
                    UrlScannerUiState.Success(result)
                }

                "url-loading" -> UrlScannerUiState.Loading

                "url-error" -> UrlScannerUiState.Error(UrlScannerError.ANALYSIS_FAILED)

                else -> UrlScannerUiState.Idle
            }
            UrlScannerScreen(
                state,
                if (name ==
                    "url"
                ) {
                    ""
                } else {
                    "https://example.com/ui-audit"
                },
                false,
                {},
                {},
                {},
                {},
                {}
            )
        }
    }
}
