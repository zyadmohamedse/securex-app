package com.securex.feature.urlscanner.qr

import java.nio.ByteBuffer

/** Copies only visible luminance pixels. Last-row padding need not exist in the buffer. */
internal fun readLuminancePlane(
    buffer: ByteBuffer,
    width: Int,
    height: Int,
    rowStride: Int,
    pixelStride: Int
): ByteArray {
    require(width > 0 && height > 0 && pixelStride > 0)
    val rowBytes = (width - 1L) * pixelStride + 1
    require(rowStride >= rowBytes)
    val pixelCount = width.toLong() * height
    require(pixelCount <= Int.MAX_VALUE)
    val lastPixel = buffer.position().toLong() + (height - 1L) * rowStride + rowBytes - 1
    require(lastPixel < buffer.limit())

    val source = buffer.duplicate()
    val base = source.position()
    val pixels = ByteArray(pixelCount.toInt())
    for (y in 0 until height) {
        val rowStart = base + y * rowStride
        if (pixelStride == 1) {
            source.position(rowStart)
            source.get(pixels, y * width, width)
        } else {
            for (x in 0 until width) pixels[y * width + x] = source.get(rowStart + x * pixelStride)
        }
    }
    return pixels
}
