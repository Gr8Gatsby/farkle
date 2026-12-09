package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.model.Game
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*
import com.feltandbone.farkle.ui.layout.avoidDisplayCutouts

// Keep the dedicated 350 shortcut: a tribute to Kevin's mom.
private val pendingChips = listOf(50, 100, 300, 350, 500, 1000, 1500)

@Composable
fun PendingTurnCard(
    game: Game, onQuickAdd: (Int) -> Unit, onClear: () -> Unit, onFarkle: () -> Unit,
    modifier: Modifier = Modifier, onGuide: (() -> Unit)? = null, onBank: (() -> Unit)? = null,
    separatePane: Boolean = false,
) {
    var custom by rememberSaveable(game.id) { mutableStateOf(false) }
    val tablet = LocalInterfaceLayout.current.isTablet
    val pending = game.pendingTurnScore
    val required = game.rules.mustOpenWith
    val blocked = required != null && game.activePlayer?.bankedScore == 0 && pending < required
    val keyFont = if (separatePane) 20.sp else if (tablet) 24.sp else 16.sp
    val measurer = rememberTextMeasurer()
    val keyWidth = with(LocalDensity.current) {
        measurer.measure(1500.grouped(), TextStyle(fontFamily = JetBrainsMono, fontSize = keyFont, fontWeight = FontWeight.SemiBold)).size.width.toDp() + 12.dp
    }
    BoxWithConstraints(modifier.fillMaxWidth().background(PaperSurface).testTag("scoring-pad")) {
        val columns = if (maxWidth - 24.dp >= keyWidth * 4 + 21.dp) 4 else 2
        val referenceFits = separatePane && maxHeight > (540 * LocalDensity.current.fontScale).dp && maxWidth >= 360.dp
        val shortPane = separatePane && maxHeight < 450.dp
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (referenceFits) Box(Modifier.avoidDisplayCutouts()) { TurnTrayReference(game.rules, onQuickAdd) }
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (separatePane) {
                    Text("${game.activePlayer?.name ?: "Player"}’s turn", Modifier.fillMaxWidth().avoidDisplayCutouts(), fontFamily = InstrumentSerif, fontSize = if (shortPane) 26.sp else 32.sp, color = Ink, maxLines = 2)
                    if (!shortPane) Text("Pending points", Modifier.fillMaxWidth().avoidDisplayCutouts(), fontFamily = PlexSans, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink2)
                }
                Row(Modifier.fillMaxWidth().avoidDisplayCutouts(), verticalAlignment = Alignment.CenterVertically) {
                    CountingNumber(pending, if (shortPane) 44.sp else if (separatePane) 52.sp else if (tablet) 44.sp else 32.sp, Ink,
                        Modifier.weight(1f).semantics { contentDescription = "$pending points this turn" },
                        fontFamily = InstrumentSerif, textAlign = androidx.compose.ui.text.style.TextAlign.Start)
                    TextButton(onClick = onClear, enabled = pending > 0) { Text("Clear", color = Ink3, fontSize = if (tablet || separatePane) 20.sp else 13.sp) }
                    onGuide?.let { IconButton(onClick = it) { Icon(Icons.AutoMirrored.Filled.MenuBook, "Scoring guide", tint = Walnut, modifier = Modifier.size(if (tablet || separatePane) 26.dp else 20.dp)) } }
                }
                if (separatePane) {
                    if (blocked && pending > 0) Text("${(required!! - pending).grouped()} more to open", Modifier.fillMaxWidth().avoidDisplayCutouts(), color = Ink2, fontFamily = PlexSans, fontSize = 16.sp)
                    else Row(Modifier.fillMaxWidth().avoidDisplayCutouts(), verticalAlignment = Alignment.CenterVertically) {
                        Text("If banked", fontFamily = PlexSans, fontSize = 14.sp, color = Ink2)
                        Spacer(Modifier.width(8.dp))
                        val banked = game.activePlayer?.bankedScore ?: 0
                        FittingScoreText("${banked.grouped()} → ${(banked + pending).grouped()}", 16.sp, Walnut,
                            Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }
                }
                (pendingChips.map { it as Int? } + listOf(null)).chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth().avoidDisplayCutouts(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        row.forEach { value ->
                            ValueChip(value?.grouped() ?: "Other", Modifier.weight(1f)
                                .semantics { contentDescription = if (value == null) "Enter a custom amount" else "Add $value points" },
                                fontSize = keyFont, minHeight = if (separatePane) 56.dp else if (tablet) 60.dp else 48.dp) {
                                if (value == null) custom = true else onQuickAdd(value)
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().avoidDisplayCutouts(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                onBank?.let { bank ->
                    PrimaryButton(if (pending == 0) "Bank" else if (blocked) "Opens at ${required!!.grouped()}" else "Bank ${pending.grouped()}", Modifier.weight(1f).testTag("bank-turn"), enabled = pending > 0 && !blocked,
                        subtext = if (separatePane) null else if (pending == 0) "Add points first" else if (blocked) "${(required!! - pending).grouped()} more" else "→ ${((game.activePlayer?.bankedScore ?: 0) + pending).grouped()}", inlineSubtext = true, onClick = bank)
                }
                SecondaryButton("Farkle", Modifier.weight(1f).testTag("farkle-turn"), color = Crimson, large = tablet || separatePane, tonal = true, onClick = onFarkle)
            }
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
