package com.universalwatermark.ui.screen.batch

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.universalwatermark.service.WorkActivityTracker
import com.universalwatermark.worker.WatermarkWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BatchWatermarkUiState(
    val selectedUris: List<Uri> = emptyList(),
    val forceReprocess: Boolean = true,
    val isRunning: Boolean = false,
    val totalCount: Int = 0,
    val completedCount: Int = 0,
    val failedCount: Int = 0,
    val isFinished: Boolean = false
)

@HiltViewModel
class BatchWatermarkViewModel @Inject constructor(
    private val app: Application
) : AndroidViewModel(app) {

    private val _uiState = MutableStateFlow(BatchWatermarkUiState())
    val uiState: StateFlow<BatchWatermarkUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    fun setSelectedUris(uris: List<Uri>) {
        _uiState.value = _uiState.value.copy(
            selectedUris = uris.distinct(),
            isFinished = false,
            completedCount = 0,
            failedCount = 0,
            totalCount = uris.distinct().size
        )
    }

    fun setForceReprocess(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(forceReprocess = enabled)
    }

    fun startBatchWatermark() {
        val uris = _uiState.value.selectedUris
        if (uris.isEmpty()) return

        val batchTag = "batch_${System.currentTimeMillis()}"
        val workManager = WorkManager.getInstance(app)
        val forceReprocess = _uiState.value.forceReprocess

        uris.forEachIndexed { index, uri ->
            val inputData = Data.Builder()
                .putString("IMAGE_URI", uri.toString())
                .putBoolean("FORCE_REPROCESS", forceReprocess)
                .putInt("BATCH_INDEX", index + 1)
                .build()

            val request = OneTimeWorkRequestBuilder<WatermarkWorker>()
                .setInputData(inputData)
                .addTag(batchTag)
                .build()

            workManager.enqueueUniqueWork(
                "${batchTag}_$index",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }

        WorkActivityTracker.setBatchRunning(true)
        _uiState.value = _uiState.value.copy(
            isRunning = true,
            isFinished = false,
            totalCount = uris.size,
            completedCount = 0,
            failedCount = 0
        )

        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            workManager.getWorkInfosByTagFlow(batchTag).collect { infos ->
                if (infos.isEmpty()) return@collect
                val succeeded = infos.count { it.state == WorkInfo.State.SUCCEEDED }
                val failed = infos.count { it.state == WorkInfo.State.FAILED || it.state == WorkInfo.State.CANCELLED }
                val finished = infos.size >= uris.size && infos.all { it.state.isFinished }

                WorkActivityTracker.setBatchRunning(!finished)
                _uiState.value = _uiState.value.copy(
                    completedCount = succeeded,
                    failedCount = failed,
                    isRunning = !finished,
                    isFinished = finished
                )
            }
        }
    }
}
