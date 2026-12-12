package com.securex.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UrlRedactorTest {
    @Test fun `history stores only the canonical host across synthetic URL variants`() {
        val hosts = mapOf(
            "EXAMPLE.com" to "example.com",
            "bücher.de" to "xn--bcher-kva.de",
            "Sub.Example.org" to "sub.example.org"
        )
        for ((host, expected) in hosts) {
            for (scheme in listOf("https", "http")) {
                for (port in listOf("", ":8443")) {
                    for (prefix in listOf("", "user:synthetic@")) {
                        for (index in 1..100) {
                            val base = "$scheme://$prefix$host$port"
                            val suffix = "/item%2F$index?ref=$index&code=%23$index#section$index"
                            assertEquals(expected, UrlRedactor.hostOnly(base + suffix))
                        }
                    }
                }
            }
        }
    }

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
