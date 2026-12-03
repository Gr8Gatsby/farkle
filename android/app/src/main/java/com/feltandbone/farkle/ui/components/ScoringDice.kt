package com.feltandbone.farkle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.ui.theme.Walnut

/** Group boundaries are part of the explanation; the enclosing row supplies its spoken name. */
@Composable
fun ScoringDice(groups: List<List<Int>>, size: Dp = 22.dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.clearAndSetSemantics {}) {
        groups.forEach { faces ->
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    faces.forEach { DieView(it, size = size) }
                }
                if (groups.size > 1) {
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.width(size * faces.size + 2.dp * (faces.size - 1)).height(1.dp).background(Walnut.copy(alpha = 0.35f)))
                }
            }
        }
    }
}
