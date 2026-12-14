package com.phantomstudio.ytdown.util

import android.content.Context
import android.util.Log
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption

object YoutubeDLInitializer {
    private const val TAG = "YoutubeDLInitializer"
    
    @Volatile
    private var isInitialized = false
    private val lock = Any()

    fun init(context: Context) {
        if (!isInitialized) {
            synchronized(lock) {
                if (!isInitialized) {
                    try {
                        val appContext = context.applicationContext
                        YoutubeDL.getInstance().init(appContext)
                        FFmpeg.getInstance().init(appContext)
                        isInitialized = true
                        Log.d(TAG, "YoutubeDL and FFmpeg initialized successfully.")
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to initialize YoutubeDL / FFmpeg", e)
                        throw e
                    }
                }
            }
        }
        // Refreshing the yt-dlp binary can take many seconds over the network;
        // it must never sit on the critical path of a download or a preview.
        scheduleBinaryUpdate(context.applicationContext)
    }

    @Volatile
    private var updateScheduled = false

    private fun scheduleBinaryUpdate(context: Context) {
        if (updateScheduled) return
        updateScheduled = true
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateYtDlpBinary(context)
            } catch (e: Exception) {
                Log.w(TAG, "yt-dlp binary update skipped", e)
            } finally {
                updateScheduled = false
            }
        }
    }

    private fun updateYtDlpBinary(context: Context) {
        val preferences = context.getSharedPreferences(TAG, Context.MODE_PRIVATE)
        val lastUpdate = preferences.getLong(LAST_UPDATE_KEY, 0L)
        if (System.currentTimeMillis() - lastUpdate < UPDATE_INTERVAL_MS) return

        val binaryDirectory = File(
            File(context.noBackupFilesDir, YoutubeDL.baseName),
            YoutubeDL.ytdlpDirName
        )
        check(binaryDirectory.exists() || binaryDirectory.mkdirs()) {
            "Unable to create yt-dlp binary directory"
        }

        val temporaryFile = File.createTempFile("yt-dlp", ".tmp", binaryDirectory)
        val connection = URL(LATEST_BINARY_URL).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15000
            connection.readTimeout = 30000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("User-Agent", "YTDownloader/1.0.1")
            check(connection.responseCode == HttpURLConnection.HTTP_OK) {
                "yt-dlp update failed with HTTP ${connection.responseCode}"
            }
            connection.inputStream.use { input ->
                temporaryFile.outputStream().use { output -> input.copyTo(output) }
            }
            check(temporaryFile.length() > 1_000_000) { "Downloaded yt-dlp binary is incomplete" }
            Files.move(
                temporaryFile.toPath(),
                File(binaryDirectory, YoutubeDL.ytdlpBin).toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE
            )
            preferences.edit().putLong(LAST_UPDATE_KEY, System.currentTimeMillis()).apply()
            Log.d(TAG, "yt-dlp binary updated successfully")
        } finally {
            connection.disconnect()
            temporaryFile.delete()
        }
    }

    private const val LATEST_BINARY_URL = "https://github.com/yt-dlp/yt-dlp/releases/latest/download/yt-dlp"
    private const val LAST_UPDATE_KEY = "last_binary_update"
    private const val UPDATE_INTERVAL_MS = 24 * 60 * 60 * 1000L
}
