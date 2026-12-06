package com.kgameguy.statusscreen.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun SegmentedBar(
    target: Float,
    shown: Float,
    fill: Color,
    track: Color,
    modifier: Modifier = Modifier,
    segments: Int = 20,
    gap: Dp = 2.dp,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small

    Canvas(
        modifier
            .progressSemantics(target)
            .border(2.dp, colors.outline, shape)
            .padding(3.dp),
    ) {
        val gapPx = gap.toPx()
        val segmentWidth = (size.width - gapPx * (segments - 1)) / segments
        val lit = (shown.coerceIn(0f, 1f) * segments).roundToInt()

        for (index in 0 until segments) {
            drawRect(
                color   = if (index < lit) fill else track,
                topLeft = Offset(index * (segmentWidth + gapPx), 0f),
                size    = Size(segmentWidth, size.height),
            )
        }
    }
}
