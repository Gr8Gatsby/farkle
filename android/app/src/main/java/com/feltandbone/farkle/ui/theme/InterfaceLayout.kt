package com.feltandbone.farkle.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** Window sizing, shared by screens and inherited by their sheets. */
data class InterfaceLayout(val widthDp: Int = 0) {
    val isTablet get() = widthDp >= 600
    val spacious get() = widthDp >= 740
    val wide get() = widthDp >= 1000
    fun text(compact: Int): Int = if (!isTablet) compact else when {
        compact <= 11 -> 16
        compact <= 13 -> 18
        compact <= 16 -> 20
        compact <= 19 -> 22
        compact <= 24 -> 28
        compact <= 30 -> 36
        else -> compact + 8
    }
}

val LocalInterfaceLayout = staticCompositionLocalOf { InterfaceLayout() }

/** Explicit font sizes follow the same hierarchy as Material's inherited text styles. */
val Int.uiSp: TextUnit
    @Composable get() = LocalInterfaceLayout.current.text(this).sp
