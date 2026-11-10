package com.securex.core.domain.history

import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.UrlHistoryEntry
import kotlinx.coroutines.flow.Flow

/** Storage adapter must redact again, enforce opt-in and keep at most 100 summaries. */
interface UrlHistoryRepository {
    val entries: Flow<List<UrlHistoryEntry>>
    val enabled: Flow<Boolean>
    suspend fun setEnabled(enabled: Boolean)
    suspend fun record(result: UrlAnalysisResult)
    suspend fun clear()
}
