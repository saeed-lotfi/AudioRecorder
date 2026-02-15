package com.bilgiland.audiorecorder.ui

sealed interface PronunciationIntent {
    object StartRecording : PronunciationIntent
    object StopRecording : PronunciationIntent
    object DismissErrorDialog : PronunciationIntent
}

sealed interface PronunciationSideEffect {
    data class ShowToast(val message: String) : PronunciationSideEffect
}
