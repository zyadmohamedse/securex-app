package com.securex.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UrlRedactorTest {
    @Test fun `storage form drops every sensitive URL component`() {
        assertEquals(
            "example.com",
            UrlRedactor.hostOnly(
                "https://user:secret@EXAMPLE.com:8443/reset/private?token=SECRET#otp"
            )
        )
        assertEquals("xn--bcher-kva.de", UrlRedactor.hostOnly("https://bücher.de/user/123"))
        assertNull(UrlRedactor.hostOnly("WIFI:S:private;;"))
        assertNull(UrlRedactor.hostOnly("not a url"))
    }
}
