package com.urraihanx.onevpn.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.InetSocketAddress
import java.net.Socket

class ServerRepository(
    private val owner: String = "UrRaihanX",
    private val repo: String = "OneVpnServer",
    private val branch: String = "main"
) {
    private val http = OkHttpClient()
    data class Server(val name: String, val path: String, val sha: String, val url: String)
    data class Probe(val server: Server, val latencyMs: Long, val protocol: String)

    suspend fun fetchServers(): List<Server> = withContext(Dispatchers.IO) {
        val url = "https://api.github.com/repos/$owner/$repo/git/trees/$branch?recursive=1"
        val request = Request.Builder().url(url).header("Accept", "application/vnd.github+json").build()
        http.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "GitHub API error: ${response.code}" }
            val tree = JSONObject(response.body?.string().orEmpty()).getJSONArray("tree")
            buildList {
                for (i in 0 until tree.length()) {
                    val item = tree.getJSONObject(i)
                    val path = item.optString("path")
                    if (item.optString("type") == "blob" && path.endsWith(".ovpn", true)) {
                        add(Server(path.substringAfterLast('/').removeSuffix(".ovpn"), path, item.optString("sha"),
                            "https://raw.githubusercontent.com/$owner/$repo/$branch/$path"))
                    }
                }
            }.sortedBy { it.name.lowercase() }
        }
    }

    suspend fun download(server: Server): String = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(server.url).build()
        http.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "Profile download failed: ${response.code}" }
            response.body?.string() ?: error("Empty profile")
        }
    }

    suspend fun pingTcp(host: String, port: Int, timeoutMs: Int = 2500): Long? = withContext(Dispatchers.IO) {
        runCatching {
            val start = System.nanoTime()
            Socket().use { it.connect(InetSocketAddress(host, port), timeoutMs) }
            (System.nanoTime() - start) / 1_000_000
        }.getOrNull()
    }

    /**
     * Measures TCP socket reachability only. UDP profiles are deliberately excluded:
     * a TCP connect test cannot measure UDP/OpenVPN handshake latency.
     */
    suspend fun findFastest(): Probe? {
        val candidates = fetchServers()
        val probes = candidates.flatMap { server ->
            val profile = runCatching { download(server) }.getOrNull() ?: return@flatMap emptyList()
            OpenVpnProfileParser.parse(profile)
                .filter { it.protocol == "tcp" }
                .mapNotNull { endpoint ->
                    pingTcp(endpoint.host, endpoint.port)?.let { Probe(server, it, endpoint.protocol) }
                }
        }
        return probes.minByOrNull { it.latencyMs }
    }
}
