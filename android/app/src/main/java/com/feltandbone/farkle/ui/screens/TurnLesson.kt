package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

@Composable
internal fun TurnLesson() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Caption("Example · 4,500 already saved")
        Eyebrow("01  Roll six dice")
        Box(Modifier.clearAndSetSemantics { contentDescription = "Three ones, a five, a two and a six" }) {
            ScoringDice(listOf(listOf(1,1,1,5,2,6)), if (LocalInterfaceLayout.current.isTablet) 40.dp else 30.dp)
        }
        Eyebrow("02  Keep what scores")
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clearAndSetSemantics { contentDescription = "Three ones score 300, plus a five scores 50: 350 points. Two dice remain." }) {
            ScoringDice(listOf(listOf(1,1,1), listOf(5)), if (LocalInterfaceLayout.current.isTablet) 40.dp else 30.dp)
            Spacer(Modifier.weight(1f))
            FittingScoreText("350", 32.uiSp, Walnut, Modifier.width(if (LocalInterfaceLayout.current.isTablet) 140.dp else 80.dp))
        }
        Caption("300 + 50 · 2 dice remain")
        Eyebrow("03  Bank or roll again")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Bank", color = Felt, fontFamily = PlexSans, modifier = Modifier.weight(1f))
            FittingScoreText("→ 4,850", 24.uiSp, Felt)
        }
        HorizontalDivider(color = Walnut.copy(alpha = 0.15f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ScoringDice(listOf(listOf(2,3)), if (LocalInterfaceLayout.current.isTablet) 36.dp else 26.dp)
            Text(" → Farkle", color = Crimson, modifier = Modifier.weight(1f))
            FittingScoreText("350 → 0", 19.uiSp, Crimson)
        }
        Caption("Saved 4,500")
        Caption("All six score? Roll all six again.")
        Caption("Target 10,000 · others get a final turn")
    }
}
