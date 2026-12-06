package com.securex.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.securex.core.data.health.AndroidAppInspector
import com.securex.core.data.health.AndroidApplicationHealthProvider
import com.securex.core.data.health.AndroidDeviceProtectionProvider
import com.securex.core.data.health.AndroidHealthClock
import com.securex.core.data.health.AndroidNetworkPostureProvider
import com.securex.core.data.health.HealthDatabase
import com.securex.core.data.health.RoomHealthRepository
import com.securex.core.data.history.RoomUrlHistoryRepository
import com.securex.core.data.history.UrlHistoryDatabase
import com.securex.core.data.preferences.AppCompatLanguageController
import com.securex.core.data.preferences.DataStoreUserPreferencesRepository
import com.securex.core.domain.health.AppInspector
import com.securex.core.domain.health.HealthCheckProvider
import com.securex.core.domain.health.HealthClock
import com.securex.core.domain.health.HealthRepository
import com.securex.core.domain.history.UrlHistoryRepository
import com.securex.core.domain.preferences.AppLanguageController
import com.securex.core.domain.preferences.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

/** Tells Hilt how to build the storage objects and which adapter fills each domain port. */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    abstract fun bindNetworkDiagnostics(
        impl: com.securex.core.data.network.AndroidNetworkDiagnostics
    ): com.securex.core.domain.network.NetworkDiagnostics

    @Binds
    abstract fun bindTrafficReadings(
        impl: com.securex.core.data.network.AndroidTrafficReadings
    ): com.securex.core.domain.network.TrafficReadings

    @Binds
    abstract fun bindUrlReputationLookup(
        impl: com.securex.core.data.network.LocalPilotUrlReputationLookup
    ): com.securex.core.domain.url.UrlReputationLookup

    @Binds
    abstract fun bindInternetFirewall(
        impl: com.securex.core.data.network.AndroidInternetFirewall
    ): com.securex.core.domain.network.InternetFirewall

    @Binds
    abstract fun bindRouterSecurityProbe(
        impl: com.securex.core.data.health.AndroidRouterSecurityProbe
    ): com.securex.core.domain.health.RouterSecurityProbe

    @Binds
    abstract fun bindSecureConnectionProbe(
        impl: com.securex.core.data.health.AndroidSecureConnectionProbe
    ): com.securex.core.domain.health.SecureConnectionProbe

    @Binds abstract fun bindAppLockRepository(
        impl: com.securex.core.data.applock.AndroidAppLockRepository
    ): com.securex.core.domain.applock.AppLockRepository

    @Binds abstract fun bindAppInspector(impl: AndroidAppInspector): AppInspector

    @Binds @IntoSet
    abstract fun bindApplicationHealth(impl: AndroidApplicationHealthProvider): HealthCheckProvider

    @Binds abstract fun bindHealthRepository(impl: RoomHealthRepository): HealthRepository

    @Binds abstract fun bindHealthClock(impl: AndroidHealthClock): HealthClock

    @Binds @IntoSet
    abstract fun bindDeviceProtection(impl: AndroidDeviceProtectionProvider): HealthCheckProvider

    @Binds @IntoSet
    abstract fun bindNetworkPosture(impl: AndroidNetworkPostureProvider): HealthCheckProvider

    @Binds
    abstract fun bindUrlHistoryRepository(impl: RoomUrlHistoryRepository): UrlHistoryRepository

    @Binds
    abstract fun bindUserPreferencesRepository(
        impl: DataStoreUserPreferencesRepository
    ): UserPreferencesRepository

    @Binds
    abstract fun bindAppLanguageController(impl: AppCompatLanguageController): AppLanguageController

    companion object {
        @Provides
        @Singleton
        fun provideHealthDatabase(@ApplicationContext context: Context): HealthDatabase =
            Room.databaseBuilder(context, HealthDatabase::class.java, "security_health.db")
                .addMigrations(HealthDatabase.MIGRATION_1_2).build()

        @Provides
        @Singleton
        fun provideUrlHistoryDatabase(@ApplicationContext context: Context): UrlHistoryDatabase =
            Room.databaseBuilder(context, UrlHistoryDatabase::class.java, "url_history.db").build()

        /** Exactly one DataStore per file is allowed, so it is a @Singleton. */
        @Provides
        @Singleton
        fun provideUserPreferencesDataStore(
            @ApplicationContext context: Context
        ): DataStore<Preferences> =
            // Keep corruption visible. Replacing this shared file would also erase history consent.
            PreferenceDataStoreFactory.create(
                produceFile = { context.preferencesDataStoreFile("user_preferences") }
            )
    }
}
