package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.model.Game
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

// Keep the dedicated 350 shortcut: a tribute to Kevin's mom.
private val pendingChips = listOf(50, 100, 300, 350, 500, 1000, 1500)

@Composable
fun PendingTurnCard(
    game: Game, onQuickAdd: (Int) -> Unit, onClear: () -> Unit, onFarkle: () -> Unit,
    modifier: Modifier = Modifier, onGuide: (() -> Unit)? = null, onBank: (() -> Unit)? = null,
) {
    var custom by remember { mutableStateOf(false) }
    val tablet = LocalInterfaceLayout.current.isTablet
    val pending = game.pendingTurnScore
    val required = game.rules.mustOpenWith
    val blocked = required != null && game.activePlayer?.bankedScore == 0 && pending < required
    Column(modifier.fillMaxWidth().background(PaperSurface).padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CountingNumber(pending, if (tablet) 44.sp else 32.sp, Ink, Modifier.weight(1f).semantics { contentDescription = "$pending points this turn" }, fontFamily = InstrumentSerif, textAlign = androidx.compose.ui.text.style.TextAlign.Start)
            TextButton(onClick = onClear, enabled = pending > 0) { Text("Clear", color = Ink3, fontSize = if (tablet) 20.sp else 13.sp) }
            onGuide?.let { IconButton(onClick = it) { Icon(Icons.AutoMirrored.Filled.MenuBook, "Scoring guide", tint = Walnut, modifier = Modifier.size(if (tablet) 26.dp else 20.dp)) } }
        }
        (pendingChips.map { it as Int? } + listOf(null)).chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                row.forEach { value -> ValueChip(value?.grouped() ?: "Other", Modifier.weight(1f)) { if (value == null) custom = true else onQuickAdd(value) } }
            }
            Spacer(Modifier.height(7.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            onBank?.let { bank ->
                PrimaryButton(if (pending == 0) "Bank" else if (blocked) "Opens at $required" else "Bank ${pending.grouped()}", Modifier.weight(1f), enabled = pending > 0 && !blocked,
                    subtext = if (pending == 0) "Add points first" else if (blocked) "${(required!! - pending).grouped()} more" else "→ ${((game.activePlayer?.bankedScore ?: 0) + pending).grouped()}", inlineSubtext = true, onClick = bank)
            }
            SecondaryButton("Farkle", Modifier.weight(1f), color = Crimson, large = tablet, tonal = true, onClick = onFarkle)
        }
    }
    if (custom) CustomScoreDialog(onDismiss = { custom = false }, onAdd = { onQuickAdd(it); custom = false })
}

@Composable
private fun CustomScoreDialog(onDismiss: () -> Unit, onAdd: (Int) -> Unit) {
    var value by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Add points") }, text = {
        OutlinedTextField(value, { value = it.filter(Char::isDigit).take(5) }, label = { Text("Points") }, singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
    }, confirmButton = { TextButton(onClick = { value.toIntOrNull()?.let(onAdd) }, enabled = (value.toIntOrNull() ?: 0) > 0) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}
