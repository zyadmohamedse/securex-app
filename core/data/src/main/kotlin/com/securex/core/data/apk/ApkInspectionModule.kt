package com.securex.core.data.apk

import com.securex.core.domain.apk.ApkInspector
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ApkInspectionModule {
    @Binds
    abstract fun bindInspector(implementation: AndroidApkInspector): ApkInspector
}
