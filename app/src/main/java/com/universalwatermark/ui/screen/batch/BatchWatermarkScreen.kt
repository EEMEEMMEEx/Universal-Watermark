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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.universalwatermark.ui.SettingsToggleItem
import com.universalwatermark.ui.components.ProButton
import com.universalwatermark.ui.components.ProCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchWatermarkScreen(
    onNavigateBack: () -> Unit,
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
                title = { Text("ประทับลายน้ำหลายรูป (Batch)") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                    if (uiState.selectedUris.isEmpty()) "เลือกรูปภาพจากแกลเลอรี"
                    else "เลือกใหม่ (${uiState.selectedUris.size} รูป)"
                )
            }

            ProCard(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    SettingsToggleItem(
                        title = "ประทับซ้ำแม้เคยทำแล้ว",
                        subtitle = "บังคับประมวลผลรูปที่เคยอยู่ในประวัติอีกครั้ง",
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
                                "เสร็จสิ้น: สำเร็จ ${uiState.completedCount} / ล้มเหลว ${uiState.failedCount}"
                            } else {
                                "กำลังประมวลผล $processed / ${uiState.totalCount} รูป..."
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
                                Text("เปิดดูใน Gallery History")
                            }
                        }
                    }
                }
            }

            if (uiState.selectedUris.isNotEmpty()) {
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
                            contentDescription = "Selected Batch Photo",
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
                    Text("เริ่มประทับลายน้ำ ${uiState.selectedUris.size} รูป")
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "เลือกรูปภาพเก่าที่ต้องการประทับลายน้ำพร้อมกันได้สูงสุด 50 รูป",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
