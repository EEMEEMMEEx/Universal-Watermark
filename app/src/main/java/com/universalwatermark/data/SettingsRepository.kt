package com.universalwatermark.data

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.IOException
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private val Context.legacySettingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "camera_settings",
    produceMigrations = { appContext ->
        listOf(
            object : DataMigration<Preferences> {
                private val legacyServiceKey = booleanPreferencesKey("is_service_enabled")
                private val targetServiceKey = booleanPreferencesKey("is_service_enabled")

                override suspend fun shouldMigrate(currentData: Preferences): Boolean {
                    if (currentData.contains(targetServiceKey)) return false
                    val legacyFile = File(appContext.filesDir, "datastore/settings.preferences_pb")
                    return legacyFile.exists()
                }

                override suspend fun migrate(currentData: Preferences): Preferences {
                    val legacyPrefs = try {
                        appContext.legacySettingsDataStore.data.first()
                    } catch (_: Exception) {
                        emptyPreferences()
                    }
                    val legacyEnabled = legacyPrefs[legacyServiceKey] ?: return currentData
                    return currentData.toMutablePreferences().apply {
                        this[targetServiceKey] = legacyEnabled
                    }
                }

                override suspend fun cleanUp() = Unit
            }
        )
    }
)

@Singleton
class SettingsRepository @Inject constructor(@ApplicationContext private val context: Context) {

    private object PreferencesKeys {
        val FLIP_FRONT_PHOTO = booleanPreferencesKey("flip_front_photo")
        val IMAGE_FORMAT = stringPreferencesKey("image_format")
        val COMPRESSION_QUALITY = intPreferencesKey("compression_quality")
        val SAVE_EXIF = booleanPreferencesKey("save_exif")
        val CUSTOM_SAVE_PATH = stringPreferencesKey("custom_save_path")
        val TARGET_WIDTH = intPreferencesKey("target_width")
        val TARGET_HEIGHT = intPreferencesKey("target_height")
        val VIDEO_QUALITY = stringPreferencesKey("video_quality")
        val ASPECT_RATIO = stringPreferencesKey("aspect_ratio")
        val DATE_WATERMARK = booleanPreferencesKey("date_watermark")
        val TIME_WATERMARK = booleanPreferencesKey("time_watermark")
        val SHUTTER_SOUND = booleanPreferencesKey("shutter_sound")
        val GRID_LINES = booleanPreferencesKey("grid_lines")
        val GRID_TYPE = intPreferencesKey("grid_type") // New Key
        val VIRTUAL_LEVELER_ENABLED = booleanPreferencesKey("virtual_leveler_enabled") // New Key
        val VOLUME_SHUTTER_ENABLED = booleanPreferencesKey("volume_shutter_enabled")
        val CUSTOM_NOTE = stringPreferencesKey("custom_note")
        val DATE_FORMAT = stringPreferencesKey("date_format")
        val IS_THAI_LANGUAGE = booleanPreferencesKey("is_thai_language")
        val TEXT_SHADOW = booleanPreferencesKey("text_shadow")
        val TEXT_BACKGROUND = booleanPreferencesKey("text_background")
        val TEXT_COLOR = intPreferencesKey("text_color")
        val TEXT_SIZE = floatPreferencesKey("text_size")
        val TEXT_STYLE = intPreferencesKey("text_style")
        val BATTERY_SAVER_MODE = booleanPreferencesKey("battery_saver_mode")
        val TEXT_ALPHA = intPreferencesKey("text_alpha")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val OVERLAY_POSITION = stringPreferencesKey("overlay_position")
        val COMPASS_ENABLED = booleanPreferencesKey("compass_enabled")
        val COMPASS_POSITION = stringPreferencesKey("compass_position") // New Key
        val ALTITUDE_ENABLED = booleanPreferencesKey("altitude_enabled")
        val SPEED_ENABLED = booleanPreferencesKey("speed_enabled")
        val PROJECT_NAME = stringPreferencesKey("project_name")
        val INSPECTOR_NAME = stringPreferencesKey("inspector_name")
        val TAGS = stringPreferencesKey("tags")

        val TEXT_STROKE_ENABLED = booleanPreferencesKey("text_stroke_enabled")
        val TEXT_STROKE_WIDTH = floatPreferencesKey("text_stroke_width")
        val TEXT_STROKE_COLOR = intPreferencesKey("text_stroke_color")
        val GOOGLE_FONT_NAME = stringPreferencesKey("google_font_name")
        val TEMPLATE_ID = intPreferencesKey("template_id")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme") // Dark/Light Theme
        // Advanced Camera Controls
        val MANUAL_MODE_ENABLED = booleanPreferencesKey("manual_mode_enabled")
        val ISO = intPreferencesKey("iso")
        val EXPOSURE_TIME = longPreferencesKey("exposure_time")
        val WHITE_BALANCE = stringPreferencesKey("white_balance")
        val FOCUS_MODE = stringPreferencesKey("focus_mode")
        // Image Enhancement Settings
        val AUTO_ENHANCE_ENABLED = booleanPreferencesKey("auto_enhance_enabled")
        val PORTRAIT_MODE_ENABLED = booleanPreferencesKey("portrait_mode_enabled")
        val OBJECT_DETECTION_ENABLED = booleanPreferencesKey("object_detection_enabled")
        val BRIGHTNESS_ADJUSTMENT = floatPreferencesKey("brightness_adjustment")
        val CONTRAST_ADJUSTMENT = floatPreferencesKey("contrast_adjustment")
        val SATURATION_ADJUSTMENT = floatPreferencesKey("saturation_adjustment")
        // Performance Settings
        val PERFORMANCE_MODE = stringPreferencesKey("performance_mode")
        val ENABLE_CACHE = booleanPreferencesKey("enable_cache")
        val MAX_CACHE_SIZE = intPreferencesKey("max_cache_size")
        val ENABLE_BATCH_PROCESSING = booleanPreferencesKey("enable_batch_processing")
        val LOW_MEMORY_MODE = booleanPreferencesKey("low_memory_mode")
        // compassTapeEnabled Removed
        val CUSTOM_LOGO_PATH = stringPreferencesKey("custom_logo_path")
        val CUSTOM_NOTE_HISTORY = stringSetPreferencesKey("custom_note_history")
        val TAGS_HISTORY = stringSetPreferencesKey("tags_history")
        val IS_ADDRESS_ENABLED = booleanPreferencesKey("is_address_enabled")
        val IS_COORDINATES_ENABLED = booleanPreferencesKey("is_coordinates_enabled")
        val CUSTOM_FIELDS = stringPreferencesKey("custom_fields")
        val TEXT_ORDER = stringPreferencesKey("text_order")
        val AVAILABLE_TAGS = stringSetPreferencesKey("available_tags")
        val SAVED_NOTES = stringSetPreferencesKey("saved_notes")
        val SAVE_ORIGINAL_PHOTO = booleanPreferencesKey("save_original_photo")
        val DELETE_ORIGINAL_PHOTO = booleanPreferencesKey("delete_original_photo")
        val FILE_NAME_FORMAT = stringPreferencesKey("file_name_format")
        val CLOUD_PATH = stringPreferencesKey("cloud_path")
        val UPLOAD_ONLY_WIFI = booleanPreferencesKey("upload_only_wifi")
        val UPLOAD_LOW_BATTERY = booleanPreferencesKey("upload_low_battery")
        val GPS_FORMAT = intPreferencesKey("gps_format")
        val ADDRESS_RESOLUTION = stringPreferencesKey("address_resolution")
        val IS_PROJECT_ENABLED = booleanPreferencesKey("is_project_enabled")
        val IS_INSPECTOR_ENABLED = booleanPreferencesKey("is_inspector_enabled")
        val IS_NOTE_ENABLED = booleanPreferencesKey("is_note_enabled")
        val IS_TAGS_ENABLED = booleanPreferencesKey("is_tags_enabled")
        val IS_FLOATING_WIDGET_ENABLED = booleanPreferencesKey("is_floating_widget_enabled")
        val IS_SERVICE_ENABLED = booleanPreferencesKey("is_service_enabled")
        val MONITOR_ALL_FOLDERS = booleanPreferencesKey("monitor_all_folders")
        val MONITORED_FOLDERS = stringSetPreferencesKey("monitored_folders")
    }


    val cameraSettingsFlow: Flow<CameraSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val formatStr = preferences[PreferencesKeys.IMAGE_FORMAT] ?: ImageFormat.JPEG.name
            val imageFormat = try {
                ImageFormat.valueOf(formatStr)
            } catch (e: Exception) {
                ImageFormat.JPEG
            }

            CameraSettings(
                customTextOrder = try {
                    val orderStr = preferences[PreferencesKeys.TEXT_ORDER]
                    if (orderStr.isNullOrBlank()) {
                        listOf(
                            WatermarkItemType.DATE_TIME,
                            WatermarkItemType.GPS,
                            WatermarkItemType.COMPASS,
                            WatermarkItemType.ADDRESS,
                            WatermarkItemType.ALTITUDE_SPEED,
                            WatermarkItemType.PROJECT_NAME,
                            WatermarkItemType.INSPECTOR_NAME,
                            WatermarkItemType.NOTE,
                            WatermarkItemType.TAGS,

                        )
                    } else {
                        orderStr.split(",").mapNotNull { 
                            try { WatermarkItemType.valueOf(it) } catch(e: Exception) { null } 
                        }
                    }
                } catch (e: Exception) {
                    listOf(
                        WatermarkItemType.DATE_TIME, WatermarkItemType.GPS, WatermarkItemType.COMPASS,
                        WatermarkItemType.ADDRESS, WatermarkItemType.ALTITUDE_SPEED,
                        WatermarkItemType.PROJECT_NAME, WatermarkItemType.INSPECTOR_NAME, WatermarkItemType.NOTE, WatermarkItemType.TAGS,

                    )
                },
                flipFrontPhoto = preferences[PreferencesKeys.FLIP_FRONT_PHOTO] ?: true,
                imageFormat = imageFormat,
                compressionQuality = preferences[PreferencesKeys.COMPRESSION_QUALITY] ?: 90,
                saveExif = preferences[PreferencesKeys.SAVE_EXIF] ?: true,
                customSavePath = preferences[PreferencesKeys.CUSTOM_SAVE_PATH],
                targetWidth = preferences[PreferencesKeys.TARGET_WIDTH] ?: -1,
                targetHeight = preferences[PreferencesKeys.TARGET_HEIGHT] ?: -1,
                videoQuality = preferences[PreferencesKeys.VIDEO_QUALITY] ?: "FHD 1080p",
                aspectRatio = preferences[PreferencesKeys.ASPECT_RATIO] ?: "4:3",
                dateWatermarkEnabled = preferences[PreferencesKeys.DATE_WATERMARK] ?: true,
                timeWatermarkEnabled = preferences[PreferencesKeys.TIME_WATERMARK] ?: true,
                shutterSoundEnabled = preferences[PreferencesKeys.SHUTTER_SOUND] ?: true,
                gridLinesEnabled = preferences[PreferencesKeys.GRID_LINES] ?: false,
                gridType = preferences[PreferencesKeys.GRID_TYPE] ?: 0,
                virtualLevelerEnabled = preferences[PreferencesKeys.VIRTUAL_LEVELER_ENABLED] ?: false,
                volumeShutterEnabled = preferences[PreferencesKeys.VOLUME_SHUTTER_ENABLED] ?: true,
                customNote = preferences[PreferencesKeys.CUSTOM_NOTE] ?: "",
                dateFormat = preferences[PreferencesKeys.DATE_FORMAT] ?: "dd/MM/yyyy",
                isThaiLanguage = preferences[PreferencesKeys.IS_THAI_LANGUAGE] ?: false,
                textShadowEnabled = preferences[PreferencesKeys.TEXT_SHADOW] ?: false,
                textBackgroundEnabled = preferences[PreferencesKeys.TEXT_BACKGROUND] ?: false,
                textColor = preferences[PreferencesKeys.TEXT_COLOR] ?: android.graphics.Color.WHITE,
                textSize = preferences[PreferencesKeys.TEXT_SIZE] ?: 36f,
                textStyle = preferences[PreferencesKeys.TEXT_STYLE] ?: 0,
                batterySaverMode = preferences[PreferencesKeys.BATTERY_SAVER_MODE] ?: false,
                textAlpha = preferences[PreferencesKeys.TEXT_ALPHA] ?: 255,
                fontFamily = preferences[PreferencesKeys.FONT_FAMILY] ?: "sans",
                overlayPosition = preferences[PreferencesKeys.OVERLAY_POSITION] ?: "BOTTOM_RIGHT",
                compassEnabled = preferences[PreferencesKeys.COMPASS_ENABLED] ?: false,
                altitudeEnabled = preferences[PreferencesKeys.ALTITUDE_ENABLED] ?: false,
                speedEnabled = preferences[PreferencesKeys.SPEED_ENABLED] ?: false,
                projectName = preferences[PreferencesKeys.PROJECT_NAME] ?: "",
                inspectorName = preferences[PreferencesKeys.INSPECTOR_NAME] ?: "",
                tags = preferences[PreferencesKeys.TAGS] ?: "",
                isProjectEnabled = preferences[PreferencesKeys.IS_PROJECT_ENABLED] ?: true,
                isInspectorEnabled = preferences[PreferencesKeys.IS_INSPECTOR_ENABLED] ?: true,
                isNoteEnabled = preferences[PreferencesKeys.IS_NOTE_ENABLED] ?: true,
                isTagsEnabled = preferences[PreferencesKeys.IS_TAGS_ENABLED] ?: true,

                textStrokeEnabled = preferences[PreferencesKeys.TEXT_STROKE_ENABLED] ?: false,
                textStrokeWidth = preferences[PreferencesKeys.TEXT_STROKE_WIDTH] ?: 3f,
                textStrokeColor = preferences[PreferencesKeys.TEXT_STROKE_COLOR] ?: android.graphics.Color.BLACK,
                googleFontName = preferences[PreferencesKeys.GOOGLE_FONT_NAME] ?: "Roboto",
                templateId = preferences[PreferencesKeys.TEMPLATE_ID] ?: 0,
                isDarkTheme = preferences[PreferencesKeys.IS_DARK_THEME] ?: false, // Dark/Light Theme
                // Advanced Camera Controls
                manualModeEnabled = preferences[PreferencesKeys.MANUAL_MODE_ENABLED] ?: false,
                iso = preferences[PreferencesKeys.ISO] ?: 100,
                exposureTime = preferences[PreferencesKeys.EXPOSURE_TIME] ?: 10000000L,
                whiteBalance = preferences[PreferencesKeys.WHITE_BALANCE] ?: "AUTO",
                focusMode = preferences[PreferencesKeys.FOCUS_MODE] ?: "AUTO",
                // Image Enhancement Settings
                autoEnhanceEnabled = preferences[PreferencesKeys.AUTO_ENHANCE_ENABLED] ?: true,
                portraitModeEnabled = preferences[PreferencesKeys.PORTRAIT_MODE_ENABLED] ?: false,
                objectDetectionEnabled = preferences[PreferencesKeys.OBJECT_DETECTION_ENABLED] ?: false,
                brightnessAdjustment = preferences[PreferencesKeys.BRIGHTNESS_ADJUSTMENT] ?: 0f,
                contrastAdjustment = preferences[PreferencesKeys.CONTRAST_ADJUSTMENT] ?: 0f,
                saturationAdjustment = preferences[PreferencesKeys.SATURATION_ADJUSTMENT] ?: 0f,
                // Performance Settings
                performanceMode = preferences[PreferencesKeys.PERFORMANCE_MODE] ?: "BALANCED",
                enableCache = preferences[PreferencesKeys.ENABLE_CACHE] ?: true,
                maxCacheSize = preferences[PreferencesKeys.MAX_CACHE_SIZE] ?: 10,
                enableBatchProcessing = preferences[PreferencesKeys.ENABLE_BATCH_PROCESSING] ?: false,
                lowMemoryMode = preferences[PreferencesKeys.LOW_MEMORY_MODE] ?: false,
                // compassTapeEnabled Removed
                compassPosition = preferences[PreferencesKeys.COMPASS_POSITION] ?: "CENTER",
                customLogoPath = preferences[PreferencesKeys.CUSTOM_LOGO_PATH],
                isAddressEnabled = preferences[PreferencesKeys.IS_ADDRESS_ENABLED] ?: true,
                isCoordinatesEnabled = preferences[PreferencesKeys.IS_COORDINATES_ENABLED] ?: true,
                cloudPath = preferences[PreferencesKeys.CLOUD_PATH] ?: "",
                customFields = try {
                    val jsonStr = preferences[PreferencesKeys.CUSTOM_FIELDS] ?: "[]"
                    val jsonArray = org.json.JSONArray(jsonStr)
                    val list = mutableListOf<CustomField>()
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        list.add(CustomField(
                            id = obj.optString("id"),
                            label = obj.optString("label"),
                            value = obj.optString("value")
                        ))
                    }
                    list
                } catch (e: Exception) {
                    emptyList()
                },
                availableTags = preferences[PreferencesKeys.AVAILABLE_TAGS] ?: emptySet(),
                saveOriginalPhoto = preferences[PreferencesKeys.SAVE_ORIGINAL_PHOTO] ?: false,
                deleteOriginalPhoto = preferences[PreferencesKeys.DELETE_ORIGINAL_PHOTO] ?: false,
                fileNameFormat = try {
                    FileNameFormat.valueOf(preferences[PreferencesKeys.FILE_NAME_FORMAT] ?: "TIMESTAMP_PROJECT")
                } catch (e: Exception) { FileNameFormat.TIMESTAMP_PROJECT },
                uploadOnlyWifi = preferences[PreferencesKeys.UPLOAD_ONLY_WIFI] ?: false,
                uploadLowBattery = preferences[PreferencesKeys.UPLOAD_LOW_BATTERY] ?: false,
                gpsFormat = preferences[PreferencesKeys.GPS_FORMAT] ?: 0,
                addressResolution = try {
                    LocationFormat.valueOf(preferences[PreferencesKeys.ADDRESS_RESOLUTION] ?: "FULL_ADDRESS")
                } catch (e: Exception) { LocationFormat.FULL_ADDRESS },
                isFloatingWidgetEnabled = preferences[PreferencesKeys.IS_FLOATING_WIDGET_ENABLED] ?: false,
                isServiceEnabled = preferences[PreferencesKeys.IS_SERVICE_ENABLED] ?: false,
                monitorAllFolders = preferences[PreferencesKeys.MONITOR_ALL_FOLDERS] ?: false,
                monitoredFolders = preferences[PreferencesKeys.MONITORED_FOLDERS] ?: setOf("DCIM/Camera")
            )
        }

    val isServiceEnabledFlow: Flow<Boolean> = cameraSettingsFlow.map { it.isServiceEnabled }



    suspend fun updateFlipFrontPhoto(flip: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FLIP_FRONT_PHOTO] = flip
        }
    }

    suspend fun updateImageFormat(format: ImageFormat) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IMAGE_FORMAT] = format.name
        }
    }

    suspend fun updateCompressionQuality(quality: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.COMPRESSION_QUALITY] = quality.coerceIn(10, 100)
        }
    }

    suspend fun updateSaveExif(save: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SAVE_EXIF] = save
        }
    }

    suspend fun updateDeleteOriginalPhoto(delete: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DELETE_ORIGINAL_PHOTO] = delete
        }
    }

    suspend fun updateCustomSavePath(path: String?) {
        context.dataStore.edit { preferences ->
            if (path == null) {
                preferences.remove(PreferencesKeys.CUSTOM_SAVE_PATH)
            } else {
                preferences[PreferencesKeys.CUSTOM_SAVE_PATH] = path
            }
        }
    }

    suspend fun updateTargetResolution(width: Int, height: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TARGET_WIDTH] = width
            preferences[PreferencesKeys.TARGET_HEIGHT] = height
        }
    }

    suspend fun updateVideoQuality(quality: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VIDEO_QUALITY] = quality
        }
    }

    suspend fun updateAspectRatio(ratio: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ASPECT_RATIO] = ratio
        }
    }

    suspend fun updateDateWatermark(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DATE_WATERMARK] = enabled
        }
    }

    suspend fun updateTimeWatermark(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TIME_WATERMARK] = enabled
        }
    }

    suspend fun updateShutterSound(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SHUTTER_SOUND] = enabled
        }
    }

    suspend fun updateGridLines(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.GRID_LINES] = enabled
        }
    }

    suspend fun updateGridType(type: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.GRID_TYPE] = type
        }
    }

    suspend fun updateVirtualLevelerEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VIRTUAL_LEVELER_ENABLED] = enabled
        }
    }

    suspend fun updateVolumeShutterEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VOLUME_SHUTTER_ENABLED] = enabled
        }
    }


    suspend fun updateCustomNote(note: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CUSTOM_NOTE] = note
        }
    }

    suspend fun updateDateFormat(format: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DATE_FORMAT] = format
        }
    }

    suspend fun updateTemplateId(id: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEMPLATE_ID] = id
        }
    }

    suspend fun updateDarkTheme(isDark: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_DARK_THEME] = isDark
        }
    }

    // Advanced Camera Controls
    suspend fun updateManualMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.MANUAL_MODE_ENABLED] = enabled
        }
    }

    suspend fun updateIso(iso: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ISO] = iso.coerceIn(100, 3200)
        }
    }

    suspend fun updateExposureTime(time: Long) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.EXPOSURE_TIME] = time.coerceIn(1000000L, 1000000000L) // 1/1000s to 1s
        }
    }

    suspend fun updateWhiteBalance(wb: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WHITE_BALANCE] = wb
        }
    }

    suspend fun updateFocusMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FOCUS_MODE] = mode
        }
    }

    // Image Enhancement Settings
    suspend fun updateAutoEnhance(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_ENHANCE_ENABLED] = enabled
        }
    }

    suspend fun updatePortraitMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PORTRAIT_MODE_ENABLED] = enabled
        }
    }

    suspend fun updateObjectDetection(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.OBJECT_DETECTION_ENABLED] = enabled
        }
    }

    suspend fun updateBrightnessAdjustment(value: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.BRIGHTNESS_ADJUSTMENT] = value.coerceIn(-100f, 100f)
        }
    }

    suspend fun updateContrastAdjustment(value: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CONTRAST_ADJUSTMENT] = value.coerceIn(-100f, 100f)
        }
    }

    suspend fun updateSaturationAdjustment(value: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SATURATION_ADJUSTMENT] = value.coerceIn(-100f, 100f)
        }
    }

    // Performance Settings
    suspend fun updatePerformanceMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PERFORMANCE_MODE] = mode
        }
    }

    suspend fun updateEnableCache(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ENABLE_CACHE] = enabled
        }
    }

    suspend fun updateMaxCacheSize(size: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.MAX_CACHE_SIZE] = size.coerceIn(5, 50)
        }
    }

    suspend fun updateEnableBatchProcessing(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ENABLE_BATCH_PROCESSING] = enabled
        }
    }

    suspend fun updateLowMemoryMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LOW_MEMORY_MODE] = enabled
        }
    }

    // updateCompassTapeEnabled Removed

    suspend fun updateCustomLogoPath(path: String?) {
        context.dataStore.edit { preferences ->
            if (path == null) {
                preferences.remove(PreferencesKeys.CUSTOM_LOGO_PATH)
            } else {
                preferences[PreferencesKeys.CUSTOM_LOGO_PATH] = path
            }
        }
    }

    suspend fun updateThaiLanguage(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_THAI_LANGUAGE] = enabled
        }
    }

    suspend fun updateTextShadow(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEXT_SHADOW] = enabled
        }
    }

    suspend fun updateTextBackground(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEXT_BACKGROUND] = enabled
        }
    }

    suspend fun updateTextColor(color: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEXT_COLOR] = color
        }
    }

    suspend fun updateTextSize(size: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEXT_SIZE] = size
        }
    }

    suspend fun updateTextStyle(style: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEXT_STYLE] = style
        }
    }


    suspend fun updateBatterySaverMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.BATTERY_SAVER_MODE] = enabled
        }
    }

    suspend fun updateTextAlpha(alpha: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEXT_ALPHA] = alpha.coerceIn(0, 255)
        }
    }

    suspend fun updateFontFamily(fontFamily: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FONT_FAMILY] = fontFamily
        }
    }

    suspend fun updateOverlayPosition(positionName: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.OVERLAY_POSITION] = positionName
        }
    }

    suspend fun updateCompassEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.COMPASS_ENABLED] = enabled
        }
    }

    suspend fun updateAltitudeEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ALTITUDE_ENABLED] = enabled
        }
    }

    suspend fun updateSpeedEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SPEED_ENABLED] = enabled
        }
    }

    suspend fun updateProjectName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PROJECT_NAME] = name
        }
    }

    suspend fun updateInspectorName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.INSPECTOR_NAME] = name
        }
    }

    suspend fun updateTags(tags: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TAGS] = tags
        }
    }



    suspend fun updateTextStrokeEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEXT_STROKE_ENABLED] = enabled
        }
    }

    suspend fun updateTextStrokeWidth(width: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEXT_STROKE_WIDTH] = width
        }
    }

    suspend fun updateTextStrokeColor(color: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEXT_STROKE_COLOR] = color
        }
    }

    suspend fun updateGoogleFontName(fontName: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.GOOGLE_FONT_NAME] = fontName
        }
    }

    val customNoteHistoryFlow: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.CUSTOM_NOTE_HISTORY] ?: emptySet()
        }

    suspend fun addToNoteHistory(note: String) {
        if (note.isBlank()) return
        context.dataStore.edit { preferences ->
            val currentHistory = preferences[PreferencesKeys.CUSTOM_NOTE_HISTORY] ?: emptySet()
            // Limit history size to 10 distinct items
            val newHistory = (currentHistory + note).toList().takeLast(10).toSet() 
            preferences[PreferencesKeys.CUSTOM_NOTE_HISTORY] = newHistory
        }
    }

    suspend fun updateCompassPosition(position: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.COMPASS_POSITION] = position
        }
    }

    val tagsHistoryFlow: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.TAGS_HISTORY] ?: emptySet()
        }

    suspend fun addToTagsHistory(tag: String) {
        if (tag.isBlank()) return
        context.dataStore.edit { preferences ->
            val currentHistory = preferences[PreferencesKeys.TAGS_HISTORY] ?: emptySet()
            // Limit history size to 10 distinct items
            // Convert to list to use takeLast, then back to set
            val newHistory = (currentHistory + tag).toList().takeLast(10).toSet() 
            preferences[PreferencesKeys.TAGS_HISTORY] = newHistory
        }
    }

    // ========== SAVED NOTES (Export/Import) ==========
    val savedNotesFlow: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.SAVED_NOTES] ?: emptySet()
        }

    suspend fun addSavedNote(note: String) {
        if (note.isBlank()) return
        context.dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.SAVED_NOTES] ?: emptySet()
            preferences[PreferencesKeys.SAVED_NOTES] = current + note
        }
    }

    suspend fun removeSavedNote(note: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.SAVED_NOTES] ?: emptySet()
            preferences[PreferencesKeys.SAVED_NOTES] = current - note
        }
    }

    suspend fun updateSavedNotes(notes: Set<String>) {
        context.dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.SAVED_NOTES] ?: emptySet()
            preferences[PreferencesKeys.SAVED_NOTES] = current + notes
        }
    }

    suspend fun clearSavedNotes() {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SAVED_NOTES] = emptySet()
        }
    }

    suspend fun updateGpsFormat(format: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.GPS_FORMAT] = format
        }
    }

    suspend fun updateAddressResolution(resolution: LocationFormat) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ADDRESS_RESOLUTION] = resolution.name
        }
    }

    suspend fun updateAddressEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_ADDRESS_ENABLED] = enabled
        }
    }

    suspend fun updateTextOrder(order: List<WatermarkItemType>) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEXT_ORDER] = order.joinToString(",") { it.name }
        }
    }

    suspend fun updateCoordinatesEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_COORDINATES_ENABLED] = enabled
        }
    }

    suspend fun updateCustomFields(fields: List<CustomField>) {
        val jsonArray = org.json.JSONArray()
        fields.forEach { field ->
            val jsonObject = org.json.JSONObject()
            jsonObject.put("id", field.id)
            jsonObject.put("label", field.label)
            jsonObject.put("value", field.value)
            jsonArray.put(jsonObject)
        }
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CUSTOM_FIELDS] = jsonArray.toString()
        }
    }

    suspend fun addAvailableTag(tag: String) {
        if (tag.isBlank()) return
        context.dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.AVAILABLE_TAGS] ?: emptySet()
            preferences[PreferencesKeys.AVAILABLE_TAGS] = current + tag
        }
    }

    suspend fun removeAvailableTag(tag: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.AVAILABLE_TAGS] ?: emptySet()
            preferences[PreferencesKeys.AVAILABLE_TAGS] = current - tag
        }
    }

    suspend fun clearAvailableTags() {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AVAILABLE_TAGS] = emptySet()
        }
    }
    
    suspend fun updateAvailableTags(newTags: Set<String>) {
        context.dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.AVAILABLE_TAGS] ?: emptySet()
            preferences[PreferencesKeys.AVAILABLE_TAGS] = current + newTags
        }
    }




    suspend fun updateSaveOriginalPhoto(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.SAVE_ORIGINAL_PHOTO] = enabled }
    }

    suspend fun updateFileNameFormat(format: FileNameFormat) {
        context.dataStore.edit { it[PreferencesKeys.FILE_NAME_FORMAT] = format.name }
    }

    suspend fun updateCloudPath(path: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CLOUD_PATH] = path
        }
    }

    suspend fun updateUploadOnlyWifi(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.UPLOAD_ONLY_WIFI] = enabled
        }
    }

    suspend fun updateUploadLowBattery(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.UPLOAD_LOW_BATTERY] = enabled
        }
    }

    suspend fun updateProjectEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.IS_PROJECT_ENABLED] = enabled }
    }
    
    suspend fun updateInspectorEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.IS_INSPECTOR_ENABLED] = enabled }
    }
    
    suspend fun updateNoteEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.IS_NOTE_ENABLED] = enabled }
    }
    
    suspend fun updateTagsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.IS_TAGS_ENABLED] = enabled }
    }
    
    suspend fun updateFloatingWidgetEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.IS_FLOATING_WIDGET_ENABLED] = enabled }
    }

    suspend fun updateServiceEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.IS_SERVICE_ENABLED] = enabled }
    }

    suspend fun updateMonitorAllFolders(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.MONITOR_ALL_FOLDERS] = enabled }
    }

    suspend fun updateMonitoredFolders(folders: Set<String>) {
        context.dataStore.edit { it[PreferencesKeys.MONITORED_FOLDERS] = folders }
    }
    
}
