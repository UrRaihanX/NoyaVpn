package com.urraihanx.noyavpn.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urraihanx.noyavpn.R
import com.urraihanx.noyavpn.data.Prefs
import com.urraihanx.noyavpn.data.Server
import com.urraihanx.noyavpn.data.TransportPreference
import com.urraihanx.noyavpn.data.VpnPreference
import com.urraihanx.noyavpn.vpn.ErrorKind
import com.urraihanx.noyavpn.vpn.Stage
import com.urraihanx.noyavpn.vpn.VpnUiState
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    vpn: VpnUiState,
    list: ListState,
    prefs: Prefs,
    vm: MainViewModel,
    onOpenServers: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shown: Server? = vpn.server ?: list.selected(prefs.selectedId)
    val connected = vpn.stage == Stage.CONNECTED
    val busy = vpn.stage != Stage.IDLE && !connected

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BrandHeader()
        Spacer(Modifier.height(26.dp))
        AnimatedContent(
            targetState = vpn.stage,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 5 }) togetherWith
                    (fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 5 })
            },
            label = "homeHeadline",
        ) { stage ->
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                Text(
                    text = when (stage) {
                        Stage.IDLE -> "Your privacy,\none tap away"
                        Stage.CONNECTED -> "You're protected"
                        Stage.PREPARING -> "Getting ready"
                        Stage.CONNECTING -> "Securing your connection"
                        Stage.AUTHENTICATING -> "Verifying connection"
                        Stage.RECONNECTING -> "Restoring protection"
                        Stage.DISCONNECTING -> "Disconnecting"
                    },
                    color = Ov.text,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 27.sp, lineHeight = 33.sp),
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = when (stage) {
                        Stage.IDLE -> "Secure your connection whenever you need it."
                        Stage.CONNECTED -> "Your VPN tunnel is connected."
                        else -> vpn.detail.ifBlank { "Please wait while NoyaVPN updates your connection." }
                    },
                    color = Ov.dim,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        ConnectionPill(vpn.stage, vpn.server?.country ?: shown?.country)
        Spacer(Modifier.height(14.dp))
        PowerConnectControl(
            stage = vpn.stage,
            onClick = {
                when {
                    vpn.stage != Stage.IDLE -> vm.controller.disconnect()
                    shown != null -> vm.connect(shown)
                    else -> vm.connectFastest()
                }
            },
        )
        Spacer(Modifier.height(10.dp))
        SessionTimer(vpn)
        Text(
            text = if (connected) "VPN tunnel active" else if (busy) "Connection status updates automatically" else "One tap. Your connection, your choice.",
            color = Ov.faint,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(22.dp))
        Text("CURRENT LOCATION", color = Ov.faint, style = MaterialTheme.typography.labelSmall, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        SelectedServerCard(shown, vpn, onOpenServers)

        Spacer(Modifier.height(12.dp))
        val pref = listOfNotNull(
            prefs.vpnPreference.takeIf { it != VpnPreference.AUTO }?.label,
            prefs.transportPreference.takeIf { it != TransportPreference.AUTO }?.label,
        ).joinToString(" · ")
        TextButton(
            onClick = vm::connectFastest,
            enabled = vpn.isIdle && list.all.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (pref.isBlank()) "Find the fastest server" else "Find fastest · $pref",
                color = if (vpn.isIdle && list.all.isNotEmpty()) Ov.accent else Ov.faint,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(Modifier.height(12.dp))
        TrafficMetrics(vpn)
        AnimatedVisibility(
            visible = vpn.error != null,
            enter = fadeIn() + slideInVertically { it / 3 },
            exit = fadeOut() + slideOutVertically { -it / 3 },
        ) {
            ErrorBanner(
                vpn = vpn,
                onDismiss = { vm.controller.dismissError() },
                onRetry = {
                    vm.controller.dismissError()
                    if (shown != null) vm.connect(shown) else vm.connectFastest()
                },
            )
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun BrandHeader() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painter = painterResource(R.drawable.noya_logo), contentDescription = "NoyaVPN logo", modifier = Modifier.size(36.dp))
        Spacer(Modifier.size(10.dp))
        Column(verticalArrangement = Arrangement.Center) {
            Text("noya", color = Ov.text, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
            Text("VPN", color = Ov.accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.size(42.dp).clip(CircleShape).background(Ov.surface).border(1.dp, Ov.line, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("•••", color = Ov.dim, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ConnectionPill(stage: Stage, country: String?) {
    val connected = stage == Stage.CONNECTED
    val color = when (stage) {
        Stage.CONNECTED -> Ov.emerald
        Stage.RECONNECTING, Stage.DISCONNECTING, Stage.IDLE -> Ov.amber
        else -> Ov.accent
    }
    val label = when (stage) {
        Stage.IDLE -> "NOT CONNECTED"
        Stage.PREPARING -> "PREPARING"
        Stage.CONNECTING -> "CONNECTING"
        Stage.AUTHENTICATING -> "AUTHENTICATING"
        Stage.RECONNECTING -> "RECONNECTING"
        Stage.CONNECTED -> if (country.isNullOrBlank()) "CONNECTED" else "CONNECTED · " + country.uppercase()
        Stage.DISCONNECTING -> "DISCONNECTING"
    }
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(Ov.raised).padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.size(8.dp))
        Text(label, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PowerConnectControl(stage: Stage, onClick: () -> Unit) {
    val connected = stage == Stage.CONNECTED
    val busy = stage != Stage.IDLE && !connected
    val ring = if (connected) Ov.emerald else Ov.accent
    val action = when {
        connected -> "Disconnect VPN"
        busy -> "Cancel VPN connection"
        else -> "Connect VPN"
    }
    Box(
        modifier = Modifier.size(204.dp).semantics {
            contentDescription = action
            role = Role.Button
        }.clickable(onClickLabel = action, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(198.dp)
                .border(1.5.dp, ring.copy(alpha = 0.9f), CircleShape)
                .padding(15.dp)
                .border(1.dp, Ov.accent.copy(alpha = 0.55f), CircleShape)
                .padding(15.dp)
                .border(1.dp, ring.copy(alpha = 0.5f), CircleShape),
        )
        Box(
            Modifier.size(124.dp)
                .shadow(18.dp, CircleShape, ambientColor = Ov.accent.copy(alpha = 0.24f), spotColor = Ov.accent.copy(alpha = 0.24f))
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(if (connected) Ov.emerald else Color(0xFF4B7BFA), Ov.accent.copy(alpha = 0.92f))))
                .border(1.5.dp, Ov.accent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = when {
                    connected -> "DISCONNECT"
                    busy -> "CANCEL"
                    else -> "CONNECT"
                },
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
        }
    }
}

@Composable
private fun SessionTimer(vpn: VpnUiState) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(vpn.connectedAtMs, vpn.isConnected) {
        while (vpn.isConnected) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val seconds = if (vpn.isConnected && vpn.connectedAtMs > 0) (now - vpn.connectedAtMs) / 1000 else 0L
    Text(formatDuration(seconds), color = if (vpn.isConnected) Ov.text else Ov.faint, style = MaterialTheme.typography.titleMedium, letterSpacing = 2.sp)
}

@Composable
private fun SelectedServerCard(shown: Server?, vpn: VpnUiState, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Ov.surface),
        border = BorderStroke(1.dp, Ov.line),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().clickable(enabled = vpn.isIdle, onClick = onClick),
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Ov.raised),
                contentAlignment = Alignment.Center,
            ) {
                Text(shown?.countryCode?.take(2) ?: "VPN", color = Ov.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(shown?.country ?: "No server selected", color = Ov.text, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOfNotNull(shown?.city?.takeIf { it.isNotBlank() }, shown?.name?.takeIf { it.isNotBlank() }).joinToString(" · ").ifBlank { "Choose a server location" },
                    color = Ov.dim,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (shown != null) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(shown.pingMs?.let { "$it ms" } ?: "—", color = Ov.emerald, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                    Text(shown.vpnType.label, color = Ov.faint, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun TrafficMetrics(vpn: VpnUiState) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TrafficMetric("DOWNLOAD", formatSpeed(vpn.speedIn), formatBytes(vpn.bytesIn), Ov.accent, Modifier.weight(1f))
        TrafficMetric("UPLOAD", formatSpeed(vpn.speedOut), formatBytes(vpn.bytesOut), Ov.emerald, Modifier.weight(1f))
    }
}

@Composable
private fun TrafficMetric(label: String, speed: String, total: String, accent: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Ov.surface),
        border = BorderStroke(1.dp, Ov.line),
        shape = RoundedCornerShape(17.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(label, color = Ov.dim, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(7.dp))
            Text(speed, color = Ov.text, style = MaterialTheme.typography.titleMedium, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Total $total", color = accent, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ErrorBanner(vpn: VpnUiState, onDismiss: () -> Unit, onRetry: () -> Unit) {
    val message = vpn.error ?: return
    Card(
        colors = CardDefaults.cardColors(containerColor = Ov.alert.copy(alpha = 0.12f)),
        border = BorderStroke(1.dp, Ov.alert.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(message, color = Ov.text, style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Dismiss", color = Ov.dim) }
                if (vpn.errorKind != ErrorKind.PERMISSION) {
                    TextButton(onClick = onRetry) { Text("Retry", color = Ov.accent) }
                }
            }
        }
    }
}
