package com.universalwatermark.engine.crypto

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.util.Base64

class PhotoVerifierTest {

    private fun generateEcKeyPair(): KeyPair {
        val kpg = KeyPairGenerator.getInstance("EC")
        kpg.initialize(ECGenParameterSpec("secp256r1"))
        return kpg.generateKeyPair()
    }

    private fun sign(keyPair: KeyPair, payload: String): String {
        val sig = Signature.getInstance("SHA256withECDSA")
        sig.initSign(keyPair.private)
        sig.update(payload.toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(sig.sign())
    }

    private fun buildTestJpeg(scanByte: Byte = 0x44): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(0xFF); out.write(0xD8) // SOI
        out.write(0xFF); out.write(0xE1); out.write(0x00); out.write(0x06); out.write(1); out.write(2); out.write(3); out.write(4)
        out.write(0xFF); out.write(0xDA); out.write(0x00); out.write(0x03); out.write(0x01)
        out.write(scanByte.toInt() and 0xFF)
        out.write(0xFF); out.write(0xD9) // EOI
        return out.toByteArray()
    }

    @Test
    fun `verifyJpegStream returns VERIFIED for valid v2 signature and matching image hash`() {
        val kp = generateEcKeyPair()
        val pubBase64 = Base64.getEncoder().encodeToString(kp.public.encoded)
        val jpeg = buildTestJpeg(0x44)
        val hash = JpegPayloadHasher.hashNonApp1(ByteArrayInputStream(jpeg))

        val canonical = PhotoVerifier.buildCanonicalPayload(
            version = 2,
            imageHash = hash,
            capturedAt = "2026-12-15T10:00:00",
            gps = "13.7563, 100.5018",
            artist = "Inspector A",
            software = "Universal Watermark v3.3.0"
        )
        val sig = sign(kp, canonical)
        val commentJson = JSONObject().apply {
            put("v", 2)
            put("imageHash", hash)
            put("capturedAt", "2026-12-15T10:00:00")
            put("gps", "13.7563, 100.5018")
            put("artist", "Inspector A")
            put("software", "Universal Watermark v3.3.0")
            put("signature", sig)
            put("publicKey", pubBase64)
        }.toString()

        val sameDeviceResult = PhotoVerifier.verifyJpegStream(commentJson, ByteArrayInputStream(jpeg), pubBase64)
        assertEquals(VerificationStatus.VERIFIED, sameDeviceResult.status)
        assertTrue(sameDeviceResult.signedByThisDevice)
        assertEquals("Inspector A", sameDeviceResult.artist)

        val otherDeviceResult = PhotoVerifier.verifyJpegStream(commentJson, ByteArrayInputStream(jpeg), "other-key")
        assertEquals(VerificationStatus.VERIFIED, otherDeviceResult.status)
        assertFalse(otherDeviceResult.signedByThisDevice)
    }

    @Test
    fun `verifyJpegStream detects TAMPERED when JPEG pixel payload is modified`() {
        val kp = generateEcKeyPair()
        val pubBase64 = Base64.getEncoder().encodeToString(kp.public.encoded)
        val originalJpeg = buildTestJpeg(0x44)
        val hash = JpegPayloadHasher.hashNonApp1(ByteArrayInputStream(originalJpeg))

        val canonical = PhotoVerifier.buildCanonicalPayload(2, hash, "2026-12-15T10:00:00", "13.75, 100.50", "User", "UW")
        val sig = sign(kp, canonical)
        val commentJson = JSONObject().apply {
            put("v", 2)
            put("imageHash", hash)
            put("capturedAt", "2026-12-15T10:00:00")
            put("gps", "13.75, 100.50")
            put("artist", "User")
            put("software", "UW")
            put("signature", sig)
            put("publicKey", pubBase64)
        }.toString()

        val tamperedJpeg = buildTestJpeg(0x45)
        val result = PhotoVerifier.verifyJpegStream(commentJson, ByteArrayInputStream(tamperedJpeg), pubBase64)
        assertEquals(VerificationStatus.TAMPERED, result.status)
    }

    @Test
    fun `verifyJpegStream detects INVALID_SIGNATURE when signed metadata is forged`() {
        val kp = generateEcKeyPair()
        val pubBase64 = Base64.getEncoder().encodeToString(kp.public.encoded)
        val jpeg = buildTestJpeg(0x44)
        val hash = JpegPayloadHasher.hashNonApp1(ByteArrayInputStream(jpeg))

        val canonical = PhotoVerifier.buildCanonicalPayload(2, hash, "2026-12-15T10:00:00", "13.75, 100.50", "Real User", "UW")
        val sig = sign(kp, canonical)
        val forgedJson = JSONObject().apply {
            put("v", 2)
            put("imageHash", hash)
            put("capturedAt", "2026-12-15T10:00:00")
            put("gps", "13.75, 100.50")
            put("artist", "Forged User")
            put("software", "UW")
            put("signature", sig)
            put("publicKey", pubBase64)
        }.toString()

        val result = PhotoVerifier.verifyJpegStream(forgedJson, ByteArrayInputStream(jpeg), pubBase64)
        assertEquals(VerificationStatus.INVALID_SIGNATURE, result.status)
    }

    @Test
    fun `verifyJpegStream handles LEGACY_V1 and UNSIGNED properly`() {
        val kp = generateEcKeyPair()
        val pubBase64 = Base64.getEncoder().encodeToString(kp.public.encoded)
        val jpeg = buildTestJpeg()

        val legacyHash = "legacyBase64Hash=="
        val legacySig = sign(kp, legacyHash)
        val legacyJson = JSONObject().apply {
            put("hash", legacyHash)
            put("signature", legacySig)
            put("publicKey", pubBase64)
        }.toString()

        val legacyResult = PhotoVerifier.verifyJpegStream(legacyJson, ByteArrayInputStream(jpeg), pubBase64)
        assertEquals(VerificationStatus.LEGACY_V1, legacyResult.status)

        val unsignedResult = PhotoVerifier.verifyJpegStream(null, ByteArrayInputStream(jpeg), pubBase64)
        assertEquals(VerificationStatus.UNSIGNED, unsignedResult.status)
    }
}
