package com.securex.core.testing

import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.domain.history.UrlHistoryRepository
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.ThreatSignal
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.model.UrlHistoryEntry
import com.securex.core.model.Verdict
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

class FakeUrlThreatDetector(
    var signal: ThreatSignal =
        ThreatSignal(
            Verdict.UNCERTAIN,
            Confidence.LOW,
            emptyList(),
            EngineInfo(EngineKind.UNAVAILABLE, "test")
        ),
    var fail: Boolean = false,
    var delayMillis: Long = 0
) : UrlThreatDetector {
    val inputs = mutableListOf<String>()
    override suspend fun analyze(url: String): ThreatSignal {
        inputs += url
        delay(delayMillis)
        if (fail) error("Test detector failure")
        return signal
    }
}

class FakeUrlHistoryRepository : UrlHistoryRepository {
    override val entries = MutableStateFlow<List<UrlHistoryEntry>>(emptyList())
    override val enabled = MutableStateFlow(false)
    val recorded = mutableListOf<UrlAnalysisResult>()
    var fail: Boolean = false
    var clearCalls = 0
    override suspend fun setEnabled(enabled: Boolean) {
        if (fail) error("Test storage failure")
        this.enabled.value =
            enabled
    }
    override suspend fun record(result: UrlAnalysisResult) {
        if (fail) error("Test storage failure")
        if (enabled.value) {
            recorded +=
                result
        }
    }
    override suspend fun clear() {
        if (fail) error("Test storage failure")
        clearCalls++
        entries.value =
            emptyList()
    }
}
