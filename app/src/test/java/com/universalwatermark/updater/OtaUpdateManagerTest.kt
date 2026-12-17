package com.universalwatermark.updater

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OtaUpdateManagerTest {

    @Test
    fun cleanVersionString_stripsPrefixAndSuffix() {
        assertEquals("3.7.0", OtaUpdateManager.cleanVersionString("v3.7.0"))
        assertEquals("3.7.0", OtaUpdateManager.cleanVersionString("V3.7.0-beta1"))
        assertEquals("3.6.1", OtaUpdateManager.cleanVersionString("  3.6.1  "))
    }

    @Test
    fun compareVersions_ordersSemVerCorrectly() {
        assertTrue(OtaUpdateManager.compareVersions("3.7.0", "3.6.0") > 0)
        assertTrue(OtaUpdateManager.compareVersions("3.10.0", "3.7.0") > 0)
        assertTrue(OtaUpdateManager.compareVersions("3.6.0", "3.7.0") < 0)
        assertEquals(0, OtaUpdateManager.compareVersions("v3.7.0", "3.7.0"))
    }

    @Test
    fun parseSha256Digest_validatesFormatAndNormalizes() {
        val hex = "A".repeat(64)
        assertEquals("a".repeat(64), OtaUpdateManager.parseSha256Digest("sha256:$hex"))
        assertEquals("a".repeat(64), OtaUpdateManager.parseSha256Digest(hex))
        assertNull(OtaUpdateManager.parseSha256Digest("sha256:short"))
        assertNull(OtaUpdateManager.parseSha256Digest("z".repeat(64)))
        assertNull(OtaUpdateManager.parseSha256Digest(""))
    }

    @Test
    fun parseChecksumText_matchesTargetApkFile() {
        val sha1 = "1".repeat(64)
        val sha2 = "2".repeat(64)
        val text = """
            $sha1  other.apk
            $sha2  Universal-Watermark-v3.7.0.apk
        """.trimIndent()
        assertEquals(sha2, OtaUpdateManager.parseChecksumText(text, "Universal-Watermark-v3.7.0.apk"))
        assertEquals(sha1, OtaUpdateManager.parseChecksumText("$sha1", null))
    }

    @Test
    fun parseReleaseJson_extractsApkDigestAndChecksumAsset() {
        val digestHex = "b".repeat(64)
        val json = """
            {
              "tag_name": "v3.7.0",
              "name": "Universal Watermark v3.7.0",
              "body": "OTA & Play In-App Update",
              "assets": [
                {
                  "name": "Universal-Watermark-v3.7.0.apk",
                  "size": 12345678,
                  "digest": "sha256:$digestHex",
                  "browser_download_url": "https://example.com/Universal-Watermark-v3.7.0.apk"
                },
                {
                  "name": "Universal-Watermark-v3.7.0.apk.sha256",
                  "size": 100,
                  "browser_download_url": "https://example.com/Universal-Watermark-v3.7.0.apk.sha256"
                }
              ]
            }
        """.trimIndent()

        val info = OtaUpdateManager.parseReleaseJson(json)
        assertNotNull(info)
        assertEquals("v3.7.0", info!!.tagName)
        assertEquals("3.7.0", info.versionName)
        assertEquals("Universal Watermark v3.7.0", info.releaseTitle)
        assertEquals("OTA & Play In-App Update", info.releaseNotes)
        assertEquals(12345678L, info.apkSize)
        assertEquals(digestHex, info.expectedSha256)
        assertEquals("https://example.com/Universal-Watermark-v3.7.0.apk.sha256", info.checksumUrl)
    }

    @Test
    fun parseReleaseJson_returnsNullWithoutApkAsset() {
        val json = """
            {
              "tag_name": "v3.7.0",
              "assets": [
                { "name": "notes.txt", "browser_download_url": "https://example.com/notes.txt" }
              ]
            }
        """.trimIndent()
        assertNull(OtaUpdateManager.parseReleaseJson(json))
    }
}
