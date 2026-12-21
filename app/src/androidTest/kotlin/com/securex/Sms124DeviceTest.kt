package com.securex

import android.os.Bundle
import android.os.Debug
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.securex.core.ml.sms.Detector124
import com.securex.core.model.EngineKind
import com.securex.core.model.Verdict
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Sms124DeviceTest {
    @Test fun localAssetsAndLatency() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val detector = Detector124(instrumentation.targetContext)
        val samples = listOf(
            listOf(
                "The library closes at six today",
                "Please share the verification code",
                "Payment receipt available"
            ),
            listOf("تغلق المكتبة اليوم الساعة السادسة", "أرسل رمز التحقق", "تم استلام الطلب")
        )
        assertEquals(Verdict.UNCERTAIN, detector.analyze("").verdict)
        for ((i, batch) in samples.withIndex()) {
            val times = LongArray(240)
            val start = SystemClock.elapsedRealtimeNanos()
            val first = batch.map { detector.analyze(it) }
            val cold = SystemClock.elapsedRealtimeNanos() - start
            assertTrue(first.all { it.engine.kind == EngineKind.ON_DEVICE_MODEL })
            assertFalse(first.first().verdict == Verdict.PHISHING)
            var peak = Debug.getPss()
            for (j in times.indices) {
                val index = j % batch.size
                val before = SystemClock.elapsedRealtimeNanos()
                val result = detector.analyze(batch[index])
                times[j] = SystemClock.elapsedRealtimeNanos() - before
                assertEquals(first[index].verdict, result.verdict)
                if (j % 40 == 0) peak = maxOf(peak, Debug.getPss())
            }
            times.sort()
            instrumentation.sendStatus(
                2,
                Bundle().apply {
                    putString(
                        "sms124",
                        "language=$i p95_us=" + times[227] / 1000 + " sampled_process_pss_kib=" +
                            peak +
                            " first_batch_ms=" +
                            cold / 1000000
                    )
                }
            )
        }
    }
}
