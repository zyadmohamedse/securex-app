package com.securex.feature.urlscanner

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.domain.url.UrlAnalysisStage
import com.securex.core.model.UrlLookupQuota
import com.securex.core.model.UrlReputationStatus
import com.securex.core.model.Verdict
import com.securex.core.ui.R as UiR
import com.securex.core.ui.content.ContentArt
import com.securex.core.ui.content.ContentButton
import com.securex.core.ui.content.ContentButtonStyle
import com.securex.core.ui.content.ContentCheckProgress
import com.securex.core.ui.content.ContentCheckStep
import com.securex.core.ui.content.ContentDivider
import com.securex.core.ui.content.ContentNote
import com.securex.core.ui.content.ContentRow
import com.securex.core.ui.content.ContentSectionTitle
import com.securex.core.ui.content.ContentSubject
import com.securex.core.ui.content.ContentToolPage
import com.securex.core.ui.verdict.ContentEvidenceRow
import com.securex.core.ui.verdict.ContentVerdictAdvice
import com.securex.core.ui.verdict.ContentVerdictDetails
import com.securex.core.ui.verdict.ContentVerdictHero

@Composable
internal fun LinkProgressPage(
    state: UrlScannerUiState.Loading,
    onlineConfigured: Boolean,
    onBack: () -> Unit,
    animate: Boolean
) {
    ContentToolPage(
        title = stringResource(R.string.urlscanner_title),
        onBack = onBack
    ) {
        val steps = buildList {
            add(
                ContentCheckStep(
                    SecureXIcons.Link,
                    stringResource(R.string.content_read_destination),
                    stringResource(R.string.content_read_destination_body)
                )
            )
            add(
                ContentCheckStep(
                    SecureXIcons.DevicePhone,
                    stringResource(R.string.content_local_link),
                    stringResource(R.string.content_local_link_body)
                )
            )
            if (state.progress.stage == UrlAnalysisStage.REPUTATION ||
                (onlineConfigured && !state.saving)
            ) {
                add(
                    ContentCheckStep(
                        SecureXIcons.Globe,
                        stringResource(R.string.content_reputation),
                        stringResource(R.string.content_reputation_body)
                    )
                )
            }
        }
        ContentCheckProgress(
            art = ContentArt.LINK,
            subject = state.progress.host,
            subjectIcon = SecureXIcons.Link,
            steps = steps,
            activeIndex = state.progress.stage.ordinal,
            saving = state.saving,
            animate = animate
        )
        ContentNote(SecureXIcons.Info, stringResource(R.string.content_link_stays_closed))
    }
}

@Composable
internal fun LinkResultPage(
    state: UrlScannerUiState.Success,
    quota: UrlLookupQuota?,
    onRetry: () -> Unit,
    onAnother: () -> Unit,
    onBack: () -> Unit
) {
    val result = state.result
    val verdict = result.verdict
    val status = result.reputation?.status
    val coverageNotice = when (status) {
        UrlReputationStatus.LIMIT_REACHED -> R.string.urlscanner_online_limit
        UrlReputationStatus.UNAVAILABLE -> R.string.urlscanner_online_unavailable
        else -> null
    }
    val retry = coverageNotice != null
    val quiet =
        verdict.verdict == Verdict.NO_SIGNIFICANT_RISK && status == UrlReputationStatus.NO_MATCH
    val detail = when {
        status == UrlReputationStatus.MATCH -> R.string.content_link_reputation_match
        quiet -> R.string.content_link_check_scope
        retry && verdict.verdict == Verdict.UNCERTAIN -> R.string.content_link_device_scope
        else -> null
    }
    val leadEvidence = if (quiet) null else verdict.evidence.firstOrNull()
    ContentToolPage(
        title = stringResource(R.string.content_link_result),
        onBack = onBack,
        actions = {
            if (retry) {
                ContentButton(
                    stringResource(R.string.content_retry_link),
                    SecureXIcons.Retry,
                    onRetry
                )
            } else {
                ContentButton(
                    stringResource(R.string.urlscanner_edit),
                    SecureXIcons.Link,
                    onAnother,
                    ContentButtonStyle.SOLID
                )
            }
        }
    ) {
        val localCoverage = if (status == UrlReputationStatus.MATCH ||
            status == UrlReputationStatus.NO_MATCH
        ) {
            stringResource(R.string.content_link_local_scope)
        } else {
            null
        }
        ContentVerdictHero(verdict.verdict, description = detail?.let { stringResource(it) })
        ContentSubject(
            result.host,
            label = if (retry || quiet) null else stringResource(UiR.string.ui_destination_host)
        )
        coverageNotice?.let { ContentNote(SecureXIcons.Globe, stringResource(it), Tone.CAUTION) }
        if (quiet) {
            Column {
                ContentVerdictDetails(
                    verdict,
                    title = stringResource(R.string.content_link_local_completed),
                    supporting = stringResource(R.string.content_link_local_completed_body),
                    icon = SecureXIcons.DevicePhone,
                    link = result,
                    coverage = localCoverage
                )
                ContentDivider()
                ContentRow(
                    SecureXIcons.Globe,
                    stringResource(R.string.content_link_reputation_title),
                    stringResource(R.string.content_link_no_match)
                )
            }
            ContentNote(SecureXIcons.Info, stringResource(R.string.content_link_changeable))
        } else {
            ContentVerdictAdvice(verdict, message = retry && verdict.verdict == Verdict.UNCERTAIN)
            if (leadEvidence != null) {
                if (verdict.verdict == Verdict.PHISHING || verdict.verdict == Verdict.SUSPICIOUS) {
                    ContentSectionTitle(stringResource(UiR.string.content_warning_reason))
                }
                Column {
                    ContentEvidenceRow(
                        leadEvidence,
                        if (verdict.verdict ==
                            Verdict.PHISHING
                        ) {
                            Tone.REVIEW
                        } else {
                            Tone.CAUTION
                        }
                    )
                    ContentDivider()
                }
            }
            ContentVerdictDetails(
                verdict,
                link = result,
                coverage = localCoverage,
                topEvidenceShown =
                    leadEvidence != null
            )
        }
        if (quota != null) OnlineQuotaCaption(quota)
        if (state.historyFailed) {
            ContentNote(
                SecureXIcons.Info,
                stringResource(R.string.urlscanner_history_failed),
                Tone.CAUTION
            )
        }
    }
}
