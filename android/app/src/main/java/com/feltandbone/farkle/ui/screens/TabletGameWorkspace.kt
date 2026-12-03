package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.model.ActionLogEntry
import com.feltandbone.farkle.model.Game

@Composable
internal fun TabletGameWorkspace(game: Game, referenceVisible: Boolean, onToggleReference: () -> Unit,
    onEditPlayers: () -> Unit, onEditAction: (ActionLogEntry) -> Unit, onAdd: (Int, Boolean) -> Unit,
    onGuide: () -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.padding(horizontal = 24.dp).padding(top = 8.dp)) {
        val landscape = maxWidth >= 952.dp // 1,000 pt workspace less its horizontal insets.
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                TabletStandingsBoard(game, landscape, onEditPlayers)
                RecentActionsLog(game, onEditAction, spacious = true)
                Spacer(Modifier.height(20.dp))
            }
            if (landscape && referenceVisible) TabletScoringReference(game.rules, onAdd, onGuide, onToggleReference)
        }
    }
}
