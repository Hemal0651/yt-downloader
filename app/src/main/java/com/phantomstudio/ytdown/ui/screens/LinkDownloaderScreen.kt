package com.phantomstudio.ytdown.ui.screens

import android.content.ClipboardManager
import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.phantomstudio.ytdown.engine.YoutubeEngine
import com.phantomstudio.ytdown.model.*
import com.phantomstudio.ytdown.repository.DownloadRepository
import com.phantomstudio.ytdown.service.DownloadService
import com.phantomstudio.ytdown.ui.components.BrandMark
import com.phantomstudio.ytdown.ui.components.rememberThumbnailRequest
import com.phantomstudio.ytdown.ui.navigation.LocalBottomBarHeightPx
import com.phantomstudio.ytdown.ui.theme.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// ---------------------------------------------------------------------------
// Hero artwork
// ---------------------------------------------------------------------------

@Composable
private fun VinylRecord(rotation: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.graphicsLayer { rotationZ = rotation }) {
        val radius = size.minDimension / 2f
        val hub = center

        drawCircle(Color(0xFF120F13), radius, hub)
        drawCircle(Color(0xFF2B242C), radius, hub, style = Stroke(1.4f))

        repeat(30) { i ->
            val r = radius * (0.962f - i * 0.0242f)
            val alpha = if (i % 5 == 0) 0.42f else 0.18f
            drawCircle(Color(0xFF352D36).copy(alpha = alpha), r, hub, style = Stroke(1f))
        }

        drawCircle(
            Brush.sweepGradient(
                0f to Color.Transparent,
                0.09f to Color.White.copy(alpha = 0.18f),
                0.21f to Color.Transparent,
                0.48f to Color.Transparent,
                0.58f to Color.White.copy(alpha = 0.10f),
                0.70f to Color.Transparent,
                1f to Color.Transparent,
                center = hub
            ),
            radius, hub
        )

        drawCircle(Color(0xFF0B0A0D), radius * 0.365f, hub)
        drawCircle(
            Brush.linearGradient(listOf(Color(0xFFFF7A6B), Color(0xFFE12848))),
            radius * 0.33f, hub
        )
        drawCircle(Color(0xFF1A0F12).copy(alpha = 0.3f), radius * 0.30f, hub, style = Stroke(radius * 0.012f))
        drawCircle(Color(0xFF120E11), radius * 0.028f, hub)
    }
}

@Composable
private fun Waveform(color: Color, modifier: Modifier = Modifier, bars: Int = 27) {
    val transition = rememberInfiniteTransition(label = "waveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    Canvas(modifier) {
        val step = size.width / bars
        val stroke = step * 0.44f
        repeat(bars) { i ->
            val envelope = 0.22f + 0.78f * abs(sin(i * 0.55) * cos(i * 0.19 + 0.8)).toFloat()
            val pulse = 0.72f + 0.28f * sin((phase + i * 0.7).toDouble()).toFloat()
            val h = size.height * 0.5f * envelope * pulse
            val x = (i + 0.5f) * step
            drawLine(color, Offset(x, center.y - h), Offset(x, center.y + h), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}

@Composable
private fun RecordHero() {
    val transition = rememberInfiniteTransition(label = "vinyl")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(28000, easing = LinearEasing), RepeatMode.Restart),
        label = "rotation"
    )

    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1.72f)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(HeroGradient))
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.32f), Color.Transparent),
                    center = Offset(size.width * 0.12f, 0f),
                    radius = size.width * 0.7f
                ),
                radius = size.width * 0.7f,
                center = Offset(size.width * 0.12f, 0f)
            )
        }

        VinylRecord(
            rotation = rotation,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .aspectRatio(1f)
                .offset(x = 46.dp)
        )

        Column(
            Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.fillMaxWidth(0.60f)) {
                Text(
                    "YOUTUBE AUDIO",
                    color = Color(0xFF3A1116),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Save the\nsound.",
                    color = Color(0xFF241016),
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    lineHeight = 34.sp,
                    letterSpacing = (-1.8).sp
                )
            }
            Waveform(
                color = Color(0xFF241016),
                modifier = Modifier.width(152.dp).height(34.dp)
            )
        }
    }
}

@Composable
private fun VideoHero(video: VideoMetadata) {
    Box(
        Modifier
            .fillMaxWidth()
            // Match YouTube's 16:9 artwork so the thumbnail is not cropped.
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(28.dp))
            .background(Graphite)
    ) {
        AsyncImage(
            model = video.thumbnailUrl,
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Ink.copy(alpha = 0.35f), Ink.copy(alpha = 0.97f))
                )
            )
        )
        Row(
            Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(6.dp).background(Coral, CircleShape))
            Spacer(Modifier.width(6.dp))
            // Always white: the pill is dark in both themes.
            Text("YOUTUBE AUDIO", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
        }
        Column(Modifier.align(Alignment.BottomStart).padding(18.dp).fillMaxWidth()) {
            Text(
                video.title,
                color = Paper,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 23.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HeroTag(video.uploader)
                if (video.duration.isNotBlank() && video.duration != "--:--") HeroTag(video.duration)
            }
        }
    }
}

@Composable
private fun HeroTag(text: String) {
    Text(
        text,
        // Dark chip + white text reads on any artwork in both themes.
        color = Color.White.copy(alpha = 0.92f),
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

// ---------------------------------------------------------------------------
// Chrome
// ---------------------------------------------------------------------------

@Composable
private fun HomeHeader() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BrandMark(boxSize = 40.dp, corner = 13.dp)
        Spacer(Modifier.width(11.dp))
        Text(
            "YT Downloader",
            color = Paper,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            letterSpacing = (-0.5).sp
        )
        Spacer(Modifier.weight(1f))
        Row(
            Modifier
                .clip(CircleShape)
                .border(1.dp, Hairline, CircleShape)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(5.dp).background(Coral, CircleShape))
            Spacer(Modifier.width(6.dp))
            Text("AUDIO", color = Mist, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
        }
    }
}

@Composable
private fun LinkField(
    link: String,
    loading: Boolean,
    onLinkChange: (String) -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit
) {
    val focus = LocalFocusManager.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Carbon)
            .border(1.dp, Hairline, RoundedCornerShape(20.dp))
            .padding(start = 16.dp, end = 7.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp), tint = Mist)
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = link,
            onValueChange = onLinkChange,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).padding(end = 6.dp),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Paper, fontSize = 14.sp),
            cursorBrush = SolidColor(Coral),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = {
                focus.clearFocus()
                onSubmit()
            }),
            decorationBox = { field ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (link.isEmpty()) {
                        Text("YouTube link", color = Mist.copy(alpha = 0.8f), fontSize = 14.sp)
                    }
                    field()
                }
            }
        )
        if (link.isNotEmpty()) {
            IconButton(onClick = onClear, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Rounded.Clear, contentDescription = "Clear link", modifier = Modifier.size(18.dp), tint = Mist)
            }
        }
        Button(
            onClick = {
                focus.clearFocus()
                onSubmit()
            },
            enabled = !loading,
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 18.dp),
            modifier = Modifier.height(46.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Crimson,
                contentColor = Color.White,
                disabledContainerColor = Crimson.copy(alpha = 0.55f),
                disabledContentColor = Color.White.copy(alpha = 0.8f)
            )
        ) {
            if (loading) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
            } else {
                Text(
                    if (link.isBlank()) "Paste" else "Preview",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Controls
// ---------------------------------------------------------------------------

@Composable
private fun FormatChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Rose else Carbon)
            .border(1.dp, if (selected) Crimson else Hairline, RoundedCornerShape(14.dp))
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = if (selected) CoralSoft else Paper.copy(alpha = 0.82f),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        trailing?.invoke()
    }
}

@Composable
private fun FormatSelector(
    format: AudioContainer,
    onFormatChange: (AudioContainer) -> Unit
) {
    val quick = listOf(AudioContainer.MP3, AudioContainer.M4A, AudioContainer.OPUS)
    var more by remember { mutableStateOf(false) }

    Column {
        Text(
            "Audio format",
            color = Paper,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            letterSpacing = (-0.4).sp,
            modifier = Modifier.padding(top = 26.dp, bottom = 12.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quick.forEach { option ->
                FormatChip(
                    label = if (option == AudioContainer.OPUS) "Opus" else option.name,
                    selected = format == option,
                    modifier = Modifier.weight(1f),
                    onClick = { onFormatChange(option) }
                )
            }
            Box(Modifier.weight(1f)) {
                FormatChip(
                    label = if (format in quick) "More" else format.name,
                    selected = format !in quick,
                    modifier = Modifier.fillMaxWidth(),
                    trailing = {
                        Icon(
                            Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (format !in quick) CoralSoft else Mist
                        )
                    },
                    onClick = { more = true }
                )
                DropdownMenu(
                    expanded = more,
                    onDismissRequest = { more = false },
                    modifier = Modifier.background(Graphite),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    AudioContainer.entries.filterNot { it in quick }.forEach { other ->
                        DropdownMenuItem(
                            text = { Text(other.displayName, color = Paper, fontSize = 14.sp) },
                            onClick = {
                                onFormatChange(other)
                                more = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QualitySelector(
    quality: AudioBitrate,
    onQualityChange: (AudioBitrate) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    expanded = true
                }
                .padding(horizontal = 2.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Quality", Modifier.weight(1f), color = Mist, fontSize = 14.sp)
            Text(
                if (quality == AudioBitrate.BEST) "Best available" else "${quality.value} kbps",
                color = Paper,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(18.dp), tint = Mist)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Graphite),
            shape = RoundedCornerShape(18.dp)
        ) {
            AudioBitrate.entries.forEach { rate ->
                DropdownMenuItem(
                    text = { Text(rate.displayName, color = Paper, fontSize = 14.sp) },
                    onClick = {
                        onQualityChange(rate)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun RecentTracks(
    items: List<DownloadItem>,
    onOpenLibrary: () -> Unit,
    scrollState: ScrollState
) {
    if (items.isEmpty()) return
    Column(Modifier.padding(top = 26.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Recently added",
                Modifier.weight(1f),
                color = Paper,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                letterSpacing = (-0.4).sp
            )
            Text(
                "See all",
                color = Coral,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onOpenLibrary() }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items, key = { it.id }) { item ->
                Column(
                    Modifier
                        .width(104.dp)
                        .clickable { onOpenLibrary() }
                ) {
                    Box(
                        Modifier
                            .width(104.dp)
                            // 16:9 like the source artwork, so nothing is cropped.
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Graphite)
                    ) {
                        AsyncImage(
                            model = rememberThumbnailRequest(item.thumbnailUrl, 104.dp),
                            contentDescription = null,
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            Modifier
                                .align(Alignment.BottomStart)
                                .padding(7.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(item.container.name, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(7.dp))
                    // Hidden while the screen is at the top so the fold never
                    // shows half a line of text; revealed on first scroll.
                    Column(
                        Modifier.graphicsLayer {
                            alpha = if (scrollState.maxValue == 0 || scrollState.value > 0) 1f else 0f
                        }
                    ) {
                        Text(
                            item.title,
                            color = Paper.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            item.uploader,
                            color = Mist,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

@Composable
fun LinkDownloaderScreen(
    initialUrl: String = "",
    onNavigateToDownloads: () -> Unit,
    onDownloadStarted: (AudioContainer) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var link by rememberSaveable { mutableStateOf(initialUrl) }
    var preview by remember { mutableStateOf<VideoMetadata?>(null) }
    var lookup by remember { mutableStateOf<Job?>(null) }
    var format by rememberSaveable { mutableStateOf(AudioContainer.MP3) }
    var quality by rememberSaveable { mutableStateOf(AudioBitrate.BEST) }
    val downloads by DownloadRepository.downloads.collectAsState()

    fun edit(value: String) {
        lookup?.cancel()
        lookup = null
        preview = null
        link = value
    }

    fun load() {
        if (lookup != null) return
        if (link.isBlank()) {
            val clip = context.getSystemService(ClipboardManager::class.java).primaryClip
            edit(clip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString().orEmpty().trim())
        }
        val url = link.trim()
        if (!YoutubeEngine.isValidYoutubeUrl(url)) {
            Toast.makeText(context, "Enter a YouTube video link", Toast.LENGTH_SHORT).show()
            return
        }
        lookup = scope.launch {
            YoutubeEngine.fetchVideoMetadata(context, url).onSuccess { preview = it }.onFailure {
                Toast.makeText(context, "Could not load video: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
            }
            lookup = null
        }
    }

    LaunchedEffect(initialUrl) {
        if (initialUrl.isNotBlank()) {
            if (link != initialUrl) edit(initialUrl)
            load()
        }
    }

    val completed = remember(downloads) {
        downloads.filter { it.status == DownloadStatus.COMPLETED }
    }

    // The screen already sits above the floating bottom bar, so only the part
    // of the keyboard taller than that bar needs to be padded. Padding the full
    // IME height would overshoot and leave a dead strip above the keyboard.
    val density = LocalDensity.current
    val bottomBarHeightPx = LocalBottomBarHeightPx.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val keyboardOverlap = with(density) {
        (imeBottomPx - bottomBarHeightPx).coerceAtLeast(0).toDp()
    }

    val homeScroll = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .padding(bottom = keyboardOverlap)
            .verticalScroll(homeScroll)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        HomeHeader()
        Spacer(Modifier.height(18.dp))

        val video = preview
        if (video == null) RecordHero() else VideoHero(video)

        Spacer(Modifier.height(20.dp))

        LinkField(
            link = link,
            loading = lookup != null,
            onLinkChange = ::edit,
            onClear = { edit("") },
            onSubmit = ::load
        )

        FormatSelector(format = format, onFormatChange = { format = it })
        QualitySelector(quality = quality, onQualityChange = { quality = it })

        HorizontalDivider(color = Hairline)
        Spacer(Modifier.height(18.dp))

        if (video == null) {
            Text(
                "Or share a video directly from YouTube.",
                color = Mist,
                fontSize = 13.sp
            )
        } else {
            val existingDownload = remember(video.url, video.title, downloads) {
                DownloadRepository.findExistingDownload(video.url, video.title, video.thumbnailUrl)
            }
            val alreadyDownloaded = existingDownload != null
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (alreadyDownloaded) {
                            Brush.horizontalGradient(listOf(Graphite, Graphite))
                        } else {
                            Brush.horizontalGradient(ActionGradient)
                        }
                    )
                    .clickable(enabled = !alreadyDownloaded) {
                        val id = DownloadRepository.generateId()
                        DownloadRepository.addDownload(
                            DownloadItem(id, video.url, video.title, video.uploader, video.thumbnailUrl, format, quality)
                        )
                        DownloadService.startDownload(context, id, video.url, video.title, format, quality)
                        onDownloadStarted(format)
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    if (alreadyDownloaded) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    when {
                        existingDownload == null -> "Download ${format.name}"
                        existingDownload.status == DownloadStatus.COMPLETED -> "Already in your library"
                        else -> "Already downloading"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Saved to Music / YTDownloader",
                Modifier.fillMaxWidth(),
                color = Mist.copy(alpha = 0.7f),
                fontSize = 11.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        RecentTracks(completed.take(6), onNavigateToDownloads, homeScroll)

        Spacer(Modifier.height(28.dp))
    }
}
