package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.model.*
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

/** Edits a bank receipt and replays all later totals, or undoes from the selected turn. */
@Composable
internal fun EditActionSheet(game: Game, action: ActionLogEntry, onSave: (Int) -> Unit, onUndo: () -> Unit, onCancel: () -> Unit) {
    var entry by remember(action.id) { mutableStateOf(action.amount.toString()) }
    val amount = entry.toIntOrNull() ?: 0
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Eyebrow("Edit scoring entry")
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            game.player(action.playerId)?.let { Avatar(it, size = 44.dp); DisplayTitle(it.name, size = 24) }
        }
        if (action.kind == ActionKind.BANK) {
            Caption("Banked +${action.amount.grouped()}")
            OutlinedTextField(entry, { entry = it.filter(Char::isDigit).take(5) }, label = { Text("Points") },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                textStyle = TextStyle(fontFamily = JetBrainsMono, fontSize = 32.uiSp, color = Ink),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        } else Caption("This entry can be undone.")
        if (action.kind == ActionKind.BANK && game.pendingTurnScore > 0) Caption("Saving resets this turn to 0.")
        if (game.actions.any { it.orderIndex > action.orderIndex }) Caption("Undo also removes later turns.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton("Cancel", Modifier.weight(1f), onClick = onCancel)
            SecondaryButton("Undo", Modifier.weight(1f), color = Crimson, onClick = onUndo)
            if (action.kind == ActionKind.BANK) PrimaryButton("Save", Modifier.weight(1f), enabled = amount > 0 && amount != action.amount) { onSave(amount) }
        }
    }
}
