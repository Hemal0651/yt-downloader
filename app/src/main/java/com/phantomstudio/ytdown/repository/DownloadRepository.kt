package com.phantomstudio.ytdown.repository

import android.content.Context
import android.content.SharedPreferences
import com.phantomstudio.ytdown.engine.YoutubeEngine
import com.phantomstudio.ytdown.model.AudioBitrate
import com.phantomstudio.ytdown.model.AudioContainer
import com.phantomstudio.ytdown.model.DownloadItem
import com.phantomstudio.ytdown.model.DownloadStatus
import com.phantomstudio.ytdown.util.SongIdentity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object DownloadRepository {

    private const val PREFS_NAME = "download_cache"
    private const val KEY_ITEMS = "downloads"

    private var prefs: SharedPreferences? = null

    private val _downloads = MutableStateFlow<List<DownloadItem>>(emptyList())
    val downloads: StateFlow<List<DownloadItem>> = _downloads.asStateFlow()

    /** Restores the library from disk. Call once from Application.onCreate(). */
    fun initialize(context: Context) {
        if (prefs != null) return
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        val saved = p.getString(KEY_ITEMS, null) ?: return
        val restored = runCatching {
            val array = JSONArray(saved)
            (0 until array.length()).mapNotNull { i ->
                array.optJSONObject(i)?.let(::parseItem)
            }
        }.getOrDefault(emptyList())
        _downloads.value = restored.map(::markInterrupted)
    }

    /** A download can't survive the process being killed, so show it as stopped. */
    private fun markInterrupted(item: DownloadItem): DownloadItem =
        if (item.status == DownloadStatus.QUEUED || item.status == DownloadStatus.DOWNLOADING) {
            item.copy(
                status = DownloadStatus.FAILED,
                errorMessage = "Interrupted - the app was closed",
                speedText = "",
                etaText = ""
            )
        } else item

    fun addDownload(item: DownloadItem) {
        _downloads.update { current ->
            val list = current.toMutableList()
            list.add(0, item)
            list
        }
        persist()
    }

    fun updateProgress(
        id: String,
        progress: Float,
        speedText: String,
        etaText: String,
        status: DownloadStatus = DownloadStatus.DOWNLOADING
    ) {
        _downloads.update { current ->
            current.map { item ->
                if (item.id == id) {
                    item.copy(
                        progress = progress,
                        speedText = speedText,
                        etaText = etaText,
                        status = status
                    )
                } else item
            }
        }
        // Progress changes constantly; only the durable states are persisted.
    }

    fun markCompleted(id: String, filePath: String, fileSizeText: String) {
        _downloads.update { current ->
            current.map { item ->
                if (item.id == id) {
                    item.copy(
                        status = DownloadStatus.COMPLETED,
                        progress = 100f,
                        filePath = filePath,
                        fileSizeText = fileSizeText,
                        speedText = "",
                        etaText = ""
                    )
                } else item
            }
        }
        persist()
    }

    fun markFailed(id: String, errorMessage: String) {
        _downloads.update { current ->
            current.map { item ->
                if (item.id == id) {
                    item.copy(
                        status = DownloadStatus.FAILED,
                        errorMessage = errorMessage,
                        speedText = "",
                        etaText = ""
                    )
                } else item
            }
        }
        persist()
    }

    fun markCancelled(id: String) {
        _downloads.update { current ->
            current.map { item ->
                if (item.id == id) {
                    item.copy(
                        status = DownloadStatus.CANCELLED,
                        speedText = "",
                        etaText = ""
                    )
                } else item
            }
        }
        persist()
    }

    fun removeDownload(id: String) {
        _downloads.update { current ->
            current.filterNot { it.id == id }
        }
        persist()
    }

    fun generateId(): String = UUID.randomUUID().toString()

    /**
     * Library entry for [url] when that video is already downloaded or still
     * downloading, otherwise null. Matches by video ID (including the ID hidden
     * in the saved thumbnail for older entries), and also by song identity so
     * the same recording re-uploaded by another channel counts as a duplicate.
     * With a [title], two entries whose titles reduce to the same core song
     * words match even when their video IDs differ. Failed or cancelled
     * downloads are intentionally not treated as duplicates, so retrying them
     * still works.
     */
    fun findExistingDownload(
        url: String,
        title: String? = null,
        thumbnailUrl: String? = null
    ): DownloadItem? {
        val videoId = YoutubeEngine.extractVideoId(url)
            ?: thumbnailUrl?.let(YoutubeEngine::extractVideoIdFromThumbnail)
        val incomingSong = title?.let(SongIdentity::fingerprint)?.takeIf { it.isUsable }
        return _downloads.value.firstOrNull { item ->
            val active = item.status == DownloadStatus.COMPLETED ||
                item.status == DownloadStatus.QUEUED ||
                item.status == DownloadStatus.DOWNLOADING
            if (!active) return@firstOrNull false
            val itemVideoId = YoutubeEngine.extractVideoId(item.url)
                ?: YoutubeEngine.extractVideoIdFromThumbnail(item.thumbnailUrl)
            val sameVideo = if (videoId != null && itemVideoId != null) {
                videoId == itemVideoId
            } else {
                item.url.trim() == url.trim()
            }
            if (sameVideo) return@firstOrNull true
            if (incomingSong == null) return@firstOrNull false
            incomingSong.matches(SongIdentity.fingerprint(item.title))
        }
    }

    // --- persistence -----------------------------------------------------

    private fun persist() {
        val p = prefs ?: return
        val array = JSONArray()
        _downloads.value.forEach { array.put(toJson(it)) }
        p.edit().putString(KEY_ITEMS, array.toString()).apply()
    }

    private fun toJson(item: DownloadItem): JSONObject = JSONObject().apply {
        put("id", item.id)
        put("url", item.url)
        put("title", item.title)
        put("uploader", item.uploader)
        put("thumbnailUrl", item.thumbnailUrl)
        put("container", item.container.name)
        put("bitrate", item.bitrate.name)
        put("status", item.status.name)
        put("progress", item.progress.toDouble())
        put("speedText", item.speedText)
        put("etaText", item.etaText)
        put("filePath", item.filePath ?: JSONObject.NULL)
        put("fileSizeText", item.fileSizeText)
        put("errorMessage", item.errorMessage ?: JSONObject.NULL)
    }

    private fun parseItem(o: JSONObject): DownloadItem = DownloadItem(
        id = o.getString("id"),
        url = o.optString("url"),
        title = o.optString("title"),
        uploader = o.optString("uploader"),
        thumbnailUrl = o.optString("thumbnailUrl"),
        container = runCatching { AudioContainer.valueOf(o.optString("container")) }
            .getOrDefault(AudioContainer.MP3),
        bitrate = runCatching { AudioBitrate.valueOf(o.optString("bitrate")) }
            .getOrDefault(AudioBitrate.BEST),
        status = runCatching { DownloadStatus.valueOf(o.optString("status")) }
            .getOrDefault(DownloadStatus.FAILED),
        progress = o.optDouble("progress", 0.0).toFloat(),
        speedText = o.optString("speedText"),
        etaText = o.optString("etaText"),
        filePath = if (o.isNull("filePath")) null else o.optString("filePath").takeIf { it.isNotBlank() },
        fileSizeText = o.optString("fileSizeText"),
        errorMessage = if (o.isNull("errorMessage")) null else o.optString("errorMessage").takeIf { it.isNotBlank() }
    )
}
