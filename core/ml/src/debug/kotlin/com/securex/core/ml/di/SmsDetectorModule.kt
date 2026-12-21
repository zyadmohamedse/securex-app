package com.securex.core.ml.di

import com.securex.core.domain.detector.SmsAlertPolicy
import com.securex.core.domain.detector.SmsThreatDetector
import com.securex.core.ml.sms.Detector124
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SmsDetectorModule {
    @Binds abstract fun bindAlertPolicy(impl: Detector124): SmsAlertPolicy

    @Binds abstract fun bindSmsThreatDetector(impl: Detector124): SmsThreatDetector
}
