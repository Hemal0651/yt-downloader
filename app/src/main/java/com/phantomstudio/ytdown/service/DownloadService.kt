package com.phantomstudio.ytdown.service

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.util.Log
import androidx.core.app.NotificationCompat
import com.phantomstudio.ytdown.MainActivity
import com.phantomstudio.ytdown.engine.YoutubeEngine
import com.phantomstudio.ytdown.model.AudioBitrate
import com.phantomstudio.ytdown.model.AudioContainer
import com.phantomstudio.ytdown.model.DownloadStatus
import com.phantomstudio.ytdown.repository.DownloadRepository
import com.phantomstudio.ytdown.util.MediaStoreManager
import com.phantomstudio.ytdown.util.YoutubeDLInitializer
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.ConcurrentHashMap

class DownloadService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val activeJobs = ConcurrentHashMap<String, String>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_START_DOWNLOAD) {
            val downloadId = intent.getStringExtra(EXTRA_DOWNLOAD_ID) ?: return START_NOT_STICKY
            val url = intent.getStringExtra(EXTRA_URL) ?: return START_NOT_STICKY
            val title = intent.getStringExtra(EXTRA_TITLE) ?: "Audio Download"
            val containerName = intent.getStringExtra(EXTRA_CONTAINER) ?: AudioContainer.MP3.name
            val bitrateName = intent.getStringExtra(EXTRA_BITRATE) ?: AudioBitrate.BEST.name

            val container = try { AudioContainer.valueOf(containerName) } catch (e: Exception) { AudioContainer.MP3 }
            val bitrate = try { AudioBitrate.valueOf(bitrateName) } catch (e: Exception) { AudioBitrate.BEST }

            startForegroundServiceNotification(downloadId, title)
            processDownload(downloadId, url, title, container, bitrate)
        } else if (action == ACTION_CANCEL_DOWNLOAD) {
            val downloadId = intent.getStringExtra(EXTRA_DOWNLOAD_ID)
            if (downloadId != null) {
                try {
                    YoutubeDL.getInstance().destroyProcessById(downloadId)
                } catch (e: Exception) {
                    Log.e(TAG, "Error destroying process", e)
                }
                DownloadRepository.markCancelled(downloadId)
                activeJobs.remove(downloadId)
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundServiceNotification(downloadId: String, title: String) {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Downloading YouTube Audio")
            .setContentText(title)
            .setSmallIcon(R.drawable.stat_sys_download)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setProgress(100, 0, true)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    private fun processDownload(
        downloadId: String,
        url: String,
        title: String,
        container: AudioContainer,
        bitrate: AudioBitrate
    ) {
        activeJobs[downloadId] = url
        serviceScope.launch {
            val startedAt = SystemClock.elapsedRealtime()
            try {
                DownloadRepository.updateProgress(
                    downloadId,
                    0f,
                    "Preparing...",
                    "",
                    DownloadStatus.DOWNLOADING
                )
                YoutubeDLInitializer.init(applicationContext)
                Log.d(TAG, "engine ready at +${SystemClock.elapsedRealtime() - startedAt}ms")

                val tempDir = MediaStoreManager.getAppDownloadDir(applicationContext)
                val cleanTitle = MediaStoreManager.cleanFileName(title)
                val outputFileName = "${cleanTitle}_$downloadId"

                DownloadRepository.updateProgress(
                    downloadId,
                    0f,
                    "Connecting...",
                    "",
                    DownloadStatus.DOWNLOADING
                )

                // Walk the strategies from fastest to most compatible. The fast path avoids
                // YouTube's JS player challenge entirely; the fallbacks only run if YouTube
                // refuses the fast client (or the video has no non-HLS audio stream).
                var failure: Exception? = null
                for (strategy in YoutubeEngine.ExtractionStrategy.entries) {
                    try {
                        if (strategy != YoutubeEngine.ExtractionStrategy.FAST) {
                            Log.w(TAG, "extraction strategy ${strategy.name} failed before, retrying")
                            DownloadRepository.updateProgress(
                                downloadId,
                                0f,
                                "Retrying...",
                                "",
                                DownloadStatus.DOWNLOADING
                            )
                            tempDir.listFiles { _, name -> name.startsWith(outputFileName) }
                                ?.forEach { it.delete() }
                        }
                        val request = YoutubeEngine.createDownloadRequest(
                            url = url,
                            outputDir = tempDir.absolutePath,
                            outputFileName = outputFileName,
                            container = container,
                            bitrate = bitrate,
                            strategy = strategy
                        )
                        Log.d(
                            TAG,
                            "yt-dlp start (${strategy.name}) at +${SystemClock.elapsedRealtime() - startedAt}ms"
                        )
                        var firstProgressLogged = false
                        var lastPercent = -1
                        var lastUiUpdate = 0L
                        YoutubeDL.getInstance().execute(request, downloadId) { progress, etaInSeconds, line ->
                            // Negative progress means the line isn't a progress update.
                            if (progress >= 0f) {
                                if (!firstProgressLogged) {
                                    firstProgressLogged = true
                                    Log.d(
                                        TAG,
                                        "first download progress at +${SystemClock.elapsedRealtime() - startedAt}ms"
                                    )
                                }
                                // yt-dlp emits a progress line many times per second. Rebuilding the
                                // notification and re-rendering the list on every line costs real CPU
                                // and slows the transfer, so update at most twice per second.
                                val percent = progress.toInt().coerceIn(0, 100)
                                val now = SystemClock.elapsedRealtime()
                                if (percent != lastPercent || now - lastUiUpdate >= UI_UPDATE_INTERVAL_MS) {
                                    lastPercent = percent
                                    lastUiUpdate = now
                                    val speed = parseSpeed(line)
                                    val etaText = formatEta(etaInSeconds)
                                    DownloadRepository.updateProgress(
                                        id = downloadId,
                                        progress = progress,
                                        speedText = speed.ifBlank { "Connecting..." },
                                        etaText = etaText
                                    )
                                    updateNotificationProgress(title, percent)
                                }
                            }
                        }
                        Log.d(
                            TAG,
                            "yt-dlp finished at +${SystemClock.elapsedRealtime() - startedAt}ms"
                        )
                        failure = null
                        break
                    } catch (e: YoutubeDL.CanceledException) {
                        throw e
                    } catch (e: InterruptedException) {
                        throw e
                    } catch (e: Exception) {
                        failure = e
                        Log.w(TAG, "extraction strategy ${strategy.name} failed: ${e.localizedMessage}")
                    }
                }
                failure?.let { throw it }

                // Look for generated file
                val expectedFile = File(tempDir, "$outputFileName.${container.extension}")
                val fallbackFiles = tempDir.listFiles { _, name -> name.startsWith(outputFileName) }

                val downloadedFile = if (expectedFile.exists()) {
                    expectedFile
                } else fallbackFiles?.firstOrNull()

                if (downloadedFile != null && downloadedFile.exists()) {
                    val mediaUri = MediaStoreManager.exportToPublicMusicFolder(
                        context = applicationContext,
                        sourceFile = downloadedFile,
                        title = title,
                        artist = "YouTube Music",
                        container = container
                    )
                    Log.d(
                        TAG,
                        "exported at +${SystemClock.elapsedRealtime() - startedAt}ms"
                    )
                    val fileSizeText = formatFileSize(downloadedFile.length())
                    val savedPath = mediaUri?.toString() ?: downloadedFile.absolutePath

                    DownloadRepository.markCompleted(
                        id = downloadId,
                        filePath = savedPath,
                        fileSizeText = fileSizeText
                    )
                    // The exported copy in the Music folder is now the source of truth;
                    // keeping the working file around just leaves duplicates on disk.
                    if (mediaUri != null) {
                        downloadedFile.delete()
                    }
                    showCompletionNotification(title, "Audio saved to Music folder")
                } else {
                    DownloadRepository.markFailed(downloadId, "Downloaded file not found after processing")
                }

            } catch (e: YoutubeDL.CanceledException) {
                Log.d(TAG, "Download cancelled for $title")
                // Status was already set to CANCELLED by the cancel intent.
            } catch (e: InterruptedException) {
                Log.d(TAG, "Download interrupted for $title")
            } catch (e: Exception) {
                Log.e(TAG, "Download failed for $title", e)
                DownloadRepository.markFailed(downloadId, e.localizedMessage ?: "Download failed")
            } finally {
                activeJobs.remove(downloadId)
                if (activeJobs.isEmpty()) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                }
            }
        }
    }

    private fun updateNotificationProgress(title: String, progress: Int) {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Downloading: $title")
            .setContentText("$progress%")
            .setSmallIcon(R.drawable.stat_sys_download)
            .setProgress(100, progress, false)
            .setOngoing(true)
            .build()
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun showCompletionNotification(title: String, subtitle: String) {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Download Finished")
            .setContentText("$title ($subtitle)")
            .setSmallIcon(R.drawable.stat_sys_download_done)
            .setOngoing(false)
            .build()
        notificationManager.notify(downloadIdCounter++, notification)
    }

    private fun parseSpeed(line: String?): String {
        if (line == null) return ""
        return SPEED_REGEX.find(line)?.value ?: ""
    }

    private fun formatEta(etaInSeconds: Long): String {
        if (etaInSeconds <= 0) return ""
        val minutes = etaInSeconds / 60
        val seconds = etaInSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    private fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return if (mb >= 1.0) {
            String.format("%.1f MB", mb)
        } else {
            String.format("%.0f KB", kb)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "YouTube Audio Downloads",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notifications for active YouTube audio downloads"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        const val TAG = "DownloadService"
        const val CHANNEL_ID = "yt_download_channel"
        const val NOTIFICATION_ID = 1001
        private var downloadIdCounter = 2000

        private const val UI_UPDATE_INTERVAL_MS = 500L
        private val SPEED_REGEX = "(\\d+(\\.\\d+)?(KiB|MiB|GiB|B)/s)".toRegex()

        const val ACTION_START_DOWNLOAD = "com.phantomstudio.ytdown.START_DOWNLOAD"
        const val ACTION_CANCEL_DOWNLOAD = "com.phantomstudio.ytdown.CANCEL_DOWNLOAD"

        const val EXTRA_DOWNLOAD_ID = "extra_download_id"
        const val EXTRA_URL = "extra_url"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_CONTAINER = "extra_container"
        const val EXTRA_BITRATE = "extra_bitrate"

        fun startDownload(
            context: Context,
            downloadId: String,
            url: String,
            title: String,
            container: AudioContainer,
            bitrate: AudioBitrate
        ) {
            val intent = Intent(context, DownloadService::class.java).apply {
                action = ACTION_START_DOWNLOAD
                putExtra(EXTRA_DOWNLOAD_ID, downloadId)
                putExtra(EXTRA_URL, url)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_CONTAINER, container.name)
                putExtra(EXTRA_BITRATE, bitrate.name)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
