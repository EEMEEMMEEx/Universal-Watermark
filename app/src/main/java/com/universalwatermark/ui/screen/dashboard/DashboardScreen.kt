package com.universalwatermark.ui.screen.dashboard

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.ui.res.stringResource
import com.universalwatermark.R
import com.universalwatermark.ui.components.ProCard
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.universalwatermark.ui.permission.PermissionHandler
import com.universalwatermark.ui.components.LivePreviewCard
import com.universalwatermark.ui.components.PresetPickerDialog

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    onNavigateToSettings: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
    presetViewModel: PresetViewModel = hiltViewModel()
) {
    val isServiceEnabled by viewModel.isServiceEnabled.collectAsState()
    val cameraSettings by viewModel.cameraSettings.collectAsState()
    val presets by presetViewModel.presets.collectAsState()
    val activePreset by presetViewModel.activePreset.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showPermissionBanner by remember { mutableStateOf(false) }
    var showPresetDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && PermissionHandler.hasAllPermissions(context)) {
                showPermissionBanner = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            showPermissionBanner = false
            viewModel.toggleService(true)
        } else {
            showPermissionBanner = true
            viewModel.toggleService(false)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = stringResource(R.string.dashboard_settings_cd)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isServiceEnabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isServiceEnabled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(R.string.dashboard_service_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isServiceEnabled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(
                                if (isServiceEnabled) R.string.dashboard_service_running else R.string.dashboard_service_stopped
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isServiceEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isServiceEnabled,
                        onCheckedChange = { isChecked -> 
                            if (isChecked) {
                                if (PermissionHandler.hasAllPermissions(context)) {
                                    showPermissionBanner = false
                                    viewModel.toggleService(true)
                                } else {
                                    val requiredPermissions = PermissionHandler.getRequiredPermissions().toTypedArray()
                                    permissionLauncher.launch(requiredPermissions)
                                }
                            } else {
                                viewModel.toggleService(false)
                            }
                        }
                    )
                }

                if (showPermissionBanner) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.errorContainer)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.dashboard_permission_required),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        ) {
                            Text(stringResource(R.string.dashboard_permission_settings))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            AssistChip(
                onClick = { showPresetDialog = true },
                label = {
                    Text(
                        text = activePreset?.name?.let { stringResource(R.string.preset_active_format, it) }
                            ?: stringResource(R.string.preset_chip_default)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.align(Alignment.Start)
            )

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

            Spacer(modifier = Modifier.height(12.dp))



            // Live Preview Card
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
            ) {
                Text(
                    text = stringResource(R.string.dashboard_preview_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.dashboard_preview_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            LivePreviewCard(
                settings = cameraSettings,
                onPositionSelected = { pos -> viewModel.updateOverlayPosition(pos) }
            )
        }
    }
}
