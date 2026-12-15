package com.universalwatermark.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoDetectionFilterTest {

    @Test
    fun `skips pending and trashed media items`() {
        val config = FolderFilterConfig(monitorAllFolders = true)
        val pending = MediaCandidate(1L, "DCIM/Camera/", null, isPending = 1, isTrashed = 0)
        val trashed = MediaCandidate(2L, "DCIM/Camera/", null, isPending = 0, isTrashed = 1)

        assertFalse(PhotoDetectionFilter.shouldProcess(pending, config))
        assertFalse(PhotoDetectionFilter.shouldProcess(trashed, config))
    }

    @Test
    fun `always skips UniversalWatermark output folder even when monitorAllFolders is true`() {
        val config = FolderFilterConfig(monitorAllFolders = true)
        val outputApi29 = MediaCandidate(10L, "Pictures/UniversalWatermark/SiteA/", null)
        val outputLegacy = MediaCandidate(11L, null, "/storage/emulated/0/Pictures/UniversalWatermark/WM_1.jpg")

        assertFalse(PhotoDetectionFilter.shouldProcess(outputApi29, config))
        assertFalse(PhotoDetectionFilter.shouldProcess(outputLegacy, config))
    }

    @Test
    fun `filters by monitoredFolders when monitorAllFolders is false`() {
        val config = FolderFilterConfig(
            monitorAllFolders = false,
            monitoredFolders = setOf("DCIM/Camera")
        )

        val cameraPhoto = MediaCandidate(20L, "DCIM/Camera/", null)
        val cameraSubfolder = MediaCandidate(21L, "DCIM/Camera/Burst/", null)
        val screenshot = MediaCandidate(22L, "Pictures/Screenshots/", null)
        val legacyCamera = MediaCandidate(23L, null, "/storage/emulated/0/DCIM/Camera/IMG_001.jpg")

        assertTrue(PhotoDetectionFilter.shouldProcess(cameraPhoto, config))
        assertTrue(PhotoDetectionFilter.shouldProcess(cameraSubfolder, config))
        assertFalse(PhotoDetectionFilter.shouldProcess(screenshot, config))
        assertTrue(PhotoDetectionFilter.shouldProcess(legacyCamera, config))
    }

    @Test
    fun `allows screenshots when monitorAllFolders is enabled or folder added`() {
        val screenshot = MediaCandidate(30L, "Pictures/Screenshots/", null)

        assertTrue(PhotoDetectionFilter.shouldProcess(screenshot, FolderFilterConfig(monitorAllFolders = true)))
        assertTrue(
            PhotoDetectionFilter.shouldProcess(
                screenshot,
                FolderFilterConfig(monitorAllFolders = false, monitoredFolders = setOf("DCIM/Camera", "Pictures/Screenshots"))
            )
        )
    }
}
