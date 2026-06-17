package com.example.camera

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CameraDatabase
import com.example.data.CameraMedia
import com.example.data.CameraRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CameraViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "CameraViewModel"

    private val db = CameraDatabase.getDatabase(application)
    private val repository = CameraRepository(db.cameraMediaDao())

    // Engine Instance
    val cameraEngine = CameraEngine(application, viewModelScope, repository)

    // UI state flows
    private val _uiState = MutableStateFlow(CameraState())
    val uiState: StateFlow<CameraState> = _uiState.asStateFlow()

    // Database flow streams
    val allMedia: StateFlow<List<CameraMedia>> = repository.allMedia
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoritesList: StateFlow<List<CameraMedia>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var recordingJob: Job? = null
    private var timerJob: Job? = null

    init {
        Log.d(TAG, "CameraViewModel initialized.")
        // Sync with suggested settings for initial scene
        applySceneSuggestedSettings()
    }

    private fun applySceneSuggestedSettings() {
        val currentScene = cameraEngine.currentScene
        _uiState.update {
            it.copy(
                iso = currentScene.suggestedIso,
                shutterSpeed = currentScene.suggestedShutter,
                whiteBalance = currentScene.suggestedWb,
                activeDetectedScene = currentScene.classification
            )
        }
    }

    fun changeSceneIndex(idx: Int) {
        cameraEngine.activeSceneIdx = idx
        applySceneSuggestedSettings()
    }

    fun setMode(mode: CameraMode) {
        _uiState.update { it.copy(activeMode = mode) }
    }

    fun setLensPreset(lensPreset: LensPreset) {
        _uiState.update {
            it.copy(
                selectedLensPreset = lensPreset,
                zoomFactor = 1.0f // reset adjustment slider
            )
        }
    }

    fun setZoomFactor(factor: Float) {
        _uiState.update { it.copy(zoomFactor = factor) }
    }

    fun setIso(isoValue: Int) {
        _uiState.update { it.copy(iso = isoValue, isProManualIso = true) }
    }

    fun disableManualIso() {
        _uiState.update { it.copy(isProManualIso = false, iso = cameraEngine.currentScene.suggestedIso) }
    }

    fun setShutterSpeed(speed: String) {
        _uiState.update { it.copy(shutterSpeed = speed, isProManualShutter = true) }
    }

    fun disableManualShutter() {
        _uiState.update { it.copy(isProManualShutter = false, shutterSpeed = cameraEngine.currentScene.suggestedShutter) }
    }

    fun setWhiteBalance(wbKelvin: Int) {
        _uiState.update { it.copy(whiteBalance = wbKelvin, isProManualWb = true) }
    }

    fun disableManualWb() {
        _uiState.update { it.copy(isProManualWb = false, whiteBalance = cameraEngine.currentScene.suggestedWb) }
    }

    fun setExposureValue(ev: Float) {
        _uiState.update { it.copy(exposureCompensation = ev) }
    }

    fun setFocusDistance(fd: Float) {
        _uiState.update { it.copy(focusDistance = fd, isProManualFocus = true) }
    }

    fun disableManualFocus() {
        _uiState.update { it.copy(isProManualFocus = false, focusDistance = 1.0f) }
    }

    fun setPortraitAperture(ap: Float) {
        val mappedStrength = (2.8f - ap) / 1.6f + 0.5f // Aperture visual mappings
        _uiState.update {
            it.copy(
                portraitAperture = ap,
                blurStrength = mappedStrength.coerceIn(0.1f, 1.0f)
            )
        }
    }

    fun setBokehStyle(style: BokehStyle) {
        _uiState.update { it.copy(activeBokehStyle = style) }
    }

    fun setBlurStrength(strength: Float) {
        _uiState.update { it.copy(blurStrength = strength) }
    }

    fun toggleGrid() {
        _uiState.update { it.copy(isGridEnabled = !it.isGridEnabled) }
    }

    fun toggleLevel() {
        _uiState.update { it.copy(isLevelEnabled = !it.isLevelEnabled) }
    }

    fun setFileFormat(format: FileFormat) {
        _uiState.update { it.copy(fileFormat = format) }
    }

    fun setHdrEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isHdrEnabled = enabled) }
    }

    fun setVideoResolution(res: VideoResolution) {
        _uiState.update { it.copy(videoResolution = res) }
    }

    fun setVideoFps(fps: Int) {
        _uiState.update { it.copy(videoFps = fps) }
    }

    fun toggleEis() {
        _uiState.update { it.copy(isEisStabilizationEnabled = !it.isEisStabilizationEnabled) }
    }

    fun toggleHighBitrate() {
        _uiState.update { it.copy(isHighBitrateEnabled = !it.isHighBitrateEnabled) }
    }

    fun setTimer(seconds: Int) {
        _uiState.update { it.copy(timerSeconds = seconds) }
    }

    fun handleCaptureAction(onSuccess: (CameraMedia) -> Unit) {
        viewModelScope.launch {
            if (_uiState.value.isProcessingCapture) return@launch

            val delayValue = _uiState.value.timerSeconds
            if (delayValue > 0) {
                // Execute self-timer countdown state
                var currentTimer = delayValue
                while (currentTimer > 0) {
                    _uiState.update { 
                        it.copy(
                            isProcessingCapture = true,
                            captureProcessingStage = "Self-Timer countdown: $currentTimer"
                        ) 
                    }
                    delay(1000)
                    currentTimer--
                }
            }

            _uiState.update {
                it.copy(
                    isProcessingCapture = true,
                    captureProcessingStage = "Shutter triggered..."
                )
            }

            val savedMedia = cameraEngine.executeCapture(_uiState.value) { stage ->
                _uiState.update { it.copy(captureProcessingStage = stage) }
            }

            _uiState.update {
                it.copy(
                    isProcessingCapture = false,
                    captureProcessingStage = ""
                )
            }

            if (savedMedia != null) {
                onSuccess(savedMedia)
            }
        }
    }

    fun toggleRecordAction() {
        if (_uiState.value.isRecording) {
            stopVideoRecording()
        } else {
            startVideoRecording()
        }
    }

    private fun startVideoRecording() {
        _uiState.update {
            it.copy(
                isRecording = true,
                recordingDurationSecs = 0
            )
        }

        recordingJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update { it.copy(recordingDurationSecs = it.recordingDurationSecs + 1) }
            }
        }
    }

    private fun stopVideoRecording() {
        recordingJob?.cancel()
        recordingJob = null

        val duration = _uiState.value.recordingDurationSecs
        _uiState.update { it.copy(isRecording = false) }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessingCapture = true,
                    captureProcessingStage = "Processing multi-frame video enhancements..."
                )
            }
            delay(1200) // simulated final stabilization processing
            cameraEngine.executeVideoSave(_uiState.value, duration)
            _uiState.update {
                it.copy(
                    isProcessingCapture = false,
                    captureProcessingStage = ""
                )
            }
        }
    }

    fun toggleFavorite(media: CameraMedia) {
        viewModelScope.launch {
            repository.updateFavorite(media.id, !media.isFavorite)
        }
    }

    fun deleteMedia(media: CameraMedia) {
        viewModelScope.launch {
            repository.deleteMedia(media)
        }
    }
}
