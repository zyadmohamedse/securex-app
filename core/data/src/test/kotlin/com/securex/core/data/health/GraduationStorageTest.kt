package com.securex.core.data.health

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.securex.core.domain.health.CalculateSecurityHealth
import com.securex.core.domain.health.ProjectHealthActions
import com.securex.core.domain.health.RunSecurityHealthRefresh
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthCheckId
import com.securex.core.testing.FakeHealthClock
import com.securex.core.testing.FakeHealthProvider
import com.securex.core.testing.GraduationHealthFixture
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class GraduationStorageTest {
    @Test fun oldGrantIsPreservedWithoutInventingAResolutionOrRetroactivePass() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            HealthDatabase::class.java
        ).build()
        try {
            val db = database.openHelper.writableDatabase
            db.execSQL("INSERT INTO health_snapshot VALUES (1, 100, 'health-coverage-4')")
            db.execSQL(
                "INSERT INTO health_checks VALUES " +
                    "('APP_PERMISSION_GRANTS', 'LIMITED', 'WARNING', 'OBSERVED_COUNT', 1)"
            )
            db.execSQL(
                "INSERT INTO health_issues VALUES " +
                    "('APP_PERMISSION_GRANTS', 'APP_PERMISSION_GRANTS', 'LOW', 'OPEN', 100, 'SYSTEM_SETTINGS')"
            )
            val repository = RoomHealthRepository(database)
            val old = requireNotNull(repository.snapshot.first())
            val summary = requireNotNull(CalculateSecurityHealth()(old))
            assertEquals(13, summary.unassessed)
            assertEquals(0, summary.passed)
            assertEquals(1, summary.review)
            val before = ProjectHealthActions()(old)
            assertEquals(old, repository.snapshot.first())
            assertEquals("health-coverage-4", old.policyVersion)
            assertTrue(repository.timeline.first().isEmpty())

            val readings = GraduationHealthFixture().scan().checks
            val provider = FakeHealthProvider(HealthCheckId.entries.toSet(), readings)
            RunSecurityHealthRefresh(setOf(provider), repository, FakeHealthClock(200))()
            val fresh = requireNotNull(repository.snapshot.first())
            assertEquals(RunSecurityHealthRefresh.POLICY_VERSION, fresh.policyVersion)
            assertEquals(200L, fresh.checkedAtMillis)
            assertEquals(old.issues, fresh.issues)
            val grants = fresh.checks.single { it.id == HealthCheckId.APP_PERMISSION_GRANTS }
            assertEquals(0L, grants.number)
            assertEquals(CheckOutcome.NOT_ASSESSED, grants.outcome)
            assertTrue(repository.timeline.first().isEmpty())
            val expected = 0
            assertEquals(expected, before.findings.size)
            assertEquals(expected, ProjectHealthActions()(fresh).findings.size)
        } finally {
            database.close()
        }
    }
}
