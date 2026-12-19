package com.securex

import android.app.Application
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.domain.url.AnalyzeUrlUseCase
import com.securex.core.domain.url.UrlAnalysisOutcome
import com.securex.core.domain.url.UrlReputationLookup
import com.securex.core.ml.e8.E8UrlThreatDetector
import com.securex.core.model.UrlReputation
import com.securex.core.model.UrlReputationStatus
import com.securex.core.model.Verdict
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = Application::class)
class E8MobilePolicyTest {
    private class Replay : UrlReputationLookup {
        override val configured = true
        var expected = ""
        var status = UrlReputationStatus.NO_MATCH
        override suspend fun quota() = null
        override suspend fun lookup(url: String) = UrlReputation(
            if (url == expected) status else UrlReputationStatus.UNAVAILABLE
        )
    }

    @Test
    fun packagedPolicyAndReputation() = runBlocking {
        val detector = E8UrlThreatDetector(RuntimeEnvironment.getApplication())
        val replay = Replay()
        val analyze = AnalyzeUrlUseCase(detector, RiskVerdictPolicy(), reputation = replay)
        val ordinary = "https://www.wikipedia.org/"
        replay.expected = ordinary
        suspend fun check(url: String) =
            (analyze(url, online = true) as UrlAnalysisOutcome.Success).result.verdict.verdict
        assertEquals(Verdict.NO_SIGNIFICANT_RISK, check(ordinary))
        replay.status = UrlReputationStatus.MATCH
        assertEquals(Verdict.PHISHING, check(ordinary))
        replay.status = UrlReputationStatus.UNAVAILABLE
        assertEquals(Verdict.UNCERTAIN, check(ordinary))
        replay.status = UrlReputationStatus.LIMIT_REACHED
        assertEquals(Verdict.UNCERTAIN, check(ordinary))
        assertEquals(Verdict.PHISHING, check("http://192.0.2.1/account/verify/login"))
        assertEquals(
            Verdict.PHISHING,
            check("https://paypal-verify-account-login.invalid/secure/signin")
        )
    }

    // Opt-in local evidence run. The input directory is never packaged into the app.
    @Test
    fun replayExistingReceipts() {
        val input = System.getenv("SECUREX_URL_REPLAY")
        assumeTrue(input != null)
        val root = File(requireNotNull(input))
        val replay = Replay()
        val analyze = AnalyzeUrlUseCase(
            E8UrlThreatDetector(RuntimeEnvironment.getApplication()),
            RiskVerdictPolicy(),
            reputation = replay
        )
        val counts = sortedMapOf<String, Int>()
        val digest = MessageDigest.getInstance("SHA-256")
        for (panel in listOf(
            "benchmark_5000",
            "benchmark_5000_external",
            "cycles_01/fresh",
            "cycles_01/dec17"
        )) {
            val folder = File(root, panel)
            val states = mutableMapOf<String, String>()
            for (file in listOf("receipts.jsonl", "answers.jsonl", "retry.jsonl")) {
                val f = File(folder, file)
                if (f.exists()) {
                    f.forEachLine { line ->
                        val obj = JSONObject(line)
                        states[obj.getString("id")] = obj.getString("state")
                    }
                }
            }
            val rows = JSONObject(File(folder, "cohort.json").readText()).getJSONArray("rows")
            runBlocking {
                for (i in 0 until rows.length()) {
                    val row = rows.getJSONObject(i)
                    if (row.getString("group").endsWith(".gov", true)) continue
                    val url = row.getString("url")
                    val hash = java.math.BigInteger(
                        1,
                        digest.digest(url.toByteArray())
                    ).toString(16).padStart(64, '0')
                    replay.status = when (states.getValue(hash)) {
                        "match" -> UrlReputationStatus.MATCH
                        "no_match" -> UrlReputationStatus.NO_MATCH
                        else -> continue
                    }
                    replay.expected = url
                    val outcome = analyze(url, online = true)
                    val category = when (outcome) {
                        is UrlAnalysisOutcome.Success -> {
                            if (outcome.result.reputation?.status ==
                                UrlReputationStatus.UNAVAILABLE
                            ) {
                                "UNMATCHED"
                            } else {
                                outcome.result.verdict.verdict.name
                            }
                        }

                        is UrlAnalysisOutcome.InvalidInput -> "INVALID"

                        UrlAnalysisOutcome.AnalysisFailed -> "FAILED"
                    }
                    val key = row.getString("label") + "_" + category
                    counts[key] = (counts[key] ?: 0) + 1
                }
            }
        }
        File(
            root,
            "cycles_01/mixed_review/mobile/app-replay.json"
        ).writeText(JSONObject(counts).toString(2))
        assertEquals(11244, counts.values.sum())
        assertEquals(0, counts.filterKeys { it.endsWith("_FAILED") }.values.sum())
    }

    @Test
    fun replayLocalHoldout() {
        val input = System.getenv("SECUREX_URL_REPLAY")
        assumeTrue(input != null)
        val dir = File(requireNotNull(input), "cycles_01/mixed_review/mobile")
        val rows = org.json.JSONArray(File(dir, "cases.json").readText())
        val analyze = AnalyzeUrlUseCase(
            E8UrlThreatDetector(RuntimeEnvironment.getApplication()),
            RiskVerdictPolicy()
        )
        val counts = sortedMapOf<String, Int>()
        runBlocking {
            for (i in 0 until rows.length()) {
                val row = rows.getJSONObject(i)
                if (row.getString("fold") != "blind") continue
                val category = when (val outcome = analyze(row.getString("url"))) {
                    is UrlAnalysisOutcome.Success -> outcome.result.verdict.verdict.name
                    is UrlAnalysisOutcome.InvalidInput -> "INVALID"
                    UrlAnalysisOutcome.AnalysisFailed -> "FAILED"
                }
                val key = row.getString("label") + "_" + category
                counts[key] = (counts[key] ?: 0) + 1
            }
        }
        File(dir, "app-local.json").writeText(JSONObject(counts).toString(2))
        assertEquals(8000, counts.values.sum())
        assertEquals(0, counts.filterKeys { it.endsWith("_FAILED") }.values.sum())
    }
}
