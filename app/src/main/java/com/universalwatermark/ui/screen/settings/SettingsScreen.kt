package com.universalwatermark.ui.screen.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalUriHandler
import com.universalwatermark.BuildConfig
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
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ตั้งค่า (Settings)") },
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
                .padding(16.dp)
        ) {
            item {
                SettingsCategoryItem(
                    icon = Icons.Outlined.WorkOutline,
                    title = "ข้อมูลงาน (Workflow Info)",
                    subtitle = "Project, Inspector, Notes, Tags",
                    onClick = onNavigateToWorkflow
                )
                HorizontalDivider()
            }
            item {
                SettingsCategoryItem(
                    icon = Icons.Outlined.Palette,
                    title = "ดีไซน์ (Style & Theme)",
                    subtitle = "Template, Font, Color, Size, Logo",
                    onClick = onNavigateToStyle
                )
                HorizontalDivider()
            }
            item {
                SettingsCategoryItem(
                    icon = Icons.Outlined.LocationOn,
                    title = "ข้อมูลที่แสดง (Display Content)",
                    subtitle = "Date/Time, Location, GPS, Compass, Altitude",
                    onClick = onNavigateToContent
                )
                HorizontalDivider()
            }
            item {
                SettingsCategoryItem(
                    icon = Icons.Outlined.Settings,
                    title = "ระบบ (System & Output)",
                    subtitle = "Format, Quality, Naming, Folders",
                    onClick = onNavigateToSystem
                )
                HorizontalDivider()
            }
            item {
                SettingsCategoryItem(
                    icon = Icons.Outlined.Policy,
                    title = "นโยบายความเป็นส่วนตัว",
                    subtitle = "Privacy Policy",
                    onClick = {
                        uriHandler.openUri("https://bearnannan.github.io/Universal-Watermark/privacy_policy")
                    }
                )
            }
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Universal Watermark v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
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
            .padding(vertical = 16.dp),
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
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 14.sp,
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
