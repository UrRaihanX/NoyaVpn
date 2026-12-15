package com.urraihanx.noyavpn.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfigToolsDnsTest {
    @Test
    fun acceptsValidIpv4Resolvers() {
        assertTrue(ConfigTools.isValidDns("1.1.1.1"))
        assertTrue(ConfigTools.isValidDns("8.8.8.8"))
        assertTrue(ConfigTools.isValidDns("149.112.112.112"))
    }

    @Test
    fun acceptsCompressedIpv6Resolvers() {
        assertTrue(ConfigTools.isValidDns("2606:4700:4700::1111"))
        assertTrue(ConfigTools.isValidDns("2001:4860:4860::8888"))
    }

    @Test
    fun rejectsMalformedAddressesAndHostnames() {
        assertFalse(ConfigTools.isValidDns(""))
        assertFalse(ConfigTools.isValidDns("example.com"))
        assertFalse(ConfigTools.isValidDns("256.1.1.1"))
        assertFalse(ConfigTools.isValidDns("0.0.0.0"))
        assertFalse(ConfigTools.isValidDns(":::1"))
        assertFalse(ConfigTools.isValidDns("1::2::3"))
        assertFalse(ConfigTools.isValidDns("1:2:3:4:5:6:7:8:9"))
        assertFalse(ConfigTools.isValidDns("::"))
        assertFalse(ConfigTools.isValidDns("::1"))
    }
}
