package com.universalwatermark.ui.screen.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.universalwatermark.R
import com.universalwatermark.ui.components.AppUpdateCard
import com.universalwatermark.ui.components.PresetPickerDialog
import com.universalwatermark.ui.components.ProCard
import com.universalwatermark.ui.screen.dashboard.PresetViewModel
import com.universalwatermark.updater.OtaUpdateManager
import com.universalwatermark.updater.PlayUpdateManager
import kotlinx.coroutines.launch
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToWorkflow: () -> Unit,
    onNavigateToStyle: () -> Unit,
    onNavigateToContent: () -> Unit,
    onNavigateToSystem: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var installedVersion by remember(context) {
        mutableStateOf(OtaUpdateManager.getInstalledAppVersion(context))
    }
    val otaState by OtaUpdateManager.state.collectAsStateWithLifecycle()
    val playState by PlayUpdateManager.state.collectAsStateWithLifecycle()
    val autoUpdateEnabled by OtaUpdateManager.autoUpdateEnabled.collectAsStateWithLifecycle()
    val isInstalledFromPlay = remember(context) {
        PlayUpdateManager.isInstalledFromPlay(PlayUpdateManager.installerPackage(context))
    }
    val presetViewModel: PresetViewModel = hiltViewModel()
    val presets by presetViewModel.presets.collectAsState()
    val activePreset by presetViewModel.activePreset.collectAsState()
    var showPresetDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                installedVersion = OtaUpdateManager.getInstalledAppVersion(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ProCard(modifier = Modifier.fillMaxWidth()) {
                    SettingsCategoryItem(
                        icon = Icons.Outlined.WorkOutline,
                        title = stringResource(R.string.settings_cat_workflow_title),
                        subtitle = stringResource(R.string.settings_cat_workflow_subtitle),
                        onClick = onNavigateToWorkflow
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsCategoryItem(
                        icon = Icons.Outlined.Palette,
                        title = stringResource(R.string.settings_cat_style_title),
                        subtitle = stringResource(R.string.settings_cat_style_subtitle),
                        onClick = onNavigateToStyle
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsCategoryItem(
                        icon = Icons.Outlined.LocationOn,
                        title = stringResource(R.string.settings_cat_content_title),
                        subtitle = stringResource(R.string.settings_cat_content_subtitle),
                        onClick = onNavigateToContent
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsCategoryItem(
                        icon = Icons.Outlined.Settings,
                        title = stringResource(R.string.settings_cat_system_title),
                        subtitle = stringResource(R.string.settings_cat_system_subtitle),
                        onClick = onNavigateToSystem
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsCategoryItem(
                        icon = Icons.Outlined.Tune,
                        title = stringResource(R.string.settings_cat_presets_title),
                        subtitle = activePreset?.name ?: stringResource(R.string.settings_cat_presets_subtitle),
                        onClick = { showPresetDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsCategoryItem(
                        icon = Icons.Outlined.Language,
                        title = stringResource(R.string.settings_cat_language_title),
                        subtitle = when (AppCompatDelegate.getApplicationLocales().toLanguageTags()) {
                            "th" -> stringResource(R.string.language_thai)
                            "en" -> stringResource(R.string.language_english)
                            else -> stringResource(R.string.language_system)
                        },
                        onClick = { showLanguageDialog = true }
                    )
                }
            }
            item {
                AppUpdateCard(
                    installedVersion = installedVersion,
                    isInstalledFromPlay = isInstalledFromPlay,
                    otaState = otaState,
                    playState = playState,
                    autoUpdateEnabled = autoUpdateEnabled,
                    onToggleAutoUpdate = { enabled ->
                        OtaUpdateManager.setAutoUpdateEnabled(enabled, context)
                    },
                    onCheckForUpdates = {
                        scope.launch {
                            OtaUpdateManager.checkForUpdates(installedVersion.versionName)
                            if (isInstalledFromPlay) {
                                PlayUpdateManager.check(context)
                            }
                        }
                    },
                    onDownloadUpdate = { release ->
                        OtaUpdateManager.startDownload(context, release)
                    },
                    onCancelDownload = {
                        OtaUpdateManager.cancelDownload()
                    },
                    onInstallUpdate = { release, apkPath ->
                        OtaUpdateManager.installDownloadedApk(context, release, apkPath)
                    },
                    onOpenInstallSettings = {
                        OtaUpdateManager.openInstallPermissionSettings(context)
                    },
                    onRetryError = {
                        OtaUpdateManager.retryAfterError(context, installedVersion.versionName) {
                            scope.launch { OtaUpdateManager.checkForUpdates(installedVersion.versionName) }
                        }
                    },
                    onPlayUpdateClick = {
                        scope.launch { PlayUpdateManager.startUpdate(context) }
                    }
                )
            }
            item {
                ProCard(modifier = Modifier.fillMaxWidth()) {
                    SettingsCategoryItem(
                        icon = Icons.Outlined.Policy,
                        title = stringResource(R.string.settings_cat_privacy_title),
                        subtitle = stringResource(R.string.settings_cat_privacy_subtitle),
                        onClick = {
                            uriHandler.openUri("https://eemeemmeex.github.io/Universal-Watermark/privacy_policy")
                        }
                    )
                }
            }
            item {
                Text(
                    text = "${stringResource(R.string.app_name)} v${installedVersion.versionName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }
        }
    }

    if (showPresetDialog) {
        PresetPickerDialog(
            presets = presets,
            activePresetId = activePreset?.id,
            onDismiss = { showPresetDialog = false },
            onSelect = { presetViewModel.applyPreset(it) },
            onSaveNew = { presetViewModel.saveCurrentAsPreset(it) },
            onOverwrite = { presetViewModel.saveCurrentAsPreset(it.name, it.id) },
            onDelete = { presetViewModel.deletePreset(it) }
        )
    }

    if (showLanguageDialog) {
        val currentTag = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        val options = listOf(
            "" to stringResource(R.string.language_system),
            "en" to stringResource(R.string.language_english),
            "th" to stringResource(R.string.language_thai)
        )
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.settings_cat_language_title)) },
            text = {
                Column {
                    options.forEach { (tag, label) ->
                        val selected = (tag.isEmpty() && currentTag.isEmpty()) || currentTag.startsWith(tag) && tag.isNotEmpty()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val locales = if (tag.isEmpty()) {
                                        LocaleListCompat.getEmptyLocaleList()
                                    } else {
                                        LocaleListCompat.forLanguageTags(tag)
                                    }
                                    AppCompatDelegate.setApplicationLocales(locales)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selected, onClick = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.common_close))
                }
            }
        )
    }
}

@Composable
fun SettingsCategoryItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
