package com.urraihanx.noyavpn.vpn

import com.urraihanx.noyavpn.data.Server
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Proprietary-safe OpenVPN adapter boundary.
 *
 * The upstream OneVPN implementation depends on the GPL-licensed ics-openvpn
 * library. It is intentionally not copied into this project. Until a
 * separately licensed OpenVPN backend is integrated, this adapter fails
 * explicitly rather than pretending that a VPN tunnel is connected.
 */
class OpenVpnEngine(context: android.content.Context) : VpnEngine {
    private val _events = MutableSharedFlow<EngineEvent>(extraBufferCapacity = 8)
    override val events = _events.asSharedFlow()

    override fun start(
        server: Server,
        config: String,
        username: String,
        password: String,
        options: TunnelOptions,
    ) {
        _events.tryEmit(
            EngineEvent.Failure(
                "OpenVPN backend is not integrated in this build. WireGuard servers can still be used.",
                ErrorKind.OTHER,
            ),
        )
    }

    override fun stop() {
        _events.tryEmit(EngineEvent.StageChanged(Stage.IDLE, intended = true))
    }
}
