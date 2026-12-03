package com.feltandbone.farkle.ui.screens

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.model.*
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

@Composable
internal fun StandingsLadder(game: Game, onEdit: () -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Eyebrow("At the table", Modifier.weight(1f))
            TextButton(onClick = onEdit) {
                Icon(Icons.Default.Group, null, Modifier.size(20.dp), tint = Walnut)
                Spacer(Modifier.width(6.dp)); Text("Players", color = Walnut, fontSize = 12.uiSp)
            }
        }
        Column(Modifier.clip(RoundedCornerShape(16.dp)).background(PaperSurface)) {
            game.orderedPlayers.forEachIndexed { index, player ->
                CompactPlayerRow(game, player)
                if (index < game.players.lastIndex) HorizontalDivider(color = Walnut.copy(alpha = 0.08f))
            }
        }
    }
}

@Composable
private fun CompactPlayerRow(game: Game, player: Player) {
    val active = player.id == game.activePlayer?.id
    val shown by animateIntAsState(player.bankedScore, tween(800, easing = EaseOutCubic), label = "compact-score-progress")
    Column(Modifier.background(if (active) Walnut.copy(alpha = 0.07f) else androidx.compose.ui.graphics.Color.Transparent)
        .clearAndSetSemantics { contentDescription = "${player.name}, ${player.bankedScore} banked${if (active) ", current turn" else ""}" }) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Avatar(player, size = 28.dp, highlighted = active)
            Text(player.name, fontFamily = PlexSans, color = if (active) Walnut else Ink,
                fontSize = if (active) 16.uiSp else 15.uiSp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            FittingScoreText(shown.grouped(), if (active) 17.uiSp else 15.uiSp, if (active) Walnut else Ink, Modifier.width(88.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
        }
        if (active) Box(Modifier.fillMaxWidth((shown.toFloat() / maxOf(1, game.targetScore)).coerceIn(0f, 1f)).height(3.dp).background(Felt.copy(alpha = 0.5f)))
    }
}
