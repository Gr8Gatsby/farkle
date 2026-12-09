package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.feltandbone.farkle.model.HouseRules
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

@Composable
fun ScoreHelperSheet(rules: HouseRules, onClear: () -> Unit = {}, modifier: Modifier = Modifier, onAdd: (Int, Boolean) -> Unit) {
    val picks = remember { mutableStateListOf<ScoreCombo>() }
    var lesson by remember { mutableStateOf(false) }
    val total = picks.sumOf { it.points }
    Column(modifier.fillMaxWidth().heightIn(max = 680.dp).padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Eyebrow(if (lesson) "One turn" else "Scoring dice", modifier = Modifier.weight(1f))
            if (lesson) TextButton(onClick = { lesson = false }) { Text("Back") }
            else IconButton(onClick = { lesson = true }) { Icon(Icons.AutoMirrored.Filled.MenuBook, "How to play", tint = Walnut) }
        }
        if (lesson) {
            RulesScreen(rules, Modifier.weight(1f))
        } else {
            Row(Modifier.horizontalScroll(rememberScrollState()).heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
                if (picks.isEmpty()) Caption("Select scoring dice")
                picks.toList().forEachIndexed { index, pick ->
                    TextButton(onClick = { picks.removeAt(index) }, modifier = Modifier.semantics { contentDescription = "Remove ${pick.label}, ${pick.points} points" }) { Text("${pick.points.grouped()} ×", color = Walnut) }
                }
            }
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                scoreSections(rules).forEach { (title, rows) ->
                    if (rows.isNotEmpty()) Eyebrow(title, Modifier.padding(vertical = 10.dp))
                    rows.forEach { combo ->
                        val count = picks.count { it.id == combo.id }
                        Row(
                            Modifier.fillMaxWidth().background(if (count > 0) Felt.copy(alpha = 0.08f) else PaperSurface, RoundedCornerShape(10.dp))
                                .clickable { picks.add(combo) }.semantics(mergeDescendants = true) { contentDescription = "Add ${combo.label}, ${combo.points} points. Selected $count times" }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                ScoringDice(combo.groups, if (LocalInterfaceLayout.current.isTablet) 36.dp else 22.dp)
                                combo.caption?.let { Spacer(Modifier.height(5.dp)); Caption(it) }
                            }
                            FittingScoreText(combo.points.grouped(), if (LocalInterfaceLayout.current.isTablet) 24.sp else 15.sp, Walnut, Modifier.width(if (LocalInterfaceLayout.current.isTablet) 110.dp else 70.dp))
                            Text(if (count > 0) "$count" else "+", color = Walnut, modifier = Modifier.padding(start = 8.dp))
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
            if (picks.sumOf { it.dice } >= 6) Caption("Hot dice · roll all six again")
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { picks.clear(); onClear() }, enabled = picks.isNotEmpty()) { Text("Clear") }
                PrimaryButton("Add +${total.grouped()}", Modifier.weight(1f), enabled = total > 0) { onAdd(total, picks.sumOf { it.dice } >= 6) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
