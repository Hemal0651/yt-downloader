package com.phantomstudio.ytdown.engine

import android.content.Context
import android.util.Log
import com.phantomstudio.ytdown.model.AudioBitrate
import com.phantomstudio.ytdown.model.AudioContainer
import com.phantomstudio.ytdown.model.VideoMetadata
import com.phantomstudio.ytdown.util.YoutubeDLInitializer
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.regex.Pattern

object YoutubeEngine {

    private const val TAG = "YoutubeEngine"

    /**
     * Extracts YouTube Video ID from various URL formats
     */
    fun extractVideoId(url: String): String? {
        val pattern = "(?<=watch\\?v=|/videos/|embed/|shorts/|youtu.be/|/v/|/e/|watch\\?v%3D|watch\\?feature=player_embedded&v=)[^#&?]*"
        val compiledPattern = Pattern.compile(pattern)
        val matcher = compiledPattern.matcher(url)
        if (matcher.find()) {
            val matched = matcher.group()
            if (!matched.isNullOrBlank()) return matched
        }
        val trimmed = url.trim()
        if (trimmed.length == 11 && !trimmed.contains("/") && !trimmed.contains(" ")) {
            return trimmed
        }
        return null
    }

    /**
     * Checks whether a string is a valid YouTube URL or Video ID
     */
    fun isValidYoutubeUrl(url: String): Boolean {
        if (url.isBlank()) return false
        val lower = url.lowercase()
        return lower.contains("youtube") || lower.contains("youtu.be") || extractVideoId(url) != null
    }

    /**
     * Builds metadata without any network call, for screens that must react instantly
     * (e.g. the browser's download sheet). Richer details can replace it afterwards.
     */
    fun quickMetadata(url: String, pageTitle: String?): VideoMetadata {
        val videoId = extractVideoId(url) ?: ""
        val cleanTitle = pageTitle
            ?.replace(Regex("\\s*-\\s*YouTube\\s*$", RegexOption.IGNORE_CASE), "")
            ?.trim()
        return VideoMetadata(
            id = videoId,
            title = cleanTitle?.takeIf { it.isNotBlank() } ?: "YouTube Audio",
            uploader = "YouTube",
            duration = "--:--",
            thumbnailUrl = if (videoId.isNotBlank()) "https://img.youtube.com/vi/$videoId/hqdefault.jpg" else "",
            url = url
        )
    }

    /**
     * Fetches video metadata via the fast oEmbed API, falling back to yt-dlp.
     */
    suspend fun fetchVideoMetadata(context: Context, url: String): Result<VideoMetadata> = withContext(Dispatchers.IO) {
        val videoId = extractVideoId(url)
        val targetUrl = if (videoId != null) "https://www.youtube.com/watch?v=$videoId" else url

        // oEmbed is a single small request; it covers the common case in well under a second.
        if (videoId != null) {
            fetchOEmbedMetadata(videoId, targetUrl)?.let { return@withContext Result.success(it) }
        }

        try {
            // Ensure the current yt-dlp binary is installed before invoking getInfo.
            YoutubeDLInitializer.init(context)
            // Use the same JS-challenge-free client as downloads so this fallback stays fast.
            val request = YoutubeDLRequest(targetUrl).apply {
                ExtractionStrategy.FAST.extractorArgs?.let { addOption("--extractor-args", it) }
            }
            val videoInfo = YoutubeDL.getInstance().getInfo(request)
            val metadata = VideoMetadata(
                id = videoInfo.id ?: videoId ?: "",
                title = videoInfo.title ?: "YouTube Audio",
                uploader = videoInfo.uploader ?: "Unknown Channel",
                duration = formatDuration(videoInfo.duration),
                thumbnailUrl = videoInfo.thumbnail ?: "https://img.youtube.com/vi/${videoInfo.id ?: videoId}/hqdefault.jpg",
                url = targetUrl
            )
            Result.success(metadata)
        } catch (e: Exception) {
            Log.w(TAG, "YoutubeDL getInfo failed: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Fast oEmbed metadata reader fallback
     */
    private fun fetchOEmbedMetadata(videoId: String, originalUrl: String): VideoMetadata? {
        return try {
            val oembedUrl = "https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=$videoId&format=json"
            val conn = URL(oembedUrl).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            if (conn.responseCode == 200) {
                val jsonString = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(jsonString)
                val title = json.optString("title", "YouTube Audio")
                val author = json.optString("author_name", "Unknown Channel")
                val thumbnail = "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
                VideoMetadata(
                    id = videoId,
                    title = title,
                    uploader = author,
                    duration = "--:--",
                    thumbnailUrl = thumbnail,
                    url = originalUrl
                )
            } else null
        } catch (e: Exception) {
            Log.e(TAG, "oEmbed error", e)
            null
        }
    }

    /**
     * How aggressively the request tries to avoid YouTube's slow extraction paths.
     * Ordered from fastest to most compatible; callers walk the list on failure.
     */
    enum class ExtractionStrategy(val extractorArgs: String?) {
        /**
         * `visionos` exposes full-quality audio-only streams (itag 251/140) without
         * requiring yt-dlp to solve YouTube's JavaScript player challenge, and `skip=hls`
         * avoids fetching the HLS manifest for a stream we never use. Together they are
         * by far the fastest path on-device (the JS challenge alone can take 20+ seconds).
         */
        FAST("youtube:player_client=visionos;skip=hls"),

        /** Same client, but keeps HLS formats for videos that only offer HLS audio. */
        COMPAT("youtube:player_client=visionos"),

        /** yt-dlp's default clients; slowest (may solve the JS challenge) but most compatible. */
        DEFAULT(null)
    }

    /**
     * Constructs a YoutubeDLRequest formatted to extract audio only in the chosen container & bitrate.
     */
    fun createDownloadRequest(
        url: String,
        outputDir: String,
        outputFileName: String,
        container: AudioContainer,
        bitrate: AudioBitrate,
        strategy: ExtractionStrategy = ExtractionStrategy.FAST
    ): YoutubeDLRequest {
        val videoId = extractVideoId(url)
        val targetUrl = if (videoId != null) "https://www.youtube.com/watch?v=$videoId" else url

        val request = YoutubeDLRequest(targetUrl)
        request.addOption("-o", "$outputDir/$outputFileName.%(ext)s")
        request.addOption("--no-playlist")
        request.addOption("-f", "bestaudio/best")
        strategy.extractorArgs?.let { request.addOption("--extractor-args", it) }
        request.addOption("-x") // Extract audio
        request.addOption("--audio-format", container.extension)
        if (bitrate != AudioBitrate.BEST) {
            request.addOption("--audio-quality", bitrate.qualityArg)
        }
        request.addOption("--add-metadata")
        request.addOption("--no-mtime")
        request.addOption("--no-check-certificates")
        request.addOption("--geo-bypass")
        // Speed: skip the extra format availability pass, write straight to the
        // final file, and fetch fragmented streams with parallel connections.
        request.addOption("--no-check-formats")
        request.addOption("--no-part")
        request.addOption("-N", "4")
        return request
    }

    private fun formatDuration(durationSeconds: Int): String {
        if (durationSeconds <= 0) return "--:--"
        val minutes = durationSeconds / 60
        val seconds = durationSeconds % 60
        val hours = minutes / 60
        return if (hours > 0) {
            String.format("%d:%02d:%02d", hours, minutes % 60, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }
}
