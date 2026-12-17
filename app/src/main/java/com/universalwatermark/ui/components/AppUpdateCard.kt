package com.universalwatermark.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.universalwatermark.R
import com.universalwatermark.updater.InstalledAppVersion
import com.universalwatermark.updater.OtaErrorKind
import com.universalwatermark.updater.OtaState
import com.universalwatermark.updater.PlayUpdateState
import com.universalwatermark.updater.ReleaseInfo

@Composable
fun AppUpdateCard(
    installedVersion: InstalledAppVersion,
    isInstalledFromPlay: Boolean,
    otaState: OtaState,
    playState: PlayUpdateState,
    autoUpdateEnabled: Boolean,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstallUpdate: (ReleaseInfo, String) -> Unit,
    onOpenInstallSettings: () -> Unit,
    onRetryError: () -> Unit,
    onPlayUpdateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ProCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.update_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(
                            R.string.update_current_version,
                            installedVersion.versionName,
                            installedVersion.versionCode
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.update_auto_check_title),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.update_auto_check_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = autoUpdateEnabled,
                    onCheckedChange = onToggleAutoUpdate
                )
            }

            // Play Store section is strictly hidden on sideloaded installs
            if (isInstalledFromPlay) {
                when (playState) {
                    is PlayUpdateState.Available -> {
                        Text(
                            text = stringResource(R.string.update_status_play_available, playState.versionCode),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Button(
                            onClick = onPlayUpdateClick,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.update_action_play_update))
                        }
                    }

                    is PlayUpdateState.Downloading -> {
                        Text(
                            text = stringResource(R.string.update_status_play_downloading, playState.progressPercent),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LinearProgressIndicator(
                            progress = { playState.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is PlayUpdateState.Downloaded -> {
                        Text(
                            text = stringResource(R.string.update_status_play_downloaded),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Button(
                            onClick = onPlayUpdateClick,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.update_action_play_complete))
                        }
                    }

                    else -> Unit
                }
            }

            // GitHub OTA status & actions
            when (otaState) {
                is OtaState.Idle -> {
                    OutlinedButton(
                        onClick = onCheckForUpdates,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.update_action_check))
                    }
                }

                is OtaState.Checking -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = stringResource(R.string.update_status_checking),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is OtaState.UpToDate -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.update_status_up_to_date, otaState.version),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onCheckForUpdates,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.update_action_check_again))
                    }
                }

                is OtaState.UpdateAvailable -> {
                    Text(
                        text = stringResource(R.string.update_status_available, otaState.releaseInfo.versionName),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (otaState.releaseInfo.releaseNotes.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = otaState.releaseInfo.releaseNotes.take(260) +
                                    if (otaState.releaseInfo.releaseNotes.length > 260) "…" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    if (!isInstalledFromPlay) {
                        Button(
                            onClick = { onDownloadUpdate(otaState.releaseInfo) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.update_action_download, otaState.releaseInfo.versionName))
                        }
                    }
                }

                is OtaState.Downloading -> {
                    Text(
                        text = stringResource(
                            R.string.update_status_downloading,
                            otaState.releaseInfo.versionName,
                            otaState.progressPercent
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { otaState.progressPercent / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = onCancelDownload,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.update_action_cancel))
                    }
                }

                is OtaState.ReadyToInstall -> {
                    Text(
                        text = stringResource(R.string.update_status_ready, otaState.releaseInfo.versionName),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Button(
                        onClick = { onInstallUpdate(otaState.releaseInfo, otaState.apkFilePath) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.update_action_install, otaState.releaseInfo.versionName))
                    }
                }

                is OtaState.Installing -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = stringResource(R.string.update_status_installing, otaState.releaseInfo.versionName),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is OtaState.Error -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = otaState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (otaState.kind == OtaErrorKind.INSTALL_PERMISSION) {
                        Button(
                            onClick = onOpenInstallSettings,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.update_action_allow_install))
                        }
                    } else {
                        OutlinedButton(
                            onClick = onRetryError,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.update_action_retry))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dismissible Soft Update dialog shown on launch when a newer version is available
 * via Google Play (for Play installs) or GitHub Releases (for sideloaded installs).
 */
@Composable
fun SoftUpdateDialog(
    isInstalledFromPlay: Boolean,
    otaState: OtaState,
    playState: PlayUpdateState,
    onDismiss: () -> Unit,
    onPlayUpdate: () -> Unit,
    onOtaDownload: (ReleaseInfo) -> Unit,
    onOtaInstall: (ReleaseInfo, String) -> Unit
) {
    val release = when (otaState) {
        is OtaState.UpdateAvailable -> otaState.releaseInfo
        is OtaState.ReadyToInstall -> otaState.releaseInfo
        else -> null
    }

    val title: String
    val body: String
    val confirmLabel: String
    val onConfirm: () -> Unit

    if (isInstalledFromPlay) {
        val needsCompletion = playState is PlayUpdateState.Downloaded ||
            (playState is PlayUpdateState.Available && playState.updateInProgress)
        val versionCode = (playState as? PlayUpdateState.Available)?.versionCode ?: 0
        title = if (release != null) {
            stringResource(R.string.update_dialog_title, release.versionName)
        } else {
            stringResource(R.string.update_dialog_play_title, versionCode)
        }
        body = if (needsCompletion) {
            stringResource(R.string.update_status_play_downloaded)
        } else {
            stringResource(R.string.update_dialog_play_body)
        }
        confirmLabel = if (needsCompletion) {
            stringResource(R.string.update_action_play_complete)
        } else {
            stringResource(R.string.update_dialog_update_now)
        }
        onConfirm = onPlayUpdate
    } else if (otaState is OtaState.ReadyToInstall) {
        title = stringResource(R.string.update_dialog_title, otaState.releaseInfo.versionName)
        body = stringResource(R.string.update_dialog_ready_body, otaState.releaseInfo.versionName)
        confirmLabel = stringResource(R.string.update_action_install, otaState.releaseInfo.versionName)
        onConfirm = { onOtaInstall(otaState.releaseInfo, otaState.apkFilePath) }
    } else if (otaState is OtaState.UpdateAvailable) {
        title = stringResource(R.string.update_dialog_title, otaState.releaseInfo.versionName)
        body = stringResource(R.string.update_dialog_ota_body)
        confirmLabel = stringResource(R.string.update_dialog_update_now)
        onConfirm = { onOtaDownload(otaState.releaseInfo) }
    } else {
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (release != null && release.releaseNotes.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = release.releaseNotes.take(260) +
                                if (release.releaseNotes.length > 260) "…" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onDismiss()
                onConfirm()
            }) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.update_dialog_later))
            }
        }
    )
}
