package com.universalwatermark.updater

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.universalwatermark.R
import com.universalwatermark.service.WorkActivityTracker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Pure, unit-testable decision for what the app should do with Play Core update info. */
enum class PlayUpdateAction {
    START_IMMEDIATE,
    START_FLEXIBLE,
    COMPLETE_PENDING,
    NOT_FROM_PLAY,
    UP_TO_DATE
}

/** Normalized availability decoupled from Play Core integer constants. */
enum class RemoteUpdateStatus {
    AVAILABLE,
    IN_PROGRESS,
    NOT_AVAILABLE
}

sealed interface PlayUpdateState {
    object Idle : PlayUpdateState
    object Checking : PlayUpdateState
    data class Available(
        val versionCode: Int,
        val updateInProgress: Boolean
    ) : PlayUpdateState

    data class Downloading(val progressPercent: Int) : PlayUpdateState
    object Downloaded : PlayUpdateState
    data class Unavailable(val reason: String) : PlayUpdateState
    object UpToDate : PlayUpdateState
}

/**
 * Google Play In-App Updates manager (Flexible & Immediate) gated to installs originating
 * from Google Play (`com.android.vending`). Sideloaded installs use [OtaUpdateManager].
 */
object PlayUpdateManager {
    private const val TAG = "PlayUpdateManager"
    const val REQUEST_CODE = 4201
    const val PLAY_STORE_INSTALLER = "com.android.vending"

    private val _state = MutableStateFlow<PlayUpdateState>(PlayUpdateState.Idle)
    val state: StateFlow<PlayUpdateState> = _state.asStateFlow()

    private var installListener: InstallStateUpdatedListener? = null

    fun resetState() {
        _state.value = PlayUpdateState.Idle
    }

    fun playStoreUrl(context: Context): String = playStoreUrl(context.packageName)

    fun playStoreUrl(packageName: String): String =
        "https://play.google.com/store/apps/details?id=$packageName"

    fun openPlayStore(context: Context): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(playStoreUrl(context))).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open Play listing", e)
            false
        }
    }

    fun statusOf(updateAvailability: Int): RemoteUpdateStatus = when (updateAvailability) {
        UpdateAvailability.UPDATE_AVAILABLE -> RemoteUpdateStatus.AVAILABLE
        UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> RemoteUpdateStatus.IN_PROGRESS
        else -> RemoteUpdateStatus.NOT_AVAILABLE
    }

    fun decide(
        status: RemoteUpdateStatus,
        immediateAllowed: Boolean,
        flexibleAllowed: Boolean,
        installedFromPlay: Boolean = true
    ): PlayUpdateAction = when {
        status == RemoteUpdateStatus.IN_PROGRESS -> PlayUpdateAction.COMPLETE_PENDING
        !installedFromPlay -> PlayUpdateAction.NOT_FROM_PLAY
        status == RemoteUpdateStatus.NOT_AVAILABLE -> PlayUpdateAction.UP_TO_DATE
        flexibleAllowed -> PlayUpdateAction.START_FLEXIBLE
        immediateAllowed -> PlayUpdateAction.START_IMMEDIATE
        else -> PlayUpdateAction.NOT_FROM_PLAY
    }

    fun actionFor(info: AppUpdateInfo, installedFromPlay: Boolean): PlayUpdateAction = decide(
        status = statusOf(info.updateAvailability()),
        immediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
        flexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
        installedFromPlay = installedFromPlay
    )

    fun installerPackage(context: Context): String? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getInstallerPackageName(context.packageName)
        }
    } catch (e: Exception) {
        Log.w(TAG, "Installer info unavailable: ${e.message}")
        null
    }

    fun isInstalledFromPlay(installerPackage: String?): Boolean =
        installerPackage == PLAY_STORE_INSTALLER

    fun findActivity(context: Context): Activity? {
        var current: Context? = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }

    private fun manager(context: Context): AppUpdateManager? = try {
        AppUpdateManagerFactory.create(context)
    } catch (e: Exception) {
        Log.e(TAG, "Play Core unavailable", e)
        null
    }

    private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { value -> continuation.resume(value) }
        addOnFailureListener { error -> continuation.resumeWithException(error) }
    }

    /** Queries Play Core for updates when installed from Play Store. Never throws. */
    suspend fun check(context: Context): Result<AppUpdateInfo?> = withContext(Dispatchers.IO) {
        if (!isInstalledFromPlay(installerPackage(context))) {
            _state.value = PlayUpdateState.Idle
            return@withContext Result.success(null)
        }
        val appUpdateManager = manager(context)
            ?: return@withContext failUnavailable("Google Play is unavailable on this device.")
        _state.value = PlayUpdateState.Checking
        try {
            val info = appUpdateManager.appUpdateInfo.awaitResult()
            val status = statusOf(info.updateAvailability())
            _state.value = when {
                info.installStatus() == InstallStatus.DOWNLOADED -> PlayUpdateState.Downloaded
                status == RemoteUpdateStatus.AVAILABLE -> PlayUpdateState.Available(
                    versionCode = info.availableVersionCode(),
                    updateInProgress = false
                )
                status == RemoteUpdateStatus.IN_PROGRESS -> PlayUpdateState.Available(
                    versionCode = info.availableVersionCode(),
                    updateInProgress = true
                )
                else -> PlayUpdateState.UpToDate
            }
            Result.success(info)
        } catch (e: Exception) {
            Log.w(TAG, "Play update check failed: ${e.message}")
            failUnavailable(e.localizedMessage ?: "Failed to check Google Play for updates.")
        }
    }

    @Volatile
    internal var isBusyProvider: () -> Boolean = { WorkActivityTracker.isBusy() }

    fun shouldDeferUpdateRestart(isBusy: Boolean = isBusyProvider()): Boolean = isBusy

    suspend fun startUpdate(context: Context): Result<PlayUpdateAction> {
        if (shouldDeferUpdateRestart()) {
            val msg = context.getString(R.string.update_deferred_busy)
            return unavailableAction(msg)
        }
        val activity = findActivity(context)
            ?: return Result.failure(IllegalStateException("Activity required to start Play update."))
        val appUpdateManager = manager(context)
            ?: return unavailableAction("Google Play is unavailable on this device.")
        return try {
            val info = appUpdateManager.appUpdateInfo.awaitResult()
            if (info.installStatus() == InstallStatus.DOWNLOADED) {
                completeUpdate(context)
                return Result.success(PlayUpdateAction.COMPLETE_PENDING)
            }
            when (val action = actionFor(info, isInstalledFromPlay(installerPackage(context)))) {
                PlayUpdateAction.START_FLEXIBLE -> {
                    registerInstallListener(appUpdateManager)
                    appUpdateManager.startUpdateFlowForResult(
                        info,
                        activity,
                        AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build(),
                        REQUEST_CODE
                    )
                    Result.success(action)
                }

                PlayUpdateAction.START_IMMEDIATE -> {
                    registerInstallListener(appUpdateManager)
                    appUpdateManager.startUpdateFlowForResult(
                        info,
                        activity,
                        AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
                        REQUEST_CODE
                    )
                    Result.success(action)
                }

                PlayUpdateAction.COMPLETE_PENDING -> {
                    completeUpdate(context)
                    Result.success(action)
                }

                PlayUpdateAction.NOT_FROM_PLAY -> {
                    _state.value = PlayUpdateState.Idle
                    Result.success(action)
                }

                PlayUpdateAction.UP_TO_DATE -> {
                    _state.value = PlayUpdateState.UpToDate
                    Result.success(action)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Starting Play update flow failed: ${e.message}")
            unavailableAction(e.localizedMessage ?: "Unable to start Google Play update.")
        }
    }

    suspend fun completeUpdate(context: Context): Result<Unit> {
        val appUpdateManager = manager(context)
            ?: return Result.failure(IllegalStateException("Google Play is unavailable on this device."))
        return try {
            appUpdateManager.completeUpdate()
            _state.value = PlayUpdateState.Downloaded
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "Completing Play update failed: ${e.message}")
            Result.failure(e)
        }
    }

    /** Called on ON_RESUME to refresh flexible/immediate Play update state. */
    suspend fun onResume(context: Context) {
        if (!isInstalledFromPlay(installerPackage(context))) return
        val appUpdateManager = manager(context) ?: return
        try {
            val info = appUpdateManager.appUpdateInfo.awaitResult()
            if (info.installStatus() == InstallStatus.DOWNLOADED) {
                _state.value = PlayUpdateState.Downloaded
                return
            }
            when (statusOf(info.updateAvailability())) {
                RemoteUpdateStatus.IN_PROGRESS -> {
                    registerInstallListener(appUpdateManager)
                    _state.value = PlayUpdateState.Available(
                        versionCode = info.availableVersionCode(),
                        updateInProgress = true
                    )
                }

                RemoteUpdateStatus.AVAILABLE -> {
                    _state.value = PlayUpdateState.Available(
                        versionCode = info.availableVersionCode(),
                        updateInProgress = false
                    )
                }

                RemoteUpdateStatus.NOT_AVAILABLE -> {
                    if (_state.value !is PlayUpdateState.Idle) {
                        _state.value = PlayUpdateState.UpToDate
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Play resume check failed: ${e.message}")
        }
    }

    private fun registerInstallListener(appUpdateManager: AppUpdateManager) {
        if (installListener != null) return
        val listener = InstallStateUpdatedListener { installState ->
            when (installState.installStatus()) {
                InstallStatus.DOWNLOADING -> {
                    val total = installState.totalBytesToDownload()
                    val percent = if (total > 0) {
                        ((installState.bytesDownloaded() * 100) / total).toInt().coerceIn(0, 100)
                    } else {
                        0
                    }
                    _state.value = PlayUpdateState.Downloading(percent)
                }

                InstallStatus.DOWNLOADED -> _state.value = PlayUpdateState.Downloaded
                InstallStatus.INSTALLED -> _state.value = PlayUpdateState.UpToDate
                InstallStatus.FAILED -> _state.value =
                    PlayUpdateState.Unavailable("Google Play update installation failed.")

                else -> Unit
            }
        }
        installListener = listener
        appUpdateManager.registerListener(listener)
    }

    private fun failUnavailable(reason: String): Result<AppUpdateInfo?> {
        _state.value = PlayUpdateState.Unavailable(reason)
        return Result.failure(IllegalStateException(reason))
    }

    private fun unavailableAction(reason: String): Result<PlayUpdateAction> {
        _state.value = PlayUpdateState.Unavailable(reason)
        return Result.failure(IllegalStateException(reason))
    }
}
