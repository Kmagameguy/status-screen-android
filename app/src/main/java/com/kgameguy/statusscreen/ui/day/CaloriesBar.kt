package com.kgameguy.statusscreen.ui.day

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.model.format.formatCount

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
    val statusColors = status.colors()
    val progress = if (goal > 0) (consumed.toFloat() / goal).coerceIn(0f, 1f) else 0f

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Text(
                stringResource(R.string.calories_consumed_label),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = statusColors.ink)) { append(formatCount(consumed)) }
                    withStyle(SpanStyle(color = colors.onSurfaceVariant, fontSize = MaterialTheme.typography.bodyMedium.fontSize)) {
                        append(" ")
                        append(stringResource(R.string.calories_of_goal, formatCount(goal)))
                    }
                },
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(CircleShape)
                .border(2.dp, colors.outline, CircleShape),
            color = statusColors.fill,
            trackColor = colors.primaryContainer,
            strokeCap = StrokeCap.Butt,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.calories_remaining_label),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = Color.Transparent, border = BorderStroke(2.dp, statusColors.ink)) {
                    Text(
                        status.label(),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColors.ink,
                    )
                }
                Text(
                    stringResource(R.string.calories_amount, formatCount(remaining)),
                    style = MaterialTheme.typography.titleMedium,
                    color = statusColors.ink,
                )
            }
        }
    }
}
