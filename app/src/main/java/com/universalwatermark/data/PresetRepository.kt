package com.universalwatermark.data

import com.universalwatermark.data.local.db.dao.WatermarkTemplateDao
import com.universalwatermark.data.local.db.entity.WatermarkTemplateEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PresetRepository @Inject constructor(
    private val templateDao: WatermarkTemplateDao,
    private val settingsRepository: SettingsRepository
) {
    val allPresets: Flow<List<WatermarkTemplateEntity>> = templateDao.getAllTemplates()
    val activePreset: Flow<WatermarkTemplateEntity?> = templateDao.getActiveTemplate()

    suspend fun saveCurrentAsPreset(name: String, existingId: Long = 0L): Long {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Preset name must not be blank" }
        val current = settingsRepository.cameraSettingsFlow.first()
        val payload = SettingsPresetMapper.fromSettings(current)
        templateDao.deactivateAllTemplates()
        val entity = SettingsPresetMapper.toEntity(
            name = trimmed,
            payload = payload,
            isActive = true,
            existingId = existingId
        )
        return templateDao.insertTemplate(entity)
    }

    suspend fun applyPreset(entity: WatermarkTemplateEntity): Boolean {
        val payload = SettingsPresetMapper.fromJson(entity.styleJson) ?: return false
        settingsRepository.updateProjectName(payload.projectName)
        settingsRepository.updateInspectorName(payload.inspectorName)
        settingsRepository.updateTags(payload.tags)
        settingsRepository.updateCustomNote(payload.customNote)
        settingsRepository.updateTemplateId(payload.templateId)
        settingsRepository.updateFontFamily(payload.fontFamily)
        settingsRepository.updateTextColor(payload.textColor)
        settingsRepository.updateTextSize(payload.textSize)
        settingsRepository.updateTextStyle(payload.textStyle)
        settingsRepository.updateTextShadow(payload.textShadowEnabled)
        settingsRepository.updateTextBackground(payload.textBackgroundEnabled)
        settingsRepository.updateOverlayPosition(payload.overlayPosition)
        settingsRepository.updateCustomLogoPath(payload.customLogoPath)
        settingsRepository.updateMonitorAllFolders(payload.monitorAllFolders)
        settingsRepository.updateMonitoredFolders(payload.monitoredFolders)
        runCatching { ImageFormat.valueOf(payload.imageFormat) }
            .getOrNull()?.let { settingsRepository.updateImageFormat(it) }
        settingsRepository.updateCompressionQuality(payload.compressionQuality)
        runCatching { FileNameFormat.valueOf(payload.fileNameFormat) }
            .getOrNull()?.let { settingsRepository.updateFileNameFormat(it) }

        templateDao.deactivateAllTemplates()
        templateDao.setActiveTemplate(entity.id)
        return true
    }

    suspend fun deletePreset(id: Long) {
        templateDao.deleteTemplate(id)
    }
}
