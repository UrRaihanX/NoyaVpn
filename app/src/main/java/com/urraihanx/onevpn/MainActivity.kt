package com.urraihanx.onevpn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.urraihanx.onevpn.data.ServerRepository
import com.urraihanx.onevpn.domain.NativeEngineNotConfigured
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                val repo = remember { ServerRepository() }
                val engine = remember { NativeEngineNotConfigured() }
                val scope = rememberCoroutineScope()
                var servers by remember { mutableStateOf(emptyList<ServerRepository.Server>()) }
                var selected by remember { mutableStateOf<ServerRepository.Server?>(null) }
                var profile by remember { mutableStateOf("") }
                var status by remember { mutableStateOf("Disconnected") }
                var message by remember { mutableStateOf("Sync server profiles to begin") }
                var loading by remember { mutableStateOf(false) }
                var fastest by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    loading = true
                    runCatching { repo.fetchServers() }.onSuccess { servers = it; message = "${it.size} profiles found" }
                        .onFailure { message = it.message ?: "Server sync failed" }
                    loading = false
                }

                Scaffold(topBar = { TopAppBar(title = { Text("NoyaVPN") }, actions = {
                    TextButton(onClick = { scope.launch { loading = true; runCatching { repo.fetchServers() }.onSuccess { servers = it; message = "Server list refreshed" }.onFailure { message = it.message ?: "Sync failed" }; loading = false } }) { Text("SYNC") }
                }) }) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("VPN STATUS", style = MaterialTheme.typography.labelLarge)
                        Text(status, style = MaterialTheme.typography.headlineMedium)
                        Text(message, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = {
                            scope.launch {
                                if (status == "Connected") {
                                    runCatching { engine.disconnect() }
                                    status = "Disconnected"
                                } else {
                                    if (profile.isBlank()) message = "Choose a server first"
                                    else runCatching { engine.connect(profile) }.onFailure { message = it.message ?: "Connection failed" }
                                }
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text(if (status == "Connected") "Disconnect" else "Connect") }
                        OutlinedButton(onClick = {
                            scope.launch {
                                message = "Testing TCP reachability for every profile…"
                                val result = runCatching { repo.findFastest() }.getOrNull()
                                if (result != null) {
                                    fastest = "${result.server.name} · ${result.latencyMs} ms TCP"
                                    selected = result.server
                                    profile = runCatching { repo.download(result.server) }.getOrDefault("")
                                    message = "Lowest TCP connection time selected. This is not an OpenVPN handshake measurement."
                                } else message = "No reachable TCP server endpoint found"
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Find fastest TCP endpoint") }
                        fastest?.let { Text("Lowest TCP connect time: $it") }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Available servers", style = MaterialTheme.typography.titleMedium)
                            if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        }
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(servers, key = { it.path }) { server ->
                                ElevatedCard(onClick = {
                                    scope.launch {
                                        selected = server
                                        profile = runCatching { repo.download(server) }.getOrDefault("")
                                        message = if (profile.isNotBlank()) "Selected ${server.name}" else "Could not download profile"
                                    }
                                }, modifier = Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(server.name)
                                        Text(if (selected?.path == server.path) "SELECTED" else "Choose")
                                    }
                                }
                            }
                        }
                        Text("Engine status: OpenVPN native core not configured. Connect is intentionally disabled by the engine adapter.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
