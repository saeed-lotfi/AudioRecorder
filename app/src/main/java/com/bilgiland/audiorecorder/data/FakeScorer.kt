package com.bilgiland.audiorecorder.data

import com.bilgiland.audiorecorder.domain.PronunciationScorer
import kotlinx.coroutines.delay
import javax.inject.Inject
import kotlin.random.Random

class FakeScorer @Inject constructor() : PronunciationScorer {
    override suspend fun score(audioData: List<ByteArray>): Int {
        delay(1000) // Simulate processing
        return Random.nextInt(0, 101)
    }
}
