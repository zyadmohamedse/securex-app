package com.securex.core.data.health

import androidx.room.withTransaction
import com.securex.core.domain.health.HealthRepository
import com.securex.core.domain.health.healthTimelineChanges
import com.securex.core.domain.health.normalizedForAssessment
import com.securex.core.model.Severity
import com.securex.core.model.health.CapabilityAvailability
import com.securex.core.model.health.CheckOutcome
import com.securex.core.model.health.HealthAction
import com.securex.core.model.health.HealthChange
import com.securex.core.model.health.HealthCheck
import com.securex.core.model.health.HealthCheckId
import com.securex.core.model.health.HealthObservation
import com.securex.core.model.health.HealthSnapshot
import com.securex.core.model.health.HealthTimelineEvent
import com.securex.core.model.health.IssueStatus
import com.securex.core.model.health.SecurityIssue
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.map

@Singleton
class RoomHealthRepository @Inject constructor(private val database: HealthDatabase) :
    HealthRepository {
    private val dao = database.healthDao()
    override val timeline = dao.observeEvents().map { rows ->
        rows.map { row ->
            HealthTimelineEvent(
                checkId = HealthCheckId.valueOf(row.checkId),
                change = HealthChange.valueOf(row.change),
                assessedAtMillis = row.assessedAtMillis,
                policyVersion = row.policyVersion
            )
        }
    }
    override val snapshot = dao.observeRevision().map {
        // Re-read revision and children together, so concurrent deletion cannot mix assessments.
        database.withTransaction { readSnapshot() }
    }

    /** Caller holds the transaction, including when computing the timeline delta. */
    private suspend fun readSnapshot(): HealthSnapshot? {
        val revision = dao.revision() ?: return null
        return HealthSnapshot(
            checkedAtMillis = revision.checkedAtMillis,
            policyVersion = revision.policyVersion,
            checks = dao.checks().map { row ->
                HealthCheck(
                    id = HealthCheckId.valueOf(row.checkId),
                    availability = CapabilityAvailability.valueOf(row.availability),
                    outcome = CheckOutcome.valueOf(row.outcome),
                    observation = HealthObservation.valueOf(row.observation),
                    number = row.number
                ).normalizedForAssessment()
            },
            issues = dao.issues().map { row ->
                val id = HealthCheckId.valueOf(row.checkId)
                SecurityIssue(
                    id = row.id,
                    domain = id.domain,
                    severity = Severity.valueOf(row.severity),
                    evidence = emptyList(),
                    status = IssueStatus.valueOf(row.status),
                    checkId = id,
                    observedAtMillis = row.observedAtMillis,
                    action = HealthAction.valueOf(row.action)
                )
            }
        )
    }

    override suspend fun replace(snapshot: HealthSnapshot) {
        require(snapshot.checks.map { it.id }.distinct().size == snapshot.checks.size)
        require(snapshot.issues.size <= HealthCheckId.entries.size)
        require(snapshot.issues.map { it.id }.distinct().size == snapshot.issues.size)
        require(
            snapshot.issues.all { issue ->
                val id = issue.checkId
                id != null && issue.id == id.name && issue.domain == id.domain
            }
        )
        database.withTransaction {
            val changes = healthTimelineChanges(readSnapshot(), snapshot)
            dao.replace(
                snapshot = HealthSnapshotRow(
                    checkedAtMillis = snapshot.checkedAtMillis,
                    policyVersion = snapshot.policyVersion
                ),
                checks = snapshot.checks.map { check ->
                    HealthCheckRow(
                        checkId = check.id.name,
                        availability = check.availability.name,
                        outcome = check.outcome.name,
                        observation = check.observation.name,
                        number = check.number
                    )
                },
                issues = snapshot.issues.map { issue ->
                    HealthIssueRow(
                        id = issue.id,
                        checkId = requireNotNull(issue.checkId).name,
                        severity = issue.severity.name,
                        status = issue.status.name,
                        observedAtMillis = issue.observedAtMillis,
                        action = issue.action.name
                    )
                }
            )
            dao.insertEvents(
                changes.map { event ->
                    HealthEventRow(
                        checkId = event.checkId.name,
                        change = event.change.name,
                        assessedAtMillis = event.assessedAtMillis,
                        policyVersion = event.policyVersion
                    )
                }
            )
            dao.trimEvents()
        }
    }

    override suspend fun clear() = dao.clear()
}
