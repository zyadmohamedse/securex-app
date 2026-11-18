package com.securex.core.ml.e8

import android.content.Context
import com.securex.core.domain.detector.UrlThreatDetector
import com.securex.core.domain.url.UrlParseOutcome
import com.securex.core.domain.url.UrlParser
import com.securex.core.model.Confidence
import com.securex.core.model.EngineInfo
import com.securex.core.model.EngineKind
import com.securex.core.model.Evidence
import com.securex.core.model.EvidenceSource
import com.securex.core.model.EvidenceType
import com.securex.core.model.ThreatSignal
import com.securex.core.model.Verdict
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.DataInputStream
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** Frozen local engine. Scores remain private to core:ml. */
@Singleton
class E8UrlThreatDetector @Inject constructor(@ApplicationContext private val context: Context) :
    UrlThreatDetector {
    private class Model(
        val features: E8UrlFeatures,
        val tree: E8TreeScorer,
        val lexical: E8LexicalScorer,
        val cnn: E8CnnScorer
    )

    private val model by lazy {
        val assets = context.assets
        val features = assets.open("e8/suffixes.dat").use {
            E8UrlFeatures(BufferedReader(InputStreamReader(it, Charsets.UTF_8)))
        }
        val tree = assets.open("e8/tree.txt").use {
            E8TreeScorer(BufferedReader(InputStreamReader(it, Charsets.UTF_8)), FEATURES)
        }
        val lexical = assets.open("e8/lexical.bin").use { E8LexicalScorer(it) }
        val cnn = assets.open("e8/cnn.bin").use {
            E8CnnScorer(DataInputStream(BufferedInputStream(it)))
        }
        Model(features, tree, lexical, cnn)
    }

    override suspend fun analyze(url: String): ThreatSignal = withContext(Dispatchers.Default) {
        currentCoroutineContext().ensureActive()
        val parsed = UrlParser().parse(url)
        if (parsed !is UrlParseOutcome.Valid || parsed.url.asciiHost.startsWith("[")) {
            return@withContext ThreatSignal(
                Verdict.UNCERTAIN,
                Confidence.LOW,
                emptyList(),
                EngineInfo(EngineKind.UNAVAILABLE, "url-format-unsupported")
            )
        }
        val loaded = model
        val input = parsed.url.analytical
        val score = 0.25 * loaded.tree.score(loaded.features.extract(input)) +
            0.50 * loaded.lexical.score(input) + 0.25 * loaded.cnn.score(input)
        check(score.isFinite() && score in 0.0..1.0)
        currentCoroutineContext().ensureActive()
        val warned = score >= THRESHOLD
        ThreatSignal(
            if (warned) Verdict.PHISHING else Verdict.NO_SIGNIFICANT_RISK,
            // A raw classifier score does not establish calibrated confidence.
            Confidence.LOW,
            if (warned) {
                listOf(Evidence(EvidenceType.URL_MODEL_WARNING, EvidenceSource.ON_DEVICE_MODEL))
            } else {
                emptyList()
            },
            EngineInfo(EngineKind.ON_DEVICE_MODEL, "url-local-1")
        )
    }

    private companion object {
        const val THRESHOLD = 0.6996927938100582
        const val FEATURES = "url_length hostname_length path_length query_length dot_count " +
            "hyphen_count underscore_count slash_count question_mark_count " +
            "equal_count ampersand_count " +
            "percent_count digit_count has_at_symbol has_ip_address has_punycode uses_https " +
            "subdomain_count suspicious_word_count"
    }
}
