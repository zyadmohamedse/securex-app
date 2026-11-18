package com.securex.core.data.health

import android.content.Context
import android.database.sqlite.SQLiteException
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class HealthSecondCycleStorageTest {
    private fun database() = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext<Context>(),
        HealthDatabase::class.java
    ).build()

    private fun snapshot(time: Long, fail: Boolean): HealthSnapshot {
        val id = HealthCheckId.SECURE_LOCK
        return HealthSnapshot(
            time,
            "health-coverage-3",
            listOf(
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
            if (fail) {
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

    @Test fun sameTimestampAndPolicyStillPublishChangedChildrenAndDeletion() = runBlocking {
        val database = database()
        val repository = RoomHealthRepository(database)
        val observed = Channel<HealthSnapshot?>(Channel.UNLIMITED)
        val job = launch(Dispatchers.Default) { repository.snapshot.collect { observed.send(it) } }
        suspend fun awaitSnapshot(expected: HealthSnapshot?) = withTimeout(10_000) {
            while (observed.receive() !=
                expected
            ) { /* Wait for this transaction's observation. */ }
        }
        try {
            awaitSnapshot(null)
            val before = snapshot(100, true)
            repository.replace(before)
            awaitSnapshot(before)
            val after = snapshot(100, false)
            repository.replace(after)
            awaitSnapshot(after)
            repository.clear()
            awaitSnapshot(null)
        } finally {
            job.cancel()
            job.join()
            observed.close()
            database.close()
        }
    }

    @Test fun failedHealthClearRollsBackEventsFindingsChecksAndRevisionTogether() = runBlocking {
        val database = database()
        try {
            val repository = RoomHealthRepository(database)
            repository.replace(snapshot(100, false))
            val saved = snapshot(200, true)
            repository.replace(saved)
            val events = repository.timeline.first()
            assertFalse(events.isEmpty())
            database.openHelper.writableDatabase.execSQL(
                "CREATE TRIGGER fail_clear BEFORE DELETE ON health_checks " +
                    "BEGIN SELECT RAISE(ABORT, 'test failure'); END"
            )
            try {
                repository.clear()
                fail("The clear must roll back")
            } catch (_: SQLiteException) {
                assertEquals(saved, repository.snapshot.first())
                assertEquals(events, repository.timeline.first())
            }
        } finally {
            database.close()
        }
    }

    @Test fun unknownStoredEnumFailsVisiblyWithoutResettingTheDatabase() = runBlocking {
        val database = database()
        try {
            val repository = RoomHealthRepository(database)
            repository.replace(snapshot(100, false))
            database.openHelper.writableDatabase.execSQL(
                "UPDATE health_checks SET availability = 'UNKNOWN_FUTURE_CODE'"
            )
            try {
                repository.snapshot.first()
                fail("An unknown code must not silently pass or reset data")
            } catch (_: IllegalArgumentException) {
                database.openHelper.readableDatabase.query(
                    "SELECT availability FROM health_checks"
                ).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("UNKNOWN_FUTURE_CODE", cursor.getString(0))
                }
            }
        } finally {
            database.close()
        }
    }

    @Test fun storedContradictionIsUnassessedAndRecordedCodesStayUntouched() = runBlocking {
        val database = database()
        try {
            val repository = RoomHealthRepository(database)
            repository.replace(snapshot(100, false))
            database.openHelper.writableDatabase.execSQL(
                "UPDATE health_checks SET observation = 'READ_ERROR'"
            )
            assertEquals(
                CheckOutcome.NOT_ASSESSED,
                repository.snapshot.first()!!.checks.single().outcome
            )
            database.openHelper.readableDatabase.query(
                "SELECT outcome FROM health_checks"
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("PASS", cursor.getString(0))
            }
        } finally {
            database.close()
        }
    }
}
