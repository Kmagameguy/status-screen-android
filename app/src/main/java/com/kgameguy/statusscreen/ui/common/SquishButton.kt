package com.kgameguy.statusscreen.ui.common

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

@Composable
fun SquishButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val scale = squishScale(interaction)

    Button(
        onClick           = onClick,
        modifier          = modifier.scaledBy(scale),
        enabled           = enabled,
        interactionSource = interaction,
        content           = content,
    )
}
