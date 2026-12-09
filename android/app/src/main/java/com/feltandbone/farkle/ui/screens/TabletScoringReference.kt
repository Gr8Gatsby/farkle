package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.model.HouseRules
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

@Composable
internal fun TabletScoringReference(rules: HouseRules, onAdd: (Int, Boolean) -> Unit, onGuide: () -> Unit, onClose: () -> Unit) {
    Column(Modifier.width(328.dp).fillMaxHeight().clip(RoundedCornerShape(16.dp)).background(PaperSurface)
        .verticalScroll(rememberScrollState()).padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Scoring Dice", fontFamily = PlexSans, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Walnut, modifier = Modifier.weight(1f))
            IconButton(onClick = onGuide) { Icon(Icons.AutoMirrored.Filled.MenuBook, "Full scoring guide", Modifier.size(28.dp), tint = Walnut) }
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Close Scoring Dice", Modifier.size(22.dp), tint = Walnut) }
        }
        scoreSections(rules).forEach { (title, rows) ->
            if (rows.isNotEmpty()) Text(title, fontFamily = PlexSans, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink2)
            rows.forEach { combo ->
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { onAdd(combo.points, combo.dice == 6) }
                    .semantics(mergeDescendants = true) { contentDescription = "Add ${combo.label}, ${combo.points} points" },
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        ScoringDice(combo.groups, 32.dp)
                        combo.caption?.let { Text(it, fontFamily = PlexSans, fontSize = 16.sp, color = Ink2) }
                    }
                    Spacer(Modifier.width(4.dp))
                    FittingScoreText("+${combo.points.grouped()}", 20.sp, Walnut, Modifier.width(80.dp))
                }
                HorizontalDivider(color = Walnut.copy(alpha = 0.1f))
            }
        }
    }
}
