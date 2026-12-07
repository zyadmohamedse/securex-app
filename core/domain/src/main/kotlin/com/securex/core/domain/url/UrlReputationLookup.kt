package com.securex.core.domain.url

import com.securex.core.model.UrlLookupQuota
import com.securex.core.model.UrlReputation
import com.securex.core.model.UrlReputationStatus

/** Optional online evidence. Callers preserve local analysis when the adapter fails. */
interface UrlReputationLookup {
    val configured: Boolean
    suspend fun quota(): UrlLookupQuota?
    suspend fun lookup(url: String): UrlReputation

    object Disabled : UrlReputationLookup {
        override val configured = false
        override suspend fun quota(): UrlLookupQuota? = null
        override suspend fun lookup(url: String) = UrlReputation(UrlReputationStatus.UNAVAILABLE)
    }
}
