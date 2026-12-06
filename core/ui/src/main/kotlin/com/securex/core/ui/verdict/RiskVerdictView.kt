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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.securex.core.designsystem.component.SecureXDisclosure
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
fun RiskVerdictView(
    verdict: RiskVerdict,
    modifier: Modifier = Modifier,
    rulesCoverage: String? = null,
    compact: Boolean = false,
    showUrlCoverage: Boolean = true,
    urlCoverageNote: String? = null
) {
    var expanded by remember(verdict, compact) { mutableStateOf(false) }
    var technicalDetails by remember(verdict) { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SecureXSpacing.sm)
    ) {
        if (verdict.isDevelopmentResult) {
            SecureXNote(
                icon = SecureXIcons.Alert,
                title = stringResource(R.string.ui_development_result_title),
                body = stringResource(R.string.ui_development_result_body),
                tone = Tone.NEUTRAL
            )
        }

        VerdictHeadline(verdict)
        urlCoverageNote?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = SecureXTheme.colors.muted)
        }

        if (showUrlCoverage && verdict.engine.kind == EngineKind.LOCAL_RULES) {
            SecureXNote(
                icon = SecureXIcons.Info,
                title = stringResource(R.string.ui_rules_title),
                body = rulesCoverage ?: stringResource(R.string.ui_rules_body),
                tone = Tone.INFO
            )
        }

        if (showUrlCoverage && verdict.engine.kind == EngineKind.ON_DEVICE_MODEL &&
            verdict.engine.version in setOf("url-local-1", "url-local-2")
        ) {
            SecureXNote(
                icon = SecureXIcons.Info,
                title = stringResource(R.string.ui_url_model_coverage_title),
                body = stringResource(R.string.ui_url_model_coverage_body),
                tone = Tone.INFO
            )
        }

        // Safety guidance stays visible even when per-link evidence is collapsed.
        SecureXSectionTitle(stringResource(R.string.ui_section_next_step))
        com.securex.core.designsystem.component.SecureXCard {
            verdict.recommendedActions.forEach { action ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        painterResource(SecureXIcons.Shield),
                        null,
                        Modifier.size(22.dp),
                        tint = SecureXTheme.colors.blueText
                    )
                    Text(
                        stringResource(action.labelRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecureXTheme.colors.ink
                    )
                }
            }
        }
        SecureXDisclosure(
            title = stringResource(
                if (compact) {
                    if (expanded) R.string.ui_hide_evidence else R.string.ui_show_evidence
                } else {
                    R.string.ui_section_why
                }
            ),
            expanded = expanded,
            onToggle = { expanded = !expanded },
            stateLabel = stringResource(
                if (expanded) R.string.redesign_expanded else R.string.redesign_collapsed
            )
        ) {
            SecureXSectionTitle(stringResource(R.string.ui_section_why))
            if (verdict.evidence.isEmpty()) {
                SecureXNote(
                    icon = SecureXIcons.Info,
                    title = stringResource(R.string.ui_no_indicators),
                    body = stringResource(
                        if (verdict.engine.version in setOf("url-local-1", "url-local-2")) {
                            R.string.ui_url_model_no_indicators_body
                        } else {
                            R.string.ui_no_indicators_body
                        }
                    ),
                    tone = Tone.NEUTRAL
                )
            } else {
                SecureXListGroup {
                    verdict.evidence.forEachIndexed { index, evidence ->
                        if (index > 0) SecureXListDivider()
                        SecureXNavRow(
                            icon = SecureXIcons.Info,
                            title = stringResource(evidence.type.titleRes),
                            supporting = stringResource(evidence.type.bodyRes),
                            tone = Tone.NEUTRAL
                        )
                    }
                }
            }
        }
        SecureXNavRow(
            SecureXIcons.Info,
            stringResource(
                if (technicalDetails) R.string.ui_hide_technical else R.string.ui_show_technical
            ),
            tone = Tone.NEUTRAL,
            onClick = { technicalDetails = !technicalDetails }
        )
        if (technicalDetails) {
            Text(
                stringResource(
                    R.string.ui_engine_policy,
                    verdict.engine.version,
                    verdict.policyVersion
                ),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = SecureXSpacing.xs),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(SecureXIcons.Lock),
                contentDescription = null,
                tint = SecureXTheme.colors.muted,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.ui_analyzed_on_device),
                style = MaterialTheme.typography.bodySmall,
                color = SecureXTheme.colors.muted,
                modifier = Modifier.padding(start = SecureXSpacing.xxs)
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
        horizontalArrangement = Arrangement.spacedBy(SecureXSpacing.sm)
    ) {
        Icon(
            painterResource(verdict.verdict.icon),
            contentDescription = null,
            tint = tones.accent,
            modifier = Modifier.size(28.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SecureXSpacing.xxs)
        ) {
            Text(
                text = stringResource(verdict.verdict.titleRes),
                style = MaterialTheme.typography.headlineSmall,
                color = SecureXTheme.colors.ink
            )
            Text(
                text = stringResource(verdict.verdict.bodyRes),
                style = MaterialTheme.typography.bodyMedium,
                color = SecureXTheme.colors.ink
            )
            Text(
                text = stringResource(
                    R.string.ui_confidence_label,
                    stringResource(verdict.confidence.labelRes)
                ),
                style = MaterialTheme.typography.labelMedium,
                color = tones.accent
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
                evidence = listOf(
                    Evidence(EvidenceType.DEVELOPMENT_PLACEHOLDER, EvidenceSource.DEVELOPMENT_STUB)
                ),
                recommendedActions = listOf(RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL),
                engine = EngineInfo(EngineKind.DEVELOPMENT_STUB, "preview"),
                policyVersion = "preview"
            ),
            modifier = Modifier.padding(SecureXSpacing.page)
        )
    }
}
