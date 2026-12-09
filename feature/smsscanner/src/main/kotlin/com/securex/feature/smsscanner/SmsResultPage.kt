package com.securex.feature.smsscanner

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.SmsLinkCheck
import com.securex.core.model.SmsLinkStatus
import com.securex.core.model.Verdict
import com.securex.core.ui.content.ContentButton
import com.securex.core.ui.content.ContentButtonStyle
import com.securex.core.ui.content.ContentDisclosure
import com.securex.core.ui.content.ContentDivider
import com.securex.core.ui.content.ContentNote
import com.securex.core.ui.content.ContentResultHero
import com.securex.core.ui.content.ContentRow
import com.securex.core.ui.content.ContentSectionTitle
import com.securex.core.ui.content.ContentSubject
import com.securex.core.ui.content.ContentToolPage
import com.securex.core.ui.verdict.ContentEvidenceRow
import com.securex.core.ui.verdict.ContentVerdictAdvice
import com.securex.core.ui.verdict.ContentVerdictDetails
import com.securex.core.ui.verdict.ContentVerdictHero
import com.securex.core.ui.verdict.contentVerdictLabel

@Composable
internal fun SmsResultPage(
    state: SmsScannerUiState.Success,
    onSelectLink: (Int) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    val result = state.result
    val selected = state.selectedLink
    if (selected != null) {
        SmsLinkPage(result.links[selected], state.hostAt(selected), onBack)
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
        val sender = stringResource(R.string.content_message_sender)
        when (verdict.verdict) {
            Verdict.SUSPICIOUS -> ContentResultHero(
                SecureXIcons.Message,
                stringResource(R.string.content_message_review),
                sender,
                Tone.CAUTION
            )

            Verdict.UNCERTAIN -> ContentVerdictHero(
                verdict.verdict,
                title = stringResource(R.string.content_message_review)
            )

            else -> ContentVerdictHero(verdict.verdict, description = sender)
        }
        ContentVerdictAdvice(verdict, message = true)
        if (result.detectorFailed) {
            ContentNote(
                SecureXIcons.Alert,
                stringResource(R.string.sms_detector_failed),
                Tone.CAUTION
            )
        }
        verdict.evidence.firstOrNull()?.let { ContentEvidenceRow(it, Tone.CAUTION) }
        ContentSectionTitle(stringResource(R.string.sms_links))
        if (result.links.isEmpty()) {
            ContentNote(
                SecureXIcons.Info,
                stringResource(R.string.sms_no_links)
            )
        }
        Column {
            result.links.forEachIndexed { index, link ->
                if (index != 0) ContentDivider()
                val host = state.hostAt(index)
                ContentRow(
                    icon = SecureXIcons.Link,
                    title = host ?: stringResource(R.string.content_message_no_host),
                    supporting = link.result?.verdict?.verdict?.let { contentVerdictLabel(it) }
                        ?: stringResource(link.errorRes),
                    modifier = Modifier.clickable(role = Role.Button) { onSelectLink(index) },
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
            topEvidenceShown = verdict.evidence.isNotEmpty()
        ) {
            ContentDisclosure(stringResource(R.string.redesign_message)) {
                ContentNote(SecureXIcons.Message, result.message)
            }
        }
    }
}

@Composable
private fun SmsLinkPage(link: SmsLinkCheck, host: String?, onBack: () -> Unit) {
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
        ContentVerdictHero(
            result?.verdict?.verdict ?: Verdict.UNCERTAIN,
            description = stringResource(R.string.content_message_link_subject)
        )
        ContentSubject(
            host ?: stringResource(R.string.content_message_no_host),
            forceLtr =
                host != null
        )
        if (result == null) {
            ContentNote(SecureXIcons.Alert, stringResource(link.errorRes), Tone.CAUTION)
        } else {
            if (result.verdict.verdict == Verdict.UNCERTAIN) {
                ContentNote(
                    SecureXIcons.Info,
                    stringResource(com.securex.core.ui.R.string.ui_verdict_uncertain_body)
                )
            }
            ContentVerdictAdvice(result.verdict, message = true)
            ContentVerdictDetails(
                result.verdict,
                stringResource(R.string.content_message_link_details),
                result
            )
        }
    }
}

private fun SmsScannerUiState.Success.hostAt(index: Int): String? =
    result.links[index].result?.host?.takeIf(String::isNotEmpty) ?: hosts.getOrNull(index)

private val SmsLinkCheck.errorRes: Int
    get() = if (status ==
        SmsLinkStatus.INVALID
    ) {
        R.string.sms_link_invalid
    } else {
        R.string.sms_link_failed
    }
