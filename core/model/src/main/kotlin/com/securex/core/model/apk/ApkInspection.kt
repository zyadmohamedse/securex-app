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

sealed interface ApkInspection {
    data class Report(
        val packageName: String,
        val versionCode: Long,
        val publisher: ApkPublisherCheck,
        val capabilities: Set<ApkCapability>
    ) : ApkInspection

    data object Unreadable : ApkInspection
    data object TooLarge : ApkInspection
}
