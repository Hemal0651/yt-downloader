package com.phantomstudio.ytdown.model

enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class DownloadItem(
    val id: String,
    val url: String,
    val title: String,
    val uploader: String,
    val thumbnailUrl: String,
    val container: AudioContainer = AudioContainer.MP3,
    val bitrate: AudioBitrate = AudioBitrate.BEST,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val progress: Float = 0f,
    val speedText: String = "",
    val etaText: String = "",
    val filePath: String? = null,
    val fileSizeText: String = "",
    val errorMessage: String? = null
)
