package com.techflyers.compose.file.explorer.screen.viewer.pdf.operations

import org.junit.Assert.assertArrayEquals
import org.junit.Test

class PdfCompressionHelpersTest {

    @Test
    fun `rgbSamplesToArgbPixels packs tight 3-byte RGB rows into opaque ARGB ints`() {
        val samples = byteArrayOf(
            0xFF.toByte(), 0x00, 0x10,
            0x00, 0x80.toByte(), 0xFE.toByte(),
            0x12, 0x34, 0x56,
            0xAB.toByte(), 0xCD.toByte(), 0xEF.toByte()
        )

        val pixels = PdfOperations.rgbSamplesToArgbPixels(
            samples = samples,
            width = 2,
            height = 2,
            stride = 6
        )

        assertArrayEquals(
            intArrayOf(
                0xFFFF0010.toInt(),
                0xFF0080FE.toInt(),
                0xFF123456.toInt(),
                0xFFABCDEF.toInt()
            ),
            pixels
        )
    }

    @Test
    fun `rgbSamplesToArgbPixels respects padded row stride`() {
        val samples = byteArrayOf(
            0x10, 0x20, 0x30, 0x99.toByte(), 0x99.toByte(), // row 0 + 2 padding bytes
            0x40, 0x50, 0x60, 0x88.toByte(), 0x88.toByte()  // row 1 + 2 padding bytes
        )

        val pixels = PdfOperations.rgbSamplesToArgbPixels(
            samples = samples,
            width = 1,
            height = 2,
            stride = 5
        )

        assertArrayEquals(
            intArrayOf(0xFF102030.toInt(), 0xFF405060.toInt()),
            pixels
        )
    }

    @Test
    fun `rgbRowToArgbPixels packs a single row at non-zero offset into reusable dest`() {
        val samples = byteArrayOf(
            0x01, 0x02, 0x03, 0x04, // prefix bytes before rowOffset
            0xAA.toByte(), 0xBB.toByte(), 0xCC.toByte(),
            0x00, 0xFF.toByte(), 0x7F
        )
        val dest = IntArray(3) { -1 }

        PdfOperations.rgbRowToArgbPixels(
            samples = samples,
            rowOffset = 4,
            width = 2,
            dest = dest
        )

        assertArrayEquals(
            intArrayOf(0xFFAABBCC.toInt(), 0xFF00FF7F.toInt(), -1),
            dest
        )
    }
}
