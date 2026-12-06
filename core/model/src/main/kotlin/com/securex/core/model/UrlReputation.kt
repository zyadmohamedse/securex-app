package com.securex.core.model

enum class UrlReputationStatus { MATCH, NO_MATCH, LIMIT_REACHED, UNAVAILABLE }

data class UrlLookupQuota(val limit: Int, val remaining: Int, val resetEpochSeconds: Long)

data class UrlReputation(val status: UrlReputationStatus, val quota: UrlLookupQuota? = null)
