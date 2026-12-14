package com.phantomstudio.ytdown.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.phantomstudio.ytdown.model.DownloadItem
import com.phantomstudio.ytdown.ui.theme.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Full-screen "now playing" view, expanded from the Library mini player.
 * The artwork spins like a record, the glow breathes and the waveform moves
 * while the track is playing.
 */
@Composable
fun NowPlayingPlayer(
    visible: Boolean,
    item: DownloadItem?,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onDismiss: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val haptics = LocalHapticFeedback.current

    BackHandler(enabled = visible) { onDismiss() }

    AnimatedVisibility(
        visible = visible && item != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
    ) {
        val track = item ?: return@AnimatedVisibility

        // Record keeps spinning while playing; the effect is cancelled on pause,
        // which freezes the artwork at its current angle.
        val rotation = remember { Animatable(0f) }
        LaunchedEffect(isPlaying) {
            if (isPlaying) {
                while (true) {
                    rotation.animateTo(
                        targetValue = rotation.value + 360f,
                        animationSpec = tween(durationMillis = 24000, easing = LinearEasing)
                    )
                }
            }
        }

        val glowTransition = rememberInfiniteTransition(label = "glow")
        val glowPulse by glowTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "glowPulse"
        )
        val glowAlpha = if (isPlaying) 0.10f + 0.16f * glowPulse else 0.07f

        Box(
            Modifier
                .fillMaxSize()
                .background(
                    // Starts at the exact color behind the status bar (Ink) so
                    // the edge-to-edge status bar blends into the player.
                    Brush.verticalGradient(
                        0f to Ink,
                        0.16f to if (IsDarkTheme) Color(0xFF1B0A0E) else Rose,
                        0.55f to if (IsDarkTheme) Color(0xFF0C0A0C) else Carbon,
                        1f to Ink
                    )
                )
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Collapse player",
                            tint = Paper,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        "NOW PLAYING",
                        Modifier.weight(1f),
                        color = Mist,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        track.container.name,
                        color = CoralSoft,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Rose)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(Modifier.weight(1f))

                // Artwork --------------------------------------------------
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .size(320.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(Coral.copy(alpha = glowAlpha), Color.Transparent)
                                ),
                                CircleShape
                            )
                    )
                    Box(
                        Modifier
                            .size(264.dp)
                            .graphicsLayer { rotationZ = rotation.value },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Graphite)
                                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                        ) {
                            AsyncImage(
                                model = track.thumbnailUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    // hqdefault is 4:3 with baked-in black bars;
                                    // zooming 4/3 crops them out while the disc
                                    // keeps its exact size and shape.
                                    .graphicsLayer {
                                        scaleX = 4f / 3f
                                        scaleY = 4f / 3f
                                    },
                                contentScale = ContentScale.Crop
                            )
                            Canvas(Modifier.fillMaxSize()) {
                                val radius = size.minDimension / 2f
                                repeat(22) { i ->
                                    drawCircle(
                                        Color.Black.copy(alpha = if (i % 4 == 0) 0.16f else 0.07f),
                                        radius * (0.94f - i * 0.032f),
                                        style = Stroke(1f)
                                    )
                                }
                                drawCircle(
                                    Brush.sweepGradient(
                                        0f to Color.Transparent,
                                        0.10f to Color.White.copy(alpha = 0.10f),
                                        0.22f to Color.Transparent,
                                        0.5f to Color.Transparent,
                                        0.60f to Color.White.copy(alpha = 0.07f),
                                        0.72f to Color.Transparent,
                                        1f to Color.Transparent
                                    ),
                                    radius
                                )
                            }
                        }
                        Box(
                            Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Ink.copy(alpha = 0.86f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(Modifier.size(8.dp).background(Coral, CircleShape))
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

                // Track info ---------------------------------------------
                Text(
                    track.title,
                    color = Paper,
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    lineHeight = 25.sp,
                    letterSpacing = (-0.4).sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    track.uploader,
                    color = Mist,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(18.dp))
                PlayerWave(
                    isPlaying = isPlaying,
                    color = Coral,
                    modifier = Modifier.fillMaxWidth(0.62f).height(26.dp)
                )

                Spacer(Modifier.weight(1f))

                // Seek ---------------------------------------------------
                var dragging by remember { mutableStateOf(false) }
                var dragValue by remember { mutableFloatStateOf(0f) }
                val maxDuration = max(durationMs, 1L)
                val shownPosition = if (dragging) dragValue else positionMs.toFloat()
                Slider(
                    value = shownPosition.coerceIn(0f, maxDuration.toFloat()),
                    onValueChange = {
                        dragging = true
                        dragValue = it
                    },
                    onValueChangeFinished = {
                        onSeek(dragValue.toLong())
                        dragging = false
                    },
                    valueRange = 0f..maxDuration.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = Coral,
                        activeTrackColor = Coral,
                        inactiveTrackColor = Slate,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    )
                )
                Row(Modifier.fillMaxWidth()) {
                    Text(formatTime(if (dragging) dragValue.toLong() else positionMs), color = Mist, fontSize = 10.sp)
                    Spacer(Modifier.weight(1f))
                    Text(formatTime(durationMs), color = Mist, fontSize = 10.sp)
                }

                Spacer(Modifier.height(10.dp))

                // Controls -----------------------------------------------
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPrevious()
                        },
                        enabled = hasPrevious,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(
                            Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous track",
                            tint = if (hasPrevious) Paper else Paper.copy(alpha = 0.25f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(24.dp))
                    Box(
                        Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(ActionGradient))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onTogglePlay()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = isPlaying,
                            transitionSpec = {
                                (fadeIn() + scaleIn(initialScale = 0.6f)) togetherWith
                                    (fadeOut() + scaleOut(targetScale = 0.6f))
                            },
                            label = "playPause"
                        ) { playing ->
                            Icon(
                                if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playing) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(24.dp))
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNext()
                        },
                        enabled = hasNext,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(
                            Icons.Rounded.SkipNext,
                            contentDescription = "Next track",
                            tint = if (hasNext) Paper else Paper.copy(alpha = 0.25f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun PlayerWave(isPlaying: Boolean, color: Color, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "playerWave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    Canvas(modifier) {
        val bars = 33
        val step = size.width / bars
        val stroke = step * 0.42f
        repeat(bars) { i ->
            val envelope = 0.22f + 0.78f * abs(sin(i * 0.51) * cos(i * 0.17 + 0.6)).toFloat()
            val pulse = if (isPlaying) {
                0.55f + 0.45f * sin((phase + i * 0.62).toDouble()).toFloat()
            } else {
                0.45f
            }
            val h = size.height * 0.5f * envelope * pulse
            val x = (i + 0.5f) * step
            drawLine(
                color.copy(alpha = 0.9f),
                Offset(x, center.y - h),
                Offset(x, center.y + h),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
