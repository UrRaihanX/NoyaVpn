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
    data class Probe(val server: Server, val latencyMs: Long?)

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

    fun endpoint(profile: String): Pair<String, Int>? {
        val line = profile.lineSequence().firstOrNull { it.trim().startsWith("remote ") } ?: return null
        val p = line.trim().split(Regex("\\s+"))
        val host = p.getOrNull(1) ?: return null
        return host to (p.getOrNull(2)?.toIntOrNull() ?: 1194)
    }

    suspend fun ping(host: String, port: Int, timeoutMs: Int = 2500): Long? = withContext(Dispatchers.IO) {
        runCatching {
            val start = System.nanoTime()
            Socket().use { it.connect(InetSocketAddress(host, port), timeoutMs) }
            (System.nanoTime() - start) / 1_000_000
        }.getOrNull()
    }

    /** Tests every profile's first TCP endpoint; this is a reachability estimate, not VPN handshake latency. */
    suspend fun findFastest(): Probe? {
        val candidates = fetchServers()
        return candidates.map { server ->
            val text = runCatching { download(server) }.getOrNull()
            val endpoint = text?.let(::endpoint)
            Probe(server, endpoint?.let { ping(it.first, it.second) })
        }.filter { it.latencyMs != null }.minByOrNull { it.latencyMs!! }
    }
}
