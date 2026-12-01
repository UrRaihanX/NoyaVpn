package com.urraihanx.onevpn.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class ServerRepository(
    private val owner: String = "UrRaihanX",
    private val repo: String = "OneVpnServer",
    private val branch: String = "main"
) {
    private val http = OkHttpClient.Builder()
        .callTimeout(java.time.Duration.ofSeconds(20))
        .build()

    data class Server(val name: String, val path: String, val sha: String, val url: String)
    data class Probe(val server: Server, val latencyMs: Long, val protocol: String)

    suspend fun fetchServers(): List<Server> = withContext(Dispatchers.IO) {
        val url = "https://api.github.com/repos/$owner/$repo/git/trees/$branch?recursive=1"
        val request = Request.Builder().url(url).header("Accept", "application/vnd.github+json").build()
        http.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "GitHub API error: ${response.code}" }
            val payload = JSONObject(response.body?.string().orEmpty())
            check(!payload.optBoolean("truncated", false)) { "GitHub server tree is truncated; split profiles into smaller folders or paginate the source." }
            val tree = payload.getJSONArray("tree")
            buildList {
                for (i in 0 until tree.length()) {
                    val item = tree.getJSONObject(i)
                    val path = item.optString("path")
                    if (item.optString("type") == "blob" && path.endsWith(".ovpn", true)) {
                        val filename = path.substringAfterLast('/')
                        val name = filename.dropLast(".ovpn".length)
                        val encodedPath = URLEncoder.encode(path, StandardCharsets.UTF_8.name())
                            .replace("+", "%20").replace("%2F", "/")
                        add(Server(name, path, item.optString("sha"),
                            "https://raw.githubusercontent.com/$owner/$repo/$branch/$encodedPath"))
                    }
                }
            }.sortedBy { it.name.lowercase() }
        }
    }

    suspend fun download(server: Server): String = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(server.url).build()
        http.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "Profile download failed: ${response.code}" }
            val body = response.body ?: error("Empty profile")
            check(body.contentLength() <= MAX_PROFILE_BYTES || body.contentLength() == -1L) { "Profile is too large" }
            val bytes = body.byteStream().use { it.readNBytes(MAX_PROFILE_BYTES + 1) }
            check(bytes.size <= MAX_PROFILE_BYTES) { "Profile is too large" }
            bytes.toString(StandardCharsets.UTF_8)
        }
    }

    suspend fun pingTcp(host: String, port: Int, timeoutMs: Int = 2500): Long? = withContext(Dispatchers.IO) {
        runCatching {
            val start = System.nanoTime()
            Socket().use { it.connect(InetSocketAddress(host, port), timeoutMs) }
            (System.nanoTime() - start) / 1_000_000
        }.getOrNull()
    }

    /** TCP socket reachability only. UDP profiles are excluded; this is not VPN handshake latency. */
    suspend fun findFastest(): Probe? = coroutineScope {
        val candidates = fetchServers()
        val permits = Semaphore(6)
        candidates.map { server -> async(Dispatchers.IO) {
            permits.withPermit {
                val profile = runCatching { download(server) }.getOrNull() ?: return@withPermit emptyList<Probe>()
                buildList {
                    for (endpoint in OpenVpnProfileParser.parse(profile).filter { it.protocol == "tcp" }) {
                        val latency = pingTcp(endpoint.host, endpoint.port)
                        if (latency != null) add(Probe(server, latency, endpoint.protocol))
                    }
                }
            }
        } }.awaitAll().flatten().minByOrNull { it.latencyMs }
    }

    private companion object { const val MAX_PROFILE_BYTES = 2 * 1024 * 1024 }
}