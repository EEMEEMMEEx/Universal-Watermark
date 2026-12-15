package com.universalwatermark.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Size
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.universalwatermark.BuildConfig
import com.universalwatermark.data.ImageFormat
import com.universalwatermark.data.SettingsRepository
import com.universalwatermark.data.local.datastore.UserProfileDataStore
import com.universalwatermark.data.local.db.dao.WatermarkHistoryDao
import com.universalwatermark.data.local.db.entity.WatermarkHistoryEntity
import com.universalwatermark.engine.crypto.CryptoManager
import com.universalwatermark.engine.crypto.JpegPayloadHasher
import com.universalwatermark.engine.crypto.PhotoVerifier
import com.universalwatermark.engine.metadata.ExifWriter
import com.universalwatermark.engine.metadata.MetadataCollector
import com.universalwatermark.engine.renderer.WatermarkRenderer
import com.universalwatermark.util.FileNameGenerator
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONObject

@HiltWorker
class WatermarkWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val metadataCollector: MetadataCollector,
    private val watermarkRenderer: WatermarkRenderer,
    private val historyDao: WatermarkHistoryDao,
    private val settingsRepository: SettingsRepository,
    private val userProfileDataStore: UserProfileDataStore,
    private val cryptoManager: CryptoManager
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val imageUriString = inputData.getString("IMAGE_URI") ?: return@withContext Result.failure()
        val forceReprocess = inputData.getBoolean("FORCE_REPROCESS", false)
        val batchIndex = inputData.getInt("BATCH_INDEX", 1)
        val imageUri = Uri.parse(imageUriString)

        try {
            // 0. Check if already processed (skipped when batch reprocessing)
            if (!forceReprocess) {
                val existing = historyDao.getHistoryByUri(imageUriString)
                if (existing != null && existing.status == "SUCCESS") {
                    return@withContext Result.success()
                }
            }

            // 1. Collect Metadata
            val metadata = metadataCollector.collectMetadata(imageUri)

            // 2. Fetch User Settings & Toggles
            val settings = settingsRepository.cameraSettingsFlow.first()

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

            // 3. Build OverlayConfig
            val dateFormat = java.text.SimpleDateFormat(if (settings.dateWatermarkEnabled && settings.timeWatermarkEnabled) "${settings.dateFormat} HH:mm:ss" else if (settings.dateWatermarkEnabled) settings.dateFormat else "HH:mm:ss", if (settings.isThaiLanguage) java.util.Locale("th", "TH") else java.util.Locale.getDefault())
            val dateStr = "${metadata["DATE"]} ${metadata["TIME"]}"
            
            // We use the current date or parse from metadata
            val dateObj = try { 
                val defaultParser = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                defaultParser.parse(dateStr) ?: java.util.Date() 
            } catch(e:Exception){ java.util.Date() }

            val config = com.universalwatermark.engine.renderer.OverlayConfig(
                templateId = settings.templateId, 
                date = dateObj,
                address = metadata["ADDRESS"] ?: "",
                latLon = metadata["GPS"] ?: "",
                userName = settings.inspectorName, // Mapping inspector to User
                orgName = settings.projectName,    // Mapping project to Org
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
                
                // Style configurations
                position = com.universalwatermark.engine.renderer.OverlayPosition.valueOf(settings.overlayPosition),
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
                textStrokeEnabled = settings.textStrokeEnabled,
                textStrokeWidth = settings.textStrokeWidth,
                textStrokeColor = settings.textStrokeColor,
                
                // Rich data
                compassEnabled = settings.compassEnabled,
                showCompass = settings.compassEnabled,
                compassHeading = metadata["AZIMUTH"]?.toFloatOrNull() ?: 0f,
                azimuth = metadata["AZIMUTH"]?.toFloatOrNull() ?: 0f,
                altitudeEnabled = settings.altitudeEnabled,
                speedEnabled = settings.speedEnabled,
                altitude = metadata["ALTITUDE"]?.toDoubleOrNull() ?: 0.0,
                speed = metadata["SPEED"]?.toFloatOrNull() ?: 0f
            )

            // 4. Output File Setup using MediaStore (to show in Gallery)
            val noteValue = settings.customNote.trim()
            val safeFolderName = if (settings.isNoteEnabled && noteValue.isNotBlank()) {
                noteValue.replace("[\\\\/:*?\"<>|]".toRegex(), "_")
            } else {
                ""
            }
            val subFolder = if (safeFolderName.isNotBlank()) "/$safeFolderName" else ""

            val (fileExt, mimeType) = when (settings.imageFormat) {
                ImageFormat.JPEG -> "jpg" to "image/jpeg"
                ImageFormat.PNG -> "png" to "image/png"
                ImageFormat.WEBP -> "webp" to "image/webp"
            }

            val baseFileName = FileNameGenerator.generateFileName(
                format = settings.fileNameFormat,
                date = dateObj,
                note = settings.customNote,
                address = metadata["ADDRESS"] ?: "",
                index = batchIndex,
                tags = settings.tags
            )
            val fileName = "${baseFileName}.${fileExt}"

            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/UniversalWatermark" + subFolder)
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }

            val resolver = context.contentResolver
            val outputUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                ?: return@withContext Result.failure()

            // 5. Render Watermark
            val outputStream = resolver.openOutputStream(outputUri) ?: run {
                try { resolver.delete(outputUri, null, null) } catch (_: Exception) {}
                return@withContext Result.failure()
            }
            val renderResult = watermarkRenderer.render(
                sourceUri = imageUri,
                outputStream = outputStream,
                config = config,
                imageFormat = settings.imageFormat,
                compressionQuality = settings.compressionQuality
            )
            
            if (renderResult.isSuccess) {
                // 5.5 Generate Streaming Non-APP1 Hash and Signature for JPEG (BEFORE removing IS_PENDING)
                var finalMetadataJson = metadata.toString()
                if (settings.imageFormat == ImageFormat.JPEG) {
                    try {
                        val imageHash = resolver.openInputStream(outputUri)?.use { stream ->
                            JpegPayloadHasher.hashNonApp1(stream)
                        }

                        if (!imageHash.isNullOrBlank()) {
                            val userName = userProfileDataStore.userName.first()
                            val artistName = if (userName.isNotBlank()) userName else "Universal Watermark User"
                            val softwareName = "Universal Watermark v${BuildConfig.VERSION_NAME}"
                            val capturedAtIso = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US).format(dateObj)
                            val gpsSummary = metadata["GPS"] ?: ""

                            val canonicalPayload = PhotoVerifier.buildCanonicalPayload(
                                version = 2,
                                imageHash = imageHash,
                                capturedAt = capturedAtIso,
                                gps = gpsSummary,
                                artist = artistName,
                                software = softwareName
                            )

                            val signature = cryptoManager.signData(canonicalPayload)
                            val publicKey = cryptoManager.getPublicKeyBase64()

                            val signatureJson = JSONObject().apply {
                                put("v", 2)
                                put("imageHash", imageHash)
                                put("capturedAt", capturedAtIso)
                                put("gps", gpsSummary)
                                put("artist", artistName)
                                put("software", softwareName)
                                put("signature", signature)
                                put("publicKey", publicKey)
                            }.toString()

                            val lat = metadata["LATITUDE"]?.toDoubleOrNull()
                            val lon = metadata["LONGITUDE"]?.toDoubleOrNull()
                            val alt = metadata["ALTITUDE"]?.toDoubleOrNull()

                            ExifWriter.writeSignatureAndCloneExif(
                                context = context,
                                originalUri = imageUri,
                                outputUri = outputUri,
                                signatureJson = signatureJson,
                                artistName = artistName,
                                lat = lat,
                                lon = lon,
                                alt = alt
                            )

                            finalMetadataJson = "$metadata, SIGNATURE_V2_EMBEDDED: $signature"
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // Release pending state after EVERYTHING is written
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(outputUri, contentValues, null, null)
                } else {
                    try {
                        val intent = android.content.Intent(android.content.Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                        intent.data = outputUri
                        context.sendBroadcast(intent)
                    } catch (e: Exception) {}
                }
                
                // 6. Delete Original Photo if enabled
                if (settings.deleteOriginalPhoto) {
                    try {
                        resolver.delete(imageUri, null, null)
                    } catch (e: SecurityException) {
                        // Ignored if API 29+ Scope Storage blocks deletion
                        e.printStackTrace()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // 7. Save History
                historyDao.insertHistory(
                    WatermarkHistoryEntity(
                        originalUri = imageUriString,
                        watermarkedUri = outputUri.toString(),
                        templateId = 0L,
                        processedAt = System.currentTimeMillis(),
                        metadataJson = finalMetadataJson,
                        status = "SUCCESS"
                    )
                )

                // 7. Post Notification
                try {
                    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val channel = NotificationChannel(
                            "watermark_success",
                            "Watermark Success",
                            NotificationManager.IMPORTANCE_DEFAULT
                        )
                        notificationManager.createNotificationChannel(channel)
                    }

                    var thumbnail: Bitmap? = null
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            thumbnail = resolver.loadThumbnail(outputUri, Size(512, 512), null)
                        } else {
                            @Suppress("DEPRECATION")
                            thumbnail = MediaStore.Images.Media.getBitmap(resolver, outputUri)
                        }
                    } catch (e: Exception) { e.printStackTrace() }

                    val intent = Intent(context, Class.forName("com.universalwatermark.MainActivity")).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    val pendingIntent: PendingIntent = PendingIntent.getActivity(
                        context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )

                    val builder = NotificationCompat.Builder(context, "watermark_success")
                        .setSmallIcon(com.universalwatermark.R.mipmap.ic_launcher)
                        .setContentTitle("บันทึกภาพลายน้ำสำเร็จ")
                        .setContentText("แตะเพื่อดูรูปภาพ")
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true)

                    if (thumbnail != null) {
                        builder.setLargeIcon(thumbnail)
                        builder.setStyle(NotificationCompat.BigPictureStyle().bigPicture(thumbnail))
                    }

                    notificationManager.notify(outputUri.hashCode(), builder.build())
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                Result.success()
            } else {
                try {
                    resolver.delete(outputUri, null, null)
                } catch (_: Exception) {}
                historyDao.insertHistory(
                    WatermarkHistoryEntity(
                        originalUri = imageUriString,
                        watermarkedUri = "",
                        templateId = 0L,
                        processedAt = System.currentTimeMillis(),
                        metadataJson = metadata.toString(),
                        status = "FAILED"
                    )
                )
                Result.failure()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }
}
