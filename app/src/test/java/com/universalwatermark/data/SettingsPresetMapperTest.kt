package com.universalwatermark.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsPresetMapperTest {

    @Test
    fun roundTrip_preservesAllFields() {
        val original = SettingsPresetPayload(
            projectName = "Site-A102",
            inspectorName = "Somchai",
            tags = "rf,audit",
            customNote = "Tower inspection",
            templateId = 2,
            fontFamily = "monospace",
            textColor = 0xFFFF9800.toInt(),
            textSize = 42f,
            textStyle = 1,
            textShadowEnabled = true,
            textBackgroundEnabled = true,
            overlayPosition = "TOP_LEFT",
            customLogoPath = "/data/logo.png",
            monitorAllFolders = false,
            monitoredFolders = setOf("DCIM/Camera", "Pictures/Field"),
            imageFormat = "WEBP",
            compressionQuality = 85,
            fileNameFormat = "PROJECT_TIMESTAMP"
        )

        val json = SettingsPresetMapper.toJson(original)
        val restored = SettingsPresetMapper.fromJson(json)
        assertNotNull(restored)
        assertEquals(original, restored)
    }

    @Test
    fun fromJson_returnsNullOnMalformedInput() {
        assertNull(SettingsPresetMapper.fromJson("not valid json"))
    }
}
