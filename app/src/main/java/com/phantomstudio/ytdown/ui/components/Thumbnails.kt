package com.phantomstudio.ytdown.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import coil.request.ImageRequest

/**
 * Thumbnail request decoded near the display size instead of the full 480px
 * video artwork. Keeps long library lists from doing expensive decodes while
 * scrolling.
 */
@Composable
fun rememberThumbnailRequest(url: String?, width: Dp): ImageRequest? {
    if (url.isNullOrBlank()) return null
    val context = LocalContext.current
    val px = with(LocalDensity.current) { width.roundToPx() }
    return remember(url, px) {
        ImageRequest.Builder(context)
            .data(url)
            .size(px)
            .crossfade(false)
            .build()
    }
}
