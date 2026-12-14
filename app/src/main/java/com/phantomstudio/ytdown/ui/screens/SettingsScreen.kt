package com.phantomstudio.ytdown.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phantomstudio.ytdown.model.AudioBitrate
import com.phantomstudio.ytdown.model.AudioContainer
import com.phantomstudio.ytdown.ui.components.BrandMark
import com.phantomstudio.ytdown.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen() {
    var defaultContainer by remember { mutableStateOf(AudioContainer.MP3) }
    var defaultBitrate by remember { mutableStateOf(AudioBitrate.BEST) }
    val themeMode by ThemePreferences.mode.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Text(
            "Settings",
            color = Paper,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            letterSpacing = (-1).sp
        )
        Spacer(Modifier.height(22.dp))

        SectionLabel("APPEARANCE")
        SettingsCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Rounded.Palette)
                Spacer(Modifier.width(11.dp))
                Column {
                    Text("Theme", color = Paper, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text("Light, dark or follow the system", color = Mist, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeMode.entries.forEach { mode ->
                    val selected = themeMode == mode
                    Text(
                        when (mode) {
                            ThemeMode.SYSTEM -> "System"
                            ThemeMode.LIGHT -> "Light"
                            ThemeMode.DARK -> "Dark"
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) Rose else Graphite)
                            .border(
                                1.dp,
                                if (selected) Crimson else Hairline,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { ThemePreferences.setMode(mode) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        color = if (selected) CoralSoft else Paper.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        SectionLabel("AUDIO")
        SettingsCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Rounded.Tune)
                Spacer(Modifier.width(11.dp))
                Column {
                    Text("Audio preferences", color = Paper, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text("Defaults for new downloads", color = Mist, fontSize = 11.sp)
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("Format", color = Mist, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)
            Spacer(Modifier.height(9.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AudioContainer.entries.forEach { container ->
                    val selected = defaultContainer == container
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
                            .clickable { defaultContainer = container }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        color = if (selected) CoralSoft else Paper.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("Quality", color = Mist, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)
            Spacer(Modifier.height(4.dp))

            AudioBitrate.entries.forEach { bitrate ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { defaultBitrate = bitrate }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = (defaultBitrate == bitrate),
                        onClick = { defaultBitrate = bitrate },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Coral,
                            unselectedColor = Mist.copy(alpha = 0.6f)
                        )
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        bitrate.displayName,
                        color = if (defaultBitrate == bitrate) Paper else Paper.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                        fontWeight = if (defaultBitrate == bitrate) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        SectionLabel("STORAGE")
        SettingsCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Rounded.Folder)
                Spacer(Modifier.width(11.dp))
                Column {
                    Text("Storage location", color = Paper, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text("Music / YTDownloader", color = CoralSoft, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Downloaded audio is scanned into your device's Music library, so it shows up in every music player.",
                color = Mist,
                fontSize = 11.5.sp,
                lineHeight = 17.sp
            )
        }

        Spacer(Modifier.height(14.dp))
        SectionLabel("ABOUT")
        SettingsCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark(boxSize = 42.dp, corner = 14.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("YT Downloader", color = Paper, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text("by Phantom Studio", color = Mist, fontSize = 11.sp)
                }
                Text(
                    "v1.0.1",
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Graphite)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    color = Mist,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(14.dp), tint = Mist)
                Spacer(Modifier.width(6.dp))
                Text(
                    "Built for saving YouTube audio as clean, offline music files.",
                    color = Mist,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        color = Mist,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Carbon)
            .border(1.dp, Hairline, RoundedCornerShape(24.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
private fun IconBadge(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Rose),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp), tint = Coral)
    }
}
