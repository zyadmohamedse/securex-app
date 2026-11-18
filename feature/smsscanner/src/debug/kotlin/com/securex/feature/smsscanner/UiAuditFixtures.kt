package com.securex.feature.smsscanner
import androidx.compose.runtime.Composable
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.RecommendedAction
import com.securex.core.model.RiskVerdict
import com.securex.core.model.Severity
import com.securex.core.model.SmsAnalysisResult
import com.securex.core.model.SmsLinkCheck
import com.securex.core.model.SmsLinkStatus
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.Verdict
/** Debug-only synthetic UI fixtures. No detector, storage or platform assessment runs. */
@Composable
fun RenderSmsscannerAudit(name: String) {
    val verdict =
        RiskVerdict(
            verdict = Verdict.UNCERTAIN,
            severity = Severity.MEDIUM,
            confidence = Confidence.LOW,
            evidence = emptyList(),
            recommendedActions = listOf(RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL),
            engine = EngineInfo(EngineKind.UNAVAILABLE, "ui-fixture"),
            policyVersion = "ui-fixture"
        )
    val result =
        SmsAnalysisResult(
            message = "Synthetic UI fixture",
            verdict = verdict,
            links = listOf(
                SmsLinkCheck(
                    url = "https://example.com/ui-audit",
                    status = SmsLinkStatus.ASSESSED,
                    result = UrlAnalysisResult(
                        analyzedUrl = "https://example.com/ui-audit",
                        verdict = verdict,
                        host = "example.com"
                    )
                )
            ),
            omittedLinkCount = 0,
            detectorFailed = false
        )
    val state = when (name) {
        "sms-result" -> SmsScannerUiState.Success(result)
        "sms-loading" -> SmsScannerUiState.Loading
        "sms-error" -> SmsScannerUiState.Error(invalidShare = true)
        else -> SmsScannerUiState.Idle
    }
    SmsScannerScreen(
        state,
        if (name ==
            "sms"
        ) {
            ""
        } else {
            "Synthetic UI fixture"
        },
        false,
        {},
        {},
        {},
        {},
        {}
    )
}
