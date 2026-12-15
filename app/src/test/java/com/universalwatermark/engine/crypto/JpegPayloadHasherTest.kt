package com.universalwatermark.engine.crypto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class JpegPayloadHasherTest {

    private fun buildMinimalJpeg(
        app1Payload: ByteArray? = null,
        scanByte: Byte = 0x12
    ): ByteArray {
        val out = ByteArrayOutputStream()
        // SOI
        out.write(0xFF)
        out.write(0xD8)

        // Optional APP1 (EXIF)
        if (app1Payload != null) {
            val len = app1Payload.size + 2
            out.write(0xFF)
            out.write(0xE1)
            out.write((len shr 8) and 0xFF)
            out.write(len and 0xFF)
            out.write(app1Payload)
        }

        // APP0 (non-APP1 segment)
        out.write(0xFF)
        out.write(0xE0)
        out.write(0x00)
        out.write(0x04)
        out.write(0x4A)
        out.write(0x46)

        // SOS header (length = 4: 2 bytes len + 2 bytes header)
        out.write(0xFF)
        out.write(0xDA)
        out.write(0x00)
        out.write(0x04)
        out.write(0x01)
        out.write(0x02)

        // Entropy-coded scan data (including byte-stuffed 0xFF 0x00)
        out.write(scanByte.toInt() and 0xFF)
        out.write(0xFF)
        out.write(0x00)
        out.write(0x34)

        // EOI
        out.write(0xFF)
        out.write(0xD9)
        return out.toByteArray()
    }

    @Test
    fun `hash remains identical before and after APP1 EXIF insertion or modification`() {
        val original = buildMinimalJpeg(app1Payload = null, scanByte = 0x12)
        val withExif1 = buildMinimalJpeg(app1Payload = "Exif\u0000\u0000ABCD".toByteArray(), scanByte = 0x12)
        val withExif2 = buildMinimalJpeg(app1Payload = ByteArray(128) { it.toByte() }, scanByte = 0x12)

        val h0 = JpegPayloadHasher.hashNonApp1(ByteArrayInputStream(original))
        val h1 = JpegPayloadHasher.hashNonApp1(ByteArrayInputStream(withExif1))
        val h2 = JpegPayloadHasher.hashNonApp1(ByteArrayInputStream(withExif2))

        assertEquals(h0, h1)
        assertEquals(h0, h2)
    }

    @Test
    fun `hash changes when pixel scan data changes`() {
        val imgA = buildMinimalJpeg(app1Payload = "Exif".toByteArray(), scanByte = 0x12)
        val imgB = buildMinimalJpeg(app1Payload = "Exif".toByteArray(), scanByte = 0x13)

        val hA = JpegPayloadHasher.hashNonApp1(ByteArrayInputStream(imgA))
        val hB = JpegPayloadHasher.hashNonApp1(ByteArrayInputStream(imgB))

        assertNotEquals(hA, hB)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `throws IllegalArgumentException for non-JPEG input`() {
        val pngHeader = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47)
        JpegPayloadHasher.hashNonApp1(ByteArrayInputStream(pngHeader))
    }
}
