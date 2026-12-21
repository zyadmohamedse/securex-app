package com.securex.core.data.health

import android.system.ErrnoException
import android.system.OsConstants
import com.securex.core.domain.health.RouterService
import com.securex.core.domain.health.RouterServiceResult
import com.securex.core.domain.health.SecureConnectionResult
import java.net.ConnectException
import java.net.InetAddress
import java.security.cert.CertificateException
import javax.net.ssl.SSLHandshakeException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkActiveProbeTest {
    @Test fun sshAndUpnpNeedRecognizedProtocolEvidence() {
        assertEquals(
            RouterServiceResult.SERVICE_RESPONDED,
            banner(RouterService.SSH, "SSH-2.0-test\r\n")
        )
        assertEquals(
            RouterServiceResult.UNCONFIRMED,
            banner(RouterService.SSH, "220 FTP server\r\n")
        )
        val response = "HTTP/1.1 200 OK\r\nST: upnp:rootdevice\r\n" +
            "USN: uuid:synthetic::upnp:rootdevice\r\n\r\n"
        assertEquals(
            RouterServiceResult.SERVICE_RESPONDED,
            classifyUpnpResponse(response.toByteArray())
        )
        assertEquals(
            RouterServiceResult.UNCONFIRMED,
            classifyUpnpResponse("HTTP/1.1 200 OK\r\n".toByteArray())
        )
        assertEquals(RouterServiceResult.UNCONFIRMED, classifyUpnpResponse(ByteArray(1025)))
        assertEquals(
            RouterServiceResult.UNCONFIRMED,
            classifyUpnpResponse(response.replace("200 OK", "500 Error").toByteArray())
        )
    }

    @Test fun onlyRfc1918Ipv4GatewayAddressesAreEligible() {
        for (address in listOf(
            "10.0.0.1",
            "172.16.0.1",
            "172.31.255.254",
            "192.168.1.1"
        )) {
            assertTrue(isPrivateGateway(InetAddress.getByName(address)))
        }
        for (address in listOf(
            "172.15.0.1",
            "172.32.0.1",
            "127.0.0.1",
            "169.254.1.1",
            "8.8.8.8",
            "224.0.0.1",
            "::1",
            "fd00::1"
        )) {
            assertFalse(isPrivateGateway(InetAddress.getByName(address)))
        }
    }

    @Test fun portNumberOrAnArbitraryBannerCannotConfirmAService() {
        assertEquals(RouterServiceResult.UNCONFIRMED, banner(RouterService.FTP, "220 hello\r\n"))
        assertEquals(RouterServiceResult.UNCONFIRMED, banner(RouterService.TELNET, "login: "))
        assertEquals(RouterServiceResult.UNCONFIRMED, banner(RouterService.HTTP, "SSH-2.0-example"))
        assertEquals(RouterServiceResult.UNCONFIRMED, banner(RouterService.HTTP, "HTTP/1.1 nope"))
        assertEquals(
            RouterServiceResult.UNCONFIRMED,
            classifyGatewayBanner(RouterService.FTP, ByteArray(513))
        )
    }

    @Test fun protocolEvidenceIsNarrowAndHttpsRedirectIsSeparate() {
        assertEquals(
            RouterServiceResult.SERVICE_RESPONDED,
            banner(RouterService.FTP, "220 FTP server\r\n")
        )
        assertEquals(
            RouterServiceResult.SERVICE_RESPONDED,
            classifyGatewayBanner(RouterService.TELNET, byteArrayOf(255.toByte(), 251.toByte(), 1))
        )
        assertEquals(
            RouterServiceResult.SERVICE_RESPONDED,
            banner(RouterService.HTTP, "HTTP/1.1 200 OK\r\n\r\n")
        )
        assertEquals(
            RouterServiceResult.HTTPS_REDIRECT,
            banner(
                RouterService.HTTP,
                "HTTP/1.1 301 Moved\r\nLocation: https://example.invalid/\r\n\r\n"
            )
        )
    }

    @Test fun onlyExpectedHttpsResponseCanVerifyTheTest() {
        assertEquals(SecureConnectionResult.VERIFIED, classifySecureResponse(204))
        for (status in listOf(301, 302, 303, 307, 308)) {
            assertEquals(SecureConnectionResult.REDIRECT_RESPONSE, classifySecureResponse(status))
        }
        for (status in listOf(200, 300, 304, 403, 500)) {
            assertEquals(
                SecureConnectionResult.UNEXPECTED_RESPONSE,
                classifySecureResponse(status)
            )
        }
    }

    @Test fun genericHandshakeFailureIsNotAnInterceptionFinding() {
        assertEquals(
            SecureConnectionResult.UNAVAILABLE,
            classifyHandshakeFailure(SSLHandshakeException("synthetic"))
        )
        val rejected = SSLHandshakeException("synthetic").apply {
            initCause(CertificateException())
        }
        assertEquals(
            SecureConnectionResult.CERTIFICATE_REJECTED,
            classifyHandshakeFailure(rejected)
        )
    }

    private fun banner(service: RouterService, text: String) =
        classifyGatewayBanner(service, text.toByteArray(Charsets.US_ASCII))
}
