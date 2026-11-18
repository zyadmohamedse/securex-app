package com.securex.core.data.health

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.securex.core.model.Severity
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class HealthTimelineStorageTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private fun snapshot(time: Long, fail: Boolean): HealthSnapshot {
        val id = HealthCheckId.SECURE_LOCK
        return HealthSnapshot(
            checkedAtMillis = time,
            policyVersion = "health-coverage-3",
            checks = listOf(
                HealthCheck(
                    id = id,
                    availability = CapabilityAvailability.AVAILABLE,
                    outcome = if (fail) CheckOutcome.FAIL else CheckOutcome.PASS,
                    observation = if (fail) {
                        HealthObservation.DISABLED
                    } else {
                        HealthObservation.ENABLED
                    }
                )
            ),
            issues = if (fail) {
                listOf(
                    SecurityIssue(
                        id = id.name,
                        domain = id.domain,
                        severity = Severity.HIGH,
                        evidence = emptyList(),
                        status = IssueStatus.OPEN,
                        checkId = id,
                        observedAtMillis = time
                    )
                )
            } else {
                emptyList()
            }
        )
    }

    @Test fun migrationOpensActualV1SchemaAndPreservesSnapshotAndFindings() = runBlocking {
        val name = "health-migration-test.db"
        context.deleteDatabase(name)
        val schemaFile = java.io.File(
            System.getProperty("securex.health.schemaDirectory"),
            "com.securex.core.data.health.HealthDatabase/1.json"
        )
        val schema = JSONObject(schemaFile.readText()).getJSONObject("database")
        val file = context.getDatabasePath(name)
        file.parentFile!!.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(file, null).use { old ->
            val entities = schema.getJSONArray("entities")
            for (i in 0 until entities.length()) {
                val entity = entities.getJSONObject(i)
                old.execSQL(
                    entity.getString(
                        "createSql"
                    ).replace("\${TABLE_NAME}", entity.getString("tableName"))
                )
            }
            old.execSQL(
                "CREATE TABLE IF NOT EXISTS room_master_table " +
                    "(id INTEGER PRIMARY KEY,identity_hash TEXT)"
            )
            old.execSQL(
                "INSERT INTO room_master_table VALUES(42, ?)",
                arrayOf(schema.getString("identityHash"))
            )
            old.execSQL("INSERT INTO health_snapshot VALUES (1, 1234, 'health-coverage-1')")
            old.execSQL(
                "INSERT INTO health_checks VALUES " +
                    "('SECURE_LOCK', 'AVAILABLE', 'FAIL', 'DISABLED', NULL)"
            )
            old.execSQL(
                "INSERT INTO health_issues VALUES " +
                    "('SECURE_LOCK', 'SECURE_LOCK', 'HIGH', 'OPEN', 1234, 'SECURITY_SETTINGS')"
            )
            old.version = 1
        }
        val database = Room.databaseBuilder(context, HealthDatabase::class.java, name)
            .addMigrations(HealthDatabase.MIGRATION_1_2).build()
        try {
            val repository = RoomHealthRepository(database)
            val migrated = repository.snapshot.first()!!
            assertEquals(1234L, migrated.checkedAtMillis)
            assertEquals("health-coverage-1", migrated.policyVersion)
            assertEquals(CheckOutcome.FAIL, migrated.checks.single().outcome)
            assertEquals(HealthCheckId.SECURE_LOCK, migrated.issues.single().checkId)
            assertTrue(repository.timeline.first().isEmpty())
        } finally {
            database.close()
            context.deleteDatabase(name)
        }
    }

    @Test fun eventFailureRollsBackSnapshotAndItsChildren() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, HealthDatabase::class.java).build()
        try {
            val repository = RoomHealthRepository(database)
            val original = snapshot(100, false)
            repository.replace(original)
            database.openHelper.writableDatabase.execSQL(
                "CREATE TRIGGER fail_event BEFORE INSERT ON health_events " +
                    "BEGIN SELECT RAISE(ABORT, 'test failure'); END"
            )
            try {
                repository.replace(snapshot(200, true))
                fail("Event failure must abort the whole refresh")
            } catch (_: android.database.sqlite.SQLiteException) {
                assertEquals(original, repository.snapshot.first())
                assertTrue(repository.timeline.first().isEmpty())
            }
        } finally {
            database.close()
        }
    }

    @Test fun retainsLatest100AndHealthDeletionClearsAllHealthTables() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, HealthDatabase::class.java).build()
        try {
            val repository = RoomHealthRepository(database)
            repository.replace(snapshot(0, false))
            for (i in 1..105) repository.replace(snapshot(i.toLong(), i % 2 == 1))
            val events = repository.timeline.first()
            assertEquals(100, events.size)
            assertEquals(105L, events.first().assessedAtMillis)
            assertEquals(6L, events.last().assessedAtMillis)
            repository.replace(snapshot(106, true))
            assertEquals(events, repository.timeline.first())
            repository.clear()
            assertTrue(repository.timeline.first().isEmpty())
            assertNull(repository.snapshot.first())
        } finally {
            database.close()
        }
    }
}
