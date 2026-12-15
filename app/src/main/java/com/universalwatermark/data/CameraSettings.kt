package com.universalwatermark.data

enum class ImageFormat {
    JPEG, PNG, WEBP
}



data class CameraSettings(
    val customTextOrder: List<WatermarkItemType> = listOf(
        WatermarkItemType.DATE_TIME,
        WatermarkItemType.GPS,
        WatermarkItemType.COMPASS,
        WatermarkItemType.ADDRESS,
        WatermarkItemType.ALTITUDE_SPEED,
        WatermarkItemType.PROJECT_NAME,
        WatermarkItemType.INSPECTOR_NAME,
        WatermarkItemType.NOTE,
        WatermarkItemType.TAGS
    ),

    val flipFrontPhoto: Boolean = true,
    val imageFormat: ImageFormat = ImageFormat.JPEG,
    val compressionQuality: Int = 90,
    val saveExif: Boolean = true,
    val customSavePath: String? = null,
    val targetWidth: Int = -1,
    val targetHeight: Int = -1,
    val videoQuality: String = "FHD 1080p",
    val aspectRatio: String = "4:3",
    val dateWatermarkEnabled: Boolean = true,
    val timeWatermarkEnabled: Boolean = true,
    val shutterSoundEnabled: Boolean = true,
    val gridLinesEnabled: Boolean = false,
    val gridType: Int = 0, // 0=3x3, 1=Golden Ratio (Phi Grid)
    val virtualLevelerEnabled: Boolean = false, // New Setting
    val volumeShutterEnabled: Boolean = true, // Volume Key Shutter
    val customNote: String = "",
    val dateFormat: String = "dd/MM/yyyy",
    val isThaiLanguage: Boolean = false,
    val textShadowEnabled: Boolean = false,
    val textBackgroundEnabled: Boolean = false,
    // Phase 14: Advanced Styling
    val textColor: Int = android.graphics.Color.WHITE,
    val textSize: Float = 36f,
    val textStyle: Int = 0, // 0=Normal, 1=Bold, 2=Monospace
    val batterySaverMode: Boolean = false,
    // Phase 15: Pro Typography
    val textAlpha: Int = 255, // 0-255
    val fontFamily: String = "sans", // sans, serif, monospace, cursive
    val overlayPosition: String = "BOTTOM_RIGHT", // Name of OverlayPosition enum
    // Advanced Tag Management
    val availableTags: Set<String> = emptySet(),
    val compassPosition: String = "BOTTOM_LEFT", // New Compass Position
    // Phase 16: Rich Data Overlays
    val compassEnabled: Boolean = false,
    val altitudeEnabled: Boolean = false,
    val speedEnabled: Boolean = false,
    // Phase 17: Professional Workflow
    val projectName: String = "",
    val inspectorName: String = "",
    val tags: String = "", // Comma-separated
    val isProjectEnabled: Boolean = true,
    val isInspectorEnabled: Boolean = true,
    val isNoteEnabled: Boolean = true,
    val isTagsEnabled: Boolean = true,

    val textStrokeEnabled: Boolean = false,
    val textStrokeWidth: Float = 3f,
    val textStrokeColor: Int = android.graphics.Color.BLACK,
    val googleFontName: String = "Roboto", // e.g. "Roboto", "Oswald"
    val templateId: Int = 0, // 0=Classic, 1=Modern, 2=Minimal
    val isDarkTheme: Boolean = false, // Dark/Light Theme Toggle
    // Advanced Camera Controls
    val manualModeEnabled: Boolean = false,
    val iso: Int = 100, // 100-3200
    val exposureTime: Long = 10000000, // 1/100s default (in nanoseconds)
    val whiteBalance: String = "AUTO", // AUTO, DAYLIGHT, CLOUDY, FLUORESCENT, INCANDESCENT
    val focusMode: String = "AUTO", // AUTO, MANUAL, MACRO, INFINITY
    // Image Enhancement Settings
    val autoEnhanceEnabled: Boolean = true,
    val portraitModeEnabled: Boolean = false,
    val objectDetectionEnabled: Boolean = false,
    val brightnessAdjustment: Float = 0f, // -100 to +100
    val contrastAdjustment: Float = 0f, // -100 to +100
    val saturationAdjustment: Float = 0f, // -100 to +100
    // Performance Settings
    val performanceMode: String = "BALANCED", // FAST, BALANCED, QUALITY
    val enableCache: Boolean = true,
    val maxCacheSize: Int = 10,
    val enableBatchProcessing: Boolean = false,
    val lowMemoryMode: Boolean = false, // compassTapeEnabled Removed
    val customLogoPath: String? = null, // Path to locally saved PNG
    // Data Visibility
    val isAddressEnabled: Boolean = true,
    val isCoordinatesEnabled: Boolean = true,
    val customFields: List<CustomField> = emptyList(), // New Custom Fields
    val saveOriginalPhoto: Boolean = false,
    val deleteOriginalPhoto: Boolean = false,
    val fileNameFormat: FileNameFormat = FileNameFormat.TIMESTAMP_PROJECT,
    val cloudPath: String = "", // Base folder path for Google Drive
    val uploadOnlyWifi: Boolean = false,
    val uploadLowBattery: Boolean = false,
    val gpsFormat: Int = 0,
    val addressResolution: LocationFormat = LocationFormat.FULL_ADDRESS,
    val isFloatingWidgetEnabled: Boolean = false,
    val isServiceEnabled: Boolean = false,
    val monitorAllFolders: Boolean = false,
    val monitoredFolders: Set<String> = setOf("DCIM/Camera")
)

data class CustomField(
    val id: String = java.util.UUID.randomUUID().toString(),
    val label: String,
    val value: String
)

