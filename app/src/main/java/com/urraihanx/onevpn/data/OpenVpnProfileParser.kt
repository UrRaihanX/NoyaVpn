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
                "proto" -> protocol = normalizeProtocol(parts.getOrNull(1)) ?: protocol
                "remote" -> {
                    val host = parts.getOrNull(1)?.trim('"')?.removePrefix("[")?.removeSuffix("]") ?: return@forEach
                    if (host.isBlank()) return@forEach

                    // OpenVPN allows: remote host [port] [proto]. If the port is
                    // omitted, a protocol token may occupy the third position.
                    val third = parts.getOrNull(2)
                    val parsedPort = third?.toIntOrNull()
                    val port: Int
                    val remoteProtocol: String
                    when {
                        third == null -> {
                            port = 1194
                            remoteProtocol = protocol
                        }
                        parsedPort != null -> {
                            port = parsedPort
                            remoteProtocol = normalizeProtocol(parts.getOrNull(3)) ?: protocol
                        }
                        normalizeProtocol(third) != null -> {
                            port = 1194
                            remoteProtocol = normalizeProtocol(third) ?: protocol
                        }
                        else -> return@forEach
                    }
                    if (port in 1..65535) {
                        endpoints += OpenVpnEndpoint(host, port, remoteProtocol)
                    }
                }
            }
        }
        return endpoints.distinct()
    }

    private fun normalizeProtocol(value: String?): String? = when (value?.lowercase()) {
        "tcp", "tcp-client", "tcp4", "tcp6" -> "tcp"
        "udp", "udp4", "udp6" -> "udp"
        else -> null
    }
}
