package com.bilgiland.audiorecorder.domain

interface PronunciationScorer {
    suspend fun score(audioData: List<ByteArray>): Int
}
