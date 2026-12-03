package com.feltandbone.farkle.ui.screens

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.model.Game
import com.feltandbone.farkle.model.Player
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

@Composable
internal fun TabletStandingsBoard(game: Game, landscape: Boolean, onEdit: () -> Unit) {
    val columns = if (landscape) minOf(3, game.players.size) else if (game.players.size > 4) 2 else 1
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("At the table", fontFamily = PlexSans, fontSize = 18.sp, color = Ink2, modifier = Modifier.weight(1f))
            TextButton(onClick = onEdit) {
                Icon(Icons.Default.Group, null, Modifier.size(24.dp), tint = Walnut)
                Spacer(Modifier.width(8.dp)); Text("Players", color = Walnut, fontSize = 20.sp)
            }
        }
        game.orderedPlayers.chunked(maxOf(1, columns)).forEach { players ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                players.forEach { player -> TabletScoreCard(game, player, landscape, Modifier.weight(1f)) }
                repeat(columns - players.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun TabletScoreCard(game: Game, player: Player, landscape: Boolean, modifier: Modifier) {
    val active = player.id == game.activePlayer?.id
    // The score and bar always share one presentation value, including Undo and Redo.
    val shown by animateIntAsState(player.bankedScore, tween(800, easing = EaseOutCubic), label = "table-score-progress")
    val foreground = if (active) WalnutInk else Ink
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(if (active) Walnut else PaperSurface)
        .clearAndSetSemantics { contentDescription = "${player.name}, ${player.bankedScore} banked${if (active) ", current turn" else ""}" }) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Avatar(player, size = 40.dp, highlighted = active)
                Text(player.name, fontFamily = PlexSans, fontSize = 23.sp, fontWeight = FontWeight.SemiBold,
                    color = foreground, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (active) Icon(Icons.Default.Casino, null, Modifier.size(22.dp), tint = foreground)
            }
            FittingScoreText(shown.grouped(), if (landscape) 64.sp else 72.sp, foreground, Modifier.fillMaxWidth())
        }
        Box(Modifier.fillMaxWidth().height(10.dp)) {
            Box(Modifier.fillMaxWidth((shown.toFloat() / maxOf(1, game.targetScore)).coerceIn(0f, 1f))
                .height(10.dp).background(if (active) Gold else Felt.copy(alpha = 0.5f)))
        }
    }
}
