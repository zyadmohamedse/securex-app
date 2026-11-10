package com.securex.core.domain.url

import com.securex.core.model.EvidenceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlParserAndRulesTest {
    private val parser = UrlParser()
    private fun valid(input: String) = (parser.parse(input) as UrlParseOutcome.Valid).url
    private fun evidence(input: String) =
        UrlEvidenceRules().evaluate(valid(input)).map { it.type }.toSet()

    @Test fun `normalization preserves meaning and original input`() {
        val result = valid("  HTTPS://ExAmPle.COM/a%2Fb/../c?token=ABC#part  ")
        assertEquals("HTTPS://ExAmPle.COM/a%2Fb/../c?token=ABC#part", result.original)
        assertEquals("https://example.com/a%2Fb/../c?token=ABC#part", result.analytical)
        assertEquals("https://example.com/path", valid("example.com/path").analytical)
        assertEquals("https://example.com:8443/path", valid("example.com:8443/path").analytical)
    }

    @Test fun `invalid and deceptive authority forms are rejected`() {
        listOf(
            "https://",
            "https://example.com:0",
            "https://example.com:65536",
            "https://example.com:",
            "https://example.com:abc",
            "https://a..com",
            "https://999.1.1.1",
            "https://example.com\\@evil.com",
            "https://example.com/%zz",
            "https://example.com/\u202eabc",
            "https://a@b@example.com",
            "javascript:alert(1)",
            "mailto:a@example.com"
        )
            .forEach { assertTrue(it, parser.parse(it) is UrlParseOutcome.Invalid) }
    }

    @Test fun `IP userinfo ports shorteners and deep labels produce evidence`() {
        assertTrue(EvidenceType.IP_ADDRESS_HOST in evidence("http://192.168.1.1"))
        assertTrue(EvidenceType.IP_ADDRESS_HOST in evidence("https://[2001:db8::1]"))
        assertEquals(
            setOf(EvidenceType.USER_INFO_TRICK),
            evidence("https://google.com@example.com")
        )
        assertTrue(EvidenceType.UNUSUAL_PORT in evidence("https://example.com:8443"))
        assertFalse(EvidenceType.UNUSUAL_PORT in evidence("https://example.com:443"))
        assertTrue(EvidenceType.SHORTENED_URL in evidence("https://bit.ly/x"))
        assertFalse(EvidenceType.SHORTENED_URL in evidence("https://bit.ly.attacker.com/x"))
        assertTrue(EvidenceType.DEEP_SUBDOMAINS in evidence("https://a.b.c.example.com"))
    }

    @Test fun `legitimate IDNs are distinguished from mixed script labels`() {
        val unicode = "https://bücher.de"
        assertEquals("xn--bcher-kva.de", valid(unicode).asciiHost)
        assertTrue(EvidenceType.INTERNATIONALIZED_HOST in evidence(unicode))
        assertFalse(EvidenceType.MIXED_SCRIPT_HOST in evidence(unicode))
        assertTrue(EvidenceType.MIXED_SCRIPT_HOST in evidence("https://pаypal.com"))
    }

    @Test fun `brand check observes domain boundaries and ignores path names`() {
        assertFalse(
            EvidenceType.BRAND_OUTSIDE_OFFICIAL_DOMAIN in evidence("https://www.paypal.com")
        )
        assertFalse(
            EvidenceType.BRAND_OUTSIDE_OFFICIAL_DOMAIN in evidence("https://example.com/paypal")
        )
        assertTrue(
            EvidenceType.BRAND_OUTSIDE_OFFICIAL_DOMAIN in
                evidence("https://paypal.com.attacker.com")
        )
        assertTrue(
            EvidenceType.BRAND_OUTSIDE_OFFICIAL_DOMAIN in
                evidence("https://paypal-login.example.com")
        )
    }
}
