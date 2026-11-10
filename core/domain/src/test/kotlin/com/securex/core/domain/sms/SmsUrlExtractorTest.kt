package com.securex.core.domain.sms

import org.junit.Assert.assertEquals
import org.junit.Test

class SmsUrlExtractorTest {
    private val extractor = SmsUrlExtractor()

    @Test fun `bare host query fragment and encoded bytes are preserved`() {
        val links =
            listOf("example.com?token=ABC#section", "example.com#part", "example.com:8443?q=%2F")
        links.forEach { assertEquals(listOf(it), extractor.extract("Visit $it").candidates) }
    }

    @Test fun `balanced URL brackets and terminal URL punctuation are never stripped`() {
        val links =
            listOf(
                "https://example.com/a_(b)",
                "https://example.com/reset?",
                "https://example.com/a!",
                "https://example.com/a.",
                "https://example.com/a?value=x;",
                "https://example.com/a%29"
            )
        links.forEach { assertEquals(listOf(it), extractor.extract("Visit $it").candidates) }
    }

    @Test fun `explicit surrounding prose brackets are removed without changing inner URL`() {
        assertEquals(
            listOf("https://example.com/a"),
            extractor.extract("Visit (https://example.com/a).").candidates
        )
        assertEquals(
            listOf("https://example.com/a_(b)"),
            extractor.extract("Visit (https://example.com/a_(b)).").candidates
        )
        assertEquals(
            listOf("example.com?q=1"),
            extractor.extract("Visit [example.com?q=1]!").candidates
        )
    }

    @Test fun `links differing in query remain distinct and count toward the limit`() {
        val message = (1..7).joinToString(" ") { "example.com?q=$it" }
        val result = extractor.extract(message)
        assertEquals((1..5).map { "example.com?q=$it" }, result.candidates)
        assertEquals(2, result.omittedCount)
    }
}
