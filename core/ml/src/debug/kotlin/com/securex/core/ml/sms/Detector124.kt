package com.securex.core.ml.sms

import android.content.Context
import com.securex.core.domain.detector.SmsAlertPolicy
import com.securex.core.domain.detector.SmsThreatDetector
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.ThreatSignal
import com.securex.core.model.Verdict
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

@Singleton
class Detector124 @Inject constructor(@ApplicationContext private val context: Context) :
    SmsThreatDetector,
    SmsAlertPolicy {
    private fun read(lang: String): Local124 {
        val assets = context.assets
        return assets.open("sms124/$lang.119").buffered().use { first ->
            assets.open("sms124/$lang.121").buffered().use { second ->
                Local124(first, second, lang == "msa")
            }
        }
    }

    private val en by lazy { read("en") }
    private val ar by lazy { read("msa") }

    override suspend fun shouldNotify(message: String): Boolean = withContext(Dispatchers.Default) {
        ensureActive()
        if (message.length !in 1..6000 || message.isBlank()) return@withContext false
        val detector = if (Local124.arabic(message)) ar else en
        val eligible = detector.run(message) == Local124.HIGH
        ensureActive()
        eligible
    }

    override suspend fun analyze(message: String): ThreatSignal = withContext(Dispatchers.Default) {
        ensureActive()
        if (message.length !in 1..6000 || message.isBlank()) {
            return@withContext ThreatSignal(
                Verdict.UNCERTAIN,
                Confidence.LOW,
                emptyList(),
                EngineInfo(EngineKind.ON_DEVICE_MODEL, "sms124")
            )
        }
        val detector = if (Local124.arabic(message)) ar else en
        val result = detector.manual(message)
        ensureActive()
        val verdict = when (result) {
            Local124.HIGH -> Verdict.PHISHING
            Local124.REVIEW -> Verdict.SUSPICIOUS
            Local124.LOW -> Verdict.NO_SIGNIFICANT_RISK
            else -> Verdict.UNCERTAIN
        }
        ThreatSignal(
            verdict,
            Confidence.LOW,
            emptyList(),
            EngineInfo(EngineKind.ON_DEVICE_MODEL, "sms124")
        )
    }
}
