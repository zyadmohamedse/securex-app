package com.securex.core.data.health

import android.content.Context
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
class HealthStorageTest {
    @Test fun replaceAndClearAreRoundTrippedThroughRoom() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            HealthDatabase::class.java
        ).build()
        try {
            val repository = RoomHealthRepository(database)
            assertNull(repository.snapshot.first())
            val check = HealthCheck(
                HealthCheckId.SECURE_LOCK,
                CapabilityAvailability.AVAILABLE,
                CheckOutcome.PASS,
                observation = HealthObservation.ENABLED
            )
            val issue = SecurityIssue(
                id = HealthCheckId.SECURE_LOCK.name,
                domain = HealthCheckId.SECURE_LOCK.domain,
                severity = Severity.HIGH,
                evidence = emptyList(),
                status = IssueStatus.OPEN,
                checkId = HealthCheckId.SECURE_LOCK,
                observedAtMillis = 1234
            )
            val snapshot = HealthSnapshot(1234, "test", listOf(check), listOf(issue))
            repository.replace(snapshot)
            assertEquals(snapshot, repository.snapshot.first())
            try {
                repository.replace(snapshot.copy(checks = listOf(check, check)))
                fail("Duplicate check IDs must be rejected")
            } catch (
                _: IllegalArgumentException
            ) {
                assertEquals(snapshot, repository.snapshot.first())
            }
            repository.replace(
                snapshot.copy(checkedAtMillis = 5678, checks = emptyList(), issues = emptyList())
            )
            assertTrue(repository.snapshot.first()!!.checks.isEmpty())
            repository.clear()
            assertNull(repository.snapshot.first())
        } finally {
            database.close()
        }
    }

    @Test fun patchAgeRejectsMalformedAndFutureDates() {
        val now = java.time.Instant.parse("2026-10-08T00:00:00Z").toEpochMilli()
        assertEquals(7L, patchAgeDays("2026-10-01", now))
        assertNull(patchAgeDays("2026-10-09", now))
        assertNull(patchAgeDays("2026-02-30", now))
        assertNull(patchAgeDays("", now))
    }
}
