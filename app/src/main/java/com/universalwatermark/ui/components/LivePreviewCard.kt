package com.universalwatermark.ui.components

import android.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.universalwatermark.R
import com.universalwatermark.data.CameraSettings
import com.universalwatermark.engine.renderer.OverlayConfig
import com.universalwatermark.engine.renderer.OverlayPosition
import com.universalwatermark.engine.renderer.WatermarkDrawer
import java.util.Date

@Composable
fun LivePreviewCard(
    settings: CameraSettings,
    modifier: Modifier = Modifier,
    onPositionSelected: ((String) -> Unit)? = null
) {
    val context = LocalContext.current

    // Load Noto Sans Thai Looped typeface dynamically only if selected in settings
    val notoTypeface = remember(context, settings.googleFontName) {
        if (settings.googleFontName == "Noto Sans Thai Looped") {
            try {
                val fontResId = context.resources.getIdentifier("noto_sans_thai_looped", "font", context.packageName)
                if (fontResId != 0) {
                    androidx.core.content.res.ResourcesCompat.getFont(context, fontResId)
                } else null
            } catch (e: Exception) {
                null
            }
        } else null
    }

    // Convert CameraSettings to OverlayConfig
    val config = remember(settings, notoTypeface) {
        val logoBitmap = if (settings.customLogoPath != null) {
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    android.graphics.ImageDecoder.decodeBitmap(android.graphics.ImageDecoder.createSource(context.contentResolver, android.net.Uri.parse(settings.customLogoPath)))
                } else {
                    @Suppress("DEPRECATION")
                    android.provider.MediaStore.Images.Media.getBitmap(context.contentResolver, android.net.Uri.parse(settings.customLogoPath))
                }
            } catch(e:Exception){ null }
        } else null

        OverlayConfig(
            templateId = settings.templateId,
            date = Date(),
            address = if (settings.isAddressEnabled) "123 Mockingbird Lane, Bangkok, Thailand" else "",
            latLon = if (settings.isCoordinatesEnabled) "13.7563° N, 100.5018° E" else "",
            userName = settings.inspectorName,
            orgName = settings.projectName,
            deviceAlias = settings.customNote,
            assetNumber = settings.tags,
            customText = "",
            
            showDate = settings.dateWatermarkEnabled,
            showTime = settings.timeWatermarkEnabled,
            showAddress = settings.isAddressEnabled,
            showLatLon = settings.isCoordinatesEnabled,
            showUser = settings.isInspectorEnabled && settings.inspectorName.isNotEmpty(),
            showOrg = settings.isProjectEnabled && settings.projectName.isNotEmpty(),
            showDevice = settings.isNoteEnabled && settings.customNote.isNotEmpty(),
            showAsset = settings.isTagsEnabled && settings.tags.isNotEmpty(),
            showCustomText = false,
            showLogo = settings.customLogoPath != null,
            logoBitmap = logoBitmap,
            
            position = try { OverlayPosition.valueOf(settings.overlayPosition) } catch (e: Exception) { OverlayPosition.BOTTOM_RIGHT },
            textColor = settings.textColor,
            textSize = settings.textSize,
            alpha = settings.textAlpha,
            datePattern = settings.dateFormat,
            useThaiLocale = settings.isThaiLanguage,
            textShadowEnabled = settings.textShadowEnabled,
            textBackgroundEnabled = settings.textBackgroundEnabled,
            textStyle = settings.textStyle,
            fontFamily = settings.fontFamily,
            textOrder = settings.customTextOrder,
            googleFontName = settings.googleFontName,
            customTypeface = notoTypeface,
            textStrokeEnabled = settings.textStrokeEnabled,
            textStrokeWidth = settings.textStrokeWidth,
            textStrokeColor = settings.textStrokeColor,
            
            compassEnabled = settings.compassEnabled,
            showCompass = settings.compassEnabled,
            compassHeading = 45f,
            azimuth = 45f,
            altitudeEnabled = settings.altitudeEnabled,
            speedEnabled = settings.speedEnabled,
            altitude = 15.5,
            speed = 0f
        )
    }

    val frameShape = RoundedCornerShape(12.dp)
    val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(frameShape)
            .border(1.dp, outlineColor, frameShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        ComposeColor(0xFF1E2430),
                        ComposeColor(0xFF2B3445),
                        ComposeColor(0xFF151A22)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Camera viewfinder rule-of-thirds grid & corner brackets
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridColor = ComposeColor.White.copy(alpha = 0.18f)
            val bracketColor = ComposeColor.White.copy(alpha = 0.45f)
            val gridStroke = 0.75.dp.toPx()
            val bracketStroke = 1.5.dp.toPx()
            val inset = 10.dp.toPx()
            val arm = 12.dp.toPx()

            // Rule-of-thirds guide lines
            val thirdW = size.width / 3f
            val thirdH = size.height / 3f
            drawLine(gridColor, Offset(thirdW, 0f), Offset(thirdW, size.height), strokeWidth = gridStroke)
            drawLine(gridColor, Offset(thirdW * 2f, 0f), Offset(thirdW * 2f, size.height), strokeWidth = gridStroke)
            drawLine(gridColor, Offset(0f, thirdH), Offset(size.width, thirdH), strokeWidth = gridStroke)
            drawLine(gridColor, Offset(0f, thirdH * 2f), Offset(size.width, thirdH * 2f), strokeWidth = gridStroke)

            // Viewfinder corner brackets
            // Top-left
            drawLine(bracketColor, Offset(inset, inset), Offset(inset + arm, inset), strokeWidth = bracketStroke)
            drawLine(bracketColor, Offset(inset, inset), Offset(inset, inset + arm), strokeWidth = bracketStroke)
            // Top-right
            drawLine(bracketColor, Offset(size.width - inset, inset), Offset(size.width - inset - arm, inset), strokeWidth = bracketStroke)
            drawLine(bracketColor, Offset(size.width - inset, inset), Offset(size.width - inset, inset + arm), strokeWidth = bracketStroke)
            // Bottom-left
            drawLine(bracketColor, Offset(inset, size.height - inset), Offset(inset + arm, size.height - inset), strokeWidth = bracketStroke)
            drawLine(bracketColor, Offset(inset, size.height - inset), Offset(inset, size.height - inset - arm), strokeWidth = bracketStroke)
            // Bottom-right
            drawLine(bracketColor, Offset(size.width - inset, size.height - inset), Offset(size.width - inset - arm, size.height - inset), strokeWidth = bracketStroke)
            drawLine(bracketColor, Offset(size.width - inset, size.height - inset), Offset(size.width - inset, size.height - inset - arm), strokeWidth = bracketStroke)

            // Watermark preview rendered by the real engine
            drawIntoCanvas { canvas ->
                WatermarkDrawer.draw(
                    canvas = canvas.nativeCanvas,
                    width = size.width.toInt(),
                    height = size.height.toInt(),
                    config = config,
                    scale = size.width / 1080f
                )
            }
        }
        
        // Interactive 3x3 Grid
        if (onPositionSelected != null) {
            val activePosition = config.position.name
            val accentColor = MaterialTheme.colorScheme.primary
            androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxSize()) {
                val rowWeight = 1f
                val positions = listOf(
                    listOf("TOP_LEFT" to R.string.pos_top_left, "TOP_CENTER" to R.string.pos_top_center, "TOP_RIGHT" to R.string.pos_top_right),
                    listOf("CENTER_LEFT" to R.string.pos_center_left, "CENTER" to R.string.pos_center, "CENTER_RIGHT" to R.string.pos_center_right),
                    listOf("BOTTOM_LEFT" to R.string.pos_bottom_left, "BOTTOM_CENTER" to R.string.pos_bottom_center, "BOTTOM_RIGHT" to R.string.pos_bottom_right)
                )
                
                positions.forEach { rowItems ->
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth().weight(rowWeight)
                    ) {
                        rowItems.forEach { (posId, posLabelRes) ->
                            val isSelected = posId == activePosition
                            val posLabel = stringResource(posLabelRes)
                            val cellDescription = stringResource(R.string.preview_position_format, posLabel)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .then(
                                        if (isSelected) {
                                            Modifier
                                                .background(accentColor.copy(alpha = 0.14f))
                                                .border(1.5.dp, accentColor.copy(alpha = 0.7f))
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .semantics {
                                        contentDescription = cellDescription
                                        role = Role.Button
                                        selected = isSelected
                                    }
                                    .clickable(
                                        onClick = { onPositionSelected(posId) }
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}
