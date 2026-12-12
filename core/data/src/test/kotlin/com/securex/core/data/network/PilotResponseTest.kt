package com.securex.core.data.network

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.securex.core.model.UrlReputationStatus
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class PilotResponseTest {
    private val pilot by lazy {
        LocalPilotUrlReputationLookup(ApplicationProvider.getApplicationContext<Context>())
    }

    @Test fun noEnrollmentMeansNoLookup() = runBlocking {
        assertFalse(pilot.configured)
        assertNull(pilot.quota())
        val result = pilot.lookup("https://example.com/")
        assertEquals(UrlReputationStatus.UNAVAILABLE, result.status)
    }

    @Test fun contradictoryOrFailedResponsesCannotClearALink() {
        val body = JSONObject().put("status", "no_match")
        assertEquals(UrlReputationStatus.NO_MATCH, pilot.parseResponse(200, body).status)
        body.put("threat_types", JSONArray().put("SOCIAL_ENGINEERING"))
        assertEquals(UrlReputationStatus.UNAVAILABLE, pilot.parseResponse(200, body).status)
        body.put("status", "match")
        assertEquals(UrlReputationStatus.MATCH, pilot.parseResponse(200, body).status)
        body.put("status", "limit_reached")
        val quota = JSONObject().put("limit", 5).put("remaining", 0).put("reset_at", 100L)
        body.put("quota", quota)
        val limited = pilot.parseResponse(429, body)
        assertEquals(UrlReputationStatus.LIMIT_REACHED, limited.status)
        assertEquals(0, limited.quota?.remaining)
        quota.put("remaining", 6)
        assertNull(pilot.parseResponse(429, body).quota)
        for (code in listOf(301, 401, 403, 500)) {
            val result = pilot.parseResponse(code, body)
            assertEquals(UrlReputationStatus.UNAVAILABLE, result.status)
            assertNull(result.quota)
        }
        assertEquals(UrlReputationStatus.UNAVAILABLE, pilot.parseResponse(200, null).status)
    }
}
