package com.universalwatermark.engine.crypto

import android.content.Context
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import org.json.JSONObject
import java.io.InputStream

enum class VerificationStatus {
    VERIFIED,
    LEGACY_V1,
    TAMPERED,
    INVALID_SIGNATURE,
    UNSIGNED,
    ERROR
}

data class VerificationResult(
    val status: VerificationStatus,
    val signedByThisDevice: Boolean = false,
    val artist: String? = null,
    val capturedAt: String? = null,
    val gps: String? = null,
    val software: String? = null,
    val keyFingerprint: String? = null,
    val reason: String
)

object PhotoVerifier {

    fun verifyUri(
        context: Context,
        uri: Uri,
        cryptoManager: CryptoManager
    ): VerificationResult {
        return try {
            val resolver = context.contentResolver
            val userComment = resolver.openInputStream(uri)?.use { exifStream ->
                ExifInterface(exifStream).getAttribute(ExifInterface.TAG_USER_COMMENT)
            }
            val currentPublicKey = try {
                cryptoManager.getPublicKeyBase64()
            } catch (_: Exception) {
                null
            }

            resolver.openInputStream(uri)?.use { imageStream ->
                verifyJpegStream(
                    userComment = userComment,
                    jpegStream = imageStream,
                    currentDevicePublicKey = currentPublicKey
                )
            } ?: VerificationResult(
                status = VerificationStatus.ERROR,
                reason = "ไม่สามารถเปิดไฟล์ภาพได้"
            )
        } catch (e: Exception) {
            VerificationResult(
                status = VerificationStatus.ERROR,
                reason = e.message ?: "เกิดข้อผิดพลาดในการตรวจสอบภาพ"
            )
        }
    }

    fun verifyJpegStream(
        userComment: String?,
        jpegStream: InputStream,
        currentDevicePublicKey: String? = null
    ): VerificationResult {
        if (userComment.isNullOrBlank()) {
            return VerificationResult(
                status = VerificationStatus.UNSIGNED,
                reason = "ไม่พบข้อมูลลายเซ็นดิจิทัลใน EXIF (อาจเป็นภาพต้นฉบับ หรือบันทึกเป็น PNG/WEBP)"
            )
        }

        val json = try {
            JSONObject(userComment)
        } catch (_: Exception) {
            return VerificationResult(
                status = VerificationStatus.UNSIGNED,
                reason = "EXIF UserComment ไม่ใช่รูปแบบลายเซ็นของ Universal Watermark"
            )
        }

        val signature = json.optString("signature", "")
        val publicKey = json.optString("publicKey", "")
        if (signature.isBlank() || publicKey.isBlank()) {
            return VerificationResult(
                status = VerificationStatus.UNSIGNED,
                reason = "ข้อมูลลายเซ็นหรือ Public Key ไม่ครบถ้วน"
            )
        }

        val fingerprint = CryptoManager.getPublicKeyFingerprint(publicKey)
        val isThisDevice = currentDevicePublicKey != null && currentDevicePublicKey == publicKey
        val version = json.optInt("v", 1)

        if (version == 1) {
            val legacyHash = json.optString("hash", "")
            if (legacyHash.isBlank()) {
                return VerificationResult(
                    status = VerificationStatus.INVALID_SIGNATURE,
                    keyFingerprint = fingerprint,
                    reason = "ไม่พบค่า hash ในลายเซ็น v1"
                )
            }
            val valid = CryptoManager.verifySignatureWithPublicKey(legacyHash, signature, publicKey)
            return if (valid) {
                VerificationResult(
                    status = VerificationStatus.LEGACY_V1,
                    signedByThisDevice = isThisDevice,
                    keyFingerprint = fingerprint,
                    reason = "ลายเซ็นเวอร์ชันเก่า (v1) ถูกต้องตามคีย์ แต่ไม่สามารถแฮชพิกเซลย้อนหลังได้"
                )
            } else {
                VerificationResult(
                    status = VerificationStatus.INVALID_SIGNATURE,
                    signedByThisDevice = isThisDevice,
                    keyFingerprint = fingerprint,
                    reason = "ลายเซ็นดิจิทัล (v1) ไม่ถูกต้อง"
                )
            }
        }

        val expectedHash = json.optString("imageHash", "")
        val capturedAt = json.optString("capturedAt", "")
        val gps = json.optString("gps", "")
        val artist = json.optString("artist", "")
        val software = json.optString("software", "")

        if (expectedHash.isBlank()) {
            return VerificationResult(
                status = VerificationStatus.INVALID_SIGNATURE,
                keyFingerprint = fingerprint,
                reason = "ไม่พบ imageHash ในลายเซ็น v2"
            )
        }

        val canonicalPayload = buildCanonicalPayload(
            version = version,
            imageHash = expectedHash,
            capturedAt = capturedAt,
            gps = gps,
            artist = artist,
            software = software
        )

        val sigValid = CryptoManager.verifySignatureWithPublicKey(canonicalPayload, signature, publicKey)
        if (!sigValid) {
            return VerificationResult(
                status = VerificationStatus.INVALID_SIGNATURE,
                signedByThisDevice = isThisDevice,
                artist = artist.ifBlank { null },
                capturedAt = capturedAt.ifBlank { null },
                gps = gps.ifBlank { null },
                software = software.ifBlank { null },
                keyFingerprint = fingerprint,
                reason = "ลายเซ็น ECDSA ไม่ถูกต้อง ข้อมูลเมตาดาต้าอาจถูกปลอมแปลง"
            )
        }

        val actualHash = try {
            JpegPayloadHasher.hashNonApp1(jpegStream)
        } catch (_: IllegalArgumentException) {
            return VerificationResult(
                status = VerificationStatus.ERROR,
                signedByThisDevice = isThisDevice,
                artist = artist.ifBlank { null },
                capturedAt = capturedAt.ifBlank { null },
                gps = gps.ifBlank { null },
                software = software.ifBlank { null },
                keyFingerprint = fingerprint,
                reason = "ไฟล์ไม่ใช่ JPEG ที่สมบูรณ์ ไม่สามารถตรวจสอบ Non-APP1 Hash ได้"
            )
        }

        return if (actualHash == expectedHash) {
            VerificationResult(
                status = VerificationStatus.VERIFIED,
                signedByThisDevice = isThisDevice,
                artist = artist.ifBlank { null },
                capturedAt = capturedAt.ifBlank { null },
                gps = gps.ifBlank { null },
                software = software.ifBlank { null },
                keyFingerprint = fingerprint,
                reason = if (isThisDevice) {
                    "ยืนยันความถูกต้องสำเร็จ (ลงนามโดยเครื่องนี้)"
                } else {
                    "ยืนยันความถูกต้องสำเร็จ (ลงนามโดยเครื่องอื่น)"
                }
            )
        } else {
            VerificationResult(
                status = VerificationStatus.TAMPERED,
                signedByThisDevice = isThisDevice,
                artist = artist.ifBlank { null },
                capturedAt = capturedAt.ifBlank { null },
                gps = gps.ifBlank { null },
                software = software.ifBlank { null },
                keyFingerprint = fingerprint,
                reason = "ตรวจพบการแก้ไขหรือบีบอัดภาพใหม่หลังการลงนาม (Hash ไม่ตรงกัน)"
            )
        }
    }

    fun buildCanonicalPayload(
        version: Int,
        imageHash: String,
        capturedAt: String,
        gps: String,
        artist: String,
        software: String
    ): String {
        return buildString {
            append("{\"v\":").append(version)
            append(",\"imageHash\":").append(JSONObject.quote(imageHash))
            append(",\"capturedAt\":").append(JSONObject.quote(capturedAt))
            append(",\"gps\":").append(JSONObject.quote(gps))
            append(",\"artist\":").append(JSONObject.quote(artist))
            append(",\"software\":").append(JSONObject.quote(software))
            append('}')
        }
    }
}
