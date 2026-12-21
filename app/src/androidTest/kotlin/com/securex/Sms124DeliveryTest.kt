package com.securex

import android.app.Notification
import android.app.NotificationManager
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.os.BatteryManager
import android.os.Bundle
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Telephony
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.securex.core.ml.sms.Detector124
import com.securex.core.model.Verdict
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Sms124DeliveryTest {
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val app = inst.targetContext
    private val cases =
        listOf(
            "Your account has been suspended. Verify your account now at https://example.invalid/",
            "تم تعليق حسابك البنكي يرجى تحديث بياناتك فورا عبر الرابط https://example.invalid/",
            "The library closes at six today",
            "تغلق المكتبة اليوم الساعة السادسة"
        )
    private fun report(value: String) =
        inst.sendStatus(2, Bundle().apply { putString("sms124", value) })

    @Test fun carrierWindow() {
        val mode = InstrumentationRegistry.getArguments().getString("carrier") ?: return
        check(app.packageName == "com.securex.app.sms124")
        val prefs = app.getSharedPreferences("sms_watch", 0)
        val manager = app.getSystemService(NotificationManager::class.java)!!
        when (mode) {
            "start" -> {
                check(!prefs.getBoolean("on", false))
                check(manager.areNotificationsEnabled())
                check(manager.activeNotifications.none { it.id == 124 })
                check(app.checkSelfPermission("android.permission.RECEIVE_SMS") == 0)
                check(
                    prefs.edit().putBoolean("on", true)
                        .putLong("test_until", System.currentTimeMillis() + 900000).commit()
                )
                report("temporary watch enabled for 15 minutes")
            }

            "stop" -> {
                check(prefs.contains("test_until"))
                check(prefs.edit().remove("test_until").putBoolean("on", false).commit())
                manager.cancel(124)
                report("temporary watch disabled")
            }

            else -> error("Unsupported mode")
        }
    }

    @Test fun delivery() {
        val lang = InstrumentationRegistry.getArguments().getString("lang", "en")
        val idx = if (lang == "ar") 1 else 0
        val ctx = object : ContextWrapper(app) {
            override fun getSharedPreferences(name: String, mode: Int): SharedPreferences =
                super.getSharedPreferences(if (name == "sms_watch") "fixture124" else name, mode)
        }
        val prefs = ctx.getSharedPreferences("sms_watch", 0)
        val manager = app.getSystemService(NotificationManager::class.java)!!
        fun active() = manager.activeNotifications.firstOrNull { it.id == 124 }
        fun receive(text: String) {
            val packets = text.chunked(60).map {
                val body = it.toByteArray(Charsets.UTF_16BE)
                byteArrayOf(
                    0, 4, 4, 0x81.toByte(), 0, 0, 0, 8,
                    0x62, 0x21, 0x02, 0x21, 0, 0, 0, body.size.toByte()
                ) +
                    body
            }.toTypedArray()
            val intent = Intent(Telephony.Sms.Intents.SMS_RECEIVED_ACTION)
                .putExtra("format", "3gpp").putExtra("pdus", packets as java.io.Serializable)
            assertTrue(
                Telephony.Sms.Intents.getMessagesFromIntent(intent).joinToString("") {
                    it.messageBody
                } ==
                    text
            )
            inst.runOnMainSync { SmsWatch().onReceive(ctx, intent) }
        }
        assertFalse(app.getSharedPreferences("sms_watch", 0).getBoolean("on", false))
        assertNull(active())
        try {
            assertTrue(prefs.edit().putBoolean("on", false).commit())
            receive(cases[idx])
            SystemClock.sleep(600)
            assertNull(active())
            assertTrue(prefs.edit().putBoolean("on", true).commit())
            val denied = InstrumentationRegistry.getArguments().getString("denied")
            if (denied != null) {
                for (permission in listOf("RECEIVE_SMS", "POST_NOTIFICATIONS")) {
                    val granted = app.checkSelfPermission("android.permission.$permission") ==
                        android.content.pm.PackageManager.PERMISSION_GRANTED
                    assertEquals(permission != denied, granted)
                }
                receive(cases[idx])
                SystemClock.sleep(1500)
                assertNull(active())
                report("$denied revoked=quiet")
                return
            }
            receive(cases[idx + 2])
            SystemClock.sleep(1200)
            assertNull(active())
            val start = SystemClock.elapsedRealtime()
            receive(cases[idx])
            while (active() == null &&
                SystemClock.elapsedRealtime() - start < 7000
            ) {
                SystemClock.sleep(
                    40
                )
            }
            val n = checkNotNull(active()) { "No warning posted" }.notification
            assertEquals("sms_security", n.channelId)
            assertEquals(Notification.VISIBILITY_SECRET, n.visibility)
            assertTrue(
                n.extras.getCharSequence(Notification.EXTRA_TEXT).toString() ==
                    app.getString(R.string.watch_body)
            )
            assertTrue(
                n.extras.getCharSequence(Notification.EXTRA_TITLE).toString() ==
                    app.getString(R.string.watch_title)
            )
            report("$lang postedMs=" + (SystemClock.elapsedRealtime() - start) + " private=true")
            SystemClock.sleep(1300)
            manager.cancel(124)
            SystemClock.sleep(400)
            assertNull(active())
            receive(cases[idx])
            SystemClock.sleep(1200)
            assertNull(active())
            report("$lang off=quiet routine=quiet immediateRepeat=quiet")
        } finally {
            manager.cancel(124)
            prefs.edit().clear().commit()
        }
    }

    @Test fun energy() = runBlocking {
        val detector = Detector124(app)
        val battery = app.getSystemService(BatteryManager::class.java)!!
        val power = app.getSystemService(PowerManager::class.java)!!
        fun charge() = battery.getLongProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        val unplug = InstrumentationRegistry.getArguments().getString("unplug") == "yes"
        val results = java.io.File(app.filesDir, "energy125.txt")
        fun plugged() = app.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
        if (unplug) {
            results.writeText("waiting\n")
            val deadline = SystemClock.elapsedRealtime() + 120000
            while (plugged() != 0 && SystemClock.elapsedRealtime() < deadline) {
                SystemClock.sleep(
                    500
                )
            }
            check(plugged() == 0)
            SystemClock.sleep(5000)
        }
        repeat(60) { detector.analyze(cases[it % 4]) }
        for (busy in listOf(false, true, true, false)) {
            val start = SystemClock.elapsedRealtime()
            val cpu = android.os.Process.getElapsedCpuTime()
            val before = charge()
            var on = 0
            var charging = 0
            var hits = 0
            val current = mutableListOf<Long>()
            repeat(20) { tick ->
                if (unplug) check(plugged() == 0)
                if (busy) {
                    repeat(100) {
                        if (detector.analyze(cases[it % 4]).verdict == Verdict.PHISHING) hits++
                    }
                }
                SystemClock.sleep(
                    maxOf(0L, start + 1000L * (tick + 1) - SystemClock.elapsedRealtime())
                )
                if (power.isInteractive) on++
                if (battery.isCharging) charging++
                val ua = battery.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
                if (ua != Long.MIN_VALUE && ua != Int.MIN_VALUE.toLong()) current.add(ua)
            }
            val elapsed = SystemClock.elapsedRealtime() - start
            val used = android.os.Process.getElapsedCpuTime() - cpu
            val summary =
                "busy=$busy elapsedMs=$elapsed cpuMs=$used hits=$hits " +
                    "screen=$on charging=$charging uAh=$before.." +
                    charge() +
                    " meanUA=" +
                    current.average()
            if (unplug) results.appendText(summary + "\n") else report(summary)
            assertEquals(if (busy) 1000 else 0, hits)
        }
        if (unplug) results.appendText("completed\n")
    }
}
