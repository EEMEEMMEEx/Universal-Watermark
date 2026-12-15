package com.universalwatermark.ui.screen.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.universalwatermark.data.ImageFormat
import com.universalwatermark.ui.FileNameFormatDialog
import com.universalwatermark.ui.SelectionDialog
import com.universalwatermark.ui.SettingsToggleItem
import com.universalwatermark.ui.TextInputDialog
import com.universalwatermark.ui.components.ProButton
import com.universalwatermark.ui.components.ProCard
import com.universalwatermark.util.FileNameGenerator
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemSettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.cameraSettingsFlow.collectAsState()
    val context = LocalContext.current

    var showQualityDialog by remember { mutableStateOf(false) }
    var showFormatDialog by remember { mutableStateOf(false) }
    var showFileNameFormatDialog by remember { mutableStateOf(false) }
    var showAddFolderDialog by remember { mutableStateOf(false) }

    val presetFolders = listOf("DCIM/Camera", "Pictures", "DCIM/Screenshots")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ระบบ (System & Output)") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                Text("รูปแบบและคุณภาพไฟล์ (Output Format)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))

                ProCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column {
                            Text("ฟอร์แมตไฟล์ (Image Format)", style = MaterialTheme.typography.titleSmall)
                            Text(settings.imageFormat.name, style = MaterialTheme.typography.bodyMedium)
                            if (settings.imageFormat != ImageFormat.JPEG) {
                                Text(
                                    text = "หมายเหตุ: Digital Signature Verification รองรับเฉพาะ JPEG",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ProButton(onClick = { showFormatDialog = true }, modifier = Modifier.padding(top = 8.dp)) {
                                Text("เปลี่ยนฟอร์แมตไฟล์")
                            }
                        }

                        HorizontalDivider()

                        Column {
                            Text("การบีบอัด (Compression Quality)", style = MaterialTheme.typography.titleSmall)
                            Text("${settings.compressionQuality}%", style = MaterialTheme.typography.bodyMedium)
                            ProButton(onClick = { showQualityDialog = true }, modifier = Modifier.padding(top = 8.dp)) {
                                Text("เปลี่ยนระดับคุณภาพ")
                            }
                        }

                        HorizontalDivider()

                        Column {
                            val previewName = FileNameGenerator.generateFileName(
                                format = settings.fileNameFormat,
                                date = Date(),
                                note = settings.customNote.ifBlank { "MyNote" },
                                address = "Bangkok",
                                index = 1,
                                tags = settings.tags
                            )
                            Text("รูปแบบชื่อไฟล์ (File Name Format)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "$previewName.${settings.imageFormat.name.lowercase()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            ProButton(onClick = { showFileNameFormatDialog = true }, modifier = Modifier.padding(top = 8.dp)) {
                                Text("เลือกรูปแบบชื่อไฟล์")
                            }
                        }
                    }
                }
            }

            item {
                Text("โฟลเดอร์ที่ตรวจจับอัตโนมัติ (Monitored Folders)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))

                ProCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SettingsToggleItem(
                            title = "ตรวจจับทุกโฟลเดอร์ (Monitor All Folders)",
                            subtitle = "หากปิด จะตรวจจับเฉพาะโฟลเดอร์ที่เลือกด้านล่าง",
                            isEnabled = settings.monitorAllFolders,
                            onToggle = { viewModel.updateMonitorAllFolders(it) }
                        )

                        if (!settings.monitorAllFolders) {
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(8.dp))
                            val allFolders = (presetFolders + settings.monitoredFolders).distinct()
                            allFolders.forEach { folder ->
                                val isChecked = settings.monitoredFolders.any { it.equals(folder, ignoreCase = true) }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { checked ->
                                                val updated = if (checked) {
                                                    settings.monitoredFolders + folder
                                                } else {
                                                    settings.monitoredFolders.filterNot { it.equals(folder, ignoreCase = true) }.toSet()
                                                }
                                                viewModel.updateMonitoredFolders(updated)
                                            }
                                        )
                                        Text(folder, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (folder !in presetFolders) {
                                        IconButton(
                                            onClick = {
                                                viewModel.updateMonitoredFolders(settings.monitoredFolders - folder)
                                            }
                                        ) {
                                            Icon(Icons.Outlined.Close, contentDescription = "Remove Folder")
                                        }
                                    }
                                }
                            }

                            ProButton(
                                onClick = { showAddFolderDialog = true },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("เพิ่มโฟลเดอร์")
                            }
                        }
                    }
                }
            }

            item {
                Text("การจัดการไฟล์ (File Management)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                ProCard(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        SettingsToggleItem(
                            title = "ลบรูปต้นฉบับหลังจากใส่ลายน้ำ",
                            subtitle = "Delete Original Photo",
                            isEnabled = settings.deleteOriginalPhoto,
                            onToggle = { isChecked ->
                                if (isChecked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
                                    try {
                                        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                                        intent.data = Uri.parse("package:${context.packageName}")
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                                        context.startActivity(intent)
                                    }
                                } else {
                                    viewModel.updateDeleteOriginalPhoto(isChecked)
                                }
                            }
                        )
                    }
                }
            }
        }

        if (showFormatDialog) {
            SelectionDialog(
                title = "เลือกฟอร์แมตไฟล์",
                options = ImageFormat.entries.map { it.name },
                selectedOption = settings.imageFormat.name,
                onSelect = { option ->
                    viewModel.updateImageFormat(ImageFormat.valueOf(option))
                    showFormatDialog = false
                },
                onDismiss = { showFormatDialog = false }
            )
        }

        if (showQualityDialog) {
            SelectionDialog(
                title = "เลือกระดับคุณภาพ",
                options = listOf("100% (ดีที่สุด)", "90% (ดีมาก)", "80% (ปานกลาง)", "60% (ประหยัดพื้นที่)"),
                selectedOption = when (settings.compressionQuality) {
                    100 -> "100% (ดีที่สุด)"
                    80 -> "80% (ปานกลาง)"
                    60 -> "60% (ประหยัดพื้นที่)"
                    else -> "90% (ดีมาก)"
                },
                onSelect = { option ->
                    val value = when (option) {
                        "100% (ดีที่สุด)" -> 100
                        "80% (ปานกลาง)" -> 80
                        "60% (ประหยัดพื้นที่)" -> 60
                        else -> 90
                    }
                    viewModel.updateCompressionQuality(value)
                    showQualityDialog = false
                },
                onDismiss = { showQualityDialog = false }
            )
        }

        if (showFileNameFormatDialog) {
            FileNameFormatDialog(
                currentFormat = settings.fileNameFormat,
                onFormatSelected = { format ->
                    viewModel.updateFileNameFormat(format)
                    showFileNameFormatDialog = false
                },
                onDismiss = { showFileNameFormatDialog = false },
                sampleNote = settings.customNote.ifBlank { "MyNote" }
            )
        }

        if (showAddFolderDialog) {
            TextInputDialog(
                title = "เพิ่มโฟลเดอร์ที่ต้องการตรวจจับ",
                initialValue = "",
                placeholder = "เช่น DCIM/OpenCamera",
                onConfirm = { folder ->
                    val trimmed = folder.trim().trim('/')
                    if (trimmed.isNotBlank()) {
                        viewModel.updateMonitoredFolders(settings.monitoredFolders + trimmed)
                    }
                    showAddFolderDialog = false
                },
                onDismiss = { showAddFolderDialog = false }
            )
        }
    }
}
