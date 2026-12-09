package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.model.*
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

@Composable
internal fun RecentActionsLog(game: Game, onEdit: (ActionLogEntry) -> Unit, spacious: Boolean = false) {
    val recent = game.orderedActions.asReversed().take(5)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    if (recent.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Recent turns", fontFamily = PlexSans, color = Ink2, fontWeight = FontWeight.SemiBold,
            fontSize = if (spacious) 18.sp else 12.uiSp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp))
        recent.forEach { action ->
            val player = game.player(action.playerId)
            val value = when (action.kind) {
                ActionKind.BANK -> "+${action.amount.grouped()}"
                ActionKind.BUST -> "Farkle"
                ActionKind.START_FINAL_ROUND -> "Final round"
                ActionKind.END_GAME -> "Winner"
            }
            val valueSize = if (spacious) 24.sp else 14.uiSp
            val valueWidth = with(density) {
                measurer.measure(value, TextStyle(fontFamily = JetBrainsMono, fontSize = valueSize, fontWeight = FontWeight.Bold)).size.width.toDp()
            }.coerceAtMost(if (spacious) 150.dp else 105.dp)
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (spacious) androidx.compose.ui.graphics.Color.Transparent else PaperSurface).clickable(role = Role.Button) { onEdit(action) }
                .clearAndSetSemantics { role = Role.Button; contentDescription = "Edit scoring entry: ${player?.name ?: "Player"} $value${if (action.hotDice) ", hot dice" else ""}"; onClick { onEdit(action); true } }
                .padding(horizontal = 12.dp, vertical = if (spacious) 12.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                if (player != null) Avatar(player, size = if (spacious) 36.dp else 28.dp)
                Column(Modifier.weight(1f)) {
                    Text(player?.name ?: "Player", fontFamily = PlexSans, fontSize = if (spacious) 20.sp else 14.uiSp,
                        fontWeight = FontWeight.SemiBold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(timeAgo(action.timestamp), fontFamily = PlexSans, fontSize = if (spacious) 16.sp else 11.uiSp, color = Ink2, maxLines = 1)
                }
                FittingScoreText(value, valueSize,
                    if (action.kind == ActionKind.BUST) Crimson else Walnut, Modifier.width(valueWidth), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                if (action.hotDice) Icon(Icons.Default.LocalFireDepartment, null, Modifier.size(18.dp), tint = Gold)
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Edit, null, Modifier.size(if (spacious) 32.dp else 26.dp), tint = Walnut)
                }
            }
        }
    }
}
