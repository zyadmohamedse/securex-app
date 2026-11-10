package com.securex.core.data.network

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Restore only an explicitly enabled policy, after normal credential-unlocked boot. */
@AndroidEntryPoint
class FirewallBootReceiver : BroadcastReceiver() {
    @Inject lateinit var firewall: AndroidInternetFirewall

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val result = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                firewall.resumeSaved()
            } finally {
                result.finish()
            }
        }
    }
}
