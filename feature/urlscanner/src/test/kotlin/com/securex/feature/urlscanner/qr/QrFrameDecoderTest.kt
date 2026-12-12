package com.securex.feature.urlscanner.qr

import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrFrameDecoderTest {
    @Test fun `real QR decoder returns both URL and non URL payloads`() {
        listOf("https://example.com/?token=private", "WIFI:T:WPA;S:private;;").forEach { payload ->
            val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 320, 320)
            val pixels =
                ByteArray(320 * 320) { index ->
                    if (matrix[index % 320, index / 320]) 0 else 255.toByte()
                }
            assertEquals(payload, QrFrameDecoder().decode(pixels, 320, 320))
        }
        assertNull(QrFrameDecoder().decode(ByteArray(320 * 320) { 255.toByte() }, 320, 320))
    }
}
