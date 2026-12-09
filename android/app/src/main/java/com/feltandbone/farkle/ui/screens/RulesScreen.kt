package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.model.HouseRules
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

@Composable
fun RulesScreen(rules: HouseRules, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        DisplayTitle("One turn", size = 38)
        TurnLesson()
        rules.mustOpenWith?.let { Caption("First bank ≥${it.grouped()}") }
        scoreSections(rules).forEach { (title, rows) ->
            if (rows.isNotEmpty()) Eyebrow(title)
            rows.forEach { combo ->
                Row(Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = "${combo.label}, ${combo.points} points" }, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        ScoringDice(combo.groups, if (LocalInterfaceLayout.current.isTablet) 36.dp else 22.dp)
                        combo.caption?.let { Spacer(Modifier.height(5.dp)); Caption(it) }
                    }
                    FittingScoreText(combo.points.grouped(), if (LocalInterfaceLayout.current.isTablet) 24.sp else 15.sp, Walnut, Modifier.width(if (LocalInterfaceLayout.current.isTablet) 110.dp else 75.dp))
                }
                HorizontalDivider(color = Walnut.copy(alpha = 0.12f))
            }
        }
        Caption("Special combinations and the first-bank minimum can be changed in House rules.")
        Spacer(Modifier.height(24.dp))
    }
}
