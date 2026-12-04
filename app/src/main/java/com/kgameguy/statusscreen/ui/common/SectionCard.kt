package com.kgameguy.statusscreen.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)

    Box(Modifier.fillMaxWidth().padding(top = 15.dp, end = 4.dp, bottom = 4.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .hardShadow(colors.outlineVariant, shape)
                .background(colors.surface, shape)
                .border(3.dp, colors.outline, shape)
                .padding(start = 18.dp, end = 18.dp, top = 28.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
        Text(
            title,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onPrimary,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 14.dp, y = (-15).dp)
                .background(colors.primary, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 3.dp),
        )
    }
}
