package com.urraihanx.noyavpn.vpn

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import com.urraihanx.noyavpn.data.Server
import de.blinkt.openvpn.api.IOpenVPNAPIService
import de.blinkt.openvpn.api.IOpenVPNStatusCallback
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * OpenVPN adapter using the separately installed OpenVPN for Android app.
 * NoyaVPN only uses its documented Apache-2.0 remote API and does not bundle
 * or link the GPL-licensed OpenVPN engine.
 */
class OpenVpnEngine(context: Context) : VpnEngine {
    private val app = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val _events = MutableSharedFlow<EngineEvent>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val events: SharedFlow<EngineEvent> = _events.asSharedFlow()

    private var api: IOpenVPNAPIService? = null
    private var isBinding = false
    private var awaitingPermissionReturn = false
    private var pendingConfig: String? = null
    private var started = false
    private val connectionTimeout = Runnable {
        if (started) {
            runCatching { api?.disconnect() }
            started = false
            emitFailure("OpenVPN connection timed out.")
            emitStage(Stage.IDLE, "", intended = true)
        }
    }

    private val callback = object : IOpenVPNStatusCallback.Stub() {
        override fun newStatus(uuid: String?, state: String?, message: String?, level: String?) {
            main.post { handleStatus(state.orEmpty(), message.orEmpty(), level.orEmpty()) }
        }
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            api = IOpenVPNAPIService.Stub.asInterface(binder)
            isBinding = false
            continuePendingStart()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            api = null
            isBinding = false
            if (started) {
                emitFailure("OpenVPN for Android disconnected unexpectedly.")
                emitStage(Stage.IDLE, "", intended = false)
                started = false
            }
        }
    }

    override fun start(
        server: Server,
        config: String,
        username: String,
        password: String,
        options: TunnelOptions,
    ) {
        if (options.splitActive) {
            throw IllegalArgumentException(
                "Per-app split tunneling is not supported by the external OpenVPN provider. Turn it off or use WireGuard.",
            )
        }
        pendingConfig = prepareConfig(config, username, password, options.dns)
        started = false
        awaitingPermissionReturn = false
        emitStage(Stage.PREPARING, "Opening OpenVPN provider")
        bindProvider()
    }

    /** Called by the host Activity after returning from an OpenVPN permission screen. */
    fun resumePendingStart() {
        main.post {
            if (pendingConfig == null) return@post
            awaitingPermissionReturn = false
            if (api != null) continuePendingStart() else bindProvider()
        }
    }

    private fun bindProvider() {
        if (api != null || isBinding) return
        if (!isProviderInstalled()) {
            failAndReset("Install OpenVPN for Android to connect to .ovpn servers. NoyaVPN does not include the OpenVPN engine.")
            return
        }
        isBinding = true
        val intent = Intent(IOpenVPNAPIService::class.java.name).setPackage(PROVIDER_PACKAGE)
        val bound = try {
            app.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        } catch (e: Exception) {
            Log.w(TAG, "Could not bind to external OpenVPN provider", e)
            false
        }
        if (!bound) {
            isBinding = false
            failAndReset("Could not connect to OpenVPN for Android. Make sure it is installed and enabled.")
        }
    }

    private fun isProviderInstalled(): Boolean = try {
        app.packageManager.getPackageInfo(PROVIDER_PACKAGE, PackageManager.GET_ACTIVITIES)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    private fun continuePendingStart() {
        if (awaitingPermissionReturn || started) return
        val config = pendingConfig ?: return
        val service = api ?: return
        try {
            val apiPermission = service.prepare(app.packageName)
            if (apiPermission != null) {
                launchPermission(apiPermission, "Allow NoyaVPN to control OpenVPN")
                return
            }
            val vpnPermission = service.prepareVPNService()
            if (vpnPermission != null) {
                launchPermission(vpnPermission, "Allow OpenVPN to create the VPN tunnel")
                return
            }
            service.registerStatusCallback(callback)
            service.startVPN(config)
            started = true
            pendingConfig = null
            main.removeCallbacks(connectionTimeout)
            main.postDelayed(connectionTimeout, CONNECTION_TIMEOUT_MS)
            emitStage(Stage.CONNECTING, "Starting external OpenVPN tunnel")
        } catch (e: Exception) {
            Log.e(TAG, "External OpenVPN start failed", e)
            failAndReset(e.message?.takeIf { it.isNotBlank() } ?: "Could not start the external OpenVPN provider.")
        }
    }

    private fun launchPermission(intent: Intent, reason: String) {
        awaitingPermissionReturn = true
        emitStage(Stage.PREPARING, reason)
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            app.startActivity(intent)
        } catch (e: Exception) {
            awaitingPermissionReturn = false
            failAndReset("Could not open the OpenVPN permission screen: ${e.message ?: "unknown error"}")
        }
    }

    override fun stop() {
        main.post {
            pendingConfig = null
            awaitingPermissionReturn = false
            main.removeCallbacks(connectionTimeout)
            try {
                api?.unregisterStatusCallback(callback)
                api?.disconnect()
            } catch (e: Exception) {
                Log.w(TAG, "External OpenVPN disconnect failed", e)
            }
            started = false
            emitStage(Stage.IDLE, "", intended = true)
        }
    }

    private fun handleStatus(state: String, message: String, level: String) {
        if (state == "AUTH_FAILED" || level.contains("AUTH_FAILED")) {
            main.removeCallbacks(connectionTimeout)
            emitFailure(message.ifBlank { "OpenVPN authentication failed." }, ErrorKind.AUTH)
            emitStage(Stage.IDLE, "", intended = true)
            started = false
            return
        }
        when (state.uppercase()) {
            "CONNECTED" -> {
                main.removeCallbacks(connectionTimeout)
                emitStage(Stage.CONNECTED, "Traffic is going through the tunnel")
            }
            "CONNECTING", "WAIT", "RESOLVE", "TCP_CONNECT", "UDP_CONNECT", "ASSIGN_IP",
            "ADD_ROUTES", "GET_CONFIG", "VPN_GENERATE_CONFIG" ->
                emitStage(Stage.CONNECTING, message.ifBlank { "Connecting to OpenVPN server" })
            "AUTH", "AUTH_PENDING", "NEED", "USER_INPUT" ->
                emitStage(Stage.AUTHENTICATING, message.ifBlank { "Authenticating" })
            "RECONNECTING", "CONNECTRETRY", "NONETWORK" ->
                emitStage(Stage.RECONNECTING, message.ifBlank { "Reconnecting" })
            "DISCONNECTED", "NOPROCESS" -> {
                main.removeCallbacks(connectionTimeout)
                started = false
                emitStage(Stage.IDLE, "", intended = false)
            }
            "EXITING" -> Unit
        }
    }

    private fun prepareConfig(config: String, username: String, password: String, dns: List<String>): String {
        var result = config.trim()
        if (username.isNotBlank() && !result.contains("<auth-user-pass>", ignoreCase = true)) {
            result = result.replace(Regex("(?m)^\\s*auth-user-pass(?:\\s+[^\\r\\n]*)?\\s*$"), "").trim()
            result += "\n<auth-user-pass>\n$username\n$password\n</auth-user-pass>\n"
        }
        if (dns.isNotEmpty()) {
            result = result.replace(Regex("(?im)^\\s*dhcp-option\\s+DNS\\s+[^\\r\\n]*\\r?\\n?"), "")
            result += "\npull-filter ignore \"dhcp-option DNS\"\n"
            dns.filter { it.isNotBlank() }.take(2).forEach { result += "dhcp-option DNS $it\n" }
        }
        return result
    }

    private fun failAndReset(message: String) {
        pendingConfig = null
        emitFailure(message)
        emitStage(Stage.IDLE, "", intended = true)
    }

    private fun emitStage(stage: Stage, detail: String, intended: Boolean = false) {
        _events.tryEmit(EngineEvent.StageChanged(stage, detail, intended))
    }

    private fun emitFailure(message: String, kind: ErrorKind = ErrorKind.OTHER) {
        _events.tryEmit(EngineEvent.Failure(message, kind))
    }

    private companion object {
        const val TAG = "NoyaVpnOpenVpnApi"
        const val PROVIDER_PACKAGE = "de.blinkt.openvpn"
        const val CONNECTION_TIMEOUT_MS = 45_000L
    }
}
