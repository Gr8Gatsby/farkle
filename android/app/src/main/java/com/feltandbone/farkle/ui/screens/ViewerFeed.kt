package com.feltandbone.farkle.ui.screens

import com.feltandbone.farkle.ui.theme.uiSp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.model.ActionKind
import com.feltandbone.farkle.model.Game
import com.feltandbone.farkle.ui.components.firstName
import com.feltandbone.farkle.ui.components.grouped
import com.feltandbone.farkle.ui.components.timeAgo
import com.feltandbone.farkle.ui.theme.Crimson
import com.feltandbone.farkle.ui.theme.Gold
import com.feltandbone.farkle.ui.theme.Gold2
import com.feltandbone.farkle.ui.theme.JetBrainsMono
import com.feltandbone.farkle.ui.theme.Paper
import com.feltandbone.farkle.ui.theme.PlexSans

@Composable
internal fun LiveFeed(game: Game) {
    val feed = game.orderedActions.reversed().take(8)
    Column {
        Text("LIVE FEED", color = Paper.copy(alpha = 0.55f), fontFamily = PlexSans, fontWeight = FontWeight.Bold, fontSize = 10.uiSp, letterSpacing = 1.6.sp)
        Spacer(Modifier.height(6.dp))
        if (feed.isEmpty()) {
            Text("Watching for the first roll…", color = Paper.copy(alpha = 0.55f), fontFamily = PlexSans, fontSize = 12.uiSp, modifier = Modifier.padding(vertical = 8.dp))
        } else {
            feed.forEach { e ->
                val name = firstName(game.player(e.playerId)?.name ?: "?")
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(alpha = 0.20f)).padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    when (e.kind) {
                        ActionKind.BANK -> {
                            Icon(Icons.Filled.CheckCircle, null, tint = Gold2, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("$name banked", color = Paper, fontFamily = PlexSans, fontSize = 12.uiSp)
                            Spacer(Modifier.width(6.dp))
                            Text("+${e.amount.grouped()}", color = Gold2, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 12.uiSp)
                            if (e.hotDice) {
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Filled.LocalFireDepartment, null, tint = Gold, modifier = Modifier.size(11.dp))
                            }
                        }
                        ActionKind.BUST -> {
                            Icon(Icons.Filled.Cancel, null, tint = Crimson, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("$name farkled", color = Paper, fontFamily = PlexSans, fontSize = 12.uiSp)
                        }
                        ActionKind.START_FINAL_ROUND -> {
                            Icon(Icons.Filled.Flag, null, tint = Gold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("$name triggered the final round", color = Paper, fontFamily = PlexSans, fontSize = 12.uiSp)
                        }
                        ActionKind.END_GAME -> {
                            Icon(Icons.Filled.WorkspacePremium, null, tint = Gold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("$name won the game", color = Paper, fontFamily = PlexSans, fontSize = 12.uiSp)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(timeAgo(e.timestamp), color = Paper.copy(alpha = 0.5f), fontFamily = JetBrainsMono, fontSize = 10.uiSp)
                }
            }
        }
    }
}
