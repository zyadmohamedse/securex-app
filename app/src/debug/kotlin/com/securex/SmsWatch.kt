package com.securex

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.provider.Telephony
import com.securex.core.domain.detector.SmsThreatDetector
import com.securex.core.model.Verdict
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

@AndroidEntryPoint
class SmsWatch : BroadcastReceiver() {
    @Inject lateinit var detector: SmsThreatDetector

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION || !enabled(context)) return
        val text = try {
            val parts = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            if (parts.isEmpty() || parts.size > 40 || parts.any { it.messageBody == null }) return
            if (parts.any { it.originatingAddress != parts.first().originatingAddress }) return
            parts.joinToString("") { it.messageBody }
        } catch (_: RuntimeException) {
            return
        }
        if (text.isBlank() || text.length > 6000) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                withTimeout(6500) {
                    if (detector.analyze(text).verdict == Verdict.PHISHING && enabled(context)) {
                        deliver(context)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Never log SMS, addresses, exceptions with payloads or model decisions.
            } finally {
                pending?.finish() // Direct instrumentation calls have no system broadcast token.
            }
        }
    }

    companion object {
        private val last = AtomicLong(-300000L)
        private fun enabled(c: Context): Boolean =
            c.getSharedPreferences("sms_watch", Context.MODE_PRIVATE).getBoolean("on", false) &&
                c.getSharedPreferences("sms_watch", Context.MODE_PRIVATE)
                    .getLong("test_until", Long.MAX_VALUE) > System.currentTimeMillis() &&
                c.checkSelfPermission(Manifest.permission.RECEIVE_SMS) ==
                PackageManager.PERMISSION_GRANTED &&
                (
                    Build.VERSION.SDK_INT < 33 ||
                        c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                        PackageManager.PERMISSION_GRANTED
                    )

        internal fun deliver(c: Context) {
            if (!enabled(c)) return
            val manager = c.getSystemService(NotificationManager::class.java) ?: return
            if (!manager.areNotificationsEnabled() ||
                manager.getNotificationChannel("sms_security")?.importance ==
                NotificationManager.IMPORTANCE_NONE
            ) {
                return
            }
            val now = SystemClock.elapsedRealtime()
            val previous = last.get()
            if (now - previous < 300000L || !last.compareAndSet(previous, now)) return
            manager.createNotificationChannel(
                NotificationChannel(
                    "sms_security",
                    c.getString(R.string.watch_title),
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
            val notification = Notification.Builder(c, "sms_security")
                .setSmallIcon(android.R.drawable.stat_sys_warning)
                .setContentTitle(c.getString(R.string.watch_title))
                .setContentText(c.getString(R.string.watch_body))
                .setStyle(Notification.BigTextStyle().bigText(c.getString(R.string.watch_body)))
                .setVisibility(Notification.VISIBILITY_SECRET)
                .setAutoCancel(true)
                .setTimeoutAfter(3600000L)
                .build()
            manager.notify(124, notification)
        }
    }
}
