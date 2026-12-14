package com.phantomstudio.ytdown.util

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.phantomstudio.ytdown.model.AudioContainer
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object MediaStoreManager {

    private const val TAG = "MediaStoreManager"
    const val DOWNLOAD_DIR_NAME = "YTDownloader"

    /**
     * Gets the base directory for temporary or local downloads
     */
    fun getAppDownloadDir(context: Context): File {
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), DOWNLOAD_DIR_NAME)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * Scans and exports completed audio file into public Music storage via MediaStore
     */
    fun exportToPublicMusicFolder(
        context: Context,
        sourceFile: File,
        title: String,
        artist: String,
        container: AudioContainer
    ): Uri? {
        if (!sourceFile.exists()) return null

        val displayName = "${cleanFileName(title)}.${container.extension}"
        val relativePath = "${Environment.DIRECTORY_MUSIC}/$DOWNLOAD_DIR_NAME"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Audio.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Audio.Media.TITLE, title)
                put(MediaStore.Audio.Media.ARTIST, artist)
                put(MediaStore.Audio.Media.MIME_TYPE, container.mimeType)
                put(MediaStore.Audio.Media.RELATIVE_PATH, relativePath)
                put(MediaStore.Audio.Media.IS_PENDING, 1)
            }

            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, contentValues)

            if (uri != null) {
                try {
                    resolver.openOutputStream(uri)?.use { outputStream ->
                        FileInputStream(sourceFile).use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }
                    contentValues.clear()
                    contentValues.put(MediaStore.Audio.Media.IS_PENDING, 0)
                    resolver.update(uri, contentValues, null, null)
                    Log.d(TAG, "Exported $displayName to MediaStore successfully: $uri")
                    return uri
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to copy audio to MediaStore", e)
                    resolver.delete(uri, null, null)
                }
            }
        } else {
            // Pre-Android 10: Copy directly to public Music directory and run scanner
            val publicDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), DOWNLOAD_DIR_NAME)
            if (!publicDir.exists()) publicDir.mkdirs()
            val targetFile = File(publicDir, displayName)

            try {
                FileInputStream(sourceFile).use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                }
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(targetFile.absolutePath),
                    arrayOf(container.mimeType),
                    null
                )
                return Uri.fromFile(targetFile)
            } catch (e: Exception) {
                Log.e(TAG, "Legacy public export failed", e)
            }
        }
        return null
    }

    fun cleanFileName(fileName: String): String {
        return fileName.replace("[\\\\/:*?\"<>|]".toRegex(), "_").trim()
    }
}
