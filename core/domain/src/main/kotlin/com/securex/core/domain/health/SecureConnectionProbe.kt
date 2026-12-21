package com.securex.core.domain.health

/** Session-only evidence. Never part of the durable health score or coverage policy. */
enum class SecureConnectionResult {
    VERIFIED,
    CERTIFICATE_REJECTED,
    REDIRECT_RESPONSE,
    UNEXPECTED_RESPONSE,
    UNAVAILABLE,
    NETWORK_CHANGED,
    NO_NETWORK,
    NOT_REQUESTED
}

interface SecureConnectionProbe {
    suspend fun assess(): SecureConnectionResult
}

/** Keep refusal enforced before the adapter is invoked, not just in a UI switch. */
class RunSecureConnectionCheck @javax.inject.Inject constructor(
    private val probe: SecureConnectionProbe
) {
    suspend operator fun invoke(consented: Boolean): SecureConnectionResult =
        if (consented) probe.assess() else SecureConnectionResult.NOT_REQUESTED
}
