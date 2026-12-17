package com.universalwatermark

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.IntentCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.universalwatermark.ui.components.SoftUpdateDialog
import com.universalwatermark.ui.navigation.WatermarkNavGraph
import com.universalwatermark.ui.theme.UniversalWatermarkTheme
import com.universalwatermark.updater.OtaState
import com.universalwatermark.updater.OtaUpdateManager
import com.universalwatermark.updater.PlayUpdateManager
import com.universalwatermark.updater.PlayUpdateState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val sharedVerifyUri = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)
        setContent {
            UniversalWatermarkTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val pendingVerifyUri by sharedVerifyUri.collectAsStateWithLifecycle()
                    WatermarkAppRoot(
                        pendingVerifyUri = pendingVerifyUri,
                        onPendingVerifyConsumed = { sharedVerifyUri.value = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("image/") == true) {
            val uri = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            if (uri != null) {
                sharedVerifyUri.value = uri.toString()
            }
        }
    }
}

@Composable
private fun WatermarkAppRoot(
    pendingVerifyUri: String?,
    onPendingVerifyConsumed: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val otaState by OtaUpdateManager.state.collectAsStateWithLifecycle()
    val playState by PlayUpdateManager.state.collectAsStateWithLifecycle()
    val isInstalledFromPlay = remember(context) {
        PlayUpdateManager.isInstalledFromPlay(PlayUpdateManager.installerPackage(context))
    }
    var dismissedPromptKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        OtaUpdateManager.init(context)
        if (isInstalledFromPlay) {
            PlayUpdateManager.check(context)
        }
        if (OtaUpdateManager.autoUpdateEnabled.value) {
            OtaUpdateManager.checkForUpdatesIfIdle(context)
        }
    }

    DisposableEffect(lifecycleOwner, isInstalledFromPlay) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                OtaUpdateManager.onResume(context)
                if (isInstalledFromPlay) {
                    scope.launch { PlayUpdateManager.onResume(context) }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    WatermarkNavGraph(
        pendingVerifyUri = pendingVerifyUri,
        onPendingVerifyConsumed = onPendingVerifyConsumed
    )

    // Soft Update prompt (dismissible; Play Store for Play installs, GitHub OTA for sideload)
    val promptKey: String? = if (isInstalledFromPlay) {
        when (val ps = playState) {
            is PlayUpdateState.Available -> "play:${ps.versionCode}:${ps.updateInProgress}"
            is PlayUpdateState.Downloaded -> "play:downloaded"
            else -> null
        }
    } else {
        when (val os = otaState) {
            is OtaState.UpdateAvailable -> "ota:avail:${os.releaseInfo.versionName}"
            is OtaState.ReadyToInstall -> "ota:ready:${os.releaseInfo.versionName}"
            else -> null
        }
    }

    if (promptKey != null && dismissedPromptKey != promptKey) {
        SoftUpdateDialog(
            isInstalledFromPlay = isInstalledFromPlay,
            otaState = otaState,
            playState = playState,
            onDismiss = { dismissedPromptKey = promptKey },
            onPlayUpdate = {
                scope.launch { PlayUpdateManager.startUpdate(context) }
            },
            onOtaDownload = { release ->
                OtaUpdateManager.startDownload(context, release)
            },
            onOtaInstall = { release, apkPath ->
                OtaUpdateManager.installDownloadedApk(context, release, apkPath)
            }
        )
    }
}
