package com.bilgiland.audiorecorder.di

import com.bilgiland.audiorecorder.data.AndroidAudioRecorder
import com.bilgiland.audiorecorder.data.FakeScorer
import com.bilgiland.audiorecorder.domain.AudioRecorder
import com.bilgiland.audiorecorder.domain.PronunciationScorer
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AudioModule {

    @Binds
    @Singleton
    abstract fun bindAudioRecorder(
        androidAudioRecorder: AndroidAudioRecorder
    ): AudioRecorder

    @Binds
    @Singleton
    abstract fun bindPronunciationScorer(
        fakeScorer: FakeScorer
    ): PronunciationScorer
}
