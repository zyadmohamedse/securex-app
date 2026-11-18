package com.securex.core.data.health

import android.net.wifi.WifiInfo
import com.securex.core.model.health.WifiSecurityType
import org.junit.Assert.assertEquals
import org.junit.Test

/** Tests integer mapping only; makes no Android API call and does not claim API-31 device coverage. */
class WifiSecurityMappingTest {
    @Test fun knownConstantsAreMappedAndUnknownTypesAbstain() {
        assertEquals(WifiSecurityType.OPEN, mapWifiSecurity(WifiInfo.SECURITY_TYPE_OPEN))
        assertEquals(WifiSecurityType.WEP, mapWifiSecurity(WifiInfo.SECURITY_TYPE_WEP))
        assertEquals(WifiSecurityType.PERSONAL, mapWifiSecurity(WifiInfo.SECURITY_TYPE_PSK))
        assertEquals(WifiSecurityType.ENTERPRISE, mapWifiSecurity(WifiInfo.SECURITY_TYPE_EAP))
        assertEquals(WifiSecurityType.WPA3, mapWifiSecurity(WifiInfo.SECURITY_TYPE_SAE))
        assertEquals(WifiSecurityType.ENHANCED_OPEN, mapWifiSecurity(WifiInfo.SECURITY_TYPE_OWE))
        assertEquals(WifiSecurityType.UNKNOWN, mapWifiSecurity(-999))
    }
}
