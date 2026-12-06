package com.kgameguy.statusscreen.ui.day

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.model.format.formatCount
import com.kgameguy.statusscreen.ui.common.SegmentedBar
import com.kgameguy.statusscreen.ui.common.animatedCount

internal enum class CalorieStatus {
    Under, At, Over;

    companion object {
        const val AT_GOAL_TOLERANCE = 0.05

        fun of(consumed: Int, goal: Int): CalorieStatus {
            if (goal <= 0) return Under
            val ratio = consumed.toDouble() / goal
            return when {
                ratio > 1 + AT_GOAL_TOLERANCE  -> Over
                ratio >= 1 - AT_GOAL_TOLERANCE -> At
                else                           -> Under
            }
        }
    }
}

private data class StatusColors(val fill: Color, val ink: Color)

@Composable
private fun CalorieStatus.colors(): StatusColors {
    val dark = isSystemInDarkTheme()
    return when (this) {
        CalorieStatus.Under -> StatusColors(Color(0xFF3BB36A), if (dark) Color(0xFF7BE0A0) else Color(0xFF17803F))
        CalorieStatus.At    -> StatusColors(Color(0xFFF2B807), if (dark) Color(0xFFFFD866) else Color(0xFF8A5A00))
        CalorieStatus.Over  -> StatusColors(Color(0xFFE5484D), if (dark) Color(0xFFFF8A8E) else Color(0xFFB42318))
    }
}

@Composable
private fun CalorieStatus.label(): String = stringResource(
    when (this) {
        CalorieStatus.Under -> R.string.calories_status_under
        CalorieStatus.At    -> R.string.calories_status_at
        CalorieStatus.Over  -> R.string.calories_status_over
    },
)

@Composable
internal fun CaloriesBar(consumed: Int, goal: Int, remaining: Int) {
    val colors = MaterialTheme.colorScheme
    val status = CalorieStatus.of(consumed, goal)
    val target = status.colors()

    val fill by animateColorAsState(target.fill, label = "calorie-fill")
    val ink by animateColorAsState(target.ink, label = "calorie-ink")

    val progress = if (goal > 0) (consumed.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val shownProgress by animateFloatAsState(
        targetValue   = progress,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label         = "calorie-progress",
    )
    val shownConsumed = animatedCount(consumed)
    val shownRemaining = animatedCount(remaining)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Text(
                stringResource(R.string.calories_consumed_label),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = ink)) { append(formatCount(shownConsumed)) }
                    withStyle(SpanStyle(color = colors.onSurfaceVariant, fontSize = MaterialTheme.typography.bodyMedium.fontSize)) {
                        append(" ")
                        append(stringResource(R.string.calories_of_goal, formatCount(goal)))
                    }
                },
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        SegmentedBar(
            target   = progress,
            shown    = shownProgress,
            fill     = fill,
            track    = colors.primaryContainer,
            modifier = Modifier.fillMaxWidth().height(20.dp),
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.calories_remaining_label),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = Color.Transparent, border = BorderStroke(2.dp, ink)) {
                    Text(
                        status.label(),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = ink,
                    )
                }
                Text(
                    stringResource(R.string.calories_amount, formatCount(shownRemaining)),
                    style = MaterialTheme.typography.titleMedium,
                    color = ink,
                )
            }
        }
    }
}
