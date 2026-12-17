package com.universalwatermark.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.universalwatermark.ui.theme.UniversalWatermarkTheme
import com.universalwatermark.updater.InstalledAppVersion
import com.universalwatermark.updater.OtaState
import com.universalwatermark.updater.PlayUpdateState
import com.universalwatermark.updater.ReleaseInfo
import org.junit.Rule
import org.junit.Test

class AppUpdateCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sideloadInstall_hidesPlayStoreButtonAndShowsOtaDownload() {
        val release = ReleaseInfo(
            tagName = "v3.9.0",
            versionName = "3.9.0",
            releaseTitle = "Universal Watermark v3.9.0",
            releaseNotes = "Bug fixes",
            downloadUrl = "https://example.com/app.apk",
            apkSize = 1024L
        )
        composeRule.setContent {
            UniversalWatermarkTheme {
                AppUpdateCard(
                    installedVersion = InstalledAppVersion("3.8.0", 380L),
                    isInstalledFromPlay = false,
                    otaState = OtaState.UpdateAvailable(release),
                    playState = PlayUpdateState.Available(390, false),
                    autoUpdateEnabled = true,
                    onToggleAutoUpdate = {},
                    onCheckForUpdates = {},
                    onDownloadUpdate = {},
                    onCancelDownload = {},
                    onInstallUpdate = { _, _ -> },
                    onOpenInstallSettings = {},
                    onRetryError = {},
                    onPlayUpdateClick = {}
                )
            }
        }
        composeRule.onNodeWithText("Download v3.9.0").assertIsDisplayed()
        composeRule.onNodeWithText("Update via Play Store").assertDoesNotExist()
    }
}
