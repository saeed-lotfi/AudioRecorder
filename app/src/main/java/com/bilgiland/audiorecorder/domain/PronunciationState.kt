package com.bilgiland.audiorecorder.domain

sealed class PronunciationState {
    object Idle : PronunciationState()
    object Recording : PronunciationState()
    object Processing : PronunciationState()
    data class Result(val score: Int) : PronunciationState()
    data class Error(val message: String) : PronunciationState()
}
