package com.securex.core.ui.verdict

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXListDivider
import com.securex.core.designsystem.component.SecureXListGroup
import com.securex.core.designsystem.component.SecureXNavRow
import com.securex.core.designsystem.component.SecureXNote
import com.securex.core.designsystem.component.SecureXSectionTitle
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.component.colors
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXSpacing
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
import com.securex.core.model.RecommendedAction
import com.securex.core.model.RiskVerdict
import com.securex.core.model.Severity
import com.securex.core.model.Verdict
import com.securex.core.ui.R

/**
 * Shows any [RiskVerdict] (URL today, SMS in Phase 4) in three layers (Phase 0.5, U-09):
 * the conclusion first, then the reasons, then the recommended next step.
 */
@Composable
fun RiskVerdictView(verdict: RiskVerdict, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm)) {
        if (verdict.isDevelopmentResult) {
            SecureXNote(
                icon = SecureXIcons.Alert,
                title = stringResource(R.string.ui_development_result_title),
                body = stringResource(R.string.ui_development_result_body),
                tone = Tone.NEUTRAL,
            )
        }

        VerdictHeadline(verdict)

        SecureXSectionTitle(stringResource(R.string.ui_section_why))
        SecureXListGroup {
            verdict.evidence.forEachIndexed { index, evidence ->
                if (index > 0) SecureXListDivider()
                SecureXNavRow(
                    icon = SecureXIcons.Info,
                    title = stringResource(evidence.type.titleRes),
                    supporting = stringResource(evidence.type.bodyRes),
                    tone = Tone.NEUTRAL,
                )
            }
        }

        SecureXSectionTitle(stringResource(R.string.ui_section_next_step))
        verdict.recommendedActions.forEach { action ->
            SecureXNote(icon = SecureXIcons.Shield, title = stringResource(action.labelRes), tone = Tone.POSITIVE)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = SecureXSpacing.xs),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(SecureXIcons.Lock),
                contentDescription = null,
                tint = SecureXTheme.colors.muted,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = stringResource(R.string.ui_analyzed_on_device),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted,
                modifier = Modifier.padding(start = SecureXSpacing.xxs),
            )
        }
    }
}

@Composable
private fun VerdictHeadline(verdict: RiskVerdict) {
    val tones = verdict.verdict.tone.colors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(SecureXShapes.card)
            .background(tones.container)
            .padding(SecureXSpacing.md)
            .semantics { liveRegion = LiveRegionMode.Polite }, // TalkBack announces the new result
        horizontalArrangement = Arrangement.spacedBy(SecureXSpacing.sm),
    ) {
        Icon(
            painterResource(verdict.verdict.icon),
            contentDescription = null,
            tint = tones.accent,
            modifier = Modifier.size(28.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(SecureXSpacing.xxs)) {
            Text(
                text = stringResource(verdict.verdict.titleRes),
                style = MaterialTheme.typography.headlineSmall,
                color = SecureXTheme.colors.ink,
            )
            Text(
                text = stringResource(verdict.verdict.bodyRes),
                style = MaterialTheme.typography.bodyMedium,
                color = SecureXTheme.colors.ink,
            )
            Text(
                text = stringResource(R.string.ui_confidence_label, stringResource(verdict.confidence.labelRes)),
                style = MaterialTheme.typography.labelMedium,
                color = tones.accent,
            )
        }
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun RiskVerdictViewPreview() {
    SecureXTheme {
        RiskVerdictView(
            RiskVerdict(
                verdict = Verdict.UNCERTAIN,
                severity = Severity.LOW,
                confidence = Confidence.LOW,
                evidence = listOf(Evidence(EvidenceType.DEVELOPMENT_PLACEHOLDER, EvidenceSource.DEVELOPMENT_STUB)),
                recommendedActions = listOf(RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL),
                engine = EngineInfo(EngineKind.DEVELOPMENT_STUB, "preview"),
                policyVersion = "preview",
            ),
            modifier = Modifier.padding(SecureXSpacing.page),
        )
    }
}
