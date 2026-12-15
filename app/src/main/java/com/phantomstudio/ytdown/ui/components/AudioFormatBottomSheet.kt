package com.phantomstudio.ytdown.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.phantomstudio.ytdown.model.AudioBitrate
import com.phantomstudio.ytdown.model.AudioContainer
import com.phantomstudio.ytdown.model.VideoMetadata
import com.phantomstudio.ytdown.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AudioFormatBottomSheet(
    metadata: VideoMetadata?,
    initialContainer: AudioContainer = AudioContainer.MP3,
    initialBitrate: AudioBitrate = AudioBitrate.BEST,
    applyOnly: Boolean = false,
    onDismissRequest: () -> Unit,
    onConfirmDownload: (AudioContainer, AudioBitrate) -> Unit
) {
    var selectedContainer by remember { mutableStateOf(initialContainer) }
    var selectedBitrate by remember { mutableStateOf(initialBitrate) }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = Carbon,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Smoke)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Download options",
                color = Paper,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                letterSpacing = (-0.6).sp
            )

            Spacer(Modifier.height(16.dp))

            metadata?.let { meta ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Graphite)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .width(104.dp)
                            // 16:9 like the source artwork, matching Library and
                            // Recently added, so nothing is cropped.
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Graphite)
                    ) {
                        AsyncImage(
                            model = rememberThumbnailRequest(meta.thumbnailUrl, 104.dp),
                            contentDescription = "Thumbnail",
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = meta.title,
                            color = Paper,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 17.sp
                        )
                        Spacer(Modifier.height(5.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MetaTag(meta.uploader)
                            if (meta.duration.isNotBlank() && meta.duration != "--:--") MetaTag(meta.duration)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            Text(
                "Audio format",
                color = Paper,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AudioContainer.entries.forEach { container ->
                    val selected = selectedContainer == container
                    Text(
                        container.name,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) Rose else Graphite)
                            .border(
                                1.dp,
                                if (selected) Crimson else Hairline,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedContainer = container }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        color = if (selected) CoralSoft else Paper.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Quality",
                color = Paper,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(4.dp))

            AudioBitrate.entries.forEach { bitrate ->
                val selected = selectedBitrate == bitrate
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedBitrate = bitrate }
                        .padding(vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = { selectedBitrate = bitrate },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Coral,
                            unselectedColor = Mist.copy(alpha = 0.6f)
                        )
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        bitrate.displayName,
                        color = if (selected) Paper else Paper.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(Brush.horizontalGradient(ActionGradient))
                    .clickable {
                        onConfirmDownload(selectedContainer, selectedBitrate)
                        onDismissRequest()
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (!applyOnly) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = if (applyOnly) "Apply changes" else "Download audio",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MetaTag(text: String) {
    Text(
        text,
        color = Mist,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .clip(CircleShape)
            .background(Hairline)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}
