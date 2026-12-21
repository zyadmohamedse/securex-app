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
        EvidenceType.URL_MODEL_WARNING -> R.string.ui_evidence_url_model_title
        EvidenceType.URL_REPUTATION_MATCH -> R.string.ui_evidence_url_reputation_title
        EvidenceType.IP_ADDRESS_HOST -> R.string.ui_evidence_ip_title
        EvidenceType.INTERNATIONALIZED_HOST -> R.string.ui_evidence_idn_title
        EvidenceType.MIXED_SCRIPT_HOST -> R.string.ui_evidence_mixed_title
        EvidenceType.DEEP_SUBDOMAINS -> R.string.ui_evidence_deep_title
        EvidenceType.USER_INFO_TRICK -> R.string.ui_evidence_userinfo_title
        EvidenceType.UNUSUAL_PORT -> R.string.ui_evidence_port_title
        EvidenceType.SHORTENED_URL -> R.string.ui_evidence_short_title
        EvidenceType.BRAND_OUTSIDE_OFFICIAL_DOMAIN -> R.string.ui_evidence_brand_title
        EvidenceType.SMS_URGENCY -> R.string.ui_evidence_urgency_title
        EvidenceType.SMS_OTP_REQUEST -> R.string.ui_evidence_otp_title
        EvidenceType.SMS_CREDENTIAL_REQUEST -> R.string.ui_evidence_credential_title
        EvidenceType.SMS_PAYMENT_PRESSURE -> R.string.ui_evidence_payment_title
        EvidenceType.SMS_IMPERSONATION -> R.string.ui_evidence_impersonation_title
        EvidenceType.SMS_SUSPICIOUS_LINK -> R.string.ui_evidence_sms_link_title
        EvidenceType.SMS_REMOTE_ACCESS -> R.string.ui_evidence_remote_title
        EvidenceType.SMS_MONEY_REDIRECTION -> R.string.ui_evidence_redirect_title
    }

@get:StringRes
internal val EvidenceType.bodyRes: Int
    get() = when (this) {
        EvidenceType.DEVELOPMENT_PLACEHOLDER -> R.string.ui_evidence_development_placeholder_body
        EvidenceType.URL_MODEL_WARNING -> R.string.ui_evidence_url_model_body
        EvidenceType.URL_REPUTATION_MATCH -> R.string.ui_evidence_url_reputation_body
        EvidenceType.IP_ADDRESS_HOST -> R.string.ui_evidence_ip_body
        EvidenceType.INTERNATIONALIZED_HOST -> R.string.ui_evidence_idn_body
        EvidenceType.MIXED_SCRIPT_HOST -> R.string.ui_evidence_mixed_body
        EvidenceType.DEEP_SUBDOMAINS -> R.string.ui_evidence_deep_body
        EvidenceType.USER_INFO_TRICK -> R.string.ui_evidence_userinfo_body
        EvidenceType.UNUSUAL_PORT -> R.string.ui_evidence_port_body
        EvidenceType.SHORTENED_URL -> R.string.ui_evidence_short_body
        EvidenceType.BRAND_OUTSIDE_OFFICIAL_DOMAIN -> R.string.ui_evidence_brand_body
        EvidenceType.SMS_URGENCY -> R.string.ui_evidence_urgency_body
        EvidenceType.SMS_OTP_REQUEST -> R.string.ui_evidence_otp_body
        EvidenceType.SMS_CREDENTIAL_REQUEST -> R.string.ui_evidence_credential_body
        EvidenceType.SMS_PAYMENT_PRESSURE -> R.string.ui_evidence_payment_body
        EvidenceType.SMS_IMPERSONATION -> R.string.ui_evidence_impersonation_body
        EvidenceType.SMS_SUSPICIOUS_LINK -> R.string.ui_evidence_sms_link_body
        EvidenceType.SMS_REMOTE_ACCESS -> R.string.ui_evidence_remote_body
        EvidenceType.SMS_MONEY_REDIRECTION -> R.string.ui_evidence_redirect_body
    }

@get:StringRes
internal val RecommendedAction.labelRes: Int
    get() = when (this) {
        RecommendedAction.DO_NOT_OPEN -> R.string.ui_action_do_not_open
        RecommendedAction.VERIFY_THROUGH_OFFICIAL_CHANNEL -> R.string.ui_action_verify_official
        RecommendedAction.PROCEED_WITH_CARE -> R.string.ui_action_proceed_with_care
        RecommendedAction.NO_ACTION_NEEDED -> R.string.ui_action_no_action_needed
    }
