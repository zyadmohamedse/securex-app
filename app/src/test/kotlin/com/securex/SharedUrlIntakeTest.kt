package com.securex

import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class SharedUrlIntakeTest {
    @Test fun `only bounded single web links enter from SEND plain text`() {
        fun share(text: String, mime: String = "text/plain") =
            Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_TEXT, text)
        assertEquals("example.com/path", SharedUrlIntake.read(share("example.com/path"))?.text)
        listOf(
            share("javascript:alert(1)"),
            share("https://example.com\nhttps://other.com"),
            share("x".repeat(3000)),
            share("https://example.com", "text/html")
        ).forEach {
            val rejected = SharedUrlIntake.read(it)
            assertNotNull(rejected)
            assertNull(rejected?.text)
        }
        assertNull(SharedUrlIntake.read(Intent(Intent.ACTION_VIEW)))
    }
}
