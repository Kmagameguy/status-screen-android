package com.kgameguy.statusscreen.ui.common

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ScrollFadeRow(
    modifier: Modifier = Modifier,
    fadeWidth: Dp = 36.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val scroll = rememberScrollState()
    val chevronColor = MaterialTheme.colorScheme.primary

    Box(modifier) {
        Row(
            Modifier
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    val width = fadeWidth.toPx()
                    if (scroll.canScrollBackward) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.Black), startX = 0f, endX = width,
                            ),
                            size = Size(width, size.height),
                            blendMode = BlendMode.DstIn,
                        )
                    }
                    if (scroll.canScrollForward) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Black, Color.Transparent), startX = size.width - width, endX = size.width,
                            ),
                            topLeft = Offset(size.width - width, 0f),
                            size = Size(width, size.height),
                            blendMode = BlendMode.DstIn,
                        )
                    }
                }
                .horizontalScroll(scroll),
            content = content,
        )

        if (scroll.canScrollBackward) {
            Text("‹", Modifier.align(Alignment.CenterStart).padding(start = 2.dp), color = chevronColor, fontSize = 22.sp)
        }
        if (scroll.canScrollForward) {
            Text("›", Modifier.align(Alignment.CenterEnd).padding(end = 2.dp), color = chevronColor, fontSize = 22.sp)
        }
    }
}
