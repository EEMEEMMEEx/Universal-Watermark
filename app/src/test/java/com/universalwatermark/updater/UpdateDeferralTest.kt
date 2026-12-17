package com.universalwatermark.updater

import com.universalwatermark.service.WorkActivityTracker
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateDeferralTest {

    @After
    fun tearDown() {
        WorkActivityTracker.setMonitorRunning(false)
        WorkActivityTracker.setBatchRunning(false)
        PlayUpdateManager.isBusyProvider = { WorkActivityTracker.isBusy() }
        OtaUpdateManager.isBusyProvider = { WorkActivityTracker.isBusy() }
    }

    @Test
    fun tracker_reportsBusyWhenMonitorOrBatchActive() {
        assertFalse(WorkActivityTracker.isBusy())
        WorkActivityTracker.setMonitorRunning(true)
        assertTrue(WorkActivityTracker.isBusy())
        assertTrue(PlayUpdateManager.shouldDeferUpdateRestart())
        assertTrue(OtaUpdateManager.shouldDeferInstall())

        WorkActivityTracker.setMonitorRunning(false)
        assertFalse(WorkActivityTracker.isBusy())

        WorkActivityTracker.setBatchRunning(true)
        assertTrue(WorkActivityTracker.isBusy())
        assertTrue(PlayUpdateManager.shouldDeferUpdateRestart())
        assertTrue(OtaUpdateManager.shouldDeferInstall())
    }
}
