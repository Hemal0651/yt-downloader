package com.phantomstudio.ytdown.util

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val version: String,
    val releaseUrl: String
)

sealed interface UpdateResult {
    data class Available(val info: UpdateInfo) : UpdateResult
    data object UpToDate : UpdateResult
    data object Failed : UpdateResult
}

/**
 * Checks the project's latest GitHub release without the REST API (which is
 * rate limited). GitHub redirects /releases/latest to /releases/tag/<tag>, so
 * the final URL carries both the version and the page to open.
 */
object UpdateChecker {

    private const val TAG = "UpdateChecker"
    private const val LATEST_RELEASE_URL =
        "https://github.com/Hemal0651/yt-downloader/releases/latest"

    suspend fun check(currentVersion: String): UpdateResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 8_000
                requestMethod = "GET"
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "YTDownloader/$currentVersion")
            }
            val code = connection.responseCode
            val finalUrl = connection.url.toString()
            if (code != HttpURLConnection.HTTP_OK) {
                Log.w(TAG, "GitHub returned $code for $finalUrl")
                return@withContext UpdateResult.Failed
            }
            val marker = "/releases/tag/"
            val index = finalUrl.indexOf(marker)
            if (index < 0) {
                Log.w(TAG, "No release tag in $finalUrl")
                return@withContext UpdateResult.Failed
            }
            val tag = finalUrl.substring(index + marker.length).trimEnd('/')
            val latest = tag.removePrefix("v").removePrefix("V")
            if (latest.isBlank()) {
                return@withContext UpdateResult.Failed
            }
            if (isNewer(latest, currentVersion)) {
                UpdateResult.Available(UpdateInfo(latest, finalUrl))
            } else {
                UpdateResult.UpToDate
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Update check failed", t)
            UpdateResult.Failed
        } finally {
            connection?.disconnect()
        }
    }

    private fun isNewer(latest: String, current: String): Boolean {
        val latestParts = versionParts(latest)
        val currentParts = versionParts(current)
        val size = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until size) {
            val a = latestParts.getOrElse(i) { 0 }
            val b = currentParts.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    private fun versionParts(version: String): List<Int> =
        version
            .split('.', '-', '+')
            .mapNotNull { part -> part.takeWhile { it.isDigit() }.toIntOrNull() }
}
