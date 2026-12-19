package com.securex.core.data.history

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.securex.core.data.health.HealthDatabase
import com.securex.core.data.health.RoomHealthRepository
import com.securex.core.domain.health.HealthCheckProvider
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.RecommendedAction
import com.securex.core.model.RiskVerdict
import com.securex.core.model.Severity
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.Verdict
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.GraduationHealthFixture
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class RoomUrlHistoryRepositoryTest {
    private lateinit var database: UrlHistoryDatabase
    private lateinit var repository: RoomUrlHistoryRepository
    private lateinit var scope: CoroutineScope
    private lateinit var preferencesFile: File

    @Before fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, UrlHistoryDatabase::class.java).build()
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        preferencesFile =
            File.createTempFile("url-history-test", ".preferences_pb", context.cacheDir)
        preferencesFile.delete()
        repository =
            RoomUrlHistoryRepository(
                database,
                PreferenceDataStoreFactory.create(scope = scope, produceFile = {
                    preferencesFile
                })
            )
    }

    @After fun cleanup() {
        scope.cancel()
        database.close()
        preferencesFile.delete()
    }

    @Test fun healthDeletionWaitsForRoomRefreshAndPreservesHistoryAndConsent() = runBlocking {
        val healthDb = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            HealthDatabase::class.java
        ).build()
        try {
            repository.setEnabled(true)
            repository.record(result())
            val entries = repository.entries.first()
            assertEquals(1, entries.size)
            val health = RoomHealthRepository(healthDb)
            val fixture = GraduationHealthFixture()
            health.replace(fixture.scan())
            val changed = fixture.scan(lock = false)
            val entered = CompletableDeferred<Unit>()
            val resume = CompletableDeferred<Unit>()
            val provider = object : HealthCheckProvider {
                override val checkIds = HealthCheckId.entries.toSet()

                override suspend fun assess(): List<HealthCheck> {
                    entered.complete(Unit)
                    resume.await()
                    return changed.checks
                }
            }
            val refresh = RunSecurityHealthRefresh(setOf(provider), health, FakeHealthClock(20))
            val save = async { refresh() }
            entered.await()
            val clear = async(start = CoroutineStart.UNDISPATCHED) { refresh.clearSavedResults() }
            assertFalse(clear.isCompleted)
            resume.complete(Unit)
            assertEquals(HealthCheckId.SECURE_LOCK, save.await().issues.single().checkId)
            clear.await()
            assertNull(health.snapshot.first())
            assertTrue(health.timeline.first().isEmpty())
            assertTrue(repository.enabled.first())
            assertEquals(entries, repository.entries.first())
        } finally {
            healthDb.close()
        }
    }

    private fun result(index: Int = 0) = UrlAnalysisResult(
        "https://user:password@example.com/private/$index?token=SECRET#private",
        RiskVerdict(
            Verdict.UNCERTAIN,
            Severity.LOW,
            Confidence.LOW,
            emptyList(),
            listOf(RecommendedAction.PROCEED_WITH_CARE),
            EngineInfo(EngineKind.LOCAL_RULES, "url-rules-1"),
            "1.0"
        )
    )

    @Test fun `opt in redaction retention disabling and deletion work in actual Room database`() =
        runBlocking {
            assertFalse(repository.enabled.first())
            repository.record(result())
            assertTrue(repository.entries.first().isEmpty())
            repository.setEnabled(true)
            repeat(105) { repository.record(result(it)) }
            val entries = repository.entries.first()
            assertEquals(100, entries.size)
            assertTrue(
                entries.all {
                    it.host == "example.com" && it.engineKind == EngineKind.LOCAL_RULES
                }
            )
            assertTrue(entries.zipWithNext().all { (a, b) -> a.id > b.id })
            repository.setEnabled(false)
            repository.record(result(999))
            assertEquals(entries, repository.entries.first())
            repository.clear()
            assertTrue(repository.entries.first().isEmpty())
            assertFalse(repository.enabled.first())
        }
}
