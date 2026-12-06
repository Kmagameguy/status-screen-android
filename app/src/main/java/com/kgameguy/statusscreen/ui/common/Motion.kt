package com.kgameguy.statusscreen.ui.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun animatedCount(target: Int, durationMillis: Int = 600): Int {
    val value by animateIntAsState(
        targetValue   = target,
        animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
        label         = "count",
    )
    return value
}

@Composable
fun squishScale(interactionSource: InteractionSource, pressedScale: Float = 0.94f): State<Float> {
    val pressed by interactionSource.collectIsPressedAsState()

    return animateFloatAsState(
        targetValue   = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label         = "squish",
    )
}

fun Modifier.scaledBy(scale: State<Float>): Modifier {
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

@Stable
class ShakeState {
    internal val offset = Animatable(0f)

    suspend fun shake() {
        offset.snapTo(0f)
        offset.animateTo(
            targetValue   = 0f,
            animationSpec = keyframes {
                durationMillis = 320
                -10f at 40
                10f at 100
                -7f at 160
                7f at 220
                -3f at 270
            },
        )
    }
}

fun Modifier.shake(state: ShakeState): Modifier {
    return graphicsLayer { translationX = state.offset.value.dp.toPx() }
}
