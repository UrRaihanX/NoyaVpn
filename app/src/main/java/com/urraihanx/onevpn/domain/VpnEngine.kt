package com.urraihanx.onevpn.domain

/**
 * Adapter contract for a real OpenVPN Android native core.
 * Do not set UI state to CONNECTED until the native engine emits a connected event.
 */
interface VpnEngine {
    suspend fun connect(profileText: String)
    suspend fun disconnect()
}

class NativeEngineNotConfigured : VpnEngine {
    override suspend fun connect(profileText: String) {
        require(profileText.contains("remote ")) { "Invalid OpenVPN profile: no remote endpoint" }
        error("OpenVPN native core is not packaged. VPN connection is unavailable in this build.")
    }
    override suspend fun disconnect() = Unit
}
