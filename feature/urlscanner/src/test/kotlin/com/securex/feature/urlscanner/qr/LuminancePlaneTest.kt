package com.securex.feature.urlscanner.qr

import java.nio.ByteBuffer
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class LuminancePlaneTest {
    @Test fun `padded rows nonzero position and short last row copy exact pixels`() {
        val buffer = ByteBuffer.wrap(byteArrayOf(99, 1, 2, 3, 99, 99, 4, 5, 6))
        buffer.position(1)
        assertArrayEquals(byteArrayOf(1, 2, 3, 4, 5, 6), readLuminancePlane(buffer, 3, 2, 5, 1))
        assertEquals(1, buffer.position())
    }

    @Test fun `pixel stride is respected`() {
        val buffer = ByteBuffer.wrap(byteArrayOf(1, 99, 2, 99, 3, 99, 4))
        assertArrayEquals(byteArrayOf(1, 2, 3, 4), readLuminancePlane(buffer, 2, 2, 4, 2))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `truncated plane is rejected before reading`() {
        readLuminancePlane(ByteBuffer.allocate(5), 3, 2, 3, 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `overlapping rows are rejected`() {
        readLuminancePlane(ByteBuffer.allocate(10), 3, 2, 2, 1)
    }
}
