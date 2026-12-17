package com.universalwatermark.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Tracks active watermarking work so OTA / Google Play update restarts can be deferred
 * until monitoring or batch processing completes.
 */
object WorkActivityTracker {
    private val _isMonitorRunning = MutableStateFlow(false)
    val isMonitorRunning: StateFlow<Boolean> = _isMonitorRunning.asStateFlow()

    private val _isBatchRunning = MutableStateFlow(false)
    val isBatchRunning: StateFlow<Boolean> = _isBatchRunning.asStateFlow()

    fun setMonitorRunning(running: Boolean) {
        _isMonitorRunning.value = running
    }

    fun setBatchRunning(running: Boolean) {
        _isBatchRunning.value = running
    }

    fun isBusy(): Boolean = _isMonitorRunning.value || _isBatchRunning.value
}
