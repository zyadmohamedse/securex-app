package com.securex.core.ui.verdict

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.component.SecureXDevicePanel
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.designsystem.theme.ToolTint
import com.securex.core.model.EngineKind
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceType
import com.securex.core.model.RecommendedAction
import com.securex.core.model.RiskVerdict
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.Verdict
import com.securex.core.ui.R
import com.securex.core.ui.content.ContentDisclosure
import com.securex.core.ui.content.ContentNote
import com.securex.core.ui.content.ContentResultHero
import com.securex.core.ui.content.ContentRow

@Composable
fun contentVerdictLabel(verdict: Verdict): String = stringResource(verdict.titleRes)

/** The illustration follows the policy verdict, never an individual signal or lookup. */
@Composable
fun ContentDecision(
    verdict: Verdict,
    description: String?,
    title: String = contentVerdictLabel(verdict),
    senderNotice: String? = null,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    val (art, tint) = when (verdict) {
        Verdict.PHISHING -> Art.drawable.sx_art_error to ToolTint.CONCERN
        Verdict.SUSPICIOUS -> Art.drawable.sx_art_neutral to ToolTint.PACKAGE
        Verdict.UNCERTAIN -> Art.drawable.sx_art_unknown to ToolTint.INCONCLUSIVE
        Verdict.NO_SIGNIFICANT_RISK -> Art.drawable.sx_art_completed to ToolTint.CONFIRMED
    }
    SecureXDevicePanel(
        title = title,
        description = description,
        artwork = art,
        tint = tint,
        badge = senderNotice,
        badgeIcon = Art.drawable.sx_solar_profile,
        content = content
    )
}

@Composable
fun ContentVerdictHero(verdict: Verdict, title: String? = null, description: String? = null) {
    val icon = when (verdict) {
        Verdict.NO_SIGNIFICANT_RISK -> SecureXIcons.Check
        Verdict.UNCERTAIN -> SecureXIcons.Help
        else -> verdict.icon
    }
    ContentResultHero(
        icon,
        title ?: contentVerdictLabel(verdict),
        description ?: stringResource(verdict.bodyRes),
        verdict.tone
    )
}

@Composable
fun ContentVerdictAdvice(verdict: RiskVerdict, message: Boolean = false) {
    if (verdict.isDevelopmentResult) {
        ContentNote(
            SecureXIcons.Info,
            stringResource(R.string.ui_development_result_body),
            Tone.CAUTION
        )
    }
    val tone = when (verdict.verdict) {
        Verdict.PHISHING -> Tone.REVIEW
        Verdict.SUSPICIOUS, Verdict.UNCERTAIN -> Tone.CAUTION
        Verdict.NO_SIGNIFICANT_RISK -> Tone.NEUTRAL
    }
    val icon = if (tone == Tone.NEUTRAL) SecureXIcons.Info else SecureXIcons.Alert
    val actions = verdict.recommendedActions
    if (actions ==
        listOf(RecommendedAction.DO_NOT_OPEN, RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL)
    ) {
        ContentNote(icon, stringResource(R.string.content_link_avoid), tone)
    } else {
        actions.forEach { action ->
            val label = if (message &&
                action == RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL
            ) {
                R.string.content_verify_message
            } else {
                action.labelRes
            }
            ContentNote(icon, stringResource(label), tone)
        }
    }
}

@Composable
fun ContentEvidenceRow(evidence: Evidence, tone: Tone) {
    val icon = when (evidence.type) {
        EvidenceType.URL_REPUTATION_MATCH -> SecureXIcons.Globe
        EvidenceType.SMS_URGENCY -> SecureXIcons.Clock
        EvidenceType.SMS_SUSPICIOUS_LINK, EvidenceType.USER_INFO_TRICK -> SecureXIcons.Link
        else -> SecureXIcons.Info
    }
    val urgency = evidence.type == EvidenceType.SMS_URGENCY
    ContentRow(
        icon,
        stringResource(if (urgency) R.string.content_urgency_title else evidence.type.titleRes),
        stringResource(if (urgency) R.string.content_urgency_body else evidence.type.bodyRes),
        tone
    )
}

@Composable
fun ContentVerdictDetails(
    verdict: RiskVerdict,
    title: String = stringResource(R.string.content_check_details),
    link: UrlAnalysisResult? = null,
    coverage: String? = null,
    topEvidenceShown: Boolean = false,
    supporting: String? = null,
    icon: Int = SecureXIcons.List,
    extraDetails: @Composable (() -> Unit)? = null
) {
    val colors = SecureXTheme.colors
    ContentDisclosure(title, supporting, icon) {
        val scope = coverage ?: when (verdict.engine.kind) {
            EngineKind.LOCAL_RULES -> stringResource(R.string.ui_rules_body)
            EngineKind.ON_DEVICE_MODEL -> stringResource(R.string.ui_url_model_coverage_body)
            else -> null
        }
        scope?.let { ContentNote(SecureXIcons.Info, it) }
        val evidence = if (topEvidenceShown) verdict.evidence.drop(1) else verdict.evidence
        evidence.forEach { ContentEvidenceRow(it, Tone.NEUTRAL) }
        Text(
            stringResource(
                R.string.ui_confidence_label,
                stringResource(verdict.confidence.labelRes)
            ),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted
        )
        if (link != null) {
            Text(stringResource(R.string.ui_submitted_link), color = colors.muted)
            ContentTechnicalValue(link.analyzedUrl)
            if (link.analyticalUrl != link.analyzedUrl) {
                Text(stringResource(R.string.ui_analytical_link), color = colors.muted)
                ContentTechnicalValue(link.analyticalUrl)
            }
        }
        Text(
            stringResource(
                R.string.ui_engine_policy,
                verdict.engine.version,
                verdict.policyVersion
            ),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted
        )
        extraDetails?.invoke()
    }
}

@Composable
fun ContentTechnicalValue(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
        color = SecureXTheme.colors.ink
    )
}
