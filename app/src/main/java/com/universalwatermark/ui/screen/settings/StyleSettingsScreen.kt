package com.universalwatermark.ui.screen.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import com.universalwatermark.R
import com.universalwatermark.ui.components.LivePreviewCard
import com.universalwatermark.ui.components.ProButton
import com.universalwatermark.ui.components.ProCard
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.universalwatermark.ui.SelectionDialog
import com.universalwatermark.ui.ColorPickerItem
import com.universalwatermark.ui.SliderItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyleSettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.cameraSettingsFlow.collectAsState()

    var showTemplateDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }

    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.setLogo(uri)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_cat_style_title)) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Compact pinned Live Preview so style edits show immediately
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                LivePreviewCard(
                    settings = settings,
                    modifier = Modifier.height(168.dp),
                    onPositionSelected = null
                )
            }
            HorizontalDivider()

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    val classicLabel = stringResource(R.string.style_template_classic)
                    val modernLabel = stringResource(R.string.style_template_modern)
                    val minimalLabel = stringResource(R.string.style_template_minimal)
                    val templateName = when (settings.templateId) {
                        1 -> modernLabel
                        2 -> minimalLabel
                        else -> classicLabel
                    }
                    ProCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                stringResource(R.string.style_template_section),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(templateName, style = MaterialTheme.typography.bodyMedium)
                            ProButton(
                                onClick = { showTemplateDialog = true },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text(stringResource(R.string.style_template_change))
                            }
                        }
                    }
                }

                item {
                    ProCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                stringResource(R.string.style_logo_section),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                stringResource(
                                    if (settings.customLogoPath != null) R.string.style_logo_set
                                    else R.string.style_logo_none
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(modifier = Modifier.padding(top = 8.dp)) {
                                ProButton(onClick = { logoPickerLauncher.launch("image/*") }) {
                                    Text(stringResource(R.string.style_logo_pick))
                                }
                                if (settings.customLogoPath != null) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(onClick = { viewModel.setLogo(null) }) {
                                        Text(stringResource(R.string.common_delete))
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    ProCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                stringResource(R.string.style_text_section),
                                style = MaterialTheme.typography.titleSmall
                            )

                            // Font Family
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(stringResource(R.string.style_font_label))
                                ProButton(onClick = { showFontDialog = true }) {
                                    Text(settings.googleFontName)
                                }
                            }

                            // Text Style (Bold)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(stringResource(R.string.style_bold_label))
                                Switch(
                                    checked = settings.textStyle == 1,
                                    onCheckedChange = { viewModel.updateTextStyle(if (it) 1 else 0) }
                                )
                            }

                            // Text Shadow
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(stringResource(R.string.style_shadow_label))
                                Switch(
                                    checked = settings.textShadowEnabled,
                                    onCheckedChange = { viewModel.updateTextShadow(it) }
                                )
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                            // Size Slider
                            SliderItem(
                                title = stringResource(R.string.style_size_format, settings.textSize.toInt()),
                                value = settings.textSize,
                                valueRange = 20f..80f,
                                onValueChange = { viewModel.updateTextSize(it) }
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                            // Color Picker
                            ColorPickerItem(
                                selectedColor = settings.textColor,
                                onColorSelected = { viewModel.updateTextColor(it) }
                            )
                        }
                    }
                }
            }
        }

        // Dialogs
        if (showTemplateDialog) {
            val classicLabel = stringResource(R.string.style_template_classic)
            val modernLabel = stringResource(R.string.style_template_modern)
            val minimalLabel = stringResource(R.string.style_template_minimal)
            SelectionDialog(
                title = stringResource(R.string.style_template_dialog_title),
                options = listOf(classicLabel, modernLabel, minimalLabel),
                selectedOption = when (settings.templateId) {
                    1 -> modernLabel
                    2 -> minimalLabel
                    else -> classicLabel
                },
                onSelect = { option ->
                    val newId = when (option) {
                        modernLabel -> 1
                        minimalLabel -> 2
                        else -> 0
                    }
                    viewModel.updateTemplateId(newId)
                    showTemplateDialog = false
                },
                onDismiss = { showTemplateDialog = false }
            )
        }

        if (showFontDialog) {
            SelectionDialog(
                title = stringResource(R.string.style_font_label),
                options = listOf("Roboto", "Oswald", "Roboto Mono", "Playfair Display", "Inter", "Cursive", "Noto Sans Thai Looped"),
                selectedOption = settings.googleFontName,
                onSelect = {
                    viewModel.updateGoogleFontName(it)
                    showFontDialog = false
                },
                onDismiss = { showFontDialog = false }
            )
        }
    }
}
