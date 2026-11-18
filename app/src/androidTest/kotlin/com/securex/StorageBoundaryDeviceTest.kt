package com.securex

import android.database.sqlite.SQLiteDatabase
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.securex.core.data.health.HealthDatabase
import com.securex.core.data.health.RoomHealthRepository
import com.securex.core.data.history.RoomUrlHistoryRepository
import com.securex.core.data.history.UrlHistoryDatabase
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.RiskVerdict
import com.securex.core.model.Severity
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.Verdict
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Real phone SQLite/DataStore, isolated UUID-named files; never opens the owner's databases. */
@RunWith(AndroidJUnit4::class)
class StorageBoundaryDeviceTest {
    @Test
    fun consentRetentionRedactionAndHealthDeletionRemainIndependent() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val suffix = UUID.randomUUID().toString()
        val historyName = "phase9-history-$suffix.db"
        val healthName = "phase9-health-$suffix.db"
        val preferencesFile = File(context.cacheDir, "phase9-$suffix.preferences_pb")
        val job = SupervisorJob()
        val historyDb = Room.databaseBuilder(
            context,
            UrlHistoryDatabase::class.java,
            historyName
        ).build()
        val healthDb = Room.databaseBuilder(context, HealthDatabase::class.java, healthName).build()
        val preferences = PreferenceDataStoreFactory.create(
            scope = CoroutineScope(job + Dispatchers.IO),
            produceFile = { preferencesFile }
        )
        try {
            val history = RoomUrlHistoryRepository(historyDb, preferences)
            val health = RoomHealthRepository(healthDb)
            val result = UrlAnalysisResult(
                analyzedUrl = "https://example.com/synthetic?token=synthetic#fixture",
                verdict = RiskVerdict(
                    verdict = Verdict.UNCERTAIN,
                    severity = Severity.LOW,
                    confidence = Confidence.LOW,
                    evidence = emptyList(),
                    recommendedActions = emptyList(),
                    engine = EngineInfo(EngineKind.UNAVAILABLE, "device-fixture"),
                    policyVersion = "fixture"
                )
            )
            assertFalse(history.enabled.first())
            history.record(result)
            assertTrue(history.entries.first().isEmpty())
            history.setEnabled(true)
            repeat(105) { history.record(result) }
            val rows = history.entries.first()
            assertEquals(100, rows.size)
            assertTrue(rows.all { it.host == "example.com" })
            health.clear()
            assertNull(health.snapshot.first())
            assertTrue(health.timeline.first().isEmpty())
            assertTrue(history.enabled.first())
            assertEquals(rows, history.entries.first())
            history.setEnabled(false)
            history.record(result)
            assertEquals(rows, history.entries.first())
            history.clear()
            assertTrue(history.entries.first().isEmpty())
            assertFalse(history.enabled.first())
        } finally {
            job.cancelAndJoin()
            historyDb.close()
            healthDb.close()
            context.deleteDatabase(historyName)
            context.deleteDatabase(healthName)
            preferencesFile.delete()
        }
    }

    @Test
    fun actualVersionOneSchemaMigratesWithoutInventingPastTimeline() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val name = "phase9-migration-${UUID.randomUUID()}.db"
        val schema = JSONObject(
            instrumentation.context.assets.open("health-v1.json")
                .bufferedReader().use { it.readText() }
        ).getJSONObject("database")
        val file = context.getDatabasePath(name)
        check(file.parentFile!!.mkdirs() || file.parentFile!!.isDirectory)
        SQLiteDatabase.openOrCreateDatabase(file, null).use { old ->
            val entities = schema.getJSONArray("entities")
            for (index in 0 until entities.length()) {
                val entity = entities.getJSONObject(index)
                old.execSQL(
                    entity.getString("createSql")
                        .replace("\${TABLE_NAME}", entity.getString("tableName"))
                )
            }
            old.execSQL(
                "CREATE TABLE room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)"
            )
            old.execSQL(
                "INSERT INTO room_master_table VALUES (42, ?)",
                arrayOf(schema.getString("identityHash"))
            )
            old.execSQL("INSERT INTO health_snapshot VALUES (1, 1234, 'health-coverage-1')")
            old.version = 1
        }
        val database = Room.databaseBuilder(context, HealthDatabase::class.java, name)
            .addMigrations(HealthDatabase.MIGRATION_1_2).build()
        try {
            val repository = RoomHealthRepository(database)
            assertEquals(1234L, repository.snapshot.first()!!.checkedAtMillis)
            assertEquals("health-coverage-1", repository.snapshot.first()!!.policyVersion)
            assertTrue(repository.timeline.first().isEmpty())
            repository.clear()
            assertNull(repository.snapshot.first())
        } finally {
            database.close()
            context.deleteDatabase(name)
        }
    }
}
