package com.universalwatermark.ui.screen.verify

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.universalwatermark.engine.crypto.CryptoManager
import com.universalwatermark.engine.crypto.PhotoVerifier
import com.universalwatermark.engine.crypto.VerificationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class VerifyPhotoUiState(
    val selectedUri: Uri? = null,
    val isVerifying: Boolean = false,
    val result: VerificationResult? = null
)

@HiltViewModel
class VerifyPhotoViewModel @Inject constructor(
    private val app: Application,
    private val cryptoManager: CryptoManager
) : AndroidViewModel(app) {

    private val _uiState = MutableStateFlow(VerifyPhotoUiState())
    val uiState: StateFlow<VerifyPhotoUiState> = _uiState.asStateFlow()

    fun verifyPhoto(uri: Uri) {
        _uiState.value = VerifyPhotoUiState(selectedUri = uri, isVerifying = true, result = null)
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                PhotoVerifier.verifyUri(app, uri, cryptoManager)
            }
            _uiState.value = VerifyPhotoUiState(selectedUri = uri, isVerifying = false, result = result)
        }
    }
}
