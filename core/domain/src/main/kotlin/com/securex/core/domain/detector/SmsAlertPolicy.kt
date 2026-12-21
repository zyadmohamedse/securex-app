package com.securex.core.domain.detector

/** Incoming SMS only. Manual scanner decisions never authorize a notification. */
interface SmsAlertPolicy {
    suspend fun shouldNotify(message: String): Boolean
}
