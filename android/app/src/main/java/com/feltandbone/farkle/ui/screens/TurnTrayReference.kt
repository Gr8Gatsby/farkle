package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.model.HouseRules
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

/** A few exact combinations for taller turn panes; the book opens the full guide. */
@Composable
internal fun TurnTrayReference(rules: HouseRules, onAdd: (Int) -> Unit) {
    val sections = scoreSections(rules)
    val entries = sections[0].second + listOf(sections[1].second[0], sections[1].second[4])
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Scoring Dice", fontSize = 18.sp, fontFamily = PlexSans, color = Ink2, fontWeight = FontWeight.SemiBold)
        entries.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { combo ->
                    Row(Modifier.weight(1f).heightIn(min = 48.dp).clickable { onAdd(combo.points) }
                        .semantics(mergeDescendants = true) { contentDescription = "Add ${combo.label}, ${combo.points} points" },
                        verticalAlignment = Alignment.CenterVertically) {
                        ScoringDice(combo.groups, 26.dp)
                        Spacer(Modifier.width(8.dp))
                        FittingScoreText("+${combo.points.grouped()}", 16.sp, Walnut, Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }
                }
            }
        }
    }
}
