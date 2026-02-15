package com.bilgiland.audiorecorder.data

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.bilgiland.audiorecorder.domain.AudioRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidAudioRecorder @Inject constructor() : AudioRecorder {

    private var audioRecord: AudioRecord? = null
    private val isRecording = AtomicBoolean(false)

    private val sampleRate = 16000
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

    @SuppressLint("MissingPermission")
    override fun startRecording(): Flow<ByteArray> = callbackFlow {
        if (isRecording.get()) {
            close()
            return@callbackFlow
        }

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                error("AudioRecord could not be initialized")
            }

            audioRecord?.startRecording()
            isRecording.set(true)

            val buffer = ByteArray(bufferSize)
            while (isRecording.get()) {
                val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                if (read > 0) {
                    trySend(buffer.copyOf(read))
                }
            }
        } catch (e: SecurityException) {
            close(e)
        } catch (e: Exception) {
            close(e)
        } finally {
            stopAndRelease()
        }

        awaitClose {
            stopRecording()
        }
    }.flowOn(Dispatchers.IO)

    override fun stopRecording() {
        isRecording.set(false)
    }

    private fun stopAndRelease() {
        try {
            audioRecord?.apply {
                if (recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    stop()
                }
                release()
            }
        } catch (e: Exception) {
            // Log error
        } finally {
            audioRecord = null
        }
    }
}
