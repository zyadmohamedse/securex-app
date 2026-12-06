package com.securex.core.domain.apk

import com.securex.core.model.apk.ApkInspection
import com.securex.core.model.apk.ApkPublisherCheck
import com.securex.core.model.apk.ApkReference

enum class ApkInspectionStage { READING, FINGERPRINT, DECLARATIONS }

interface ApkInspector {
    suspend fun inspect(documentUri: String, reference: ApkReference?): ApkInspection

    suspend fun inspect(
        documentUri: String,
        reference: ApkReference?,
        onProgress: suspend (ApkInspectionStage, String?) -> Unit
    ): ApkInspection = inspect(documentUri, reference)
}

/** A null signer set means the platform did not establish a verified identity. */
fun checkApkPublisher(
    reference: ApkReference?,
    packageName: String,
    signerFingerprints: Set<String>?
): ApkPublisherCheck {
    if (reference == null) return ApkPublisherCheck.NO_REFERENCE
    if (signerFingerprints.isNullOrEmpty()) return ApkPublisherCheck.SIGNATURE_UNAVAILABLE

    val (expectedPackage, acceptedSigners) = when (reference) {
        ApkReference.SIGNAL_WEBSITE -> "org.thoughtcrime.securesms" to setOf(
            // Current 4096-bit website signing certificate.
            // https://signal.org/android/apk/
            "4be4f6cd5be844083e900279dc822af65a547fecc26aba7ff1f5203a45518cd8"
        )
    }
    return when {
        packageName != expectedPackage -> ApkPublisherCheck.DIFFERENT_PACKAGE
        signerFingerprints.singleOrNull() in acceptedSigners -> ApkPublisherCheck.MATCH
        else -> ApkPublisherCheck.DIFFERENT_SIGNER
    }
}
