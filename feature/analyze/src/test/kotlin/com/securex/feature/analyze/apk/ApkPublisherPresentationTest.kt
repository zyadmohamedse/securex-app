package com.securex.feature.analyze.apk

import com.securex.core.designsystem.R as Art
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.model.apk.ApkPublisherCheck
import org.junit.Assert.assertEquals
import org.junit.Test

class ApkPublisherPresentationTest {
    @Test
    fun onlyAMatchingPublisherGetsTheCheckedShield() {
        assertEquals(Art.drawable.sx_solar_protection, publisherSymbol(ApkPublisherCheck.MATCH))
        assertEquals(SecureXIcons.Question, publisherSymbol(ApkPublisherCheck.NO_REFERENCE))
        assertEquals(
            SecureXIcons.Question,
            publisherSymbol(ApkPublisherCheck.SIGNATURE_UNAVAILABLE)
        )
        assertEquals(SecureXIcons.Alert, publisherSymbol(ApkPublisherCheck.DIFFERENT_SIGNER))
        assertEquals(SecureXIcons.Alert, publisherSymbol(ApkPublisherCheck.DIFFERENT_PACKAGE))
    }
}
