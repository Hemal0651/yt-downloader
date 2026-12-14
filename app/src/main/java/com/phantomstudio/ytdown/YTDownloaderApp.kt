package com.phantomstudio.ytdown

import android.app.Application
import com.phantomstudio.ytdown.repository.DownloadRepository
import com.phantomstudio.ytdown.ui.theme.ThemePreferences
import com.phantomstudio.ytdown.util.YoutubeDLInitializer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class YTDownloaderApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        DownloadRepository.initialize(this)
        ThemePreferences.initialize(this)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                YoutubeDLInitializer.init(this@YTDownloaderApp)
            } catch (t: Throwable) {
                // Never let engine setup take the whole app down on launch
                // (e.g. a missing native lib or a minification issue).
                android.util.Log.e("YTDownloaderApp", "Download engine init failed", t)
            }
        }
    }

    companion object {
        lateinit var instance: YTDownloaderApp
            private set
    }
}
