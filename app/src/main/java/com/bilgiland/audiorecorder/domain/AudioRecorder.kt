package com.bilgiland.audiorecorder.domain

import kotlinx.coroutines.flow.Flow

interface AudioRecorder {
    fun startRecording(): Flow<ByteArray>
    fun stopRecording()
}
