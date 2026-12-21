package com.securex.feature.smsscanner

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.EngineKind
import com.securex.core.model.EvidenceType
import com.securex.core.model.SmsLinkCheck
import com.securex.core.model.SmsLinkStatus
import com.securex.core.model.Verdict
import com.securex.core.ui.R as UiR
import com.securex.core.ui.content.ContentButton
import com.securex.core.ui.content.ContentButtonStyle
import com.securex.core.ui.content.ContentDisclosure
import com.securex.core.ui.content.ContentDivider
import com.securex.core.ui.content.ContentNote
import com.securex.core.ui.content.ContentRow
import com.securex.core.ui.content.ContentSectionTitle
import com.securex.core.ui.content.ContentSubject
import com.securex.core.ui.content.ContentToolPage
import com.securex.core.ui.verdict.ContentDecision
import com.securex.core.ui.verdict.ContentDestination
import com.securex.core.ui.verdict.ContentEvidenceRow
import com.securex.core.ui.verdict.ContentTechnicalValue
import com.securex.core.ui.verdict.ContentVerdictAdvice
import com.securex.core.ui.verdict.ContentVerdictDetails
import com.securex.core.ui.verdict.contentVerdictLabel

@Composable
internal fun SmsResultPage(
    state: SmsScannerUiState.Success,
    onSelectLink: (Int) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit,
    onReviewLink: ((String) -> Unit)? = null
) {
    val result = state.result
    val selected = state.selectedLink
    if (selected != null) {
        SmsLinkPage(result.links[selected], state.hostAt(selected), onBack, onReviewLink)
        return
    }
    val verdict = result.verdict
    ContentToolPage(
        title = stringResource(R.string.sms_result),
        onBack = onBack,
        actions = {
            ContentButton(
                stringResource(R.string.sms_clear),
                SecureXIcons.Trash,
                onClear,
                ContentButtonStyle.OUTLINE
            )
        }
    ) {
        ContentDecision(
            verdict = verdict.verdict,
            title = if (verdict.verdict == Verdict.SUSPICIOUS) {
                stringResource(R.string.content_message_review)
            } else {
                contentVerdictLabel(verdict.verdict)
            },
            description = when (verdict.verdict) {
                Verdict.UNCERTAIN -> stringResource(UiR.string.ui_verdict_uncertain_body)

                Verdict.NO_SIGNIFICANT_RISK ->
                    stringResource(UiR.string.ui_verdict_no_significant_risk_body)

                Verdict.SUSPICIOUS -> stringResource(R.string.sms_manual_review)

                Verdict.PHISHING -> stringResource(R.string.sms_manual_high)
            },
            senderNotice = stringResource(R.string.content_message_sender)
        )
        val visibleReasons = verdict.evidence.take(2).takeWhile {
            it.type != EvidenceType.SMS_URGENCY && it.type != EvidenceType.SMS_IMPERSONATION
        }.ifEmpty { verdict.evidence.take(1) }
        visibleReasons.forEach { ContentEvidenceRow(it, Tone.CAUTION) }
        ContentVerdictAdvice(verdict, message = true)
        if (!result.detectorFailed && verdict.engine.kind == EngineKind.LOCAL_RULES) {
            ContentNote(
                SecureXIcons.Alert,
                stringResource(R.string.sms_manual_unavailable),
                Tone.CAUTION
            )
        }
        if (result.detectorFailed) {
            ContentNote(
                SecureXIcons.Alert,
                stringResource(R.string.sms_detector_failed),
                Tone.CAUTION
            )
        }
        if (result.links.isNotEmpty()) ContentSectionTitle(stringResource(R.string.sms_links))
        if (result.links.isEmpty()) {
            ContentNote(
                SecureXIcons.Info,
                stringResource(R.string.sms_no_links)
            )
        }
        Column(
            Modifier.clip(SecureXShapes.card).background(SecureXTheme.colors.paper)
        ) {
            result.links.forEachIndexed { index, link ->
                if (index != 0) ContentDivider()
                val host = state.hostAt(index)
                val status = link.result?.verdict?.verdict?.let { contentVerdictLabel(it) }
                    ?: stringResource(link.errorRes)
                ContentRow(
                    icon = Art.drawable.sx_solar_globe,
                    iconTile = true,
                    tone = when (link.result?.verdict?.verdict) {
                        Verdict.PHISHING -> Tone.REVIEW
                        Verdict.SUSPICIOUS -> Tone.CAUTION
                        Verdict.NO_SIGNIFICANT_RISK -> Tone.POSITIVE
                        else -> Tone.INFO
                    },
                    title = host ?: stringResource(R.string.content_message_no_host),
                    supporting = if (result.links.size > 1) {
                        stringResource(R.string.message_link_number, index + 1, status)
                    } else {
                        status
                    },
                    modifier = Modifier.clickable(role = Role.Button) {
                        onSelectLink(index)
                    }.padding(horizontal = 12.dp, vertical = 4.dp),
                    technicalTitle = host != null,
                    trailing = {
                        Icon(
                            painterResource(SecureXIcons.ChevronForward),
                            null,
                            Modifier.size(16.dp),
                            tint = SecureXTheme.colors.muted
                        )
                    }
                )
            }
        }
        if (result.omittedLinkCount > 0) {
            ContentNote(
                SecureXIcons.Info,
                pluralStringResource(
                    R.plurals.sms_links_omitted,
                    result.omittedLinkCount,
                    result.omittedLinkCount
                ),
                Tone.CAUTION
            )
        }
        ContentVerdictDetails(
            verdict,
            coverage = stringResource(R.string.sms_coverage),
            shownEvidenceCount = visibleReasons.size
        ) {
            ContentDisclosure(stringResource(R.string.redesign_message)) {
                ContentNote(Art.drawable.sx_solar_chat, result.message)
            }
        }
    }
}

@Composable
private fun SmsLinkPage(
    link: SmsLinkCheck,
    host: String?,
    onBack: () -> Unit,
    onReviewLink: ((String) -> Unit)?
) {
    val result = link.result
    ContentToolPage(
        title = stringResource(R.string.content_message_link),
        onBack = onBack,
        actions = {
            ContentButton(
                stringResource(R.string.content_message_link_return),
                SecureXIcons.ArrowBack,
                onBack,
                ContentButtonStyle.OUTLINE
            )
        }
    ) {
        val verdict = result?.verdict
        ContentDecision(
            verdict = verdict?.verdict ?: Verdict.UNCERTAIN,
            description = when (verdict?.verdict) {
                null -> stringResource(link.errorRes)

                Verdict.UNCERTAIN -> stringResource(UiR.string.ui_verdict_uncertain_body)

                Verdict.NO_SIGNIFICANT_RISK ->
                    stringResource(UiR.string.ui_verdict_no_significant_risk_body)

                else -> null
            }
        ) {
            if (host != null) ContentDestination(host, announce = true)
        }
        if (host == null) {
            ContentSubject(stringResource(R.string.content_message_no_host), forceLtr = false)
        }
        if (verdict != null) {
            ContentVerdictAdvice(verdict, message = true)
            verdict.evidence.firstOrNull()?.let { ContentEvidenceRow(it, Tone.CAUTION) }
        }
        ContentSectionTitle(stringResource(R.string.message_link_exact))
        ContentTechnicalValue(link.url)
        if (host != null && onReviewLink != null) {
            ContentNote(Art.drawable.sx_solar_lock, stringResource(R.string.message_link_scope))
            ContentButton(
                stringResource(R.string.message_link_review),
                SecureXIcons.Link,
                { onReviewLink(link.url) }
            )
        }
        if (result != null) {
            ContentVerdictDetails(
                verdict = result.verdict,
                title = stringResource(R.string.content_message_link_details),
                shownEvidenceCount = if (result.verdict.evidence.isNotEmpty()) 1 else 0
            ) {
                if (result.analyticalUrl != link.url) {
                    ContentSectionTitle(stringResource(UiR.string.ui_analytical_link))
                    ContentTechnicalValue(result.analyticalUrl)
                }
            }
        }
    }
}

private fun SmsScannerUiState.Success.hostAt(index: Int): String? =
    result.links[index].result?.host?.takeIf(String::isNotEmpty) ?: hosts.getOrNull(index)

private val SmsLinkCheck.errorRes: Int
    get() = if (status == SmsLinkStatus.INVALID) {
        R.string.sms_link_invalid
    } else {
        R.string.sms_link_failed
    }
