package com.universalwatermark.updater

import com.google.android.play.core.install.model.UpdateAvailability
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayUpdateManagerTest {

    @Test
    fun playStoreUrl_buildsPackageUrl() {
        assertEquals(
            "https://play.google.com/store/apps/details?id=com.universalwatermark",
            PlayUpdateManager.playStoreUrl("com.universalwatermark")
        )
    }

    @Test
    fun isInstalledFromPlay_matchesVendingOnly() {
        assertTrue(PlayUpdateManager.isInstalledFromPlay("com.android.vending"))
        assertFalse(PlayUpdateManager.isInstalledFromPlay("com.google.android.packageinstaller"))
        assertFalse(PlayUpdateManager.isInstalledFromPlay(null))
    }

    @Test
    fun statusOf_mapsPlayConstants() {
        assertEquals(
            RemoteUpdateStatus.AVAILABLE,
            PlayUpdateManager.statusOf(UpdateAvailability.UPDATE_AVAILABLE)
        )
        assertEquals(
            RemoteUpdateStatus.IN_PROGRESS,
            PlayUpdateManager.statusOf(UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS)
        )
        assertEquals(
            RemoteUpdateStatus.NOT_AVAILABLE,
            PlayUpdateManager.statusOf(UpdateAvailability.UPDATE_NOT_AVAILABLE)
        )
    }

    @Test
    fun decide_routesSoftFlexibleImmediateAndSideload() {
        assertEquals(
            PlayUpdateAction.COMPLETE_PENDING,
            PlayUpdateManager.decide(RemoteUpdateStatus.IN_PROGRESS, immediateAllowed = false, flexibleAllowed = false, installedFromPlay = false)
        )
        assertEquals(
            PlayUpdateAction.NOT_FROM_PLAY,
            PlayUpdateManager.decide(RemoteUpdateStatus.AVAILABLE, immediateAllowed = true, flexibleAllowed = true, installedFromPlay = false)
        )
        assertEquals(
            PlayUpdateAction.UP_TO_DATE,
            PlayUpdateManager.decide(RemoteUpdateStatus.NOT_AVAILABLE, immediateAllowed = true, flexibleAllowed = true, installedFromPlay = true)
        )
        assertEquals(
            PlayUpdateAction.START_FLEXIBLE,
            PlayUpdateManager.decide(RemoteUpdateStatus.AVAILABLE, immediateAllowed = true, flexibleAllowed = true, installedFromPlay = true)
        )
        assertEquals(
            PlayUpdateAction.START_IMMEDIATE,
            PlayUpdateManager.decide(RemoteUpdateStatus.AVAILABLE, immediateAllowed = true, flexibleAllowed = false, installedFromPlay = true)
        )
    }
}
