package com.securex.core.ui.verdict

import androidx.annotation.StringRes
import com.securex.core.designsystem.component.Tone
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.model.Confidence
import com.securex.core.model.EvidenceType
import com.securex.core.model.RecommendedAction
import com.securex.core.model.Verdict
import com.securex.core.ui.R

/*
 * Presentation mapping: domain codes → words, colors and icons.
 *
 * This is the ONLY place where a verdict becomes text. The domain returns codes, so the same
 * result can be shown in Arabic or English. No security decision is made here.
 */

internal val Verdict.tone: Tone
    get() = when (this) {
        Verdict.NO_SIGNIFICANT_RISK -> Tone.POSITIVE
        Verdict.SUSPICIOUS -> Tone.CAUTION
        Verdict.PHISHING -> Tone.REVIEW
        Verdict.UNCERTAIN -> Tone.INFO
    }

internal val Verdict.icon: Int
    get() = when (this) {
        Verdict.NO_SIGNIFICANT_RISK -> SecureXIcons.Shield
        Verdict.SUSPICIOUS, Verdict.PHISHING -> SecureXIcons.Alert
        Verdict.UNCERTAIN -> SecureXIcons.Info
    }

@get:StringRes
internal val Verdict.titleRes: Int
    get() = when (this) {
        Verdict.NO_SIGNIFICANT_RISK -> R.string.ui_verdict_no_significant_risk_title
        Verdict.SUSPICIOUS -> R.string.ui_verdict_suspicious_title
        Verdict.PHISHING -> R.string.ui_verdict_phishing_title
        Verdict.UNCERTAIN -> R.string.ui_verdict_uncertain_title
    }

@get:StringRes
internal val Verdict.bodyRes: Int
    get() = when (this) {
        Verdict.NO_SIGNIFICANT_RISK -> R.string.ui_verdict_no_significant_risk_body
        Verdict.SUSPICIOUS -> R.string.ui_verdict_suspicious_body
        Verdict.PHISHING -> R.string.ui_verdict_phishing_body
        Verdict.UNCERTAIN -> R.string.ui_verdict_uncertain_body
    }

@get:StringRes
internal val Confidence.labelRes: Int
    get() = when (this) {
        Confidence.LOW -> R.string.ui_confidence_low
        Confidence.MEDIUM -> R.string.ui_confidence_medium
        Confidence.HIGH -> R.string.ui_confidence_high
    }

@get:StringRes
internal val EvidenceType.titleRes: Int
    get() = when (this) {
        EvidenceType.DEVELOPMENT_PLACEHOLDER -> R.string.ui_evidence_development_placeholder_title
    }

@get:StringRes
internal val EvidenceType.bodyRes: Int
    get() = when (this) {
        EvidenceType.DEVELOPMENT_PLACEHOLDER -> R.string.ui_evidence_development_placeholder_body
    }

@get:StringRes
internal val RecommendedAction.labelRes: Int
    get() = when (this) {
        RecommendedAction.DO_NOT_OPEN -> R.string.ui_action_do_not_open
        RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL -> R.string.ui_action_verify_official
        RecommendedAction.PROCEED_WITH_CARE -> R.string.ui_action_proceed_with_care
        RecommendedAction.NO_ACTION_NEEDED -> R.string.ui_action_no_action_needed
    }
