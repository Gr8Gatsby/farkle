package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

@Composable
fun InviteViewersSheet(code: String, viewers: Int, onDone: () -> Unit, onStop: () -> Unit) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Eyebrow("Invite viewers", Modifier.weight(1f))
            TextButton(onClick = onStop) { Text("Stop", color = Crimson) }
        }
        Eyebrow("Room code")
        FittingScoreText(code, 52.sp, Ink, Modifier.clearAndSetSemantics { contentDescription = "Room code ${code.toList().joinToString(" ")}" })
        Row(Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = "On the other device, open Farkle, choose Watch nearby, select this room or enter its code." }, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f).background(PaperSurface, RoundedCornerShape(14.dp)).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                DisplayTitle("Farkle", size = 25)
                Icon(Icons.Filled.Visibility, null, tint = Walnut, modifier = Modifier.padding(vertical = 12.dp))
                Text("Watch nearby", color = Ink, fontSize = 14.sp)
                Caption("On the other device")
            }
            Column(Modifier.weight(1f).background(PaperSurface, RoundedCornerShape(14.dp)).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Nearby", color = Ink)
                FittingScoreText(code, 25.sp, Walnut, Modifier.padding(vertical = 12.dp))
                Text("Choose this room", color = Ink, fontSize = 14.sp)
                Caption("or enter its code")
            }
        }
        Text(if (viewers > 0) "$viewers viewer${if (viewers == 1) "" else "s"} connected" else "Waiting for viewers", color = Ink)
        Caption("Keep this app open during the game.")
        PrimaryButton("Done", onClick = onDone)
    }
}
