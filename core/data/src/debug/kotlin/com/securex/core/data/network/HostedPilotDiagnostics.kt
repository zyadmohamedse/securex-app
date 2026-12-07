package com.securex.core.data.network

import android.util.Log

internal fun logHostedPilotResult(operation: String, outcome: String) {
    Log.d("SecureXUrlPilot", "$operation: $outcome")
}
