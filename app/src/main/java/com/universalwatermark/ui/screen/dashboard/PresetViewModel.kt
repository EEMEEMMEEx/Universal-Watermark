package com.universalwatermark.ui.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.universalwatermark.data.PresetRepository
import com.universalwatermark.data.local.db.entity.WatermarkTemplateEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PresetViewModel @Inject constructor(
    private val presetRepository: PresetRepository
) : ViewModel() {

    val presets: StateFlow<List<WatermarkTemplateEntity>> = presetRepository.allPresets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePreset: StateFlow<WatermarkTemplateEntity?> = presetRepository.activePreset
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun saveCurrentAsPreset(name: String, existingId: Long = 0L) {
        if (name.isBlank()) return
        viewModelScope.launch {
            presetRepository.saveCurrentAsPreset(name, existingId)
        }
    }

    fun applyPreset(entity: WatermarkTemplateEntity) {
        viewModelScope.launch {
            presetRepository.applyPreset(entity)
        }
    }

    fun deletePreset(id: Long) {
        viewModelScope.launch {
            presetRepository.deletePreset(id)
        }
    }
}
