package com.kgameguy.statusscreen.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.model.entity.BpCategory

@StringRes
fun BpCategory.labelRes(): Int {
    return when (this) {
        BpCategory.NORMAL -> R.string.bp_category_normal
        BpCategory.ELEVATED -> R.string.bp_category_elevated
        BpCategory.STAGE_ONE -> R.string.bp_category_stage_one
        BpCategory.STAGE_TWO -> R.string.bp_category_stage_two
    }
}

@Composable
fun BpCategory.color(): Color {
    val dark = isSystemInDarkTheme()

    return when (this) {
        BpCategory.STAGE_TWO -> if (dark) Color(0xFFF87171) else Color(0xFFB91C1C)
        BpCategory.STAGE_ONE -> if (dark) Color(0xFFFB923C) else Color(0xFFC2410C)
        BpCategory.ELEVATED -> if (dark) Color(0xFFFACC15) else Color(0xFFA16207)
        BpCategory.NORMAL -> if (dark) Color(0xFF34D399) else Color(0xFF047857)
    }
}
