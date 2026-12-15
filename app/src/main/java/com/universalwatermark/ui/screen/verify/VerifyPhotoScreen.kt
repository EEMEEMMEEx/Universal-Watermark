package com.universalwatermark.ui.screen.verify

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.GppBad
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.universalwatermark.engine.crypto.VerificationResult
import com.universalwatermark.engine.crypto.VerificationStatus
import com.universalwatermark.ui.components.ProButton
import com.universalwatermark.ui.components.ProCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerifyPhotoScreen(
    initialUri: String? = null,
    onNavigateBack: () -> Unit,
    viewModel: VerifyPhotoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(initialUri) {
        if (!initialUri.isNullOrBlank()) {
            viewModel.verifyPhoto(Uri.parse(initialUri))
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.verifyPhoto(uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ตรวจสอบลายเซ็นภาพ (Verify)") },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.ImageSearch, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("เลือกรูปภาพเพื่อตรวจสอบ")
            }

            uiState.selectedUri?.let { uri ->
                ProCard(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Selected Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
            }

            if (uiState.isVerifying) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.result?.let { result ->
                VerificationResultCard(result = result)
            }
        }
    }
}

@Composable
private fun VerificationResultCard(result: VerificationResult) {
    val (containerColor, contentColor, icon, title) = when (result.status) {
        VerificationStatus.VERIFIED -> Quad(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            Icons.Outlined.Verified,
            "ยืนยันความถูกต้องสำเร็จ (VERIFIED)"
        )
        VerificationStatus.LEGACY_V1 -> Quad(
            Color(0xFF3E2723),
            Color(0xFFFFD54F),
            Icons.Outlined.WarningAmber,
            "ลายเซ็นเวอร์ชันเก่า (LEGACY v1)"
        )
        VerificationStatus.TAMPERED -> Quad(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            Icons.Outlined.GppBad,
            "ตรวจพบการแก้ไขภาพ (TAMPERED)"
        )
        VerificationStatus.INVALID_SIGNATURE -> Quad(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            Icons.Outlined.GppBad,
            "ลายเซ็นไม่ถูกต้อง (INVALID)"
        )
        VerificationStatus.UNSIGNED -> Quad(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.AutoMirrored.Outlined.HelpOutline,
            "ไม่พบลายเซ็นดิจิทัล (UNSIGNED)"
        )
        VerificationStatus.ERROR -> Quad(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            Icons.Outlined.ErrorOutline,
            "ไม่สามารถตรวจสอบได้ (ERROR)"
        )
    }

    ProCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
            }
            Text(
                text = result.reason,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor
            )
        }
    }

    if (result.artist != null || result.capturedAt != null || result.gps != null || result.software != null || result.keyFingerprint != null) {
        ProCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "รายละเอียดลายเซ็น (Signed Metadata)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                result.artist?.let { MetadataRow("ผู้ถ่าย / Artist", it) }
                result.capturedAt?.let { MetadataRow("เวลาที่ลงนาม", it) }
                result.gps?.let { MetadataRow("พิกัด GPS", it) }
                result.software?.let { MetadataRow("ซอฟต์แวร์", it) }
                result.keyFingerprint?.let { MetadataRow("Key Fingerprint", it) }
                MetadataRow("แหล่งคีย์", if (result.signedByThisDevice) "อุปกรณ์นี้" else "อุปกรณ์อื่น / ไม่ทราบ")
            }
        }
    }
}

@Composable
private fun MetadataRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
