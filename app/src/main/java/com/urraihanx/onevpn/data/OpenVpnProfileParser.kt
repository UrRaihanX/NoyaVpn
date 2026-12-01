package com.urraihanx.onevpn.data

data class OpenVpnEndpoint(val host: String, val port: Int, val protocol: String)

object OpenVpnProfileParser {
    fun parse(profile: String): List<OpenVpnEndpoint> {
        var protocol = "udp"
        val endpoints = mutableListOf<OpenVpnEndpoint>()
        profile.lineSequence().forEach { raw ->
            val line = raw.substringBefore('#').substringBefore(';').trim()
            if (line.isEmpty()) return@forEach
            val parts = line.split(Regex("\\s+"))
            when (parts.firstOrNull()?.lowercase()) {
                "proto" -> {
                    protocol = when (parts.getOrNull(1)?.lowercase()) {
                        "tcp", "tcp-client", "tcp4", "tcp6" -> "tcp"
                        "udp", "udp4", "udp6" -> "udp"
                        else -> protocol
                    }
                }
                "remote" -> {
                    val host = parts.getOrNull(1)?.trim('"') ?: return@forEach
                    val port = parts.getOrNull(2)?.toIntOrNull() ?: 1194
                    if (host.isNotBlank() && port in 1..65535) {
                        val explicitProto = parts.getOrNull(4)?.lowercase()
                        val selectedProtocol = when (explicitProto) {
                            "tcp", "tcp-client", "tcp4", "tcp6" -> "tcp"
                            "udp", "udp4", "udp6" -> "udp"
                            else -> protocol
                        }
                        endpoints += OpenVpnEndpoint(host, port, selectedProtocol)
                    }
                }
            }
        }
        return endpoints.distinct()
    }
}
