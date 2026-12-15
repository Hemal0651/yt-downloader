package com.phantomstudio.ytdown.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.phantomstudio.ytdown.engine.YoutubeEngine
import com.phantomstudio.ytdown.model.AudioBitrate
import com.phantomstudio.ytdown.model.AudioContainer
import com.phantomstudio.ytdown.model.DownloadItem
import com.phantomstudio.ytdown.model.DownloadStatus
import com.phantomstudio.ytdown.model.VideoMetadata
import com.phantomstudio.ytdown.repository.DownloadRepository
import com.phantomstudio.ytdown.service.DownloadService
import com.phantomstudio.ytdown.ui.components.AudioFormatBottomSheet
import com.phantomstudio.ytdown.ui.theme.Carbon
import com.phantomstudio.ytdown.ui.theme.Coral
import com.phantomstudio.ytdown.ui.theme.Crimson
import com.phantomstudio.ytdown.ui.theme.Graphite
import com.phantomstudio.ytdown.ui.theme.Hairline
import com.phantomstudio.ytdown.ui.theme.IsDarkTheme
import com.phantomstudio.ytdown.ui.theme.Mist
import com.phantomstudio.ytdown.ui.theme.ThemePreferences
import kotlinx.coroutines.launch

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserScreen(
    onDownloadStarted: (AudioContainer) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember { mutableStateOf("https://m.youtube.com") }
    var pageTitle by remember { mutableStateOf("YouTube") }
    var isVideoDetected by remember { mutableStateOf(false) }
    var detectedVideoUrl by remember { mutableStateOf("") }
    var isLoadingPage by remember { mutableStateOf(false) }

    var detectedMetadata by remember { mutableStateOf<VideoMetadata?>(null) }
    var isFetchingMetadata by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }

    fun checkUrlForVideo(url: String) {
        if (YoutubeEngine.isValidYoutubeUrl(url)) {
            isVideoDetected = true
            detectedVideoUrl = url
        } else {
            isVideoDetected = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Browser Navigation Top Bar
        Surface(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
            shape = RoundedCornerShape(20.dp),
            color = Carbon,
            border = BorderStroke(1.dp, Hairline)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        webViewInstance?.let { if (it.canGoBack()) it.goBack() }
                    }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Mist, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = {
                        webViewInstance?.let { if (it.canGoForward()) it.goForward() }
                    }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Forward", tint = Mist, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = {
                        webViewInstance?.reload()
                    }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Mist, modifier = Modifier.size(18.dp))
                    }

                    // Address Bar
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        color = Graphite
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = if (isVideoDetected) pageTitle else currentUrl,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isVideoDetected) Coral else Mist
                            )
                        }
                    }
                    IconButton(onClick = {
                        webViewInstance?.loadUrl("https://m.youtube.com")
                    }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.Home, contentDescription = "Home", tint = Mist, modifier = Modifier.size(18.dp))
                    }
                }

                if (isLoadingPage) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(2.dp),
                        color = Coral,
                        trackColor = Color.Transparent
                    )
                }
            }
        }

        // WebView Container
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Carbon)
        ) {
            AndroidView(
                factory = { ctx ->
                    // The WebView renderer can keep the previous color scheme
                    // across re-creation, so a fresh page may still render dark
                    // in light mode. Detect the mismatch once and reload, which
                    // is exactly what the manual refresh fixes.
                    var themeFixAttempted = false
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.setSupportZoom(true)
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.userAgentString = "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                        isVerticalScrollBarEnabled = false
                        isHorizontalScrollBarEnabled = false
                        overScrollMode = View.OVER_SCROLL_NEVER
                        setBackgroundColor(
                            if (IsDarkTheme) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                        )

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                isLoadingPage = true
                                url?.let {
                                    currentUrl = it
                                    checkUrlForVideo(it)
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isLoadingPage = false
                                url?.let {
                                    currentUrl = it
                                    checkUrlForVideo(it)
                                }
                                view?.title?.let { pageTitle = it }
                                // YouTube's off-canvas drawer is a fixed 360dp panel. On viewports
                                // narrower than that it peeks out ~7dp on the left as a grey strip.
                                // Drop the wrapper's background so the strip blends with the page.
                                view?.evaluateJavascript(
                                    "(function(){if(document.getElementById('ytm-drawer-edge-fix'))return;" +
                                        "var s=document.createElement('style');s.id='ytm-drawer-edge-fix';" +
                                        "s.textContent='.ytmDrawerLayoutContainerDrawerLayout{background:transparent !important}';" +
                                        "document.head.appendChild(s);})()",
                                    null
                                )
                                // After a theme switch the WebView can keep the old
                                // color scheme for its first paint; a single reload is
                                // what the manual refresh did. Also cover a media query
                                // mismatch (e.g. a SYSTEM mode change).
                                val web = view
                                if (!themeFixAttempted && web != null &&
                                    ThemePreferences.consumeBrowserThemeDirty()
                                ) {
                                    themeFixAttempted = true
                                    web.postDelayed({ web.reload() }, 150)
                                } else {
                                    web?.evaluateJavascript(
                                        "(window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches) ? 'dark' : 'light'"
                                    ) { scheme ->
                                        val pageDark = scheme?.contains("dark") == true
                                        if (pageDark != IsDarkTheme && !themeFixAttempted) {
                                            themeFixAttempted = true
                                            web.postDelayed({ web.reload() }, 150)
                                        }
                                    }
                                }
                            }

                            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                                super.doUpdateVisitedHistory(view, url, isReload)
                                url?.let {
                                    currentUrl = it
                                    checkUrlForVideo(it)
                                }
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                super.onReceivedTitle(view, title)
                                title?.let { pageTitle = it }
                            }
                        }

                        loadUrl("https://m.youtube.com")
                        webViewInstance = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Floating Pop-Up Banner & FAB for Audio Download when video is active
            AnimatedDownloadFab(
                visible = isVideoDetected,
                isFetchingMetadata = isFetchingMetadata,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                onClick = {
                    // Open the sheet immediately from data we already have (page title and
                    // video id); the richer metadata (duration/uploader) is fetched in the
                    // background and swapped in when it arrives.
                    val quick = YoutubeEngine.quickMetadata(detectedVideoUrl, pageTitle)
                    detectedMetadata = quick
                    showBottomSheet = true

                    if (!isFetchingMetadata) {
                        isFetchingMetadata = true
                        val targetId = quick.id
                        scope.launch {
                            try {
                                YoutubeEngine.fetchVideoMetadata(context, detectedVideoUrl)
                                    .onSuccess { meta ->
                                        // Ignore stale responses if another video was opened.
                                        if (detectedMetadata?.id == targetId) {
                                            detectedMetadata = meta
                                        }
                                    }
                            } finally {
                                isFetchingMetadata = false
                            }
                        }
                    }
                }
            )
        }
    }

    if (showBottomSheet) {
        AudioFormatBottomSheet(
            metadata = detectedMetadata,
            onDismissRequest = { showBottomSheet = false },
            onConfirmDownload = { container: AudioContainer, bitrate: AudioBitrate ->
                val meta = detectedMetadata ?: return@AudioFormatBottomSheet
                val existing = DownloadRepository.findExistingDownload(meta.url, meta.title, meta.thumbnailUrl)
                if (existing != null) {
                    showBottomSheet = false
                    Toast.makeText(
                        context,
                        if (existing.status == DownloadStatus.COMPLETED) {
                            "Already in your library"
                        } else {
                            "This video is already downloading"
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                    return@AudioFormatBottomSheet
                }
                val downloadId = DownloadRepository.generateId()
                val newItem = DownloadItem(
                    id = downloadId,
                    url = meta.url,
                    title = meta.title,
                    uploader = meta.uploader,
                    thumbnailUrl = meta.thumbnailUrl,
                    container = container,
                    bitrate = bitrate
                )
                DownloadRepository.addDownload(newItem)
                DownloadService.startDownload(
                    context = context,
                    downloadId = downloadId,
                    url = meta.url,
                    title = meta.title,
                    container = container,
                    bitrate = bitrate
                )
                onDownloadStarted(container)
            }
        )
    }
}

@Composable
private fun AnimatedDownloadFab(
    visible: Boolean,
    isFetchingMetadata: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
        modifier = modifier
    ) {
        ExtendedFloatingActionButton(
            onClick = onClick,
            icon = {
                if (isFetchingMetadata) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.MusicNote, contentDescription = null)
                }
            },
            text = { Text("Download Audio", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
            containerColor = Crimson,
            contentColor = Color.White,
            shape = RoundedCornerShape(50)
        )
    }
}
