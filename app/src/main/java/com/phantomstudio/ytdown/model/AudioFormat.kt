package com.phantomstudio.ytdown.model

enum class AudioContainer(val extension: String, val displayName: String, val mimeType: String) {
    MP3("mp3", "MP3 (.mp3)", "audio/mpeg"),
    M4A("m4a", "M4A / AAC (.m4a)", "audio/mp4"),
    AAC("aac", "AAC (.aac)", "audio/aac"),
    OPUS("opus", "OPUS (.opus)", "audio/opus"),
    WAV("wav", "WAV (.wav)", "audio/wav"),
    FLAC("flac", "FLAC (.flac)", "audio/flac")
}

enum class AudioBitrate(val value: Int, val displayName: String, val qualityArg: String) {
    BEST(0, "Best / Original", "0"),
    KBPS_320(320, "320 kbps (Very High)", "320k"),
    KBPS_256(256, "256 kbps (High)", "256k"),
    KBPS_192(192, "192 kbps (Medium)", "192k"),
    KBPS_128(128, "128 kbps (Standard)", "128k")
}

data class VideoMetadata(
    val id: String,
    val title: String,
    val uploader: String,
    val duration: String,
    val thumbnailUrl: String,
    val url: String
)
