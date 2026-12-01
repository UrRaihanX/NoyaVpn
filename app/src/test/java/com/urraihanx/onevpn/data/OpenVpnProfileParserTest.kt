package com.urraihanx.onevpn.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OpenVpnProfileParserTest {
    @Test fun parsesTcpRemote() {
        val parsed = OpenVpnProfileParser.parse("client\nproto tcp-client\nremote vpn.example.com 443\n")
        assertEquals("vpn.example.com", parsed.single().host)
        assertEquals(443, parsed.single().port)
        assertEquals("tcp", parsed.single().protocol)
    }

    @Test fun parsesUdpRemoteButDoesNotPretendItIsTcp() {
        val parsed = OpenVpnProfileParser.parse("proto udp\nremote vpn.example.com 1194\n")
        assertEquals("udp", parsed.single().protocol)
    }

    @Test fun parsesMultipleRemoteLines() {
        val parsed = OpenVpnProfileParser.parse("proto tcp\nremote a.example 443\nremote b.example 443\n")
        assertEquals(2, parsed.size)
    }

    @Test fun parsesRemoteWithoutPortButWithProtocol() {
        val parsed = OpenVpnProfileParser.parse("remote vpn.example.com tcp-client\n")
        assertEquals(OpenVpnEndpoint("vpn.example.com", 1194, "tcp"), parsed.single())
    }

    @Test fun skipsExplicitMalformedOrOutOfRangePorts() {
        val parsed = OpenVpnProfileParser.parse(
            "remote bad.example nope tcp\nremote zero.example 0\nremote huge.example 65536\n"
        )
        assertEquals(emptyList<OpenVpnEndpoint>(), parsed)
    }

    @Test fun ignoresCommentsAndInvalidLines() {
        assertNull(OpenVpnProfileParser.parse("# remote comment\nremote\n").firstOrNull())
    }
}
