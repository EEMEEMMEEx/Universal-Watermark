package com.universalwatermark.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import com.universalwatermark.ui.components.ProButton
import com.universalwatermark.ui.components.ProCard
import com.universalwatermark.ui.theme.UniversalWatermarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.universalwatermark.data.SettingsRepository
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.filled.Settings
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingWidgetView(
    settingsRepository: SettingsRepository? = null,
    onClose: () -> Unit,
    onFocusRequest: (Boolean) -> Unit,
    onDrag: (Float, Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val context = LocalContext.current
    val resolvedRepository = remember(settingsRepository) {
        settingsRepository ?: SettingsRepository(context.applicationContext)
    }
    val cameraSettings by resolvedRepository.cameraSettingsFlow.collectAsState(initial = null)
    val savedNotes by resolvedRepository.savedNotesFlow.collectAsState(initial = emptySet())
    
    var isExpanded by remember { mutableStateOf(false) }
    var lastInteractionTime by remember { mutableStateOf(System.currentTimeMillis()) }
    
    val scope = rememberCoroutineScope()
    
    // Notify window manager when expanded state changes so we can receive keyboard inputs
    LaunchedEffect(isExpanded) {
        onFocusRequest(isExpanded)
        if (isExpanded) lastInteractionTime = System.currentTimeMillis()
    }
    
    // Auto-Dimming Logic
    var isDimmed by remember { mutableStateOf(false) }
    LaunchedEffect(lastInteractionTime, isExpanded) {
        if (!isExpanded) {
            isDimmed = false
            delay(3000)
            isDimmed = true
        } else {
            isDimmed = false
        }
    }
    
    val alpha by animateFloatAsState(
        targetValue = if (isDimmed) 0.4f else 1.0f,
        animationSpec = tween(durationMillis = 300),
        label = "WidgetAlpha"
    )

    if (cameraSettings == null) return

    UniversalWatermarkTheme {
        Box(
            modifier = Modifier.alpha(alpha)
        ) {
        if (!isExpanded) {
            // Collapsed State: AssistiveTouch Bubble
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { lastInteractionTime = System.currentTimeMillis() },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragEnd() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                lastInteractionTime = System.currentTimeMillis()
                                onDrag(dragAmount.x, dragAmount.y)
                            }
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f))
                        .clickable { 
                            lastInteractionTime = System.currentTimeMillis()
                            isExpanded = true 
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Quick Settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        } else {
            // Expanded State: Quick Settings Dialog
            ProCard(
                elevation = CardDefaults.cardElevation(8.dp),
                modifier = Modifier
                    .width(300.dp)
                    .heightIn(max = 450.dp)
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ตั้งค่าลายน้ำด่วน", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { isExpanded = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    var noteText by remember(cameraSettings?.customNote) { mutableStateOf(cameraSettings?.customNote ?: "") }
                    var tagsText by remember(cameraSettings?.tags) { mutableStateOf(cameraSettings?.tags ?: "") }

                    var expandedNotesMenu by remember { mutableStateOf(false) }

                    ExposedDropdownMenuBox(
                        expanded = expandedNotesMenu,
                        onExpandedChange = { expandedNotesMenu = it }
                    ) {
                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            label = { Text("ข้อความ / Note") },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (noteText.isNotBlank()) {
                                        IconButton(onClick = { 
                                            scope.launch { resolvedRepository.addSavedNote(noteText) }
                                        }) {
                                            Icon(Icons.Default.Save, contentDescription = "Save Note")
                                        }
                                    }
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedNotesMenu)
                                }
                            },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        if (savedNotes.isNotEmpty()) {
                            ExposedDropdownMenu(
                                expanded = expandedNotesMenu,
                                onDismissRequest = { expandedNotesMenu = false }
                            ) {
                                savedNotes.forEach { note ->
                                    DropdownMenuItem(
                                        text = { Text(note) },
                                        onClick = {
                                            noteText = note
                                            expandedNotesMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = tagsText,
                        onValueChange = { tagsText = it },
                        label = { Text("แท็ก (Tags)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = onClose,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ปิดทำงาน")
                        }
                        
                        Row {
                            TextButton(onClick = { isExpanded = false }) {
                                Text("ยกเลิก")
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            ProButton(
                                onClick = {
                                    scope.launch {
                                        resolvedRepository.updateCustomNote(noteText)
                                        resolvedRepository.updateTags(tagsText)
                                        isExpanded = false
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text("บันทึก")
                            }
                        }
                    }
                    }
                }
            }
        }
    }
}
