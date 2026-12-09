package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.model.Game
import com.feltandbone.farkle.ui.components.Caption
import com.feltandbone.farkle.ui.components.Eyebrow
import com.feltandbone.farkle.ui.components.PrimaryButton
import com.feltandbone.farkle.ui.components.SecondaryButton
import com.feltandbone.farkle.ui.theme.Ink3
import com.feltandbone.farkle.ui.theme.PaperSurface
import com.feltandbone.farkle.ui.theme.Walnut

@Composable
fun EditPlayersSheet(
    game: Game,
    onRename: (String, String) -> Unit,
    onAdd: (String) -> Unit,
    onReorder: (List<String>) -> Unit,
    onClose: () -> Unit,
) {
    var newName by remember { mutableStateOf("") }
    val ordered = game.orderedPlayers

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Eyebrow("Edit players")
        Spacer(Modifier.height(10.dp))
        ordered.forEachIndexed { idx, p ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PaperSurface)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                var name by remember(p.id) { mutableStateOf(p.name) }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(20); onRename(p.id, name) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Row {
                    androidx.compose.material3.IconButton(onClick = {
                        val ids = ordered.map { it.id }.toMutableList()
                        ids.add(idx - 1, ids.removeAt(idx)); onReorder(ids)
                    }, enabled = idx > 0) {
                        Icon(Icons.Filled.KeyboardArrowUp, "Move up", Modifier.size(26.dp), tint = if (idx == 0) Ink3.copy(alpha = 0.3f) else Walnut)
                    }
                    androidx.compose.material3.IconButton(onClick = {
                        val ids = ordered.map { it.id }.toMutableList()
                        ids.add(idx + 1, ids.removeAt(idx)); onReorder(ids)
                    }, enabled = idx < ordered.lastIndex) {
                        Icon(Icons.Filled.KeyboardArrowDown, "Move down", Modifier.size(26.dp), tint = if (idx == ordered.lastIndex) Ink3.copy(alpha = 0.3f) else Walnut)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        Spacer(Modifier.height(8.dp))
        if (game.canAddPlayer) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it.take(20) },
                    placeholder = { Text("Add player") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                SecondaryButton("Add", modifier = Modifier.width(90.dp), enabled = newName.trim().isNotEmpty()) {
                    onAdd(newName.trim()); newName = ""
                }
            }
        } else {
            Caption("New players can only be added during the first round.")
        }

        Spacer(Modifier.height(14.dp))
        PrimaryButton("Done", onClick = onClose)
        Spacer(Modifier.height(12.dp))
    }
}
