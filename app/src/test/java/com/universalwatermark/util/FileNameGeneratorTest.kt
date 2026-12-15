package com.universalwatermark.util

import com.universalwatermark.data.FileNameFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class FileNameGeneratorTest {

    private val fixedDate = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 15, 9, 5, 30)
        set(Calendar.MILLISECOND, 0)
    }.time

    @Test
    fun `generates expected formats and interpolates tags`() {
        assertEquals(
            "20261215_090530_Site-A",
            FileNameGenerator.generateFileName(FileNameFormat.TIMESTAMP_PROJECT, fixedDate, "Site A", "Bangkok")
        )
        assertEquals(
            "20261215_090530_Bangkok",
            FileNameGenerator.generateFileName(FileNameFormat.TIMESTAMP_ADDRESS, fixedDate, "Site A", "Bangkok")
        )
        assertEquals(
            "Index_7_20261215_090530",
            FileNameGenerator.generateFileName(FileNameFormat.INDEX_TIMESTAMP, fixedDate, "Site A", "Bangkok", index = 7)
        )
        assertEquals(
            "Site-A_Bangkok_20261215_090530",
            FileNameGenerator.generateFileName(FileNameFormat.BS_PROJECT_ADDRESS_TIMESTAMP, fixedDate, "Site A", "Bangkok")
        )
        assertEquals(
            "Bangkok_20261215_090530",
            FileNameGenerator.generateFileName(FileNameFormat.ADDRESS_TIMESTAMP, fixedDate, "Site A", "Bangkok")
        )
        assertEquals(
            "Site-A_20261215_090530",
            FileNameGenerator.generateFileName(FileNameFormat.BS_PROJECT_TIMESTAMP, fixedDate, "Site A", "Bangkok")
        )
        assertEquals(
            "Crack_Site-A_20261215_090530",
            FileNameGenerator.generateFileName(FileNameFormat.TAG_BS_PROJECT_TIMESTAMP, fixedDate, "Site A", "Bangkok", tags = "Crack")
        )
        assertEquals(
            "Site-A_20261215_090530_Crack",
            FileNameGenerator.generateFileName(FileNameFormat.BS_PROJECT_TIMESTAMP_TAG, fixedDate, "Site A", "Bangkok", tags = "Crack")
        )
        assertEquals(
            "2026_12_15_09_05_30",
            FileNameGenerator.generateFileName(FileNameFormat.TIMESTAMP_UNDERSCORE, fixedDate, "Site A", "Bangkok")
        )
        val unique = FileNameGenerator.generateFileName(FileNameFormat.UNIQUE_ID, fixedDate, "Site A", "Bangkok")
        assertTrue(unique.startsWith("20261215_090530_"))
        assertEquals(15 + 1 + 32, unique.length)
    }

    @Test
    fun `sanitizes Thai characters and unsafe path characters`() {
        val result = FileNameGenerator.generateFileName(
            format = FileNameFormat.BS_PROJECT_TIMESTAMP,
            date = fixedDate,
            note = "ตรวจ/หน้างาน:*เสา#1",
            address = ""
        )
        assertEquals("ตรวจ-หน้างาน-เสา-1_20261215_090530", result)

        val fallback = FileNameGenerator.generateFileName(
            format = FileNameFormat.TIMESTAMP_PROJECT,
            date = fixedDate,
            note = "   ",
            address = ""
        )
        assertEquals("20261215_090530_Unknown", fallback)
    }
}
