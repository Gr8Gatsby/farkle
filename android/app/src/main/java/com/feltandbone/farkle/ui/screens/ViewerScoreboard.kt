package com.feltandbone.farkle.ui.screens

import com.feltandbone.farkle.ui.theme.uiSp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.model.Game
import com.feltandbone.farkle.model.Player
import com.feltandbone.farkle.ui.components.Avatar
import com.feltandbone.farkle.ui.components.CountingNumber
import com.feltandbone.farkle.ui.components.grouped
import com.feltandbone.farkle.ui.theme.Felt
import com.feltandbone.farkle.ui.theme.Gold
import com.feltandbone.farkle.ui.theme.InstrumentSerif
import com.feltandbone.farkle.ui.theme.JetBrainsMono
import com.feltandbone.farkle.ui.theme.Paper
import com.feltandbone.farkle.ui.theme.PlexSans
import com.feltandbone.farkle.ui.theme.Walnut

@Composable
internal fun ScoreboardView(
    game: Game,
    roomCode: String?,
    myId: String?,
    hostQuit: Boolean,
    onPick: (String) -> Unit,
    onClose: () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(Felt)) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.06f), Color.Transparent, Color.Black.copy(alpha = 0.30f))),
            ),
        )

        if (game.endedAt != null) {
            WinCelebration(game, onClose)
        } else {
            Column(Modifier.fillMaxSize().statusBarsPadding()) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(top = 10.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(game.name, color = Paper, fontFamily = InstrumentSerif, fontStyle = FontStyle.Italic, fontSize = 22.uiSp)
                        Text(
                            (roomCode?.let { "room $it · " } ?: "") + "target ${game.targetScore.grouped()}",
                            color = Paper.copy(alpha = 0.6f), fontFamily = PlexSans, fontSize = 10.uiSp,
                        )
                    }
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(Gold))
                    Spacer(Modifier.width(6.dp))
                    Text("LIVE", color = Gold, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 10.uiSp, letterSpacing = 1.4.sp)
                }

                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp).padding(top = 6.dp)) {
                    if (game.isInFinalRound) {
                        FinalRoundBanner(game)
                        Spacer(Modifier.height(14.dp))
                    }
                    StandingsList(game, myId, onPick)
                    Spacer(Modifier.height(14.dp))
                    LiveFeed(game)
                    Spacer(Modifier.height(12.dp))
                }

                Text(
                    "Leave scoreboard",
                    color = Paper.copy(alpha = 0.7f),
                    fontFamily = PlexSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.uiSp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onClose).padding(vertical = 16.dp),
                )
            }
        }

        if (hostQuit) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.clip(RoundedCornerShape(18.dp)).background(Felt).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Host ended the game.", color = Paper, fontFamily = InstrumentSerif, fontStyle = FontStyle.Italic, fontSize = 24.uiSp)
                    Spacer(Modifier.height(12.dp))
                    Text("Done", color = Gold, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onClose).padding(8.dp))
                }
            }
        }
    }
}

@Composable
private fun FinalRoundBanner(game: Game) {
    val active = game.activePlayer
    val bar = game.scoreToBeat ?: game.targetScore
    val needs = active?.let { bar - it.bankedScore + 50 }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.Black.copy(alpha = 0.30f))
            .border(BorderStroke(1.dp, Gold.copy(alpha = 0.45f)), RoundedCornerShape(16.dp)).padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Gold), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Flag, null, tint = Walnut, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("FINAL ROUND", color = Gold, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 11.uiSp, letterSpacing = 1.6.sp)
                if (active != null && needs != null && needs > 0) {
                    Text("${active.name} needs ${needs.grouped()} to win", color = Paper, fontFamily = PlexSans, fontWeight = FontWeight.Bold, fontSize = 18.uiSp)
                }
            }
        }
        if (active != null && needs != null && needs > 0) {
            Spacer(Modifier.height(8.dp))
            Text(comboSuggestion(needs, active.id), color = Paper.copy(alpha = 0.6f), fontFamily = InstrumentSerif, fontStyle = FontStyle.Italic, fontSize = 16.uiSp)
        }
    }
}

@Composable
private fun StandingsList(game: Game, myId: String?, onPick: (String) -> Unit) {
    val ranked = game.orderedPlayers.sortedByDescending { it.bankedScore }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.Black.copy(alpha = 0.22f))
            .border(BorderStroke(0.5.dp, Paper.copy(alpha = 0.06f)), RoundedCornerShape(16.dp)),
    ) {
        ranked.forEachIndexed { idx, p ->
            StandingsRow(game, p, idx + 1, myId, onPick)
            if (idx < ranked.size - 1) Box(Modifier.fillMaxWidth().height(0.5.dp).background(Paper.copy(alpha = 0.06f)))
        }
    }
}

@Composable
private fun StandingsRow(game: Game, player: Player, rank: Int, myId: String?, onPick: (String) -> Unit) {
    val isActive = player.id == game.activePlayer?.id
    val isMe = player.id == myId
    val pending = if (isActive) game.pendingTurnScore else 0
    val avatarSize = if (isActive) 40.dp else 28.dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isActive) Modifier.border(BorderStroke(1.5.dp, Gold.copy(alpha = 0.6f)), RoundedCornerShape(12.dp)) else Modifier)
            .background(if (isActive) Color.Black.copy(alpha = 0.15f) else Color.Transparent)
            .then(if (myId == null) Modifier.clickable { onPick(player.id) } else Modifier)
            .padding(horizontal = 14.dp, vertical = if (isActive) 14.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(avatarSize), contentAlignment = Alignment.Center) {
            if (isActive) Icon(Icons.Filled.Casino, null, tint = Gold, modifier = Modifier.size(avatarSize * 0.55f))
            else Avatar(player, size = avatarSize)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(player.name, color = Paper, fontFamily = PlexSans, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium, fontSize = if (isActive) 16.uiSp else 14.uiSp)
                if (isMe) {
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.clip(RoundedCornerShape(3.dp)).background(Paper).padding(horizontal = 5.dp, vertical = 2.dp)) {
                        Text("YOU", color = Felt, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 8.uiSp, letterSpacing = 0.6.sp)
                    }
                }
            }
            if (isActive && pending > 0) {
                Text("+${pending.grouped()}", color = Gold, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 11.uiSp)
            }
        }
        CountingNumber(value = player.bankedScore, fontSize = if (isActive) 28.uiSp else 18.uiSp, color = Paper)
        Spacer(Modifier.width(8.dp))
        Box(Modifier.clip(RoundedCornerShape(5.dp)).background(if (rank == 1) Gold.copy(alpha = 0.8f) else Paper.copy(alpha = 0.08f)).padding(horizontal = 6.dp, vertical = 3.dp)) {
            Text(ordinal(rank), color = if (rank == 1) Walnut else Paper.copy(alpha = 0.6f), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 10.uiSp)
        }
    }
}
