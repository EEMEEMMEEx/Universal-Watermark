package com.universalwatermark.data

import com.universalwatermark.data.local.db.entity.WatermarkTemplateEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Pure JSON snapshot of the user-facing profile subset of [CameraSettings] stored inside
 * [WatermarkTemplateEntity.styleJson] so presets require zero Room schema migrations.
 */
data class SettingsPresetPayload(
    val projectName: String = "",
    val inspectorName: String = "",
    val tags: String = "",
    val customNote: String = "",
    val templateId: Int = 0,
    val fontFamily: String = "sans",
    val textColor: Int = -1, // Color.WHITE
    val textSize: Float = 36f,
    val textStyle: Int = 0,
    val textShadowEnabled: Boolean = false,
    val textBackgroundEnabled: Boolean = false,
    val overlayPosition: String = "BOTTOM_RIGHT",
    val customLogoPath: String? = null,
    val monitorAllFolders: Boolean = false,
    val monitoredFolders: Set<String> = setOf("DCIM/Camera"),
    val imageFormat: String = "JPEG",
    val compressionQuality: Int = 90,
    val fileNameFormat: String = "TIMESTAMP_PROJECT"
)

object SettingsPresetMapper {

    fun fromSettings(settings: CameraSettings): SettingsPresetPayload = SettingsPresetPayload(
        projectName = settings.projectName,
        inspectorName = settings.inspectorName,
        tags = settings.tags,
        customNote = settings.customNote,
        templateId = settings.templateId,
        fontFamily = settings.fontFamily,
        textColor = settings.textColor,
        textSize = settings.textSize,
        textStyle = settings.textStyle,
        textShadowEnabled = settings.textShadowEnabled,
        textBackgroundEnabled = settings.textBackgroundEnabled,
        overlayPosition = settings.overlayPosition,
        customLogoPath = settings.customLogoPath,
        monitorAllFolders = settings.monitorAllFolders,
        monitoredFolders = settings.monitoredFolders,
        imageFormat = settings.imageFormat.name,
        compressionQuality = settings.compressionQuality,
        fileNameFormat = settings.fileNameFormat.name
    )

    fun toJson(payload: SettingsPresetPayload): String {
        val folders = JSONArray().apply {
            payload.monitoredFolders.sorted().forEach { put(it) }
        }
        return JSONObject().apply {
            put("projectName", payload.projectName)
            put("inspectorName", payload.inspectorName)
            put("tags", payload.tags)
            put("customNote", payload.customNote)
            put("templateId", payload.templateId)
            put("fontFamily", payload.fontFamily)
            put("textColor", payload.textColor)
            put("textSize", payload.textSize.toDouble())
            put("textStyle", payload.textStyle)
            put("textShadowEnabled", payload.textShadowEnabled)
            put("textBackgroundEnabled", payload.textBackgroundEnabled)
            put("overlayPosition", payload.overlayPosition)
            if (payload.customLogoPath != null) put("customLogoPath", payload.customLogoPath)
            put("monitorAllFolders", payload.monitorAllFolders)
            put("monitoredFolders", folders)
            put("imageFormat", payload.imageFormat)
            put("compressionQuality", payload.compressionQuality)
            put("fileNameFormat", payload.fileNameFormat)
        }.toString()
    }

    fun fromJson(json: String): SettingsPresetPayload? {
        return try {
            val obj = JSONObject(json)
            val foldersArr = obj.optJSONArray("monitoredFolders")
            val folders = buildSet {
                if (foldersArr != null) {
                    for (i in 0 until foldersArr.length()) {
                        val v = foldersArr.optString(i, "")
                        if (v.isNotBlank()) add(v)
                    }
                }
            }.ifEmpty { setOf("DCIM/Camera") }

            SettingsPresetPayload(
                projectName = obj.optString("projectName", ""),
                inspectorName = obj.optString("inspectorName", ""),
                tags = obj.optString("tags", ""),
                customNote = obj.optString("customNote", ""),
                templateId = obj.optInt("templateId", 0),
                fontFamily = obj.optString("fontFamily", "sans"),
                textColor = obj.optInt("textColor", -1),
                textSize = obj.optDouble("textSize", 36.0).toFloat(),
                textStyle = obj.optInt("textStyle", 0),
                textShadowEnabled = obj.optBoolean("textShadowEnabled", false),
                textBackgroundEnabled = obj.optBoolean("textBackgroundEnabled", false),
                overlayPosition = obj.optString("overlayPosition", "BOTTOM_RIGHT"),
                customLogoPath = if (obj.has("customLogoPath") && !obj.isNull("customLogoPath")) {
                    obj.optString("customLogoPath")
                } else {
                    null
                },
                monitorAllFolders = obj.optBoolean("monitorAllFolders", false),
                monitoredFolders = folders,
                imageFormat = obj.optString("imageFormat", "JPEG"),
                compressionQuality = obj.optInt("compressionQuality", 90),
                fileNameFormat = obj.optString("fileNameFormat", "TIMESTAMP_PROJECT")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun toEntity(
        name: String,
        payload: SettingsPresetPayload,
        isActive: Boolean = true,
        existingId: Long = 0L,
        nowMs: Long = System.currentTimeMillis()
    ): WatermarkTemplateEntity = WatermarkTemplateEntity(
        id = existingId,
        name = name.trim(),
        templateText = payload.projectName,
        isActive = isActive,
        styleJson = toJson(payload),
        positionJson = JSONObject().put("overlayPosition", payload.overlayPosition).toString(),
        createdAt = nowMs,
        updatedAt = nowMs
    )
}
