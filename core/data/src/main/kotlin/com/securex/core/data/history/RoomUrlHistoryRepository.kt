package com.securex.core.data.history

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.room.withTransaction
import com.securex.core.domain.history.UrlHistoryRepository
import com.securex.core.model.Confidence
import com.securex.core.model.EngineKind
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.UrlHistoryEntry
import com.securex.core.model.Verdict
import com.securex.core.security.UrlRedactor
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class RoomUrlHistoryRepository @Inject constructor(
    private val database: UrlHistoryDatabase,
    private val preferences: DataStore<Preferences>
) : UrlHistoryRepository {
    private val mutex = Mutex()
    private val dao = database.historyDao()
    override val enabled = preferences.data.map { it[HISTORY_ENABLED] ?: false }
    override val entries = dao.observe().map { rows ->
        rows.map { row ->
            UrlHistoryEntry(
                row.id,
                row.host,
                row.checkedAtMillis,
                Verdict.valueOf(row.verdict),
                Confidence.valueOf(row.confidence),
                EngineKind.valueOf(row.engineKind),
                row.engineVersion,
                row.policyVersion
            )
        }
    }

    override suspend fun setEnabled(enabled: Boolean) = mutex.withLock {
        preferences.edit { it[HISTORY_ENABLED] = enabled }
        Unit
    }

    override suspend fun record(result: UrlAnalysisResult) = mutex.withLock {
        if (!enabled.first()) return@withLock
        val host = UrlRedactor.hostOnly(result.analyticalUrl) ?: return@withLock
        val verdict = result.verdict
        database.withTransaction {
            dao.insert(
                UrlHistoryEntity(
                    host = host,
                    checkedAtMillis = System.currentTimeMillis(),
                    verdict = verdict.verdict.name,
                    confidence = verdict.confidence.name,
                    engineKind = verdict.engine.kind.name,
                    engineVersion = verdict.engine.version,
                    policyVersion = verdict.policyVersion
                )
            )
            dao.trim()
        }
    }

    override suspend fun clear() = mutex.withLock { dao.clear() }

    companion object {
        private val HISTORY_ENABLED = booleanPreferencesKey("url_history_enabled")
    }
}
