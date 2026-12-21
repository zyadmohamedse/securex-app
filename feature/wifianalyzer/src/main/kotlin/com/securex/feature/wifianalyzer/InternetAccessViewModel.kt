package com.securex.feature.wifianalyzer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securex.core.domain.network.FirewallApp
import com.securex.core.domain.network.FirewallMode
import com.securex.core.domain.network.FirewallState
import com.securex.core.domain.network.FirewallStatus
import com.securex.core.domain.network.InternetFirewall
import com.securex.core.domain.network.expandedAppLimit
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class InternetAppFilter { ALL, ALLOWED, BLOCKED }

internal data class InternetAccessState(
    val apps: List<FirewallApp> = emptyList(),
    val selection: Set<String> = emptySet(),
    val loading: Boolean = false,
    val loaded: Boolean = false,
    val failed: Boolean = false,
    val consentFailed: Boolean = false,
    val query: String = "",
    val limit: Int = 20,
    val filter: InternetAppFilter = InternetAppFilter.ALL,
    val mode: FirewallMode = FirewallMode.ALLOW_SELECTED,
    val saving: Boolean = false,
    val saveFailed: Boolean = false,
    val restored: Boolean = false
) {
    fun hasDraft(saved: FirewallState): Boolean =
        loaded && (selection != saved.selectedPackages || mode != saved.mode)

    val blocksSelection: Boolean get() = mode == FirewallMode.BLOCK_SELECTED
    val canStart: Boolean get() = !blocksSelection || selection.isNotEmpty()
    val selectedFilter: InternetAppFilter
        get() = if (blocksSelection) InternetAppFilter.BLOCKED else InternetAppFilter.ALLOWED

    fun canSave(saved: FirewallState): Boolean {
        if (!hasDraft(saved) || loading || saving || failed) return false
        return when (saved.status) {
            FirewallStatus.OFF, FirewallStatus.FAILED -> true
            FirewallStatus.ACTIVE -> mode == saved.mode && canStart
            else -> false
        }
    }

    fun allows(packageName: String): Boolean = (packageName in selection) != blocksSelection

    val matching: List<FirewallApp>
        get() {
            val term = query.trim()
            return apps.filter { app ->
                val included = when (filter) {
                    InternetAppFilter.ALL -> true
                    InternetAppFilter.ALLOWED -> allows(app.packageName)
                    InternetAppFilter.BLOCKED -> !allows(app.packageName)
                }
                if (!included) return@filter false
                term.isEmpty() || app.label.contains(term, ignoreCase = true) ||
                    app.packageName.contains(term, ignoreCase = true) ||
                    app.searchLabels.any { it.contains(term, ignoreCase = true) }
            }
        }
}

@HiltViewModel
class InternetAccessViewModel @Inject constructor(private val firewall: InternetFirewall) :
    ViewModel() {
    val firewallState = firewall.state

    fun watchBlocked(packageName: String) = firewall.watchBlocked(packageName)
    private val mutableUi = MutableStateFlow(InternetAccessState())
    internal val ui = mutableUi.asStateFlow()

    internal fun restore() {
        viewModelScope.launch {
            try {
                firewall.restore()
                mutableUi.value = ui.value.copy(restored = true)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableUi.value = ui.value.copy(failed = true)
            }
        }
    }

    internal fun load() {
        if (ui.value.loading || ui.value.saving) return
        mutableUi.value = ui.value.copy(loading = true, failed = false)
        viewModelScope.launch {
            try {
                firewall.restore()
                val apps = firewall.visibleApps()
                mutableUi.value = ui.value.copy(
                    apps = apps,
                    mode = firewallState.value.mode,
                    selection = firewallState.value.selectedPackages,
                    loaded = true,
                    restored = true,
                    loading = false,
                    failed = false
                )
            } catch (cancelled: CancellationException) {
                mutableUi.value = ui.value.copy(loading = false)
                throw cancelled
            } catch (_: Exception) {
                mutableUi.value = ui.value.copy(loading = false, failed = true)
            }
        }
    }

    internal fun select(packageName: String, allow: Boolean) {
        if (!ui.value.loaded || ui.value.loading || ui.value.failed || ui.value.saving ||
            firewallState.value.status == FirewallStatus.STARTING ||
            firewallState.value.status == FirewallStatus.UPDATING ||
            firewallState.value.status == FirewallStatus.STOPPING ||
            ui.value.apps.none { it.packageName == packageName }
        ) {
            return
        }
        mutableUi.value = ui.value.copy(
            selection = if (allow) {
                ui.value.selection + packageName
            } else {
                ui.value.selection -
                    packageName
            }
        )
    }

    internal fun discardDraft() {
        val current = ui.value
        val saved = firewallState.value
        if (current.saving || current.loading || !current.hasDraft(saved)) return
        mutableUi.value = current.copy(
            selection = saved.selectedPackages,
            mode = saved.mode,
            filter = InternetAppFilter.ALL,
            saveFailed = false
        )
    }

    internal fun changeMode() {
        if (!ui.value.loaded || ui.value.loading || ui.value.failed || ui.value.saving ||
            firewallState.value.status !in setOf(FirewallStatus.OFF, FirewallStatus.FAILED)
        ) {
            return
        }
        val current = ui.value
        val mode = if (current.blocksSelection) {
            FirewallMode.ALLOW_SELECTED
        } else {
            FirewallMode.BLOCK_SELECTED
        }
        mutableUi.value = current.copy(
            mode = mode,
            selection = emptySet(),
            filter = InternetAppFilter.ALL,
            limit = 20,
            saveFailed = false
        )
    }

    internal fun search(query: String) {
        mutableUi.value = ui.value.copy(query = query.take(100), limit = 20)
    }

    internal fun more() {
        mutableUi.value =
            ui.value.copy(limit = expandedAppLimit(ui.value.limit, ui.value.matching.size))
    }

    internal fun filter(filter: InternetAppFilter) {
        mutableUi.value = ui.value.copy(filter = filter, limit = 20)
    }

    internal fun start() {
        val saved = firewallState.value
        if (!canActivate) return
        mutableUi.value = ui.value.copy(consentFailed = false)
        firewall.start(saved.selectedPackages, saved.mode)
    }

    internal val canActivate: Boolean
        get() = ui.value.restored && !ui.value.saving && !ui.value.hasDraft(firewallState.value) &&
            firewallState.value.let {
                (it.status == FirewallStatus.OFF || it.status == FirewallStatus.FAILED) &&
                    (it.mode == FirewallMode.ALLOW_SELECTED || it.selectedPackages.isNotEmpty())
            }

    internal fun save() {
        val draft = ui.value
        if (!draft.canSave(firewallState.value)) return
        mutableUi.value = draft.copy(saving = true, saveFailed = false)
        viewModelScope.launch {
            try {
                firewall.saveRules(draft.selection, draft.mode)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableUi.value = ui.value.copy(saveFailed = true)
            } finally {
                mutableUi.value = ui.value.copy(saving = false)
            }
        }
    }

    internal fun blockApp(packageName: String, onActivationNeeded: () -> Unit) {
        val ui = mutableUi.value
        val saved = firewallState.value
        if (!ui.loaded || ui.loading || ui.saving || ui.failed || ui.hasDraft(saved) ||
            ui.apps.none { it.packageName == packageName }
        ) {
            return
        }
        if (saved.status !in
            setOf(FirewallStatus.ACTIVE, FirewallStatus.OFF, FirewallStatus.FAILED)
        ) {
            return
        }
        val active = saved.status == FirewallStatus.ACTIVE
        val mode = if (!active &&
            saved.selectedPackages.isEmpty()
        ) {
            FirewallMode.BLOCK_SELECTED
        } else {
            saved.mode
        }
        val packages = if (mode == FirewallMode.BLOCK_SELECTED) {
            saved.selectedPackages + packageName
        } else {
            saved.selectedPackages - packageName
        }
        mutableUi.value = ui.copy(saving = true, saveFailed = false, consentFailed = false)
        viewModelScope.launch {
            try {
                firewall.saveRules(packages, mode)
                mutableUi.value = mutableUi.value.copy(selection = packages, mode = mode)
                if (!active) onActivationNeeded()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableUi.value = mutableUi.value.copy(saveFailed = true)
            } finally {
                mutableUi.value = mutableUi.value.copy(saving = false)
            }
        }
    }

    internal fun consentDenied() {
        mutableUi.value = ui.value.copy(consentFailed = true)
    }

    internal fun stop() = firewall.stop()
}
