package com.example.engine

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.model.NetworkSpeedResult
import com.example.model.NetworkStabilityResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import kotlin.math.abs
import kotlin.math.roundToInt

class NetworkDiagnosticsEngine(private val context: Context) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun isNetworkConnected(): Boolean {
        val active = connectivityManager.activeNetwork ?: return false
        val caps = connectivityManager.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun measureSinglePingMs(): Int? = withContext(Dispatchers.IO) {
        if (!isNetworkConnected()) return@withContext null
        probeSocket("1.1.1.1", 443) ?: probeSocket("8.8.8.8", 53)
    }

    suspend fun runStabilityTest(
        sampleCount: Int = 10,
        onSample: (Int, Int?) -> Unit = { _, _ -> }
    ): NetworkStabilityResult? = withContext(Dispatchers.IO) {
        if (!isNetworkConnected()) return@withContext null
        val samples = mutableListOf<Int>()
        var dropped = 0
        for (i in 0 until sampleCount) {
            val ms = probeSocket("1.1.1.1", 443) ?: probeSocket("8.8.8.8", 53)
            if (ms != null) {
                samples.add(ms)
            } else {
                dropped++
            }
            onSample(i + 1, ms)
            if (i < sampleCount - 1) delay(120L)
        }
        if (samples.isEmpty()) {
            return@withContext NetworkStabilityResult(
                minPingMs = 0,
                avgPingMs = 0,
                maxPingMs = 0,
                jitterMs = 0,
                packetLossPercent = 100,
                sampleCount = sampleCount,
                timestampMs = System.currentTimeMillis()
            )
        }
        val min = samples.min()
        val max = samples.max()
        val avg = samples.average().roundToInt()
        val jitter = if (samples.size >= 2) {
            samples.zipWithNext { a, b -> abs(a - b) }.average().roundToInt()
        } else 0
        val lossPct = ((dropped * 100f) / sampleCount).roundToInt().coerceIn(0, 100)

        NetworkStabilityResult(
            minPingMs = min,
            avgPingMs = avg,
            maxPingMs = max,
            jitterMs = jitter,
            packetLossPercent = lossPct,
            sampleCount = sampleCount,
            timestampMs = System.currentTimeMillis()
        )
    }

    suspend fun runDownloadSpeedTest(
        onProgress: (Float) -> Unit = {}
    ): Result<NetworkSpeedResult> = withContext(Dispatchers.IO) {
        if (!isNetworkConnected()) {
            return@withContext Result.failure(IllegalStateException("No active internet connection"))
        }

        val endpoints = listOf(
            "Cloudflare Edge" to "https://speed.cloudflare.com/__down?bytes=2500000",
            "Google Static Edge" to "https://dl.google.com/dl/android/studio/ide-zips/2024.1.1.11/android-studio-2024.1.1.11-linux.tar.gz"
        )

        var lastError: Throwable? = null
        for ((label, rawUrl) in endpoints) {
            val attempt = runCatching {
                val conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4500
                    readTimeout = 8000
                    requestMethod = "GET"
                    setRequestProperty("Cache-Control", "no-cache")
                }
                try {
                    conn.connect()
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        error("HTTP $code from $label")
                    }
                    val targetBytes = 2_500_000L
                    val buffer = ByteArray(16 * 1024)
                    var totalBytes = 0L
                    val startNs = System.nanoTime()
                    conn.inputStream.use { stream ->
                        while (totalBytes < targetBytes) {
                            val read = stream.read(buffer)
                            if (read <= 0) break
                            totalBytes += read
                            onProgress((totalBytes.toFloat() / targetBytes.toFloat()).coerceIn(0f, 1f))
                            val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
                            if (elapsedMs > 6_500L) break
                        }
                    }
                    val elapsedNs = (System.nanoTime() - startNs).coerceAtLeast(1_000_000L)
                    val elapsedMs = (elapsedNs / 1_000_000L).coerceAtLeast(1L)
                    val mbps = ((totalBytes * 8.0) / (elapsedNs / 1_000_000_000.0) / 1_000_000.0).toFloat()
                    NetworkSpeedResult(
                        downloadMbps = mbps,
                        bytesTransferred = totalBytes,
                        durationMs = elapsedMs,
                        serverLabel = label,
                        timestampMs = System.currentTimeMillis()
                    )
                } finally {
                    conn.disconnect()
                }
            }
            if (attempt.isSuccess) return@withContext attempt
            lastError = attempt.exceptionOrNull()
        }
        Result.failure(lastError ?: IllegalStateException("Speed test unreachable"))
    }

    private fun probeSocket(host: String, port: Int): Int? = runCatching {
        val startNs = System.nanoTime()
        Socket().use { socket ->
            socket.connect(InetSocketAddress(host, port), 1200)
        }
        ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceIn(1, 999)
    }.getOrNull()
}
