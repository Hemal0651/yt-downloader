package com.phantomstudio.ytdown.ui.screens

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.compose.AsyncImage
import com.phantomstudio.ytdown.model.DownloadItem
import com.phantomstudio.ytdown.model.DownloadStatus
import com.phantomstudio.ytdown.repository.DownloadRepository
import com.phantomstudio.ytdown.service.DownloadService
import com.phantomstudio.ytdown.service.PlaybackService
import com.phantomstudio.ytdown.ui.components.NowPlayingPlayer
import com.phantomstudio.ytdown.ui.components.rememberThumbnailRequest
import com.phantomstudio.ytdown.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsScreen(onPlayerExpandedChange: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val downloadList by DownloadRepository.downloads.collectAsState()

    var activePlayingItem by remember { mutableStateOf<DownloadItem?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var showPlayer by remember { mutableStateOf(false) }

    // The expanded player owns the whole screen, so the floating bottom bar is
    // hidden while it is open. Otherwise it leaves a mismatched strip below the
    // player artwork (and its shadow). Kept in sync in the same event handlers
    // so the insets change together with the player state.
    fun setPlayerExpanded(expanded: Boolean) {
        showPlayer = expanded
        onPlayerExpandedChange(expanded)
    }
    DisposableEffect(Unit) {
        onDispose { onPlayerExpandedChange(false) }
    }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }

    // The mini player must keep rendering the last track while it animates out;
    // if the content goes null immediately the exit fade has nothing to show
    // and the card disappears without any animation.
    var miniPlayerItem by remember { mutableStateOf<DownloadItem?>(null) }
    SideEffect { if (activePlayingItem != null) miniPlayerItem = activePlayingItem }

    // The mini player floats over the list, so the list itself reserves matching
    // bottom padding. Measuring the card keeps the last row able to scroll clear
    // of it regardless of font scale.
    val density = LocalDensity.current
    // Fixed slide distance: deriving it from the content height (the `{ it }`
    // offset) yielded 0 the first time the bar was ever shown, because the
    // card had not been measured yet, so the first play had no animation.
    val miniPlayerSlidePx = with(density) { 96.dp.roundToPx() }
    var miniPlayerHeight by remember { mutableStateOf(76.dp) }
    val listBottomPadding by animateDpAsState(
        targetValue = if (activePlayingItem != null) miniPlayerHeight + 8.dp else 0.dp,
        animationSpec = tween(280),
        label = "listBottomPadding"
    )

    val playable = downloadList.filter { it.status == DownloadStatus.COMPLETED && it.filePath != null }
    val latestPlayable by rememberUpdatedState(playable)

    // Playback lives in PlaybackService (a Media3 MediaSessionService), not in
    // this screen's composition, so it survives navigating away. The UI talks to
    // the service through a MediaController that reconnects on each visit.
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var pendingPlayId by remember { mutableStateOf<String?>(null) }

    fun syncActiveItem(mediaId: String?) {
        activePlayingItem = if (mediaId == null) null else latestPlayable.firstOrNull { it.id == mediaId }
    }

    fun playAudio(item: DownloadItem) {
        if (item.filePath == null) return
        val list = latestPlayable.ifEmpty { listOf(item) }
        val index = list.indexOfFirst { it.id == item.id }.let { if (it >= 0) it else 0 }
        activePlayingItem = item
        isPlaying = true
        val c = controller
        if (c == null) {
            // Service is still binding; play as soon as the controller connects.
            pendingPlayId = item.id
            return
        }
        try {
            c.setMediaItems(list.map(::toPlaybackMediaItem), index, 0L)
            c.prepare()
            c.play()
        } catch (e: Exception) {
            isPlaying = false
            Toast.makeText(context, "Playback error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun togglePlayPause() {
        val c = controller ?: return
        if (c.isPlaying) c.pause() else c.play()
    }

    fun stopPlayback() {
        pendingPlayId = null
        controller?.run {
            stop()
            clearMediaItems()
        }
        activePlayingItem = null
        isPlaying = false
    }

    DisposableEffect(context) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener(
            {
                runCatching { future.get() }.onSuccess { connected ->
                    controller = connected
                }
            },
            ContextCompat.getMainExecutor(context)
        )
        onDispose {
            MediaController.releaseFuture(future)
            controller = null
        }
    }

    DisposableEffect(controller) {
        val c = controller
        if (c == null) {
            onDispose { }
        } else {
            val listener = object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    syncActiveItem(mediaItem?.mediaId)
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        // Park the final track at its start so the play button
                        // restarts it instead of stalling at the end.
                        c.seekTo(c.currentMediaItemIndex.coerceAtLeast(0), 0L)
                        c.pause()
                    }
                }
            }
            c.addListener(listener)
            // Reflect whatever the service is already playing (e.g. after
            // returning to the Library from another tab).
            syncActiveItem(c.currentMediaItem?.mediaId)
            isPlaying = c.isPlaying
            onDispose { c.removeListener(listener) }
        }
    }

    LaunchedEffect(controller, pendingPlayId) {
        val id = pendingPlayId ?: return@LaunchedEffect
        if (controller == null) return@LaunchedEffect
        pendingPlayId = null
        latestPlayable.firstOrNull { it.id == id }?.let { playAudio(it) }
    }

    val currentIndex = playable.indexOfFirst { it.id == activePlayingItem?.id }

    // Feed the player sheet's progress bar while it is open.
    LaunchedEffect(showPlayer, activePlayingItem, controller) {
        val c = controller
        while (showPlayer && activePlayingItem != null) {
            if (c != null) {
                positionMs = c.currentPosition.coerceAtLeast(0L)
                durationMs = c.duration.let { if (it > 0L) it else 0L }
            }
            delay(500)
        }
    }

    Box(Modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Library",
                Modifier.weight(1f),
                color = Paper,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                letterSpacing = (-1).sp
            )
            if (downloadList.isNotEmpty()) {
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(Carbon)
                        .border(1.dp, Hairline, CircleShape)
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(5.dp).background(Coral, CircleShape))
                    Spacer(Modifier.width(6.dp))
                    Text("${downloadList.size} TRACKS", color = Mist, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                }
            }
        }

        if (downloadList.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        androidx.compose.foundation.Canvas(Modifier.size(168.dp)) {
                            val radius = size.minDimension / 2f
                            drawCircle(Color(0xFF111114), radius)
                            repeat(14) { i ->
                                drawCircle(
                                    Color(0xFF28232B).copy(alpha = if (i % 3 == 0) 0.5f else 0.22f),
                                    radius * (0.97f - i * 0.055f),
                                    style = Stroke(1f)
                                )
                            }
                            drawCircle(
                                Brush.linearGradient(listOf(Peach, Coral, Plum)),
                                radius * 0.34f
                            )
                            drawCircle(Color(0xFF0B0A0D), radius * 0.035f)
                        }
                        Icon(Icons.Default.MusicNote, contentDescription = null, modifier = Modifier.size(30.dp), tint = Color(0xFF241016))
                    }
                    Spacer(Modifier.height(22.dp))
                    Text(
                        "Nothing here yet",
                        color = Paper,
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 19.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Paste a link on Home and your tracks\nwill line up here.",
                        color = Mist,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    // Room for the floating mini player so the last row can
                    // scroll fully above it instead of ending at a hard line.
                    bottom = 16.dp + listBottomPadding
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(downloadList, key = { it.id }, contentType = { "track" }) { item ->
                    DownloadCard(
                        item = item,
                        isPlayingThis = (activePlayingItem?.id == item.id && isPlaying),
                        onPlayClick = { playAudio(item) },
                        onPauseClick = { togglePlayPause() },
                        onCancelClick = {
                            val intent = Intent(context, DownloadService::class.java).apply {
                                action = DownloadService.ACTION_CANCEL_DOWNLOAD
                                putExtra(DownloadService.EXTRA_DOWNLOAD_ID, item.id)
                            }
                            context.startService(intent)
                        },
                        onDeleteClick = {
                            if (activePlayingItem?.id == item.id) {
                                stopPlayback()
                                setPlayerExpanded(false)
                            }
                            DownloadRepository.removeDownload(item.id)
                        },
                        onShareClick = {
                            item.filePath?.let { path ->
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = item.container.mimeType
                                    putExtra(Intent.EXTRA_STREAM, Uri.parse(path))
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Audio"))
                            }
                        }
                    )
                }
            }
        }
    }

    // Floats over the list, pinned to the bottom of the content area (just above
    // the nav bar). The wrapper draws nothing: no background, clip or elevation.
    AnimatedVisibility(
        visible = activePlayingItem != null,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(initialOffsetY = { miniPlayerSlidePx }, animationSpec = tween(280)),
        exit = slideOutVertically(targetOffsetY = { miniPlayerSlidePx }, animationSpec = tween(220))
    ) {
        miniPlayerItem?.let { playing ->
            Surface(
                onClick = { setPlayerExpanded(true) },
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .onSizeChanged { miniPlayerHeight = with(density) { it.height.toDp() } },
                color = Carbon,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, Hairline),
                shadowElevation = 0.dp
            ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = playing.thumbnailUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                // Zoom past the 4:3 black bars on hqdefault so
                                // the square holds only artwork.
                                .graphicsLayer {
                                    scaleX = 4f / 3f
                                    scaleY = 4f / 3f
                                },
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                playing.title,
                                color = Paper,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "Now playing · ${playing.uploader}",
                                color = Mist,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(ActionGradient))
                                .clickable { togglePlayPause() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { stopPlayback() }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Mist, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }

        NowPlayingPlayer(
            visible = showPlayer,
            item = activePlayingItem,
            isPlaying = isPlaying,
            positionMs = positionMs,
            durationMs = durationMs,
            hasPrevious = currentIndex > 0,
            hasNext = currentIndex in 0 until playable.lastIndex,
            onDismiss = { setPlayerExpanded(false) },
            onTogglePlay = { togglePlayPause() },
            onSeek = { controller?.seekTo(it) },
            onPrevious = { playable.getOrNull(currentIndex - 1)?.let { playAudio(it) } },
            onNext = { playable.getOrNull(currentIndex + 1)?.let { playAudio(it) } }
        )
    }
}

private fun toPlaybackMediaItem(item: DownloadItem): MediaItem {
    val path = item.filePath ?: ""
    return MediaItem.Builder()
        .setMediaId(item.id)
        .setUri(Uri.parse(path))
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(item.title)
                .setArtist(item.uploader.ifBlank { "YouTube Music" })
                .setAlbumTitle(item.container.name)
                .apply {
                    if (item.thumbnailUrl.isNotBlank()) setArtworkUri(Uri.parse(item.thumbnailUrl))
                }
                .build()
        )
        .build()
}

@Composable
fun DownloadCard(
    item: DownloadItem,
    isPlayingThis: Boolean,
    onPlayClick: () -> Unit,
    onPauseClick: () -> Unit,
    onCancelClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Carbon)
            .border(1.dp, Hairline, RoundedCornerShape(22.dp))
            .padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(84.dp)
                    // Match the 16:9 artwork instead of cropping it into a square.
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Graphite)
            ) {
                AsyncImage(
                    model = rememberThumbnailRequest(item.thumbnailUrl, 84.dp),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.title,
                    color = Paper,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
                )
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        item.container.name,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Rose)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoralSoft,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        item.uploader,
                        color = Mist,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Keep a gap so a long title's ellipsis never touches the play button.
            Spacer(Modifier.width(12.dp))

            when (item.status) {
                DownloadStatus.COMPLETED -> {
                    Box(
                        Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(ActionGradient))
                            .clickable { if (isPlayingThis) onPauseClick() else onPlayClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> {
                    IconButton(onClick = onCancelClick) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel", tint = Mist)
                    }
                }
                else -> {
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Mist)
                    }
                }
            }
        }

        if (item.status == DownloadStatus.DOWNLOADING || item.status == DownloadStatus.QUEUED) {
            Spacer(Modifier.height(11.dp))
            if (item.progress <= 0f) {
                LinearProgressIndicator(
                    Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                    color = Coral,
                    trackColor = Slate
                )
            } else {
                LinearProgressIndicator(
                    progress = { item.progress / 100f },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                    color = Coral,
                    trackColor = Slate
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    if (item.progress <= 0f && item.speedText.isNotBlank()) item.speedText
                    else "${item.progress.toInt()}% ${if (item.speedText.isNotBlank()) "· ${item.speedText}" else ""}",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Coral
                )
                if (item.etaText.isNotBlank()) {
                    Text("ETA ${item.etaText}", fontSize = 10.5.sp, color = Mist)
                }
            }
        } else if (item.status == DownloadStatus.FAILED) {
            Spacer(Modifier.height(7.dp))
            Text(
                "Error: ${item.errorMessage ?: "Download failed"}",
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.error
            )
        } else if (item.status == DownloadStatus.COMPLETED && item.fileSizeText.isNotBlank()) {
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Saved · ${item.fileSizeText}",
                    Modifier.weight(1f),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Mist
                )
                IconButton(onClick = onShareClick, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Share, "Share", tint = Mist, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, "Remove from library", tint = Mist, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
