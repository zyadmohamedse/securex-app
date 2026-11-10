package com.securex.core.ml.di

import com.securex.core.domain.detector.SmsThreatDetector
import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.ml.UnavailableSmsThreatDetector
import com.securex.core.ml.UnavailableUrlThreatDetector
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * THE SWAP POINT. Tells Hilt which class to hand out whenever someone asks for a detector.
 *
 * When a real model is ready, add e.g. `LiteRtUrlThreatDetector` in this module and change
 * the parameter type below. No screen, ViewModel or use case changes.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DetectorModule {

    @Binds
    abstract fun bindUrlThreatDetector(impl: UnavailableUrlThreatDetector): UrlThreatDetector

    @Binds
    abstract fun bindSmsThreatDetector(impl: UnavailableSmsThreatDetector): SmsThreatDetector
}
