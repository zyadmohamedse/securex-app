package com.securex

import android.content.Context
import android.os.BatteryManager
import android.os.Debug
import android.os.Process
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.securex.core.data.network.LocalPilotUrlReputationLookup
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.domain.url.AnalyzeUrlUseCase
import com.securex.core.domain.url.UrlAnalysisOutcome
import com.securex.core.ml.e8.E8UrlThreatDetector
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Explicit opt-in. No URLs or tokens in the output files. */
@RunWith(AndroidJUnit4::class)
class Cycle19PerformanceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val battery = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    private val fixtures = listOf(
        "https://www.wikipedia.org/",
        "http://192.0.2.1/account/verify/login",
        "https://paypal-verify-account-login.invalid/secure/signin",
        "http://example.org/index.php?x=23",
        "https://example.org/store/" + "item-123/".repeat(24) + "?sort=price",
        "http://example.org/" + "docs/".repeat(22) + "index.html"
    )
    private val analyze = AnalyzeUrlUseCase(
        E8UrlThreatDetector(context),
        RiskVerdictPolicy(),
        reputation = LocalPilotUrlReputationLookup(context)
    )
    private fun enabled(mode: String) =
        assumeTrue(InstrumentationRegistry.getArguments().getString("cycle19") == mode)

    @Test fun timing() {
        enabled("timing")
        val out = File(context.cacheDir, "cycle19-timing.csv")
        out.writeText("phase,index,ms,pssKiB,rssKiB,heapKiB,cpuMs,status,remaining\n")
        fun memory(tag: String) {
            val mem = Runtime.getRuntime()
            val rss = File("/proc/self/status").useLines { lines ->
                lines.first { it.startsWith("VmRSS:") }.filter { it.isDigit() }
            }
            out.appendText(
                "$tag,0,0,${Debug.getPss()},$rss,${(mem.totalMemory() - mem.freeMemory()) / 1024},0,,\n"
            )
        }
        runBlocking {
            suspend fun scan(tag: String, i: Int, url: String, online: Boolean = false): Boolean {
                val cpu = Process.getElapsedCpuTime()
                val start = SystemClock.elapsedRealtimeNanos()
                val result = analyze(url, online)
                val ms = (SystemClock.elapsedRealtimeNanos() - start) / 1e6
                val used = Process.getElapsedCpuTime() - cpu
                check(result is UrlAnalysisOutcome.Success)
                val rep = result.result.reputation
                out.appendText(
                    "$tag,$i,$ms,,,,$used,${rep?.status ?: "LOCAL"},${rep?.quota?.remaining ?: ""}\n"
                )
                return rep?.status?.name in listOf("MATCH", "NO_MATCH") &&
                    (rep?.quota?.remaining ?: 0) > 0
            }
            memory("before")
            scan("first", 0, fixtures.first())
            memory("loaded")
            repeat(12) { scan("warmup", it, fixtures[it % fixtures.size]) }
            repeat(240) {
                scan("local", it, fixtures[it % fixtures.size])
                if (it % 12 == 11) memory("sample")
            }
            memory("afterLocal")
            if (analyze.onlineConfigured) {
                for ((i, url) in listOf(
                    "https://www.wikipedia.org/",
                    "https://example.org/",
                    "https://www.android.com/",
                    "https://www.google.com/",
                    "https://www.mozilla.org/"
                ).withIndex()) {
                    if (!scan("online", i, url, true)) break
                }
            }
            memory("afterOnline")
            Thread.sleep(2500)
            memory("settled")
        }
    }

    @Test fun discharge() {
        enabled("battery")
        val out = File(context.cacheDir, "cycle19-battery.csv")
        out.writeText("block,ms,scans,current,charge,charging,interactive,cpuMs\n")
        val power = context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
        val deadline = SystemClock.elapsedRealtime() + 120000
        while (battery.isCharging && SystemClock.elapsedRealtime() < deadline) Thread.sleep(500)
        check(!battery.isCharging)
        runBlocking {
            repeat(12) {
                check(analyze(fixtures[it % fixtures.size]) is UrlAnalysisOutcome.Success)
            }
            Thread.sleep(8000)
            for (block in 0..3) {
                val active = block % 2 == 1
                val start = SystemClock.elapsedRealtime()
                val cpu = Process.getElapsedCpuTime()
                var scans = 0
                var next = start
                while (true) {
                    val now = SystemClock.elapsedRealtime()
                    if (now >= next) {
                        val current = battery.getIntProperty(
                            BatteryManager.BATTERY_PROPERTY_CURRENT_NOW
                        )
                        val charge = battery.getIntProperty(
                            BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER
                        )
                        out.appendText(
                            "$block,${now - start},$scans,$current,$charge,${battery.isCharging},${power.isInteractive},${Process.getElapsedCpuTime() - cpu}\n"
                        )
                        next += 1000
                    }
                    if (now - start >= 30000) break
                    if (active) {
                        check(
                            analyze(fixtures[scans % fixtures.size]) is UrlAnalysisOutcome.Success
                        )
                        scans++
                    } else {
                        Thread.sleep(50)
                    }
                }
            }
        }
        out.appendText("# complete\n")
    }
}
