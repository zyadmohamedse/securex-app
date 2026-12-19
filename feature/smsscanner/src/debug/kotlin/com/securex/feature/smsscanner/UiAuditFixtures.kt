package com.securex.feature.smsscanner
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.domain.sms.SmsAnalysisStage
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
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
fun RenderSmsscannerAudit(name: String, onReviewLink: (String) -> Unit = {}) {
    val url = if (name == "sms-link-long") {
        "https://account.example/verify/request?id=1&next=%2Fprofile#details"
    } else {
        "https://account.example/verify"
    }
    val message = stringResource(R.string.content_message_fixture, url)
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
            message = message,
            verdict = verdict.copy(
                verdict = Verdict.SUSPICIOUS,
                evidence = listOf(Evidence(EvidenceType.SMS_URGENCY, EvidenceSource.RULE))
            ),
            links = listOf(
                SmsLinkCheck(
                    url = url,
                    status = SmsLinkStatus.ASSESSED,
                    result = UrlAnalysisResult(
                        analyzedUrl = url,
                        verdict = verdict,
                        host = "account.example"
                    )
                )
            ),
            omittedLinkCount = 0,
            detectorFailed = false
        )
    val state = when (name) {
        "sms-result" -> SmsScannerUiState.Success(result)
        "sms-link", "sms-link-long" -> SmsScannerUiState.Success(result, selectedLink = 0)
        "sms-loading" -> SmsScannerUiState.Loading(SmsAnalysisStage.LINKS)
        "sms-error" -> SmsScannerUiState.Error(invalidShare = true)
        else -> SmsScannerUiState.Idle
    }
    SmsScannerScreen(
        state,
        if (name == "sms" || name == "sms-error") "" else message,
        false,
        {},
        {},
        {},
        {},
        {},
        animateScan = false,
        onReviewLink = onReviewLink
    )
}
