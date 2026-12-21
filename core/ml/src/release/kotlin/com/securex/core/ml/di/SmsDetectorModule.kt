package com.securex.core.ml.di

import com.securex.core.domain.detector.SmsThreatDetector
import com.securex.core.ml.UnavailableSmsThreatDetector
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SmsDetectorModule {
    @Binds abstract fun bindSmsThreatDetector(impl: UnavailableSmsThreatDetector): SmsThreatDetector
}
