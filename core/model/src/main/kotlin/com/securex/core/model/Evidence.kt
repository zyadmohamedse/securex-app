package com.securex.core.model

/**
 * One reason behind a result. Evidence is the common building block of every detector (C-05).
 *
 * It carries a [type] code instead of a sentence, so the UI can explain it in Arabic or English.
 */
data class Evidence(val type: EvidenceType, val source: EvidenceSource)

/** What kind of observation this is. New types are added together with the detector that produces them. */
enum class EvidenceType {
    /** Produced by a development stub. Proves the flow works; says nothing about the input. */
    DEVELOPMENT_PLACEHOLDER,
    URL_MODEL_WARNING,
    URL_REPUTATION_MATCH,
    IP_ADDRESS_HOST,
    INTERNATIONALIZED_HOST,
    MIXED_SCRIPT_HOST,
    DEEP_SUBDOMAINS,
    USER_INFO_TRICK,
    UNUSUAL_PORT,
    SHORTENED_URL,
    BRAND_OUTSIDE_OFFICIAL_DOMAIN,
    SMS_URGENCY,
    SMS_OTP_REQUEST,
    SMS_CREDENTIAL_REQUEST,
    SMS_PAYMENT_PRESSURE,
    SMS_IMPERSONATION,
    SMS_SUSPICIOUS_LINK,
    SMS_REMOTE_ACCESS,
    SMS_MONEY_REDIRECTION
}

/** Where a piece of evidence came from (provenance). */
enum class EvidenceSource {
    RULE,
    HEURISTIC,
    ON_DEVICE_MODEL,
    EXTERNAL_REPUTATION,
    DEVELOPMENT_STUB
}
