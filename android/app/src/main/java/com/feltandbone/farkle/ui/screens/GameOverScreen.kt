package com.feltandbone.farkle.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.ui.AppViewModel
import com.feltandbone.farkle.ui.layout.avoidDisplayCutouts
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

@Composable
fun GameOverScreen(vm: AppViewModel) {
    val game = vm.activeGame ?: return
    var showShare by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Paper)) {
        Confetti(Modifier.fillMaxSize())
        BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().avoidDisplayCutouts().padding(horizontal = 20.dp)) {
            val wide = maxWidth >= 600.dp && maxWidth >= maxHeight
            val shortWindow = maxHeight < 500.dp
            val compact = maxHeight < 700.dp || !LocalInterfaceLayout.current.isTablet
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Pill("SAVED LOCALLY", background = Paper2, foreground = Walnut)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { vm.finishGameOver() }) { Icon(Icons.Default.Close, "Close", tint = Ink3) }
                }
                if (wide) {
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        WinHero(game, compact = shortWindow, Modifier.weight(1f).fillMaxHeight())
                        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.Center) {
                            WinStandings(game, Modifier.weight(1f, fill = false))
                            WinCorrection { vm.undoLast() }
                        }
                    }
                } else {
                    WinHero(game, compact, Modifier.fillMaxWidth())
                    Column(Modifier.weight(1f)) {
                        WinStandings(game, Modifier.weight(1f, fill = false))
                        WinCorrection { vm.undoLast() }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PrimaryButton("Share the win", Modifier.weight(1f).testTag("share-win")) { showShare = true }
                    SecondaryButton("Rematch", Modifier.weight(1f).testTag("rematch"), color = Felt,
                        large = LocalInterfaceLayout.current.isTablet) { vm.rematch() }
                }
                ReviewInvitation()
            }
        }
    }
    if (showShare) Sheet(onDismiss = { showShare = false }) { ShareWinSheet(game) { showShare = false } }
}

@Composable
private fun WinCorrection(onUndo: () -> Unit) {
    TextButton(onClick = onUndo, modifier = Modifier.fillMaxWidth()) {
        Text("Wait — that's wrong", color = Crimson, fontFamily = PlexSans, fontSize = 14.uiSp)
    }
}

@Composable
private fun Confetti(modifier: Modifier = Modifier) {
    val colors = listOf(Gold, Gold2, Crimson, Felt, Walnut)
    val transition = rememberInfiniteTransition(label = "confetti")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Restart),
        label = "fall",
    )
    val seeds = remember { (0 until 40).map { Triple(it * 0.137f % 1f, (it * 0.31f) % 1f, it % 5) } }
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        seeds.forEach { (x, phase, ci) ->
            val prog = (t + phase) % 1f
            val px = (x + 0.06f * kotlin.math.sin((prog * 8f + x * 10f).toDouble()).toFloat()) * w
            val py = prog * (h + 60f) - 30f
            drawRect(
                color = colors[ci],
                topLeft = Offset(px, py),
                size = androidx.compose.ui.geometry.Size(10f, 16f),
            )
        }
    }
}
