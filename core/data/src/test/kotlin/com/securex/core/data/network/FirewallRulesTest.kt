package com.securex.core.data.network

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallStatus
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class FirewallRulesTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()
    private val file get() = File(context.noBackupFilesDir, "firewall-rules-v1")

    @Before fun clearFixtureOnly() {
        file.delete()
        File(file.path + ".bak").delete()
    }

    @Test fun explicitConfigurationRoundTripsAndStoppedPolicyDoesNotResume() = runBlocking {
        val store = FirewallRuleStore(context)
        assertEquals(
            SavedFirewallRules(false, emptySet(), FirewallMode.BLOCK_SELECTED),
            store.read()
        )
        store.write(SavedFirewallRules(true, setOf("synthetic.allowed")))
        val restored = AndroidInternetFirewall(context)
        restored.resumeSaved()
        assertEquals(FirewallStatus.STARTING, restored.state.value.status)
        assertEquals(setOf("synthetic.allowed"), restored.pendingPackages)
        store.write(SavedFirewallRules(false, setOf("synthetic.allowed")))
        val stopped = AndroidInternetFirewall(context)
        stopped.resumeSaved()
        assertEquals(FirewallStatus.OFF, stopped.state.value.status)
        stopped.restore()
        assertEquals(setOf("synthetic.allowed"), stopped.state.value.selectedPackages)
    }

    @Test fun restartCannotReplaceAnActiveOrStoppingSession() = runBlocking {
        val controller = AndroidInternetFirewall(context)
        controller.rules.write(SavedFirewallRules(true, setOf("test.saved")))
        controller.start(setOf("test.current"))
        val run = controller.generation
        controller.active(run)
        controller.resumeSaved()
        assertEquals(run, controller.generation)
        assertEquals(setOf("test.current"), controller.state.value.selectedPackages)
        controller.stop()
        controller.resumeSaved()
        controller.active(run)
        controller.failed(run)
        assertEquals(FirewallStatus.STOPPING, controller.state.value.status)
        controller.stopped(controller.generation)
        assertEquals(FirewallStatus.OFF, controller.state.value.status)
    }

    @Test fun corruptPolicyIsNotResetOrEnabled() = runBlocking {
        val corrupt = byteArrayOf(9, 8, 7)
        file.writeBytes(corrupt)
        val controller = AndroidInternetFirewall(context)
        controller.resumeSaved()
        assertEquals(FirewallStatus.FAILED, controller.state.value.status)
        assertTrue(controller.state.value.configurationError)
        assertTrue(corrupt.contentEquals(file.readBytes()))
        try {
            controller.restore()
            throw AssertionError("Unreadable rules must fail")
        } catch (_: IOException) { }
    }

    @Test fun savingWhileStoppedPersistsRulesWithoutStartingOrBootResuming() = runBlocking {
        val controller = AndroidInternetFirewall(context)
        controller.saveRules(setOf("test.game"), FirewallMode.BLOCK_SELECTED)
        assertEquals(FirewallStatus.OFF, controller.state.value.status)
        assertEquals(setOf("test.game"), controller.state.value.selectedPackages)
        assertEquals(
            SavedFirewallRules(false, setOf("test.game"), FirewallMode.BLOCK_SELECTED),
            controller.rules.read()
        )
        val reopened = AndroidInternetFirewall(context)
        reopened.restore()
        reopened.resumeSaved()
        assertEquals(FirewallStatus.OFF, reopened.state.value.status)
        assertEquals(setOf("test.game"), reopened.state.value.selectedPackages)
    }

    @Test fun legacyAllowlistAndNewBlocklistKeepOppositeMeanings() = runBlocking {
        DataOutputStream(file.outputStream()).use { output ->
            output.writeInt(1)
            output.writeBoolean(true)
            output.writeInt(1)
            output.writeUTF("test.game")
        }
        val store = FirewallRuleStore(context)
        assertEquals(
            SavedFirewallRules(true, setOf("test.game"), FirewallMode.ALLOW_SELECTED),
            store.read()
        )
        val blocked = SavedFirewallRules(true, setOf("test.game"), FirewallMode.BLOCK_SELECTED)
        store.write(blocked)
        assertEquals(blocked, store.read())
    }

    @Test fun stopUsesExplicitCloseCommandInsteadOfWaitingForDestruction() {
        val controller = AndroidInternetFirewall(context)
        controller.start(setOf("synthetic.allowed"))
        controller.active(controller.generation)
        controller.stop()
        val action = shadowOf(context as android.app.Application).nextStartedService.action
        // start() queued a foreground start first; consume it if necessary.
        val stop = if (action == InternetFirewallService.ACTION_STOP) {
            action
        } else {
            shadowOf(context as android.app.Application).nextStartedService.action
        }
        assertEquals(InternetFirewallService.ACTION_STOP, stop)
        assertEquals(FirewallStatus.STOPPING, controller.state.value.status)
    }

    @Test fun failedLiveReplacementRetainsAppliedRulesAndIgnoresOldReaders() {
        val controller = AndroidInternetFirewall(context)
        controller.start(setOf("synthetic.old"))
        val old = controller.generation
        controller.active(old)
        controller.start(setOf("synthetic.new"))
        assertEquals(FirewallStatus.UPDATING, controller.state.value.status)
        assertEquals(setOf("synthetic.old"), controller.state.value.selectedPackages)
        controller.failed(controller.generation)
        assertEquals(FirewallStatus.ACTIVE, controller.state.value.status)
        assertEquals(setOf("synthetic.old"), controller.state.value.selectedPackages)
        controller.stopped(old)
        assertEquals(FirewallStatus.ACTIVE, controller.state.value.status)
    }
}
