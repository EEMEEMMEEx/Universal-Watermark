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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.universalwatermark.BuildConfig
import com.universalwatermark.R
import com.universalwatermark.ui.components.ProCard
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
                }
            }
            item {
                ProCard(modifier = Modifier.fillMaxWidth()) {
                    SettingsCategoryItem(
                        icon = Icons.Outlined.Policy,
                        title = stringResource(R.string.settings_cat_privacy_title),
                        subtitle = stringResource(R.string.settings_cat_privacy_subtitle),
                        onClick = {
                            uriHandler.openUri("https://bearnannan.github.io/Universal-Watermark/privacy_policy")
                        }
                    )
                }
            }
            item {
                Text(
                    text = "${stringResource(R.string.app_name)} v${BuildConfig.VERSION_NAME}",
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
