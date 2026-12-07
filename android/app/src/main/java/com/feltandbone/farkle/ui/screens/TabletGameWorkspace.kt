package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.ui.theme.JetBrainsMono
import com.feltandbone.farkle.model.ActionLogEntry
import com.feltandbone.farkle.model.Game

@Composable
internal fun TabletGameWorkspace(game: Game, referenceVisible: Boolean, onToggleReference: () -> Unit,
    onEditPlayers: () -> Unit, onEditAction: (ActionLogEntry) -> Unit, onAdd: (Int, Boolean) -> Unit,
    onGuide: () -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.padding(horizontal = 24.dp).padding(top = 8.dp)) {
        val landscape = maxWidth >= 952.dp // 1,000 pt workspace less its horizontal insets.
        val columns = minOf(if (landscape) 3 else 2, game.players.size).coerceAtLeast(1)
        val rows = (game.players.size + columns - 1) / columns
        val number = rememberTextMeasurer().measure("10,000", TextStyle(fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold, fontSize = if (landscape) 64.sp else 72.sp))
        val cardHeight = with(LocalDensity.current) { number.size.height.toDp() } + 94.dp
        val cardsFit = cardHeight * rows + 56.dp + 14.dp * (rows - 1).coerceAtLeast(0) <= maxHeight
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                if (cardsFit) TabletStandingsBoard(game, landscape, onEditPlayers)
                else StandingsLadder(game, onEditPlayers)
                RecentActionsLog(game, onEditAction, spacious = true)
                Spacer(Modifier.height(20.dp))
            }
            if (landscape && referenceVisible) TabletScoringReference(game.rules, onAdd, onGuide, onToggleReference)
        }
    }
}
