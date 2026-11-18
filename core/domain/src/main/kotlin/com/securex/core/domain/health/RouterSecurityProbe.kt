package com.securex.core.domain.health

enum class RouterService { TELNET, FTP, HTTP, SSH, UPNP }

enum class RouterServiceResult {
    SERVICE_RESPONDED,
    HTTPS_REDIRECT,
    NOT_REACHABLE,
    CONNECTION_REFUSED,
    UNCONFIRMED,
    NOT_APPLICABLE,
    NETWORK_CHANGED,
    NOT_REQUESTED,
    NOT_AUTHORIZED
}

data class RouterServiceCheck(val service: RouterService, val result: RouterServiceResult)

/** One default Wi-Fi gateway only, no inventory, credentials or durable identity. */
interface RouterSecurityProbe {
    fun authorizeCurrentNetwork()
    fun revokeAuthorization()
    suspend fun assess(
        onChecking: (RouterService) -> Unit,
        onResult: (RouterServiceCheck) -> Unit
    ): List<RouterServiceCheck>
}

class RunRouterSecurityCheck @javax.inject.Inject constructor(
    private val probe: RouterSecurityProbe
) {
    fun authorizeCurrentNetwork() = probe.authorizeCurrentNetwork()
    fun revokeAuthorization() = probe.revokeAuthorization()
    suspend operator fun invoke(
        authorized: Boolean,
        onChecking: (RouterService) -> Unit,
        onResult: (RouterServiceCheck) -> Unit
    ): List<RouterServiceCheck> = if (authorized) {
        probe.assess(onChecking, onResult)
    } else {
        RouterService.entries.map { RouterServiceCheck(it, RouterServiceResult.NOT_REQUESTED) }
    }
}
