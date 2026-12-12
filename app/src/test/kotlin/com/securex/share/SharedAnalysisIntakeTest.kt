package com.securex.share

import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 28, 31, 37], application = android.app.Application::class)
class SharedAnalysisIntakeTest {
    private fun share(text: String, mime: String = "text/plain") =
        Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_TEXT, text)

    @Test fun `standalone URL and message shares route separately`() {
        val rawUrl = "https://example.com/item?ref=%23test#details"
        val link = SharedAnalysisIntake.read(share("  $rawUrl  "))!!
        assertEquals(SharedAnalysisKind.URL, link.kind)
        assertEquals(rawUrl, link.text)
        val message = "Urgent visit https://example.com"
        val event = SharedAnalysisIntake.read(share(message))!!
        assertEquals(SharedAnalysisKind.SMS, event.kind)
        assertEquals(message, event.text)
        assertEquals(
            SharedAnalysisKind.SMS,
            SharedAnalysisIntake.read(share("https://example.com\nhttps://other.example"))?.kind
        )
    }

    @Test fun `unsupported and overlong URLs are kept as message text only`() {
        for (text in listOf("javascript:alert(1)", "https://example.com/" + "a".repeat(2048))) {
            val input = SharedAnalysisIntake.read(share(text))!!
            assertEquals(SharedAnalysisKind.SMS, input.kind)
            assertEquals(text, input.text)
        }
    }

    @Test fun `unsupported oversized empty and stream shares reject without retaining text`() {
        listOf(
            share("x".repeat(6001)),
            share(" "),
            share("message", "text/html"),
            share("message").putExtra(Intent.EXTRA_STREAM, Uri.parse("content://test/file")),
            Intent(Intent.ACTION_SEND).setType("text/plain")
        ).forEach {
            assertNull(SharedAnalysisIntake.read(it)?.text)
        }
        assertNull(SharedAnalysisIntake.read(Intent(Intent.ACTION_VIEW)))
    }

    @Test fun `restoring an activity does not reaccept the original share`() {
        for (text in listOf("https://example.com/preview", "Synthetic test message")) {
            val intent = share(text)
            assertEquals(text, SharedAnalysisIntake.read(intent)?.text)
            assertNull(SharedAnalysisIntake.read(intent, restoringActivity = true))
            intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY)
            assertNull(SharedAnalysisIntake.read(intent))
        }
    }
}
