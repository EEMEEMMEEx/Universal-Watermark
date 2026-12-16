package com.universalwatermark.ui.screen.batch

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.universalwatermark.R
import com.universalwatermark.ui.SettingsToggleItem
import com.universalwatermark.ui.components.ProButton
import com.universalwatermark.ui.components.ProCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchWatermarkScreen(
    onNavigateBack: (() -> Unit)? = null,
    onNavigateToSettings: (() -> Unit)? = null,
    onNavigateToHistory: () -> Unit,
    viewModel: BatchWatermarkViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val multiPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 50)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.setSelectedUris(uris)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.batch_title)) },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.common_back)
                            )
                        }
                    }
                },
                actions = {
                    if (onNavigateToSettings != null) {
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = stringResource(R.string.dashboard_settings_cd)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProButton(
                onClick = {
                    multiPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !uiState.isRunning,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (uiState.selectedUris.isEmpty()) stringResource(R.string.batch_pick_photos)
                    else stringResource(R.string.batch_pick_again, uiState.selectedUris.size)
                )
            }

            ProCard(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    SettingsToggleItem(
                        title = stringResource(R.string.batch_force_title),
                        subtitle = stringResource(R.string.batch_force_subtitle),
                        isEnabled = uiState.forceReprocess,
                        onToggle = { if (!uiState.isRunning) viewModel.setForceReprocess(it) }
                    )
                }
            }

            if (uiState.isRunning || uiState.isFinished) {
                val processed = uiState.completedCount + uiState.failedCount
                val progress = if (uiState.totalCount > 0) processed.toFloat() / uiState.totalCount else 0f
                ProCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (uiState.isFinished) {
                                stringResource(R.string.batch_finished_summary, uiState.completedCount, uiState.failedCount)
                            } else {
                                stringResource(R.string.batch_processing_summary, processed, uiState.totalCount)
                            },
                            style = MaterialTheme.typography.titleSmall
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (uiState.isFinished) {
                            OutlinedButton(
                                onClick = onNavigateToHistory,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(stringResource(R.string.batch_open_history))
                            }
                        }
                    }
                }
            }

            if (uiState.selectedUris.isNotEmpty()) {
                val photoCd = stringResource(R.string.batch_photo_cd)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(uiState.selectedUris) { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = photoCd,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                }

                ProButton(
                    onClick = { viewModel.startBatchWatermark() },
                    enabled = !uiState.isRunning,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.batch_start_button, uiState.selectedUris.size))
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.batch_empty_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
