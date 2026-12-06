package com.miku.ray.handler

import com.miku.ray.AppConfig
import com.miku.ray.dto.entities.ProfileItem
import com.miku.ray.enums.EConfigType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CertificateFingerprintManagerTest {

    @Test
    fun fallsBackToServerDomainWhenSniIsBlank() {
        val profile = ProfileItem.create(EConfigType.VLESS).apply {
            server = "example.com"
            serverPort = "8443"
            security = AppConfig.TLS
            sni = "   "
        }

        val req = CertificateFingerprintManager.buildRequest(profile) { "93.184.216.34" }

        assertEquals("93.184.216.34", req?.address)
        assertEquals(8443, req?.port)
        assertEquals("example.com", req?.serverName)
    }

    @Test
    fun trimsExplicitSniAndOmitsPureIpServerName() {
        val withSni = ProfileItem.create(EConfigType.HYSTERIA2).apply {
            server = "1.2.3.4"
            serverPort = ""
            sni = "  sni.example.org  "
        }
        val reqWithSni = CertificateFingerprintManager.buildRequest(withSni) { it }
        assertEquals(AppConfig.DEFAULT_PORT, reqWithSni?.port)
        assertEquals("sni.example.org", reqWithSni?.serverName)

        val ipOnly = ProfileItem.create(EConfigType.HYSTERIA2).apply {
            server = "1.2.3.4"
            serverPort = "443"
        }
        val reqIpOnly = CertificateFingerprintManager.buildRequest(ipOnly) { it }
        assertNull(reqIpOnly?.serverName)
    }

    @Test
    fun rejectsOutOfRangeOrNonNumericPort() {
        val badPort = ProfileItem.create(EConfigType.VLESS).apply {
            server = "example.com"
            serverPort = "70000"
            security = AppConfig.TLS
        }
        assertNull(CertificateFingerprintManager.buildRequest(badPort) { it })

        val invalidPort = ProfileItem.create(EConfigType.VLESS).apply {
            server = "example.com"
            serverPort = "abc"
            security = AppConfig.TLS
        }
        assertNull(CertificateFingerprintManager.buildRequest(invalidPort) { it })
    }
}
