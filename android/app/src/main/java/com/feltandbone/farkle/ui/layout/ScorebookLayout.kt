package com.feltandbone.farkle.ui.layout

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.*
import androidx.window.layout.FoldingFeature
import com.feltandbone.farkle.ui.theme.InterfaceLayout
import com.feltandbone.farkle.ui.theme.LocalInterfaceLayout

/** Separate at the actual hinge, not the midpoint of an assumed device model. */
@Composable
internal fun ScorebookLayout(
    board: @Composable (separated: Boolean) -> Unit,
    tray: @Composable (separated: Boolean) -> Unit,
) {
    val folds = LocalWindowFolds.current ?: rememberWindowFolds()
    var bounds by remember { mutableStateOf(Rect.Zero) }
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val rtl = direction == LayoutDirection.Rtl
    val currentBoard by rememberUpdatedState(board)
    val currentTray by rememberUpdatedState(tray)
    // Moving the panes preserves scroll positions and the custom-entry dialog.
    val boardContent = remember { movableContentOf<Boolean> { currentBoard(it) } }
    val trayContent = remember { movableContentOf<Boolean> { currentTray(it) } }
    BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
        .onGloballyPositioned { bounds = it.boundsInWindow() }) {
        val availableHeight = maxHeight
        val fold = folds.firstNotNullOfOrNull { feature ->
            val b = feature.bounds
            partitionAtFold(bounds, Rect(b.left.toFloat(), b.top.toFloat(), b.right.toFloat(), b.bottom.toFloat()),
                feature.orientation == FoldingFeature.Orientation.VERTICAL)
        // A flat tablet (or a device that reports no flat fold) still needs room
        // for the whole table. Don't stack a tall keyboard under portrait cards
        // in a short, wide window.
        } ?: if (maxWidth >= 740.dp && maxWidth < 1000.dp && maxWidth >= maxHeight && bounds.width > 0)
            FoldPartition(true, bounds.width / 2, bounds.width / 2) else null
        if (fold == null) {
            Column {
                Box(Modifier.weight(1f).testTag("scorebook-board").avoidDisplayCutouts()) { boardContent(false) }
                // Only the real cutout's vertical span needs clearance. There is no
                // full-height camera gutter around the lower keyboard.
                Box(Modifier.heightIn(max = availableHeight * 0.72f).testTag("scorebook-tray")) { trayContent(false) }
            }
        } else if (fold.vertical) {
            val start = with(density) { fold.start.toDp() }.coerceIn(0.dp, maxWidth)
            val end = with(density) { fold.end.toDp() }.coerceIn(start, maxWidth)
            // The hinge bounds are physical coordinates. Mirror the content and
            // pane roles for RTL without mirroring the measured physical gap.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(Modifier.fillMaxSize()) {
                    CompositionLocalProvider(LocalLayoutDirection provides direction) {
                        Pane(Modifier.width(start).fillMaxHeight(), board = !rtl, boardContent, trayContent)
                    }
                    Spacer(Modifier.width(end - start))
                    CompositionLocalProvider(LocalLayoutDirection provides direction) {
                        Pane(Modifier.weight(1f).fillMaxHeight(), board = rtl, boardContent, trayContent)
                    }
                }
            }
        } else {
            val start = with(density) { fold.start.toDp() }.coerceIn(0.dp, maxHeight)
            val end = with(density) { fold.end.toDp() }.coerceIn(start, maxHeight)
            Column(Modifier.fillMaxSize()) {
                Pane(Modifier.height(start).fillMaxWidth(), true, boardContent, trayContent)
                Spacer(Modifier.height(end - start))
                Pane(Modifier.weight(1f).fillMaxWidth(), false, boardContent, trayContent)
            }
        }
    }
}

@Composable
private fun Pane(modifier: Modifier, board: Boolean,
    boardContent: @Composable (Boolean) -> Unit, trayContent: @Composable (Boolean) -> Unit) {
    BoxWithConstraints(modifier.testTag(if (board) "scorebook-board" else "scorebook-tray")
        .then(if (board) Modifier.avoidDisplayCutouts() else Modifier).padding(8.dp), contentAlignment = Alignment.BottomCenter) {
        // Each pane has its own density. A narrow book page must not inherit a
        // wide tablet's cards or a redundant reference sidebar.
        val metrics = InterfaceLayout(if (maxWidth >= 340.dp) 600 else maxWidth.value.toInt())
        CompositionLocalProvider(LocalInterfaceLayout provides metrics) {
            if (board) boardContent(true) else trayContent(true)
        }
    }
}
