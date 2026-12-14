package com.phantomstudio.ytdown.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.phantomstudio.ytdown.R
import com.phantomstudio.ytdown.ui.theme.BrandRed

/**
 * The in-app version of the launcher icon: flat brand red, rounded square,
 * oversized white waveform/download glyph.
 */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    boxSize: Dp = 40.dp,
    corner: Dp = 13.dp,
    markFraction: Float = 0.66f
) {
    Box(
        modifier
            .size(boxSize)
            .clip(RoundedCornerShape(corner))
            .background(BrandRed),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_brand_mark),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(markFraction),
            tint = Color.White
        )
    }
}
