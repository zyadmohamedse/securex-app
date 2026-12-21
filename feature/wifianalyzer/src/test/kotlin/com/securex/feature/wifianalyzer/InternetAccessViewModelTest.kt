package com.securex.feature.wifianalyzer

import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.testing.FakeInternetFirewall
import com.securex.core.testing.MainDispatcherRule
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class InternetAccessViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun blockingOneAppFromTrafficSavesJustThatAppBeforeRequestingActivation() = runTest {
        val fake = FakeInternetFirewall().apply {
            apps =
                listOf(FirewallApp("a", "Alpha"), FirewallApp("b", "Beta"))
        }
        val model = InternetAccessViewModel(fake)
        model.load()
        advanceUntilIdle()
        var prompts = 0
        model.blockApp("missing") { prompts++ }
        model.blockApp("a") { prompts++ }
        advanceUntilIdle()
        assertEquals(1, prompts)
        assertEquals(0, fake.starts)
        assertEquals(FirewallMode.BLOCK_SELECTED, fake.state.value.mode)
        assertEquals(setOf("a"), fake.state.value.selectedPackages)
        fake.failure = IllegalStateException()
        model.blockApp("b") { prompts++ }
        advanceUntilIdle()
        assertEquals(1, prompts)
        assertTrue(model.ui.value.saveFailed)
    }

    @Test fun undoRestoresSavedRulesWithoutStartingOrOverwritingTheVpn() = runTest {
        val fake = FakeInternetFirewall().apply {
            apps = listOf(FirewallApp("a", "Alpha"), FirewallApp("b", "Beta"))
        }
        val model = InternetAccessViewModel(fake)
        model.load()
        advanceUntilIdle()
        model.select("a", true)
        model.save()
        advanceUntilIdle()
        val saved = fake.state.value
        model.changeMode()
        model.select("b", true)
        assertTrue(model.ui.value.hasDraft(saved))
        model.start()
        model.blockApp("b") { error("Must not replace the draft") }
        advanceUntilIdle()
        assertEquals(0, fake.starts)
        assertEquals(saved, fake.state.value)
        model.discardDraft()
        assertFalse(model.ui.value.hasDraft(saved))
        assertEquals(setOf("a"), model.ui.value.selection)
        assertEquals(saved.mode, model.ui.value.mode)
        assertEquals(saved, fake.state.value)
    }

    @Test fun modeSwitchClearsDraftAndRequiresAnExplicitBlockedApp() = runTest {
        val fake = FakeInternetFirewall().apply {
            apps = listOf(FirewallApp("test.game", "Game"))
        }
        val model = InternetAccessViewModel(fake)
        model.load()
        advanceUntilIdle()
        model.select("test.game", true)
        model.changeMode()
        assertTrue(model.ui.value.selection.isEmpty())
        model.save()
        advanceUntilIdle()
        model.start()
        assertEquals(0, fake.starts)
        model.select("test.game", true)
        model.save()
        advanceUntilIdle()
        assertEquals(FirewallStatus.OFF, fake.state.value.status)
        model.start()
        assertEquals(FirewallMode.BLOCK_SELECTED, fake.state.value.mode)
        assertEquals(setOf("test.game"), fake.state.value.selectedPackages)
    }

    @Test fun filtersFollowEffectiveAccessInBothModes() {
        for (mode in FirewallMode.entries) {
            val state = InternetAccessState(
                apps = listOf(FirewallApp("a", "Alpha"), FirewallApp("b", "Beta")),
                selection = setOf("a"),
                mode = mode,
                loaded = true
            )
            val allowList = mode == FirewallMode.ALLOW_SELECTED
            val selected = state.copy(filter = state.selectedFilter)
            assertEquals("a", selected.matching.single().packageName)
            val allowed = state.copy(filter = InternetAppFilter.ALLOWED)
            val blocked = state.copy(filter = InternetAppFilter.BLOCKED)
            assertEquals(if (allowList) "a" else "b", allowed.matching.single().packageName)
            assertEquals(if (allowList) "b" else "a", blocked.matching.single().packageName)
            assertTrue(blocked.copy(query = allowed.matching.single().label).matching.isEmpty())
        }
    }

    @Test fun lastActiveBlockNeedsStopAndFailedSavesPreserveTheDraft() = runTest {
        val fake = FakeInternetFirewall().apply {
            apps = listOf(FirewallApp("a", "Alpha"))
            state.value = state.value.copy(
                selectedPackages = setOf("a"),
                mode = FirewallMode.BLOCK_SELECTED,
                status = FirewallStatus.ACTIVE
            )
        }
        val model = InternetAccessViewModel(fake)
        model.load()
        advanceUntilIdle()
        model.select("a", false)
        model.save()
        advanceUntilIdle()
        assertEquals(setOf("a"), fake.state.value.selectedPackages)
        assertEquals(0, fake.stops)
        fake.state.value = fake.state.value.copy(status = FirewallStatus.OFF)
        fake.failure = IllegalStateException()
        model.save()
        advanceUntilIdle()
        assertTrue(model.ui.value.saveFailed)
        assertTrue(model.ui.value.canSave(fake.state.value))
        assertEquals(setOf("a"), fake.state.value.selectedPackages)
        fake.failure = null
        model.save()
        advanceUntilIdle()
        assertTrue(fake.state.value.selectedPackages.isEmpty())
        assertFalse(model.ui.value.saveFailed)
        assertFalse(model.canActivate)
        assertEquals(0, fake.starts)
    }

    @Test fun delayedActivationCannotStartTwice() = runTest {
        val fake = FakeInternetFirewall()
        val model = InternetAccessViewModel(fake)
        model.load()
        advanceUntilIdle()
        model.start()
        model.start()
        fake.state.value = fake.state.value.copy(status = FirewallStatus.ACTIVE)
        model.start()
        assertEquals(1, fake.starts)
    }

    @Test fun filtersShowDraftRulesAndResetPagingWithoutApplyingThem() = runTest {
        val fake = FakeInternetFirewall().apply {
            apps = listOf(FirewallApp("a", "Alpha"), FirewallApp("b", "Beta"))
        }
        val model = InternetAccessViewModel(fake)
        model.load()
        advanceUntilIdle()
        model.select("a", true)
        model.filter(InternetAppFilter.ALLOWED)
        assertEquals(listOf("a"), model.ui.value.matching.map { it.packageName })
        model.filter(InternetAppFilter.BLOCKED)
        assertEquals(listOf("b"), model.ui.value.matching.map { it.packageName })
        assertEquals(20, model.ui.value.limit)
        assertEquals(0, fake.starts)
        model.filter(InternetAppFilter.ALL)
        assertEquals(2, model.ui.value.matching.size)
    }

    @Test fun pagesStartAt20AndExpandBy10WithoutChangingSelection() = runTest {
        val fake = FakeInternetFirewall().apply {
            apps = (1..45).map { FirewallApp("test.$it", "App $it") }
        }
        val model = InternetAccessViewModel(fake)
        model.load()
        advanceUntilIdle()
        assertEquals(20, model.ui.value.limit)
        model.select("test.40", true)
        model.more()
        assertEquals(30, model.ui.value.limit)
        model.more()
        assertEquals(40, model.ui.value.limit)
        model.more()
        assertEquals(45, model.ui.value.limit)
        assertEquals(setOf("test.40"), model.ui.value.selection)
        model.search("App 4")
        assertEquals(20, model.ui.value.limit)
        assertEquals(setOf("test.40"), model.ui.value.selection)
        model.select("not.loaded", true)
        assertEquals(setOf("test.40"), model.ui.value.selection)
    }

    @Test fun loadingFailureAndDeniedConsentDoNotStartFirewall() = runTest {
        val fake = FakeInternetFirewall().apply { failure = IllegalStateException() }
        val model = InternetAccessViewModel(fake)
        model.load()
        advanceUntilIdle()
        assertTrue(model.ui.value.failed)
        model.start()
        model.consentDenied()
        assertEquals(0, fake.starts)
        assertTrue(model.ui.value.consentFailed)
        fake.failure = null
        model.load()
        advanceUntilIdle()
        assertFalse(model.ui.value.failed)
        model.start()
        assertEquals(emptySet<String>(), fake.state.value.selectedPackages)
        assertEquals(FirewallStatus.STARTING, fake.state.value.status)
    }

    @Test fun startupGuardsEditsAndActiveChangesApplyWithoutStopping() = runTest {
        val fake = FakeInternetFirewall().apply { apps = listOf(FirewallApp("a", "A")) }
        val model = InternetAccessViewModel(fake)
        model.load()
        advanceUntilIdle()
        model.start()
        model.select("a", true)
        assertTrue(model.ui.value.selection.isEmpty())
        fake.state.value = fake.state.value.copy(status = FirewallStatus.ACTIVE)
        advanceUntilIdle()
        model.select("a", true)
        assertEquals(setOf("a"), model.ui.value.selection)
        assertEquals(1, fake.starts)
        assertEquals(emptySet<String>(), fake.state.value.selectedPackages)
        model.save()
        advanceUntilIdle()
        assertEquals(setOf("a"), fake.state.value.selectedPackages)
        assertEquals(FirewallStatus.ACTIVE, fake.state.value.status)
        assertEquals(0, fake.stops)
        model.stop()
        assertEquals(1, fake.stops)
    }

    @Test fun searchUsesBothLocalizedLabelsAndPackageFallback() = runTest {
        val fake = FakeInternetFirewall().apply {
            apps =
                listOf(FirewallApp("com.facebook.katana", "فيسبوك", listOf("Facebook", "فيسبوك")))
        }
        val model = InternetAccessViewModel(fake)
        model.load()
        advanceUntilIdle()
        for (query in listOf("facebook", "فيسبوك", "FACEBOOK", "katana")) {
            model.search(query)
            assertEquals(1, model.ui.value.matching.size)
        }
        model.search("absent")
        assertTrue(model.ui.value.matching.isEmpty())
    }

    @Test fun cancellationIsNotReportedAsLoadFailure() = runTest {
        val fake = FakeInternetFirewall().apply { failure = CancellationException() }
        val model = InternetAccessViewModel(fake)
        model.load()
        advanceUntilIdle()
        assertFalse(model.ui.value.failed)
        assertFalse(model.ui.value.loading)
        assertEquals(0, fake.starts)
    }
}
