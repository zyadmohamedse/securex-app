package com.securex.core.model.apk

enum class ApkReference(val officialUrl: String) {
    SIGNAL_WEBSITE("https://signal.org/download/")
}

enum class ApkPublisherCheck {
    MATCH,
    DIFFERENT_PACKAGE,
    DIFFERENT_SIGNER,
    NO_REFERENCE,
    SIGNATURE_UNAVAILABLE
}

enum class ApkCapability {
    ACCESSIBILITY_SERVICE,
    READ_SMS,
    RECEIVE_SMS
}

enum class ApkMalwareCampaign(val catalogId: Int) {
    SPYLOAN(1),
    PROMPTSPY_REPORT(2),
    PROSPY_TOSPY(3),
    BADBAZAAR(4),
    EVILVIDEO(5),
    GRAVITYRAT(6),
    KAMRAN(7),
    NGATE(8),
    VAJRASPY(9),
    GHOSTCHAT(10),
    DROIDWARE_V2(11),
    ZIMPERIUM_ZLABS(12)
}

sealed interface ApkMalwareCheck {
    data class KnownMatch(val campaign: ApkMalwareCampaign, val version: String) : ApkMalwareCheck
    data class NoKnownMatch(val referenceCount: Int, val version: String) : ApkMalwareCheck
    data object Unavailable : ApkMalwareCheck
}

data class ApkManifestEvidence(
    val packageName: String,
    val versionCode: Long,
    val publisher: ApkPublisherCheck,
    val capabilities: Set<ApkCapability>
)

sealed interface ApkInspection {
    data class Report(val malware: ApkMalwareCheck, val manifest: ApkManifestEvidence?) :
        ApkInspection

    data object Unreadable : ApkInspection
    data object TooLarge : ApkInspection
}
