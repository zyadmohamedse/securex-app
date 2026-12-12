package com.securex.feature.urlscanner.qr

import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader

/** QR decoding consumes the camera luminance plane; it does not analyze link risk. */
internal class QrFrameDecoder {
    private val reader = QRCodeReader()
    fun decode(luminance: ByteArray, width: Int, height: Int): String? {
        val source = PlanarYUVLuminanceSource(luminance, width, height, 0, 0, width, height, false)
        return try {
            reader.decode(
                BinaryBitmap(HybridBinarizer(source)),
                mapOf(DecodeHintType.TRY_HARDER to true)
            ).text
        } catch (_: ReaderException) {
            null
        } finally {
            reader.reset()
        }
    }
}
