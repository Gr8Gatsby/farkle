package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.model.Game
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

@Composable
fun FarkleConfirmSheet(game: Game, onCancel: () -> Unit, onConfirm: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        DisplayTitle("Farkle?", size = 28, italic = true)
        Row(verticalAlignment = Alignment.CenterVertically) {
            FittingScoreText("${game.pendingTurnScore.grouped()} → 0", 26.uiSp, Crimson, Modifier.weight(1f))
            Caption("This turn")
        }
        Caption("Saved ${(game.activePlayer?.bankedScore ?: 0).grouped()}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton("Keep rolling", Modifier.weight(1f), onClick = onCancel)
            PrimaryButton("Farkle", Modifier.weight(1f).semantics { contentDescription = "Confirm Farkle" }, color = Crimson, onClick = onConfirm)
        }
    }
}
