package com.securex

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import com.securex.core.domain.policy.RiskVerdictPolicy
import com.securex.core.domain.sms.AnalyzeSmsUseCase
import com.securex.core.domain.sms.SmsAnalysisOutcome
import com.securex.core.domain.sms.SmsEvidenceRules
import com.securex.core.domain.sms.SmsTextNormalizer
import com.securex.core.domain.sms.SmsUrlExtractor
import com.securex.core.domain.url.AnalyzeUrlUseCase
import com.securex.core.ml.e8.E8UrlThreatDetector
import com.securex.core.ml.sms.Detector124
import com.securex.core.model.EngineKind
import com.securex.core.model.Verdict
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class Sms124Test {
    @Test fun manualAndIncomingPoliciesAreIndependent() = runBlocking {
        val ctx = RuntimeEnvironment.getApplication()
        val detector = Detector124(ctx)
        val policy = RiskVerdictPolicy()
        val normalizer = SmsTextNormalizer()
        val scan = AnalyzeSmsUseCase(
            detector,
            AnalyzeUrlUseCase(E8UrlThreatDetector(ctx), policy),
            policy,
            normalizer,
            SmsEvidenceRules(normalizer),
            SmsUrlExtractor()
        )
        val prefs = ctx.getSharedPreferences("sms_watch", 0)
        val cases = listOf(
            "Hey, login here, because I want to steal your money.",
            "سجل الدخول هنا لأسرق أموالك"
        )
        for (enabled in listOf(false, true)) {
            prefs.edit().putBoolean("on", enabled).commit()
            for (body in cases) {
                val result = (scan(body) as SmsAnalysisOutcome.Success).result
                assertFalse(result.detectorFailed)
                assertEquals(EngineKind.ON_DEVICE_MODEL, result.verdict.engine.kind)
                assertEquals(Verdict.PHISHING, result.verdict.verdict)
                assertFalse(detector.shouldNotify(body))
            }
        }
        assertNotEquals(
            Verdict.PHISHING,
            detector.analyze("Never login here to let someone steal your money").verdict
        )
        assertNotEquals(
            Verdict.PHISHING,
            detector.analyze("تحذير من محاولات سرقة حسابك عند تسجيل الدخول").verdict
        )
        assertNotEquals(
            Verdict.NO_SIGNIFICANT_RISK,
            detector.analyze("Payment completed. Login at https://example.invalid/").verdict
        )
        assertFalse(detector.shouldNotify("The library closes at six today"))
        assertEquals(
            Verdict.NO_SIGNIFICANT_RISK,
            detector.analyze("The library closes at six today").verdict
        )
        assertNotEquals(
            Verdict.NO_SIGNIFICANT_RISK,
            detector.analyze("Your appointment is tomorrow. Send your password").verdict
        )
        assertTrue(
            detector.shouldNotify(
                "Your account has been suspended. Verify your account now at https://example.invalid/"
            )
        )
    }

    @Test fun channelBlocked() {
        val ctx = RuntimeEnvironment.getApplication()
        val manager = ctx.getSystemService(NotificationManager::class.java)!!
        ctx.getSharedPreferences("sms_watch", 0).edit().putBoolean("on", true).commit()
        shadowOf(
            ctx
        ).grantPermissions(Manifest.permission.RECEIVE_SMS, Manifest.permission.POST_NOTIFICATIONS)
        manager.createNotificationChannel(
            android.app.NotificationChannel(
                "sms_security",
                "fixture",
                NotificationManager.IMPORTANCE_NONE
            )
        )
        assertEquals(
            NotificationManager.IMPORTANCE_NONE,
            manager.getNotificationChannel("sms_security").importance
        )
        SmsWatch.deliver(ctx)
        assertTrue(manager.activeNotifications.isEmpty())
    }

    @Test fun manualScanner() = runBlocking {
        val ctx = RuntimeEnvironment.getApplication()
        val detector = Detector124(ctx)
        val policy = RiskVerdictPolicy()
        val normalizer = SmsTextNormalizer()
        val app = AnalyzeSmsUseCase(
            detector,
            AnalyzeUrlUseCase(E8UrlThreatDetector(ctx), policy),
            policy,
            normalizer,
            SmsEvidenceRules(normalizer),
            SmsUrlExtractor()
        )
        assertTrue(app("") is SmsAnalysisOutcome.InvalidInput)
        assertTrue(app("a".repeat(6001)) is SmsAnalysisOutcome.InvalidInput)
        for (body in listOf("Please send the verification code", "أرسل رمز التحقق")) {
            val result = (app(body) as SmsAnalysisOutcome.Success).result
            assertFalse(result.detectorFailed)
            assertTrue(result.verdict.verdict in setOf(Verdict.PHISHING, Verdict.SUSPICIOUS))
            assertEquals(EngineKind.ON_DEVICE_MODEL, detector.analyze(body).engine.kind)
        }
        val linked = (app("Reference https://example.invalid") as SmsAnalysisOutcome.Success).result
        assertEquals(1, linked.links.size)
        for (body in listOf("The appointment is tomorrow", "موعد الاجتماع غدا")) {
            assertNotEquals(Verdict.PHISHING, detector.analyze(body).verdict)
        }
    }

    @Test fun optInPermissionAndPrivacy() {
        val ctx = RuntimeEnvironment.getApplication()
        val manager = ctx.getSystemService(NotificationManager::class.java)!!
        val prefs = ctx.getSharedPreferences("sms_watch", Context.MODE_PRIVATE)
        shadowOf(
            ctx
        ).denyPermissions(Manifest.permission.RECEIVE_SMS, Manifest.permission.POST_NOTIFICATIONS)
        SmsWatch.deliver(ctx)
        assertEquals(0, manager.activeNotifications.size)
        prefs.edit().putBoolean("on", true).apply()
        SmsWatch.deliver(ctx)
        assertEquals(0, manager.activeNotifications.size)
        shadowOf(
            ctx
        ).grantPermissions(Manifest.permission.RECEIVE_SMS, Manifest.permission.POST_NOTIFICATIONS)
        SmsWatch.deliver(ctx)
        val notification = manager.activeNotifications.single().notification
        assertEquals(Notification.VISIBILITY_SECRET, notification.visibility)
        assertEquals(
            ctx.getString(R.string.watch_body),
            notification.extras.getCharSequence(Notification.EXTRA_TEXT).toString()
        )
        manager.cancelAll()
        SmsWatch.deliver(ctx)
        assertEquals(0, manager.activeNotifications.size)
        assertEquals(setOf("on"), prefs.all.keys)
    }
}
