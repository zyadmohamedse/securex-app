package com.securex.core.domain.apk

import com.securex.core.model.apk.ApkPublisherCheck
import com.securex.core.model.apk.ApkReference
import org.junit.Assert.assertEquals
import org.junit.Test

class ApkPublisherCheckTest {
    private val signal = ApkReference.SIGNAL_WEBSITE
    private val signalPackage = "org.thoughtcrime.securesms"
    private val expectedSigner =
        "4B:E4:F6:CD:5B:E8:44:08:3E:90:02:79:DC:82:2A:F6:" +
            "5A:54:7F:EC:C2:6A:BA:7F:F1:F5:20:3A:45:51:8C:D8"
    private val signer = expectedSigner.replace(":", "").lowercase()
    private val differentSigner = "0".repeat(64)

    @Test
    fun bothExpectedPackageAndCurrentSignerMustMatch() {
        assertEquals(
            ApkPublisherCheck.MATCH,
            checkApkPublisher(signal, signalPackage, setOf(signer))
        )
        assertEquals(
            ApkPublisherCheck.DIFFERENT_PACKAGE,
            checkApkPublisher(signal, "com.example.fixture", setOf(signer))
        )
        assertEquals(
            ApkPublisherCheck.DIFFERENT_SIGNER,
            checkApkPublisher(signal, signalPackage, setOf(differentSigner))
        )
        assertEquals(
            ApkPublisherCheck.DIFFERENT_SIGNER,
            checkApkPublisher(signal, signalPackage, setOf(signer, differentSigner))
        )
    }

    @Test
    fun missingReferenceAndUnverifiedSignatureStayInconclusive() {
        assertEquals(
            ApkPublisherCheck.NO_REFERENCE,
            checkApkPublisher(null, signalPackage, setOf(signer))
        )
        assertEquals(
            ApkPublisherCheck.SIGNATURE_UNAVAILABLE,
            checkApkPublisher(signal, signalPackage, null)
        )
        assertEquals(
            ApkPublisherCheck.SIGNATURE_UNAVAILABLE,
            checkApkPublisher(signal, signalPackage, emptySet())
        )
    }
}
