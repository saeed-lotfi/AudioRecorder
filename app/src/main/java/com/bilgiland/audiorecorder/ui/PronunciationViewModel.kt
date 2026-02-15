package com.bilgiland.audiorecorder.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bilgiland.audiorecorder.domain.AudioRecorder
import com.bilgiland.audiorecorder.domain.PronunciationScorer
import com.bilgiland.audiorecorder.domain.PronunciationState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PronunciationViewModel @Inject constructor(
    private val audioRecorder: AudioRecorder,
    private val pronunciationScorer: PronunciationScorer
) : ViewModel() {

    private val _uiState = MutableStateFlow<PronunciationState>(PronunciationState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _sideEffects = Channel<PronunciationSideEffect>()
    val sideEffects = _sideEffects.receiveAsFlow()

    private val audioBuffer = mutableListOf<ByteArray>()

    fun process(intent: PronunciationIntent) {
        when (intent) {
            is PronunciationIntent.StartRecording -> startRecording()
            is PronunciationIntent.StopRecording -> stopRecording()
            is PronunciationIntent.DismissErrorDialog -> dismissError()
        }
    }

    private fun startRecording() {
        audioBuffer.clear()
        _uiState.value = PronunciationState.Recording
        viewModelScope.launch {
            audioRecorder.startRecording()
                .catch { e ->
                    val errorMessage = e.message ?: "Unknown error"
                    _uiState.value = PronunciationState.Error(errorMessage)
                    _sideEffects.send(PronunciationSideEffect.ShowToast(errorMessage))
                }
                .collect { data ->
                    audioBuffer.add(data)
                }
        }
    }

    private fun stopRecording() {
        audioRecorder.stopRecording()
        processResult()
    }

    private fun dismissError() {
        _uiState.value = PronunciationState.Idle
    }

    private fun processResult() {
        if (audioBuffer.isEmpty()) {
            _uiState.value = PronunciationState.Idle
            return
        }

        _uiState.value = PronunciationState.Processing
        viewModelScope.launch {
            try {
                val score = pronunciationScorer.score(audioBuffer)
                _uiState.value = PronunciationState.Result(score)
                if (score > 80) {
                    _sideEffects.send(PronunciationSideEffect.ShowToast("Excellent work!"))
                }
            } catch (e: Exception) {
                val errorMessage = e.message ?: "Scoring failed"
                _uiState.value = PronunciationState.Error(errorMessage)
                _sideEffects.send(PronunciationSideEffect.ShowToast(errorMessage))
            } finally {
                audioBuffer.clear()
            }
        }
    }
}
