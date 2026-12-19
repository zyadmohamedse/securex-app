package com.securex.feature.urlscanner

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.SecureXPage
import com.securex.core.designsystem.component.SecureXPrimaryButton
import com.securex.core.designsystem.component.SecureXSecondaryButton
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.illustrationColors
import com.securex.core.domain.url.UrlAnalysisStage
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceType
import com.securex.core.model.RecommendedAction
import com.securex.core.model.UrlLookupQuota
import com.securex.core.model.UrlReputationStatus
import com.securex.core.model.Verdict
import com.securex.core.ui.R as UiR
import com.securex.core.ui.content.ContentNote
import com.securex.core.ui.verdict.ContentDecision
import com.securex.core.ui.verdict.ContentDestination
import com.securex.core.ui.verdict.ContentEvidenceRow
import com.securex.core.ui.verdict.ContentVerdictAdvice
import com.securex.core.ui.verdict.ContentVerdictDetails

@Composable
internal fun LinkProgressPage(
    state: UrlScannerUiState.Loading,
    onBack: () -> Unit,
    animate: Boolean
) {
    val stage = when {
        state.saving -> UiR.string.content_saving
        state.progress.stage == UrlAnalysisStage.DESTINATION -> R.string.content_read_destination
        state.progress.stage == UrlAnalysisStage.LOCAL_ANALYSIS -> R.string.content_local_link
        else -> R.string.content_reputation
    }
    SecureXPage(
        title = stringResource(R.string.urlscanner_title),
        onBack = onBack
    ) {
        SecureXDevicePanel(
            title = stringResource(stage),
            description = stringResource(R.string.content_link_stays_closed),
            artwork = Art.drawable.sx_art_link
        ) {
            state.progress.host?.let { ContentDestination(it) }
            if (animate) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = illustrationColors.highlight,
                    trackColor = illustrationColors.outline
                )
            }
        }
    }
}

@Composable
internal fun LinkResultPage(
    state: UrlScannerUiState.Success,
    quota: UrlLookupQuota?,
    onlineConfigured: Boolean,
    onRetry: () -> Unit,
    onAnother: () -> Unit,
    onBack: () -> Unit
) {
    val result = state.result
    val verdict = result.verdict
    val status = result.reputation?.status
    val coverageNotice = result.lookupNotice(onlineConfigured, quota)
    val onlineComplete =
        status == UrlReputationStatus.MATCH || status == UrlReputationStatus.NO_MATCH
    val reason = when (status) {
        UrlReputationStatus.MATCH -> R.string.content_link_reputation_match
        UrlReputationStatus.NO_MATCH -> R.string.content_link_no_match
        else -> null
    }
    val lead = state.leadEvidence
    SecureXPage(
        title = stringResource(R.string.content_link_result),
        onBack = onBack
    ) {
        ContentDecision(
            verdict = verdict.verdict,
            description = when {
                RecommendedAction.DO_NOT_OPEN in verdict.recommendedActions -> null

                verdict.verdict == Verdict.NO_SIGNIFICANT_RISK ->
                    stringResource(UiR.string.ui_verdict_no_significant_risk_body)

                verdict.verdict == Verdict.UNCERTAIN ->
                    stringResource(UiR.string.ui_verdict_uncertain_body)

                else -> stringResource(UiR.string.ui_verdict_suspicious_body)
            }
        ) {
            ContentDestination(result.host, announce = true)
            if (reason != null) {
                Text(
                    stringResource(reason),
                    color = illustrationColors.supporting,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        if (coverageNotice != null) {
            ContentNote(
                Art.drawable.sx_solar_globe,
                stringResource(coverageNotice.text),
                Tone.CAUTION
            )
        }
        ContentVerdictAdvice(verdict)
        if (lead != null) {
            ContentEvidenceRow(
                lead,
                if (verdict.verdict == Verdict.PHISHING) Tone.REVIEW else Tone.CAUTION
            )
        }
        if (verdict.verdict == Verdict.NO_SIGNIFICANT_RISK) {
            ContentNote(
                Art.drawable.sx_solar_info,
                stringResource(R.string.content_link_changeable)
            )
        }
        if (state.historyFailed) {
            ContentNote(
                Art.drawable.sx_solar_history,
                stringResource(R.string.urlscanner_history_failed),
                Tone.CAUTION
            )
        }
        if (coverageNotice?.retry == true) {
            LinkSubmission(onlineConfigured, quota, onRetry, retry = true)
            SecureXSecondaryButton(
                text = stringResource(R.string.urlscanner_edit),
                onClick = onAnother,
                icon = Art.drawable.sx_solar_content
            )
        } else {
            SecureXPrimaryButton(
                text = stringResource(R.string.urlscanner_edit),
                onClick = onAnother,
                icon = Art.drawable.sx_solar_content
            )
            if (quota != null && coverageNotice != LookupNotice.EXHAUSTED) {
                Text(
                    stringResource(
                        R.string.urlscanner_online_remaining,
                        quota.remaining,
                        quota.limit
                    ),
                    color = SecureXTheme.colors.muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        ContentVerdictDetails(
            verdict,
            link = result,
            coverage = if (onlineComplete) {
                stringResource(
                    R.string.content_link_local_scope
                )
            } else {
                null
            },
            topEvidenceShown = lead != null && lead == verdict.evidence.firstOrNull()
        )
    }
}

// Highlight the specific warning before generic address characteristics. A reputation
// match already has its own line. Leave policy output and expanded evidence intact.
private val UrlScannerUiState.Success.leadEvidence: Evidence?
    get() {
        if (result.reputation?.status == UrlReputationStatus.MATCH) return null
        val evidence = result.verdict.evidence
        return evidence.firstOrNull { it.type == EvidenceType.URL_MODEL_WARNING }
            ?: evidence.firstOrNull {
                it.type == EvidenceType.USER_INFO_TRICK ||
                    it.type == EvidenceType.BRAND_OUTSIDE_OFFICIAL_DOMAIN ||
                    it.type == EvidenceType.MIXED_SCRIPT_HOST
            }
            ?: evidence.firstOrNull()
    }
